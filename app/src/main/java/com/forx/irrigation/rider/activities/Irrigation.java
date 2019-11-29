package com.forx.irrigation.rider.activities;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattService;
import android.content.Context;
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
import com.clj.fastble.callback.BleScanAndConnectCallback;
import com.clj.fastble.callback.BleWriteCallback;
import com.clj.fastble.data.BleDevice;
import com.clj.fastble.exception.BleException;
import com.clj.fastble.scan.BleScanRuleConfig;
import com.forx.irrigation.rider.R;
import com.forx.irrigation.rider.dialogs.LoadingDialog;
import com.forx.irrigation.rider.models.JobItem;
import com.forx.irrigation.rider.utils.PreferenceUtils;
import com.forx.irrigation.rider.utils.firebase.FirebaseUtils;

import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

import me.itangqi.waveloadingview.WaveLoadingView;
import uk.co.chrisjenx.calligraphy.CalligraphyContextWrapper;

import static com.forx.irrigation.rider.app.Constants.DEFAULT_FARM_IMAGE;
import static com.forx.irrigation.rider.app.Constants.JOB_STATUS_ACTIVE;
import static com.forx.irrigation.rider.app.Constants.JOB_STATUS_CALCULATION;
import static com.forx.irrigation.rider.app.Constants.KEY_JOB;
import static com.forx.irrigation.rider.app.Constants.KEY_TIME;
import static com.forx.irrigation.rider.utils.Utils.formatTime;
import static com.forx.irrigation.rider.utils.Utils.generateTimestamp;
import static com.forx.irrigation.rider.utils.Utils.setUpToolbar;
import static com.forx.irrigation.rider.utils.Utils.showLoading;
import static com.forx.irrigation.rider.utils.Utils.showMessage;

@SuppressWarnings({"FieldCanBeLocal", "CanBeFinal", "unused"})
public class Irrigation extends AppCompatActivity {

    public static final String CUSTOM_SERVICE_UUID = "6e400001-b5a3-f393-e0a9-e50e24dcca9e";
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
    private int secondsElapsed = 0;

    //Double
    private double recommendedIrrigationTime;

    //Boolean
    private Boolean isIrrigating = false;
    private Boolean isPaused = false;
    private Boolean startedTimer = false;

    //BLE
    private BleManager bleManager;
    private BleDevice bleDevice;
    private BluetoothGatt gatt;
    private BluetoothGattService bluetoothGattService;
    private BluetoothGattCharacteristic characteristic;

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
            recommendedIrrigationTime = b.getDouble(KEY_TIME);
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

        bStartIrrigation.setOnClickListener(view -> {
            if (isIrrigating && !isPaused) {
                pauseIrrigation();
            } else {
                startIrrigation();
            }
        });

        bStopIrrigation.setOnClickListener(view -> showStopIrrigationDialog());

