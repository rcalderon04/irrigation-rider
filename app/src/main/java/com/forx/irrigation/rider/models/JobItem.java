package com.forx.irrigation.rider.models;

import java.util.ArrayList;

import static com.forx.irrigation.rider.utils.Utils.generateTimestamp;

public class JobItem {

    private String key;
    private String riderKey;
    private String riderName;
    private String farmerKey;
    private String farmerName;
    private int plotSize;
    private String farmerPhoneNumber;
    private String jobCreationDate;
    private String irrigationDate;
    private int status;
    private String irrigationStart;
    private String irrigationStop;
    private int actualServiceTime;
    private String hardwareId;
    private float costFuel;
    private float costRider;
    private float costTransport;
    private float costBranch;
    private float irrigationPrice;
    private int additionalServicesPrice;
    private int totalPrice;
    private int agreedUponPrice;
    private ArrayList<DataPoint> hardwareTimeSeries;
    private int fuelConsumed;
    private int waterDelivered;
    private int moneyOwedToRider;
    private int soilDepletion;
    private int weedPresenceLevel;
    private String farmPhotograph;
    private String soilType;
    private String location;

    public JobItem() {
        //No-op
    }

    public JobItem(FarmerItem farmer, RiderItem rider) {
        this.riderKey = rider.getKey();
        this.riderName = rider.getName();
        this.farmerKey = farmer.getKey();
        this.farmerName = farmer.getName();
        this.plotSize = farmer.getPlotSize();
        this.farmerPhoneNumber = farmer.getPhoneNumber();
        this.soilType = farmer.getSoilType();
        this.location = farmer.getPlotAddress();
        this.status = 1;
        this.jobCreationDate = generateTimestamp();
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getRiderKey() {
        return riderKey;
    }

    public void setRiderKey(String riderKey) {
        this.riderKey = riderKey;
    }

    public String getRiderName() {
        return riderName;
    }

    public void setRiderName(String riderName) {
        this.riderName = riderName;
    }

    public String getFarmerKey() {
        return farmerKey;
    }

    public void setFarmerKey(String farmerKey) {
        this.farmerKey = farmerKey;
    }

    public String getFarmerName() {
        return farmerName;
    }

    public void setFarmerName(String farmerName) {
        this.farmerName = farmerName;
    }

    public int getPlotSize() {
        return plotSize;
    }

    public void setPlotSize(int plotSize) {
        this.plotSize = plotSize;
    }

    public String getFarmerPhoneNumber() {
        return farmerPhoneNumber;
    }

    public void setFarmerPhoneNumber(String farmerPhoneNumber) {
        this.farmerPhoneNumber = farmerPhoneNumber;
    }

    public String getJobCreationDate() {
        return jobCreationDate;
    }

    public void setJobCreationDate(String jobCreationDate) {
        this.jobCreationDate = jobCreationDate;
    }

    public String getIrrigationDate() {
        return irrigationDate;
    }

    public void setIrrigationDate(String irrigationDate) {
        this.irrigationDate = irrigationDate;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getIrrigationStart() {
        return irrigationStart;
    }

    public void setIrrigationStart(String irrigationStart) {
        this.irrigationStart = irrigationStart;
    }

    public String getIrrigationStop() {
        return irrigationStop;
    }

    public void setIrrigationStop(String irrigationStop) {
        this.irrigationStop = irrigationStop;
    }

    public int getActualServiceTime() {
        return actualServiceTime;
    }

    public void setActualServiceTime(int actualServiceTime) {
        this.actualServiceTime = actualServiceTime;
    }

    public String getHardwareId() {
        return hardwareId;
    }

    public void setHardwareId(String hardwareId) {
        this.hardwareId = hardwareId;
    }

    public float getCostFuel() {
        return costFuel;
    }

    public void setCostFuel(float costFuel) {
        this.costFuel = costFuel;
    }

    public float getCostRider() {
        return costRider;
    }

    public void setCostRider(float costRider) {
        this.costRider = costRider;
    }

    public float getCostTransport() {
        return costTransport;
    }

    public void setCostTransport(float costTransport) {
        this.costTransport = costTransport;
    }

    public float getCostBranch() {
        return costBranch;
    }

    public void setCostBranch(float costBranch) {
        this.costBranch = costBranch;
    }

    public float getIrrigationPrice() {
        return irrigationPrice;
    }

    public void setIrrigationPrice(float irrigationPrice) {
        this.irrigationPrice = irrigationPrice;
    }

    public int getAdditionalServicesPrice() {
        return additionalServicesPrice;
    }

    public void setAdditionalServicesPrice(int additionalServicesPrice) {
        this.additionalServicesPrice = additionalServicesPrice;
    }

    public int getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(int totalPrice) {
        this.totalPrice = totalPrice;
    }

    public int getAgreedUponPrice() {
        return agreedUponPrice;
    }

    public void setAgreedUponPrice(int agreedUponPrice) {
        this.agreedUponPrice = agreedUponPrice;
    }

    public ArrayList<DataPoint> getHardwareTimeSeries() {
        return hardwareTimeSeries;
    }

    public void setHardwareTimeSeries(ArrayList<DataPoint> hardwareTimeSeries) {
        this.hardwareTimeSeries = hardwareTimeSeries;
    }

    public int getFuelConsumed() {
        return fuelConsumed;
    }

    public void setFuelConsumed(int fuelConsumed) {
        this.fuelConsumed = fuelConsumed;
    }

    public int getWaterDelivered() {
        return waterDelivered;
    }

    public void setWaterDelivered(int waterDelivered) {
        this.waterDelivered = waterDelivered;
    }

    public int getMoneyOwedToRider() {
        return moneyOwedToRider;
    }

    public void setMoneyOwedToRider(int moneyOwedToRider) {
        this.moneyOwedToRider = moneyOwedToRider;
    }

    public int getSoilDepletion() {
        return soilDepletion;
    }

    public void setSoilDepletion(int soilDepletion) {
        this.soilDepletion = soilDepletion;
    }

    public int getWeedPresenceLevel() {
        return weedPresenceLevel;
    }

    public void setWeedPresenceLevel(int weedPresenceLevel) {
        this.weedPresenceLevel = weedPresenceLevel;
    }

    public String getFarmPhotograph() {
        return farmPhotograph;
    }

    public void setFarmPhotograph(String farmPhotograph) {
        this.farmPhotograph = farmPhotograph;
    }

    public String getSoilType() {
        return soilType;
    }

    public void setSoilType(String soilType) {
        this.soilType = soilType;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }
}