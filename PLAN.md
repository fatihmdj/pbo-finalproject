\# Project Plan: Local JavaFX WatchList Desktop App (SQLite Edition)



\## 1. Overview \& Tech Stack

Build a local-first, offline-capable desktop application in Java to track movies, series, and anime watchlists with time-awareness analytics and native OS reminders.

\- \*\*Language \& Runtime:\*\* Java 21+ (or Java 25 LTS)

\- \*\*UI Framework:\*\* JavaFX (FXML + CSS for modern dark/light theme styling)

\- \*\*Build Tool:\*\* Maven (`pom.xml`)

\- \*\*Primary Storage (Embedded DB):\*\* SQLite via `org.xerial:sqlite-jdbc`

\- \*\*HTTP \& JSON:\*\* Built-in `java.net.http.HttpClient` + Jackson (`com.fasterxml.jackson.core:jackson-databind`)

\- \*\*External APIs:\*\* Jikan REST API v4 (no auth required for anime) and TMDB API v3 (optional API key via local `config.properties` for movies/TV)



\---



\## 2. SQLite Database Design \& Storage Strategy

\- \*\*Database File Path:\*\* Store at `System.getProperty("user.home") + "/.watchlist/watchlist.db"` (auto-create directory on startup) so data persists safely across Maven builds and app restarts.

\- \*\*SQLite Configuration:\*\* Enable Write-Ahead Logging (`PRAGMA journal\_mode=WAL;`) and foreign keys on connection initialization for better concurrency and crash safety.

\- \*\*Date/Time Format:\*\* Store all timestamps as ISO-8601 strings (`YYYY-MM-DDTHH:MM:SS`).



\### Database Schema (`schema.sql`)

```sql

CREATE TABLE IF NOT EXISTS watch\_items (

&#x20;   id INTEGER PRIMARY KEY AUTOINCREMENT,

&#x20;   title TEXT NOT NULL,

&#x20;   media\_type TEXT NOT NULL DEFAULT 'SERIES', -- 'MOVIE', 'SERIES', 'ANIME'

&#x20;   synopsis TEXT,

&#x20;   total\_episodes INTEGER NOT NULL DEFAULT 1,

&#x20;   watched\_episodes INTEGER NOT NULL DEFAULT 0,

&#x20;   avg\_duration\_min INTEGER NOT NULL DEFAULT 24,

&#x20;   platform\_name TEXT,                        -- e.g., 'Netflix', 'Crunchyroll', 'YouTube', 'Local'

&#x20;   platform\_url TEXT,                         -- URL or local file path

&#x20;   status TEXT NOT NULL DEFAULT 'PLAN\_TO\_WATCH', -- 'PLAN\_TO\_WATCH', 'WATCHING', 'ON\_HOLD', 'COMPLETED'

&#x20;   mood\_tags TEXT,                            -- Comma-separated tags, e.g., 'chill,comedy'

&#x20;   reminder\_at TEXT,                          -- ISO-8601 datetime string (nullable)

&#x20;   poster\_url TEXT,

&#x20;   created\_at TEXT NOT NULL,

&#x20;   updated\_at TEXT NOT NULL

);



CREATE INDEX IF NOT EXISTS idx\_watch\_items\_status ON watch\_items(status);

CREATE INDEX IF NOT EXISTS idx\_watch\_items\_platform ON watch\_items(platform\_name);

```



\---



\## 3. Architecture (Clean Layered Structure)

Organize packages under `com.watchlist`:

\- `model/`:

&#x20; - `WatchItem`: POJO/Record mapping directly to the `watch\_items` table, including helper methods like `getRemainingEpisodes()` and `getRemainingMinutes()`.

&#x20; - `MediaType` \& `WatchStatus`: Enums matching database string constants.

\- `repository/`:

&#x20; - `DatabaseManager`: Manages SQLite JDBC connections, configures `PRAGMA journal\_mode=WAL`, and executes initial DDL schema migration on startup.

&#x20; - `WatchItemRepository`: Implements parameterized SQL queries (`PreparedStatement`) for CRUD, search/filtering, `+1 episode` atomic updates, dashboard SQL aggregations (`SUM`), and SQL-based random selection.

\- `service/`:

&#x20; - `MetadataApiService`: Async API client (`CompletableFuture`) for Jikan API v4 and TMDB API v3 to auto-fill title, synopsis, episode count, duration, and poster URL.

&#x20; - `ReminderService`: Background scheduler (`ScheduledExecutorService`) querying SQLite for due `reminder\_at` timestamps and firing native notifications via `java.awt.SystemTray`.

&#x20; - `BackupService`: Optional JSON/CSV export and import utility for manual user backups.

\- `controller/` \& `view/`:

&#x20; - JavaFX controllers and FXML layouts: Main Dashboard (with live summary cards, filter bar, and table/card list), Add/Edit Dialog (with API Auto-Fill search), and Random "Gacha" Picker Modal.



\---



\## 4. Core Features \& SQL-Backed Logic

1\. \*\*CRUD \& Quick Progress Tracking:\*\*

&#x20;  - Manage items across `PLAN\_TO\_WATCH`, `WATCHING`, `ON\_HOLD`, and `COMPLETED`.

&#x20;  - `+1 Episode` action updates `watched\_episodes` in SQLite and automatically flips `status` to `COMPLETED` when `watched\_episodes == total\_episodes`.

2\. \*\*Time-Awareness Engine:\*\*

&#x20;  - Per-item remaining time: `(total\_episodes - watched\_episodes) \* avg\_duration\_min`.

&#x20;  - Global dashboard metrics queried directly via SQLite `SUM(...)`: total backlog watch hours and total completed watch hours.

3\. \*\*Smart Random Picker ("Gacha"):\*\*

&#x20;  - Filter `PLAN\_TO\_WATCH` items by max available time and mood tag directly in SQLite:

&#x20;    `SELECT \* FROM watch\_items WHERE status = 'PLAN\_TO\_WATCH' AND avg\_duration\_min <= ? ORDER BY RANDOM() LIMIT 1;`

4\. \*\*Platform Launcher:\*\*

&#x20;  - Open `platform\_url` in the default browser or local media player via `java.awt.Desktop`.

5\. \*\*Desktop Reminders:\*\*

&#x20;  - Periodic background check (every 60 seconds) for items where `reminder\_at <= current\_time`, triggering a `SystemTray` notification and clearing/marking the reminder as fired.



\---



\## 5. Phased Execution Plan for Agent

\- \*\*Phase 1 (Foundation \& SQLite Layer):\*\* Initialize Maven project with JavaFX, `sqlite-jdbc`, Jackson, and JUnit 5. Implement `WatchItem`, `DatabaseManager` (auto-creating `\~/.watchlist/watchlist.db` and running `schema.sql`), and `WatchItemRepository` with full unit tests (using an in-memory SQLite DB `jdbc:sqlite::memory:` for tests).

\- \*\*Phase 2 (Core JavaFX UI \& Time Analytics):\*\* Build the main JavaFX dashboard with status filter tabs, search bar, platform filter, `+1 Ep` quick action, and real-time backlog duration summary cards.

\- \*\*Phase 3 (API Auto-Fill Integration):\*\* Implement `MetadataApiService` starting with Jikan API v4 (no API key needed) and optional TMDB v3 support, wired to the Add/Edit item dialog via non-blocking `CompletableFuture` + `Platform.runLater()`.

\- \*\*Phase 4 (Gacha Picker, SystemTray Reminders \& JSON Backup):\*\* Implement the SQLite-backed Random Picker modal, `ScheduledExecutorService` + `SystemTray` desktop notifications, and JSON export/import backup.

