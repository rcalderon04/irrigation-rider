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
import com.forx.irrigation.rider.interfaces.InventoryItemQueryListener;
import com.forx.irrigation.rider.interfaces.RiderQueryListener;
import com.forx.irrigation.rider.utils.firebase.FirebaseUtils;
import com.github.curioustechizen.ago.RelativeTimeTextView;
import com.google.firebase.auth.FirebaseAuth;
import com.mikhaellopez.circularimageview.CircularImageView;

import uk.co.chrisjenx.calligraphy.CalligraphyContextWrapper;

import static com.forx.irrigation.rider.utils.Utils.setUpToolbar;

@SuppressWarnings({"FieldCanBeLocal", "unused"})
public class JobSummary extends AppCompatActivity {

    //Views: Farmer
    private CardView cvFarmer;
    private CircularImageView ivFarmerPicture;
    private TextView tvFarmerName, tvSoilType, tvLocation, tvFarmerStatus;
    private RelativeTimeTextView tvLastFarmerOrder;

    //Views: Rider
    private CardView cvRider;
    private CircularImageView ivRiderPicture;
    private TextView tvRiderName, tvAmountOwed, tvRiderStatus;
    private RelativeTimeTextView tvLastRiderOrder;

    //Views: Inventory
    private CardView cvInventory;
    private TextView tvInventoryName, tvInventoryRiderName, tvInventoryStatus;
    private RelativeTimeTextView tvInventoryLastTaken;

    private Button bAddJob;

    //Dialogs
    private LoadingDialog loadingDialog;

    //Strings
    private String farmerKey;
    private String riderKey;
    private String inventoryItemKey;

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
        setContentView(R.layout.job_summary);

        setUpToolbar(this);
        getBundle();
        setUp();
        getFarmer();
        getRider();
        getInventoryItem();
    }

    private void getBundle() {
        Bundle b = getIntent().getExtras();
        farmerKey = b.getString("farmerKey");
        riderKey = b.getString("riderKey");
        inventoryItemKey = b.getString("inventoryItemKey");
    }

    private void setUp() {
        auth = FirebaseAuth.getInstance();
        firebase = new FirebaseUtils();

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

        cvInventory = findViewById(R.id.cvInventory);
        tvInventoryName = findViewById(R.id.tvInventoryName);
        tvInventoryRiderName = findViewById(R.id.tvInventoryRiderName);
        tvInventoryStatus = findViewById(R.id.tvInventoryStatus);
        tvInventoryLastTaken = findViewById(R.id.tvInventoryLastTaken);

        bAddJob = findViewById(R.id.bAddJob);

        cvFarmer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(getApplicationContext(), ViewFarmer.class);
                Bundle b = new Bundle();
                b.putString("farmerKey", farmerKey);
                i.putExtras(b);
                startActivity(i);
            }
        });

        cvRider.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(getApplicationContext(), ViewRider.class);
                Bundle b = new Bundle();
                b.putString("riderKey", riderKey);
                i.putExtras(b);
                startActivity(i);
            }
        });

        cvInventory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(getApplicationContext(), ViewInventory.class);
                Bundle b = new Bundle();
                b.putString("inventoryItemKey", inventoryItemKey);
                i.putExtras(b);
                startActivity(i);
            }
        });

        bAddJob.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                createJob();
            }
        });
    }

    private void getFarmer() {
        firebase.getFarmer(farmerKey, new FarmerQueryListener() {
            @Override
            public void onFarmerQueryComplete(FarmerItem farmerItem) {
                farmer = farmerItem;
                setFarmerData(farmer);
            }
        });
    }

    private void getRider() {
        firebase.getRider(riderKey, new RiderQueryListener() {
            @Override
            public void onRiderQueryComplete(RiderItem riderItem) {
                rider = riderItem;
                setRiderData(rider);
            }
        });
    }

    private void getInventoryItem() {
        firebase.getInventoryItem(inventoryItemKey, new InventoryItemQueryListener() {
            @Override
            public void onInventoryItemQueryComplete(InventoryItem inventoryItem) {
                inventory = inventoryItem;
                setInventoryData(inventoryItem);
            }
        });
    }

    private void setFarmerData(FarmerItem farmer) {
        tvFarmerName.setText(farmer.getName());
        tvSoilType.setText(farmer.getSoilType());
        tvLocation.setText(farmer.getPhysicalAddress());
        tvFarmerStatus.setText("Active");
        tvLastFarmerOrder.setText("Last order 2 days ago");
    }

    private void setRiderData(RiderItem rider) {
        tvRiderName.setText(rider.getName());
        tvAmountOwed.setText(rider.getAmountOwed());
        tvRiderStatus.setText("Active");
        tvLastRiderOrder.setText("Last order 2 days ago");
    }

    private void setInventoryData(InventoryItem inventoryItem) {
        tvInventoryName.setText(inventoryItem.getInventoryName());
        tvInventoryStatus.setText("Active");
        tvInventoryLastTaken.setText("Taken 2 hours ago");

        if (inventoryItem.getRiderName() != null && inventoryItem.getRiderName().length() > 0) {
            tvInventoryRiderName.setText(inventoryItem.getRiderName());
        } else {
            tvInventoryRiderName.setText("Available");
        }
    }

    private void createJob() {
        JobItem job = new JobItem(farmer, rider, inventory);
        firebase.addJob(job);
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