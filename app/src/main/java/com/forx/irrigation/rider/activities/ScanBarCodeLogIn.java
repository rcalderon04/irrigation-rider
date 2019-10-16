package com.forx.irrigation.rider.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.forx.irrigation.rider.R;
import com.forx.irrigation.rider.constructors.RiderItem;
import com.forx.irrigation.rider.interfaces.RiderQueryListener;
import com.forx.irrigation.rider.utils.PreferenceUtils;
import com.forx.irrigation.rider.utils.firebase.FirebaseUtils;
import com.google.zxing.Result;

import me.dm7.barcodescanner.zxing.ZXingScannerView;

import static com.forx.irrigation.rider.utils.Utils.showMessage;

public class ScanBarCodeLogIn extends AppCompatActivity implements ZXingScannerView.ResultHandler {

    //Views
    private ZXingScannerView mScannerView;

    //Boolean
    private Boolean isSearching = false;

    //Others
    private FirebaseUtils firebase;
    private PreferenceUtils preferences;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setUp();
        checkRider();
    }

    private void setUp() {
        mScannerView = new ZXingScannerView(this);
        setContentView(mScannerView);

        firebase = new FirebaseUtils();
        preferences = new PreferenceUtils(getApplicationContext());
    }

    private void checkRider() {
        if (preferences.getRiderKey() != null) {
            goToMainActivity();
        }
    }

    private void getRider(String riderBarCode) {
        firebase.getRiderByBarCode(riderBarCode, new RiderQueryListener() {
            @Override
            public void onRiderQueryComplete(RiderItem rider) {
                isSearching = false;
                if (rider != null) {
                    preferences.setRiderKey(rider.getKey());
                    goToMainActivity();
                } else {
                    showMessage(getApplicationContext(), R.string.text_barcode_error);
                }
            }
        });
    }

    private void goToMainActivity() {
        Intent i = new Intent(getApplicationContext(), MainActivity.class);
        startActivity(i);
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
            getRider(rawResult.getText());
        } else {
            isSearching = true;
            mScannerView.resumeCameraPreview(this);
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                finish();
                break;
        }
        return super.onOptionsItemSelected(item);
    }
}