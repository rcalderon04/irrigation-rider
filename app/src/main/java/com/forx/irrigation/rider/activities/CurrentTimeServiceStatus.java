package com.forx.irrigation.rider.activities;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattService;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.view.MenuItem;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.clj.fastble.BleManager;
import com.clj.fastble.callback.BleGattCallback;
import com.clj.fastble.callback.BleScanAndConnectCallback;
import com.clj.fastble.callback.BleWriteCallback;
import com.clj.fastble.data.BleDevice;
import com.clj.fastble.exception.BleException;
import com.clj.fastble.scan.BleScanRuleConfig;
import com.forx.irrigation.rider.R;
import com.forx.irrigation.rider.dialogs.LoadingDialog;
import com.forx.irrigation.rider.utils.PreferenceUtils;

import java.util.List;

import uk.co.chrisjenx.calligraphy.CalligraphyContextWrapper;

import static com.forx.irrigation.rider.utils.Utils.showLoading;
import static com.forx.irrigation.rider.utils.Utils.showMessage;

@SuppressWarnings({"FieldCanBeLocal", "CanBeFinal"})
public class CurrentTimeServiceStatus extends AppCompatActivity {

    public static final String CUSTOM_SERVICE_UUID = "6e400001-b5a3-f393-e0a9-e50e24dcca9e";

    //Characteristic Properties
    public static final int PROPERTY_WRITE = 0;
    public static final int PROPERTY_NOTIFY = 1;

    //BLE
    private BleManager bleManager;
    private BleDevice bleDevice;
    private BluetoothGatt gatt;
    private BluetoothGattService bluetoothGattService;
    private BluetoothGattCharacteristic characteristic;

    //Others
    private LoadingDialog loadingDialog;
    private PreferenceUtils preferences;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.current_time_service_status);

        setUpBluetooth();
        checkBluetoothStatus();
    }

    private void checkBluetoothStatus() {
        Handler handler = new Handler();
        handler.postDelayed(() -> {
            if (bleDevice == null) {
                loadingDialog.dismiss();
                finish();
            }
        }, 10000);
    }

    private void setUpBluetooth() {
        loadingDialog = showLoading(this);
        preferences = new PreferenceUtils(this);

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
                //No-op
            }

            @Override
            public void onStartConnect() {
                //No-op
            }

            @Override
            public void onConnectFail(BleDevice bleDevice, BleException exception) {
                finish();
            }

            @Override
            public void onConnectSuccess(BleDevice bleDeviceItem, BluetoothGatt gatt, int status) {
                showMessage(getApplicationContext(), R.string.text_bluetooth_success);
                bleDevice = bleDeviceItem;
                preferences.setBluetoothMacAddress(bleDevice.getMac());
                selectCharacteristic(PROPERTY_WRITE);
            }

            @Override
            public void onDisConnected(boolean isActiveDisConnected, BleDevice device, BluetoothGatt gatt, int status) {
                loadingDialog.dismiss();
                finish();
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
                //No-op
            }

            @Override
            public void onConnectSuccess(BleDevice bleDeviceItem, BluetoothGatt gatt, int status) {
                showMessage(getApplicationContext(), R.string.text_bluetooth_success);
                bleDevice = bleDeviceItem;
                preferences.setBluetoothMacAddress(bleDevice.getMac());
                selectCharacteristic(PROPERTY_WRITE);
            }

            @Override
            public void onDisConnected(boolean isActiveDisConnected, BleDevice bleDevice, BluetoothGatt gatt, int status) {
                //No-op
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

    public void processCharacteristic(BluetoothGattService service, int characteristicPosition) {
        List<BluetoothGattCharacteristic> characteristics = service.getCharacteristics();
        characteristic = characteristics.get(characteristicPosition);

        switch (characteristicPosition) {
            case PROPERTY_WRITE: {
                writeDeviceTime();
            }
            break;
            case PROPERTY_NOTIFY: {
                //No-op
            }
            break;
        }
    }

    private void writeDeviceTime() {
        if (characteristic != null) {
            bleManager.write(
                    bleDevice,
                    characteristic.getService().getUuid().toString(),
                    characteristic.getUuid().toString(),
                    new byte[]{84},
                    new BleWriteCallback() {

                        @Override
                        public void onWriteSuccess(final int current, final int total, final byte[] justWrite) {
                            Handler handler = new Handler();
                            handler.postDelayed(() -> readDeviceTime(), 2000);
                        }

                        @Override
                        public void onWriteFailure(final BleException exception) {
                            loadingDialog.dismiss();
                            finish();
                        }
                    });
        }
    }

    private void readDeviceTime() {
        if (characteristic != null) {
            bleManager.write(
                    bleDevice,
                    characteristic.getService().getUuid().toString(),
                    characteristic.getUuid().toString(),
                    new byte[]{87},
                    new BleWriteCallback() {

                        @Override
                        public void onWriteSuccess(final int current, final int total, final byte[] justWrite) {
                            loadingDialog.dismiss();
                            finish();
                        }

                        @Override
                        public void onWriteFailure(final BleException exception) {
                            loadingDialog.dismiss();
                            finish();
                        }
                    });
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
}