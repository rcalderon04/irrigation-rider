package com.forx.irrigation.rider.activities;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.forx.irrigation.rider.R;
import com.forx.irrigation.rider.dialogs.LoadingDialog;
import com.forx.irrigation.rider.models.FarmerItem;
import com.forx.irrigation.rider.models.JobItem;
import com.forx.irrigation.rider.models.TransactionItem;
import com.forx.irrigation.rider.utils.firebase.FirebaseUtils;
import com.mikhaellopez.circularimageview.CircularImageView;

import uk.co.chrisjenx.calligraphy.CalligraphyContextWrapper;

import static com.forx.irrigation.rider.app.Constants.KEY_JOB;
import static com.forx.irrigation.rider.app.Constants.KEY_RECOMMENDED_SERVICE_TIME;
import static com.forx.irrigation.rider.utils.Utils.formatNumber;
import static com.forx.irrigation.rider.utils.Utils.setUpToolbar;
import static com.forx.irrigation.rider.utils.Utils.showLoading;
import static com.forx.irrigation.rider.utils.Utils.tintCard;
import static com.forx.irrigation.rider.utils.calculation.ComputeMotoOpPoint.computeMotoOpPoint;
import static com.forx.irrigation.rider.utils.calculation.ComputeUtils.targetRpm;

@SuppressWarnings({"FieldCanBeLocal", "CanBeFinal", "unused"})
public class ViewFarmer extends AppCompatActivity implements View.OnClickListener {

    //Views
    private TextView tvToolbarText;
    private CircularImageView ivFarmerPicture;
    private TextView tvJobStatus, tvFarmerName, tvSoilType, tvLocation, tvPlotSize, tvPhoneNumber, tvNumberOfHoses;
    private LinearLayout llMoistureSelection;
    private CardView bSoilVeryDry, bSoilDry, bSoilMoist;
    private CardView bStartIrrigation;

    //Strings
    private String jobKey;

    //Soil Moisture Levels
    private int SELECTED_SOIL_MOISTURE = 0;
    private final int SOIL_VERY_DRY = 1;
    private final int SOIL_DRY = 2;
    private final int SOIL_MOIST = 3;

    //Others
    private FarmerItem farmer;
    private JobItem job;
    private TransactionItem transaction;
    private LoadingDialog loadingDialog;
    private FirebaseUtils firebase;
    private double recommendedServiceTime;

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
        tvPlotSize = findViewById(R.id.tvPlotSize);
        tvPhoneNumber = findViewById(R.id.tvPhoneNumber);
        tvNumberOfHoses = findViewById(R.id.tvNumberOfHoses);

        llMoistureSelection = findViewById(R.id.llMoistureSelection);
        bSoilVeryDry = findViewById(R.id.bSoilVeryDry);
        bSoilDry = findViewById(R.id.bSoilDry);
        bSoilMoist = findViewById(R.id.bSoilMoist);
        bStartIrrigation = findViewById(R.id.bStartIrrigation);

