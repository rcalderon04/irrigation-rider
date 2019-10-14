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
import com.forx.irrigation.rider.dialogs.LoadingDialog;

import uk.co.chrisjenx.calligraphy.CalligraphyContextWrapper;

import static com.forx.irrigation.rider.utils.Utils.setUpToolbar;
import static com.forx.irrigation.rider.utils.Utils.showMessage;


@SuppressWarnings("FieldCanBeLocal")
public class EnterIrrigationTime extends AppCompatActivity {

    //Views
    private EditText etIrrigationTime;
    private Button bStartIrrigation;

    //Dialogs
    private LoadingDialog loadingDialog;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
        setContentView(R.layout.enter_irrigation_time);

        setUpToolbar(this);
        setUp();
    }

    private void setUp() {
        etIrrigationTime = findViewById(R.id.etIrrigationTime);
        bStartIrrigation = findViewById(R.id.bStartIrrigation);

        bStartIrrigation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                processIrrigationTime();
            }
        });
    }

    private void processIrrigationTime() {
        int irrigationTime = Integer.parseInt(etIrrigationTime.getText().toString().trim());

        if (irrigationTime > 1) {
            etIrrigationTime.setEnabled(false);
            Intent i = new Intent(getApplicationContext(), Irrigation.class);
            Bundle b = new Bundle();
            b.putInt("time", irrigationTime);
            i.putExtras(b);
            startActivity(i);
            finish();
        } else {
            showMessage(getApplicationContext(), R.string.text_generic_form_error);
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

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(CalligraphyContextWrapper.wrap(newBase));
    }
}