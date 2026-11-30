package com.watchlist;

import com.watchlist.model.MediaType;
import com.watchlist.model.WatchItem;
import com.watchlist.service.MetadataApiService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class MetadataApiServiceTest {

    private final MetadataApiService service = new MetadataApiService();

    @Test
    void testDurationParsing() {
        assertEquals(24, service.parseDurationMinutes("24 min per ep"));
        assertEquals(25, service.parseDurationMinutes("25 min"));
        assertEquals(105, service.parseDurationMinutes("1 hr 45 min"));
        assertEquals(120, service.parseDurationMinutes("2 hr"));
        assertEquals(24, service.parseDurationMinutes("Unknown"));
        assertEquals(24, service.parseDurationMinutes(null));
    }

    @Test
    void testParseAnimeJsonResponse() {
        String sampleJson = """
        {
          "data": [
            {
              "title": "Sousou no Frieren",
              "synopsis": "During their decade-long quest to defeat the Demon King...",
              "episodes": 28,
              "duration": "24 min per ep",
              "images": {
                "jpg": {
                  "image_url": "https://cdn.myanimelist.net/images/anime/1015/138006.jpg"
                }
              }
            },
            {
              "title": "Spirited Away",
              "synopsis": "Stubborn, spoiled Chihiro Ogino...",
              "episodes": 1,
              "duration": "2 hr 5 min",
              "images": {
                "jpg": {
                  "image_url": "https://cdn.myanimelist.net/images/anime/1208/94745.jpg"
                }
              }
            }
          ]
        }
        """;

        List<WatchItem> items = service.parseAnimeJson(sampleJson);
        assertNotNull(items);
        assertEquals(2, items.size());

        WatchItem item1 = items.get(0);
        assertEquals("Sousou no Frieren", item1.getTitle());
        assertEquals(MediaType.ANIME, item1.getMediaType());
        assertEquals(28, item1.getTotalEpisodes());
        assertEquals(24, item1.getAvgDurationMin());
        assertTrue(item1.getSynopsis().contains("decade-long quest"));
        assertEquals("https://cdn.myanimelist.net/images/anime/1015/138006.jpg", item1.getPosterUrl());

        WatchItem item2 = items.get(1);
        assertEquals("Spirited Away", item2.getTitle());
        assertEquals(1, item2.getTotalEpisodes());
        assertEquals(125, item2.getAvgDurationMin());
    }

    @Test
    void testParseAniListJson_success() {
        String mockAniListJson = """
        {
          "data": {
            "Page": {
              "media": [
                {
                  "id": 154587,
                  "title": {
                    "romaji": "Sousou no Frieren",
                    "english": "Frieren: Beyond Journey's End",
                    "native": "葬送のフリーレン"
                  },
                  "coverImage": {
                    "large": "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx154587.jpg",
                    "medium": "https://s4.anilist.co/file/anilistcdn/media/anime/cover/small/bx154587.jpg"
                  },
                  "episodes": 28,
                  "duration": 24,
                  "description": "During their decade-long quest to defeat the Demon King..."
                },
                {
                  "id": 199,
                  "title": {
                    "romaji": null,
                    "english": "Spirited Away",
                    "native": "千と千尋の神隠し"
                  },
                  "coverImage": {
                    "large": "https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/199.jpg"
                  },
                  "episodes": 1,
                  "duration": 125,
                  "description": "<p>Stubborn, spoiled Chihiro Ogino...</p>"
                }
              ]
            }
          }
        }
        """;

        List<WatchItem> items = service.parseAniListJson(mockAniListJson);
        assertNotNull(items);
        assertEquals(2, items.size());

        WatchItem item1 = items.get(0);
        assertEquals("Sousou no Frieren", item1.getTitle());
        assertEquals(MediaType.ANIME, item1.getMediaType());
        assertEquals(28, item1.getTotalEpisodes());
        assertEquals(24, item1.getAvgDurationMin());
        assertTrue(item1.getSynopsis().contains("decade-long quest"));
        assertEquals("https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/bx154587.jpg", item1.getPosterUrl());

        WatchItem item2 = items.get(1);
        assertEquals("Spirited Away", item2.getTitle());
        assertEquals(MediaType.ANIME, item2.getMediaType());
        assertEquals(1, item2.getTotalEpisodes());
        assertEquals(125, item2.getAvgDurationMin());
        // Verify HTML tags stripped
        assertEquals("Stubborn, spoiled Chihiro Ogino...", item2.getSynopsis());
        assertEquals("https://s4.anilist.co/file/anilistcdn/media/anime/cover/medium/199.jpg", item2.getPosterUrl());
    }

    @Test
    void testParseOmdbJson_movie() {
        String movieJson = """
        {
          "Title": "Inception",
          "Year": "2010",
          "Runtime": "148 min",
          "Plot": "A thief who steals corporate secrets through the use of dream-sharing technology...",
          "Poster": "https://m.media-amazon.com/images/M/inception.jpg",
          "Type": "movie",
          "Response": "True"
        }
        """;

        List<WatchItem> items = service.parseOmdbJson(movieJson);
        assertNotNull(items);
        assertEquals(1, items.size());

        WatchItem item = items.get(0);
        assertEquals("Inception", item.getTitle());
        assertEquals(MediaType.MOVIE, item.getMediaType());
        assertEquals(1, item.getTotalEpisodes());
        assertEquals(148, item.getAvgDurationMin());
        assertTrue(item.getSynopsis().contains("dream-sharing"));
        assertEquals("https://m.media-amazon.com/images/M/inception.jpg", item.getPosterUrl());
    }

    @Test
    void testParseOmdbJson_series() {
        String seriesJson = """
        {
          "Title": "Breaking Bad",
          "Year": "2008–2013",
          "Runtime": "49 min",
          "Plot": "A chemistry teacher diagnosed with inoperable lung cancer turns to manufacturing and selling methamphetamine...",
          "Poster": "https://m.media-amazon.com/images/M/breaking_bad.jpg",
          "Type": "series",
          "totalSeasons": "5",
          "Response": "True"
        }
        """;

        List<WatchItem> items = service.parseOmdbJson(seriesJson);
        assertNotNull(items);
        assertEquals(1, items.size());

        WatchItem item = items.get(0);
        assertEquals("Breaking Bad", item.getTitle());
        assertEquals(MediaType.SERIES, item.getMediaType());
        assertEquals(1, item.getTotalEpisodes());
        assertEquals(49, item.getAvgDurationMin());
        assertTrue(item.getSynopsis().contains("methamphetamine"));
        assertEquals("https://m.media-amazon.com/images/M/breaking_bad.jpg", item.getPosterUrl());
    }

    @Test
    void testParseOmdbJson_searchArrayAndDefaults() {
        String searchJson = """
        {
          "Search": [
            {
              "Title": "Interstellar",
              "Year": "2014",
              "imdbID": "tt0816692",
              "Type": "movie",
              "Poster": "N/A"
            },
            {
              "Title": "Game of Thrones",
              "Year": "2011–2019",
              "imdbID": "tt0944947",
              "Type": "series",
              "Poster": "https://m.media-amazon.com/images/M/got.jpg"
            }
          ],
          "totalResults": "2",
          "Response": "True"
        }
        """;

        List<WatchItem> items = service.parseOmdbJson(searchJson);
        assertNotNull(items);
        assertEquals(2, items.size());

        WatchItem item1 = items.get(0);
        assertEquals("Interstellar", item1.getTitle());
        assertEquals(MediaType.MOVIE, item1.getMediaType());
        assertNull(item1.getPosterUrl()); // "N/A" mapped to null
        assertEquals(90, item1.getAvgDurationMin()); // default movie runtime

        WatchItem item2 = items.get(1);
        assertEquals("Game of Thrones", item2.getTitle());
        assertEquals(MediaType.SERIES, item2.getMediaType());
        assertEquals("https://m.media-amazon.com/images/M/got.jpg", item2.getPosterUrl());
        assertEquals(45, item2.getAvgDurationMin()); // default series runtime
    }

    @Test
    void testSearchAnimeWithFallback_jikanFails_anilistSucceeds() {
        MetadataApiService serviceWithMock = new MetadataApiService() {
            @Override
            public List<WatchItem> searchAnimeAniList(String query) {
                WatchItem item = new WatchItem();
                item.setTitle("AniList Anime");
                item.setMediaType(MediaType.ANIME);
                return List.of(item);
            }

            @Override
            public List<WatchItem> searchAnime(String query) {
                fail("Should not call Jikan fallback when AniList succeeds!");
                return List.of();
            }
        };

        List<WatchItem> results = serviceWithMock.searchAnimeWithFallback("Sousou no Frieren");
        assertNotNull(results);
        assertEquals(1, results.size());
        assertEquals("AniList Anime", results.get(0).getTitle());
    }

    @Test
    void testSearchAnimeWithFallback_anilistFails_jikanSucceeds() {
        MetadataApiService serviceWithMock = new MetadataApiService() {
            @Override
            public List<WatchItem> searchAnimeAniList(String query) {
                return List.of(); // AniList returns empty or fails
            }

            @Override
            public List<WatchItem> searchAnime(String query) {
                WatchItem item = new WatchItem();
                item.setTitle("Jikan Anime");
                item.setMediaType(MediaType.ANIME);
                return List.of(item);
            }
        };

        List<WatchItem> results = serviceWithMock.searchAnimeWithFallback("Sousou no Frieren");
        assertNotNull(results);
        assertEquals(1, results.size());
        assertEquals("Jikan Anime", results.get(0).getTitle());
    }
}
