package com.forx.irrigation.rider.interfaces;


import com.forx.irrigation.rider.models.FarmerItem;

import java.util.ArrayList;

public interface FarmersQueryListener {

    void onFarmersQueryComplete(ArrayList<FarmerItem> farmers);

}