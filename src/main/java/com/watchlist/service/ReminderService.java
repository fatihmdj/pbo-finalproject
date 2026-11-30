package com.watchlist.service;

import com.watchlist.model.WatchItem;
import com.watchlist.model.WatchStatus;
import com.watchlist.repository.WatchItemRepository;

import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.prefs.Preferences;

public class ReminderService {
    private static final String PREF_KEY_ENABLED = "recurring_reminder_enabled";
    private static final String PREF_KEY_INTERVAL = "recurring_reminder_interval_min";

    private final WatchItemRepository repository;
    private final Preferences prefs = Preferences.userNodeForPackage(ReminderService.class);
    private ScheduledExecutorService scheduler;
    private ScheduledFuture<?> recurringTask;
    private TrayIcon trayIcon;

    public ReminderService(WatchItemRepository repository) {
        this.repository = repository;
        initTrayIcon();
    }

    private void initTrayIcon() {
        if (SystemTray.isSupported()) {
            try {
                SystemTray tray = SystemTray.getSystemTray();
                // 16x16 dummy image for tray icon if no image resource is present
                Image image = Toolkit.getDefaultToolkit().createImage(new byte[0]);
                trayIcon = new TrayIcon(image, "WatchList Reminder");
                trayIcon.setImageAutoSize(true);
                tray.add(trayIcon);
            } catch (Exception e) {
                System.err.println("Could not initialize SystemTray: " + e.getMessage());
                trayIcon = null;
            }
        }
    }

    public synchronized void start() {
        if (scheduler == null || scheduler.isShutdown()) {
            scheduler = Executors.newScheduledThreadPool(2);
            // 1. One-time specific item reminder checker (every 30s)
            scheduler.scheduleAtFixedRate(this::checkReminders, 10, 30, TimeUnit.SECONDS);

            // 2. Periodic backlog reminder
            if (isRecurringEnabled()) {
                int interval = getRecurringIntervalMinutes();
                recurringTask = scheduler.scheduleWithFixedDelay(this::checkPeriodicBacklogReminder, interval, interval, TimeUnit.MINUTES);
            }
        }
    }

    public synchronized void stop() {
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdownNow();
        }
        if (trayIcon != null && SystemTray.isSupported()) {
            try {
                SystemTray.getSystemTray().remove(trayIcon);
            } catch (Exception ignored) {}
        }
    }

    public boolean isRecurringEnabled() {
        return prefs.getBoolean(PREF_KEY_ENABLED, true);
    }

    public int getRecurringIntervalMinutes() {
        return prefs.getInt(PREF_KEY_INTERVAL, 30);
    }

    public synchronized void updateRecurringSettings(boolean enabled, int intervalMinutes) {
        prefs.putBoolean(PREF_KEY_ENABLED, enabled);
        prefs.putInt(PREF_KEY_INTERVAL, Math.max(1, intervalMinutes));

        if (recurringTask != null && !recurringTask.isDone()) {
            recurringTask.cancel(false);
        }

        if (enabled && scheduler != null && !scheduler.isShutdown()) {
            recurringTask = scheduler.scheduleWithFixedDelay(this::checkPeriodicBacklogReminder, intervalMinutes, intervalMinutes, TimeUnit.MINUTES);
        }
    }

    public void checkPeriodicBacklogReminder() {
        try {
            List<WatchItem> unfinished = repository.findAll(WatchStatus.NOT_COMPLETE, null, null);
            if (!unfinished.isEmpty()) {
                int count = unfinished.size();
                long totalMin = unfinished.stream().mapToLong(WatchItem::getRemainingMinutes).sum();
                long hours = totalMin / 60;
                long mins = totalMin % 60;
                String timeStr = hours > 0 ? (hours + "h " + mins + "m") : (mins + "m");

                String title = "WatchList: Pengingat Tontonan!";
                String message = count + " tontonan masih belum selesai (total sisa waktu: ~" + timeStr + "). Waktunya lanjut nonton!";
                showNotification(title, message);
            }
        } catch (Exception e) {
            System.err.println("Error checking periodic reminder: " + e.getMessage());
        }
    }

    public void triggerImmediateTestNotification() {
        try {
            List<WatchItem> unfinished = repository.findAll(WatchStatus.NOT_COMPLETE, null, null);
            if (unfinished.isEmpty()) {
                showNotification("WatchList: Status Tontonan", "Semua tontonan Anda sudah selesai! Tidak ada backlog yang tersisa.");
            } else {
                checkPeriodicBacklogReminder();
            }
        } catch (Exception e) {
            showNotification("WatchList: Test Notification", "Pengingat berkala aktif! Notifikasi test berhasil dipicu.");
        }
    }

    public void checkReminders() {
        try {
            List<WatchItem> items = repository.findAll(null, null, null);
            LocalDateTime now = LocalDateTime.now();

            for (WatchItem item : items) {
                if (item.getStatus() == WatchStatus.COMPLETE) {
                    continue;
                }
                String reminderStr = item.getReminderAt();
                if (reminderStr != null && !reminderStr.isBlank()) {
                    try {
                        LocalDateTime reminderTime = parseIsoDateTime(reminderStr);
                        if (reminderTime != null && (reminderTime.isBefore(now) || reminderTime.isEqual(now))) {
                            showItemNotification(item);
                            // Clear reminder so it triggers only once
                            item.setReminderAt(null);
                            repository.update(item);
                        }
                    } catch (Exception ex) {
                        System.err.println("Failed checking reminder for item " + item.getId() + ": " + ex.getMessage());
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error in ReminderService check: " + e.getMessage());
        }
    }

    private LocalDateTime parseIsoDateTime(String str) {
        try {
            return LocalDateTime.parse(str, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        } catch (DateTimeParseException e) {
            try {
                if (str.length() == 16) {
                    return LocalDateTime.parse(str + ":00", DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                }
            } catch (Exception ignored) {}
        }
        return null;
    }

    private void showItemNotification(WatchItem item) {
        String title = "WatchList Reminder!";
        String message = "Time to watch: " + item.getTitle() + " (" + item.getRemainingEpisodes() + " eps remaining)";
        showNotification(title, message);
    }

    private void showNotification(String title, String message) {
        if (trayIcon != null) {
            trayIcon.displayMessage(title, message, TrayIcon.MessageType.INFO);
        } else {
            System.out.println("[NOTIFICATION] " + title + " - " + message);
        }
    }
}
