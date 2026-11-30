package com.watchlist;

import com.watchlist.repository.DatabaseManager;
import com.watchlist.repository.WatchItemRepository;
import com.watchlist.service.ReminderService;
import com.watchlist.ui.MainFrame;
import com.watchlist.ui.UITheme;

import javax.swing.*;

public class App {
    public static void main(String[] args) {
        // Use clean cross-platform Look and Feel & apply Pastel Candy-Pop theme defaults
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Could not set Look and Feel: " + e.getMessage());
        }
        UITheme.applyGlobalDefaults();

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
