package com.oibsip.reservation.dao;

import com.oibsip.reservation.database.DBConnection;
import com.oibsip.reservation.model.User;
import com.oibsip.reservation.util.PasswordHasher;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    public boolean createUser(String username, String plainTextPassword) throws SQLException {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username must not be blank");
        }

        String passwordHash = PasswordHasher.hash(plainTextPassword);
        String sql = "INSERT INTO USERS (username, password_hash) VALUES (?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username.trim());
            statement.setString(2, passwordHash);
            return statement.executeUpdate() == 1;
        }
    }

    public User findByUsername(String username) throws SQLException {
        String sql = "SELECT user_id, username, password_hash FROM USERS WHERE username = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return new User(
                            resultSet.getInt("user_id"),
                            resultSet.getString("username"),
                            resultSet.getString("password_hash"));
                }
                return null;
            }
        }
    }

    public boolean verifyPassword(String username, String suppliedPassword) throws SQLException {
        if (suppliedPassword == null) {
            return false;
        }
        char[] password = suppliedPassword.toCharArray();
        try {
            return verifyPassword(username, password);
        } finally {
            java.util.Arrays.fill(password, '\0');
        }
    }

    public boolean verifyPassword(String username, char[] suppliedPassword) throws SQLException {
        User user = findByUsername(username);
        return user != null && PasswordHasher.matches(suppliedPassword, user.getPasswordHash());
    }
}
