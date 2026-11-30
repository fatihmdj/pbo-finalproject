package com.watchlist;

import com.watchlist.repository.DatabaseManager;
import com.watchlist.repository.WatchItemRepository;
import com.watchlist.service.ReminderService;
import com.watchlist.ui.MainFrame;

import javax.swing.*;
import javax.swing.plaf.metal.MetalLookAndFeel;
import javax.swing.plaf.metal.OceanTheme;

public class App {
    public static void main(String[] args) {
        // Set Metal Look and Feel with Ocean Theme
        try {
            MetalLookAndFeel.setCurrentTheme(new OceanTheme());
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (Exception e) {
            System.err.println("Could not set Metal/Ocean Look and Feel: " + e.getMessage());
        }

        // Initialize Database & Repository
        DatabaseManager databaseManager = new DatabaseManager();
        WatchItemRepository repository = new WatchItemRepository(databaseManager);

        // Initialize and start Reminder Service
        ReminderService reminderService = new ReminderService(repository);
        reminderService.start();

        // Launch UI on EDT
        SwingUtilities.invokeLater(() -> {
            MainFrame mainFrame = new MainFrame(repository, reminderService);
            mainFrame.setVisible(true);
        });
    }
}
