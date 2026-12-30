package com.oibsip.reservation.ui;

import com.oibsip.reservation.dao.TrainDAO;
import com.oibsip.reservation.dao.ReservationDAO;
import com.oibsip.reservation.model.Reservation;
import com.oibsip.reservation.model.Train;
import com.oibsip.reservation.util.PnrGenerator;
import com.oibsip.reservation.util.ReservationValidator;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JList;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingWorker;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Component;
import java.awt.event.ActionEvent;
import java.time.LocalDate;
import java.sql.SQLException;
import java.util.List;

public class ReservationFrame extends JFrame {

    private static final Color BACKGROUND = new Color(245, 247, 250);
    private static final Color TITLE_COLOR = new Color(35, 55, 85);

    private final JTextField passengerNameField = new JTextField(20);
    private final JComboBox<Train> trainNumberComboBox = new JComboBox<>();
    private final JTextField trainNameField = new JTextField(20);
    private final JComboBox<String> classTypeComboBox = new JComboBox<>(
            new String[]{"SL", "3AC", "2AC", "1AC"});
    private final JTextField journeyDateField = new JTextField(20);
    private final JTextField sourceField = new JTextField(20);
    private final JTextField destinationField = new JTextField(20);
    private final TrainDAO trainDAO;
    private final ReservationDAO reservationDAO;
    private Train selectedTrain;

    public ReservationFrame() {
        this(new TrainDAO(), new ReservationDAO());
    }

    ReservationFrame(TrainDAO trainDAO) {
        this(trainDAO, new ReservationDAO());
    }

    ReservationFrame(TrainDAO trainDAO, ReservationDAO reservationDAO) {
        this.trainDAO = trainDAO;
        this.reservationDAO = reservationDAO;
        setTitle("Online Reservation System - Book Reservation");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);
        trainNameField.setEditable(false);
        trainNameField.setBackground(Color.WHITE);
        journeyDateField.setToolTipText("Use format yyyy-MM-dd");
        trainNumberComboBox.setRenderer(new TrainComboBoxRenderer());
        trainNumberComboBox.addActionListener(event -> handleTrainSelection());

