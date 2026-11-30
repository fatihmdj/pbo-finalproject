package com.watchlist.model;

public enum WatchStatus {
    NOT_COMPLETE("Not Complete"),
    COMPLETE("Complete");

    private final String displayName;

    WatchStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
