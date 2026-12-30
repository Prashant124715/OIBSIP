package com.oibsip.reservation.dao;

import com.oibsip.reservation.database.DBConnection;
import com.oibsip.reservation.model.Reservation;
import com.oibsip.reservation.model.Train;
import com.oibsip.reservation.util.PasswordHasher;
import com.oibsip.reservation.util.PnrGenerator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DaoIntegrationTest {

    @BeforeAll
    static void initializeDatabase() throws SQLException {
        DBConnection.initializeDatabase();
    }

    @Test
    void findsExistingTrainAndReturnsNullForUnknownTrain() throws SQLException {
        TrainDAO trainDAO = new TrainDAO();

        Train train = trainDAO.findByTrainNumber(1001);

        assertNotNull(train);
        assertEquals("Sample Express", train.getTrainName());
        assertNull(trainDAO.findByTrainNumber(9999));
    }

    @Test
    void verifiesPasswordsAgainstStoredHashes() throws SQLException {
        String username = "dao_test_user";
        String passwordHash = PasswordHasher.hash("correct-password");
        UserDAO userDAO = new UserDAO();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "INSERT OR REPLACE INTO USERS (username, password_hash) VALUES (?, ?)")) {
            statement.setString(1, username);
            statement.setString(2, passwordHash);
            statement.executeUpdate();
        }

        try {
            assertNotEquals("correct-password", userDAO.findByUsername(username).getPasswordHash());
            assertTrue(userDAO.verifyPassword(username, "correct-password"));
            assertFalse(userDAO.verifyPassword(username, "wrong-password"));
        } finally {
            try (Connection connection = DBConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(
                         "DELETE FROM USERS WHERE username = ?")) {
                statement.setString(1, username);
                statement.executeUpdate();
            }
        }
    }

    @Test
    void parameterizedLookupsDoNotTreatInputAsSql() throws SQLException {
        assertNull(new UserDAO().findByUsername("' OR '1'='1"));
        assertNull(new TrainDAO().findByTrainNumber(0));
        assertNull(new ReservationDAO().findByPnr("' OR '1'='1"));
    }

    @Test
    void insertsFindsAndDeletesReservationUsingPnr() throws SQLException {
        ReservationDAO reservationDAO = new ReservationDAO();
        Reservation reservation = new Reservation(
                "TEST-PNR-001",
                "Test Passenger",
                1001,
                "AC",
                "2026-12-31",
                "Mumbai",
                "Pune");

        try {
            assertTrue(reservationDAO.insert(reservation));
            Reservation found = reservationDAO.findByPnr("TEST-PNR-001");
            assertNotNull(found);
            assertEquals("Test Passenger", found.getPassengerName());
            assertTrue(reservationDAO.deleteByPnr("TEST-PNR-001"));
            assertNull(reservationDAO.findByPnr("TEST-PNR-001"));
        } finally {
            reservationDAO.deleteByPnr("TEST-PNR-001");
        }
    }

    @Test
    void generatesUniquePnrsForMultipleBookings() throws SQLException {
        ReservationDAO reservationDAO = new ReservationDAO();
        Set<String> pnrs = new HashSet<>();

        try {
            for (int index = 0; index < 10; index++) {
                String pnr = PnrGenerator.generate();
                assertTrue(pnrs.add(pnr));
                assertTrue(reservationDAO.insert(new Reservation(
                        pnr,
                        "Passenger " + index,
                        1001,
                        "SL",
                        "2026-12-31",
                        "Mumbai",
                        "Pune")));
            }
            assertEquals(10, pnrs.size());
        } finally {
            for (String pnr : pnrs) {
                reservationDAO.deleteByPnr(pnr);
            }
        }
    }

    @Test
    void rejectsDuplicatePnrAndInvalidTrainWithoutLeavingRows() throws SQLException {
        ReservationDAO reservationDAO = new ReservationDAO();
        String pnr = "TEST-DUPLICATE-PNR";
        Reservation reservation = new Reservation(
                pnr, "Passenger", 1001, "SL", "2026-12-31", "Mumbai", "Pune");

        try {
            assertTrue(reservationDAO.insert(reservation));
            assertThrows(ReservationDAO.DuplicatePnrException.class, () -> reservationDAO.insert(reservation));

            Reservation invalidTrainReservation = new Reservation(
                    "TEST-INVALID-TRAIN", "Passenger", 9999, "SL", "2026-12-31", "A", "B");
            assertThrows(SQLException.class, () -> reservationDAO.insert(invalidTrainReservation));
            assertNull(reservationDAO.findByPnr("TEST-INVALID-TRAIN"));
        } finally {
            reservationDAO.deleteByPnr(pnr);
            reservationDAO.deleteByPnr("TEST-INVALID-TRAIN");
        }
    }

    @Test
    void cancellationLookupAndDeletionReturnExpectedResults() throws SQLException {
        ReservationDAO reservationDAO = new ReservationDAO();
        String pnr = "TEST-CANCEL-PNR";
        Reservation reservation = new Reservation(
                pnr, "Cancel Passenger", 1001, "2AC", "2026-12-31", "Mumbai", "Pune");

        try {
            assertNull(reservationDAO.findByPnr(""));
            assertNull(reservationDAO.findByPnr("NON-EXISTENT-PNR"));
            assertFalse(reservationDAO.deleteByPnr("NON-EXISTENT-PNR"));
            assertTrue(reservationDAO.insert(reservation));
            assertNotNull(reservationDAO.findByPnr(pnr));
            assertTrue(reservationDAO.deleteByPnr(pnr));
            assertNull(reservationDAO.findByPnr(pnr));
            assertFalse(reservationDAO.deleteByPnr(pnr));
        } finally {
            reservationDAO.deleteByPnr(pnr);
        }
    }
}
