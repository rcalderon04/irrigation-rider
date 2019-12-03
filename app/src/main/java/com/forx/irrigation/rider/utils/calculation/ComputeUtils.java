package com.forx.irrigation.rider.utils.calculation;

import com.forx.irrigation.rider.models.DataPoint;
import com.forx.irrigation.rider.models.FarmerItem;
import com.forx.irrigation.rider.models.JobItem;
import com.forx.irrigation.rider.models.MotoOpPoint;
import com.forx.irrigation.rider.models.PriceModelItem;

import org.joda.time.DateTime;

import java.util.ArrayList;
import java.util.List;

import static com.forx.irrigation.rider.utils.Utils.formatIrrigationTime;
import static com.forx.irrigation.rider.utils.Utils.formatTime;
import static com.forx.irrigation.rider.utils.Utils.getVersionName;
import static com.forx.irrigation.rider.utils.calculation.ComputeMotoOpPoint.computeMotoOpPoint;
import static com.forx.irrigation.rider.utils.calculation.ComputeMotoOpPoint.computeServiceTime;

public class ComputeUtils {

    //Constants: To be referenced from the database
    private static int branchRate = 1000;
    private static int transportRate = 2000;
    private static int riderRate = 3000;
    private static int fuelRate = 4000;
    private static double dt = 64;
    public static int targetRpm = 3000;

    //Values
    private double fuelConsumed;
    private double waterDelivered;
    private double actualServiceTimeSeconds;
    private double actualServiceTime;
    private double actualServiceTimeCounted;

    //Others
    private PriceModelItem priceModel;
    private JobItem job;
    private FarmerItem farmer;
    private DateTime timeStart;
    private DateTime timeStop;
    private ArrayList<DataPoint> finalPumpDataPoints;
    private ArrayList<String> pumpTimeSeries;

    public ComputeUtils(PriceModelItem priceModel, JobItem job, FarmerItem farmer, ArrayList<String> pumpTimeSeries, double actualServiceTime) {
        this.priceModel = priceModel;
        this.job = job;
        this.farmer = farmer;
        this.pumpTimeSeries = pumpTimeSeries;
        this.actualServiceTimeCounted = actualServiceTime;
        this.timeStart = new DateTime(formatTime(job.getIrrigationStart()));
        this.timeStop = new DateTime(formatTime(job.getIrrigationStop()));
        this.finalPumpDataPoints = new ArrayList<>();
    }

