package com.oibsip.reservation.model;

public class Train {

    private final int trainNumber;
    private final String trainName;
    private final String source;
    private final String destination;

    public Train(int trainNumber, String trainName, String source, String destination) {
        this.trainNumber = trainNumber;
        this.trainName = trainName;
        this.source = source;
        this.destination = destination;
    }

    public int getTrainNumber() {
        return trainNumber;
    }

    public String getTrainName() {
        return trainName;
    }

    public String getSource() {
        return source;
    }

    public String getDestination() {
        return destination;
    }
}
