package com.forx.irrigation.rider.activities;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattService;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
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
import com.clj.fastble.callback.BleWriteCallback;
import com.clj.fastble.data.BleDevice;
import com.clj.fastble.exception.BleException;
import com.clj.fastble.utils.HexUtil;
import com.forx.irrigation.rider.R;
import com.forx.irrigation.rider.models.DataPoint;
import com.forx.irrigation.rider.models.FarmerItem;
import com.forx.irrigation.rider.models.JobItem;
import com.forx.irrigation.rider.models.PriceModelItem;
import com.forx.irrigation.rider.models.RiderItem;
import com.forx.irrigation.rider.models.TransactionItem;
import com.forx.irrigation.rider.utils.PreferenceUtils;
import com.forx.irrigation.rider.utils.calculation.ComputeUtils;
import com.forx.irrigation.rider.utils.firebase.FirebaseUtils;

import org.joda.time.DateTime;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import uk.co.chrisjenx.calligraphy.CalligraphyContextWrapper;

import static com.forx.irrigation.rider.app.Constants.JOB_STATUS_COMPLETED;
import static com.forx.irrigation.rider.app.Constants.KEY_ACTUAL_SERVICE_TIME;
import static com.forx.irrigation.rider.app.Constants.KEY_JOB;
import static com.forx.irrigation.rider.utils.Utils.formatNumber;
import static com.forx.irrigation.rider.utils.Utils.generateTimestamp;
import static com.forx.irrigation.rider.utils.Utils.hideView;
import static com.forx.irrigation.rider.utils.Utils.setUpToolbar;
import static com.forx.irrigation.rider.utils.Utils.showMessage;
import static com.forx.irrigation.rider.utils.Utils.showMessageFromString;
import static com.forx.irrigation.rider.utils.Utils.showView;

@SuppressWarnings({"FieldCanBeLocal", "CanBeFinal", "unused"})
public class Summary extends AppCompatActivity {

    public static final String DEFAULT_MAC_ADDRESS = "EF:5C:AA:19:86:A6";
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
    private int bluetoothCheckInterval = 1000;
    private int numberOfChecks = 0;

    //Doubles
    private double actualServiceTime;

    //Boolean
    private boolean isLoadingTransaction = false;
    private boolean isConnecting = false;

    //BLE
    private BleManager bleManager;
    private BleDevice bleDevice;
    private BluetoothGatt gatt;
    private BluetoothGattService bluetoothGattService;
    private BluetoothGattCharacteristic characteristic;

    //List
    private ArrayList<String> pumpTimeSeries = new ArrayList<>();
    private ArrayList<DataPoint> finalTimeSeries = new ArrayList<>();

    //Others
    private PriceModelItem priceModel;
    private JobItem job;
    private TransactionItem transaction;
    private RiderItem rider;
    private FarmerItem farmer;
    private FirebaseUtils firebase;
    private PreferenceUtils preferences;
    private Handler bluetoothCheckHandler;
    private DateTime lastDataPoint = new DateTime();

