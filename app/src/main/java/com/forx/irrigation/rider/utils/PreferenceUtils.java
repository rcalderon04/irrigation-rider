package com.forx.irrigation.rider.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class PreferenceUtils {

    private final SharedPreferences sharedPreferences;

    //Preferences
    private static final String KEY_RIDER_ID = "riderKey";
    private static final String KEY_BLUETOOTH_MAC = "bluetoothMacAddress";

    public PreferenceUtils(Context context) {
        sharedPreferences = context.getSharedPreferences(context.getPackageName(), Context.MODE_PRIVATE);
    }

    //Shared Preferences
    public String getRiderKey() {
        return sharedPreferences.getString(KEY_RIDER_ID, null);
    }

    public void setRiderKey(String riderKey) {
        sharedPreferences.edit().putString(KEY_RIDER_ID, riderKey).apply();
    }

    public String getBluetoothMacAddress() {
        return sharedPreferences.getString(KEY_BLUETOOTH_MAC, null);
    }

    public void setBluetoothMacAddress(String macAddress) {
        sharedPreferences.edit().putString(KEY_BLUETOOTH_MAC, macAddress).apply();
    }
}