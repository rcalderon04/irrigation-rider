package com.forx.irrigation.rider.fragments;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattService;
import android.os.Bundle;
import android.os.Handler;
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
import com.clj.fastble.callback.BleNotifyCallback;
import com.clj.fastble.callback.BleReadCallback;
import com.clj.fastble.callback.BleWriteCallback;
import com.clj.fastble.data.BleDevice;
import com.clj.fastble.exception.BleException;
import com.clj.fastble.utils.HexUtil;
import com.forx.irrigation.rider.R;
import com.forx.irrigation.rider.utils.PreferenceUtils;
import com.forx.irrigation.rider.utils.currentTimeService.CurrentTimeService;

import org.joda.time.DateTime;
import org.joda.time.format.DateTimeFormat;
import org.joda.time.format.DateTimeFormatter;

import java.util.Date;
import java.util.List;
import java.util.Set;

import static com.forx.irrigation.rider.app.Constants.BLE_DELAY;
import static com.forx.irrigation.rider.utils.Utils.showMessage;
import static com.forx.irrigation.rider.utils.calculation.ComputeUtils.convertPacketToDecimal;

@SuppressWarnings({"FieldCanBeLocal", "CanBeFinal"})
public class Status extends Fragment {

    //Views
    private Toolbar toolbar;
    private View rootView;
    private ImageView ivBluetoothConnected, ivBluetoothDisconnected;
    private ImageView ivCurrentTimeServiceConnected, ivCurrentTimeServiceDisconnected;
    private ImageView ivBatteryConnected, ivBatteryDisconnected;
    private TextView tvBluetoothStatus, tvCurrentTimeServiceStatus, tvBatteryStatus;

    //Constants
    private static final String BATTERY_SERVICE_UUID = "0000180f-0000-1000-8000-00805f9b34fb";
    private static final String CUSTOM_SERVICE_UUID = "6e400001-b5a3-f393-e0a9-e50e24dcca9e";

