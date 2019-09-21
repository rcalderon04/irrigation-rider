package com.forx.irrigation.rider.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.forx.irrigation.rider.R;
import com.forx.irrigation.rider.activities.AddFarmer;
import com.forx.irrigation.rider.activities.ViewFarmer;
import com.forx.irrigation.rider.adapters.FarmersAdapter;
import com.forx.irrigation.rider.classes.others.RecyclerViewItemClickListener;
import com.forx.irrigation.rider.constructors.FarmerItem;
import com.forx.irrigation.rider.dialogs.LoadingDialog;
import com.forx.irrigation.rider.interfaces.FarmersQueryListener;
import com.forx.irrigation.rider.utils.firebase.FirebaseUtils;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

import static com.forx.irrigation.rider.utils.Utils.showLoading;

@SuppressWarnings("FieldCanBeLocal")
public class Farmers extends Fragment {

    //Views
    private Toolbar toolbar;
    private View rootView;
    private FloatingActionButton fabAddFarmer;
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
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        rootView = inflater.inflate(R.layout.fragment_farmers, container, false);

        setUpToolBar();
        setUp();
        getFarmers();

        return rootView;
    }

    private void setUpToolBar() {
        setHasOptionsMenu(true);
        toolbar = rootView.findViewById(R.id.toolbar);
        toolbar.inflateMenu(R.menu.menu_farmers);
        toolbar.getMenu().findItem(R.id.mShowAll).setOnMenuItemClickListener(new MenuItem.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem menuItem) {
                //No-op
                return false;
            }
        });
    }

    private void setUp() {
        firebase = new FirebaseUtils();
        loadingDialog = showLoading(getActivity());

        fabAddFarmer = rootView.findViewById(R.id.fab);
        llNothingFound = rootView.findViewById(R.id.llNothingFound);
        tvNothingFound = rootView.findViewById(R.id.tvNothingFound);
        recyclerView = rootView.findViewById(R.id.recyclerView);

        layoutManager = new LinearLayoutManager(getActivity());
        adapter = new FarmersAdapter(getActivity(), farmers);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setHasFixedSize(false);
        recyclerView.setAdapter(adapter);
        recyclerView.addOnItemTouchListener(new RecyclerViewItemClickListener(getActivity(), new RecyclerViewItemClickListener.OnItemClickListener() {
            @Override
            public void onItemClick(View childView, int position) {
                Intent i = new Intent(getActivity(), ViewFarmer.class);
                Bundle b = new Bundle();
                b.putString("farmerKey", farmers.get(position).getKey());
                i.putExtras(b);
                startActivity(i);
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
        fabAddFarmer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(getActivity(), AddFarmer.class));
            }
        });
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
}