    Runnable bluetoothStatusChecker = new Runnable() {
        @Override
        public void run() {
            try {
                if (!bleManager.isConnected(preferences.getBluetoothMacAddress())) {
                    if (!isConnecting) {
                        setUpBluetooth();
                    }

                    if (numberOfChecks > 60) {
                        stopBluetoothCheck();
                        setIrrigationCost();
                    }

                    numberOfChecks++;
                } else {
                    if (!lastDataPoint.isAfter(new DateTime().minusSeconds(10))) {
                        if (!isConnecting) {
                            setUpBluetooth();
                        }
                    }
                }
            } finally {
                bluetoothCheckHandler.postDelayed(bluetoothStatusChecker, bluetoothCheckInterval);
            }
        }
    };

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
            actualServiceTime = b.getDouble(KEY_ACTUAL_SERVICE_TIME);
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
                findBondedBluetoothDevices();
            } else {
                connectToBluetoothDeviceWithMac(preferences.getBluetoothMacAddress());
            }

            startBluetoothCheck();
        } else {
            showMessage(getApplicationContext(), R.string.text_ble_error);
        }
    }

    private void findBondedBluetoothDevices() {
        BluetoothAdapter btAdapter = BluetoothAdapter.getDefaultAdapter();
        BluetoothDevice bluetoothDevice = null;
        if (btAdapter != null) {
            Set<BluetoothDevice> pairedDevices = btAdapter.getBondedDevices();
            if (pairedDevices.size() > 0) {
                for (BluetoothDevice device : pairedDevices) {
                    bluetoothDevice = device;
                }
            }
        }

        if (bluetoothDevice != null) {
            connectToBluetoothDeviceWithMac(bluetoothDevice.getAddress());
        }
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
        gatt = bleManager.getBluetoothGatt(bleDevice);
        for (BluetoothGattService serviceItem : gatt.getServices()) {
            if (serviceItem.getUuid().toString().equals(CUSTOM_SERVICE_UUID)) {
                bluetoothGattService = serviceItem;
            }
        }

        if (bluetoothGattService != null) {
            processCharacteristic(bluetoothGattService, characteristicProperty);
        }
    }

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
                requestTimeseriesFromHardware();
            }
            break;
            case PROPERTY_NOTIFY: {
                notifyDevice();
            }
            break;
        }
    }

    private void requestTimeseriesFromHardware() {
        if (characteristic != null) {
            bleManager.write(
                    bleDevice,
                    characteristic.getService().getUuid().toString(),
                    characteristic.getUuid().toString(),
                    new byte[]{72},
                    new BleWriteCallback() {

                        @Override
                        public void onWriteSuccess(final int current, final int total, final byte[] justWrite) {
                            runOnUiThread(() -> selectCharacteristic(PROPERTY_NOTIFY));
                        }

                        @Override
                        public void onWriteFailure(final BleException exception) {
                            showMessage(getApplicationContext(), R.string.text_bluetooth_error);
                            if (!isConnecting) {
                                setUpBluetooth();
                            }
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
            bleManager.notify(
                    bleDevice,
                    characteristic.getService().getUuid().toString(),
                    characteristic.getUuid().toString(),
                    new BleNotifyCallback() {

                        @Override
                        public void onNotifySuccess() {
                            isLoadingTransaction = true;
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
                            runOnUiThread(() -> {
                                lastDataPoint = new DateTime();
                                float progress = ((float) pumpTimeSeries.size() / 63) * 100;
                                tvDataProgress.setText("Progress: " + (int) progress + "%");

                                if (pumpTimeSeries.size() <= 64) {
                                    pumpTimeSeries.add(HexUtil.formatHexString(data));

                                    if (pumpTimeSeries.size() == 64) {
                                        setIrrigationCost();
                                    }
                                }
                            });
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
        firebase.getJobOnce(jobKey, jobItem -> {
            job = jobItem;

            if (job != null) {
                if (bleDevice != null) {
                    job.setHardwareId(bleDevice.getName());
                }

                if (job.getTransactionKey() == null) {
                    transaction = new TransactionItem(job);
                    firebase.addTransaction(transaction);
                }

                getRider();
                getFarmer();
            }
        });
    }

    private void getRider() {
        firebase.getRider(job.getRiderKey(), riderItem -> rider = riderItem);
    }

    private void getFarmer() {
        firebase.getFarmer(job.getFarmerKey(), farmerItem -> farmer = farmerItem);
    }

    private void setIrrigationCost() {
        if (priceModel != null && job != null && farmer != null) {
            isLoadingTransaction = false;
            hideView(llLoading);
            showView(llSummary);

            totalCost = new ComputeUtils(priceModel, transaction, farmer, pumpTimeSeries, actualServiceTime).calculateIrrigationCost();
            finalTimeSeries = transaction.getHardwareTimeSeries();
            firebase.updateTransaction(transaction.getKey(), transaction);
            tvTotalCost.setText(formatNumber(totalCost));
            stopBluetoothCheck();
        } else {
            showMessage(getApplicationContext(), R.string.text_error_price_model);
        }
    }

    private void processJob() {
        if (transaction != null) {
            String negotiatedPriceString = etNegotiatedPrice.getText().toString().trim();
            if (negotiatedPriceString.length() > 0) {
                int negotiatedPrice = Integer.parseInt(negotiatedPriceString);
                if (negotiatedPrice >= totalCost * 0.85) {
                    setJobCompleted();
                    updateRiderData();
                    updateFarmerData();
                    finish();
                } else {
                    showMessageFromString(getApplicationContext(), getString(R.string.text_error_negotiated_price_amount) + " " + formatNumber((float) (totalCost * 0.85)));
                }
            } else {
                showMessage(getApplicationContext(), R.string.text_error_negotiated_price);
            }
        } else {
            showMessage(getApplicationContext(), R.string.text_generic_form_error);
        }
    }

    private void setJobCompleted() {
        job.setTotalPrice(totalCost);
        job.setAdditionalServicesPrice(0);
        job.setStatus(JOB_STATUS_COMPLETED);

        transaction.setTotalPrice(totalCost);
        transaction.setAdditionalServicesPrice(0);
        transaction.setStatus(JOB_STATUS_COMPLETED);

        String negotiatedPriceString = etNegotiatedPrice.getText().toString().trim();
        if (negotiatedPriceString.length() > 0) {
            int negotiatedPrice = Integer.parseInt(negotiatedPriceString);
            job.setAgreedUponPrice(negotiatedPrice);
            transaction.setAgreedUponPrice(negotiatedPrice);
        }

        transaction.setHardwareTimeSeries(finalTimeSeries);
        firebase.updateJob(job.getKey(), job);
        firebase.updateTransaction(transaction.getKey(), transaction);
    }

    private void updateRiderData() {
        double amountOwed = job.getAgreedUponPrice() - job.getCostBranch();
        job.setMoneyOwedToRider((int) amountOwed);
        transaction.setMoneyOwedToRider((int) amountOwed);

        double totalAmountOwed = rider.getAmountOwed() + amountOwed;
        rider.setAmountOwed((int) totalAmountOwed);

        int numberOfJobsCompleted = rider.getJobsCompleted() + 1;
        rider.setJobsCompleted(numberOfJobsCompleted);

        transaction.setHardwareTimeSeries(finalTimeSeries);
        firebase.updateTransaction(transaction.getKey(), transaction);
        firebase.updateRider(job.getRiderKey(), rider);
    }

    private void updateFarmerData() {
        farmer.setLastService(generateTimestamp());
        firebase.updateFarmer(farmer.getKey(), farmer);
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
            bleManager.stopNotify(
                    bleDevice,
                    characteristic.getService().getUuid().toString(),
                    characteristic.getUuid().toString());
        }

        if (bleDevice != null) {
            bleManager.clearCharacterCallback(bleDevice);
        }
    }

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(CalligraphyContextWrapper.wrap(newBase));
    }

    @Override
    public void onBackPressed() {
        if (isLoadingTransaction) {
            //No-op
        } else {
            super.onBackPressed();
        }
    }
}