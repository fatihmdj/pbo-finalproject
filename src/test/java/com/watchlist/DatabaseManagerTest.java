package com.watchlist;

import com.watchlist.repository.DatabaseManager;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

public class DatabaseManagerTest {

    @Test
    void testInMemoryDatabaseInitialization() throws Exception {
        DatabaseManager dbManager = new DatabaseManager("jdbc:sqlite::memory:");
        assertNotNull(dbManager.getConnection());

        try (Connection conn = dbManager.getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Check table existence
            ResultSet rs = stmt.executeQuery("SELECT count(*) FROM sqlite_master WHERE type='table' AND name='watch_items'");
            assertTrue(rs.next());
            assertEquals(1, rs.getInt(1));

            // Check PRAGMA foreign_keys
            ResultSet pragmaRs = stmt.executeQuery("PRAGMA foreign_keys;");
            assertTrue(pragmaRs.next());
            assertEquals(1, pragmaRs.getInt(1));
        }
    }
}
