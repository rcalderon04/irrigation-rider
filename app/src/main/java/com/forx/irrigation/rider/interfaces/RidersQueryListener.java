package com.forx.irrigation.rider.interfaces;


import com.forx.irrigation.rider.constructors.RiderItem;

import java.util.ArrayList;

public interface RidersQueryListener {

    void onRidersQueryComplete(ArrayList<RiderItem> riders);

}