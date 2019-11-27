package com.forx.irrigation.rider.activities;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattService;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.clj.fastble.BleManager;
import com.clj.fastble.callback.BleGattCallback;
import com.clj.fastble.callback.BleNotifyCallback;
import com.clj.fastble.callback.BleScanAndConnectCallback;
import com.clj.fastble.callback.BleWriteCallback;
import com.clj.fastble.data.BleDevice;
import com.clj.fastble.exception.BleException;
import com.clj.fastble.scan.BleScanRuleConfig;
import com.clj.fastble.utils.HexUtil;
import com.forx.irrigation.rider.R;
import com.forx.irrigation.rider.models.JobItem;
import com.forx.irrigation.rider.models.PriceModelItem;
import com.forx.irrigation.rider.models.RiderItem;
import com.forx.irrigation.rider.utils.PreferenceUtils;
import com.forx.irrigation.rider.utils.firebase.FirebaseUtils;

import org.joda.time.DateTime;
import org.joda.time.DateTimeZone;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;

import uk.co.chrisjenx.calligraphy.CalligraphyContextWrapper;

import static com.forx.irrigation.rider.app.Constants.JOB_STATUS_COMPLETED;
import static com.forx.irrigation.rider.app.Constants.KEY_JOB;
import static com.forx.irrigation.rider.utils.Utils.formatNumber;
import static com.forx.irrigation.rider.utils.Utils.hideView;
import static com.forx.irrigation.rider.utils.Utils.setUpToolbar;
import static com.forx.irrigation.rider.utils.Utils.showMessage;
import static com.forx.irrigation.rider.utils.Utils.showMessageFromString;
import static com.forx.irrigation.rider.utils.Utils.showView;
import static com.forx.irrigation.rider.utils.calculation.ComputeUtils.calculateIrrigationCost;
import static com.forx.irrigation.rider.utils.calculation.ComputeUtils.convertPacketToDecimal;
import static com.forx.irrigation.rider.utils.calculation.ComputeUtils.reverseArray;

@SuppressWarnings({"FieldCanBeLocal", "CanBeFinal"})
public class Summary extends AppCompatActivity {

    public static final String CUSTOM_SERVICE_UUID = "6e400001-b5a3-f393-e0a9-e50e24dcca9e";

    //Characteristic Properties
    public static final int PROPERTY_WRITE = 0;
    public static final int PROPERTY_NOTIFY = 1;

    //Views
    private LinearLayout llLoading, llSummary;
    private TextView tvDataProgress, tvTotalCost;
    private EditText etNegotiatedPrice;
    private Button bFinish;

    //Strings
    private String jobKey;

    //Integers
    private int totalCost;
    private int bluetoothCheckInterval = 3000;
    private int numberOfChecks = 0;

    //Boolean
    private boolean isConnecting = false;

    //BLE
    private BleManager bleManager;
    private BleDevice bleDevice;
    private BluetoothGatt gatt;
    private BluetoothGattService bluetoothGattService;
    private BluetoothGattCharacteristic characteristic;

    //List
    private ArrayList<String> pumpTimeSeries = new ArrayList<>();

