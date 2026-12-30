package com.oibsip.reservation.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class DBConnection {

    private static final Path DATABASE_DIRECTORY = Paths.get("data");
    private static final Path DATABASE_FILE = DATABASE_DIRECTORY.resolve("reservation.db");
    private static final String URL = "jdbc:sqlite:" + DATABASE_FILE;

    private DBConnection() {
    }

    public static Connection getConnection() throws SQLException {
        try {
            Files.createDirectories(DATABASE_DIRECTORY);
        } catch (java.io.IOException exception) {
            throw new SQLException("Unable to create the database directory: " + DATABASE_DIRECTORY, exception);
        }

        Connection connection = DriverManager.getConnection(URL);
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        } catch (SQLException exception) {
            connection.close();
            throw exception;
        }

        return connection;
    }

    public static void initializeDatabase() throws SQLException {
        try (Connection connection = getConnection(); Statement statement = connection.createStatement()) {
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS USERS (
                        user_id INTEGER PRIMARY KEY AUTOINCREMENT,
                        username TEXT NOT NULL UNIQUE,
                        password_hash TEXT NOT NULL
                    )
                    """);

            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS TRAINS (
                        train_number INTEGER PRIMARY KEY,
                        train_name TEXT NOT NULL,
                        source TEXT NOT NULL,
                        destination TEXT NOT NULL
                    )
                    """);

            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS RESERVATIONS (
                        pnr TEXT PRIMARY KEY,
                        passenger_name TEXT NOT NULL,
                        train_number INTEGER NOT NULL,
                        class_type TEXT NOT NULL,
                        journey_date TEXT NOT NULL,
                        source TEXT NOT NULL,
                        destination TEXT NOT NULL,
                        FOREIGN KEY (train_number) REFERENCES TRAINS(train_number)
                    )
                    """);

            insertSampleTrain(connection, 1001, "Sample Express", "Mumbai", "Pune");
            insertSampleTrain(connection, 1002, "Development Intercity", "Delhi", "Jaipur");
            insertSampleTrain(connection, 1003, "Testing Superfast", "Chennai", "Bengaluru");
        }
    }

    private static void insertSampleTrain(
            Connection connection,
            int trainNumber,
            String trainName,
            String source,
            String destination) throws SQLException {
        String sql = """
                INSERT OR IGNORE INTO TRAINS (train_number, train_name, source, destination)
                VALUES (?, ?, ?, ?)
                """;
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, trainNumber);
            preparedStatement.setString(2, trainName);
            preparedStatement.setString(3, source);
            preparedStatement.setString(4, destination);
            preparedStatement.executeUpdate();
        }
    }

}
