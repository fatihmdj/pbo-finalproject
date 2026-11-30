package com.watchlist.repository;

import com.watchlist.model.MediaType;
import com.watchlist.model.WatchItem;
import com.watchlist.model.WatchStatus;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class WatchItemRepository {
    private final DatabaseManager databaseManager;

    public WatchItemRepository(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    private String getCurrentTimestamp() {
        return LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }

    public WatchItem save(WatchItem item) {
        String sql = "INSERT INTO watch_items (title, media_type, synopsis, total_episodes, watched_episodes, " +
                "avg_duration_min, platform_name, platform_url, status, mood_tags, reminder_at, poster_url, " +
                "created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        String now = getCurrentTimestamp();
        if (item.getCreatedAt() == null || item.getCreatedAt().isBlank()) {
            item.setCreatedAt(now);
        }
        item.setUpdatedAt(now);

        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, item.getTitle());
            ps.setString(2, item.getMediaType() != null ? item.getMediaType().name() : MediaType.SERIES.name());
            ps.setString(3, item.getSynopsis());
            ps.setInt(4, item.getTotalEpisodes());
            ps.setInt(5, item.getWatchedEpisodes());
            ps.setInt(6, item.getAvgDurationMin());
            ps.setString(7, item.getPlatformName());
            ps.setString(8, item.getPlatformUrl());
            ps.setString(9, item.getStatus() != null ? item.getStatus().name() : WatchStatus.NOT_COMPLETE.name());
            ps.setString(10, item.getMoodTags());
            ps.setString(11, item.getReminderAt());
            ps.setString(12, item.getPosterUrl());
            ps.setString(13, item.getCreatedAt());
            ps.setString(14, item.getUpdatedAt());

            int affectedRows = ps.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating watch item failed, no rows affected.");
            }

            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    item.setId(generatedKeys.getInt(1));
                }
            }
            return item;
        } catch (SQLException e) {
            throw new RuntimeException("Error saving WatchItem: " + item.getTitle(), e);
        }
    }

    public WatchItem update(WatchItem item) {
        if (item.getId() == null) {
            throw new IllegalArgumentException("Cannot update an item without ID.");
        }

        String sql = "UPDATE watch_items SET title = ?, media_type = ?, synopsis = ?, total_episodes = ?, " +
                "watched_episodes = ?, avg_duration_min = ?, platform_name = ?, platform_url = ?, status = ?, " +
                "mood_tags = ?, reminder_at = ?, poster_url = ?, updated_at = ? WHERE id = ?";

        String now = getCurrentTimestamp();
        item.setUpdatedAt(now);

        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, item.getTitle());
            ps.setString(2, item.getMediaType() != null ? item.getMediaType().name() : MediaType.SERIES.name());
            ps.setString(3, item.getSynopsis());
            ps.setInt(4, item.getTotalEpisodes());
            ps.setInt(5, item.getWatchedEpisodes());
            ps.setInt(6, item.getAvgDurationMin());
            ps.setString(7, item.getPlatformName());
            ps.setString(8, item.getPlatformUrl());
            ps.setString(9, item.getStatus() != null ? item.getStatus().name() : WatchStatus.NOT_COMPLETE.name());
            ps.setString(10, item.getMoodTags());
            ps.setString(11, item.getReminderAt());
            ps.setString(12, item.getPosterUrl());
            ps.setString(13, item.getUpdatedAt());
            ps.setInt(14, item.getId());

            ps.executeUpdate();
            return item;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating WatchItem id=" + item.getId(), e);
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM watch_items WHERE id = ?";
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting WatchItem id=" + id, e);
        }
    }

    public WatchItem findById(int id) {
        String sql = "SELECT * FROM watch_items WHERE id = ?";
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("Error finding WatchItem id=" + id, e);
        }
    }

    public List<WatchItem> findAll(WatchStatus statusFilter, String searchKeyword, String platformFilter) {
        return findAll(statusFilter, null, searchKeyword, platformFilter);
    }

    public List<WatchItem> findAll(WatchStatus statusFilter, MediaType typeFilter, String searchKeyword, String platformFilter) {
        StringBuilder sql = new StringBuilder("SELECT * FROM watch_items WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (statusFilter != null) {
            sql.append(" AND status = ?");
            params.add(statusFilter.name());
        }

        if (typeFilter != null) {
            sql.append(" AND media_type = ?");
            params.add(typeFilter.name());
        }

        if (searchKeyword != null && !searchKeyword.trim().isEmpty()) {
            sql.append(" AND (LOWER(title) LIKE ? OR LOWER(synopsis) LIKE ? OR LOWER(mood_tags) LIKE ?)");
            String keywordPattern = "%" + searchKeyword.trim().toLowerCase() + "%";
            params.add(keywordPattern);
            params.add(keywordPattern);
            params.add(keywordPattern);
        }

        if (platformFilter != null && !platformFilter.trim().isEmpty()) {
            sql.append(" AND platform_name = ?");
            params.add(platformFilter.trim());
        }

        sql.append(" ORDER BY id DESC");

        List<WatchItem> items = new ArrayList<>();
        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(mapRow(rs));
                }
            }
            return items;
        } catch (SQLException e) {
            throw new RuntimeException("Error executing findAll query", e);
        }
    }

    public void incrementEpisode(int id) {
        WatchItem item = findById(id);
        if (item == null) return;
        int newEpisodes = Math.min(item.getTotalEpisodes(), item.getWatchedEpisodes() + 1);
        item.setWatchedEpisodes(newEpisodes);
        if (newEpisodes >= item.getTotalEpisodes()) {
            item.setStatus(WatchStatus.COMPLETE);
        }
        update(item);
    }

    public void decrementEpisode(int id) {
        WatchItem item = findById(id);
        if (item == null) return;
        int newEpisodes = Math.max(0, item.getWatchedEpisodes() - 1);
        item.setWatchedEpisodes(newEpisodes);
        if (newEpisodes < item.getTotalEpisodes()) {
            item.setStatus(WatchStatus.NOT_COMPLETE);
        }
        update(item);
    }

    public WatchItem getRandomPlanToWatch(Integer maxMinutes, String moodTag) {
        return getRandomUnfinished(maxMinutes, moodTag);
    }

    public WatchItem getRandomUnfinished(Integer maxMinutes, String moodTag) {
        StringBuilder sql = new StringBuilder("SELECT * FROM watch_items WHERE status = 'NOT_COMPLETE'");
        List<Object> params = new ArrayList<>();

        if (maxMinutes != null && maxMinutes > 0) {
            sql.append(" AND avg_duration_min <= ?");
            params.add(maxMinutes);
        }

        if (moodTag != null && !moodTag.trim().isEmpty()) {
            sql.append(" AND LOWER(mood_tags) LIKE ?");
            params.add("%" + moodTag.trim().toLowerCase() + "%");
        }

        sql.append(" ORDER BY RANDOM() LIMIT 1");

        try (Connection conn = databaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("Error querying getRandomUnfinished", e);
        }
    }

    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();

        String minutesSql = "SELECT " +
                "SUM(CASE WHEN status = 'NOT_COMPLETE' THEN MAX(0, total_episodes - watched_episodes) * avg_duration_min ELSE 0 END) AS total_backlog_minutes, " +
                "SUM(CASE WHEN status = 'COMPLETE' THEN watched_episodes * avg_duration_min ELSE 0 END) AS total_completed_minutes " +
                "FROM watch_items";

        String countsSql = "SELECT status, COUNT(*) AS cnt FROM watch_items GROUP BY status";

        try (Connection conn = databaseManager.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(minutesSql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    stats.put("totalBacklogMinutes", rs.getLong("total_backlog_minutes"));
                    stats.put("totalCompletedMinutes", rs.getLong("total_completed_minutes"));
                } else {
                    stats.put("totalBacklogMinutes", 0L);
                    stats.put("totalCompletedMinutes", 0L);
                }
            }

            int notCompleteCount = 0;
            int completeCount = 0;

            try (PreparedStatement ps = conn.prepareStatement(countsSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String st = rs.getString("status");
                    int cnt = rs.getInt("cnt");
                    if (st != null) {
                        String upper = st.toUpperCase();
                        if ("COMPLETE".equals(upper) || "COMPLETED".equals(upper)) {
                            completeCount += cnt;
                        } else {
                            notCompleteCount += cnt;
                        }
                    }
                }
            }

            stats.put("notCompleteCount", notCompleteCount);
            stats.put("completeCount", completeCount);
            // Backward compatibility keys if needed
            stats.put("planToWatchCount", notCompleteCount);
            stats.put("watchingCount", 0);
            stats.put("onHoldCount", 0);
            stats.put("completedCount", completeCount);

            return stats;
        } catch (SQLException e) {
            throw new RuntimeException("Error calculating dashboard stats", e);
        }
    }

    private WatchItem mapRow(ResultSet rs) throws SQLException {
        WatchItem item = new WatchItem();
        item.setId(rs.getInt("id"));
        item.setTitle(rs.getString("title"));

        String mediaTypeStr = rs.getString("media_type");
        if (mediaTypeStr != null) {
            try {
                item.setMediaType(MediaType.valueOf(mediaTypeStr.toUpperCase()));
            } catch (IllegalArgumentException ignored) {}
        }

        item.setSynopsis(rs.getString("synopsis"));
        item.setTotalEpisodes(rs.getInt("total_episodes"));
        item.setWatchedEpisodes(rs.getInt("watched_episodes"));
        item.setAvgDurationMin(rs.getInt("avg_duration_min"));
        item.setPlatformName(rs.getString("platform_name"));
        item.setPlatformUrl(rs.getString("platform_url"));

        String statusStr = rs.getString("status");
        if (statusStr != null) {
            String upper = statusStr.toUpperCase();
            if ("COMPLETED".equals(upper) || "COMPLETE".equals(upper)) {
                item.setStatus(WatchStatus.COMPLETE);
            } else {
                item.setStatus(WatchStatus.NOT_COMPLETE);
            }
        }

        item.setMoodTags(rs.getString("mood_tags"));
        item.setReminderAt(rs.getString("reminder_at"));
        item.setPosterUrl(rs.getString("poster_url"));
        item.setCreatedAt(rs.getString("created_at"));
        item.setUpdatedAt(rs.getString("updated_at"));

        return item;
    }
}
