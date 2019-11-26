package com.forx.irrigation.rider.models;

@SuppressWarnings("unused")
public class DataPoint {


    private long timestamp;
    private int rpm;

    public DataPoint() {
        //No-op
    }

    public DataPoint(long timestamp, int rpm) {
        this.timestamp = timestamp;
        this.rpm = rpm;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public int getRpm() {
        return rpm;
    }

    public void setRpm(int rpm) {
        this.rpm = rpm;
    }
}