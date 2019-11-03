package com.forx.irrigation.rider.activities;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothProfile;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.forx.irrigation.rider.R;
import com.forx.irrigation.rider.dialogs.LoadingDialog;
import com.forx.irrigation.rider.interfaces.JobQueryListener;
import com.forx.irrigation.rider.models.JobItem;
import com.forx.irrigation.rider.utils.BluetoothConnector;
import com.forx.irrigation.rider.utils.firebase.FirebaseUtils;

import java.io.IOException;
import java.util.Set;
import java.util.Timer;
import java.util.TimerTask;

import me.itangqi.waveloadingview.WaveLoadingView;
import uk.co.chrisjenx.calligraphy.CalligraphyContextWrapper;

import static com.forx.irrigation.rider.app.Constants.JOB_STATUS_ACTIVE;
import static com.forx.irrigation.rider.app.Constants.JOB_STATUS_COMPLETED;
import static com.forx.irrigation.rider.app.Constants.KEY_JOB;
import static com.forx.irrigation.rider.app.Constants.KEY_TIME;
import static com.forx.irrigation.rider.utils.Utils.formatTime;
import static com.forx.irrigation.rider.utils.Utils.setUpToolbar;
import static com.forx.irrigation.rider.utils.Utils.showLoading;
import static com.forx.irrigation.rider.utils.Utils.showMessage;

@SuppressWarnings({"FieldCanBeLocal", "CanBeFinal", "unused"})
public class Irrigation extends AppCompatActivity {

    private String TAG = "Irrigation";

    //Views
    private TextView tvToolbarText;
    private WaveLoadingView mWaveLoadingView;
    private TextView tvIrrigationTime;
    private CardView bStartIrrigation, bStopIrrigation;
    private ImageView ivStartIcon;

    //Strings
    private String jobKey;

    //Integers
    private int recommendedIrrigationTime;
    private int secondsElapsed = 0;
    private int REQUEST_ENABLE_BLUETOOTH = 1001;

    //Boolean
    private Boolean isIrrigating = false;
    private Boolean isPaused = false;
    private Boolean startedTimer = false;

    //Bluetooth
    private BluetoothAdapter bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
    private BluetoothProfile.ServiceListener profileListener;
    private BroadcastReceiver receiver;

