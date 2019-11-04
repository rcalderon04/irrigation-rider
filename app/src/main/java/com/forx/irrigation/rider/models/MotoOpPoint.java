package com.forx.irrigation.rider.models;

@SuppressWarnings("unused")
public class MotoOpPoint {

    private double a;
    private double b;

    public MotoOpPoint(double a, double b) {
        this.a = a;
        this.b = b;
    }

    public double getA() {
        return a;
    }

    public void setA(double a) {
        this.a = a;
    }

    public double getB() {
        return b;
    }

    public void setB(double b) {
        this.b = b;
    }
}