    public int calculateIrrigationCost() {
        /*******************************************************************************************
         Checking for SIZE of pumpTimeSeries doesn't handle the case where hardwareData was gathered by
         0 data is within the START/STOP timestamps. This is listed in the BUG report
         ********************************************************************************************/
        if (pumpTimeSeries.size() > 0) {
//        Get timeseries data from motorcycle pump hardware
//        RPM measurements will be evenly spaced in time (dt)
//                Only use hardware data between start and stop timestamps generated from RIDER APP.
            //Break down the data into decimal data. We now have decimal timeseries data to process


            //Make the timeseries one array
            // !!!adjust to 40 data points per packet!!!
            /*******************************************************************************************
             This looks like you are looping through each PACKET. Are you storing the finalPumpDataPoints as an
             array for each PACKET? it looks like you are just storing a single dataPoint for each PACKET, which
             is incorrect, there should be 40 data points per PACKET, and 64 PACKETS
             ********************************************************************************************/
            for (String pumpData : pumpTimeSeries) {
                finalPumpDataPoints.addAll(processBytes(pumpData));
            }

        /*  is finalPumpDataPoints sorted by TIMESTAMP??
            could this be saved as a large ARRAY of sorted TIMESTAMPS. I think that would be easier than handling
            64 arrays of 40 data points, could just be an array of 2560 data points
        */


          /*  Pump data -->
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

//        Input RPM timeseries into computeMotoOpPoint to get operating point timeseries of fuel consumption rate and water flow rate
            ArrayList<MotoOpPoint> motoOpPoints = new ArrayList<>();
            for (DataPoint dataPoint : finalPumpDataPoints) {
                DateTime timestamp = formatIrrigationTime(dataPoint.getTimestamp());
                if (timestamp.isAfter(timeStart) && timestamp.isBefore(timeStop)) {
                    MotoOpPoint motoOpPoint = computeMotoOpPoint(dataPoint.getRpm(), farmer.getNumberOfHoses(), farmer.getPumpElevationChange());
                    //Only add moto op points that contain values
                    if (motoOpPoint.getFuelConsumptionRate() > 0 && motoOpPoint.getWaterFlowRate() > 0) {
                        motoOpPoints.add(motoOpPoint);
                    }
                }
            }

            if (motoOpPoints.size() > 0) {
//        Integrate fuel consumption rate based on (dt) to get fuelConsumed
                fuelConsumed = calculateFuelConsumed(motoOpPoints);

//        Integrate water flow rate based on (dt) to get waterDelivered
                waterDelivered = calculateWaterConsumed(motoOpPoints);

                /*******************************************************************************************
                 computeServiceTime() only handles if DATA is extracted from PUMP hardware
                 ********************************************************************************************/
//        Input RPM timeseries and (dt) into computeServiceTime to get actualServiceTime
                actualServiceTimeSeconds = computeServiceTime(finalPumpDataPoints, dt);
                //        Convert actualServiceTime to hours for calculation
                actualServiceTime = actualServiceTimeSeconds / 3600;
            } else {
                calculateDefaultPrice();
            }
        } else {
            calculateDefaultPrice();
        }

//        Compute pricing subcomponents using database priceModel
//        job🡪costFuel = job 🡪fuelConsumed * priceModel🡪fuelRate
        double costFuel = fuelConsumed * priceModel.getFuelRate();

//        job 🡪costRider = job 🡪actualServiceTime [hours] * priceModel🡪riderRate [UGX/hour]
        double costRider = actualServiceTime * priceModel.getRiderRate();

//        job 🡪costTransport = priceModel🡪transportFee
        double costTransport = priceModel.getTransportRate();

//        job 🡪costBranch = priceModel🡪branchRate
        double costBranch = priceModel.getBranchRate();

//        compute irrigationPrice
//        job🡪irrigationPrice = costFuel + costRider + costTransport + costBranch
        double irrigationPrice = costFuel + costRider + costTransport + costBranch;

        job.setCostFuel(costFuel);
        job.setCostRider(costRider);
        job.setCostTransport(costTransport);
        job.setCostBranch(costBranch);
        job.setHardwareTimeSeries(finalPumpDataPoints);
        job.setFuelConsumed(fuelConsumed);
        job.setWaterDelivered(waterDelivered);
        job.setActualServiceTime(actualServiceTime);
        job.setIrrigationPrice(irrigationPrice);
        job.setAppVersion(getVersionName());

/*******************************************************************************************
 Why is rounding COMMMENTED out???
 ********************************************************************************************/
//        round job 🡪irrigationPrice using priceModel🡪roundToNearest (default 500 UGX)
//        return (int) (Math.round(irrigationPrice / priceModel.getRoundToNearest()) * priceModel.getRoundToNearest());

