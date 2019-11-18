package com.forx.irrigation.rider.models;

@SuppressWarnings({"unused", "FieldCanBeLocal"})
public class PriceModelItem {

    private float targetRpm;
    private float branchRate;
    private float transportRate;
    private float riderRate;
    private float fuelRate;
    private float roundToNearest;

    public PriceModelItem() {
        //No-op
    }

    public float getTargetRpm() {
        return targetRpm;
    }

    public void setTargetRpm(float targetRpm) {
        this.targetRpm = targetRpm;
    }

    public float getBranchRate() {
        return branchRate;
    }

    public void setBranchRate(float branchRate) {
        this.branchRate = branchRate;
    }

    public float getTransportRate() {
        return transportRate;
    }

    public void setTransportRate(float transportRate) {
        this.transportRate = transportRate;
    }

    public float getRiderRate() {
        return riderRate;
    }

    public void setRiderRate(float riderRate) {
        this.riderRate = riderRate;
    }

    public float getFuelRate() {
        return fuelRate;
    }

    public void setFuelRate(float fuelRate) {
        this.fuelRate = fuelRate;
    }

    public float getRoundToNearest() {
        return roundToNearest;
    }

    public void setRoundToNearest(float roundToNearest) {
        this.roundToNearest = roundToNearest;
    }
}