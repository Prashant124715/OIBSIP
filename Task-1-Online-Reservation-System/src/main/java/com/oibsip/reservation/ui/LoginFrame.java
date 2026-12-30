package com.oibsip.reservation.ui;

import com.oibsip.reservation.dao.UserDAO;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.sql.SQLException;

public class LoginFrame extends JFrame {

    private final JTextField usernameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JButton loginButton = new JButton("Login");
    private final JButton registerButton = new JButton("Register New User");
    private final UserDAO userDAO;

    public LoginFrame() {
        this(new UserDAO());
    }

    LoginFrame(UserDAO userDAO) {
        this.userDAO = userDAO;

        setTitle("Online Reservation System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setContentPane(createContentPanel());
        pack();
        setLocationRelativeTo(null);

        loginButton.addActionListener(this::handleLogin);
        passwordField.addActionListener(this::handleLogin);
        registerButton.addActionListener(event -> new RegisterFrame(this).setVisible(true));
    }

    private JPanel createContentPanel() {
        JPanel outerPanel = new JPanel(new BorderLayout(0, 18));
        outerPanel.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        outerPanel.setBackground(new Color(245, 247, 250));

        JLabel titleLabel = new JLabel("Online Reservation System");
        titleLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
        titleLabel.setForeground(new Color(35, 55, 85));
        outerPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(7, 4, 7, 4);
        constraints.anchor = GridBagConstraints.LINE_START;

        addFormRow(formPanel, constraints, 0, "Username:", usernameField);
        addFormRow(formPanel, constraints, 1, "Password:", passwordField);
        outerPanel.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new GridLayout(2, 1, 0, 8));
        buttonPanel.setOpaque(false);
        loginButton.setPreferredSize(new Dimension(100, 32));
        registerButton.setPreferredSize(new Dimension(150, 32));
        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);
        outerPanel.add(buttonPanel, BorderLayout.SOUTH);

        return outerPanel;
    }

    private void addFormRow(
            JPanel panel,
            GridBagConstraints constraints,
            int row,
            String labelText,
            JTextField field) {
        constraints.gridx = 0;
        constraints.gridy = row;
        constraints.weightx = 0;
        panel.add(new JLabel(labelText), constraints);

        constraints.gridx = 1;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        panel.add(field, constraints);
        constraints.fill = GridBagConstraints.NONE;
    }

    static String validationMessage(String username, char[] password) {
        if (username == null || username.isBlank()) {
            return "Please enter your username.";
        }
        if (password == null || password.length == 0) {
            return "Please enter your password.";
        }
        return null;
    }

    private void handleLogin(ActionEvent event) {
        String username = usernameField.getText().trim();
        char[] password = passwordField.getPassword();
        String validationMessage = validationMessage(username, password);

        try {
            if (validationMessage != null) {
                showError(validationMessage);
                return;
            }

            if (!userDAO.verifyPassword(username, password)) {
                showError("Invalid username or password.");
                passwordField.setText("");
                return;
            }

            loginButton.setEnabled(false);
            dispose();
            DashboardFrame.openForAuthenticatedUser(username).setVisible(true);
        } catch (SQLException exception) {
            showError("Unable to authenticate right now. Please try again.");
        } finally {
            java.util.Arrays.fill(password, '\0');
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Login", JOptionPane.ERROR_MESSAGE);
    }
}
