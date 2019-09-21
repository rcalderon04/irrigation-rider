package com.forx.irrigation.rider.activities;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.forx.irrigation.rider.R;
import com.forx.irrigation.rider.constructors.FarmerItem;
import com.forx.irrigation.rider.constructors.LocationItem;
import com.forx.irrigation.rider.dialogs.LoadingDialog;
import com.forx.irrigation.rider.utils.firebase.FirebaseUtils;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;

import uk.co.chrisjenx.calligraphy.CalligraphyContextWrapper;

import static com.forx.irrigation.rider.utils.Utils.setUpToolbar;
import static com.forx.irrigation.rider.utils.Utils.showMessage;

@SuppressWarnings({"FieldCanBeLocal", "unused"})
public class AddFarmer extends AppCompatActivity {

    //Views
    private TextInputLayout tilFarmerName, tilPhoneNumber, tilPhysicalAddress, tilHoseLength, tilSoilType, tilBarcode;
    private EditText etFarmerName, etPhoneNumber, etPhysicalAddress, etHoseLength, etSoilType, etBarcode;
    private Button bAddFarmer;

    //Dialogs
    private LoadingDialog loadingDialog;

    //Others
    private FirebaseAuth auth;
    private FirebaseUtils firebase;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
        setContentView(R.layout.add_farmer);

        setUpToolbar(this);
        setUp();
    }

    private void setUp() {
        auth = FirebaseAuth.getInstance();
        firebase = new FirebaseUtils();

        tilFarmerName = findViewById(R.id.tilFarmerName);
        tilPhoneNumber = findViewById(R.id.tilPhoneNumber);
        tilPhysicalAddress = findViewById(R.id.tilPhysicalAddress);
        tilHoseLength = findViewById(R.id.tilNHoseLength);
        tilSoilType = findViewById(R.id.tilSoilType);
        tilBarcode = findViewById(R.id.tilBarCode);

        etFarmerName = findViewById(R.id.etFarmerName);
        etPhoneNumber = findViewById(R.id.etPhoneNumber);
        etPhysicalAddress = findViewById(R.id.etPhysicalAddress);
        etHoseLength = findViewById(R.id.etHoseLength);
        etSoilType = findViewById(R.id.etSoilType);
        etBarcode = findViewById(R.id.etBarcode);

        bAddFarmer = findViewById(R.id.bAddFarmer);
        bAddFarmer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                processFarmerData();
            }
        });
    }

    private void processFarmerData() {
        String farmerName = etFarmerName.getText().toString().trim();
        String phoneNumber = etPhoneNumber.getText().toString().trim();
        String physicalAddress = etPhysicalAddress.getText().toString().trim();
        int hoseLength = Integer.parseInt(etHoseLength.getText().toString().trim());
        String soilType = etSoilType.getText().toString().trim();
        int barCode = Integer.parseInt(etBarcode.getText().toString().trim());

        if (farmerName.length() > 3) {
            if (phoneNumber.length() > 5) {
                if (physicalAddress.length() > 5) {
                    if (hoseLength > 0) {
                        if (soilType.length() > 5) {
                            if (barCode > 0) {
                                etFarmerName.setEnabled(false);
                                etPhoneNumber.setEnabled(false);
                                etPhysicalAddress.setEnabled(false);
                                etHoseLength.setEnabled(false);
                                etSoilType.setEnabled(false);
                                etBarcode.setEnabled(false);

                                createFarmerAccount(farmerName, phoneNumber, physicalAddress, hoseLength, soilType, barCode);
                            } else {
                                showMessage(getApplicationContext(), R.string.text_error_password);
                            }
                        } else {
                            showMessage(getApplicationContext(), R.string.text_error_phone_number);
                        }
                    } else {
                        showMessage(getApplicationContext(), R.string.text_error_phone_number);
                    }
                } else {
                    showMessage(getApplicationContext(), R.string.text_error_phone_number);
                }
            } else {
                showMessage(getApplicationContext(), R.string.text_error_phone_number);
            }
        } else {
            showMessage(getApplicationContext(), R.string.text_error_length);
        }
    }

    private void createFarmerAccount(String farmerName, String phoneNumber, String physicalAddress, int hoseLength, String soilType, int barCode) {
        FarmerItem farmer = new FarmerItem(farmerName, phoneNumber, physicalAddress, new LocationItem(0, 0), new LocationItem(0, 0), hoseLength, soilType, barCode);
        firebase.addFarmer(farmer);
        finish();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                Intent i = new Intent(getApplicationContext(), LandingPage.class);
                startActivity(i);
                finish();
                break;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent i = new Intent(getApplicationContext(), LandingPage.class);
        startActivity(i);
        finish();
    }

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(CalligraphyContextWrapper.wrap(newBase));
    }
}