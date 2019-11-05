package com.forx.irrigation.rider.models;

@SuppressWarnings("unused")
public class DataPoint {


    private int timestamp;
    private int rpm;

    public DataPoint(int timestamp, int rpm) {
        this.timestamp = timestamp;
        this.rpm = rpm;
    }

    public int getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(int timestamp) {
        this.timestamp = timestamp;
    }

    public int getRpm() {
        return rpm;
    }

    public void setRpm(int rpm) {
        this.rpm = rpm;
    }
}