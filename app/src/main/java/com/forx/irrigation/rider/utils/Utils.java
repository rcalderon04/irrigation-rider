package com.forx.irrigation.rider.utils;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Handler;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.OvershootInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.forx.irrigation.rider.BuildConfig;
import com.forx.irrigation.rider.R;
import com.forx.irrigation.rider.dialogs.LoadingDialog;
import com.forx.irrigation.rider.models.JobItem;
import com.google.android.gms.maps.CameraUpdate;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Polyline;

import org.joda.time.DateTime;
import org.joda.time.LocalTime;
import org.joda.time.format.DateTimeFormat;
import org.joda.time.format.DateTimeFormatter;

import java.security.SecureRandom;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.UUID;

import io.codetail.animation.ViewAnimationUtils;

import static android.content.Context.CONNECTIVITY_SERVICE;

@SuppressWarnings("unused")
public class Utils {

    public static TextView setUpToolbar(AppCompatActivity activity) {
        Toolbar toolbar = activity.findViewById(R.id.toolbar);
        activity.setSupportActionBar(toolbar);
        activity.getSupportActionBar().setHomeButtonEnabled(true);
        activity.getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        activity.getSupportActionBar().setDisplayShowTitleEnabled(false);
        TextView tvToolBarText = toolbar.findViewById(R.id.tvToolbarText);

        try {
            ActivityInfo activityInfo = activity.getPackageManager().getActivityInfo(activity.getComponentName(), PackageManager.GET_META_DATA);
            tvToolBarText.setText(activityInfo.loadLabel(activity.getPackageManager()).toString());
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }

        setUpStatusBar(activity);

        return tvToolBarText;
    }

