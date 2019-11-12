package com.forx.irrigation.rider.models;

@SuppressWarnings("unused")
public class RiderItem {

    private String key;
    private String name;
    private String phoneNumber;
    private String barcode;
    private int amountOwed;
    private int jobsCompleted;

    public RiderItem() {
        //No-op
    }

    public RiderItem(String name, String phoneNumber) {
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.amountOwed = 0;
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

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }

    public int getAmountOwed() {
        return amountOwed;
    }

    public void setAmountOwed(int amountOwed) {
        this.amountOwed = amountOwed;
    }

    public int getJobsCompleted() {
        return jobsCompleted;
    }

    public void setJobsCompleted(int jobsCompleted) {
        this.jobsCompleted = jobsCompleted;
    }
}