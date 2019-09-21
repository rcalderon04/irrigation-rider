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
import com.forx.irrigation.rider.constructors.RiderItem;
import com.forx.irrigation.rider.dialogs.LoadingDialog;
import com.forx.irrigation.rider.utils.firebase.FirebaseUtils;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;

import uk.co.chrisjenx.calligraphy.CalligraphyContextWrapper;

import static com.forx.irrigation.rider.utils.Utils.setUpToolbar;
import static com.forx.irrigation.rider.utils.Utils.showMessage;

@SuppressWarnings({"FieldCanBeLocal", "unused"})
public class AddRider extends AppCompatActivity {

    //Views
    private TextInputLayout tilRiderName, tilPhoneNumber;
    private EditText etRiderName, etPhoneNumber;
    private Button bAddRider;

    //Dialogs
    private LoadingDialog loadingDialog;

    //Others
    private FirebaseAuth auth;
    private FirebaseUtils firebase;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
        setContentView(R.layout.add_rider);

        setUpToolbar(this);
        setUp();
    }

    private void setUp() {
        auth = FirebaseAuth.getInstance();
        firebase = new FirebaseUtils();

        tilRiderName = findViewById(R.id.tilRiderName);
        tilPhoneNumber = findViewById(R.id.tilPhoneNumber);
        etRiderName = findViewById(R.id.etRiderName);
        etPhoneNumber = findViewById(R.id.etPhoneNumber);
        bAddRider = findViewById(R.id.bAddRider);

        bAddRider.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String riderName = etRiderName.getText().toString().trim();
                String phoneNumber = etPhoneNumber.getText().toString().trim();

                if (riderName.length() > 3) {
                    if (phoneNumber.length() > 3) {
                        etRiderName.setEnabled(false);
                        etPhoneNumber.setEnabled(false);

                        createRiderAccount(riderName, phoneNumber);
                    } else {
                        showMessage(getApplicationContext(), R.string.text_error_phone_number);
                    }
                } else {
                    showMessage(getApplicationContext(), R.string.text_error_length);
                }
            }
        });
    }

    private void createRiderAccount(final String riderName, final String phoneNumber) {
        RiderItem rider = new RiderItem(riderName, phoneNumber);
        firebase.addRider(rider);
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