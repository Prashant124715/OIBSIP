package com.oibsip.reservation.model;

public class Reservation {

    private final String pnr;
    private final String passengerName;
    private final int trainNumber;
    private final String classType;
    private final String journeyDate;
    private final String source;
    private final String destination;

    public Reservation(
            String pnr,
            String passengerName,
            int trainNumber,
            String classType,
            String journeyDate,
            String source,
            String destination) {
        this.pnr = pnr;
        this.passengerName = passengerName;
        this.trainNumber = trainNumber;
        this.classType = classType;
        this.journeyDate = journeyDate;
        this.source = source;
        this.destination = destination;
    }

    public String getPnr() {
        return pnr;
    }

    public String getPassengerName() {
        return passengerName;
    }

    public int getTrainNumber() {
        return trainNumber;
    }

    public String getClassType() {
        return classType;
    }

    public String getJourneyDate() {
        return journeyDate;
    }

    public String getSource() {
        return source;
    }

    public String getDestination() {
        return destination;
    }
}