    public static void setUpStatusBar(Activity activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = activity.getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            window.setStatusBarColor(ContextCompat.getColor(activity, R.color.colorPrimaryDark));
        }
    }

    public static boolean isNetworkActive(Context context) {
        NetworkInfo activeNetworkInfo = ((ConnectivityManager) context.getSystemService(CONNECTIVITY_SERVICE)).getActiveNetworkInfo();
        return activeNetworkInfo != null && activeNetworkInfo.isConnectedOrConnecting();
    }

    public static String formatNumber(float number) {
        DecimalFormat df = new DecimalFormat("###,###,###");
        return df.format(number);
    }

    public static boolean networkIsAvailable(Context context) {
        ConnectivityManager connectivityManager
                = (ConnectivityManager) context.getSystemService(CONNECTIVITY_SERVICE);
        NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
        return activeNetworkInfo != null && activeNetworkInfo.isConnected();
    }

    public static String generateTimestamp() {
        TimeZone utc = TimeZone.getTimeZone("UTC");
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        dateFormat.setTimeZone(utc);
        return dateFormat.format(new DateTime().toDate());
    }

    public static Date formatTime(String rawTime) {
        try {
            // "2017-03-26 13:11:37"
            DateTimeFormatter formatter = DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss");
            DateTime dateTime = formatter.parseDateTime(rawTime);

            return dateTime.toDate();
        } catch (Exception e) {
            e.printStackTrace();
            return new Date();
        }
    }

    public static void tintCard(final CardView cardView, final int fromColor, final int toColor) {
        final ValueAnimator anim = ValueAnimator.ofFloat(0, 1);
        anim.addUpdateListener(animation -> {
            float position = animation.getAnimatedFraction();

            int blended = blendColors(fromColor, toColor, position);
            cardView.setCardBackgroundColor(blended);
        });

        anim.setDuration(500).start();
    }

    public static void tintImageView(final ImageView imageView, final int fromColor, final int toColor) {
        final ValueAnimator anim = ValueAnimator.ofFloat(0, 1);
        anim.addUpdateListener(animation -> {
            float position = animation.getAnimatedFraction();

            int blended = blendColors(fromColor, toColor, position);
            imageView.setColorFilter(blended);
        });

        anim.setDuration(500).start();
    }

    public static void tintTextView(final TextView textView, final int fromColor, final int toColor) {
        final ValueAnimator anim = ValueAnimator.ofFloat(0, 1);
        anim.addUpdateListener(animation -> {
            float position = animation.getAnimatedFraction();

            int blended = blendColors(fromColor, toColor, position);
            textView.setTextColor(blended);
        });

        anim.setDuration(1000).start();
    }

    private static int blendColors(int from, int to, float ratio) {
        final float inverseRatio = 1f - ratio;

        final float r = Color.red(to) * ratio + Color.red(from) * inverseRatio;
        final float g = Color.green(to) * ratio + Color.green(from) * inverseRatio;
        final float b = Color.blue(to) * ratio + Color.blue(from) * inverseRatio;

        return Color.rgb((int) r, (int) g, (int) b);
    }

    public static void showView(final View view) {
        view.setVisibility(View.VISIBLE);
    }

    public static void hideView(final View view) {
        view.setVisibility(View.GONE);
    }

    public static void hideViewAnimate(final View view) {
        view.animate().scaleX(0).setInterpolator(new OvershootInterpolator()).setDuration(300).start();
        view.animate().scaleY(0).setInterpolator(new OvershootInterpolator()).setDuration(300).setListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(Animator animation) {
                view.setEnabled(false);
            }

            @Override
            public void onAnimationEnd(Animator animation) {
                view.setEnabled(true);
            }

            @Override
            public void onAnimationCancel(Animator animation) {
                view.setEnabled(true);
            }

            @Override
            public void onAnimationRepeat(Animator animation) {
                view.setEnabled(false);
            }
        }).start();

        Handler handler = new Handler();
        handler.postDelayed(() -> view.setVisibility(View.GONE), 300);
    }

    public static void showViewAnimate(final View view) {
        int duration = 500;
        view.setVisibility(View.VISIBLE);
        view.animate().scaleX(1).setInterpolator(new OvershootInterpolator()).setDuration(duration).start();
        view.animate().scaleY(1).setInterpolator(new OvershootInterpolator()).setDuration(duration).setListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(Animator animation) {
                view.setEnabled(false);
            }

            @Override
            public void onAnimationEnd(Animator animation) {
                view.setEnabled(true);
            }

            @Override
            public void onAnimationCancel(Animator animation) {
                view.setEnabled(true);
            }

            @Override
            public void onAnimationRepeat(Animator animation) {
                view.setEnabled(false);
            }
        }).start();
    }

    public static void hideViewCircular(final View view) {
        int cx = view.getWidth() / 2;
        int cy = view.getHeight() / 2;

        float initialRadius = (float) Math.hypot(cx, cy);
        Animator anim = ViewAnimationUtils.createCircularReveal(view, cx, cy, initialRadius, 0);
        anim.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                super.onAnimationEnd(animation);
                view.setVisibility(View.INVISIBLE);
            }
        });
        anim.start();
    }

    public static void showViewCircular(final View view) {
        int cx = view.getWidth() / 2;
        int cy = view.getHeight() / 2;

        float finalRadius = (float) Math.hypot(cx, cy);
        Animator anim = ViewAnimationUtils.createCircularReveal(view, cx, cy, 0, finalRadius);
        view.setVisibility(View.VISIBLE);
        anim.start();
    }

    public static void showLocation(GoogleMap googleMap, LatLng currentLocation) {
        if (googleMap != null && currentLocation != null) {
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 14));
        }
    }

    public static void zoomToLocation(GoogleMap googleMap, LatLng currentLocation) {
        if (googleMap != null && currentLocation != null) {
            googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, 15), 500, null);
        }
    }

    public static BitmapDescriptor getMarkerIcon(String color) {
        float[] hsv = new float[3];
        Color.colorToHSV(Color.parseColor(color), hsv);
        return BitmapDescriptorFactory.defaultMarker(hsv[0]);
    }

    private static String formatBearing(double bearing) {
        if (bearing < 0 && bearing > -180) {
            bearing = 360.0 + bearing;
        }
        if (bearing > 360 || bearing < -180) {
            return "Unknown";
        }

        String directions[] = {"N", "E", "S", "W", "N"};
        return directions[(int) Math.floor(((bearing + 45) % 360) / 90)];
    }

    private static double bearingBetweenLocations(LatLng latLng1, LatLng latLng2) {
        double PI = 3.14159;
        double lat1 = latLng1.latitude * PI / 180;
        double long1 = latLng1.longitude * PI / 180;
        double lat2 = latLng2.latitude * PI / 180;
        double long2 = latLng2.longitude * PI / 180;

        double dLon = (long2 - long1);

        double y = Math.sin(dLon) * Math.cos(lat2);
        double x = Math.cos(lat1) * Math.sin(lat2) - Math.sin(lat1)
                * Math.cos(lat2) * Math.cos(dLon);

        double brng = Math.atan2(y, x);

        brng = Math.toDegrees(brng);
        brng = (brng + 360) % 360;

        return brng;
    }

    public static void zoomToBounds(Polyline line, final GoogleMap map) {
        LatLngBounds.Builder builder = new LatLngBounds.Builder();
        List<LatLng> positions = line.getPoints();

        for (LatLng position : positions) {
            builder.include(position);
        }

        LatLngBounds bounds = builder.build();

        final CameraUpdate cu = CameraUpdateFactory.newLatLngBounds(bounds, 100);
        map.setOnMapLoadedCallback(() -> map.animateCamera(cu));
    }

    public static String getVersionName() {
        return BuildConfig.VERSION_NAME;
    }

    public static Rect locateView(View v) {
        int[] loc_int = new int[2];
        if (v == null) return null;
        try {
            v.getLocationOnScreen(loc_int);
        } catch (NullPointerException npe) {
            //Happens when the view doesn't exist on screen anymore.
            return null;
        }
        Rect location = new Rect();
        location.left = loc_int[0];
        location.top = loc_int[1];
        location.right = location.left + v.getWidth();
        location.bottom = location.top + v.getHeight();
        return location;
    }

    public static LoadingDialog showLoading(Activity activity) {
        LoadingDialog loadingDialog = new LoadingDialog(activity);
        loadingDialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        loadingDialog.show();
        return loadingDialog;
    }

    public static void setImage(Context context, String image, ImageView ivImage) {
        Glide.with(context).load(image).into(ivImage);
    }

    public static void showMessage(Context context, int message) {
        Toast.makeText(context, context.getString(message), Toast.LENGTH_SHORT).show();
    }

    public static void showMessageFromString(Context context, String message) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
    }

    public static int generateRandomInteger() {
        int min = 0;
        int max = 10000;
        SecureRandom rand = new SecureRandom();
        rand.setSeed(new Date().getTime());
        return rand.nextInt((max - min) + 1) + min;
    }

    public static void closeKeyboard(Activity activity, View view) {
        InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }

    public static String generateRandomId() {
        return UUID.randomUUID().toString();
    }

    public static void sortJobsChronologically(ArrayList<JobItem> jobs) {
        Collections.sort(jobs, (job1, job2) -> Double.compare(formatTime(job2.getJobCreationDate()).getTime(), formatTime(job1.getJobCreationDate()).getTime()));
    }

    public static String formatTime(int numberOfSeconds) {
        LocalTime time = new LocalTime(0, 0); // midnight
        time = time.plusSeconds(numberOfSeconds);
        return DateTimeFormat.forPattern("HH:mm:ss").print(time);
    }

    public static DateTime formatIrrigationTime(long timestamp) {
        return new DateTime(timestamp);
    }

    public static String getSoilType(int soilType) {
        switch (soilType) {
            case 0:
                return "Loam";
            case 1:
                return "Sandy";
            case 2:
                return "Clay";
        }

        return "Loam";
    }

    public static float getBatteryLevel(Activity activity) {
        Intent batteryIntent = activity.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        int level = batteryIntent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
        int scale = batteryIntent.getIntExtra(BatteryManager.EXTRA_SCALE, -1);

        // Error checking that probably isn't needed but I added just in case.
        if (level == -1 || scale == -1) {
            return 50.0f;
        }

        return ((float) level / (float) scale) * 100.0f;
    }
}