    //Lists
    private List<BluetoothGattCharacteristic> customServiceCharacteristics;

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
        connectToDevice(false);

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
        CurrentTimeService.startServer(getActivity());
        checkBluetoothStatus();
    }

    private void checkBluetoothStatus() {
        ivBluetoothConnected.setVisibility(View.GONE);
        ivBluetoothDisconnected.setVisibility(View.GONE);

        ivCurrentTimeServiceConnected.setVisibility(View.GONE);
        ivCurrentTimeServiceDisconnected.setVisibility(View.GONE);

        ivBatteryConnected.setVisibility(View.GONE);
        ivBatteryDisconnected.setVisibility(View.GONE);

        tvBluetoothStatus.setText(R.string.text_checking);
        tvCurrentTimeServiceStatus.setText(R.string.text_checking);
        tvBatteryStatus.setText(R.string.text_checking);

        connectToDevice(true);
    }

    private void connectToDevice(boolean sendCommands) {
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
                findBondedBluetoothDevices();
            } else {
                if (sendCommands) {
                    connectToBluetoothDeviceWithMac(preferences.getBluetoothMacAddress());
                } else {
                    connectToBluetoothDeviceWithMacWithoutCommands(preferences.getBluetoothMacAddress());
                }
            }
        } else {
            showMessage(getActivity(), R.string.text_ble_error);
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
        } else {
            setBluetoothStatus(false);
        }

        if (bluetoothDevice != null) {
            connectToBluetoothDeviceWithMacWithoutCommands(bluetoothDevice.getAddress());
        } else {
            setBluetoothStatus(false);
        }
    }

    private void connectToBluetoothDeviceWithMacWithoutCommands(String macAddress) {
        bleManager.connect(macAddress, new BleGattCallback() {
            @Override
            public void onStartConnect() {
                //No-op
            }

            @Override
            public void onConnectFail(BleDevice bleDevice, BleException exception) {
                setBluetoothStatus(false);
            }

            @Override
            public void onConnectSuccess(BleDevice bleDeviceItem, BluetoothGatt gatt, int status) {
                showMessage(getActivity(), R.string.text_bluetooth_success);
                bleDevice = bleDeviceItem;
                preferences.setBluetoothMacAddress(bleDevice.getMac());
                setBluetoothStatus(true);
            }

            @Override
            public void onDisConnected(boolean isActiveDisConnected, BleDevice bleDevice, BluetoothGatt gatt, int status) {
                setBluetoothStatus(false);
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
                setBluetoothStatus(false);
            }

            @Override
            public void onConnectSuccess(BleDevice bleDeviceItem, BluetoothGatt gatt, int status) {
                showMessage(getActivity(), R.string.text_bluetooth_success);
                bleDevice = bleDeviceItem;
                preferences.setBluetoothMacAddress(bleDevice.getMac());
                setBluetoothStatus(true);
                selectCharacteristic();
            }

            @Override
            public void onDisConnected(boolean isActiveDisConnected, BleDevice bleDevice, BluetoothGatt gatt, int status) {
                setBluetoothStatus(false);
            }
        });
    }

    private void setBluetoothStatus(boolean isConnected) {
        if (isConnected) {
            ivBluetoothConnected.setVisibility(View.VISIBLE);
            ivBluetoothDisconnected.setVisibility(View.GONE);
            tvBluetoothStatus.setText("Bluetooth connected to " + bleDevice.getName());
        } else {
            ivBluetoothConnected.setVisibility(View.GONE);
            ivBluetoothDisconnected.setVisibility(View.VISIBLE);
            tvBluetoothStatus.setText(R.string.text_scan_ble_fail);
            setCurrentTimeStatus(true);
            setBatteryStatus(0);
        }
    }

    private void selectCharacteristic() {
        gatt = bleManager.getBluetoothGatt(bleDevice);
        if (gatt != null) {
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
                syncServerServices(customServiceCharacteristics.get(0));
            }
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

    private void syncServerServices(BluetoothGattCharacteristic characteristic) {
        if (characteristic != null) {
            bleManager.write(
                    bleDevice,
                    characteristic.getService().getUuid().toString(),
                    characteristic.getUuid().toString(),
                    new byte[]{48},
                    new BleWriteCallback() {

                        @Override
                        public void onWriteSuccess(final int current, final int total, final byte[] justWrite) {
                            Handler handler = new Handler();
                            handler.postDelayed(() -> writeDeviceTime(customServiceCharacteristics.get(0)), BLE_DELAY);
                        }

                        @Override
                        public void onWriteFailure(final BleException exception) {
                            selectCharacteristic();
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
                            Handler handler = new Handler();
                            handler.postDelayed(() -> readDeviceTime(customServiceCharacteristics.get(0)), BLE_DELAY);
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

                            DateTimeFormatter dateTimeFormatter = DateTimeFormat.forPattern("MM/dd/yyyy HH:mm:ss");
                            String currentTimeFormatted = dateTimeFormatter.print(currentTime) + " GMT";
                            boolean isBefore = currentTime.isBefore(new DateTime().minusDays(1));

                            if (isBefore) {
                                tvCurrentTimeServiceStatus.setText(String.format("Unavailable: %s", currentTimeFormatted));
                            } else {
                                tvCurrentTimeServiceStatus.setText(String.format("Time: %s", currentTimeFormatted));
                            }

                            setCurrentTimeStatus(isBefore);
                        }
                    });
        }
    }

    private void setCurrentTimeStatus(boolean isBefore) {
        if (bleDevice != null) {
            if (isBefore) {
                ivCurrentTimeServiceConnected.setVisibility(View.GONE);
                ivCurrentTimeServiceDisconnected.setVisibility(View.VISIBLE);
            } else {
                ivCurrentTimeServiceConnected.setVisibility(View.VISIBLE);
                ivCurrentTimeServiceDisconnected.setVisibility(View.GONE);
            }
        } else {
            ivCurrentTimeServiceConnected.setVisibility(View.GONE);
            ivCurrentTimeServiceDisconnected.setVisibility(View.VISIBLE);
            tvCurrentTimeServiceStatus.setText(R.string.text_scan_ble_fail);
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
        if (batteryLevel >= 80) {
            ivBatteryConnected.setVisibility(View.VISIBLE);
            ivBatteryDisconnected.setVisibility(View.GONE);
        } else {
            ivBatteryDisconnected.setVisibility(View.VISIBLE);
            ivBatteryConnected.setVisibility(View.GONE);
        }

        if (bleDevice != null) {
            tvBatteryStatus.setText(String.format("Battery level at %d%%", batteryLevel));
        } else {
            tvBatteryStatus.setText(R.string.text_scan_ble_fail);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        ivBluetoothConnected.setVisibility(View.GONE);
        ivBluetoothDisconnected.setVisibility(View.GONE);

        ivCurrentTimeServiceConnected.setVisibility(View.GONE);
        ivCurrentTimeServiceDisconnected.setVisibility(View.GONE);

        ivBatteryConnected.setVisibility(View.GONE);
        ivBatteryDisconnected.setVisibility(View.GONE);

        tvBluetoothStatus.setText(R.string.text_refresh_to_update);
        tvCurrentTimeServiceStatus.setText(R.string.text_refresh_to_update);
        tvBatteryStatus.setText(R.string.text_refresh_to_update);
    }
}