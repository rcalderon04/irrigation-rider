package com.forx.irrigation.rider.activities;

import android.bluetooth.BluetoothGatt;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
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

import com.clj.fastble.BleManager;
import com.clj.fastble.callback.BleGattCallback;
import com.clj.fastble.callback.BleScanCallback;
import com.clj.fastble.data.BleDevice;
import com.clj.fastble.exception.BleException;
import com.clj.fastble.scan.BleScanRuleConfig;
import com.forx.irrigation.rider.R;
import com.forx.irrigation.rider.comm.Observer;
import com.forx.irrigation.rider.dialogs.LoadingDialog;
import com.forx.irrigation.rider.interfaces.JobQueryListener;
import com.forx.irrigation.rider.models.JobItem;
import com.forx.irrigation.rider.utils.PreferenceUtils;
import com.forx.irrigation.rider.utils.firebase.FirebaseUtils;

import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

import me.itangqi.waveloadingview.WaveLoadingView;
import uk.co.chrisjenx.calligraphy.CalligraphyContextWrapper;

import static com.forx.irrigation.rider.app.Constants.JOB_STATUS_ACTIVE;
import static com.forx.irrigation.rider.app.Constants.JOB_STATUS_COMPLETED;
import static com.forx.irrigation.rider.app.Constants.JOB_STATUS_PAID;
import static com.forx.irrigation.rider.app.Constants.KEY_JOB;
import static com.forx.irrigation.rider.app.Constants.KEY_TIME;
import static com.forx.irrigation.rider.utils.Utils.formatTime;
import static com.forx.irrigation.rider.utils.Utils.generateTimestamp;
import static com.forx.irrigation.rider.utils.Utils.setUpToolbar;
import static com.forx.irrigation.rider.utils.Utils.showLoading;
import static com.forx.irrigation.rider.utils.Utils.showMessage;

@SuppressWarnings({"FieldCanBeLocal", "CanBeFinal", "unused"})
public class Irrigation extends AppCompatActivity implements Observer {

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

    //Boolean
    private Boolean isIrrigating = false;
    private Boolean isPaused = false;
    private Boolean startedTimer = false;

    //Others
    private JobItem job;
    private Timer irrigationTimer = new Timer();
    private TimerTask irrigationTimerTask;
    private LoadingDialog loadingDialog;
    private FirebaseUtils firebase;
    private PreferenceUtils preferences;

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
        preferences = new PreferenceUtils(this);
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
        BleManager bleManager = BleManager.getInstance();
        bleManager.init(getApplication());

