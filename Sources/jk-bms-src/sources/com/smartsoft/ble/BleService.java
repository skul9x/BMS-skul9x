package com.smartsoft.ble;

import android.app.Service;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;
import android.bluetooth.BluetoothGattService;
import android.bluetooth.BluetoothManager;
import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;
import java.lang.reflect.Method;
import java.util.List;
import java.util.UUID;

/* JADX INFO: loaded from: classes.dex */
public class BleService extends Service {
    public static int MTU_MAX_VALUE = 188;
    private static final String TAG = "BleService";
    public static String UUID_DESCRIPTOR = "00002902-0000-1000-8000-00805f9b34fb";
    public static String UUID_NOTIFY_CHARACTERISTIC = "0000ffe1-0000-1000-8000-00805f9b34fb";
    public static String UUID_NOTIFY_SERVER = "0000ffe0-0000-1000-8000-00805f9b34fb";
    public static String UUID_READ_CHARACTERISTIC = "0000ffe3-0000-1000-8000-00805f9b34fb";
    public static String UUID_WRITE_CHARACTERISTIC = "0000ffe2-0000-1000-8000-00805f9b34fb";
    public static String UUID_WRITE_SERVER = "0000ffe1-0000-1000-8000-00805f9b34fb";
    private BluetoothGattCharacteristic mCharacteristicNotify;
    private BluetoothGattCharacteristic mCharacteristicWrite;
    private BluetoothGattCharacteristic mCharacteristicWriteFunc;
    private Bluetooth mBluetooth = null;
    private BluetoothManager mBluetoothManager = null;
    private BluetoothAdapter mBluetoothAdapter = null;
    private BluetoothGatt mBluetoothGatt = null;
    private int maxPkgCount = 20;
    public boolean mRequestMtuFlag = false;
    public boolean mMtuChanged = false;
    private final BluetoothGattCallback mGattCallback = new BluetoothGattCallback() { // from class: com.smartsoft.ble.BleService.1
        @Override // android.bluetooth.BluetoothGattCallback
        public void onCharacteristicChanged(BluetoothGatt bluetoothGatt, BluetoothGattCharacteristic bluetoothGattCharacteristic) {
            String string = bluetoothGattCharacteristic.getUuid().toString();
            if (BleService.UUID_NOTIFY_CHARACTERISTIC.equals(string)) {
                BleService.this.mBluetooth.recvData(bluetoothGatt.getDevice().getAddress(), bluetoothGattCharacteristic.getValue());
            } else if (BleService.UUID_WRITE_CHARACTERISTIC.equals(string)) {
                BleService.this.mBluetooth.dataAvailableFunc(bluetoothGatt.getDevice().getAddress(), bluetoothGattCharacteristic.getValue());
            }
        }

        @Override // android.bluetooth.BluetoothGattCallback
        public void onCharacteristicRead(BluetoothGatt bluetoothGatt, BluetoothGattCharacteristic bluetoothGattCharacteristic, int i2) {
            String string = bluetoothGattCharacteristic.getUuid().toString();
            if (i2 != 0) {
                return;
            }
            if (BleService.UUID_NOTIFY_CHARACTERISTIC.equals(string)) {
                BleService.this.mBluetooth.recvData(bluetoothGatt.getDevice().getAddress(), bluetoothGattCharacteristic.getValue());
            } else if (BleService.UUID_WRITE_CHARACTERISTIC.equals(string)) {
                BleService.this.mBluetooth.dataAvailableFunc(bluetoothGatt.getDevice().getAddress(), bluetoothGattCharacteristic.getValue());
            }
        }

        @Override // android.bluetooth.BluetoothGattCallback
        public void onConnectionStateChange(BluetoothGatt bluetoothGatt, int i2, int i3) {
            if (i3 != 2) {
                if (i3 == 0) {
                    BleService.this.mMtuChanged = false;
                    String unused = BleService.TAG;
                    BleService.this.mBluetooth.deviceDisconnected(bluetoothGatt.getDevice().getAddress());
                    BleService.this.refreshDeviceCache(bluetoothGatt);
                    bluetoothGatt.close();
                    BleService.this.mBluetoothGatt = null;
                    return;
                }
                return;
            }
            String unused2 = BleService.TAG;
            BleService bleService = BleService.this;
            int i4 = BleService.MTU_MAX_VALUE;
            if (i4 <= 23 || i4 >= 512) {
                if (bleService.mBluetoothGatt != null && !BleService.this.mBluetoothGatt.discoverServices()) {
                    String unused3 = BleService.TAG;
                }
            } else if (!bleService.mMtuChanged) {
                bleService.mRequestMtuFlag = true;
                bluetoothGatt.requestMtu(i4);
            }
            BleService.this.mBluetooth.deviceConnected(bluetoothGatt.getDevice().getAddress());
        }

        @Override // android.bluetooth.BluetoothGattCallback
        public void onMtuChanged(BluetoothGatt bluetoothGatt, int i2, int i3) {
            super.onMtuChanged(bluetoothGatt, i2, i3);
            BleService bleService = BleService.this;
            bleService.mMtuChanged = true;
            bleService.maxPkgCount = i2 - 3;
            if (i3 == 0 && BleService.this.mRequestMtuFlag && BleService.MTU_MAX_VALUE == i2) {
                String unused = BleService.TAG;
            } else {
                String unused2 = BleService.TAG;
            }
            if (BleService.this.mBluetoothGatt == null || BleService.this.mBluetoothGatt.discoverServices()) {
                return;
            }
            String unused3 = BleService.TAG;
        }

        @Override // android.bluetooth.BluetoothGattCallback
        public void onServicesDiscovered(BluetoothGatt bluetoothGatt, int i2) {
            if (i2 != 0) {
                String unused = BleService.TAG;
                return;
            }
            BluetoothGattService service = bluetoothGatt.getService(UUID.fromString(BleService.UUID_NOTIFY_SERVER));
            if (service == null) {
                String unused2 = BleService.TAG;
                return;
            }
            List<BluetoothGattCharacteristic> characteristics = service.getCharacteristics();
            for (int i3 = 0; i3 < characteristics.size(); i3++) {
                BluetoothGattCharacteristic bluetoothGattCharacteristic = characteristics.get(i3);
                String string = bluetoothGattCharacteristic.getUuid().toString();
                int properties = bluetoothGattCharacteristic.getProperties();
                if (string.equals(BleService.UUID_WRITE_CHARACTERISTIC)) {
                    bluetoothGattCharacteristic.setWriteType(1);
                    BleService.this.mCharacteristicWriteFunc = bluetoothGattCharacteristic;
                } else if (string.equals(BleService.UUID_NOTIFY_CHARACTERISTIC)) {
                    if ((properties & 16) == 16) {
                        BleService.this.mCharacteristicNotify = bluetoothGattCharacteristic;
                    }
                    if ((properties & 8) == 8 || (properties & 4) == 4) {
                        bluetoothGattCharacteristic.setWriteType(1);
                        BleService.this.mCharacteristicWrite = bluetoothGattCharacteristic;
                    }
                }
            }
            super.onServicesDiscovered(bluetoothGatt, i2);
            BleService.this.mBluetooth.serviceDiscovered(bluetoothGatt.getDevice().getAddress());
        }
    };
    private final IBinder mBinder = new LocalBinder();

