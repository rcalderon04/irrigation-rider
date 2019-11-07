package com.forx.irrigation.rider.utils.calculation;

import com.forx.irrigation.rider.models.DataPoint;
import com.forx.irrigation.rider.models.JobItem;
import com.forx.irrigation.rider.models.MotoOpPoint;
import com.forx.irrigation.rider.models.TimeSeries;

import org.joda.time.DateTime;

import java.util.ArrayList;
import java.util.Arrays;

import static com.forx.irrigation.rider.utils.Utils.formatIrrigationTime;
import static com.forx.irrigation.rider.utils.calculation.ComputeMotoOpPoint.computeMotoOpPoint;
import static com.forx.irrigation.rider.utils.calculation.ComputeMotoOpPoint.computeServiceTime;

public class ComputeUtils {

    //Constants: To be referenced from the database
    private static int branchRate = 1000;
    private static int transportFee = 2000;
    private static int riderRate = 3000;
    private static int fuelRate = 4000;
    private int targetRpm = 3000;
    private int pumpElevationChange = 2;
    private int irrigationDurationInSeconds = 120;
    private static int dt = 64;

    public static int calculateIrrigationCost(JobItem job) {
        DateTime timeStart = new DateTime(job.getIrrigationStart());
        DateTime timeStop = new DateTime(job.getIrrigationStop());

//        Get timeseries data from motorcycle pump hardware
//        RPM measurements will be evenly spaced in time (dt)
//                Only use hardware data between start and stop timestamps generated from RIDER APP.

//        Create a dummy sample data with 64 packets
        String pumpDataPacket = "00-40-B7-6D-38-B3-02-C0-B8-6D-38-4A-0A-00-B9-6D-38-46-0B-40-B9-6D-38-89-0A-80-B9-6D-38-47-0A-C0-B9-6D-38-13-0C-00-BA-6D-38-19-0C-40-BA-6D-38-2A-0C-80-BA-6D-38-34-0C-C0-BA-6D-38-1F-0C-00-BB-6D-38-28-0C-40-BB-6D-38-A3-0B-80-BB-6D-38-D8-0A-C0-BB-6D-38-F1-0A-00-BC-6D-38-F1-0A-40-BC-6D-38-F7-0A-80-BC-6D-38-15-0B-C0-BC-6D-38-0F-0B-00-BD-6D-38-00-0A-40-BD-6D-38-9B-0A-80-BD-6D-38-D8-09-C0-BD-6D-38-9F-09-00-BE-6D-38-BC-09-40-BE-6D-38-D3-09-80-BE-6D-38-F0-09-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00-00";
        ArrayList<String> pumpTimeSeries = new ArrayList<>();
        for (int i = 0; i < 64; i++) {
            pumpTimeSeries.add(pumpDataPacket);
        }

        //Break down the data into decimal data. We now have decimal timeseries data to process
        ArrayList<TimeSeries> pumpTimeSeriesData = new ArrayList<>();
        for (String pumpData : pumpTimeSeries) {
            pumpTimeSeriesData.add(processBytes(pumpData));
        }

        //Make the timeseries one array
        ArrayList<DataPoint> finalPumpDataPoints = new ArrayList<>();
        for (TimeSeries timeSeries : pumpTimeSeriesData) {
            finalPumpDataPoints.add(timeSeries.getDataPoint1());
            finalPumpDataPoints.add(timeSeries.getDataPoint2());
            finalPumpDataPoints.add(timeSeries.getDataPoint3());
            finalPumpDataPoints.add(timeSeries.getDataPoint4());
        }

//        Input RPM timeseries into computeMotoOpPoint to get operating point timeseries of fuel consumption rate and water flow rate
        ArrayList<MotoOpPoint> motoOpPoints = new ArrayList<>();
        for (DataPoint dataPoint : finalPumpDataPoints) {
            DateTime timestamp = formatIrrigationTime(dataPoint.getTimestamp());
            if (timestamp.isAfter(timeStart) && timestamp.isBefore(timeStop)) {
                motoOpPoints.add(computeMotoOpPoint(dataPoint.getRpm(), 1, 2));
            }
        }

//        Integrate fuel consumption rate based on (dt) to get fuelConsumed
        int fuelConsumed = calculateFuelConsumed(motoOpPoints);

//        Integrate water flow rate based on (dt) to get waterDelivered
        int waterDelivered = calculateWaterConsumed(motoOpPoints);

//        Input RPM timeseries and (dt) into computeServiceTime to get actualServiceTime
        int actualServiceTimeSeconds = computeServiceTime(finalPumpDataPoints, dt);

//        Convert actualServiceTime to hours for calculation
        int actualServiceTime = actualServiceTimeSeconds / 3600;

//        Compute pricing subcomponents using database priceModel
//        job🡪costFuel = job 🡪fuelConsumed * priceModel🡪fuelRate
        int costFuel = fuelConsumed * fuelRate;

//        job 🡪costRider = job 🡪actualServiceTime [hours] * priceModel🡪riderRate
        int costRider = actualServiceTime * riderRate;

//        job 🡪costTransport = priceModel🡪transportFee
        int costTransport = transportFee;

//        job 🡪costBranch = priceModel🡪branchRate
        int costBranch = branchRate;

//        compute irrigationPrice
//        job🡪irrigationPrice = costFuel + costRider + costTransport + costBranch
        int irrigationPrice = costFuel + costRider + costTransport + costBranch;

//        round job 🡪irrigationPrice using priceModel🡪roundToNearest (default 500 UGX)
        return (int) Math.round(irrigationPrice / 100.0) * 100;
    }

