package com.forx.irrigation.rider.activities;

import android.content.Context;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.forx.irrigation.rider.R;
import com.forx.irrigation.rider.constructors.FarmerItem;
import com.forx.irrigation.rider.dialogs.LoadingDialog;
import com.forx.irrigation.rider.utils.firebase.FirebaseUtils;

import uk.co.chrisjenx.calligraphy.CalligraphyContextWrapper;

import static com.forx.irrigation.rider.utils.Utils.setUpToolbar;
import static com.forx.irrigation.rider.utils.Utils.showLoading;

@SuppressWarnings({"FieldCanBeLocal", "CanBeFinal", "unused"})
public class Irrigation extends AppCompatActivity {

    //Views
    private TextView tvToolbarText;
    private TextView tvIrrigationTime;

    //Integers
    private int irrigationTime;

    //Products
    private FarmerItem farmer;

    //Others
    private LoadingDialog loadingDialog;
    private FirebaseUtils firebase;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.irrigation);

        setUpToolbar(this);
        getBundle();
        setUp();
        setData();
    }

    private void getBundle() {
        Bundle b = getIntent().getExtras();
        irrigationTime = b.getInt("time");
    }

    private void setUp() {
        firebase = new FirebaseUtils();
        loadingDialog = showLoading(this);
        tvIrrigationTime = findViewById(R.id.tvIrrigationTime);
    }

    private void setData() {
        tvIrrigationTime.setText(irrigationTime + " minutes");
        loadingDialog.dismiss();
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