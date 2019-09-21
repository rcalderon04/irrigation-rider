package com.forx.irrigation.rider.activities;

import android.content.Context;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.forx.irrigation.rider.R;
import com.forx.irrigation.rider.constructors.RiderItem;
import com.forx.irrigation.rider.dialogs.LoadingDialog;
import com.forx.irrigation.rider.interfaces.RiderQueryListener;
import com.forx.irrigation.rider.utils.firebase.FirebaseUtils;
import com.github.curioustechizen.ago.RelativeTimeTextView;
import com.mikhaellopez.circularimageview.CircularImageView;

import uk.co.chrisjenx.calligraphy.CalligraphyContextWrapper;

import static com.forx.irrigation.rider.utils.Utils.setUpToolbar;
import static com.forx.irrigation.rider.utils.Utils.showLoading;

@SuppressWarnings({"FieldCanBeLocal", "CanBeFinal", "unused"})
public class ViewRider extends AppCompatActivity {

    //Views
    private TextView tvToolbarText;
    private CircularImageView ivRiderPicture;
    private TextView tvRiderName, tvRiderPhoneNumber, tvAmountOwed, tvRiderStatus;
    private RelativeTimeTextView tvLastRiderOrder;

    //Strings
    private String riderKey;

    //Products
    private RiderItem rider;

    //Others
    private LoadingDialog loadingDialog;
    private FirebaseUtils firebase;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.view_rider);

        setUpToolbar(this);
        getBundle();
        setUp();
        getRider();
    }

    private void getBundle() {
        Bundle b = getIntent().getExtras();
        riderKey = b.getString("riderKey");
    }

    private void setUp() {
        firebase = new FirebaseUtils();
        loadingDialog = showLoading(this);

        ivRiderPicture = findViewById(R.id.ivRiderPicture);
        tvRiderName = findViewById(R.id.tvRiderName);
        tvRiderPhoneNumber = findViewById(R.id.tvRiderPhoneNumber);
        tvAmountOwed = findViewById(R.id.tvAmountOwed);
        tvRiderStatus = findViewById(R.id.tvRiderStatus);
        tvLastRiderOrder = findViewById(R.id.tvLastRiderOrder);
    }

    private void getRider() {
        firebase.getRider(riderKey, new RiderQueryListener() {
            @Override
            public void onRiderQueryComplete(RiderItem riderItem) {
                rider = riderItem;
                if (rider != null) {
                    setData();
                }
            }
        });
    }

    private void setData() {
        tvRiderName.setText(rider.getName());
        tvRiderPhoneNumber.setText(rider.getPhoneNumber());
        tvAmountOwed.setText(rider.getAmountOwed());
        tvRiderStatus.setText("Active");
        tvLastRiderOrder.setText("Last order 2 days ago");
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