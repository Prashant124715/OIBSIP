package com.oibsip.reservation.dao;

import com.oibsip.reservation.database.DBConnection;
import com.oibsip.reservation.model.Train;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TrainDAO {

    public List<Train> findAll() throws SQLException {
        String sql = """
                SELECT train_number, train_name, source, destination
                FROM TRAINS
                ORDER BY train_number
                """;

        List<Train> trains = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                trains.add(new Train(
                        resultSet.getInt("train_number"),
                        resultSet.getString("train_name"),
                        resultSet.getString("source"),
                        resultSet.getString("destination")));
            }
        }
        return trains;
    }

    public Train findByTrainNumber(int trainNumber) throws SQLException {
        String sql = """
                SELECT train_number, train_name, source, destination
                FROM TRAINS
                WHERE train_number = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, trainNumber);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return new Train(
                            resultSet.getInt("train_number"),
                            resultSet.getString("train_name"),
                            resultSet.getString("source"),
                            resultSet.getString("destination"));
                }
                return null;
            }
        }
    }
}
