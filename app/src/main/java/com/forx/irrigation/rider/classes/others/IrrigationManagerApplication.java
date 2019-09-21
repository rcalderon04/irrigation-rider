package com.forx.irrigation.rider.classes.others;

import android.app.Application;
import android.content.Context;
import androidx.multidex.MultiDex;

import com.forx.irrigation.rider.R;

import uk.co.chrisjenx.calligraphy.CalligraphyConfig;

public class IrrigationManagerApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        setUpFont();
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
}