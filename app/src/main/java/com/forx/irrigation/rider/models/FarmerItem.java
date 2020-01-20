package com.forx.irrigation.rider.models;

@SuppressWarnings("unused")
public class FarmerItem {

    private String key;
    private String name;
    private String phoneNumber;
    private String picture;
    private String groupId;
    private String plotAddress;
    private String farmLocation;
    private String waterSourceType;
    private String waterSourceLocation;
    private int plotSize;
    private int hoseLengthRequired;
    private int numberOfHoses;
    private int pumpElevationChange;
    private String soilType;
    private int serviceTime;
    private int recommendedTotalWater;
    private int recommendedPumpFlowRate;
    private String farmerBarCode;
    private long riderId;
    private String riderName;
    private String lastService;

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

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public String getPlotAddress() {
        return plotAddress;
    }

    public void setPlotAddress(String plotAddress) {
        this.plotAddress = plotAddress;
    }

    public String getFarmLocation() {
        return farmLocation;
    }

    public void setFarmLocation(String farmLocation) {
        this.farmLocation = farmLocation;
    }

    public String getWaterSourceType() {
        return waterSourceType;
    }

    public void setWaterSourceType(String waterSourceType) {
        this.waterSourceType = waterSourceType;
    }

    public String getWaterSourceLocation() {
        return waterSourceLocation;
    }

    public void setWaterSourceLocation(String waterSourceLocation) {
        this.waterSourceLocation = waterSourceLocation;
    }

    public int getPlotSize() {
        return plotSize;
    }

    public void setPlotSize(int plotSize) {
        this.plotSize = plotSize;
    }

    public int getHoseLengthRequired() {
        return hoseLengthRequired;
    }

    public void setHoseLengthRequired(int hoseLengthRequired) {
        this.hoseLengthRequired = hoseLengthRequired;
    }

    public int getNumberOfHoses() {
        return numberOfHoses;
    }

    public void setNumberOfHoses(int numberOfHoses) {
        this.numberOfHoses = numberOfHoses;
    }

    public int getPumpElevationChange() {
        return pumpElevationChange;
    }

    public void setPumpElevationChange(int pumpElevationChange) {
        this.pumpElevationChange = pumpElevationChange;
    }

    public String getSoilType() {
        return soilType;
    }

    public void setSoilType(String soilType) {
        this.soilType = soilType;
    }

    public int getServiceTime() {
        return serviceTime;
    }

    public void setServiceTime(int serviceTime) {
        this.serviceTime = serviceTime;
    }

    public int getRecommendedTotalWater() {
        return recommendedTotalWater;
    }

    public void setRecommendedTotalWater(int recommendedTotalWater) {
        this.recommendedTotalWater = recommendedTotalWater;
    }

    public int getRecommendedPumpFlowRate() {
        return recommendedPumpFlowRate;
    }

    public void setRecommendedPumpFlowRate(int recommendedPumpFlowRate) {
        this.recommendedPumpFlowRate = recommendedPumpFlowRate;
    }

    public String getFarmerBarCode() {
        return farmerBarCode;
    }

    public void setFarmerBarCode(String farmerBarCode) {
        this.farmerBarCode = farmerBarCode;
    }

    public long getRiderId() {
        return riderId;
    }

    public void setRiderId(long riderId) {
        this.riderId = riderId;
    }

    public String getRiderName() {
        return riderName;
    }

    public void setRiderName(String riderName) {
        this.riderName = riderName;
    }

    public String getLastService() {
        return lastService;
    }

    public void setLastService(String lastService) {
        this.lastService = lastService;
    }
}