    public class LocalBinder extends Binder {
        public LocalBinder() {
        }

        public BleService getService() {
            return BleService.this;
        }
    }

    public static String bytesToHexString(byte[] bArr) {
        StringBuilder sb = new StringBuilder("");
        if (bArr == null || bArr.length <= 0) {
            return null;
        }
        for (int i2 = 0; i2 < bArr.length; i2++) {
            String upperCase = Integer.toHexString(bArr[i2] & 255).toUpperCase();
            if (upperCase.length() < 2) {
                sb.append(0);
            }
            sb.append(upperCase);
            if (i2 < bArr.length - 1) {
                sb.append(' ');
            }
        }
        return sb.toString();
    }

    public void close() {
        BluetoothGatt bluetoothGatt = this.mBluetoothGatt;
        if (bluetoothGatt != null) {
            bluetoothGatt.disconnect();
            this.mBluetoothGatt = null;
            delay(50);
        }
    }

    public boolean connect(BluetoothDevice bluetoothDevice) {
        if (bluetoothDevice == null || this.mBluetoothAdapter == null) {
            return false;
        }
        close();
        this.mBluetoothGatt = bluetoothDevice.connectGatt(this, false, this.mGattCallback);
        return true;
    }

    public int connectState() {
        BluetoothGatt bluetoothGatt = this.mBluetoothGatt;
        if (bluetoothGatt == null) {
            return ConnectState.ConnectStateDisconnected.ordinal();
        }
        BluetoothDevice device = bluetoothGatt.getDevice();
        if (device == null) {
            return ConnectState.ConnectStateDisconnected.ordinal();
        }
        int connectionState = this.mBluetoothManager.getConnectionState(device, 7);
        if (connectionState == 1) {
            return ConnectState.ConnectStateConnecting.ordinal();
        }
        if (connectionState != 2) {
            return connectionState != 3 ? ConnectState.ConnectStateDisconnected.ordinal() : ConnectState.ConnectStateDisconnecting.ordinal();
        }
        return ConnectState.ConnectStateConnected.ordinal();
    }

