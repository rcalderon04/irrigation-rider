package com.forx.irrigation.rider.fragments;

import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattService;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;

import com.clj.fastble.BleManager;
import com.clj.fastble.callback.BleGattCallback;
import com.clj.fastble.callback.BleNotifyCallback;
import com.clj.fastble.callback.BleReadCallback;
import com.clj.fastble.callback.BleScanAndConnectCallback;
import com.clj.fastble.callback.BleWriteCallback;
import com.clj.fastble.data.BleDevice;
import com.clj.fastble.exception.BleException;
import com.clj.fastble.scan.BleScanRuleConfig;
import com.clj.fastble.utils.HexUtil;
import com.forx.irrigation.rider.R;
import com.forx.irrigation.rider.activities.CurrentTimeServiceStatus;
import com.forx.irrigation.rider.models.RiderItem;
import com.forx.irrigation.rider.utils.PreferenceUtils;
import com.forx.irrigation.rider.utils.currentTimeService.CurrentTimeService;
import com.github.curioustechizen.ago.RelativeTimeTextView;

import org.joda.time.DateTime;

import java.util.Date;
import java.util.List;

import static com.forx.irrigation.rider.utils.Utils.showMessage;
import static com.forx.irrigation.rider.utils.calculation.ComputeUtils.convertPacketToDecimal;

@SuppressWarnings({"FieldCanBeLocal", "CanBeFinal", "unused"})
public class Status extends Fragment {

    //Views
    private Toolbar toolbar;
    private View rootView;
    private ImageView ivBluetoothConnected, ivBluetoothDisconnected;
    private ImageView ivCurrentTimeServiceConnected, ivCurrentTimeServiceDisconnected;
    private ImageView ivBatteryConnected, ivBatteryDisconnected;
    private TextView tvBluetoothStatus, tvCurrentTimeServiceStatus, tvBatteryStatus;
    private FrameLayout flCheckCurrentTimeService;
    private RelativeTimeTextView tvLastRiderOrder;

    //Constants
    private static final String BATTERY_SERVICE_UUID = "0000180f-0000-1000-8000-00805f9b34fb";
    private static final String CUSTOM_SERVICE_UUID = "6e400001-b5a3-f393-e0a9-e50e24dcca9e";

    //Lists
    private List<BluetoothGattCharacteristic> customServiceCharacteristics;

    //Strings
    private String riderKey;

    //Products
    private RiderItem rider;

    //BLE
    private BleManager bleManager;
    private BleDevice bleDevice;
    private BluetoothGatt gatt;
    private BluetoothGattService batteryService, customService;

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

