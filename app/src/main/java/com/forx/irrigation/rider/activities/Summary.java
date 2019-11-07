package com.forx.irrigation.rider.activities;

import android.content.Context;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.forx.irrigation.rider.R;
import com.forx.irrigation.rider.dialogs.LoadingDialog;
import com.forx.irrigation.rider.interfaces.JobQueryListener;
import com.forx.irrigation.rider.interfaces.PriceModelQueryListener;
import com.forx.irrigation.rider.interfaces.RiderQueryListener;
import com.forx.irrigation.rider.models.JobItem;
import com.forx.irrigation.rider.models.PriceModelItem;
import com.forx.irrigation.rider.models.RiderItem;
import com.forx.irrigation.rider.utils.firebase.FirebaseUtils;

import uk.co.chrisjenx.calligraphy.CalligraphyContextWrapper;

import static com.forx.irrigation.rider.app.Constants.JOB_STATUS_COMPLETED;
import static com.forx.irrigation.rider.app.Constants.KEY_JOB;
import static com.forx.irrigation.rider.utils.Utils.formatNumber;
import static com.forx.irrigation.rider.utils.Utils.setUpToolbar;
import static com.forx.irrigation.rider.utils.Utils.showLoading;
import static com.forx.irrigation.rider.utils.Utils.showMessage;
import static com.forx.irrigation.rider.utils.calculation.ComputeUtils.calculateIrrigationCost;

@SuppressWarnings({"FieldCanBeLocal", "CanBeFinal", "unused"})
public class Summary extends AppCompatActivity {

    //Views
    private TextView tvTotalCost;
    private EditText etNegotiatedPrice;
    private Button bFinish;

    //Strings
    private String jobKey;

    //Integers
    private float totalCost;

    //Others
    private PriceModelItem priceModel;
    private JobItem job;
    private RiderItem rider;
    private LoadingDialog loadingDialog;
    private FirebaseUtils firebase;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.summary);

        setUpToolbar(this);
        getBundle();
        setUp();
        getPriceModel();
    }

    private void getBundle() {
        Bundle b = getIntent().getExtras();
        if (b != null) {
            jobKey = b.getString(KEY_JOB);
        }
    }

    private void setUp() {
        firebase = new FirebaseUtils();
        loadingDialog = showLoading(this);

        tvTotalCost = findViewById(R.id.tvTotalCost);
        etNegotiatedPrice = findViewById(R.id.etNegotiatedPrice);

        bFinish = findViewById(R.id.bFinish);
        bFinish.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                processJob();
            }
        });
    }

    private void getPriceModel() {
        firebase.getPriceModel(new PriceModelQueryListener() {
            @Override
            public void onPriceModelQueryComplete(PriceModelItem priceModelItem) {
                priceModel = priceModelItem;
                getJob();
            }
        });
    }


    private void getJob() {
        firebase.getJob(jobKey, new JobQueryListener() {
            @Override
            public void onJobQueryComplete(JobItem jobItem) {
                job = jobItem;
                getRider();
                setIrrigationCost();
            }
        });
    }

    private void getRider() {
        firebase.getRider(job.getRiderKey(), new RiderQueryListener() {
            @Override
            public void onRiderQueryComplete(RiderItem riderItem) {
                rider = riderItem;
                loadingDialog.dismiss();
            }
        });
    }

    private void setIrrigationCost() {
        //calculateIrrigationCost() will take the Bluetooth data as an input
        tvTotalCost.setText(formatNumber(calculateIrrigationCost(job)));
    }

    private void processJob() {
        String negotiatedPriceString = etNegotiatedPrice.getText().toString().trim();
        if (negotiatedPriceString.length() > 0) {
            int negotiatedPrice = Integer.parseInt(negotiatedPriceString);
            if (negotiatedPrice >= totalCost * 0.85) {
                setOrderPaid();
                setRiderOwed();
                finish();
            } else {
                showMessage(getApplicationContext(), R.string.text_error_negociated_price);
            }
        } else {
            showMessage(getApplicationContext(), R.string.text_error_negociated_price);
        }
    }

    private void setOrderPaid() {
        job.setStatus(JOB_STATUS_COMPLETED);
        String negotiatedPriceString = etNegotiatedPrice.getText().toString().trim();
        if (negotiatedPriceString.length() > 0) {
            int negotiatedPrice = Integer.parseInt(negotiatedPriceString);
            job.setAgreedOnPrice(negotiatedPrice);
        }

        firebase.updateJob(jobKey, job);
    }

    private void setRiderOwed() {
        rider.setAmountOwed((int) totalCost);
        firebase.updateRider(job.getRiderKey(), rider);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(CalligraphyContextWrapper.wrap(newBase));
    }
}