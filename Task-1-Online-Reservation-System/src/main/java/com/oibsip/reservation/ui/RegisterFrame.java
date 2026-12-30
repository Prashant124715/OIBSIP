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
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.sql.SQLException;
import java.util.Arrays;

/** Registration window for creating a user account. */
public class RegisterFrame extends JFrame {

    private final LoginFrame loginFrame;
    private final UserDAO userDAO;
    private final JTextField usernameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JPasswordField confirmPasswordField = new JPasswordField(20);
    private final JButton registerButton = new JButton("Register");
    private final JButton backButton = new JButton("Back to Login");

    public RegisterFrame(LoginFrame loginFrame) {
        this(loginFrame, new UserDAO());
    }

    RegisterFrame(LoginFrame loginFrame, UserDAO userDAO) {
        this.loginFrame = loginFrame;
        this.userDAO = userDAO;

        setTitle("Register New User");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);
        setContentPane(createContentPanel());
        pack();
        setLocationRelativeTo(loginFrame);

        registerButton.addActionListener(this::handleRegistration);
        confirmPasswordField.addActionListener(this::handleRegistration);
        backButton.addActionListener(event -> returnToLogin());
    }

    private JPanel createContentPanel() {
        JPanel outerPanel = new JPanel(new BorderLayout(0, 18));
        outerPanel.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        outerPanel.setBackground(new Color(245, 247, 250));

        JLabel titleLabel = new JLabel("Create your account");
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
        addFormRow(formPanel, constraints, 2, "Confirm Password:", confirmPasswordField);
        outerPanel.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonPanel.setOpaque(false);
        registerButton.setPreferredSize(new Dimension(100, 32));
        backButton.setPreferredSize(new Dimension(125, 32));
        buttonPanel.add(registerButton);
        buttonPanel.add(backButton);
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
        constraints.fill = GridBagConstraints.NONE;
        panel.add(new JLabel(labelText), constraints);

        constraints.gridx = 1;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        panel.add(field, constraints);
        constraints.fill = GridBagConstraints.NONE;
    }

    static String validationMessage(String username, char[] password, char[] confirmPassword) {
        if (username == null || username.isBlank()) {
            return "Please enter a username.";
        }
        if (password == null || password.length == 0) {
            return "Please enter a password.";
        }
        if (password.length < 8) {
            return "Password must be at least 8 characters long.";
        }
        if (confirmPassword == null || confirmPassword.length == 0) {
            return "Please confirm your password.";
        }
        if (!Arrays.equals(password, confirmPassword)) {
            return "Password and Confirm Password must match.";
        }
        return null;
    }

    private void handleRegistration(ActionEvent event) {
        String username = usernameField.getText().trim();
        char[] password = passwordField.getPassword();
        char[] confirmPassword = confirmPasswordField.getPassword();

        try {
            String validationMessage = validationMessage(username, password, confirmPassword);
            if (validationMessage != null) {
                showError(validationMessage);
                return;
            }

            if (userDAO.findByUsername(username) != null) {
                showError("That username is already registered. Please choose another.");
                return;
            }

            try {
                userDAO.createUser(username, new String(password));
            } catch (SQLException exception) {
                if (isDuplicateUsername(exception)) {
                    showError("That username is already registered. Please choose another.");
                    return;
                }
                throw exception;
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Registration successful! Please log in.",
                    "Registration",
                    JOptionPane.INFORMATION_MESSAGE);
            returnToLogin();
        } catch (SQLException exception) {
            showError("Unable to register right now. Please try again.");
        } finally {
            Arrays.fill(password, '\0');
            Arrays.fill(confirmPassword, '\0');
        }
    }

    private boolean isDuplicateUsername(SQLException exception) {
        String message = exception.getMessage();
        return message != null && message.toLowerCase().contains("unique");
    }

    private void returnToLogin() {
        dispose();
        loginFrame.setVisible(true);
        loginFrame.requestFocus();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Registration", JOptionPane.ERROR_MESSAGE);
    }
}
