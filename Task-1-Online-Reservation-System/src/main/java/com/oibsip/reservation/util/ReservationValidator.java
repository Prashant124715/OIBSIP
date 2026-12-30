package com.oibsip.reservation.util;

import com.oibsip.reservation.model.Train;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public final class ReservationValidator {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

    private ReservationValidator() {
    }

    public static String validate(
            String passengerName,
            String trainNumberText,
            Train selectedTrain,
            String journeyDateText,
            String source,
            String destination,
            LocalDate today) {
        if (passengerName == null || passengerName.trim().isEmpty()) {
            return "Please enter the passenger name.";
        }

        Integer trainNumber = parseTrainNumber(trainNumberText);
        if (trainNumber == null) {
            return "Train number must be numeric.";
        }
        if (selectedTrain == null || selectedTrain.getTrainNumber() != trainNumber) {
            return "Please fetch a valid train before booking.";
        }

        try {
            LocalDate journeyDate = LocalDate.parse(journeyDateText == null ? "" : journeyDateText.trim(), DATE_FORMATTER);
            if (journeyDate.isBefore(today)) {
                return "Journey date cannot be in the past.";
            }
        } catch (DateTimeParseException exception) {
            return "Please enter a valid journey date in yyyy-MM-dd format.";
        }

        String normalizedSource = source == null ? "" : source.trim();
        String normalizedDestination = destination == null ? "" : destination.trim();
        if (normalizedSource.isEmpty() || normalizedDestination.isEmpty()) {
            return "Please enter both source and destination stations.";
        }
        if (normalizedSource.equalsIgnoreCase(normalizedDestination)) {
            return "Source and destination stations must be different.";
        }
        return null;
    }

    public static Integer parseTrainNumber(String trainNumberText) {
        if (trainNumberText == null || trainNumberText.trim().isEmpty()) {
            return null;
        }
        try {
            return Integer.valueOf(trainNumberText.trim());
        } catch (NumberFormatException exception) {
            return null;
        }
    }
}
