package com.forx.irrigation.rider.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class PreferenceUtils {

    private final SharedPreferences sharedPreferences;

    //Preferences
    private static final String KEY_FCM_TOKEN = "fcmToken";
    public PreferenceUtils(Context context) {
        sharedPreferences = context.getSharedPreferences(context.getPackageName(), Context.MODE_PRIVATE);
    }

    //Shared Preferences
    public String getFcmToken() {
        return sharedPreferences.getString(KEY_FCM_TOKEN, null);
    }

    public void setFcmToken(String fcmToken) {
        sharedPreferences.edit().putString(KEY_FCM_TOKEN, fcmToken).apply();
    }
}