package com.forx.irrigation.rider.interfaces;


import com.forx.irrigation.rider.constructors.InventoryItem;

public interface InventoryItemQueryListener {

    void onInventoryItemQueryComplete(InventoryItem inventoryItem);

}