package com.forx.irrigation.rider.activities;

import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.forx.irrigation.rider.R;
import com.forx.irrigation.rider.utils.PreferenceUtils;

import uk.co.chrisjenx.calligraphy.CalligraphyContextWrapper;

import static com.forx.irrigation.rider.utils.PermissionUtils.REQUEST_CODE_PERMISSIONS;
import static com.forx.irrigation.rider.utils.PermissionUtils.cameraPermissionGranted;
import static com.forx.irrigation.rider.utils.PermissionUtils.requestCameraPermission;

@SuppressWarnings("FieldCanBeLocal")
public class LandingPage extends AppCompatActivity implements View.OnClickListener {

    //Views
    private Button bLogIn;

    //Others
    private PreferenceUtils preferences;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        }

        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
        setContentView(R.layout.landing_page);

        setUp();
        authenticateUser();
    }

    private void setUp() {
        preferences = new PreferenceUtils(getApplicationContext());
        bLogIn = findViewById(R.id.bLogIn);
        bLogIn.setOnClickListener(this);
    }

    private void authenticateUser() {
        if (preferences.getRiderKey() != null) {
            Intent i = new Intent(getApplicationContext(), MainActivity.class);
            startActivity(i);
            finish();
        }
    }

    private void requestForPermissions() {
        if (!cameraPermissionGranted(this)) {
            requestCameraPermission(this, REQUEST_CODE_PERMISSIONS);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CODE_PERMISSIONS) {
            if (cameraPermissionGranted(this)) {
                startActivity(new Intent(getApplicationContext(), ScanLogIn.class));
                finish();
            }
        }
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.bLogIn) {
            if (cameraPermissionGranted(this)) {
                startActivity(new Intent(getApplicationContext(), ScanLogIn.class));
                finish();
            } else {
                requestForPermissions();
            }
        }
    }

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(CalligraphyContextWrapper.wrap(newBase));
    }
}