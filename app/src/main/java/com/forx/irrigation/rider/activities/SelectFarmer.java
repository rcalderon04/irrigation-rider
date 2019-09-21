package com.forx.irrigation.rider.activities;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.forx.irrigation.rider.R;
import com.forx.irrigation.rider.adapters.FarmersAdapter;
import com.forx.irrigation.rider.classes.others.RecyclerViewItemClickListener;
import com.forx.irrigation.rider.constructors.FarmerItem;
import com.forx.irrigation.rider.dialogs.LoadingDialog;
import com.forx.irrigation.rider.interfaces.FarmersQueryListener;
import com.forx.irrigation.rider.utils.firebase.FirebaseUtils;

import java.util.ArrayList;

import uk.co.chrisjenx.calligraphy.CalligraphyContextWrapper;

import static com.forx.irrigation.rider.utils.Utils.setUpToolbar;
import static com.forx.irrigation.rider.utils.Utils.showLoading;

@SuppressWarnings({"FieldCanBeLocal", "unused"})
public class SelectFarmer extends AppCompatActivity {

    //Views
    private Toolbar toolbar;
    private LinearLayout llNothingFound;
    private TextView tvNothingFound;

    //RecyclerView
    private RecyclerView recyclerView;
    private FarmersAdapter adapter;
    private LinearLayoutManager layoutManager;

    //Lists
    private final ArrayList<FarmerItem> farmers = new ArrayList<>();

    //Others
    private FirebaseUtils firebase;
    private LoadingDialog loadingDialog;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
        setContentView(R.layout.activity_list);

        setUpToolbar(this);
        setUp();
        getFarmers();
    }

    private void setUp() {
        firebase = new FirebaseUtils();
        loadingDialog = showLoading(this);

        llNothingFound = findViewById(R.id.llNothingFound);
        tvNothingFound = findViewById(R.id.tvNothingFound);
        recyclerView = findViewById(R.id.recyclerView);

        layoutManager = new LinearLayoutManager(this);
        adapter = new FarmersAdapter(this, farmers);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setHasFixedSize(false);
        recyclerView.setAdapter(adapter);
        recyclerView.addOnItemTouchListener(new RecyclerViewItemClickListener(this, new RecyclerViewItemClickListener.OnItemClickListener() {
            @Override
            public void onItemClick(View childView, int position) {
                Intent i = new Intent(getApplicationContext(), SelectRider.class);
                Bundle b = new Bundle();
                b.putString("farmerKey", farmers.get(position).getKey());
                i.putExtras(b);
                startActivity(i);
                finish();
            }

            @Override
            public void onItemLongPress(View childView, int position) {
                //No-op
            }

            @Override
            public void onDoubleTap(View childView, int position) {
                //No-op
            }
        }));

        tvNothingFound.setText(R.string.text_no_farmers);
    }

    private void getFarmers() {
        firebase.getFarmers(new FarmersQueryListener() {
            @Override
            public void onFarmersQueryComplete(ArrayList<FarmerItem> farmersList) {
                farmers.clear();
                farmers.addAll(farmersList);
                processFarmers();
            }
        });
    }

    private void processFarmers() {
        if (farmers.size() > 0) {
            llNothingFound.setVisibility(View.GONE);
        } else {
            llNothingFound.setVisibility(View.VISIBLE);
        }

        adapter.notifyDataSetChanged();
        loadingDialog.dismiss();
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