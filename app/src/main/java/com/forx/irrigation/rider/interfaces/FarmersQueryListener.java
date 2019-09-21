package com.forx.irrigation.rider.interfaces;


import com.forx.irrigation.rider.constructors.FarmerItem;

import java.util.ArrayList;

public interface FarmersQueryListener {

    void onFarmersQueryComplete(ArrayList<FarmerItem> farmers);

}