package com.jitsu.booking.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.SQLException;

public class DatabaseConfig {
    //fixed for demo only
    private static final String DB_URL = "jdbc:mysql://localhost:3306/jitsu_booking_db";
    private static final String USER = "jitsu_user";
    private static final String PASSWORD = "your_strong_user_password";

    private static final int MAX_POOL_SIZE = 10;
    private static final int MIN_IDLE_CONNECTIONS = 5;
    private static final long CONNECTION_TIMEOUT_MS = 30000; // 30 seconds
    private static final long IDLE_TIMEOUT_MS = 600000;      // 10 minutes
    private static final long MAX_LIFETIME_MS = 1800000;

    private static final HikariDataSource dataSource;
    static {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(DB_URL);
        config.setUsername(USER);
        config.setPassword(PASSWORD);



        // Pool-specific settings for performance and reliability
        config.setMaximumPoolSize(MAX_POOL_SIZE);
        config.setMinimumIdle(MIN_IDLE_CONNECTIONS);
        config.setConnectionTimeout(CONNECTION_TIMEOUT_MS);
        config.setIdleTimeout(IDLE_TIMEOUT_MS);
        config.setMaxLifetime(MAX_LIFETIME_MS);

        dataSource = new HikariDataSource(config);
    }


    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }
}
