package com.forx.irrigation.rider.interfaces;


import com.forx.irrigation.rider.constructors.PriceModelItem;

public interface PriceModelQueryListener {

    void onPriceModelQueryComplete(PriceModelItem priceModel);

}