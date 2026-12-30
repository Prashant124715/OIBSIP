package com.oibsip.reservation.util;

import com.oibsip.reservation.dao.UserDAO;
import com.oibsip.reservation.database.DBConnection;

import java.sql.SQLException;

/** Creates a development account from environment variables, never from committed credentials. */
public final class DevelopmentAccountSetup {

    private DevelopmentAccountSetup() {
    }

    public static void main(String[] args) throws SQLException {
        String username = System.getenv("ORS_DEV_USERNAME");
        String password = System.getenv("ORS_DEV_PASSWORD");

        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new IllegalStateException(
                    "Set ORS_DEV_USERNAME and ORS_DEV_PASSWORD before running development account setup.");
        }

        DBConnection.initializeDatabase();
        new UserDAO().createUser(username, password);
        System.out.println("Development account created with a BCrypt password hash.");
    }
}
