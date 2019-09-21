package com.forx.irrigation.rider.activities;

import android.content.Context;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.forx.irrigation.rider.R;
import com.forx.irrigation.rider.constructors.InventoryItem;
import com.forx.irrigation.rider.dialogs.LoadingDialog;
import com.forx.irrigation.rider.interfaces.InventoryItemQueryListener;
import com.forx.irrigation.rider.utils.firebase.FirebaseUtils;
import com.github.curioustechizen.ago.RelativeTimeTextView;

import uk.co.chrisjenx.calligraphy.CalligraphyContextWrapper;

import static com.forx.irrigation.rider.utils.Utils.setUpToolbar;
import static com.forx.irrigation.rider.utils.Utils.showLoading;

@SuppressWarnings({"FieldCanBeLocal", "CanBeFinal", "unused"})
public class ViewInventory extends AppCompatActivity {

    //Views
    private TextView tvInventoryName, tvInventoryRiderName, tvInventoryStatus;
    private RelativeTimeTextView tvInventoryLastTaken;

    //Strings
    private String inventoryItemKey;

    //Products
    private InventoryItem inventoryItem;

    //Others
    private LoadingDialog loadingDialog;
    private FirebaseUtils firebase;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.view_inventory);

        setUpToolbar(this);
        getBundle();
        setUp();
        getInventory();
    }

    private void getBundle() {
        Bundle b = getIntent().getExtras();
        inventoryItemKey = b.getString("inventoryItemKey");
    }

    private void setUp() {
        firebase = new FirebaseUtils();
        loadingDialog = showLoading(this);

        tvInventoryName = findViewById(R.id.tvInventoryName);
        tvInventoryRiderName = findViewById(R.id.tvInventoryRiderName);
        tvInventoryStatus = findViewById(R.id.tvInventoryStatus);
        tvInventoryLastTaken = findViewById(R.id.tvInventoryLastTaken);
    }

    private void getInventory() {
        firebase.getInventoryItem(inventoryItemKey, new InventoryItemQueryListener() {
            @Override
            public void onInventoryItemQueryComplete(InventoryItem inventoryListItem) {
                inventoryItem = inventoryListItem;
                if (inventoryItem != null) {
                    setData();
                }
            }
        });
    }

    private void setData() {
        tvInventoryName.setText(inventoryItem.getInventoryName());
        tvInventoryStatus.setText("Active");
        tvInventoryLastTaken.setText("Taken 2 hours ago");

        if (inventoryItem.getRiderName() != null && inventoryItem.getRiderName().length() > 0) {
            tvInventoryRiderName.setText(inventoryItem.getRiderName());
        } else {
            tvInventoryRiderName.setText("Available");
        }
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