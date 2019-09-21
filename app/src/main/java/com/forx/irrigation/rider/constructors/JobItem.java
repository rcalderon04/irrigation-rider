package com.forx.irrigation.rider.constructors;

import static com.forx.irrigation.rider.utils.Utils.generateTimestamp;

@SuppressWarnings("unused")
public class JobItem {

    private String key;
    private String riderKey;
    private String riderName;
    private String farmerKey;
    private String farmerName;
    private String soilType;
    private String location;
    private String inventoryKey;
    private String inventoryName;
    private String status;
    private String time;

    public JobItem() {
        //No-op
    }

    public JobItem(FarmerItem farmer, RiderItem rider, InventoryItem inventory) {
        this.riderKey = rider.getKey();
        this.riderName = rider.getName();
        this.farmerKey = farmer.getKey();
        this.farmerName = farmer.getName();
        this.soilType = farmer.getSoilType();
        this.location = farmer.getPhysicalAddress();
        this.inventoryKey = inventory.getKey();
        this.inventoryName = inventory.getInventoryName();
        this.status = "In Progress";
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

    public String getInventoryKey() {
        return inventoryKey;
    }

    public void setInventoryKey(String inventoryKey) {
        this.inventoryKey = inventoryKey;
    }

    public String getInventoryName() {
        return inventoryName;
    }

    public void setInventoryName(String inventoryName) {
        this.inventoryName = inventoryName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }
}