        setUpBluetooth();
    }

    private void getJob() {
        firebase.getJob(jobKey, jobItem -> {
            job = jobItem;
            if (job != null) {
                loadingDialog.dismiss();
            }
        });
    }

    private void showStopIrrigationDialog() {
        pauseIrrigation();
        new AlertDialog.Builder(Irrigation.this)
                .setTitle(getString(R.string.text_finish_irrigation_title))
                .setMessage(getString(R.string.text_finish_irrigation_message))
                .setPositiveButton(android.R.string.yes, (dialog, which) -> stopIrrigation())
                .setNegativeButton(android.R.string.cancel, (dialogInterface, i) -> {
                    startIrrigation();
                    dialogInterface.dismiss();
                })
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

    private void setUpBluetooth() {
        bleManager = BleManager.getInstance();
        bleManager.init(getApplication());

        if (bleManager.isSupportBle()) {
            bleManager.enableBluetooth();
            bleManager.enableLog(true)
                    .setReConnectCount(1, 5000)
                    .setSplitWriteNum(20)
                    .setConnectOverTime(10000)
                    .setOperateTimeout(5000);

            // Check whether a device is saved
            if (preferences.getBluetoothMacAddress() == null) {
                setUpScanRuleConfig();
                scanBluetoothDevices();
            } else {
                connectToBluetoothDeviceWithMac(preferences.getBluetoothMacAddress());
            }
        } else {
            showMessage(getApplicationContext(), R.string.text_ble_error);
        }

    }

    private void setUpScanRuleConfig() {
        BleScanRuleConfig scanRuleConfig = new BleScanRuleConfig.Builder()
                .setDeviceName(true, "HG")
                .setAutoConnect(true)
                .setScanTimeOut(10000)
                .build();
        bleManager.initScanRule(scanRuleConfig);
    }

    private void scanBluetoothDevices() {
        loadingDialog.show();
        bleManager.scanAndConnect(new BleScanAndConnectCallback() {
            @Override
            public void onScanFinished(BleDevice scanResult) {
                if (job != null) {
                    loadingDialog.dismiss();
                }

                if (scanResult == null) {
                    showMessage(getApplicationContext(), R.string.text_no_blutooth_device_message);
                }
            }

            @Override
            public void onStartConnect() {
                //No-op
            }

            @Override
            public void onConnectFail(BleDevice bleDevice, BleException exception) {
                //No-op
            }

            @Override
            public void onConnectSuccess(BleDevice bleDeviceItem, BluetoothGatt gatt, int status) {
                if (job != null) {
                    loadingDialog.dismiss();
                }
                showMessage(getApplicationContext(), R.string.text_bluetooth_success);
                bleDevice = bleDeviceItem;
                preferences.setBluetoothMacAddress(bleDevice.getMac());

                selectCharacteristic();
            }

            @Override
            public void onDisConnected(boolean isActiveDisConnected, BleDevice device, BluetoothGatt gatt, int status) {
                //No-op
            }

            @Override
            public void onScanStarted(boolean success) {
                //No-op
            }

            @Override
            public void onScanning(BleDevice bleDevice) {
                //No-op
            }
        });
    }

    private void connectToBluetoothDeviceWithMac(String macAddress) {
        bleManager.connect(macAddress, new BleGattCallback() {
            @Override
            public void onStartConnect() {
                //No-op
            }

            @Override
            public void onConnectFail(BleDevice bleDevice, BleException exception) {
                showMessage(getApplicationContext(), R.string.text_bluetooth_error);
            }

            @Override
            public void onConnectSuccess(BleDevice bleDeviceItem, BluetoothGatt gatt, int status) {
                if (job != null) {
                    loadingDialog.dismiss();
                }
                showMessage(getApplicationContext(), R.string.text_bluetooth_success);
                bleDevice = bleDeviceItem;
                preferences.setBluetoothMacAddress(bleDevice.getMac());

                selectCharacteristic();
            }

            @Override
            public void onDisConnected(boolean isActiveDisConnected, BleDevice bleDevice, BluetoothGatt gatt, int status) {
                //No-op
            }
        });
    }

    public void selectCharacteristic() {
        gatt = BleManager.getInstance().getBluetoothGatt(bleDevice);
        for (BluetoothGattService serviceItem : gatt.getServices()) {
            if (serviceItem.getUuid().toString().equals(CUSTOM_SERVICE_UUID)) {
                bluetoothGattService = serviceItem;
            }
        }

        if (bluetoothGattService != null) {
            processCharacteristic(bluetoothGattService);
        }
    }

    public void processCharacteristic(BluetoothGattService service) {
        List<BluetoothGattCharacteristic> characteristics = service.getCharacteristics();
        characteristic = characteristics.get(0);
    }

    private void writeToDevice() {
        if (characteristic != null) {
            BleManager.getInstance().write(
                    bleDevice,
                    characteristic.getService().getUuid().toString(),
                    characteristic.getUuid().toString(),
                    new byte[]{50},
                    new BleWriteCallback() {

                        @Override
                        public void onWriteSuccess(final int current, final int total, final byte[] justWrite) {
                            //No-op
                        }

                        @Override
                        public void onWriteFailure(final BleException exception) {
                            showMessage(getApplicationContext(), R.string.text_bluetooth_error);
                        }
                    });
        }
    }

    private TimerTask createTimerTask() {
        return new TimerTask() {
            @Override
            public void run() {
                if (!isPaused) {
                    startedTimer = true;
                    secondsElapsed += 1;
                    runOnUiThread(() -> {
                        double recommendedServiceTimeSeconds = recommendedIrrigationTime * 60;
                        double percentageElapsed = ((float) secondsElapsed / recommendedServiceTimeSeconds) * 100;
                        mWaveLoadingView.setProgressValue((int) percentageElapsed);
                        tvIrrigationTime.setText(formatTime(secondsElapsed));

                        Log.d("YAYA", secondsElapsed + " vs " + recommendedServiceTimeSeconds);

                        if (secondsElapsed >= recommendedServiceTimeSeconds) {
                            tvIrrigationTime.setTextColor(getResources().getColor(R.color.colorWhite));
                        } else {
                            tvIrrigationTime.setTextColor(getResources().getColor(R.color.colorPrimaryText));
                        }
                    });
                }
            }
        };
    }

    private void startIrrigation() {
        if (!isPaused) {
            updateJobStatus();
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
        writeToDevice();
        isIrrigating = false;
        bStartIrrigation.setVisibility(View.INVISIBLE);
        bStopIrrigation.setVisibility(View.INVISIBLE);
        irrigationTimer.cancel();

        if (job != null) {
            job.setFinalTimerValue(secondsElapsed);
            job.setIrrigationStop(generateTimestamp());
            job.setStatus(JOB_STATUS_CALCULATION);
            firebase.updateJob(jobKey, job);
        }

        viewIrrigationSummary();
    }

    private void updateJobStatus() {
        if (job != null) {
            job.setStatus(JOB_STATUS_ACTIVE);
            job.setIrrigationDate(generateTimestamp());
            job.setIrrigationStart(generateTimestamp());
            job.setFarmPhotograph(DEFAULT_FARM_IMAGE);
            firebase.updateJob(jobKey, job);
        }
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
    public void onBackPressed() {
        super.onBackPressed();
        processBackPress();
    }

    private void processBackPress() {
        if (isIrrigating || isPaused) {
            new AlertDialog.Builder(Irrigation.this)
                    .setTitle(getString(R.string.text_cancel_irrigation_prompt))
                    .setMessage(getString(R.string.text_cancel_irrigation_message))
                    .setPositiveButton(android.R.string.yes, (dialog, which) -> finish())
                    .setNegativeButton(android.R.string.no, (dialogInterface, i) -> {
                        dialogInterface.dismiss();
                    })
                    .setIcon(android.R.drawable.ic_dialog_alert)
                    .show();
        } else {
            finish();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (characteristic != null) {
            BleManager.getInstance().stopNotify(
                    bleDevice,
                    characteristic.getService().getUuid().toString(),
                    characteristic.getUuid().toString());
        }

        if (bleDevice != null) {
            BleManager.getInstance().clearCharacterCallback(bleDevice);
        }
    }

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(CalligraphyContextWrapper.wrap(newBase));
    }
}