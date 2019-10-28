package com.forx.irrigation.rider.interfaces;


import com.forx.irrigation.rider.models.InventoryItem;

import java.util.ArrayList;

public interface InventoryQueryListener {

    void onInventoryQueryComplete(ArrayList<InventoryItem> inventory);

}