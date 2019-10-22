package com.forx.irrigation.rider.constructors;

@SuppressWarnings("unused")
public class FarmerItem {

    private String key;
    private String name;
    private String phoneNumber;
    private String picture;
    private int groupId;
    private String plotAddress;
    private LocationItem farmLocation;
    private LocationItem waterSourceLocation;
    private int waterSourceType;
    private int plotSize;
    private boolean active;
    private String lastService;
    private int hoseLength;
    private int numberOfHoses;
    private int serviceTime;
    private String soilType;
    private String barCode;

    public FarmerItem() {
        //No-op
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

    public int getGroupId() {
        return groupId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }

    public String getPlotAddress() {
        return plotAddress;
    }

    public void setPlotAddress(String plotAddress) {
        this.plotAddress = plotAddress;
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

    public int getWaterSourceType() {
        return waterSourceType;
    }

    public void setWaterSourceType(int waterSourceType) {
        this.waterSourceType = waterSourceType;
    }

    public int getPlotSize() {
        return plotSize;
    }

    public void setPlotSize(int plotSize) {
        this.plotSize = plotSize;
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

    public int getNumberOfHoses() {
        return numberOfHoses;
    }

    public void setNumberOfHoses(int numberOfHoses) {
        this.numberOfHoses = numberOfHoses;
    }

    public int getServiceTime() {
        return serviceTime;
    }

    public void setServiceTime(int serviceTime) {
        this.serviceTime = serviceTime;
    }

    public String getSoilType() {
        return soilType;
    }

    public void setSoilType(String soilType) {
        this.soilType = soilType;
    }

    public String getBarCode() {
        return barCode;
    }

    public void setBarCode(String barCode) {
        this.barCode = barCode;
    }
}