    //Others
    private PriceModelItem priceModel;
    private JobItem job;
    private RiderItem rider;
    private FirebaseUtils firebase;
    private PreferenceUtils preferences;
    private Handler bluetoothCheckHandler;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.summary);

        setUpToolbar(this);
        getBundle();
        setUp();
        getPriceModel();
    }

    private void getBundle() {
        Bundle b = getIntent().getExtras();
        if (b != null) {
            jobKey = b.getString(KEY_JOB);
        }
    }

    private void setUp() {
        firebase = new FirebaseUtils();
        preferences = new PreferenceUtils(this);

        llLoading = findViewById(R.id.llLoading);
        llSummary = findViewById(R.id.llSummary);
        tvDataProgress = findViewById(R.id.tvDataProgress);

        tvTotalCost = findViewById(R.id.tvTotalCost);
        etNegotiatedPrice = findViewById(R.id.etNegotiatedPrice);

        bFinish = findViewById(R.id.bFinish);
        bFinish.setOnClickListener(view -> processJob());
    }

    private void setUpBluetooth() {
        isConnecting = true;
        pumpTimeSeries.clear();
        tvDataProgress.setText(getString(R.string.text_default_progress));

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

            startBluetoothCheck();
        } else {
            showMessage(getApplicationContext(), R.string.text_ble_error);
        }

    }

    private void setUpScanRuleConfig() {
        BleScanRuleConfig scanRuleConfig = new BleScanRuleConfig.Builder()
                .setDeviceName(true, "H2")
                .setAutoConnect(true)
                .setScanTimeOut(10000)
                .build();
        bleManager.initScanRule(scanRuleConfig);
    }

    private void scanBluetoothDevices() {
        bleManager.scanAndConnect(new BleScanAndConnectCallback() {
            @Override
            public void onScanFinished(BleDevice scanResult) {
                isConnecting = false;
                if (scanResult == null) {
                    setIrrigationCost();
                }
            }

            @Override
            public void onStartConnect() {
                //No-op
            }

            @Override
            public void onConnectFail(BleDevice bleDevice, BleException exception) {
                isConnecting = false;
            }

            @Override
            public void onConnectSuccess(BleDevice bleDeviceItem, BluetoothGatt gatt, int status) {
                isConnecting = false;
                showMessage(getApplicationContext(), R.string.text_bluetooth_success);
                bleDevice = bleDeviceItem;
                preferences.setBluetoothMacAddress(bleDevice.getMac());
                selectCharacteristic(PROPERTY_WRITE);
            }

            @Override
            public void onDisConnected(boolean isActiveDisConnected, BleDevice device, BluetoothGatt gatt, int status) {
                isConnecting = false;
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
                isConnecting = false;
                setIrrigationCost();
            }

            @Override
            public void onConnectSuccess(BleDevice bleDeviceItem, BluetoothGatt gatt, int status) {
                isConnecting = false;
                showMessage(getApplicationContext(), R.string.text_bluetooth_success);
                bleDevice = bleDeviceItem;

                if (job != null && bleDevice != null) {
                    job.setHardwareId(bleDevice.getName());
                }

                preferences.setBluetoothMacAddress(bleDevice.getMac());
                selectCharacteristic(PROPERTY_WRITE);
            }

            @Override
            public void onDisConnected(boolean isActiveDisConnected, BleDevice bleDevice, BluetoothGatt gatt, int status) {
                isConnecting = false;
            }
        });
    }

    public void selectCharacteristic(int characteristicProperty) {
//        gatt = BleManager.getInstance().getBluetoothGatt(bleDevice);
        gatt = bleDevice.getDevice().connectGatt(this, true, bleGattCallback);

        for (BluetoothGattService serviceItem : gatt.getServices()) {
            if (serviceItem.getUuid().toString().equals(CUSTOM_SERVICE_UUID)) {
                bluetoothGattService = serviceItem;
            }
        }

        if (bluetoothGattService != null) {
            processCharacteristic(bluetoothGattService, characteristicProperty);
        }
    }

    Runnable bluetoothStatusChecker = new Runnable() {
        @Override
        public void run() {
            try {
                if (!bleManager.isConnected(preferences.getBluetoothMacAddress())) {
                    if (!isConnecting) {
                        setUpBluetooth();
                    }

                    if (numberOfChecks > 20) {
                        stopBluetoothCheck();
                        setIrrigationCost();
                    }

                    numberOfChecks++;
                }
            } finally {
                bluetoothCheckHandler.postDelayed(bluetoothStatusChecker, bluetoothCheckInterval);
            }
        }
    };

    void startBluetoothCheck() {
        if (bluetoothCheckHandler == null) {
            numberOfChecks = 0;
            bluetoothCheckHandler = new Handler();
        }
        bluetoothStatusChecker.run();
    }

    void stopBluetoothCheck() {
        if (bluetoothCheckHandler != null && bluetoothStatusChecker != null) {
            bluetoothCheckHandler.removeCallbacks(bluetoothStatusChecker);
        }
    }

    public void processCharacteristic(BluetoothGattService service, int characteristicPosition) {
        List<BluetoothGattCharacteristic> characteristics = service.getCharacteristics();
        characteristic = characteristics.get(characteristicPosition);

        switch (characteristicPosition) {
            case PROPERTY_WRITE: {
                requestTimeSeriesFromHardware();
            }
            break;
            case PROPERTY_NOTIFY: {
                notifyDevice();
            }
            break;
        }
    }

    private final BluetoothGattCallback bleGattCallback = new BluetoothGattCallback() {

        @Override
        public void onCharacteristicRead(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
            super.onCharacteristicRead(gatt, characteristic, status);
            Log.d("onCharacteristicRead", HexUtil.formatHexString(characteristic.getValue(), true));
        }

        @Override
        public void onCharacteristicWrite(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
            if (status != BluetoothGatt.GATT_SUCCESS) {
                Log.d("onCharacteristicWrite", "Failed write, retrying");
                gatt.writeCharacteristic(characteristic);
            }
            Log.d("onCharacteristicYAYA", HexUtil.formatHexString(characteristic.getValue(), true));
            super.onCharacteristicWrite(gatt, characteristic, status);
        }

        @Override
        public void onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
            super.onCharacteristicChanged(gatt, characteristic);
            Log.d("onCharacteristicChanged", HexUtil.formatHexString(characteristic.getValue(), true));
//            broadcastUpdate(ACTION_DATA_AVAILABLE, characteristic);
        }

    };

    private void requestTimeSeriesFromHardware() {
//        let date = Date()
        DateTime currentDate = new DateTime(DateTimeZone.UTC);


        ByteBuffer buf = ByteBuffer.allocate(8);

// Depending on the device you may need to include the following line
        buf.order(ByteOrder.LITTLE_ENDIAN);

//        [2019 11 13 23 40 55 3 231 3]

        buf.putShort((short) 2019);
        buf.put((byte) 11); // (# days in month)
        buf.put((byte) 13);  // (number of users)
        buf.put((byte) 23);  // (number of users)
        buf.put((byte) 40);  // (number of users)
        buf.put((byte) 55);  // (number of users)
        buf.put((byte) 3);  // (number of users)

        byte[] byteArray = buf.array();

        if (characteristic != null) {
            BleManager.getInstance().write(
                    bleDevice,
                    characteristic.getService().getUuid().toString(),
                    characteristic.getUuid().toString(),
                    new byte[]{84},
                    new BleWriteCallback() {

                        @Override
                        public void onWriteSuccess(final int current, final int total, final byte[] justWrite) {
//                            runOnUiThread(() -> selectCharacteristic(PROPERTY_NOTIFY));
                            Log.d("YAYA", "Sucessfully request to send time");

                            characteristic.setValue(byteArray);
                            gatt.writeCharacteristic(characteristic);

//                            mBluetoothLeService.writeCharacteristic(characteristic_write);

//                            BleManager.getInstance().write(
//                                    bleDevice,
//                                    characteristic.getService().getUuid().toString(),
//                                    characteristic.getUuid().toString(),
//                                    byteArray,
//                                    new BleWriteCallback() {
//
//                                        @Override
//                                        public void onWriteSuccess(final int current, final int total, final byte[] justWrite) {
//                                            Log.d("YAYA", "Sucessfully write time");
//
                                            BleManager.getInstance().write(
                                                    bleDevice,
                                                    characteristic.getService().getUuid().toString(),
                                                    characteristic.getUuid().toString(),
                                                    new byte[]{87},
                                                    new BleWriteCallback() {

                                                        @Override
                                                        public void onWriteSuccess(final int current, final int total, final byte[] justWrite) {
                                                            runOnUiThread(() -> selectCharacteristic(PROPERTY_NOTIFY));
                                                        }

                                                        @Override
                                                        public void onWriteFailure(final BleException exception) {
                                                            showMessage(getApplicationContext(), R.string.text_bluetooth_error);
                                                            setIrrigationCost();
                                                        }
                                                    });
//                                        }
//
//                                        @Override
//                                        public void onWriteFailure(final BleException exception) {
//                                            showMessage(getApplicationContext(), R.string.text_bluetooth_error);
//                                            setIrrigationCost();
//                                        }
//                                    });
                        }

                        @Override
                        public void onWriteFailure(final BleException exception) {
                            showMessage(getApplicationContext(), R.string.text_bluetooth_error);
                            setIrrigationCost();
                        }
                    });
        }
    }

    private void notifyDevice() {
        pumpTimeSeries.clear();
        Handler handler = new Handler();
        handler.postDelayed(() -> {
            if (pumpTimeSeries.size() == 0) {
                selectCharacteristic(PROPERTY_WRITE);
            }
        }, 10000);

        if (characteristic != null) {
            BleManager.getInstance().notify(
                    bleDevice,
                    characteristic.getService().getUuid().toString(),
                    characteristic.getUuid().toString(),
                    new BleNotifyCallback() {

                        @Override
                        public void onNotifySuccess() {
                            showView(llLoading);
                            hideView(llSummary);
                        }

                        @Override
                        public void onNotifyFailure(final BleException exception) {
                            showMessage(getApplicationContext(), R.string.text_bluetooth_error);
                            setIrrigationCost();
                        }

                        @Override
                        public void onCharacteristicChanged(byte[] data) {
                            Log.d("YAYA", "Date: " + new DateTime(convertPacketToDecimal(reverseArray(HexUtil.formatHexString(data, true).split(" ")))));

//                            runOnUiThread(() -> {
//                                float progress = ((float) pumpTimeSeries.size() / 63) * 100;
//                                tvDataProgress.setText("Progress: " + (int) progress + "%");
//
//                                if (pumpTimeSeries.size() <= 64) {
//                                    pumpTimeSeries.add(HexUtil.formatHexString(data, true));
//
//                                    if (pumpTimeSeries.size() == 64) {
//                                        setIrrigationCost();
//                                    }
//                                }
//                            });
                        }
                    });
        }
    }

    private void getPriceModel() {
        firebase.getPriceModel(priceModelItem -> {
            priceModel = priceModelItem;
            setUpBluetooth();
            getJob();
        });
    }


    private void getJob() {
        firebase.getJob(jobKey, jobItem -> {
            job = jobItem;

            if (job != null && bleDevice != null) {
                job.setHardwareId(bleDevice.getName());
            }

            getRider();
        });
    }

    private void getRider() {
        firebase.getRider(job.getRiderKey(), riderItem -> {
            rider = riderItem;
        });
    }

    private void setIrrigationCost() {
        if (priceModel != null) {
            hideView(llLoading);
            showView(llSummary);
            totalCost = calculateIrrigationCost(priceModel, job, pumpTimeSeries);
            firebase.updateJob(jobKey, job);
            tvTotalCost.setText(formatNumber(totalCost));
            stopBluetoothCheck();
        } else {
            showMessage(getApplicationContext(), R.string.text_error_price_model);
        }
    }

    private void processJob() {
        String negotiatedPriceString = etNegotiatedPrice.getText().toString().trim();
        if (negotiatedPriceString.length() > 0) {
            int negotiatedPrice = Integer.parseInt(negotiatedPriceString);
            if (negotiatedPrice >= totalCost * 0.85) {
                setJobCompleted();
                updateRiderData();
                finish();
            } else {
                showMessageFromString(getApplicationContext(), getString(R.string.text_error_negotiated_price_amount) + " " + formatNumber((float) (totalCost * 0.85)));
            }
        } else {
            showMessage(getApplicationContext(), R.string.text_error_negotiated_price);
        }
    }

    private void setJobCompleted() {
        job.setTotalPrice(totalCost);
        job.setAdditionalServicesPrice(0);
        job.setStatus(JOB_STATUS_COMPLETED);

        String negotiatedPriceString = etNegotiatedPrice.getText().toString().trim();
        if (negotiatedPriceString.length() > 0) {
            int negotiatedPrice = Integer.parseInt(negotiatedPriceString);
            job.setAgreedUponPrice(negotiatedPrice);
        }

        firebase.updateJob(jobKey, job);
    }

    private void updateRiderData() {
        float amountOwed = job.getAgreedUponPrice() - job.getCostBranch();
        job.setMoneyOwedToRider((int) amountOwed);

        float totalAmountOwed = rider.getAmountOwed() + amountOwed;
        rider.setAmountOwed((int) totalAmountOwed);

        int numberOfJobsCompleted = rider.getJobsCompleted() + 1;
        rider.setJobsCompleted(numberOfJobsCompleted);

        firebase.updateJob(jobKey, job);
        firebase.updateRider(job.getRiderKey(), rider);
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
        stopBluetoothCheck();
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