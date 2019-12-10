package com.forx.irrigation.rider.app;

import android.app.Application;
import android.content.Context;

import androidx.multidex.MultiDex;

import com.forx.irrigation.rider.R;
import com.forx.irrigation.rider.utils.currentTimeService.CurrentTimeService;

import uk.co.chrisjenx.calligraphy.CalligraphyConfig;

public class IrrigationRiderApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        setUpFont();
        CurrentTimeService.startServer(this);
    }

    private void setUpFont() {
        CalligraphyConfig.initDefault(new CalligraphyConfig.Builder()
                .setDefaultFontPath("fonts/louis-george-cafe-bold.ttf")
                .setFontAttrId(R.attr.fontPath)
                .build()
        );
    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        MultiDex.install(this);
    }

    @Override
    public void onTerminate() {
        super.onTerminate();
        CurrentTimeService.stopServer();
    }
}