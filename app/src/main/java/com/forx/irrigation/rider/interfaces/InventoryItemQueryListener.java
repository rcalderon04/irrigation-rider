package com.forx.irrigation.rider.interfaces;


import com.forx.irrigation.rider.models.InventoryItem;

public interface InventoryItemQueryListener {

    void onInventoryItemQueryComplete(InventoryItem inventoryItem);

}