        setContentPane(createContentPanel());
        pack();
        setLocationRelativeTo(null);
        loadAvailableTrains();
    }

    private JPanel createContentPanel() {
        JPanel outerPanel = new JPanel(new BorderLayout(0, 16));
        outerPanel.setBorder(BorderFactory.createEmptyBorder(22, 28, 22, 28));
        outerPanel.setBackground(BACKGROUND);

        JLabel titleLabel = new JLabel("Book Reservation");
        titleLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
        titleLabel.setForeground(TITLE_COLOR);
        outerPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(5, 4, 5, 4);
        constraints.anchor = GridBagConstraints.LINE_START;

        addFormRow(formPanel, constraints, 0, "Passenger name:", passengerNameField);
        addFormRow(formPanel, constraints, 1, "Train number:", trainNumberComboBox);
        addFormRow(formPanel, constraints, 2, "Train name:", trainNameField);
        addFormRow(formPanel, constraints, 3, "Class type:", classTypeComboBox);
        addFormRow(formPanel, constraints, 4, "Journey date:", journeyDateField);
        addFormRow(formPanel, constraints, 5, "Source station:", sourceField);
        addFormRow(formPanel, constraints, 6, "Destination station:", destinationField);

        outerPanel.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonPanel.setOpaque(false);
        JButton bookButton = new JButton("Book Reservation");
        JButton backButton = new JButton("Back to Dashboard");
        bookButton.addActionListener(this::handleBookReservation);
        backButton.addActionListener(event -> dispose());
        buttonPanel.add(bookButton);
        buttonPanel.add(backButton);
        outerPanel.add(buttonPanel, BorderLayout.SOUTH);

        return outerPanel;
    }

    private void loadAvailableTrains() {
        trainNumberComboBox.setEnabled(false);
        new SwingWorker<List<Train>, Void>() {
            @Override
            protected List<Train> doInBackground() throws SQLException {
                return trainDAO.findAll();
            }

            @Override
            protected void done() {
                try {
                    List<Train> trains = get();
                    trainNumberComboBox.setModel(new DefaultComboBoxModel<>(trains.toArray(new Train[0])));
                    trainNumberComboBox.setRenderer(new TrainComboBoxRenderer());
                    trainNumberComboBox.setSelectedIndex(-1);
                    trainNumberComboBox.setEnabled(!trains.isEmpty());
                    if (trains.isEmpty()) {
                        showError("No trains are currently available.");
                    }
                } catch (Exception exception) {
                    trainNumberComboBox.setEnabled(false);
                    showError("Unable to load available trains. Please try again.");
                }
            }
        }.execute();
    }

    private void addFormRow(
            JPanel panel,
            GridBagConstraints constraints,
            int row,
            String labelText,
            java.awt.Component field) {
        constraints.gridx = 0;
        constraints.gridy = row;
        constraints.weightx = 0;
        constraints.fill = GridBagConstraints.NONE;
        panel.add(new JLabel(labelText), constraints);

        constraints.gridx = 1;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        panel.add(field, constraints);
    }

    private void handleTrainSelection() {
        selectedTrain = (Train) trainNumberComboBox.getSelectedItem();
        if (selectedTrain == null) {
            trainNameField.setText("");
            sourceField.setText("");
            destinationField.setText("");
            return;
        }

        trainNameField.setText(selectedTrain.getTrainName());
        sourceField.setText(selectedTrain.getSource());
        destinationField.setText(selectedTrain.getDestination());
    }

    private void handleBookReservation(ActionEvent event) {
        String validationMessage = validateForm();
        if (validationMessage != null) {
            showError(validationMessage);
            return;
        }

        String passengerName = passengerNameField.getText().trim();
        int trainNumber = selectedTrain.getTrainNumber();
        String classType = (String) classTypeComboBox.getSelectedItem();
        String journeyDate = journeyDateField.getText().trim();
        String source = sourceField.getText().trim();
        String destination = destinationField.getText().trim();

        for (int attempt = 0; attempt < 3; attempt++) {
            String pnr = PnrGenerator.generate();
            Reservation reservation = new Reservation(
                    pnr,
                    passengerName,
                    trainNumber,
                    classType,
                    journeyDate,
                    source,
                    destination);

            try {
                if (reservationDAO.insert(reservation)) {
                    showBookingConfirmation(reservation);
                    clearForm();
                    return;
                }
                showError("The reservation could not be saved.");
                return;
            } catch (ReservationDAO.DuplicatePnrException exception) {
                if (attempt == 2) {
                    showError("A unique PNR could not be generated. Please try again.");
                    return;
                }
            } catch (SQLException exception) {
                showError("Unable to save the reservation. Please try again.");
                return;
            }
        }
    }

    private void showBookingConfirmation(Reservation reservation) {
        String confirmation = "Reservation booked successfully!\n\n"
                + "PNR: " + reservation.getPnr() + "\n"
                + "Passenger name: " + reservation.getPassengerName() + "\n"
                + "Train number: " + reservation.getTrainNumber() + "\n"
                + "Train name: " + selectedTrain.getTrainName() + "\n"
                + "Class type: " + reservation.getClassType() + "\n"
                + "Journey date: " + reservation.getJourneyDate() + "\n"
                + "Source: " + reservation.getSource() + "\n"
                + "Destination: " + reservation.getDestination();

        JOptionPane.showMessageDialog(this, confirmation, "Booking Confirmation", JOptionPane.INFORMATION_MESSAGE);
    }

    private void clearForm() {
        passengerNameField.setText("");
        trainNumberComboBox.setSelectedIndex(-1);
        trainNameField.setText("");
        classTypeComboBox.setSelectedIndex(0);
        journeyDateField.setText("");
        sourceField.setText("");
        destinationField.setText("");
        selectedTrain = null;
    }

    String validateForm() {
        return ReservationValidator.validate(
                passengerNameField.getText(),
                selectedTrain == null ? "" : String.valueOf(selectedTrain.getTrainNumber()),
                selectedTrain,
                journeyDateField.getText(),
                sourceField.getText(),
                destinationField.getText(),
                LocalDate.now());
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Reservation", JOptionPane.ERROR_MESSAGE);
    }

    private static final class TrainComboBoxRenderer extends javax.swing.DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(
                JList<?> list,
                Object value,
                int index,
                boolean isSelected,
                boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof Train train) {
                setText(train.getTrainNumber() + " - " + train.getTrainName()
                        + " (" + train.getSource() + " to " + train.getDestination() + ")");
            } else {
                setText("Select a train number");
            }
            return this;
        }
    }
}
