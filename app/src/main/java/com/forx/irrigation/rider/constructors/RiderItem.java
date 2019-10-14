package com.forx.irrigation.rider.constructors;

@SuppressWarnings("unused")
public class RiderItem {

    private String key;
    private String name;
    private String phoneNumber;
    private String barcode;
    private String amountOwed;
    private String lastOrder;

    public RiderItem() {
        //No-op
    }

    public RiderItem(String name, String phoneNumber) {
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.amountOwed = "UGX 3,481";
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

    public String getAmountOwed() {
        return amountOwed;
    }

    public void setAmountOwed(String amountOwed) {
        this.amountOwed = amountOwed;
    }

    public String getLastOrder() {
        return lastOrder;
    }

    public void setLastOrder(String lastOrder) {
        this.lastOrder = lastOrder;
    }


}