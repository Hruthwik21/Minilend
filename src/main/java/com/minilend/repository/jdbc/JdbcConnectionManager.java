package com.minilend.repository.jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Thin wrapper around DriverManager for obtaining PostgreSQL connections.
 * Reads config from environment variables so credentials never live in
 * source control:
 *
 *   MINILEND_DB_URL       e.g. jdbc:postgresql://localhost:5432/minilend
 *   MINILEND_DB_USER
 *   MINILEND_DB_PASSWORD
 */
public final class JdbcConnectionManager {

    private static final String DEFAULT_URL = "jdbc:postgresql://localhost:5432/minilend";

    private JdbcConnectionManager() {
    }

    public static Connection getConnection() throws SQLException {
        String url = System.getenv().getOrDefault("MINILEND_DB_URL", DEFAULT_URL);
        String user = System.getenv().getOrDefault("MINILEND_DB_USER", "postgres");
        String password = System.getenv().getOrDefault("MINILEND_DB_PASSWORD", "postgres");

        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("PostgreSQL JDBC driver not found on classpath", e);
        }

        return DriverManager.getConnection(url, user, password);
    }
}
