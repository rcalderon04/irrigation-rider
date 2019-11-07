package com.forx.irrigation.rider.models;

@SuppressWarnings("unused")
public class MotoOpPoint {

    private double fuelConsumptionRate;
    private double waterFlowRate;

    public MotoOpPoint(double fuelConsumptionRate, double waterFlowRate) {
        this.fuelConsumptionRate = fuelConsumptionRate;
        this.waterFlowRate = waterFlowRate;
    }

    public double getFuelConsumptionRate() {
        return fuelConsumptionRate;
    }

    public void setFuelConsumptionRate(double fuelConsumptionRate) {
        this.fuelConsumptionRate = fuelConsumptionRate;
    }

    public double getWaterFlowRate() {
        return waterFlowRate;
    }

    public void setWaterFlowRate(double waterFlowRate) {
        this.waterFlowRate = waterFlowRate;
    }
}