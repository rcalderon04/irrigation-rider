package com.forx.irrigation.rider.models;

@SuppressWarnings("unused")
public class TimeSeries {

    private String packetId;
    private DataPoint dataPoint1;
    private DataPoint dataPoint2;
    private DataPoint dataPoint3;
    private DataPoint dataPoint4;

    public TimeSeries(String packetId, DataPoint dataPoint1, DataPoint dataPoint2, DataPoint dataPoint3, DataPoint dataPoint4) {
        this.packetId = packetId;
        this.dataPoint1 = dataPoint1;
        this.dataPoint2 = dataPoint2;
        this.dataPoint3 = dataPoint3;
        this.dataPoint4 = dataPoint4;
    }

    public String getPacketId() {
        return packetId;
    }

    public DataPoint getDataPoint1() {
        return dataPoint1;
    }

    public DataPoint getDataPoint2() {
        return dataPoint2;
    }

    public DataPoint getDataPoint3() {
        return dataPoint3;
    }

    public DataPoint getDataPoint4() {
        return dataPoint4;
    }
}