package com.watchlist.repository;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;

public class DatabaseManager {
    static {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException ignored) {
        }
    }

    private final String jdbcUrl;
    private Connection sharedMemoryConnection;

    public DatabaseManager() {
        this(getDefaultJdbcUrl());
    }

    public DatabaseManager(String jdbcUrl) {
        this.jdbcUrl = jdbcUrl;
        initDatabase();
    }

    private static String getDefaultJdbcUrl() {
        String userHome = System.getProperty("user.home");
        File dir = new File(userHome, ".watchlist");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        File dbFile = new File(dir, "watchlist.db");
        return "jdbc:sqlite:" + dbFile.getAbsolutePath();
    }

    private void initDatabase() {
        if (!jdbcUrl.contains(":memory:")) {
            // Ensure parent directory exists if using a file path
            String prefix = "jdbc:sqlite:";
            if (jdbcUrl.startsWith(prefix)) {
                String path = jdbcUrl.substring(prefix.length());
                File file = new File(path);
                File parent = file.getParentFile();
                if (parent != null && !parent.exists()) {
                    parent.mkdirs();
                }
            }
        } else {
            // For in-memory database, keep a persistent connection open so schema survives
            try {
                this.sharedMemoryConnection = DriverManager.getConnection(jdbcUrl);
            } catch (SQLException e) {
                throw new RuntimeException("Failed to open shared in-memory connection", e);
            }
        }

        try (Connection conn = getConnection()) {
            applySchema(conn);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialize database schema", e);
        }
    }

    public Connection getConnection() throws SQLException {
        if (sharedMemoryConnection != null && !sharedMemoryConnection.isClosed()) {
            executePragmas(sharedMemoryConnection);
            // Return proxy that ignores close() so subsequent calls keep tables intact
            return (Connection) Proxy.newProxyInstance(
                    Connection.class.getClassLoader(),
                    new Class<?>[]{Connection.class},
                    new InvocationHandler() {
                        @Override
                        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                            if ("close".equals(method.getName())) {
                                return null;
                            }
                            if ("isClosed".equals(method.getName())) {
                                return false;
                            }
                            return method.invoke(sharedMemoryConnection, args);
                        }
                    }
            );
        }

        Connection conn = DriverManager.getConnection(jdbcUrl);
        executePragmas(conn);
        return conn;
    }

    private void executePragmas(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA journal_mode=WAL;");
            stmt.execute("PRAGMA foreign_keys=ON;");
        }
    }

    private void applySchema(Connection conn) throws SQLException {
        InputStream is = getClass().getResourceAsStream("/com/watchlist/sql/schema.sql");
        if (is == null) {
            throw new IllegalStateException("schema.sql not found in classpath under /com/watchlist/sql/schema.sql");
        }

        String sql;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            sql = reader.lines().collect(Collectors.joining("\n"));
        } catch (Exception e) {
            throw new RuntimeException("Failed to read schema.sql", e);
        }

        String[] statements = sql.split(";");
        try (Statement stmt = conn.createStatement()) {
            for (String statementSql : statements) {
                String trimmed = statementSql.trim();
                if (!trimmed.isEmpty()) {
                    stmt.execute(trimmed);
                }
            }
        }
    }

    public String getJdbcUrl() {
        return jdbcUrl;
    }
}