    private static int calculateFuelConsumed(ArrayList<MotoOpPoint> motoOpPoints) {
        int fuelConsumed = 0;
        for (MotoOpPoint motoOpPoint : motoOpPoints) {
            fuelConsumed += motoOpPoint.getFuelConsumptionRate() * dt;
        }

        return fuelConsumed;
    }

    private static int calculateWaterConsumed(ArrayList<MotoOpPoint> motoOpPoints) {
        int waterConsumed = 0;
        for (MotoOpPoint motoOpPoint : motoOpPoints) {
            waterConsumed += motoOpPoint.getWaterFlowRate() * dt;
        }

        return waterConsumed;
    }

    // Process data by splitting it into it's various packets
    private static TimeSeries processBytes(String pumpDataPacket) {
        String[] splitPumpDataPacket = pumpDataPacket.split("-");
        String packetId = splitPumpDataPacket[0];

        //Data Point 1
        int timestamp1 = convertPacketToDecimal(reverseArray(Arrays.copyOfRange(splitPumpDataPacket, 1, 5)));
        int rpm1 = convertPacketToDecimal(reverseArray(Arrays.copyOfRange(splitPumpDataPacket, 5, 7)));
        DataPoint dataPoint1 = new DataPoint(timestamp1, rpm1);

        //Data Point 2
        int timestamp2 = convertPacketToDecimal(reverseArray(Arrays.copyOfRange(splitPumpDataPacket, 7, 11)));
        int rpm2 = convertPacketToDecimal(reverseArray(Arrays.copyOfRange(splitPumpDataPacket, 11, 13)));
        DataPoint dataPoint2 = new DataPoint(timestamp2, rpm2);

        //Data Point 3
        int timestamp3 = convertPacketToDecimal(reverseArray(Arrays.copyOfRange(splitPumpDataPacket, 13, 17)));
        int rpm3 = convertPacketToDecimal(reverseArray(Arrays.copyOfRange(splitPumpDataPacket, 17, 19)));
        DataPoint dataPoint3 = new DataPoint(timestamp3, rpm3);

        //Data Point 4
        int timestamp4 = convertPacketToDecimal(reverseArray(Arrays.copyOfRange(splitPumpDataPacket, 19, 23)));
        int rpm4 = convertPacketToDecimal(reverseArray(Arrays.copyOfRange(splitPumpDataPacket, 23, 25)));
        DataPoint dataPoint4 = new DataPoint(timestamp4, rpm4);

        return new TimeSeries(packetId, dataPoint1, dataPoint2, dataPoint3, dataPoint4);
    }

    //This will do the conversion from Little Endian to Big Endian by reversing the point values
    private static String[] reverseArray(String[] copyOfRange) {
        for (int i = 0; i < copyOfRange.length / 2; i++) {
            String temp = copyOfRange[i];
            copyOfRange[i] = copyOfRange[copyOfRange.length - i - 1];
            copyOfRange[copyOfRange.length - i - 1] = temp;
        }

        return copyOfRange;
    }

    //This will convert the Little Endian data into Decimal
    private static int convertPacketToDecimal(String[] timestamp1) {
        StringBuilder strBuilder = new StringBuilder();
        for (String s : timestamp1) {
            strBuilder.append(s);
        }
        String hex = strBuilder.toString();
        return Integer.parseInt(hex, 16);
    }
}
