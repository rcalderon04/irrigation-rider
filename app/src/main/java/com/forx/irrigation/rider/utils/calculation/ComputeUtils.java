package com.forx.irrigation.rider.utils.calculation;

import com.forx.irrigation.rider.models.DataPoint;
import com.forx.irrigation.rider.models.JobItem;
import com.forx.irrigation.rider.models.MotoOpPoint;
import com.forx.irrigation.rider.models.PriceModelItem;
import com.forx.irrigation.rider.models.TimeSeries;

import org.joda.time.DateTime;

import java.util.ArrayList;
import java.util.Arrays;

import static com.forx.irrigation.rider.utils.Utils.formatIrrigationTime;
import static com.forx.irrigation.rider.utils.Utils.formatTime;
import static com.forx.irrigation.rider.utils.calculation.ComputeMotoOpPoint.computeMotoOpPoint;
import static com.forx.irrigation.rider.utils.calculation.ComputeMotoOpPoint.computeServiceTime;

public class ComputeUtils {

    //Constants: To be referenced from the database
    private static int branchRate = 1000;
    private static int transportRate = 2000;
    private static int riderRate = 3000;
    private static int fuelRate = 4000;
    private static int targetRpm = 3000;
    private static int dt = 64;

    public static int calculateIrrigationCost(PriceModelItem priceModel, JobItem job, ArrayList<String> pumpTimeSeries) {
        DateTime timeStart = new DateTime(formatTime(job.getIrrigationStart()));
        DateTime timeStop = new DateTime(formatTime(job.getIrrigationStop()));
        ArrayList<TimeSeries> pumpTimeSeriesData = new ArrayList<>();
        ArrayList<DataPoint> finalPumpDataPoints = new ArrayList<>();

        if (pumpTimeSeries.size() > 0) {
//        Get timeseries data from motorcycle pump hardware
//        RPM measurements will be evenly spaced in time (dt)
//                Only use hardware data between start and stop timestamps generated from RIDER APP.
            //Break down the data into decimal data. We now have decimal timeseries data to process
            for (String pumpData : pumpTimeSeries) {
                pumpTimeSeriesData.add(processBytes(pumpData));
            }

            //Make the timeseries one array
            // !!!adjust to 40 data points per packet!!!
            for (TimeSeries timeSeries : pumpTimeSeriesData) {
                finalPumpDataPoints.add(timeSeries.getDataPoint1());
                finalPumpDataPoints.add(timeSeries.getDataPoint2());
                finalPumpDataPoints.add(timeSeries.getDataPoint3());
                finalPumpDataPoints.add(timeSeries.getDataPoint4());
            }
        } else {
            //Create default timeseries
            for (int i = 0; i < 256; i++) {
                finalPumpDataPoints.add(new DataPoint(0, targetRpm));
            }
        }
/*
    [timeStart, 3000],
    [timeStop, 3000]

    DEFAULT --> serviceTime = job.TimerCounterValue
                fuelRate, flowRate = computeMotoOpPoint(3000,HOSE,ELEV)
                fuel = serviceTime * fuelRate
                water = serviceTime * flowRate
    
    Pump data --> 
    pumpTimeSeries : should be only values between timeStart and timeStop
    dataArray = [Nov 26, 2019 11am 00 00 ,2600],    --> fuelRate and flowRate
                [Nov 26, 2019 11am 01 04, 2700],
                [Nov 26, 2019 11am 02 08, 0],       --> not count for serviceTime
                [Nov 26, 2019 11am 03 12, 2600],
    [DATA]

    serviceTime = sum(dataArray[0]) where dataArray[1] > 1100
    fuelRate, flowRate = computeMotoOpPoint(dataArray[1],HOSE,ELEV)
    fuel = sum(64 * fuelRate[array])
    water = sum(64 * flowRate[array])


    (timeStop - timeStart)
*/

        job.setHardwareTimeSeries(finalPumpDataPoints);

//        Input RPM timeseries into computeMotoOpPoint to get operating point timeseries of fuel consumption rate and water flow rate
        ArrayList<MotoOpPoint> motoOpPoints = new ArrayList<>();
        for (DataPoint dataPoint : finalPumpDataPoints) {
            DateTime timestamp = formatIrrigationTime(dataPoint.getTimestamp());
            if (timestamp.isAfter(timeStart) && timestamp.isBefore(timeStop)) {
                motoOpPoints.add(computeMotoOpPoint(dataPoint.getRpm(), 1, 2));
                //  motoOpPoints.add(computeMotoOpPoint(dataPoint.getRpm(), farmer.numberOfHoses, farmer.pumpElevationChange));
            }
        }

//        Integrate fuel consumption rate based on (dt) to get fuelConsumed
        int fuelConsumed = calculateFuelConsumed(motoOpPoints);
        job.setFuelConsumed(fuelConsumed);

//        Integrate water flow rate based on (dt) to get waterDelivered
        int waterDelivered = calculateWaterConsumed(motoOpPoints);
        job.setWaterDelivered(waterDelivered);

//        Input RPM timeseries and (dt) into computeServiceTime to get actualServiceTime
        int actualServiceTimeSeconds = computeServiceTime(finalPumpDataPoints, dt);

//        Convert actualServiceTime to hours for calculation
        int actualServiceTime = actualServiceTimeSeconds / 3600;
        job.setActualServiceTime(actualServiceTime);

//        Compute pricing subcomponents using database priceModel
//        job🡪costFuel = job 🡪fuelConsumed * priceModel🡪fuelRate
        float costFuel = fuelConsumed * priceModel.getFuelRate();
        job.setCostFuel(costFuel);

//        job 🡪costRider = job 🡪actualServiceTime [hours] * priceModel🡪riderRate
        float costRider = actualServiceTime * priceModel.getRiderRate();
        job.setCostRider(costRider);

//        job 🡪costTransport = priceModel🡪transportFee
        float costTransport = priceModel.getTransportRate();
        job.setCostTransport(costTransport);

//        job 🡪costBranch = priceModel🡪branchRate
        float costBranch = priceModel.getBranchRate();
        job.setCostBranch(costBranch);

//        compute irrigationPrice
//        job🡪irrigationPrice = costFuel + costRider + costTransport + costBranch
        float irrigationPrice = costFuel + costRider + costTransport + costBranch;
        job.setIrrigationPrice(irrigationPrice);

//        round job 🡪irrigationPrice using priceModel🡪roundToNearest (default 500 UGX)
        // check to see if this ROUNDS UP??
        // should round up or down
        // could look at using MOD instead
        return (int) (Math.round(irrigationPrice / priceModel.getRoundToNearest()) * priceModel.getRoundToNearest());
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
        String[] splitPumpDataPacket = pumpDataPacket.split(" ");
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
    public static String[] reverseArray(String[] copyOfRange) {
        for (int i = 0; i < copyOfRange.length / 2; i++) {
            String temp = copyOfRange[i];
            copyOfRange[i] = copyOfRange[copyOfRange.length - i - 1];
            copyOfRange[copyOfRange.length - i - 1] = temp;
        }

        return copyOfRange;
    }

    //This will convert the Little Endian data into Decimal
    public static int convertPacketToDecimal(String[] data) {
        StringBuilder strBuilder = new StringBuilder();
        for (String s : data) {
            strBuilder.append(s);
        }
        String hex = strBuilder.toString();
        return Integer.parseInt(hex, 16);
    }
}
