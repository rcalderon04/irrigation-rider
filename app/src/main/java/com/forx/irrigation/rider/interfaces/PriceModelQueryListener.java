package com.forx.irrigation.rider.interfaces;


import com.forx.irrigation.rider.models.PriceModelItem;

public interface PriceModelQueryListener {

    void onPriceModelQueryComplete(PriceModelItem priceModel);

}