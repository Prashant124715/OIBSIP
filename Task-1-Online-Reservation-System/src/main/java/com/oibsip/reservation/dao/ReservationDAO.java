package com.oibsip.reservation.dao;

import com.oibsip.reservation.database.DBConnection;
import com.oibsip.reservation.model.Reservation;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

public class ReservationDAO {

    public static class DuplicatePnrException extends SQLException {

        public DuplicatePnrException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    public boolean insert(Reservation reservation) throws SQLException {
        String sql = """
                INSERT INTO RESERVATIONS
                    (pnr, passenger_name, train_number, class_type, journey_date, source, destination)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            connection.setAutoCommit(false);
            try {
                statement.setString(1, reservation.getPnr());
                statement.setString(2, reservation.getPassengerName());
                statement.setInt(3, reservation.getTrainNumber());
                statement.setString(4, reservation.getClassType());
                statement.setString(5, reservation.getJourneyDate());
                statement.setString(6, reservation.getSource());
                statement.setString(7, reservation.getDestination());

                boolean inserted = statement.executeUpdate() == 1;
                connection.commit();
                return inserted;
            } catch (SQLException exception) {
                connection.rollback();
                if (isDuplicatePnr(exception)) {
                    throw new DuplicatePnrException(
                            "A reservation with PNR " + reservation.getPnr() + " already exists.",
                            exception);
                }
                throw exception;
            }
        }
    }

    private boolean isDuplicatePnr(SQLException exception) {
        String message = exception.getMessage();
        return (exception instanceof SQLIntegrityConstraintViolationException
                || exception.getErrorCode() == 19)
                && message != null
                && message.toLowerCase().contains("pnr");
    }

    public Reservation findByPnr(String pnr) throws SQLException {
        String sql = """
                SELECT pnr, passenger_name, train_number, class_type, journey_date, source, destination
                FROM RESERVATIONS
                WHERE pnr = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, pnr);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapReservation(resultSet);
                }
                return null;
            }
        }
    }

    public boolean deleteByPnr(String pnr) throws SQLException {
        String sql = "DELETE FROM RESERVATIONS WHERE pnr = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, pnr);
            return statement.executeUpdate() == 1;
        }
    }

    private Reservation mapReservation(ResultSet resultSet) throws SQLException {
        return new Reservation(
                resultSet.getString("pnr"),
                resultSet.getString("passenger_name"),
                resultSet.getInt("train_number"),
                resultSet.getString("class_type"),
                resultSet.getString("journey_date"),
                resultSet.getString("source"),
                resultSet.getString("destination"));
    }
}
