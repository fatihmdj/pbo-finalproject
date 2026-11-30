package com.watchlist;

import com.watchlist.model.MediaType;
import com.watchlist.model.WatchItem;
import com.watchlist.model.WatchStatus;
import com.watchlist.repository.DatabaseManager;
import com.watchlist.repository.WatchItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class WatchItemRepositoryTest {

    private WatchItemRepository repository;

    @BeforeEach
    void setUp() {
        String tempDbPath = System.getProperty("java.io.tmpdir") + File.separator + "watchlist_test_" + System.nanoTime() + ".db";
        DatabaseManager dbManager = new DatabaseManager("jdbc:sqlite:" + tempDbPath);
        repository = new WatchItemRepository(dbManager);
    }

    @Test
    void testCrudOperations() {
        WatchItem item = new WatchItem();
        item.setTitle("Frieren: Beyond Journey's End");
        item.setMediaType(MediaType.ANIME);
        item.setSynopsis("An elf mage embarks on a journey.");
        item.setTotalEpisodes(28);
        item.setWatchedEpisodes(10);
        item.setAvgDurationMin(24);
        item.setPlatformName("Crunchyroll");
        item.setPlatformUrl("https://crunchyroll.com");
        item.setStatus(WatchStatus.NOT_COMPLETE);
        item.setMoodTags("chill,fantasy");

        // Create / Save
        WatchItem saved = repository.save(item);
        assertNotNull(saved.getId());
        assertTrue(saved.getId() > 0);
        assertNotNull(saved.getCreatedAt());
        assertNotNull(saved.getUpdatedAt());

        // Read / FindById
        WatchItem found = repository.findById(saved.getId());
        assertNotNull(found);
        assertEquals("Frieren: Beyond Journey's End", found.getTitle());
        assertEquals(MediaType.ANIME, found.getMediaType());
        assertEquals(28, found.getTotalEpisodes());
        assertEquals(10, found.getWatchedEpisodes());
        assertEquals(18, found.getRemainingEpisodes());
        assertEquals(18 * 24, found.getRemainingMinutes());
        assertTrue(found.getProgressPercent() > 35.0);

        // Update
        found.setTitle("Frieren Season 1");
        found.setWatchedEpisodes(15);
        WatchItem updated = repository.update(found);
        assertEquals("Frieren Season 1", updated.getTitle());
        assertEquals(15, updated.getWatchedEpisodes());

        WatchItem refetched = repository.findById(saved.getId());
        assertEquals("Frieren Season 1", refetched.getTitle());
        assertEquals(15, refetched.getWatchedEpisodes());

        // FindAll with filter
        List<WatchItem> notCompleteList = repository.findAll(WatchStatus.NOT_COMPLETE, MediaType.ANIME, "Frieren", "Crunchyroll");
        assertEquals(1, notCompleteList.size());
        assertEquals("Frieren Season 1", notCompleteList.get(0).getTitle());

        // Delete
        repository.delete(saved.getId());
        assertNull(repository.findById(saved.getId()));
    }

    @Test
    void testIncrementAndDecrementEpisode() {
        WatchItem item = new WatchItem();
        item.setTitle("Short Movie Series");
        item.setMediaType(MediaType.SERIES);
        item.setTotalEpisodes(2);
        item.setWatchedEpisodes(0);
        item.setStatus(WatchStatus.NOT_COMPLETE);

        WatchItem saved = repository.save(item);

        // Increment 1
        repository.incrementEpisode(saved.getId());
        WatchItem step1 = repository.findById(saved.getId());
        assertEquals(1, step1.getWatchedEpisodes());
        assertEquals(WatchStatus.NOT_COMPLETE, step1.getStatus());

        // Increment 2 -> Should auto-complete
        repository.incrementEpisode(saved.getId());
        WatchItem step2 = repository.findById(saved.getId());
        assertEquals(2, step2.getWatchedEpisodes());
        assertEquals(WatchStatus.COMPLETE, step2.getStatus());
        assertEquals(100.0, step2.getProgressPercent());

        // Decrement 1 -> Should return to NOT_COMPLETE
        repository.decrementEpisode(saved.getId());
        WatchItem step3 = repository.findById(saved.getId());
        assertEquals(1, step3.getWatchedEpisodes());
        assertEquals(WatchStatus.NOT_COMPLETE, step3.getStatus());
    }

    @Test
    void testGetRandomUnfinished() {
        WatchItem item1 = new WatchItem();
        item1.setTitle("Action Anime");
        item1.setAvgDurationMin(20);
        item1.setMoodTags("action,hype");
        item1.setStatus(WatchStatus.NOT_COMPLETE);
        repository.save(item1);

        WatchItem item2 = new WatchItem();
        item2.setTitle("Chill Slice of Life");
        item2.setAvgDurationMin(15);
        item2.setMoodTags("chill,relax");
        item2.setStatus(WatchStatus.NOT_COMPLETE);
        repository.save(item2);

        WatchItem item3 = new WatchItem();
        item3.setTitle("Long Epic Movie");
        item3.setAvgDurationMin(120);
        item3.setMoodTags("chill,drama");
        item3.setStatus(WatchStatus.NOT_COMPLETE);
        repository.save(item3);

        // Filter by max duration and mood
        WatchItem randomChillShort = repository.getRandomUnfinished(30, "chill");
        assertNotNull(randomChillShort);
        assertEquals("Chill Slice of Life", randomChillShort.getTitle());

        // Random any chill
        WatchItem randomChill = repository.getRandomUnfinished(null, "chill");
        assertNotNull(randomChill);
        assertTrue(randomChill.getTitle().equals("Chill Slice of Life") || randomChill.getTitle().equals("Long Epic Movie"));

        // No match
        WatchItem noMatch = repository.getRandomUnfinished(10, "horror");
        assertNull(noMatch);
    }

    @Test
    void testGetDashboardStats() {
        // Item 1: NOT_COMPLETE (total: 10, watched: 0, avg: 20) -> backlog: 200 min
        WatchItem item1 = new WatchItem();
        item1.setTitle("Backlog 1");
        item1.setTotalEpisodes(10);
        item1.setWatchedEpisodes(0);
        item1.setAvgDurationMin(20);
        item1.setStatus(WatchStatus.NOT_COMPLETE);
        repository.save(item1);

        // Item 2: NOT_COMPLETE (total: 10, watched: 4, avg: 30) -> remaining: 6 * 30 = 180 min
        WatchItem item2 = new WatchItem();
        item2.setTitle("Watching 1");
        item2.setTotalEpisodes(10);
        item2.setWatchedEpisodes(4);
        item2.setAvgDurationMin(30);
        item2.setStatus(WatchStatus.NOT_COMPLETE);
        repository.save(item2);

        // Item 3: COMPLETE (total: 5, watched: 5, avg: 40) -> completed min: 5 * 40 = 200 min
        WatchItem item3 = new WatchItem();
        item3.setTitle("Completed 1");
        item3.setTotalEpisodes(5);
        item3.setWatchedEpisodes(5);
        item3.setAvgDurationMin(40);
        item3.setStatus(WatchStatus.COMPLETE);
        repository.save(item3);

        Map<String, Object> stats = repository.getDashboardStats();

        assertEquals(2, stats.get("notCompleteCount"));
        assertEquals(1, stats.get("completeCount"));

        // Total backlog = 200 + 180 = 380
        assertEquals(380L, stats.get("totalBacklogMinutes"));
        // Total completed = 200
        assertEquals(200L, stats.get("totalCompletedMinutes"));
    }
}
