package com.watchlist.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.watchlist.model.MediaType;
import com.watchlist.model.WatchItem;
import com.watchlist.model.WatchStatus;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MetadataApiService {
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private static final String JIKAN_BASE_URL = "https://api.jikan.moe/v4/anime";
    private static final String ANILIST_URL = "https://graphql.anilist.co";
    private static final String OMDB_BASE_URL = "https://www.omdbapi.com/";
    private static final String OMDB_API_KEY = "3fff538e";
    private static final String USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/125.0.0.0 Safari/537.36 WatchListApp/1.0";
    private static final Pattern DURATION_PATTERN = Pattern.compile("(\\d+)\\s*min", Pattern.CASE_INSENSITIVE);
    private String lastError = null;

    public MetadataApiService() {
        this(HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(20))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build(), new ObjectMapper());
    }

    public MetadataApiService(HttpClient httpClient, ObjectMapper objectMapper) {
        this.httpClient = httpClient;
        this.objectMapper = objectMapper;
    }

    public String getLastError() {
        return lastError;
    }

    // ==========================================
    // Anime: Jikan API
    // ==========================================

    public List<WatchItem> searchAnime(String query) {
        lastError = null;
        if (query == null || query.trim().isEmpty()) {
            return List.of();
        }

        String encodedQuery = URLEncoder.encode(query.trim(), StandardCharsets.UTF_8);
        String targetUrl = JIKAN_BASE_URL + "?q=" + encodedQuery + "&limit=5";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(targetUrl))
                .timeout(Duration.ofSeconds(25))
                .header("Accept", "application/json")
                .header("User-Agent", USER_AGENT)
                .GET()
                .build();

        // Attempt request with 1 retry on timeout or 429
        int maxAttempts = 2;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

                if (response.statusCode() == 429) {
                    if (attempt < maxAttempts) {
                        Thread.sleep(1500);
                        continue;
                    }
                    lastError = "Rate limit Jikan API (HTTP 429). Mohon tunggu beberapa detik.";
                    return List.of();
                }

                if (response.statusCode() != 200) {
                    lastError = "Jikan API HTTP Error: " + response.statusCode();
                    System.err.println(lastError);
                    return List.of();
                }

                return parseAnimeJson(response.body());
            } catch (IOException e) {
                if (attempt < maxAttempts) {
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                    continue;
                }
                lastError = "HTTP connect timed out / Jaringan terputus (" + e.getMessage() + ")";
                System.err.println("Jikan API Request failed: " + e.getMessage());
                return List.of();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                lastError = "Request dibatalkan: " + e.getMessage();
                return List.of();
            }
        }
        return List.of();
    }

    public List<WatchItem> parseAnimeJson(String jsonResponse) {
        List<WatchItem> items = new ArrayList<>();
        try {
            JsonNode root = objectMapper.readTree(jsonResponse);
            JsonNode dataNode = root.get("data");
            if (dataNode != null && dataNode.isArray()) {
                for (JsonNode node : dataNode) {
                    WatchItem item = new WatchItem();
                    item.setMediaType(MediaType.ANIME);
                    item.setStatus(WatchStatus.NOT_COMPLETE);

                    // Title
                    String title = node.path("title").asText("");
                    item.setTitle(title);

                    // Synopsis
                    String synopsis = node.path("synopsis").asText(null);
                    item.setSynopsis(synopsis);

                    // Total Episodes
                    JsonNode epNode = node.get("episodes");
                    if (epNode != null && !epNode.isNull() && epNode.asInt(0) > 0) {
                        item.setTotalEpisodes(epNode.asInt());
                    } else {
                        item.setTotalEpisodes(1);
                    }
                    item.setWatchedEpisodes(0);

                    // Duration
                    String durationStr = node.path("duration").asText("");
                    item.setAvgDurationMin(parseDurationMinutes(durationStr));

                    // Poster URL
                    String posterUrl = node.path("images").path("jpg").path("image_url").asText(null);
                    item.setPosterUrl(posterUrl);

                    items.add(item);
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to parse Jikan API response: " + e.getMessage());
        }
        return items;
    }

    // ==========================================
    // Anime: AniList GraphQL API
    // ==========================================

    public List<WatchItem> searchAnimeAniList(String query) {
        lastError = null;
        if (query == null || query.trim().isEmpty()) {
            return List.of();
        }

        try {
            ObjectNode rootNode = objectMapper.createObjectNode();
            rootNode.put("query", "query ($search: String, $perPage: Int) { Page(perPage: $perPage) { media(type: ANIME, search: $search, sort: SEARCH_MATCH) { id title { romaji english native } coverImage { large medium } episodes duration description(asHtml: false) } } }");
            ObjectNode variablesNode = rootNode.putObject("variables");
            variablesNode.put("search", query.trim());
            variablesNode.put("perPage", 5);
            String requestBody = objectMapper.writeValueAsString(rootNode);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ANILIST_URL))
                    .timeout(Duration.ofSeconds(15))
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .header("User-Agent", USER_AGENT)
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody, StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                lastError = "AniList API HTTP Error: " + response.statusCode();
                System.err.println(lastError);
                return List.of();
            }

            return parseAniListJson(response.body());
        } catch (IOException e) {
            lastError = "AniList connect timed out / Jaringan terputus (" + e.getMessage() + ")";
            System.err.println("AniList API Request failed: " + e.getMessage());
            return List.of();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            lastError = "Request AniList dibatalkan: " + e.getMessage();
            return List.of();
        } catch (Exception e) {
            lastError = "AniList error: " + e.getMessage();
            return List.of();
        }
    }

    public List<WatchItem> parseAniListJson(String jsonResponse) {
        List<WatchItem> items = new ArrayList<>();
        if (jsonResponse == null || jsonResponse.isBlank()) {
            return items;
        }
        try {
            JsonNode root = objectMapper.readTree(jsonResponse);
            JsonNode mediaNode = root.path("data").path("Page").path("media");
            if (mediaNode.isArray()) {
                for (JsonNode node : mediaNode) {
                    WatchItem item = new WatchItem();
                    item.setMediaType(MediaType.ANIME);
                    item.setStatus(WatchStatus.NOT_COMPLETE);

                    // Title: prefer romaji -> english -> native
                    JsonNode titleNode = node.path("title");
                    String romaji = titleNode.path("romaji").asText(null);
                    String english = titleNode.path("english").asText(null);
                    String nativeTitle = titleNode.path("native").asText(null);
                    String title = (romaji != null && !romaji.isBlank() && !"null".equalsIgnoreCase(romaji)) ? romaji
                            : ((english != null && !english.isBlank() && !"null".equalsIgnoreCase(english)) ? english
                            : (nativeTitle != null && !nativeTitle.isBlank() && !"null".equalsIgnoreCase(nativeTitle) ? nativeTitle : ""));
                    item.setTitle(title);

                    // Synopsis
                    String description = node.path("description").asText(null);
                    if (description != null && !description.isBlank() && !"null".equalsIgnoreCase(description)) {
                        description = description.replaceAll("<[^>]*>", "").trim();
                        item.setSynopsis(description);
                    }

                    // Episodes
                    JsonNode epNode = node.get("episodes");
                    if (epNode != null && !epNode.isNull() && epNode.asInt(0) > 0) {
                        item.setTotalEpisodes(epNode.asInt());
                    } else {
                        item.setTotalEpisodes(1);
                    }
                    item.setWatchedEpisodes(0);

                    // Duration
                    JsonNode durNode = node.get("duration");
                    if (durNode != null && !durNode.isNull() && durNode.asInt(0) > 0) {
                        item.setAvgDurationMin(durNode.asInt());
                    } else {
                        item.setAvgDurationMin(24);
                    }

                    // Poster URL
                    String posterUrl = node.path("coverImage").path("large").asText(null);
                    if (posterUrl == null || posterUrl.isBlank() || "null".equalsIgnoreCase(posterUrl)) {
                        posterUrl = node.path("coverImage").path("medium").asText(null);
                    }
                    if (posterUrl != null && !posterUrl.isBlank() && !"null".equalsIgnoreCase(posterUrl)) {
                        item.setPosterUrl(posterUrl);
                    }

                    items.add(item);
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to parse AniList API response: " + e.getMessage());
        }
        return items;
    }

    // ==========================================
    // Anime Combined: AniList (Primary) -> Jikan (Fallback)
    // ==========================================

    public List<WatchItem> searchAnimeWithFallback(String query) {
        lastError = null;
        if (query == null || query.trim().isEmpty()) {
            return List.of();
        }

        // 1. Coba AniList dulu (primary)
        List<WatchItem> aniListResults = searchAnimeAniList(query);
        if (aniListResults != null && !aniListResults.isEmpty()) {
            lastError = null;
            return aniListResults;
        }

        String aniListError = lastError;

        // 2. Fallback ke Jikan API jika AniList gagal/kosong
        List<WatchItem> jikanResults = searchAnime(query);
        if (jikanResults != null && !jikanResults.isEmpty()) {
            lastError = null;
            return jikanResults;
        }

        String jikanError = lastError;
        if (aniListError != null && jikanError != null) {
            lastError = "AniList (" + aniListError + ") & Jikan (" + jikanError + ") gagal.";
        } else if (jikanError != null) {
            lastError = jikanError;
        } else if (aniListError != null) {
            lastError = aniListError;
        } else {
            lastError = null;
        }

        return List.of();
    }

    // ==========================================
    // Movie & Series: OMDb API (2-Step Search)
    // ==========================================

    public List<WatchItem> searchMovieOrSeries(String query) {
        return searchMovieOrSeries(query, (MediaType) null);
    }

    public List<WatchItem> searchMovieOrSeries(String query, String type) {
        MediaType mediaType = null;
        if ("series".equalsIgnoreCase(type)) {
            mediaType = MediaType.SERIES;
        } else if ("movie".equalsIgnoreCase(type)) {
            mediaType = MediaType.MOVIE;
        }
        return searchMovieOrSeries(query, mediaType);
    }

    public List<WatchItem> searchMovieOrSeries(String query, MediaType mediaType) {
        lastError = null;
        if (query == null || query.trim().isEmpty()) {
            return List.of();
        }

        String encodedQuery = URLEncoder.encode(query.trim(), StandardCharsets.UTF_8);
        StringBuilder urlBuilder = new StringBuilder(OMDB_BASE_URL)
                .append("?s=").append(encodedQuery)
                .append("&apikey=").append(OMDB_API_KEY);

        if (mediaType == MediaType.MOVIE) {
            urlBuilder.append("&type=movie");
        } else if (mediaType == MediaType.SERIES) {
            urlBuilder.append("&type=series");
        }

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(urlBuilder.toString()))
                    .timeout(Duration.ofSeconds(15))
                    .header("Accept", "application/json")
                    .header("User-Agent", USER_AGENT)
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                lastError = "OMDb API HTTP Error: " + response.statusCode();
                System.err.println(lastError);
                return List.of();
            }

            JsonNode root = objectMapper.readTree(response.body());
            if (root.has("Response") && "False".equalsIgnoreCase(root.path("Response").asText())) {
                String error = root.path("Error").asText("Movie not found!");
                if (!"Movie not found!".equalsIgnoreCase(error)) {
                    lastError = error;
                }
                return List.of();
            }

            JsonNode searchArray = root.path("Search");
            if (!searchArray.isArray() || searchArray.isEmpty()) {
                return List.of();
            }

            List<WatchItem> results = new ArrayList<>();
            int count = 0;
            for (JsonNode itemNode : searchArray) {
                if (count >= 5) break;
                count++;

                String imdbId = itemNode.path("imdbID").asText(null);
                WatchItem detailedItem = null;
                if (imdbId != null && !imdbId.isBlank()) {
                    detailedItem = fetchOmdbDetail(imdbId, mediaType);
                }

                if (detailedItem != null) {
                    results.add(detailedItem);
                } else {
                    WatchItem basicItem = parseSingleOmdbNode(itemNode, mediaType);
                    if (basicItem != null) {
                        results.add(basicItem);
                    }
                }
            }

            return results;
        } catch (IOException e) {
            lastError = "OMDb connect timed out / Jaringan terputus (" + e.getMessage() + ")";
            System.err.println("OMDb API Request failed: " + e.getMessage());
            return List.of();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            lastError = "Request OMDb dibatalkan: " + e.getMessage();
            return List.of();
        } catch (Exception e) {
            lastError = "OMDb error: " + e.getMessage();
            return List.of();
        }
    }

    public WatchItem fetchOmdbDetail(String imdbId, MediaType fallbackType) {
        if (imdbId == null || imdbId.isBlank()) {
            return null;
        }
        String detailUrl = OMDB_BASE_URL + "?i=" + URLEncoder.encode(imdbId.trim(), StandardCharsets.UTF_8) + "&apikey=" + OMDB_API_KEY;
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(detailUrl))
                    .timeout(Duration.ofSeconds(10))
                    .header("Accept", "application/json")
                    .header("User-Agent", USER_AGENT)
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                JsonNode root = objectMapper.readTree(response.body());
                if (!root.has("Response") || !"False".equalsIgnoreCase(root.path("Response").asText())) {
                    return parseSingleOmdbNode(root, fallbackType);
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to fetch OMDb detail for " + imdbId + ": " + e.getMessage());
        }
        return null;
    }

    public List<WatchItem> parseOmdbJson(String jsonResponse) {
        List<WatchItem> items = new ArrayList<>();
        if (jsonResponse == null || jsonResponse.isBlank()) {
            return items;
        }
        try {
            JsonNode root = objectMapper.readTree(jsonResponse);
            if (root.has("Response") && "False".equalsIgnoreCase(root.path("Response").asText())) {
                return items;
            }
            if (root.has("Search") && root.path("Search").isArray()) {
                for (JsonNode node : root.path("Search")) {
                    WatchItem item = parseSingleOmdbNode(node, null);
                    if (item != null) {
                        items.add(item);
                    }
                }
            } else if (root.has("Title")) {
                WatchItem item = parseSingleOmdbNode(root, null);
                if (item != null) {
                    items.add(item);
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to parse OMDb JSON: " + e.getMessage());
        }
        return items;
    }

    public WatchItem parseSingleOmdbNode(JsonNode node, MediaType fallbackType) {
        if (node == null || node.isMissingNode() || node.isNull()) {
            return null;
        }
        WatchItem item = new WatchItem();
        item.setStatus(WatchStatus.NOT_COMPLETE);
        item.setWatchedEpisodes(0);

        String title = node.path("Title").asText("");
        item.setTitle(title);

        String typeStr = node.path("Type").asText("");
        MediaType mediaType = fallbackType;
        if ("series".equalsIgnoreCase(typeStr)) {
            mediaType = MediaType.SERIES;
        } else if ("movie".equalsIgnoreCase(typeStr)) {
            mediaType = MediaType.MOVIE;
        } else if (mediaType == null) {
            mediaType = MediaType.MOVIE;
        }
        item.setMediaType(mediaType);
        item.setTotalEpisodes(1);

        String poster = node.path("Poster").asText(null);
        if (poster != null && !poster.equalsIgnoreCase("N/A") && !poster.isBlank()) {
            item.setPosterUrl(poster);
        }

        String plot = node.path("Plot").asText(null);
        if (plot != null && !plot.equalsIgnoreCase("N/A") && !plot.isBlank()) {
            item.setSynopsis(plot);
        }

        String runtimeStr = node.path("Runtime").asText(null);
        item.setAvgDurationMin(parseOmdbRuntime(runtimeStr, mediaType));

        return item;
    }

    public int parseOmdbRuntime(String runtimeStr, MediaType mediaType) {
        int defaultDuration = (mediaType == MediaType.SERIES) ? 45 : 90;
        if (runtimeStr == null || runtimeStr.isBlank() || runtimeStr.equalsIgnoreCase("N/A") || runtimeStr.equalsIgnoreCase("Unknown")) {
            return defaultDuration;
        }
        int minutes = parseDurationMinutes(runtimeStr);
        if (minutes == 24 && !runtimeStr.contains("24")) {
            return defaultDuration;
        }
        return minutes;
    }

    // ==========================================
    // Utility Methods
    // ==========================================

    public int parseDurationMinutes(String durationStr) {
        if (durationStr == null || durationStr.isBlank()) {
            return 24;
        }

        int hours = 0;
        int minutes = 0;

        Pattern hrPattern = Pattern.compile("(\\d+)\\s*(?:hr|hour|h)", Pattern.CASE_INSENSITIVE);
        Matcher hrMatcher = hrPattern.matcher(durationStr);
        if (hrMatcher.find()) {
            try {
                hours = Integer.parseInt(hrMatcher.group(1));
            } catch (NumberFormatException ignored) {}
        }

        Pattern minPattern = Pattern.compile("(\\d+)\\s*(?:min|minute|m)", Pattern.CASE_INSENSITIVE);
        Matcher minMatcher = minPattern.matcher(durationStr);
        if (minMatcher.find()) {
            try {
                minutes = Integer.parseInt(minMatcher.group(1));
            } catch (NumberFormatException ignored) {}
        }

        if (hours > 0 || minutes > 0) {
            return (hours * 60) + minutes;
        }

        return 24;
    }
}
