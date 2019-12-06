package com.forx.irrigation.rider.models;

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
    private double actualServiceTime;
    private String hardwareId;
    private double costFuel;
    private double costRider;
    private double costTransport;
    private double costBranch;
    private double irrigationPrice;
    private int additionalServicesPrice;
    private int totalPrice;
    private int agreedUponPrice;
    private double fuelConsumed;
    private double waterDelivered;
    private int moneyOwedToRider;
    private int soilDepletion;
    private int weedPresenceLevel;
    private String farmPhotograph;
    private String soilType;
    private String location;
    private int finalTimerValue;
    private double recommendedServiceTime;
    private boolean defaultPricing;
    private String appVersion;
    private String transactionKey;

    public JobItem() {
        //No-op
    }

    public JobItem(TransactionItem transaction) {
        this.key = transaction.getJobKey();
        this.riderKey = transaction.getRiderKey();
        this.riderName = transaction.getRiderName();
        this.farmerKey = transaction.getFarmerKey();
        this.farmerName = transaction.getFarmerName();
        this.plotSize = transaction.getPlotSize();
        this.farmerPhoneNumber = transaction.getFarmerPhoneNumber();
        this.jobCreationDate = transaction.getJobCreationDate();
        this.irrigationDate = transaction.getIrrigationDate();
        this.status = transaction.getStatus();
        this.irrigationStart = transaction.getIrrigationStart();
        this.irrigationStop = transaction.getIrrigationStop();
        this.actualServiceTime = transaction.getActualServiceTime();
        this.hardwareId = transaction.getHardwareId();
        this.costFuel = transaction.getCostFuel();
        this.costRider = transaction.getCostRider();
        this.costTransport = transaction.getCostTransport();
        this.costBranch = transaction.getCostBranch();
        this.irrigationPrice = transaction.getIrrigationPrice();
        this.additionalServicesPrice = transaction.getAdditionalServicesPrice();
        this.totalPrice = transaction.getTotalPrice();
        this.agreedUponPrice = transaction.getAgreedUponPrice();
        this.fuelConsumed = transaction.getFuelConsumed();
        this.waterDelivered = transaction.getWaterDelivered();
        this.moneyOwedToRider = transaction.getMoneyOwedToRider();
        this.soilDepletion = transaction.getSoilDepletion();
        this.weedPresenceLevel = transaction.getWeedPresenceLevel();
        this.farmPhotograph = transaction.getFarmPhotograph();
        this.soilType = transaction.getSoilType();
        this.location = transaction.getLocation();
        this.finalTimerValue = transaction.getFinalTimerValue();
        this.recommendedServiceTime = transaction.getRecommendedServiceTime();
        this.defaultPricing = transaction.isDefaultPricing();
        this.appVersion = transaction.getAppVersion();
        this.transactionKey = transaction.getKey();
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

    public double getActualServiceTime() {
        return actualServiceTime;
    }

    public void setActualServiceTime(double actualServiceTime) {
        this.actualServiceTime = actualServiceTime;
    }

    public String getHardwareId() {
        return hardwareId;
    }

    public void setHardwareId(String hardwareId) {
        this.hardwareId = hardwareId;
    }

    public double getCostFuel() {
        return costFuel;
    }

    public void setCostFuel(double costFuel) {
        this.costFuel = costFuel;
    }

    public double getCostRider() {
        return costRider;
    }

    public void setCostRider(double costRider) {
        this.costRider = costRider;
    }

    public double getCostTransport() {
        return costTransport;
    }

    public void setCostTransport(double costTransport) {
        this.costTransport = costTransport;
    }

    public double getCostBranch() {
        return costBranch;
    }

    public void setCostBranch(double costBranch) {
        this.costBranch = costBranch;
    }

    public double getIrrigationPrice() {
        return irrigationPrice;
    }

    public void setIrrigationPrice(double irrigationPrice) {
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

    public double getFuelConsumed() {
        return fuelConsumed;
    }

    public void setFuelConsumed(double fuelConsumed) {
        this.fuelConsumed = fuelConsumed;
    }

    public double getWaterDelivered() {
        return waterDelivered;
    }

    public void setWaterDelivered(double waterDelivered) {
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

    public int getFinalTimerValue() {
        return finalTimerValue;
    }

    public void setFinalTimerValue(int finalTimerValue) {
        this.finalTimerValue = finalTimerValue;
    }

    public double getRecommendedServiceTime() {
        return recommendedServiceTime;
    }

    public void setRecommendedServiceTime(double recommendedServiceTime) {
        this.recommendedServiceTime = recommendedServiceTime;
    }

    public boolean isDefaultPricing() {
        return defaultPricing;
    }

    public void setDefaultPricing(boolean defaultPricing) {
        this.defaultPricing = defaultPricing;
    }

    public String getAppVersion() {
        return appVersion;
    }

    public void setAppVersion(String appVersion) {
        this.appVersion = appVersion;
    }

    public String getTransactionKey() {
        return transactionKey;
    }

    public void setTransactionKey(String transactionKey) {
        this.transactionKey = transactionKey;
    }
}