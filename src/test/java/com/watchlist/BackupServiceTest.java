package com.watchlist;

import com.watchlist.model.MediaType;
import com.watchlist.model.WatchItem;
import com.watchlist.model.WatchStatus;
import com.watchlist.repository.DatabaseManager;
import com.watchlist.repository.WatchItemRepository;
import com.watchlist.service.BackupService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class BackupServiceTest {

    private final BackupService backupService = new BackupService();

    @Test
    void testExportAndImportJson(@TempDir Path tempDir) throws IOException {
        File jsonFile = tempDir.resolve("backup.json").toFile();

        WatchItem item = new WatchItem();
        item.setTitle("Steins;Gate");
        item.setMediaType(MediaType.ANIME);
        item.setStatus(WatchStatus.COMPLETE);
        item.setTotalEpisodes(24);
        item.setWatchedEpisodes(24);
        item.setAvgDurationMin(24);
        item.setPlatformName("Crunchyroll");
        item.setMoodTags("sci-fi,thriller");

        backupService.exportToJson(jsonFile, List.of(item));
        assertTrue(jsonFile.exists());
        assertTrue(jsonFile.length() > 0);

        List<WatchItem> imported = backupService.importFromJson(jsonFile);
        assertNotNull(imported);
        assertEquals(1, imported.size());

        WatchItem loaded = imported.get(0);
        assertEquals("Steins;Gate", loaded.getTitle());
        assertEquals(MediaType.ANIME, loaded.getMediaType());
        assertEquals(WatchStatus.COMPLETE, loaded.getStatus());
        assertEquals(24, loaded.getTotalEpisodes());
        assertEquals("sci-fi,thriller", loaded.getMoodTags());
    }

    @Test
    void testBackupToDatabase(@TempDir Path tempDir) throws IOException {
        File jsonFile = tempDir.resolve("backup-db.json").toFile();

        WatchItem item = new WatchItem();
        item.setTitle("Cyberpunk: Edgerunners");
        item.setMediaType(MediaType.ANIME);
        item.setStatus(WatchStatus.NOT_COMPLETE);
        item.setTotalEpisodes(10);
        item.setWatchedEpisodes(5);
        item.setAvgDurationMin(24);
        item.setPlatformName("Netflix");

        backupService.exportToJson(jsonFile, List.of(item));

        String testDbPath = tempDir.resolve("test_backup.db").toString();
        DatabaseManager dbManager = new DatabaseManager("jdbc:sqlite:" + testDbPath);
        WatchItemRepository repo = new WatchItemRepository(dbManager);

        backupService.backupToDatabase(jsonFile, repo);

        List<WatchItem> itemsInDb = repo.findAll(null, null, null);
        assertEquals(1, itemsInDb.size());
        assertEquals("Cyberpunk: Edgerunners", itemsInDb.get(0).getTitle());
        assertNotNull(itemsInDb.get(0).getId());
    }
}
