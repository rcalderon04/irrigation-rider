package com.forx.irrigation.rider.activities;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.forx.irrigation.rider.R;
import com.forx.irrigation.rider.constructors.FarmerItem;
import com.forx.irrigation.rider.constructors.InventoryItem;
import com.forx.irrigation.rider.constructors.JobItem;
import com.forx.irrigation.rider.constructors.RiderItem;
import com.forx.irrigation.rider.dialogs.LoadingDialog;
import com.forx.irrigation.rider.interfaces.FarmerQueryListener;
import com.forx.irrigation.rider.interfaces.JobQueryListener;
import com.forx.irrigation.rider.interfaces.RiderQueryListener;
import com.forx.irrigation.rider.utils.firebase.FirebaseUtils;
import com.github.curioustechizen.ago.RelativeTimeTextView;
import com.google.firebase.auth.FirebaseAuth;
import com.mikhaellopez.circularimageview.CircularImageView;

import java.util.Locale;

import uk.co.chrisjenx.calligraphy.CalligraphyContextWrapper;

import static com.forx.irrigation.rider.utils.Utils.formatTime;
import static com.forx.irrigation.rider.utils.Utils.setUpToolbar;
import static com.forx.irrigation.rider.utils.Utils.showLoading;

@SuppressWarnings({"FieldCanBeLocal", "unused"})
public class ViewJob extends AppCompatActivity {

    //Views: Farmer
    private CardView cvFarmer;
    private CircularImageView ivFarmerPicture;
    private TextView tvJobStatus, tvFarmerName, tvSoilType, tvLocation, tvFarmerStatus;
    private RelativeTimeTextView tvLastFarmerOrder;

    //Views: Rider
    private CardView cvRider;
    private CircularImageView ivRiderPicture;
    private TextView tvRiderName, tvAmountOwed, tvRiderStatus;
    private RelativeTimeTextView tvLastRiderOrder;

    private Button bStartIrrigation;

    //Dialogs
    private LoadingDialog loadingDialog;

    //Strings
    private String jobKey;

    //Others
    private FarmerItem farmer;
    private RiderItem rider;
    private InventoryItem inventory;
    private FirebaseAuth auth;
    private FirebaseUtils firebase;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
        setContentView(R.layout.view_job);

        setUpToolbar(this);
        getBundle();
        setUp();
        getJob();
    }

    private void getBundle() {
        Bundle b = getIntent().getExtras();
        if (b != null) {
            jobKey = b.getString("jobKey");
        }
    }

    private void setUp() {
        auth = FirebaseAuth.getInstance();
        firebase = new FirebaseUtils();
        loadingDialog = showLoading(this);

        tvJobStatus = findViewById(R.id.tvJobStatus);
        cvFarmer = findViewById(R.id.cvFarmer);
        ivFarmerPicture = findViewById(R.id.ivFarmerPicture);
        tvFarmerName = findViewById(R.id.tvFarmerName);
        tvSoilType = findViewById(R.id.tvSoilType);
        tvLocation = findViewById(R.id.tvLocation);
        tvFarmerStatus = findViewById(R.id.tvFarmerStatus);
        tvLastFarmerOrder = findViewById(R.id.tvLastFarmerOrder);

        cvRider = findViewById(R.id.cvRider);
        ivRiderPicture = findViewById(R.id.ivRiderPicture);
        tvRiderName = findViewById(R.id.tvRiderName);
        tvAmountOwed = findViewById(R.id.tvAmountOwed);
        tvRiderStatus = findViewById(R.id.tvRiderStatus);
        tvLastRiderOrder = findViewById(R.id.tvLastRiderOrder);

        bStartIrrigation = findViewById(R.id.bStartIrrigation);
        bStartIrrigation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(getApplicationContext(), Irrigation.class);
                Bundle b = new Bundle();
                b.putString("jobKey", jobKey);
                b.putInt("time", 300);
                i.putExtras(b);
                startActivity(i);
                finish();
            }
        });

        cvFarmer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(getApplicationContext(), ViewFarmer.class);
                Bundle b = new Bundle();
                b.putString("farmerKey", farmer.getKey());
                i.putExtras(b);
                startActivity(i);
            }
        });
    }

    private void getJob() {
        firebase.getJob(jobKey, new JobQueryListener() {
            @Override
            public void onJobQueryComplete(JobItem job) {
                if (job != null) {
                    getFarmer(job);
                    getRider(job);
                    setStatus(job);
                }
            }
        });
    }

    private void getFarmer(JobItem job) {
        firebase.getFarmer(job.getFarmerKey(), new FarmerQueryListener() {
            @Override
            public void onFarmerQueryComplete(FarmerItem farmerItem) {
                farmer = farmerItem;
                setFarmerData(farmer);
            }
        });
    }

    private void getRider(JobItem job) {
        firebase.getRider(job.getRiderKey(), new RiderQueryListener() {
            @Override
            public void onRiderQueryComplete(RiderItem riderItem) {
                rider = riderItem;
                setRiderData(rider);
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
                bStartIrrigation.setText(R.string.text_continue);
                bStartIrrigation.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent i = new Intent(getApplicationContext(), Summary.class);
                        Bundle b = new Bundle();
                        b.putString("jobKey", jobKey);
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


    private void setFarmerData(FarmerItem farmer) {
        tvFarmerName.setText(farmer.getName());
        tvSoilType.setText(farmer.getSoilType());
        tvLocation.setText(farmer.getPlotAddress());
        tvFarmerStatus.setText(R.string.text_active);
        tvLastFarmerOrder.setReferenceTime(formatTime(farmer.getLastService()).getTime());
    }

    private void setRiderData(RiderItem rider) {
        tvRiderName.setText(rider.getName());
        tvAmountOwed.setText(String.format(Locale.getDefault(), "UGX%d", rider.getAmountOwed()));
        tvRiderStatus.setText(R.string.text_active);
        tvLastRiderOrder.setReferenceTime(formatTime(rider.getLastOrder()).getTime());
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
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(CalligraphyContextWrapper.wrap(newBase));
    }
}