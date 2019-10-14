package com.forx.irrigation.rider.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.util.SparseArray;
import android.view.MenuItem;
import android.view.WindowManager;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.forx.irrigation.rider.R;
import com.forx.irrigation.rider.constructors.RiderItem;
import com.forx.irrigation.rider.interfaces.RiderQueryListener;
import com.forx.irrigation.rider.utils.PreferenceUtils;
import com.forx.irrigation.rider.utils.firebase.FirebaseUtils;
import com.google.android.gms.vision.barcode.Barcode;

import java.util.List;

import info.androidhive.barcode.BarcodeReader;

import static com.forx.irrigation.rider.utils.Utils.setUpToolbar;
import static com.forx.irrigation.rider.utils.Utils.showMessage;

public class ScanBarCodeLogIn extends AppCompatActivity implements BarcodeReader.BarcodeReaderListener {

    //Views
    private BarcodeReader barcodeReader;
    private FirebaseUtils firebase;
    private PreferenceUtils preferences;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.scan_bar_code);


        setUpToolbar(this);
        setUp();
        getRider("11056");
    }


    private void setUp() {
        firebase = new FirebaseUtils();
        preferences = new PreferenceUtils(getApplicationContext());
        barcodeReader = (BarcodeReader) getSupportFragmentManager().findFragmentById(R.id.barcode_fragment);
    }

    private void getRider(String riderBarCode) {
        firebase.getRiderByBarCode(riderBarCode, new RiderQueryListener() {
            @Override
            public void onRiderQueryComplete(RiderItem rider) {
                if (rider != null) {
                    preferences.setRiderKey(rider.getKey());
                    Intent i = new Intent(getApplicationContext(), MainActivity.class);
                    startActivity(i);
                } else {
                    showMessage(getApplicationContext(), R.string.barcode_error);
                }
            }
        });
    }

    @Override
    public void onScanned(Barcode barcode) {
        barcodeReader.playBeep();
        Toast.makeText(getApplicationContext(), "Code: " + barcode.rawValue, Toast.LENGTH_SHORT).show();
        Log.d("YAYA", "Code: " + barcode.rawValue);
//        getRider(barcode.rawValue);
        getRider("11056");
    }

    @Override
    public void onScannedMultiple(List<Barcode> barcodes) {

    }

    @Override
    public void onBitmapScanned(SparseArray<Barcode> sparseArray) {

    }

    @Override
    public void onScanError(String errorMessage) {
        Log.d("YAYA", "Error: " + errorMessage);
    }

    @Override
    public void onCameraPermissionDenied() {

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