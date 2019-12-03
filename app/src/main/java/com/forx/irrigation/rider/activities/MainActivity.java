package com.forx.irrigation.rider.activities;

import android.content.Context;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.forx.irrigation.rider.R;
import com.forx.irrigation.rider.fragments.Jobs;
import com.forx.irrigation.rider.fragments.Rider;
import com.forx.irrigation.rider.fragments.Status;
import com.roughike.bottombar.BottomBar;

import uk.co.chrisjenx.calligraphy.CalligraphyContextWrapper;

import static com.forx.irrigation.rider.utils.Utils.setUpStatusBar;

@SuppressWarnings("FieldCanBeLocal")
public class MainActivity extends AppCompatActivity {

    //Fragments
    private FragmentManager fragmentManager;
    private Fragment currentFragment;
    private Fragment jobsFragment = new Jobs();
    private Fragment riderFragment = new Rider();
    private Fragment statusFragment = new Status();

    //Others
    private BottomBar bottomBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main_activity);

        createFragments();
        setUpStatusBar(this);
        setUpBottomBar();
    }

    private void createFragments() {
        fragmentManager = getSupportFragmentManager();

        addHideFragment(riderFragment, "riders");
        addHideFragment(statusFragment, "status");

        fragmentManager.beginTransaction().add(R.id.container, jobsFragment, "jobs").commit();
        currentFragment = jobsFragment;
    }

    @SuppressWarnings("SameParameterValue")
    private void addHideFragment(Fragment fragment, String tag) {
        fragmentManager.beginTransaction().add(R.id.container, fragment, tag).hide(fragment).commit();
        getSupportFragmentManager().executePendingTransactions();
    }

    private void hideShowFragment(Fragment hide, Fragment show) {
        fragmentManager.beginTransaction().hide(hide).show(show).commit();
    }

    private void setUpBottomBar() {
        bottomBar = findViewById(R.id.bottomBar);
        bottomBar.setOnTabSelectListener(tabId -> {
            switch (tabId) {
                case R.id.mJobs:
                    hideShowFragment(currentFragment, jobsFragment);
                    currentFragment = jobsFragment;
                    break;
                case R.id.mRiders:
                    hideShowFragment(currentFragment, riderFragment);
                    currentFragment = riderFragment;
                    break;
                case R.id.mStatus:
                    hideShowFragment(currentFragment, statusFragment);
                    currentFragment = statusFragment;
                    break;
            }
        });
    }

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(CalligraphyContextWrapper.wrap(newBase));
    }
}