        if (bleManager.isSupportBle()) {
            bleManager.enableBluetooth();
            bleManager.enableLog(true)
                    .setReConnectCount(1, 5000)
                    .setSplitWriteNum(20)
                    .setConnectOverTime(10000)
                    .setOperateTimeout(5000);

            //Check whether a device is saved
//            if (preferences.getBluetoothMacAddress() != null) {
            connectToBluetoothDeviceWithMac(bleManager);
//            } else {
//                scanBluetoothDevices(bleManager);
//            }
        } else {
            showMessage(getApplicationContext(), R.string.text_ble_error);
        }

    }

    private void setUpScanRuleConfig(BleManager bleManager) {
        BleScanRuleConfig scanRuleConfig = new BleScanRuleConfig.Builder()
                .setDeviceName(true, "H2GO")
                .setDeviceMac("EF:5C:AA:19:86:A6")
                .setAutoConnect(true)
                .setScanTimeOut(10000)
                .build();
        bleManager.initScanRule(scanRuleConfig);
    }

    private void scanBluetoothDevices(final BleManager bleManager) {
        setUpScanRuleConfig(bleManager);
        bleManager.scan(new BleScanCallback() {
            @Override
            public void onScanStarted(boolean success) {

            }

            @Override
            public void onScanning(BleDevice bleDevice) {

            }

            @Override
            public void onScanFinished(List<BleDevice> scanResultList) {
                if (scanResultList.size() > 0) {
                    bleManager.cancelScan();
                    connectToBluetoothDevice(bleManager, scanResultList.get(0));
                }
            }
        });
    }

    private void connectToBluetoothDevice(final BleManager bleManager, BleDevice bleDevice) {
        bleManager.connect(bleDevice, new BleGattCallback() {
            @Override
            public void onStartConnect() {
                Log.d("YAYA", "Connection started");
            }

            @Override
            public void onConnectFail(BleDevice bleDevice, BleException exception) {
                Log.d("YAYA", "Connection fail: " + exception.toString());
            }

            @Override
            public void onConnectSuccess(BleDevice bleDevice, BluetoothGatt gatt, int status) {
                Log.d("YAYA", "Connection success");
                preferences.setBluetoothMacAddress(bleDevice.getMac());
                writeToDevice(bleManager, bleDevice);
            }

            @Override
            public void onDisConnected(boolean isActiveDisConnected, BleDevice bleDevice, BluetoothGatt gatt, int status) {
                Log.d("YAYA", "Connection disconnected");
            }
        });
    }

    private void connectToBluetoothDeviceWithMac(final BleManager bleManager) {
        bleManager.connect("EF:5C:AA:19:86:A6", new BleGattCallback() {
            @Override
            public void onStartConnect() {
                Log.d("YAYA", "Connection started");
            }

            @Override
            public void onConnectFail(BleDevice bleDevice, BleException exception) {
                Log.d("YAYA", "Connection fail: " + exception.toString());
            }

            @Override
            public void onConnectSuccess(BleDevice bleDevice, BluetoothGatt gatt, int status) {
                Log.d("YAYA", "Connection success");
                writeToDevice(bleManager, bleDevice);
            }

            @Override
            public void onDisConnected(boolean isActiveDisConnected, BleDevice bleDevice, BluetoothGatt gatt, int status) {
                Log.d("YAYA", "Connection disconnected");
            }
        });
    }

    private void writeToDevice(BleManager bleManager, BleDevice bleDevice) {
//        BluetoothGattService bluetoothGattService = new BluetoothGattService();


//        final BluetoothGattCharacteristic characteristic = new BluetoothGattCharacteristic();
//        bleManager.write(
//                bleDevice,
//                characteristic.getService().getUuid().toString(),
//                characteristic.getUuid().toString(),
//                HexUtil.hexStringToBytes("3256"),
//                new BleWriteCallback() {
//                    @Override
//                    public void onWriteSuccess(int current, int total, byte[] justWrite) {
//                        Log.d("YAYA", "Write success");
//                    }
//
//                    @Override
//                    public void onWriteFailure(BleException exception) {
//                        Log.d("YAYA", "Write fail: " + exception.toString());
//                    }
//                });

//        bleManager.read(
//                bleDevice,
//                "0002a29-0000-1000-8000-00805f9b34fb",
//                "0002a29-0000-1000-8000-00805f9b34fb",
//                new BleReadCallback() {
//                    @Override
//                    public void onReadSuccess(byte[] data) {
//                        Log.d("YAYA", "Write success");
//                    }
//
//                    @Override
//                    public void onReadFailure(BleException exception) {
//                        Log.d("YAYA", "Write fail: " + exception.getDescription());
//                    }
//                });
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
        job.setIrrigationStop(generateTimestamp());
        viewIrrigationSummary();
    }

    private void updateJobStatus(int jobStatus) {
        job.setStatus(jobStatus);
        if (job.getStatus() != JOB_STATUS_ACTIVE && job.getStatus() != JOB_STATUS_COMPLETED && job.getStatus() != JOB_STATUS_PAID) {
            job.setIrrigationStart(generateTimestamp());
        }

        firebase.updateJob(jobKey, job);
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

    @Override
    public void disConnected(BleDevice bleDevice) {

    }
}