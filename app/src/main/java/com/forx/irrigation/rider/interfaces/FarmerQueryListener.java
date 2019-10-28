package com.forx.irrigation.rider.interfaces;


import com.forx.irrigation.rider.models.FarmerItem;

public interface FarmerQueryListener {

    void onFarmerQueryComplete(FarmerItem farmer);

}