package com.forx.irrigation.rider.fragments;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattService;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;

import com.clj.fastble.BleManager;
import com.clj.fastble.callback.BleGattCallback;
import com.clj.fastble.callback.BleScanAndConnectCallback;
import com.clj.fastble.data.BleDevice;
import com.clj.fastble.exception.BleException;
import com.clj.fastble.scan.BleScanRuleConfig;
import com.forx.irrigation.rider.R;
import com.forx.irrigation.rider.models.RiderItem;
import com.forx.irrigation.rider.utils.PreferenceUtils;
import com.github.curioustechizen.ago.RelativeTimeTextView;

import static com.forx.irrigation.rider.utils.Utils.getBatteryLevel;
import static com.forx.irrigation.rider.utils.Utils.showMessage;

@SuppressWarnings({"FieldCanBeLocal", "CanBeFinal", "unused"})
public class Status extends Fragment {

    //Views
    private Toolbar toolbar;
    private View rootView;
    private ImageView ivBluetoothConnected, ivBluetoothDisconnected;
    private ImageView ivCurrentTimeServiceConnected, ivCurrentTimeServiceDisconnected;
    private ImageView ivBatteryConnected, ivBatteryDisconnected;
    private TextView tvBluetoothStatus, tvCurrentTimeServiceStatus, tvBatteryStatus;
    private RelativeTimeTextView tvLastRiderOrder;

    //Strings
    private String riderKey;

    //Products
    private RiderItem rider;

    //BLE
    private BleManager bleManager;
    private BleDevice bleDevice;
    private BluetoothGatt gatt;
    private BluetoothGattService bluetoothGattService;
    private BluetoothGattCharacteristic characteristic;

    //Others
    private PreferenceUtils preferences;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        rootView = inflater.inflate(R.layout.status, container, false);

        setUpToolBar();
        setUp();
        checkStatuses();

        return rootView;
    }

    private void setUpToolBar() {
        setHasOptionsMenu(true);
        toolbar = rootView.findViewById(R.id.toolbar);
        toolbar.inflateMenu(R.menu.menu_status);
        processToolBarMenu();
    }

    private void processToolBarMenu() {
        toolbar.getMenu().findItem(R.id.mRecheck).setOnMenuItemClickListener(menuItem -> {
            checkStatuses();
            return false;
        });
    }

    private void setUp() {
        preferences = new PreferenceUtils(getActivity());

        ivBluetoothConnected = rootView.findViewById(R.id.ivBluetoothConnected);
        ivBluetoothDisconnected = rootView.findViewById(R.id.ivBluetoothDisconnected);

        ivCurrentTimeServiceConnected = rootView.findViewById(R.id.ivCurrentTimeServiceConnected);
        ivCurrentTimeServiceDisconnected = rootView.findViewById(R.id.ivCurrentTimeServiceDisconnected);

        ivBatteryConnected = rootView.findViewById(R.id.ivBatteryConnected);
        ivBatteryDisconnected = rootView.findViewById(R.id.ivBatteryDisconnected);

        tvBluetoothStatus = rootView.findViewById(R.id.tvBluetoothStatus);
        tvCurrentTimeServiceStatus = rootView.findViewById(R.id.tvCurrentTimeServiceStatus);
        tvBatteryStatus = rootView.findViewById(R.id.tvBatteryStatus);
    }

    private void checkStatuses() {
        checkBluetoothStatus();
        checkCurrentTimeServiceStatus();
        checkBatteryStatus();
    }

    private void checkBluetoothStatus() {
        bleManager = BleManager.getInstance();
        bleManager.init(getActivity().getApplication());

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
            showMessage(getActivity(), R.string.text_ble_error);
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
        bleManager.scanAndConnect(new BleScanAndConnectCallback() {
            @Override
            public void onScanFinished(BleDevice scanResult) {
                if (scanResult == null) {
                    ivBluetoothConnected.setVisibility(View.GONE);
                    ivBluetoothDisconnected.setVisibility(View.VISIBLE);
                    tvBluetoothStatus.setText(R.string.text_scan_ble_fail);
                    showMessage(getActivity(), R.string.text_no_blutooth_device_message);
                }
            }

            @Override
            public void onStartConnect() {
                //No-op
            }

            @Override
            public void onConnectFail(BleDevice bleDevice, BleException exception) {
                ivBluetoothConnected.setVisibility(View.GONE);
                ivBluetoothDisconnected.setVisibility(View.VISIBLE);
                tvBluetoothStatus.setText(R.string.text_scan_ble_fail);
            }

            @Override
            public void onConnectSuccess(BleDevice bleDeviceItem, BluetoothGatt gatt, int status) {
                showMessage(getActivity(), R.string.text_bluetooth_success);
                bleDevice = bleDeviceItem;
                preferences.setBluetoothMacAddress(bleDevice.getMac());
                ivBluetoothConnected.setVisibility(View.VISIBLE);
                ivBluetoothDisconnected.setVisibility(View.GONE);
                tvBluetoothStatus.setText("Bluetooth connected to " + bleDeviceItem.getName());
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
                ivBluetoothConnected.setVisibility(View.GONE);
                ivBluetoothDisconnected.setVisibility(View.VISIBLE);
                tvBluetoothStatus.setText(R.string.text_scan_ble_fail);
                showMessage(getActivity(), R.string.text_bluetooth_error);
            }

            @Override
            public void onConnectSuccess(BleDevice bleDeviceItem, BluetoothGatt gatt, int status) {
                showMessage(getActivity(), R.string.text_bluetooth_success);
                bleDevice = bleDeviceItem;
                preferences.setBluetoothMacAddress(bleDevice.getMac());
                ivBluetoothConnected.setVisibility(View.VISIBLE);
                ivBluetoothDisconnected.setVisibility(View.GONE);
                tvBluetoothStatus.setText("Bluetooth connected to " + bleDeviceItem.getName());
            }

            @Override
            public void onDisConnected(boolean isActiveDisConnected, BleDevice bleDevice, BluetoothGatt gatt, int status) {
                //No-op
            }
        });
    }

    private void checkCurrentTimeServiceStatus() {
        tvCurrentTimeServiceStatus.setText("To be implemented");
    }

    private void checkBatteryStatus() {
        float batteryLevel = getBatteryLevel(getActivity());

        if (batteryLevel > 20) {
            ivBatteryConnected.setVisibility(View.VISIBLE);
            ivBatteryDisconnected.setVisibility(View.GONE);
        } else {
            ivBatteryDisconnected.setVisibility(View.VISIBLE);
            ivBatteryConnected.setVisibility(View.GONE);
        }

        tvBatteryStatus.setText("Battery level at " + (int) batteryLevel + "%");
    }
}