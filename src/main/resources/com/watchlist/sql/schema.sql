CREATE TABLE IF NOT EXISTS watch_items (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    title TEXT NOT NULL,
    media_type TEXT NOT NULL DEFAULT 'SERIES', -- 'MOVIE', 'SERIES', 'ANIME'
    synopsis TEXT,
    total_episodes INTEGER NOT NULL DEFAULT 1,
    watched_episodes INTEGER NOT NULL DEFAULT 0,
    avg_duration_min INTEGER NOT NULL DEFAULT 24,
    platform_name TEXT,                        -- e.g., 'Netflix', 'Crunchyroll', 'YouTube', 'Local'
    platform_url TEXT,                         -- URL or local file path
    status TEXT NOT NULL DEFAULT 'NOT_COMPLETE', -- 'NOT_COMPLETE', 'COMPLETE'
    mood_tags TEXT,                            -- Comma-separated tags, e.g., 'chill,comedy'
    reminder_at TEXT,                          -- ISO-8601 datetime string (nullable)
    poster_url TEXT,
    created_at TEXT NOT NULL,
    updated_at TEXT NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_watch_items_status ON watch_items(status);
CREATE INDEX IF NOT EXISTS idx_watch_items_platform ON watch_items(platform_name);
