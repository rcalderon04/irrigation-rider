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
import com.forx.irrigation.rider.interfaces.FarmerQueryListener;
import com.forx.irrigation.rider.utils.firebase.FirebaseUtils;
import com.github.curioustechizen.ago.RelativeTimeTextView;
import com.mikhaellopez.circularimageview.CircularImageView;

import uk.co.chrisjenx.calligraphy.CalligraphyContextWrapper;

import static com.forx.irrigation.rider.utils.Utils.formatTime;
import static com.forx.irrigation.rider.utils.Utils.setUpToolbar;
import static com.forx.irrigation.rider.utils.Utils.showLoading;

@SuppressWarnings({"FieldCanBeLocal", "CanBeFinal", "unused"})
public class ViewFarmer extends AppCompatActivity {

    //Views
    private TextView tvToolbarText;
    private CircularImageView ivFarmerPicture;
    private TextView tvFarmerName, tvSoilType, tvLocation, tvFarmerStatus;
    private RelativeTimeTextView tvLastFarmerOrder;

    //Strings
    private String farmerKey;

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
        getFarmer();
    }

    private void getBundle() {
        Bundle b = getIntent().getExtras();
        if (b != null) {
            farmerKey = b.getString("farmerKey");
        }
    }

    private void setUp() {
        firebase = new FirebaseUtils();
        loadingDialog = showLoading(this);

        ivFarmerPicture = findViewById(R.id.ivFarmerPicture);
        tvFarmerName = findViewById(R.id.tvFarmerName);
        tvSoilType = findViewById(R.id.tvSoilType);
        tvLocation = findViewById(R.id.tvLocation);
        tvFarmerStatus = findViewById(R.id.tvFarmerStatus);
        tvLastFarmerOrder = findViewById(R.id.tvLastFarmerOrder);
    }

    private void getFarmer() {
        firebase.getFarmer(farmerKey, new FarmerQueryListener() {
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
        tvFarmerStatus.setText(R.string.text_active);
        tvLastFarmerOrder.setReferenceTime(formatTime(farmer.getLastService()).getTime());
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