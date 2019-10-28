package com.forx.irrigation.rider.interfaces;


import com.forx.irrigation.rider.models.RiderItem;

import java.util.ArrayList;

public interface RidersQueryListener {

    void onRidersQueryComplete(ArrayList<RiderItem> riders);

}