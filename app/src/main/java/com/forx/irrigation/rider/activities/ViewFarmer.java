package com.forx.irrigation.rider.activities;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.forx.irrigation.rider.R;
import com.forx.irrigation.rider.dialogs.LoadingDialog;
import com.forx.irrigation.rider.interfaces.FarmerQueryListener;
import com.forx.irrigation.rider.interfaces.JobQueryListener;
import com.forx.irrigation.rider.models.FarmerItem;
import com.forx.irrigation.rider.models.JobItem;
import com.forx.irrigation.rider.utils.firebase.FirebaseUtils;
import com.github.curioustechizen.ago.RelativeTimeTextView;
import com.mikhaellopez.circularimageview.CircularImageView;

import uk.co.chrisjenx.calligraphy.CalligraphyContextWrapper;

import static com.forx.irrigation.rider.app.Constants.KEY_JOB;
import static com.forx.irrigation.rider.app.Constants.KEY_TIME;
import static com.forx.irrigation.rider.utils.Utils.formatNumber;
import static com.forx.irrigation.rider.utils.Utils.formatTime;
import static com.forx.irrigation.rider.utils.Utils.setUpToolbar;
import static com.forx.irrigation.rider.utils.Utils.showLoading;

@SuppressWarnings({"FieldCanBeLocal", "CanBeFinal", "unused"})
public class ViewFarmer extends AppCompatActivity {

    //Views
    private TextView tvToolbarText;
    private CircularImageView ivFarmerPicture;
    private TextView tvJobStatus, tvFarmerName, tvSoilType, tvLocation, tvPhoneNumber, tvNumberOfHoses;
    private RelativeTimeTextView tvLastFarmerOrder;
    private CardView bStartIrrigation;

    //Strings
    private String jobKey;

    //Products
    private FarmerItem farmer;

    //Others
    private LoadingDialog loadingDialog;
    private FirebaseUtils firebase;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.view_farmer);

        setUpToolbar(this);
        getBundle();
        setUp();
        getJob();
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

        tvJobStatus = findViewById(R.id.tvJobStatus);
        ivFarmerPicture = findViewById(R.id.ivFarmerPicture);
        tvFarmerName = findViewById(R.id.tvFarmerName);
        tvSoilType = findViewById(R.id.tvSoilType);
        tvLocation = findViewById(R.id.tvLocation);
        tvPhoneNumber = findViewById(R.id.tvPhoneNumber);
        tvLastFarmerOrder = findViewById(R.id.tvLastFarmerOrder);
        tvNumberOfHoses = findViewById(R.id.tvNumberOfHoses);
        bStartIrrigation = findViewById(R.id.bStartIrrigation);
        bStartIrrigation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(getApplicationContext(), Irrigation.class);
                Bundle b = new Bundle();
                b.putString(KEY_JOB, jobKey);

                //TODO: Get this time from the database
                b.putInt(KEY_TIME, 2);
                i.putExtras(b);
                startActivity(i);
                finish();
            }
        });
    }

    private void getJob() {
        firebase.getJob(jobKey, new JobQueryListener() {
            @Override
            public void onJobQueryComplete(JobItem job) {
                if (job != null) {
                    setStatus(job);
                    getFarmer(job);
                }
            }
        });
    }

    private void setStatus(JobItem job) {
        switch (job.getStatus()) {
            case 1:
                tvJobStatus.setText(R.string.text_assigned);
                break;
            case 2:
                tvJobStatus.setText(R.string.text_active);
                break;
            case 3:
                tvJobStatus.setText(R.string.text_completed);
                bStartIrrigation.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent i = new Intent(getApplicationContext(), Summary.class);
                        Bundle b = new Bundle();
                        b.putString(KEY_JOB, jobKey);
                        i.putExtras(b);
                        startActivity(i);
                        finish();
                    }
                });
                break;
            case 4:
                tvJobStatus.setText(R.string.text_paid);
                bStartIrrigation.setVisibility(View.INVISIBLE);
                break;
            case 5:
                tvJobStatus.setText(R.string.text_closed);
                bStartIrrigation.setVisibility(View.INVISIBLE);
                break;
        }
    }

    private void getFarmer(JobItem job) {
        firebase.getFarmer(job.getFarmerKey(), new FarmerQueryListener() {
            @Override
            public void onFarmerQueryComplete(FarmerItem farmerItem) {
                farmer = farmerItem;
                if (farmer != null) {
                    setData();
                }
            }
        });
    }

    private void setData() {
        tvFarmerName.setText(farmer.getName());
        tvSoilType.setText(farmer.getSoilType());
        tvLocation.setText(farmer.getPlotAddress());
        tvPhoneNumber.setText(farmer.getPhoneNumber());
        tvLastFarmerOrder.setReferenceTime(formatTime(farmer.getLastService()).getTime());
        tvNumberOfHoses.setText(formatNumber(farmer.getNumberOfHoses()));
        loadingDialog.dismiss();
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