package com.oibsip.reservation.database;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DBConnectionTest {

    @BeforeAll
    static void initializeDatabase() throws SQLException {
        DBConnection.initializeDatabase();
    }

    @Test
    void enablesForeignKeysAndCreatesRequiredTables() throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement()) {
            try (ResultSet pragma = statement.executeQuery("PRAGMA foreign_keys")) {
                pragma.next();
                assertEquals(1, pragma.getInt(1));
            }

            Set<String> tables = new HashSet<>();
            try (ResultSet resultSet = statement.executeQuery(
                    "SELECT name FROM sqlite_master WHERE type = 'table'")) {
                while (resultSet.next()) {
                    tables.add(resultSet.getString("name"));
                }
            }

            assertTrue(tables.contains("USERS"));
            assertTrue(tables.contains("TRAINS"));
            assertTrue(tables.contains("RESERVATIONS"));
        }
    }
}
