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
import com.forx.irrigation.rider.constructors.InventoryItem;
import com.forx.irrigation.rider.dialogs.LoadingDialog;
import com.forx.irrigation.rider.utils.firebase.FirebaseUtils;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;

import uk.co.chrisjenx.calligraphy.CalligraphyContextWrapper;

import static com.forx.irrigation.rider.utils.Utils.setUpToolbar;
import static com.forx.irrigation.rider.utils.Utils.showMessage;

@SuppressWarnings({"FieldCanBeLocal", "unused"})
public class AddInventory extends AppCompatActivity {

    //Views
    private TextInputLayout tilItemName, tilRiderName;
    private EditText etItemName, etRiderName;
    private Button bAddInventory;

    //Dialogs
    private LoadingDialog loadingDialog;

    //Others
    private FirebaseAuth auth;
    private FirebaseUtils firebase;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
        setContentView(R.layout.add_inventory);

        setUpToolbar(this);
        setUp();
    }

    private void setUp() {
        auth = FirebaseAuth.getInstance();
        firebase = new FirebaseUtils();

        tilItemName = findViewById(R.id.tilItemName);
        tilRiderName = findViewById(R.id.tilRiderName);
        etItemName = findViewById(R.id.etItemName);
        etRiderName = findViewById(R.id.etRiderName);
        bAddInventory = findViewById(R.id.bAddInventory);

        bAddInventory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String itemName = etItemName.getText().toString().trim();
                String riderName = etRiderName.getText().toString().trim();

                if (itemName.length() > 3) {
                    if (riderName.length() > 5) {
                        etItemName.setEnabled(false);
                        etRiderName.setEnabled(false);

                        createInventory(itemName, riderName);
                    } else {
                        showMessage(getApplicationContext(), R.string.text_error_length);
                    }
                } else {
                    showMessage(getApplicationContext(), R.string.text_error_length);
                }
            }
        });
    }

    private void createInventory(final String inventoryName, final String riderName) {
        InventoryItem inventoryItem = new InventoryItem(inventoryName, riderName);
        firebase.addInventory(inventoryItem);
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