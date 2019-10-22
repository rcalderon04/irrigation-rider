package com.forx.irrigation.rider.activities;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.forx.irrigation.rider.R;
import com.forx.irrigation.rider.constructors.JobItem;
import com.forx.irrigation.rider.dialogs.LoadingDialog;
import com.forx.irrigation.rider.interfaces.JobQueryListener;
import com.forx.irrigation.rider.utils.firebase.FirebaseUtils;

import me.itangqi.waveloadingview.WaveLoadingView;
import uk.co.chrisjenx.calligraphy.CalligraphyContextWrapper;

import static com.forx.irrigation.rider.classes.Constants.JOB_STATUS_ACTIVE;
import static com.forx.irrigation.rider.classes.Constants.JOB_STATUS_COMPLETED;
import static com.forx.irrigation.rider.utils.Utils.setUpToolbar;
import static com.forx.irrigation.rider.utils.Utils.showLoading;

@SuppressWarnings({"FieldCanBeLocal", "CanBeFinal", "unused"})
public class Irrigation extends AppCompatActivity {

    //Views
    private TextView tvToolbarText;
    private WaveLoadingView mWaveLoadingView;
    private TextView tvIrrigationTime, tvSecondsLeftTitle;
    private Button bStartIrrigation, bStopIrrigation;

    //Strings
    private String jobKey;

    //Integers
    private int irrigationTime;

    //Boolean
    private Boolean isIrrigating = false;
    private Boolean isPaused = false;

    //Others
    private JobItem job;
    private CountDownTimer irrigationTimer;
    private LoadingDialog loadingDialog;
    private FirebaseUtils firebase;
    private long timeLeftWhenPaused;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.irrigation);

        setUpToolbar(this);
        getBundle();
        setUp();
        getJob();
        setData();
    }

    private void getBundle() {
        Bundle b = getIntent().getExtras();
        if (b != null) {
            jobKey = b.getString("jobKey");
            irrigationTime = b.getInt("time");
        }
    }

    private void setUp() {
        firebase = new FirebaseUtils();
        loadingDialog = showLoading(this);

        mWaveLoadingView = findViewById(R.id.waveLoadingView);
        mWaveLoadingView.setAnimDuration(10000);

        tvIrrigationTime = findViewById(R.id.tvIrrigationTime);
        tvSecondsLeftTitle = findViewById(R.id.tvSecondsLeftTitle);
        bStartIrrigation = findViewById(R.id.bStartIrrigation);
        bStopIrrigation = findViewById(R.id.bStopIrrigation);

        bStartIrrigation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (isIrrigating && !isPaused) {
                    pauseIrrigation();
                } else {
                    startIrrigation();
                }
            }
        });

        bStopIrrigation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showStopIrrigationDialog();
            }
        });

        setUpTimer(irrigationTime * 60 * 1000);
    }

    private void getJob() {
        firebase.getJob(jobKey, new JobQueryListener() {
            @Override
            public void onJobQueryComplete(JobItem jobItem) {
                job = jobItem;
            }
        });
    }

    private void setData() {
        tvIrrigationTime.setText(String.valueOf(irrigationTime * 60));
        loadingDialog.dismiss();
    }

    private void showStopIrrigationDialog() {
        pauseIrrigation();
        new AlertDialog.Builder(Irrigation.this)
                .setTitle(getString(R.string.text_finish_irrigation_title))
                .setMessage(getString(R.string.text_finish_irrigation_message))
                .setPositiveButton(android.R.string.yes, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int which) {
                        stopIrrigation();
                    }
                })
                .setNegativeButton(android.R.string.cancel, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        startIrrigation();
                        dialogInterface.dismiss();
                    }
                })
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

    private void setUpTimer(long time) {
        irrigationTimer = new CountDownTimer(time, 1000) {
            public void onTick(long millisUntilFinished) {
                timeLeftWhenPaused = millisUntilFinished;
                if (!isPaused) {
                    long totalTime = Irrigation.this.irrigationTime * 60 * 1000;
                    float percentageLeft = ((float) millisUntilFinished / totalTime) * 80;
                    mWaveLoadingView.setProgressValue((int) percentageLeft);
                    tvIrrigationTime.setText(String.valueOf(millisUntilFinished / 1000));
                }
            }

            public void onFinish() {
                stopIrrigation();
            }
        };
    }

    private void startIrrigation() {
        if (!isPaused) {
            updateJobStatus(JOB_STATUS_ACTIVE);
            isIrrigating = true;
            bStartIrrigation.setText(R.string.text_pause_irrigation);
            tvSecondsLeftTitle.setVisibility(View.VISIBLE);
            bStopIrrigation.setVisibility(View.VISIBLE);
            irrigationTimer.start();
        } else {
            isPaused = false;
            setUpTimer(timeLeftWhenPaused);
            startIrrigation();
        }
    }

    private void pauseIrrigation() {
        isPaused = true;
        bStartIrrigation.setText(R.string.text_start_irrigation);
        irrigationTimer.cancel();
    }

    private void stopIrrigation() {
        isIrrigating = false;
        bStartIrrigation.setVisibility(View.INVISIBLE);
        tvSecondsLeftTitle.setVisibility(View.INVISIBLE);
        bStopIrrigation.setVisibility(View.INVISIBLE);
        irrigationTimer.cancel();
        updateJobStatus(JOB_STATUS_COMPLETED);
        viewIrrigationSummary();
    }

    private void updateJobStatus(int jobStatus) {
        job.setStatus(jobStatus);
        firebase.updateJob(jobKey, job);
    }

    private void viewIrrigationSummary() {
        Intent i = new Intent(getApplicationContext(), Summary.class);
        Bundle b = new Bundle();
        b.putString("jobKey", jobKey);
        i.putExtras(b);
        startActivity(i);
        finish();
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