        flCheckCurrentTimeService = rootView.findViewById(R.id.flCheckCurrentTimeService);
        flCheckCurrentTimeService.setOnClickListener(view -> startActivity(new Intent(getActivity(), CurrentTimeServiceStatus.class)));
    }

    private void checkStatuses() {
        CurrentTimeService.startServer(getActivity());
        checkBluetoothStatus();
    }

    private void checkBluetoothStatus() {
        ivBluetoothConnected.setVisibility(View.GONE);
        ivBluetoothDisconnected.setVisibility(View.GONE);
        tvBluetoothStatus.setText(R.string.text_checking);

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
                selectCharacteristic();
            }

            @Override
            public void onDisConnected(boolean isActiveDisConnected, BleDevice bleDevice, BluetoothGatt gatt, int status) {
                //No-op
            }
        });
    }

    private void selectCharacteristic() {
        gatt = bleManager.getBluetoothGatt(bleDevice);
        for (BluetoothGattService serviceItem : gatt.getServices()) {
            if (serviceItem.getUuid().toString().equals(BATTERY_SERVICE_UUID)) {
                batteryService = serviceItem;
            }

            if (serviceItem.getUuid().toString().equals(CUSTOM_SERVICE_UUID)) {
                customService = serviceItem;
            }
        }

        if (batteryService != null) {
            List<BluetoothGattCharacteristic> characteristics = batteryService.getCharacteristics();
            requestForBatteryStatus(characteristics.get(0));
        }

        if (customService != null) {
            customServiceCharacteristics = customService.getCharacteristics();
            writeDeviceTime(customServiceCharacteristics.get(0));
            readDeviceTime(customServiceCharacteristics.get(0));
        }
    }

    private void requestForBatteryStatus(BluetoothGattCharacteristic characteristic) {
        if (characteristic != null) {
            bleManager.read(bleDevice, characteristic.getService().getUuid().toString(), characteristic.getUuid().toString(), new BleReadCallback() {
                @Override
                public void onReadSuccess(byte[] data) {
                    setBatteryStatus(Integer.parseInt(HexUtil.formatHexString(data), 16));
                }

                @Override
                public void onReadFailure(BleException exception) {
                    //No-op
                }
            });
        }
    }

    private void writeDeviceTime(BluetoothGattCharacteristic characteristic) {
        if (characteristic != null) {
            bleManager.write(
                    bleDevice,
                    characteristic.getService().getUuid().toString(),
                    characteristic.getUuid().toString(),
                    new byte[]{84},
                    new BleWriteCallback() {

                        @Override
                        public void onWriteSuccess(final int current, final int total, final byte[] justWrite) {
                            //No-op
                        }

                        @Override
                        public void onWriteFailure(final BleException exception) {
                            //No-op
                        }
                    });
        }
    }

    private void readDeviceTime(BluetoothGattCharacteristic characteristic) {
        if (characteristic != null) {
            bleManager.write(
                    bleDevice,
                    characteristic.getService().getUuid().toString(),
                    characteristic.getUuid().toString(),
                    new byte[]{87},
                    new BleWriteCallback() {

                        @Override
                        public void onWriteSuccess(final int current, final int total, final byte[] justWrite) {
                            notifyDevice();
                        }

                        @Override
                        public void onWriteFailure(final BleException exception) {
                            selectCharacteristic();
                        }
                    });
        }
    }

    private void notifyDevice() {
        BluetoothGattCharacteristic characteristic = customServiceCharacteristics.get(1);
        if (characteristic != null) {
            bleManager.notify(
                    bleDevice,
                    characteristic.getService().getUuid().toString(),
                    characteristic.getUuid().toString(),
                    new BleNotifyCallback() {

                        @Override
                        public void onNotifySuccess() {
                            //No-op
                        }

                        @Override
                        public void onNotifyFailure(final BleException exception) {
                            //No-op
                        }

                        @Override
                        public void onCharacteristicChanged(byte[] data) {
                            long epochTime = convertPacketToDecimal(reverseArray(HexUtil.formatHexString(data, true).split(" ")));
                            Date time = new Date(epochTime * 1000);
                            DateTime currentTime = new DateTime(time);

                            if (currentTime.isBefore(new DateTime().minusDays(1))) {
                                ivCurrentTimeServiceConnected.setVisibility(View.GONE);
                                ivCurrentTimeServiceDisconnected.setVisibility(View.VISIBLE);
                                tvCurrentTimeServiceStatus.setText(String.format("Unavailable: %s", currentTime.toString()));
                            } else {
                                ivCurrentTimeServiceConnected.setVisibility(View.VISIBLE);
                                ivCurrentTimeServiceDisconnected.setVisibility(View.GONE);
                                tvCurrentTimeServiceStatus.setText(String.format("Time: %s", currentTime.toString()));
                            }
                        }
                    });
        }
    }

    //This will do the conversion from Little Endian to Big Endian by reversing the point values
    private static String[] reverseArray(String[] copyOfRange) {
        for (int i = 0; i < copyOfRange.length / 2; i++) {
            String temp = copyOfRange[i];
            copyOfRange[i] = copyOfRange[copyOfRange.length - i - 1];
            copyOfRange[copyOfRange.length - i - 1] = temp;
        }

        return copyOfRange;
    }

    private void setBatteryStatus(int batteryLevel) {
        if (batteryLevel > 20) {
            ivBatteryConnected.setVisibility(View.VISIBLE);
            ivBatteryDisconnected.setVisibility(View.GONE);
        } else {
            ivBatteryDisconnected.setVisibility(View.VISIBLE);
            ivBatteryConnected.setVisibility(View.GONE);
        }

        tvBatteryStatus.setText(String.format("Battery level at %d%%", batteryLevel));
    }
}