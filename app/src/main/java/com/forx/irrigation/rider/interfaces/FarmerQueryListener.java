package com.forx.irrigation.rider.interfaces;


import com.forx.irrigation.rider.constructors.FarmerItem;

public interface FarmerQueryListener {

    void onFarmerQueryComplete(FarmerItem farmer);

}