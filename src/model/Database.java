package model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {
    private static final String HOST = env("DB_HOST", "localhost");
    private static final String PORT = env("DB_PORT", "8889");
    private static final String USER = env("DB_USER", "root");
    private static final String PASS = env("DB_PASS", "root");
    private static final String NAME = "db_ecowarrior";
    private static final String OPTIONS = "?useSSL=false&allowPublicKeyRetrieval=true";

    private boolean ready;

    private static String env(String key, String fallback) {
        String value = System.getenv(key);
        return value == null || value.isEmpty() ? fallback : value;
    }

    public Connection connect() throws SQLException {
        String server = "jdbc:mysql://" + HOST + ":" + PORT + "/";
        if (!ready) {
            try (Connection c = DriverManager.getConnection(server + OPTIONS, USER, PASS);
                 Statement st = c.createStatement()) {
                st.executeUpdate("CREATE DATABASE IF NOT EXISTS " + NAME);
            }
            try (Connection c = DriverManager.getConnection(server + NAME + OPTIONS, USER, PASS);
                 Statement st = c.createStatement()) {
                st.executeUpdate("CREATE TABLE IF NOT EXISTS tachievement ("
                        + "username VARCHAR(50) NOT NULL, "
                        + "destroyer INT NOT NULL DEFAULT 0, "
                        + "fire INT NOT NULL DEFAULT 0, "
                        + "achievement INT NOT NULL DEFAULT 0)");
            }
            ready = true;
        }
        return DriverManager.getConnection(server + NAME + OPTIONS, USER, PASS);
    }
}
