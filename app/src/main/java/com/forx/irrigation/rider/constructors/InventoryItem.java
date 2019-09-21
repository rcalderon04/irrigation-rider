package com.forx.irrigation.rider.constructors;

@SuppressWarnings("unused")
public class InventoryItem {

    private String key;
    private String inventoryName;
    private String riderName;
    private String riderKey;
    private String timeTaken;

    public InventoryItem(String inventoryName, String riderName) {
        this.inventoryName = inventoryName;
        this.riderName = riderName;
    }

    public InventoryItem() {
        //No-op
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getInventoryName() {
        return inventoryName;
    }

    public void setInventoryName(String inventoryName) {
        this.inventoryName = inventoryName;
    }

    public String getRiderName() {
        return riderName;
    }

    public void setRiderName(String riderName) {
        this.riderName = riderName;
    }

    public String getRiderKey() {
        return riderKey;
    }

    public void setRiderKey(String riderKey) {
        this.riderKey = riderKey;
    }

    public String getTimeTaken() {
        return timeTaken;
    }

    public void setTimeTaken(String timeTaken) {
        this.timeTaken = timeTaken;
    }

}