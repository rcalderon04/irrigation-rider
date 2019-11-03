package com.forx.irrigation.rider.activities;

import android.animation.ValueAnimator;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MenuItem;
import android.widget.FrameLayout;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.airbnb.lottie.LottieAnimationView;
import com.forx.irrigation.rider.R;
import com.forx.irrigation.rider.interfaces.FarmerQueryListener;
import com.forx.irrigation.rider.interfaces.RiderQueryListener;
import com.forx.irrigation.rider.models.FarmerItem;
import com.forx.irrigation.rider.models.JobItem;
import com.forx.irrigation.rider.models.RiderItem;
import com.forx.irrigation.rider.utils.PreferenceUtils;
import com.forx.irrigation.rider.utils.firebase.FirebaseUtils;
import com.google.zxing.Result;

import me.dm7.barcodescanner.zxing.ZXingScannerView;

import static com.forx.irrigation.rider.utils.Utils.isNetworkActive;
import static com.forx.irrigation.rider.utils.Utils.showMessage;

public class ScanFarmer extends AppCompatActivity implements ZXingScannerView.ResultHandler {

    //Views
    private ZXingScannerView mScannerView;

    //Boolean
    private Boolean isSearching = false;

    //Others
    private RiderItem rider;
    private FirebaseUtils firebase;
    private PreferenceUtils preferences;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setUpLayout();
        setUp();
        getRider();
        checkForInternet();
    }

    private void checkForInternet() {
        if (!isNetworkActive(getApplicationContext())) {
            showMessage(getApplicationContext(), R.string.text_error_internet);
            finish();
        }
    }

    private void setUpLayout() {
        FrameLayout frameLayout = new FrameLayout(this);
        mScannerView = new ZXingScannerView(ScanFarmer.this);

        final LottieAnimationView animation = new LottieAnimationView(getApplicationContext());
        animation.setAnimation(R.raw.scan_barcode_animation);

        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                animation.setProgress((Float) valueAnimator.getAnimatedValue());
            }
        });

        animator.setDuration(5000);
        animator.setRepeatMode(ValueAnimator.REVERSE);
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.start();

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT);
        lp.gravity = Gravity.BOTTOM | Gravity.END;
        lp.height = 600;
        lp.width = 600;

        // Setting the parameters on the animation
        animation.setLayoutParams(lp);

        frameLayout.addView(mScannerView);
        frameLayout.addView(animation);
        setContentView(frameLayout);
    }

    private void setUp() {
        firebase = new FirebaseUtils();
        preferences = new PreferenceUtils(getApplicationContext());
    }

    private void getRider() {
        firebase.getRider(preferences.getRiderKey(), new RiderQueryListener() {
            @Override
            public void onRiderQueryComplete(RiderItem riderItem) {
                rider = riderItem;
            }
        });
    }

    private void getFarmer(String farmerBarCode) {
        firebase.getFarmerByBarCode(farmerBarCode, new FarmerQueryListener() {
            @Override
            public void onFarmerQueryComplete(FarmerItem farmer) {
                isSearching = false;
                if (farmer != null) {
                    createJob(farmer);
                } else {
                    showMessage(getApplicationContext(), R.string.text_barcode_error_farmer);
                    finish();
                }
            }
        });
    }

    private void createJob(FarmerItem farmer) {
        JobItem job = new JobItem(farmer, rider);
        firebase.addJob(job);
        finish();
    }

    @Override
    public void onResume() {
        super.onResume();
        mScannerView.setResultHandler(this);
        mScannerView.startCamera();
    }

    @Override
    public void onPause() {
        super.onPause();
        mScannerView.stopCamera();
    }

    @Override
    public void handleResult(Result rawResult) {
        if (isNetworkActive(getApplicationContext())) {
            if (!isSearching) {
                getFarmer(rawResult.getText());
            } else {
                isSearching = true;
                mScannerView.resumeCameraPreview(this);
            }
        } else {
            showMessage(getApplicationContext(), R.string.text_error_internet);
            finish();
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
        }
        return super.onOptionsItemSelected(item);
    }
}