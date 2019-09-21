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
import com.forx.irrigation.rider.adapters.RidersAdapter;
import com.forx.irrigation.rider.classes.others.RecyclerViewItemClickListener;
import com.forx.irrigation.rider.constructors.RiderItem;
import com.forx.irrigation.rider.dialogs.LoadingDialog;
import com.forx.irrigation.rider.interfaces.RidersQueryListener;
import com.forx.irrigation.rider.utils.firebase.FirebaseUtils;

import java.util.ArrayList;

import uk.co.chrisjenx.calligraphy.CalligraphyContextWrapper;

import static com.forx.irrigation.rider.utils.Utils.setUpToolbar;
import static com.forx.irrigation.rider.utils.Utils.showLoading;

@SuppressWarnings({"FieldCanBeLocal", "unused"})
public class SelectRider extends AppCompatActivity {

    //Views
    private Toolbar toolbar;
    private LinearLayout llNothingFound;
    private TextView tvNothingFound;

    //RecyclerView
    private RecyclerView recyclerView;
    private RidersAdapter adapter;
    private LinearLayoutManager layoutManager;

    //Lists
    private final ArrayList<RiderItem> riders = new ArrayList<>();

    //Strings
    private String farmerKey;

    //Others
    private FirebaseUtils firebase;
    private LoadingDialog loadingDialog;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
        setContentView(R.layout.activity_list);

        setUpToolbar(this);
        getBundle();
        setUp();
        getRiders();
    }

    private void getBundle() {
        Bundle b = getIntent().getExtras();
        farmerKey = b.getString("farmerKey");
    }

    private void setUp() {
        firebase = new FirebaseUtils();
        loadingDialog = showLoading(this);

        llNothingFound = findViewById(R.id.llNothingFound);
        tvNothingFound = findViewById(R.id.tvNothingFound);
        recyclerView = findViewById(R.id.recyclerView);

        layoutManager = new LinearLayoutManager(this);
        adapter = new RidersAdapter(this, riders);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setHasFixedSize(false);
        recyclerView.setAdapter(adapter);
        recyclerView.addOnItemTouchListener(new RecyclerViewItemClickListener(this, new RecyclerViewItemClickListener.OnItemClickListener() {
            @Override
            public void onItemClick(View childView, int position) {
                Intent i = new Intent(getApplicationContext(), SelectInventory.class);
                Bundle b = new Bundle();
                b.putString("farmerKey", farmerKey);
                b.putString("riderKey", riders.get(position).getKey());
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

        tvNothingFound.setText(R.string.text_no_riders);
    }

    private void getRiders() {
        firebase.getRiders(new RidersQueryListener() {
            @Override
            public void onRidersQueryComplete(ArrayList<RiderItem> ridersList) {
                riders.clear();
                riders.addAll(ridersList);
                processJobs();
            }
        });
    }

    private void processJobs() {
        if (riders.size() > 0) {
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