package com.forx.irrigation.rider.activities;

import android.os.Bundle;
import android.view.MenuItem;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.forx.irrigation.rider.R;
import com.forx.irrigation.rider.constructors.FarmerItem;
import com.forx.irrigation.rider.constructors.JobItem;
import com.forx.irrigation.rider.constructors.RiderItem;
import com.forx.irrigation.rider.interfaces.FarmerQueryListener;
import com.forx.irrigation.rider.interfaces.RiderQueryListener;
import com.forx.irrigation.rider.utils.PreferenceUtils;
import com.forx.irrigation.rider.utils.firebase.FirebaseUtils;
import com.google.zxing.Result;

import me.dm7.barcodescanner.zxing.ZXingScannerView;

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
        mScannerView = new ZXingScannerView(ScanFarmer.this);
        setContentView(mScannerView);

        setUp();
        getRider();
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
        if (!isSearching) {
            getFarmer(rawResult.getText());
        } else {
            isSearching = true;
            mScannerView.resumeCameraPreview(this);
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