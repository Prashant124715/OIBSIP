package com.oibsip.reservation.util;

import com.oibsip.reservation.model.Train;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ReservationValidatorTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 30);
    private static final Train TRAIN = new Train(1001, "Sample Express", "Mumbai", "Pune");

    @Test
    void rejectsEmptyPassengerName() {
        assertEquals("Please enter the passenger name.", validate("", "1001", "2026-12-31", "Mumbai", "Pune"));
    }

    @Test
    void rejectsEmptyTrainNumber() {
        assertEquals("Train number must be numeric.", validate("Alex", "", "2026-12-31", "Mumbai", "Pune"));
    }

    @Test
    void rejectsNonNumericTrainNumber() {
        assertEquals("Train number must be numeric.", validate("Alex", "abc", "2026-12-31", "Mumbai", "Pune"));
    }

    @Test
    void rejectsBookingWithoutFetchedTrain() {
        assertEquals("Please fetch a valid train before booking.",
                ReservationValidator.validate("Alex", "9999", TRAIN, "2026-12-31", "Mumbai", "Pune", TODAY));
    }

    @Test
    void rejectsInvalidAndPastDates() {
        assertEquals("Please enter a valid journey date in yyyy-MM-dd format.",
                validate("Alex", "1001", "31-12-2026", "Mumbai", "Pune"));
        assertEquals("Journey date cannot be in the past.",
                validate("Alex", "1001", "2026-12-29", "Mumbai", "Pune"));
    }

    @Test
    void rejectsSameSourceAndDestination() {
        assertEquals("Source and destination stations must be different.",
                validate("Alex", "1001", "2026-12-31", "Mumbai", "mumbai"));
    }

    @Test
    void acceptsValidReservationFields() {
        assertNull(validate("Alex", "1001", "2026-12-31", "Mumbai", "Pune"));
    }

    private String validate(
            String passengerName,
            String trainNumber,
            String journeyDate,
            String source,
            String destination) {
        return ReservationValidator.validate(
                passengerName,
                trainNumber,
                TRAIN,
                journeyDate,
                source,
                destination,
                TODAY);
    }
}
