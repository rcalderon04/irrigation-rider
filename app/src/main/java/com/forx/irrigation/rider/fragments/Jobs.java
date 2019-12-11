package com.forx.irrigation.rider.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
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
import com.forx.irrigation.rider.activities.LandingPage;
import com.forx.irrigation.rider.activities.ScanFarmer;
import com.forx.irrigation.rider.activities.ViewFarmer;
import com.forx.irrigation.rider.adapters.JobsAdapter;
import com.forx.irrigation.rider.dialogs.LoadingDialog;
import com.forx.irrigation.rider.models.JobItem;
import com.forx.irrigation.rider.utils.PreferenceUtils;
import com.forx.irrigation.rider.utils.RecyclerViewItemClickListener;
import com.forx.irrigation.rider.utils.firebase.FirebaseUtils;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;

import static com.forx.irrigation.rider.app.Constants.JOB_STATUS_ACTIVE;
import static com.forx.irrigation.rider.app.Constants.JOB_STATUS_ASSIGNED;
import static com.forx.irrigation.rider.app.Constants.JOB_STATUS_CALCULATION;
import static com.forx.irrigation.rider.app.Constants.JOB_STATUS_COMPLETED;
import static com.forx.irrigation.rider.app.Constants.KEY_JOB;
import static com.forx.irrigation.rider.utils.Utils.showLoading;
import static com.forx.irrigation.rider.utils.Utils.sortJobsChronologically;

@SuppressWarnings("FieldCanBeLocal")
public class Jobs extends Fragment {

    //Views
    private Toolbar toolbar;
    private View rootView;
    private LinearLayout llNothingFound;
    private TextView tvNothingFound;
    private FloatingActionButton fabScanFarmer;

    //RecyclerView
    private RecyclerView recyclerView;
    private JobsAdapter adapter;
    private LinearLayoutManager layoutManager;

    //Lists
    private final ArrayList<JobItem> jobs = new ArrayList<>();

    //Others
    private FirebaseUtils firebase;
    private PreferenceUtils preferences;
    private LoadingDialog loadingDialog;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        rootView = inflater.inflate(R.layout.fragment_jobs, container, false);

        setUpToolBar();
        setUp();
        getJobsInProgress();

        return rootView;
    }

    private void setUpToolBar() {
        setHasOptionsMenu(true);
        toolbar = rootView.findViewById(R.id.toolbar);
        toolbar.inflateMenu(R.menu.menu_jobs);
        processToolBarMenu();
    }

    private void processToolBarMenu() {
        toolbar.getMenu().findItem(R.id.mShowAll).setOnMenuItemClickListener(menuItem -> {
            getJobs();
            return false;
        });
        toolbar.getMenu().findItem(R.id.mShowInProgress).setOnMenuItemClickListener(menuItem -> {
            getJobsInProgress();
            return false;
        });
        toolbar.getMenu().findItem(R.id.mShowCompleted).setOnMenuItemClickListener(menuItem -> {
            getCompletedJobs();
            return false;
        });
        toolbar.getMenu().findItem(R.id.mLogOut).setOnMenuItemClickListener(menuItem -> {
            preferences.setRiderKey(null);
            FirebaseAuth.getInstance().signOut();
            Intent i = new Intent(getActivity(), LandingPage.class);
            startActivity(i);
            getActivity().finish();
            return false;
        });
    }

    private void setUp() {
        firebase = new FirebaseUtils();
        preferences = new PreferenceUtils(getActivity());
        loadingDialog = showLoading(getActivity());

        llNothingFound = rootView.findViewById(R.id.llNothingFound);
        tvNothingFound = rootView.findViewById(R.id.tvNothingFound);
        recyclerView = rootView.findViewById(R.id.recyclerView);
        fabScanFarmer = rootView.findViewById(R.id.fab);

        layoutManager = new LinearLayoutManager(getActivity());
        adapter = new JobsAdapter(getActivity(), jobs);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setHasFixedSize(false);
        recyclerView.setAdapter(adapter);
        recyclerView.addOnItemTouchListener(new RecyclerViewItemClickListener(getActivity(), new RecyclerViewItemClickListener.OnItemClickListener() {
            @Override
            public void onItemClick(View childView, int position) {
                Intent i = new Intent(getActivity(), ViewFarmer.class);
                Bundle b = new Bundle();
                b.putString(KEY_JOB, jobs.get(position).getKey());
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

        fabScanFarmer.setOnClickListener(view -> startActivity(new Intent(getActivity(), ScanFarmer.class)));
        tvNothingFound.setText(R.string.text_no_jobs);
    }

    private void getJobs() {
        firebase.getJobsByRider(preferences.getRiderKey(), jobsList -> {
            jobs.clear();
            jobs.addAll(jobsList);
            processJobs();
        });
    }

    private void getJobsInProgress() {
        firebase.getJobsByRider(preferences.getRiderKey(), jobsList -> {
            jobs.clear();
            for (JobItem job : jobsList) {
                if (job.getStatus() == JOB_STATUS_ASSIGNED || job.getStatus() == JOB_STATUS_ACTIVE || job.getStatus() == JOB_STATUS_CALCULATION) {
                    jobs.add(job);
                }
            }
            processJobs();
        });
    }

    private void getCompletedJobs() {
        firebase.getJobsByRider(preferences.getRiderKey(), jobsList -> {
            jobs.clear();
            for (JobItem job : jobsList) {
                if (job.getStatus() == JOB_STATUS_COMPLETED) {
                    jobs.add(job);
                }
            }
            processJobs();
        });
    }

    private void processJobs() {
        sortJobsChronologically(jobs);

        if (jobs.size() > 0) {
            llNothingFound.setVisibility(View.GONE);
        } else {
            llNothingFound.setVisibility(View.VISIBLE);
        }

        adapter.notifyDataSetChanged();
        loadingDialog.dismiss();
    }
}