        bSoilVeryDry.setOnClickListener(this);
        bSoilDry.setOnClickListener(this);
        bSoilMoist.setOnClickListener(this);
        bStartIrrigation.setOnClickListener(this);
    }

    private void getJob() {
        firebase.getJobOnce(jobKey, jobItem -> {
            if (jobItem != null) {
                job = jobItem;
                procesStatus();
                getFarmer();
            }
        });
    }

    private void procesStatus() {
        switch (job.getStatus()) {
            case 1:
                tvJobStatus.setText(R.string.text_assigned);
                llMoistureSelection.setVisibility(View.VISIBLE);
                break;
            case 2:
                tvJobStatus.setText(R.string.text_active);
                llMoistureSelection.setVisibility(View.VISIBLE);
                break;
            case 3:
                viewIrrigationSummary();
                break;
            case 4:
                tvJobStatus.setText(R.string.text_completed);
                llMoistureSelection.setVisibility(View.GONE);
                break;
            case 5:
                tvJobStatus.setText(R.string.text_paid);
                llMoistureSelection.setVisibility(View.GONE);
                bStartIrrigation.setVisibility(View.GONE);
                break;
            case 6:
                tvJobStatus.setText(R.string.text_closed);
                llMoistureSelection.setVisibility(View.GONE);
                bStartIrrigation.setVisibility(View.GONE);
                break;
        }
    }

    private void viewIrrigationSummary() {
        Intent i = new Intent(getApplicationContext(), Summary.class);
        Bundle b = new Bundle();
        b.putString(KEY_JOB, jobKey);
        i.putExtras(b);
        startActivity(i);
        finish();
    }

    private void getFarmer() {
        firebase.getFarmer(job.getFarmerKey(), farmerItem -> {
            farmer = farmerItem;
            if (farmer != null) {
                setData();
            }
        });
    }

    private void setData() {
        tvFarmerName.setText(farmer.getName());
        tvSoilType.setText(farmer.getSoilType());
        tvLocation.setText(farmer.getPlotAddress());
        tvPlotSize.setText(farmer.getPlotSize() + "m\u00B2");
        tvPhoneNumber.setText(farmer.getPhoneNumber());
        tvNumberOfHoses.setText(formatNumber(farmer.getNumberOfHoses()));
        loadingDialog.dismiss();
    }

    @Override
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.bSoilVeryDry:
                processSoilMoisture(SOIL_VERY_DRY);
                break;
            case R.id.bSoilDry:
                processSoilMoisture(SOIL_DRY);
                break;
            case R.id.bSoilMoist:
                processSoilMoisture(SOIL_MOIST);
                break;
            case R.id.bStartIrrigation:
                Intent i = new Intent(getApplicationContext(), Irrigation.class);
                Bundle b = new Bundle();
                b.putString(KEY_JOB, jobKey);
                b.putDouble(KEY_RECOMMENDED_SERVICE_TIME, recommendedServiceTime);
                i.putExtras(b);
                startActivity(i);
                finish();
                break;
        }
    }

    private void processSoilMoisture(int soilMoisture) {
        calculateRecommendedServiceTime(soilMoisture);
        tintSelectedCard(soilMoisture);
        bStartIrrigation.setVisibility(View.VISIBLE);
        job.setSoilDepletion(soilMoisture);
        jobKey = job.getKey();
        firebase.updateJob(job.getKey(), job);
    }

    private void calculateRecommendedServiceTime(int selectedMoisture) {
        double waterRequired = 0;

        Log.d("YAYA", "Land: " + selectedMoisture + " vs " + farmer.getSoilType());

        switch (selectedMoisture) {
            case SOIL_VERY_DRY:
                switch (farmer.getSoilType().toLowerCase()) {
                    case "sand":
                        waterRequired = 25.4;
                        break;
                    case "loam":
                        waterRequired = 27.9;
                        break;
                    case "clay":
                        waterRequired = 30.5;
                        break;
                }
                break;
            case SOIL_DRY:
                switch (farmer.getSoilType().toLowerCase()) {
                    case "sand":
                        waterRequired = 17.8;
                        break;
                    case "loam":
                        waterRequired = 20.3;
                        break;
                    case "clay":
                        waterRequired = 22.33;
                        break;
                }
                break;
            case SOIL_MOIST:
                switch (farmer.getSoilType().toLowerCase()) {
                    case "sand":
                        waterRequired = 7.7;
                        break;
                    case "loam":
                        waterRequired = 10.2;
                        break;
                    case "clay":
                        waterRequired = 11.22;
                        break;
                }
                break;
        }

//        recommendedTotalWater L=mmWaterRequired mm*plotSize m2
        double recommendedTotalWater = waterRequired * farmer.getPlotSize();

//        recommendedPumpFlowRate Lmin= computeMotoOpPoint(targetRPM, numHose, elevation)
        double recommendedPumpFlowRate = computeMotoOpPoint(targetRpm, farmer.getNumberOfHoses(), farmer.getPumpElevationChange()).getWaterFlowRate();

//        serviceTime minutes=recommendedTotalWater [L]/recommendedPumpFlowRate [Lmin]
        recommendedServiceTime = recommendedTotalWater / recommendedPumpFlowRate;
        job.setRecommendedServiceTime(recommendedServiceTime);
        firebase.updateJob(job.getKey(), job);
    }

    private void tintSelectedCard(int selectedMoisture) {
        switch (selectedMoisture) {
            case SOIL_VERY_DRY:
                if (SELECTED_SOIL_MOISTURE != SOIL_VERY_DRY) {
                    tintCard(bSoilVeryDry, getResources().getColor(R.color.colorPrimaryBackground), getResources().getColor(R.color.colorLightGreen));
                }

                if (SELECTED_SOIL_MOISTURE == SOIL_DRY) {
                    tintCard(bSoilDry, getResources().getColor(R.color.colorLightGreen), getResources().getColor(R.color.colorPrimaryBackground));
                }

                if (SELECTED_SOIL_MOISTURE == SOIL_MOIST) {
                    tintCard(bSoilMoist, getResources().getColor(R.color.colorLightGreen), getResources().getColor(R.color.colorPrimaryBackground));
                }
                break;
            case SOIL_DRY:
                if (SELECTED_SOIL_MOISTURE == SOIL_VERY_DRY) {
                    tintCard(bSoilVeryDry, getResources().getColor(R.color.colorLightGreen), getResources().getColor(R.color.colorPrimaryBackground));
                }

                if (SELECTED_SOIL_MOISTURE != SOIL_DRY) {
                    tintCard(bSoilDry, getResources().getColor(R.color.colorPrimaryBackground), getResources().getColor(R.color.colorLightGreen));
                }

                if (SELECTED_SOIL_MOISTURE == SOIL_MOIST) {
                    tintCard(bSoilMoist, getResources().getColor(R.color.colorLightGreen), getResources().getColor(R.color.colorPrimaryBackground));
                }
                break;
            case SOIL_MOIST:
                if (SELECTED_SOIL_MOISTURE == SOIL_VERY_DRY) {
                    tintCard(bSoilVeryDry, getResources().getColor(R.color.colorLightGreen), getResources().getColor(R.color.colorPrimaryBackground));
                }

                if (SELECTED_SOIL_MOISTURE == SOIL_DRY) {
                    tintCard(bSoilDry, getResources().getColor(R.color.colorLightGreen), getResources().getColor(R.color.colorPrimaryBackground));
                }

                if (SELECTED_SOIL_MOISTURE != SOIL_MOIST) {
                    tintCard(bSoilMoist, getResources().getColor(R.color.colorPrimaryBackground), getResources().getColor(R.color.colorLightGreen));
                }
                break;
        }

        SELECTED_SOIL_MOISTURE = selectedMoisture;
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