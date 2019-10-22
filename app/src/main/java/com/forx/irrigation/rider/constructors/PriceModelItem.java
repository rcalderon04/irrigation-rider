package com.forx.irrigation.rider.constructors;

@SuppressWarnings({"unused", "FieldCanBeLocal"})
public class PriceModelItem {

    private String version;
    private float fuelCostConversion;
    private float rpmFuelConversion;
    private float timeCostConversion;

    public PriceModelItem() {
        //No-op
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public float getFuelCostConversion() {
        return fuelCostConversion;
    }

    public void setFuelCostConversion(float fuelCostConversion) {
        this.fuelCostConversion = fuelCostConversion;
    }

    public float getRpmFuelConversion() {
        return rpmFuelConversion;
    }

    public void setRpmFuelConversion(float rpmFuelConversion) {
        this.rpmFuelConversion = rpmFuelConversion;
    }

    public float getTimeCostConversion() {
        return timeCostConversion;
    }

    public void setTimeCostConversion(float timeCostConversion) {
        this.timeCostConversion = timeCostConversion;
    }
}