    //Others
    private JobItem job;
    private Timer irrigationTimer = new Timer();
    private TimerTask irrigationTimerTask;
    private LoadingDialog loadingDialog;
    private FirebaseUtils firebase;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.irrigation);

        setUpToolbar(this);
        getBundle();
        setUp();
        getJob();
    }

    private void getBundle() {
        Bundle b = getIntent().getExtras();
        if (b != null) {
            jobKey = b.getString(KEY_JOB);
            recommendedIrrigationTime = b.getInt(KEY_TIME);
        }
    }

    private void setUp() {
        firebase = new FirebaseUtils();
        loadingDialog = showLoading(this);

        mWaveLoadingView = findViewById(R.id.waveLoadingView);
        mWaveLoadingView.setAnimDuration(10000);

        tvIrrigationTime = findViewById(R.id.tvIrrigationTime);
        bStartIrrigation = findViewById(R.id.bStartIrrigation);
        bStopIrrigation = findViewById(R.id.bStopIrrigation);
        ivStartIcon = findViewById(R.id.ivStartIcon);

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


        setUpBluetooth();
    }

    private void getJob() {
        firebase.getJob(jobKey, new JobQueryListener() {
            @Override
            public void onJobQueryComplete(JobItem jobItem) {
                job = jobItem;
                loadingDialog.dismiss();
            }
        });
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

    private void setUpBluetooth() {
        if (bluetoothAdapter != null) {
            if (!bluetoothAdapter.isEnabled()) {
                Intent enableBtIntent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
                startActivityForResult(enableBtIntent, REQUEST_ENABLE_BLUETOOTH);
            }
        }

        listenForBluetoothDevice();
        getBluetoothIrrigationDevice();
    }

    private void listenForBluetoothDevice() {
        receiver = new BroadcastReceiver() {
            public void onReceive(Context context, Intent intent) {
                String action = intent.getAction();
                if (BluetoothDevice.ACTION_FOUND.equals(action)) {
                    BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
                    String deviceName = device.getName();
                    String deviceHardwareAddress = device.getAddress();
                    Log.d(TAG, "Device Connected: " + device.getName());
                }
            }
        };

        IntentFilter filter = new IntentFilter(BluetoothDevice.ACTION_FOUND);
        registerReceiver(receiver, filter);
    }

    private void getBluetoothIrrigationDevice() {
        Set<BluetoothDevice> pairedDevices = bluetoothAdapter.getBondedDevices();
        if (pairedDevices.size() > 0) {
            for (BluetoothDevice device : pairedDevices) {
                String deviceName = device.getName();
                String deviceHardwareAddress = device.getAddress(); // MAC address

                if (deviceName.contains("H2GO")) {
                    processIrrigationDevice(device);
                }
            }
        }
    }

    private void processIrrigationDevice(BluetoothDevice device) {
        Log.d(TAG, "Device: " + device.getName());
        BluetoothConnector bluetoothConnector = new BluetoothConnector(device, false, bluetoothAdapter, null);
        try {
            bluetoothConnector.connect();
        } catch (IOException e) {
            Log.d(TAG, "Device: " + e.getMessage());
            e.printStackTrace();
        }

    }

    private TimerTask createTimerTask() {
        return new TimerTask() {
            @Override
            public void run() {
                if (!isPaused) {
                    startedTimer = true;
                    secondsElapsed += 1;
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            float percentageElapsed = ((float) secondsElapsed / (recommendedIrrigationTime * 60)) * 100;
                            mWaveLoadingView.setProgressValue((int) percentageElapsed);
                            tvIrrigationTime.setText(formatTime(secondsElapsed));

                            if (secondsElapsed >= recommendedIrrigationTime * 60) {
                                tvIrrigationTime.setTextColor(getResources().getColor(R.color.colorWhite));
                            } else {
                                tvIrrigationTime.setTextColor(getResources().getColor(R.color.colorPrimaryText));
                            }
                        }
                    });
                }
            }
        };
    }

    private void startIrrigation() {
        if (!isPaused) {
            updateJobStatus(JOB_STATUS_ACTIVE);
            isIrrigating = true;
            ivStartIcon.setImageResource(R.drawable.ic_pause);
            bStopIrrigation.setVisibility(View.VISIBLE);

            if (!startedTimer) {
                irrigationTimer = new Timer();
                irrigationTimer.scheduleAtFixedRate(createTimerTask(), 0, 1000);
            }
        } else {
            isPaused = false;
            startIrrigation();
        }
    }

    private void pauseIrrigation() {
        isPaused = true;
        ivStartIcon.setImageResource(R.drawable.ic_start_irrigation);
    }

    private void stopIrrigation() {
        isIrrigating = false;
        bStartIrrigation.setVisibility(View.INVISIBLE);
        bStopIrrigation.setVisibility(View.INVISIBLE);
        irrigationTimer.cancel();
        updateJobStatus(JOB_STATUS_COMPLETED);
        viewIrrigationSummary();
    }

    private void updateJobStatus(int jobStatus) {
        job.setStatus(jobStatus);
        firebase.updateJob(jobKey, job);
        Log.d("YAYA", "Update job");
    }

    private void viewIrrigationSummary() {
        Intent i = new Intent(getApplicationContext(), Summary.class);
        Bundle b = new Bundle();
        b.putString(KEY_JOB, jobKey);
        i.putExtras(b);
        startActivity(i);
        finish();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_ENABLE_BLUETOOTH) {
            if (resultCode == RESULT_OK) {
                getBluetoothIrrigationDevice();
            } else {
                showMessage(this, R.string.text_bluetooth_error);
            }
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        unregisterReceiver(receiver);
    }

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(CalligraphyContextWrapper.wrap(newBase));
    }
}