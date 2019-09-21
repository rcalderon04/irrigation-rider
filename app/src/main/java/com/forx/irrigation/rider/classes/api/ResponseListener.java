package com.forx.irrigation.rider.classes.api;


import org.json.JSONObject;

public interface ResponseListener {

    void onResponseComplete(JSONObject response);

}