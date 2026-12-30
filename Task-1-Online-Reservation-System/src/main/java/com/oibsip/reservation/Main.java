
package com.oibsip.reservation;

import com.oibsip.reservation.database.DBConnection;
import com.oibsip.reservation.ui.LoginFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.sql.SQLException;

public class Main {

    public static void main(String[] args) {
        try {
            DBConnection.initializeDatabase();
            SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
        } catch (SQLException exception) {
            JOptionPane.showMessageDialog(
                    null,
                    "Database initialization failed: " + exception.getMessage(),
                    "Startup Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
