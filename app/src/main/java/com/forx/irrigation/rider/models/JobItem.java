package com.forx.irrigation.rider.models;

import static com.forx.irrigation.rider.utils.Utils.generateTimestamp;

@SuppressWarnings("unused")
public class JobItem {

    private String key;
    private String riderKey;
    private String riderName;
    private String farmerKey;
    private String farmerName;
    private String farmerPhoneNumber;
    private String soilType;
    private String location;
    private String irrigationStart;
    private String irrigationStop;
    private int totalCost;
    private int agreedOnPrice;
    private int moneyOwedToRider;
    private String hardwareTimeSeries;
    private int status;
    private String time;

    public JobItem() {
        //No-op
    }

    public JobItem(FarmerItem farmer, RiderItem rider) {
        this.riderKey = rider.getKey();
        this.riderName = rider.getName();
        this.farmerKey = farmer.getKey();
        this.farmerName = farmer.getName();
        this.farmerPhoneNumber = farmer.getPhoneNumber();
        this.soilType = farmer.getSoilType();
        this.location = farmer.getPlotAddress();
        this.status = 1;
        this.time = generateTimestamp();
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

    public String getFarmerPhoneNumber() {
        return farmerPhoneNumber;
    }

    public void setFarmerPhoneNumber(String farmerPhoneNumber) {
        this.farmerPhoneNumber = farmerPhoneNumber;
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

    public int getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(int totalCost) {
        this.totalCost = totalCost;
    }

    public int getAgreedOnPrice() {
        return agreedOnPrice;
    }

    public void setAgreedOnPrice(int agreedOnPrice) {
        this.agreedOnPrice = agreedOnPrice;
    }

    public int getMoneyOwedToRider() {
        return moneyOwedToRider;
    }

    public void setMoneyOwedToRider(int moneyOwedToRider) {
        this.moneyOwedToRider = moneyOwedToRider;
    }

    public String getHardwareTimeSeries() {
        return hardwareTimeSeries;
    }

    public void setHardwareTimeSeries(String hardwareTimeSeries) {
        this.hardwareTimeSeries = hardwareTimeSeries;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }
}