        return (int) irrigationPrice;
    }

    private void calculateDefaultPrice() {
        job.setDefaultPricing(true);
                   /* Create default timeseries
                [timeStart, 3000],
                [timeStop, 3000]

            DEFAULT --> serviceTime = job.TimerCounterValue
            fuelRate, flowRate = computeMotoOpPoint(3000,HOSE,ELEV)
            fuel = serviceTime * fuelRate
            water = serviceTime * flowRate*/
        /*******************************************************************************************
         looks like serviceTime is not used for job.setActualServiceTime
         make sure to convert to HOURS for use with pricing
         targetRpm should use priceModel.targetRpm()
         ********************************************************************************************/
        actualServiceTimeSeconds = actualServiceTimeCounted;
        //        Convert actualServiceTime to hours for calculation
        actualServiceTime = actualServiceTimeSeconds / 3600;
        MotoOpPoint motoOpPoint = computeMotoOpPoint((int) priceModel.getTargetRpm(), farmer.getNumberOfHoses(), farmer.getPumpElevationChange());
        // actualServiceTime [min] * fuleConsumptionRate [min]
        fuelConsumed = actualServiceTime * 60 * motoOpPoint.getFuelConsumptionRate();
        waterDelivered = actualServiceTime * 60 * motoOpPoint.getWaterFlowRate();
    }

    private int calculateFuelConsumed(ArrayList<MotoOpPoint> motoOpPoints) {
        int fuelConsumed = 0;
        for (MotoOpPoint motoOpPoint : motoOpPoints) {
            fuelConsumed += motoOpPoint.getFuelConsumptionRate() * (dt / 60);//(64/60)
        }

        return fuelConsumed;
    }

    private int calculateWaterConsumed(ArrayList<MotoOpPoint> motoOpPoints) {
        int waterConsumed = 0;
        for (MotoOpPoint motoOpPoint : motoOpPoints) {
            waterConsumed += motoOpPoint.getWaterFlowRate() * (dt / 60);//(64/60)
        }

        return waterConsumed;
    }

    // Process data by splitting it into it's various packets
    /*  this function looks like its supposed to process the each PACKET, returning 40 DATA POINTS
     */
    private ArrayList<DataPoint> processBytes(String pumpDataPacket) {

        /*******************************************************************************************
         DataPoint dataPoint, is it supposed to be an ArrayList<DataPoint>??
         dataPoint = new DataPoint(timestamp, rpm);
         when you do this, is it only saving a SINGLE data point and not the entire PACKET array??
         ********************************************************************************************/
        ArrayList<DataPoint> finalDataPoints = new ArrayList<>();
        String dataPacket = pumpDataPacket.substring(2);

        List<String> dataPoints = new ArrayList<>();
        int index = 0;
        int splitBy = 12;
        while (index < dataPacket.length()) {
            dataPoints.add(dataPacket.substring(index, Math.min(index + splitBy, dataPacket.length())));
            index += splitBy;
        }

        for (String dataPointString : dataPoints) {
            int timestamp = convertPacketToDecimal(reverseArray(dataPointString.substring(0, 8)));
            int rpm = convertPacketToDecimal(reverseArray(dataPointString.substring(Math.max(dataPointString.length() - 4, 0))));

            /*     
            HERE
            */
            finalDataPoints.add(new DataPoint(timestamp, rpm));
        }

        return finalDataPoints;
    }

    //This will do the conversion from Little Endian to Big Endian by reversing the point values
    private String[] reverseArray(String stringOfBytes) {
        String[] copyOfRange = new String[stringOfBytes.length() / 2];
        int index = 0;
        int splitBy = 2;
        for (int i = 0; index < stringOfBytes.length(); i++) {
            copyOfRange[i] = stringOfBytes.substring(index, Math.min(index + splitBy, stringOfBytes.length()));
            index += splitBy;
        }

        for (int i = 0; i < copyOfRange.length / 2; i++) {
            String temp = copyOfRange[i];
            copyOfRange[i] = copyOfRange[copyOfRange.length - i - 1];
            copyOfRange[copyOfRange.length - i - 1] = temp;
        }

        return copyOfRange;
    }

    //This will convert the Little Endian data into Decimal
    private int convertPacketToDecimal(String[] data) {
        StringBuilder strBuilder = new StringBuilder();
        for (String s : data) {
            strBuilder.append(s);
        }
        String hex = strBuilder.toString();
        return Integer.parseInt(hex, 16);
    }
}
