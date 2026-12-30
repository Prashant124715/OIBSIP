package com.oibsip.reservation.ui;

import com.oibsip.reservation.dao.ReservationDAO;
import com.oibsip.reservation.model.Reservation;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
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

public class CancellationFrame extends JFrame {

    private static final Color BACKGROUND = new Color(245, 247, 250);
    private static final Color TITLE_COLOR = new Color(35, 55, 85);

    private final JTextField pnrField = new JTextField(20);
    private final JTextArea bookingDetailsArea = new JTextArea(8, 34);
    private final JButton fetchButton = new JButton("Fetch");
    private final JButton confirmCancellationButton = new JButton("Confirm Cancellation");
    private final ReservationDAO reservationDAO;
    private Reservation fetchedReservation;

    public CancellationFrame() {
        this(new ReservationDAO());
    }

    CancellationFrame(ReservationDAO reservationDAO) {
        this.reservationDAO = reservationDAO;
        setTitle("Online Reservation System - Cancel Reservation");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);
        bookingDetailsArea.setEditable(false);
        bookingDetailsArea.setLineWrap(true);
        bookingDetailsArea.setWrapStyleWord(true);
        bookingDetailsArea.setBackground(Color.WHITE);
        bookingDetailsArea.setText("Fetch a reservation to view its details.");
        confirmCancellationButton.setEnabled(false);

        setContentPane(createContentPanel());
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel createContentPanel() {
        JPanel outerPanel = new JPanel(new BorderLayout(0, 16));
        outerPanel.setBorder(BorderFactory.createEmptyBorder(22, 28, 22, 28));
        outerPanel.setBackground(BACKGROUND);

        JLabel titleLabel = new JLabel("Cancel Reservation");
        titleLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
        titleLabel.setForeground(TITLE_COLOR);
        outerPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 12));
        centerPanel.setOpaque(false);

        JPanel searchPanel = new JPanel(new GridBagLayout());
        searchPanel.setOpaque(false);
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(4, 4, 4, 8);
        constraints.anchor = GridBagConstraints.LINE_START;
        constraints.gridx = 0;
        constraints.gridy = 0;
        searchPanel.add(new JLabel("PNR:"), constraints);
        constraints.gridx = 1;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        searchPanel.add(pnrField, constraints);
        constraints.gridx = 2;
        constraints.weightx = 0;
        constraints.fill = GridBagConstraints.NONE;
        searchPanel.add(fetchButton, constraints);
        centerPanel.add(searchPanel, BorderLayout.NORTH);

        JScrollPane detailsScrollPane = new JScrollPane(bookingDetailsArea);
        detailsScrollPane.setPreferredSize(new Dimension(520, 170));
        detailsScrollPane.setBorder(BorderFactory.createTitledBorder("Booking Details"));
        centerPanel.add(detailsScrollPane, BorderLayout.CENTER);
        outerPanel.add(centerPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonPanel.setOpaque(false);
        JButton backButton = new JButton("Back to Dashboard");
        fetchButton.addActionListener(this::handleFetch);
        confirmCancellationButton.addActionListener(this::handleCancellation);
        backButton.addActionListener(event -> dispose());
        buttonPanel.add(confirmCancellationButton);
        buttonPanel.add(backButton);
        outerPanel.add(buttonPanel, BorderLayout.SOUTH);

        pnrField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                clearFetchedReservation();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                clearFetchedReservation();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                clearFetchedReservation();
            }
        });

        return outerPanel;
    }

    private void handleFetch(ActionEvent event) {
        String pnr = pnrField.getText().trim();
        if (pnr.isEmpty()) {
            showError("Please enter a PNR.");
            return;
        }

        try {
            Reservation reservation = reservationDAO.findByPnr(pnr);
            if (reservation == null) {
                clearFetchedReservation();
                showError("No reservation was found for PNR " + pnr + ".");
                return;
            }

            fetchedReservation = reservation;
            bookingDetailsArea.setText(formatReservation(reservation));
            confirmCancellationButton.setEnabled(true);
        } catch (SQLException exception) {
            clearFetchedReservation();
            showError("Unable to fetch the reservation. Please try again.");
        }
    }

    private void handleCancellation(ActionEvent event) {
        if (fetchedReservation == null) {
            showError("Fetch a reservation before cancelling it.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to cancel PNR " + fetchedReservation.getPnr() + "?",
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            if (reservationDAO.deleteByPnr(fetchedReservation.getPnr())) {
                JOptionPane.showMessageDialog(
                        this,
                        "Reservation " + fetchedReservation.getPnr() + " was cancelled successfully.",
                        "Cancellation Complete",
                        JOptionPane.INFORMATION_MESSAGE);
                clearFetchedReservation();
                pnrField.setText("");
            } else {
                showError("The reservation could not be cancelled because it no longer exists.");
                clearFetchedReservation();
            }
        } catch (SQLException exception) {
            showError("Unable to cancel the reservation. No changes were made.");
        }
    }

    private String formatReservation(Reservation reservation) {
        return "PNR: " + reservation.getPnr() + "\n"
                + "Passenger name: " + reservation.getPassengerName() + "\n"
                + "Train number: " + reservation.getTrainNumber() + "\n"
                + "Class type: " + reservation.getClassType() + "\n"
                + "Journey date: " + reservation.getJourneyDate() + "\n"
                + "Source: " + reservation.getSource() + "\n"
                + "Destination: " + reservation.getDestination();
    }

    private void clearFetchedReservation() {
        fetchedReservation = null;
        confirmCancellationButton.setEnabled(false);
        if (bookingDetailsArea != null) {
            bookingDetailsArea.setText("Fetch a reservation to view its details.");
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Cancellation", JOptionPane.ERROR_MESSAGE);
    }

}
