package com.watchlist.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class WatchItem {
    private Integer id;
    private String title;
    private MediaType mediaType = MediaType.SERIES;
    private String synopsis;
    private int totalEpisodes = 1;
    private int watchedEpisodes = 0;
    private int avgDurationMin = 24;
    private String platformName;
    private String platformUrl;
    private WatchStatus status = WatchStatus.NOT_COMPLETE;
    private String moodTags;
    private String reminderAt;
    private String posterUrl;
    private String createdAt;
    private String updatedAt;

    public WatchItem() {
    }

    public WatchItem(Integer id, String title, MediaType mediaType, String synopsis,
                     int totalEpisodes, int watchedEpisodes, int avgDurationMin,
                     String platformName, String platformUrl, WatchStatus status,
                     String moodTags, String reminderAt, String posterUrl,
                     String createdAt, String updatedAt) {
        this.id = id;
        this.title = title;
        if (mediaType != null) this.mediaType = mediaType;
        this.synopsis = synopsis;
        this.totalEpisodes = totalEpisodes;
        this.watchedEpisodes = watchedEpisodes;
        this.avgDurationMin = avgDurationMin;
        this.platformName = platformName;
        this.platformUrl = platformUrl;
        if (status != null) this.status = status;
        this.moodTags = moodTags;
        this.reminderAt = reminderAt;
        this.posterUrl = posterUrl;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public int getRemainingEpisodes() {
        return Math.max(0, totalEpisodes - watchedEpisodes);
    }

    public int getRemainingMinutes() {
        return getRemainingEpisodes() * avgDurationMin;
    }

    public double getProgressPercent() {
        if (totalEpisodes <= 0) {
            return 0.0;
        }
        double percent = ((double) watchedEpisodes / totalEpisodes) * 100.0;
        return Math.min(100.0, Math.max(0.0, percent));
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public MediaType getMediaType() {
        return mediaType;
    }

    public void setMediaType(MediaType mediaType) {
        this.mediaType = mediaType;
    }

    public String getSynopsis() {
        return synopsis;
    }

    public void setSynopsis(String synopsis) {
        this.synopsis = synopsis;
    }

    public int getTotalEpisodes() {
        return totalEpisodes;
    }

    public void setTotalEpisodes(int totalEpisodes) {
        this.totalEpisodes = totalEpisodes;
    }

    public int getWatchedEpisodes() {
        return watchedEpisodes;
    }

    public void setWatchedEpisodes(int watchedEpisodes) {
        this.watchedEpisodes = watchedEpisodes;
    }

    public int getAvgDurationMin() {
        return avgDurationMin;
    }

    public void setAvgDurationMin(int avgDurationMin) {
        this.avgDurationMin = avgDurationMin;
    }

    public String getPlatformName() {
        return platformName;
    }

    public void setPlatformName(String platformName) {
        this.platformName = platformName;
    }

    public String getPlatformUrl() {
        return platformUrl;
    }

    public void setPlatformUrl(String platformUrl) {
        this.platformUrl = platformUrl;
    }

    public WatchStatus getStatus() {
        return status;
    }

    public void setStatus(WatchStatus status) {
        this.status = status;
    }

    public String getMoodTags() {
        return moodTags;
    }

    public void setMoodTags(String moodTags) {
        this.moodTags = moodTags;
    }

    public String getReminderAt() {
        return reminderAt;
    }

    public void setReminderAt(String reminderAt) {
        this.reminderAt = reminderAt;
    }

    public String getPosterUrl() {
        return posterUrl;
    }

    public void setPosterUrl(String posterUrl) {
        this.posterUrl = posterUrl;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return "WatchItem{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", mediaType=" + mediaType +
                ", synopsis='" + synopsis + '\'' +
                ", totalEpisodes=" + totalEpisodes +
                ", watchedEpisodes=" + watchedEpisodes +
                ", avgDurationMin=" + avgDurationMin +
                ", platformName='" + platformName + '\'' +
                ", platformUrl='" + platformUrl + '\'' +
                ", status=" + status +
                ", moodTags='" + moodTags + '\'' +
                ", reminderAt='" + reminderAt + '\'' +
                ", posterUrl='" + posterUrl + '\'' +
                ", createdAt='" + createdAt + '\'' +
                ", updatedAt='" + updatedAt + '\'' +
                '}';
    }
}
