package com.forx.irrigation.rider.constructors;

@SuppressWarnings("unused")
public class FarmerItem {

    private String key;
    private String name;
    private String phoneNumber;
    private String picture;
    private String physicalAddress;
    private LocationItem farmLocation;
    private LocationItem waterSourceLocation;
    private boolean active;
    private String lastService;
    private int hoseLength;
    private String soilType;
    private int barCode;

    public FarmerItem() {
        //No-op
    }

    public FarmerItem(String name, String phoneNumber, String physicalAddress, LocationItem farmLocation, LocationItem waterSourceLocation, int hoseLength, String soilType, int barCode) {
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.physicalAddress = physicalAddress;
        this.farmLocation = farmLocation;
        this.waterSourceLocation = waterSourceLocation;
        this.active = true;
        this.hoseLength = hoseLength;
        this.soilType = soilType;
        this.barCode = barCode;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getPicture() {
        return picture;
    }

    public void setPicture(String picture) {
        this.picture = picture;
    }

    public String getPhysicalAddress() {
        return physicalAddress;
    }

    public void setPhysicalAddress(String physicalAddress) {
        this.physicalAddress = physicalAddress;
    }

    public LocationItem getFarmLocation() {
        return farmLocation;
    }

    public void setFarmLocation(LocationItem farmLocation) {
        this.farmLocation = farmLocation;
    }

    public LocationItem getWaterSourceLocation() {
        return waterSourceLocation;
    }

    public void setWaterSourceLocation(LocationItem waterSourceLocation) {
        this.waterSourceLocation = waterSourceLocation;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getLastService() {
        return lastService;
    }

    public void setLastService(String lastService) {
        this.lastService = lastService;
    }

    public int getHoseLength() {
        return hoseLength;
    }

    public void setHoseLength(int hoseLength) {
        this.hoseLength = hoseLength;
    }

    public String getSoilType() {
        return soilType;
    }

    public void setSoilType(String soilType) {
        this.soilType = soilType;
    }

    public int getBarCode() {
        return barCode;
    }

    public void setBarCode(int barCode) {
        this.barCode = barCode;
    }
}