    public void delay(int i2) {
        try {
            Thread.currentThread();
            Thread.sleep(i2);
        } catch (InterruptedException e2) {
            e2.printStackTrace();
        }
    }

    public void enableBle(int i2) {
        BluetoothGattCharacteristic bluetoothGattCharacteristic;
        BluetoothGatt bluetoothGatt = this.mBluetoothGatt;
        if (bluetoothGatt == null) {
            return;
        }
        try {
            if (i2 == 0) {
                bluetoothGattCharacteristic = this.mCharacteristicNotify;
            } else if (i2 != 1) {
                bluetoothGattCharacteristic = i2 != 2 ? null : this.mCharacteristicWriteFunc;
            } else {
                bluetoothGattCharacteristic = this.mCharacteristicWrite;
            }
            if (bluetoothGattCharacteristic == null) {
                return;
            }
            bluetoothGatt.setCharacteristicNotification(bluetoothGattCharacteristic, true);
            BluetoothGattDescriptor descriptor = bluetoothGattCharacteristic.getDescriptor(UUID.fromString(UUID_DESCRIPTOR));
            if (descriptor == null) {
                return;
            }
            descriptor.setValue(new byte[]{1, 0});
            this.mBluetoothGatt.writeDescriptor(descriptor);
            delay(50);
        } catch (NumberFormatException e2) {
            e2.printStackTrace();
        }
    }

    public boolean initialize() {
        if (this.mBluetoothAdapter == null && this.mBluetoothManager == null) {
            BluetoothManager bluetoothManager = (BluetoothManager) getSystemService("bluetooth");
            this.mBluetoothManager = bluetoothManager;
            if (bluetoothManager == null) {
                return false;
            }
            BluetoothAdapter adapter = bluetoothManager.getAdapter();
            this.mBluetoothAdapter = adapter;
            if (adapter == null) {
                return false;
            }
        }
        return true;
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return this.mBinder;
    }

    @Override // android.app.Service
    public boolean onUnbind(Intent intent) {
        close();
        return super.onUnbind(intent);
    }

    public boolean refreshDeviceCache(BluetoothGatt bluetoothGatt) {
        if (bluetoothGatt == null) {
            return false;
        }
        try {
            Method method = bluetoothGatt.getClass().getMethod("refresh", null);
            if (method != null) {
                return ((Boolean) method.invoke(bluetoothGatt, null)).booleanValue();
            }
            return false;
        } catch (Exception unused) {
            return false;
        }
    }

    public void setBluetooth(Bluetooth bluetooth) {
        this.mBluetooth = bluetooth;
    }

    public int writeData(byte[] bArr) {
        int i2;
        if (this.mBluetoothGatt == null || this.mCharacteristicWrite == null) {
            return 0;
        }
        int i3 = this.maxPkgCount;
        int length = bArr.length;
        int i4 = length / i3;
        int i5 = length % i3;
        byte[] bArr2 = new byte[i3];
        if (i4 > 0) {
            i2 = 0;
            for (int i6 = 0; i6 < i4; i6++) {
                System.arraycopy(bArr, i2, bArr2, 0, i3);
                this.mCharacteristicWrite.setValue(bArr2);
                this.mBluetoothGatt.writeCharacteristic(this.mCharacteristicWrite);
                delay(20);
                i2 += i3;
            }
        } else {
            i2 = 0;
        }
        if (i5 <= 0) {
            return i2;
        }
        byte[] bArr3 = new byte[i5];
        System.arraycopy(bArr, i2, bArr3, 0, i5);
        this.mCharacteristicWrite.setValue(bArr3);
        this.mBluetoothGatt.writeCharacteristic(this.mCharacteristicWrite);
        delay(20);
        return i2 + i5;
    }

    public void writeFunc(byte[] bArr) {
        BluetoothGattCharacteristic bluetoothGattCharacteristic;
        if (this.mBluetoothGatt == null || (bluetoothGattCharacteristic = this.mCharacteristicWriteFunc) == null) {
            return;
        }
        bluetoothGattCharacteristic.setValue(bArr);
        this.mBluetoothGatt.writeCharacteristic(this.mCharacteristicWriteFunc);
        delay(20);
    }
}
