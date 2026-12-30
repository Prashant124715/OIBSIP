package com.oibsip.reservation.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

public class DashboardFrame extends JFrame {

    private static final Color BACKGROUND = new Color(245, 247, 250);
    private static final Color TITLE_COLOR = new Color(35, 55, 85);

    private ReservationFrame reservationFrame;
    private CancellationFrame cancellationFrame;

    private DashboardFrame(String username) {
        setTitle("Online Reservation System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(520, 320));
        setContentPane(createContentPanel(username));
        pack();
        setLocationRelativeTo(null);
    }

    static DashboardFrame openForAuthenticatedUser(String username) {
        return new DashboardFrame(username);
    }

    private JPanel createContentPanel(String username) {
        JPanel panel = new JPanel(new BorderLayout(0, 22));
        panel.setBorder(BorderFactory.createEmptyBorder(28, 32, 24, 32));
        panel.setBackground(BACKGROUND);

        JLabel titleLabel = new JLabel("Online Reservation System");
        titleLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
        titleLabel.setForeground(TITLE_COLOR);
        panel.add(titleLabel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 16));
        centerPanel.setOpaque(false);
        JLabel welcomeLabel = new JLabel("Welcome, " + username + "!");
        welcomeLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 17));
        centerPanel.add(welcomeLabel, BorderLayout.NORTH);

        JPanel navigationPanel = new JPanel(new GridLayout(1, 2, 16, 0));
        navigationPanel.setOpaque(false);
        JButton bookButton = new JButton("Book Reservation");
        JButton cancelButton = new JButton("Cancel Reservation");
        bookButton.addActionListener(event -> openReservationWindow());
        cancelButton.addActionListener(event -> openCancellationWindow());
        navigationPanel.add(bookButton);
        navigationPanel.add(cancelButton);
        centerPanel.add(navigationPanel, BorderLayout.CENTER);
        panel.add(centerPanel, BorderLayout.CENTER);

        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setOpaque(false);
        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(event -> logout());
        footerPanel.add(logoutButton, BorderLayout.EAST);
        panel.add(footerPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void openReservationWindow() {
        if (reservationFrame == null || !reservationFrame.isDisplayable()) {
            reservationFrame = new ReservationFrame();
            reservationFrame.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosed(java.awt.event.WindowEvent event) {
                    reservationFrame = null;
                }
            });
        }
        reservationFrame.setVisible(true);
        reservationFrame.toFront();
        reservationFrame.requestFocus();
    }

    private void openCancellationWindow() {
        if (cancellationFrame == null || !cancellationFrame.isDisplayable()) {
            cancellationFrame = new CancellationFrame();
            cancellationFrame.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosed(java.awt.event.WindowEvent event) {
                    cancellationFrame = null;
                }
            });
        }
        cancellationFrame.setVisible(true);
        cancellationFrame.toFront();
        cancellationFrame.requestFocus();
    }

    private void logout() {
        closeChildWindows();
        dispose();
        new LoginFrame().setVisible(true);
    }

    private void closeChildWindows() {
        if (reservationFrame != null) {
            reservationFrame.dispose();
            reservationFrame = null;
        }
        if (cancellationFrame != null) {
            cancellationFrame.dispose();
            cancellationFrame = null;
        }
    }
}
