package com.forx.irrigation.rider.constructors;

@SuppressWarnings({"unused", "FieldCanBeLocal"})
public class PriceModelItem {

    private String version;
    private int fuelCostConversion;
    private int rpmFuelConversion;
    private int timeCostConversion;

    public PriceModelItem() {
        //No-op
    }

    public PriceModelItem(String version, int fuelCostConversion, int rpmFuelConversion, int timeCostConversion) {
        this.version = version;
        this.fuelCostConversion = fuelCostConversion;
        this.rpmFuelConversion = rpmFuelConversion;
        this.timeCostConversion = timeCostConversion;
    }
}