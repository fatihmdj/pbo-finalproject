package com.watchlist.ui;

import com.watchlist.model.WatchItem;
import com.watchlist.model.WatchStatus;
import com.watchlist.repository.WatchItemRepository;
import com.watchlist.service.ReminderService;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.EtchedBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.List;

public class RecurringReminderDialog extends JDialog {
    private final ReminderService reminderService;
    private final WatchItemRepository repository;

    private final JCheckBox chkEnabled = new JCheckBox("Aktifkan Pengingat Berkala (Periodic Reminder)");
    private final JSpinner spnInterval;
    private final JButton btnPreset15 = new JButton("15 Menit");
    private final JButton btnPreset30 = new JButton("30 Menit");
    private final JButton btnPreset60 = new JButton("1 Jam");
    private final JButton btnPreset120 = new JButton("2 Jam");

    private final JLabel lblPreviewTitle = new JLabel("🔔 WatchList: Pengingat Tontonan!", SwingConstants.LEFT);
    private final JLabel lblPreviewBody = new JLabel("", SwingConstants.LEFT);

    private final JButton btnTestNotification = new JButton("🔔 Test Notifikasi Sekarang");
    private final JButton btnSave = new JButton("Simpan");
    private final JButton btnCancel = new JButton("Batal");

    public RecurringReminderDialog(Frame owner, ReminderService reminderService, WatchItemRepository repository) {
        super(owner, "Periodic Reminder Settings - Pengingat Berkala", true);
        this.reminderService = reminderService;
        this.repository = repository;

        int currentInterval = reminderService.getRecurringIntervalMinutes();
        this.spnInterval = new JSpinner(new SpinnerNumberModel(currentInterval, 1, 1440, 5));

        initUI();
        updatePreview();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setSize(520, 370);
        setResizable(false);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(new EmptyBorder(12, 16, 12, 16));

        // 1. Activation checkbox
        chkEnabled.setSelected(reminderService.isRecurringEnabled());
        chkEnabled.setFont(new Font("SansSerif", Font.BOLD, 13));
        JPanel checkPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        checkPanel.add(chkEnabled);
        mainPanel.add(checkPanel);
        mainPanel.add(Box.createVerticalStrut(10));

        // 2. Interval Config Panel
        JPanel intervalPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        intervalPanel.add(new JLabel("Ingatkan setiap:"));
        spnInterval.setPreferredSize(new Dimension(70, 24));
        intervalPanel.add(spnInterval);
        intervalPanel.add(new JLabel("Menit"));

        JPanel presetPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        presetPanel.add(new JLabel("Pilihan Cepat:"));
        presetPanel.add(btnPreset15);
        presetPanel.add(btnPreset30);
        presetPanel.add(btnPreset60);
        presetPanel.add(btnPreset120);

        mainPanel.add(intervalPanel);
        mainPanel.add(presetPanel);
        mainPanel.add(Box.createVerticalStrut(12));

        // 3. Preview Box
        JPanel previewPanel = new JPanel(new GridLayout(2, 1, 4, 4));
        previewPanel.setBorder(new CompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createEtchedBorder(EtchedBorder.LOWERED),
                        "Pratinjau Notifikasi Pop-up (SystemTray)",
                        TitledBorder.LEFT,
                        TitledBorder.TOP,
                        new Font("SansSerif", Font.BOLD, 12)
                ),
                new EmptyBorder(8, 12, 8, 12)
        ));

        lblPreviewTitle.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblPreviewTitle.setForeground(new Color(25, 75, 140));
        lblPreviewBody.setFont(new Font("SansSerif", Font.PLAIN, 12));

        previewPanel.add(lblPreviewTitle);
        previewPanel.add(lblPreviewBody);
        mainPanel.add(previewPanel);

        add(mainPanel, BorderLayout.CENTER);

        // 4. Bottom Buttons
        JPanel bottomBar = new JPanel(new BorderLayout());
        bottomBar.setBorder(new EmptyBorder(0, 16, 12, 16));

        JPanel leftActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        leftActions.add(btnTestNotification);

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        rightActions.add(btnSave);
        rightActions.add(btnCancel);

        bottomBar.add(leftActions, BorderLayout.WEST);
        bottomBar.add(rightActions, BorderLayout.EAST);
        add(bottomBar, BorderLayout.SOUTH);

        // Wire Events
        btnPreset15.addActionListener(e -> spnInterval.setValue(15));
        btnPreset30.addActionListener(e -> spnInterval.setValue(30));
        btnPreset60.addActionListener(e -> spnInterval.setValue(60));
        btnPreset120.addActionListener(e -> spnInterval.setValue(120));

        btnTestNotification.addActionListener(e -> onTestNotification());
        btnSave.addActionListener(e -> onSave());
        btnCancel.addActionListener(e -> dispose());

        chkEnabled.addActionListener(e -> updateControlsState());
        updateControlsState();

        setLocationRelativeTo(getOwner());
    }

    private void updateControlsState() {
        boolean enabled = chkEnabled.isSelected();
        spnInterval.setEnabled(enabled);
        btnPreset15.setEnabled(enabled);
        btnPreset30.setEnabled(enabled);
        btnPreset60.setEnabled(enabled);
        btnPreset120.setEnabled(enabled);
    }

    private void updatePreview() {
        try {
            List<WatchItem> unfinished = repository.findAll(WatchStatus.NOT_COMPLETE, null, null);
            int count = unfinished.size();
            long totalMin = unfinished.stream().mapToLong(WatchItem::getRemainingMinutes).sum();
            long h = totalMin / 60;
            long m = totalMin % 60;
            String timeStr = h > 0 ? (h + "h " + m + "m") : (m + "m");

            if (count > 0) {
                lblPreviewBody.setText(count + " tontonan masih belum selesai (total sisa waktu: ~" + timeStr + "). Waktunya lanjut nonton!");
            } else {
                lblPreviewBody.setText("Semua tontonan selesai! Tidak ada tontonan yang tertunda saat ini.");
            }
        } catch (Exception e) {
            lblPreviewBody.setText("X tontonan masih belum selesai. Waktunya lanjut nonton!");
        }
    }

    private void onTestNotification() {
        reminderService.triggerImmediateTestNotification();
        JOptionPane.showMessageDialog(this,
                "Notifikasi test telah dikirimkan ke SystemTray desktop Anda!\nPeriksa pop-up di sudut kanan bawah layar.",
                "Test Notifikasi Terkirim",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void onSave() {
        boolean enabled = chkEnabled.isSelected();
        int interval = (int) spnInterval.getValue();
        reminderService.updateRecurringSettings(enabled, interval);

        String statusMsg = enabled
                ? "Pengingat berkala AKTIF setiap " + interval + " menit."
                : "Pengingat berkala DINONAKTIFKAN.";
        JOptionPane.showMessageDialog(this,
                "Pengaturan pengingat berhasil disimpan!\n" + statusMsg,
                "Pengaturan Disimpan",
                JOptionPane.INFORMATION_MESSAGE);
        dispose();
    }
}
