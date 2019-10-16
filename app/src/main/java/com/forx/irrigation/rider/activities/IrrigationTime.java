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

import uk.co.chrisjenx.calligraphy.CalligraphyContextWrapper;

import static com.forx.irrigation.rider.utils.Utils.setUpToolbar;
import static com.forx.irrigation.rider.utils.Utils.showMessage;


@SuppressWarnings("FieldCanBeLocal")
public class IrrigationTime extends AppCompatActivity {

    //Views
    private EditText etIrrigationTime;
    private Button bContinue;

    //Others
    private String jobKey;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
        setContentView(R.layout.irrigation_time);

        setUpToolbar(this);
        getBundle();
        setUp();
    }

    private void getBundle() {
        Bundle b = getIntent().getExtras();
        jobKey = b.getString("jobKey");
    }

    private void setUp() {
        etIrrigationTime = findViewById(R.id.etIrrigationTime);
        bContinue = findViewById(R.id.bContinue);

        bContinue.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                processIrrigationTime();
            }
        });
    }

    private void processIrrigationTime() {
        String time = etIrrigationTime.getText().toString().trim();
        if (time.length() > 0) {
            int irrigationTime = Integer.parseInt(etIrrigationTime.getText().toString().trim());
            if (irrigationTime > 1) {
                etIrrigationTime.setEnabled(false);
                Intent i = new Intent(getApplicationContext(), Irrigation.class);
                Bundle b = new Bundle();
                b.putString("jobKey", jobKey);
                b.putInt("time", irrigationTime);
                i.putExtras(b);
                startActivity(i);
                finish();
            } else {
                showMessage(getApplicationContext(), R.string.text_error_irrigation_time);
            }
        } else {
            showMessage(getApplicationContext(), R.string.text_error_irrigation_time);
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