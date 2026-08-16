package com.smartsoft.ble;

import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.le.BluetoothLeScanner;
import android.bluetooth.le.ScanCallback;
import android.bluetooth.le.ScanFilter;
import android.bluetooth.le.ScanResult;
import android.bluetooth.le.ScanSettings;
import android.content.ComponentName;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.util.SparseArray;
import com.smartsoft.ble.util.DialogUtil;
import com.smartsoft.ble.util.LocationUtils;
import com.smartsoft.ble.util.PermissionHelper;
import com.smartsoft.ble.util.RequestCode;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class Bluetooth {
    private static final String TAG = "Bluetooth";
    private static final String[] deviceIds = {"F000", "F00088A03CA54AE421E0", "650B", "650B88A03CA539DB5BEE", "88A03CA539DB5BEE", "C1EA", "C1EA88A03CA55080C7CF", "0B2D", "0B2D88A0191229110E19", "4458", "44585A4E424C45", "4A4B", "4A4B0001"};
    protected static final char[] hexArray = "0123456789ABCDEF".toCharArray();
    public MainActivity mActivity;
    public long mCppThis;
    private Object mScanCallback;
    private BleService mBleService = null;
    private BluetoothInfo mActiveDevice = null;
    private BluetoothAdapter mBluetoothAdapter = null;
    private List<BluetoothInfo> mDevices = new ArrayList();
    private boolean mPermissionBleAllowed = false;
    private boolean mPermissionLocationAllowed = false;
    private String mPermissionErrorString = "";
    private boolean mConnected = false;
    private boolean mScanning = false;
    private byte devVid = -120;
    private final ServiceConnection mServiceConnection = new ServiceConnection() { // from class: com.smartsoft.ble.Bluetooth.3
        @Override // android.content.ServiceConnection
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
            String unused = Bluetooth.TAG;
            Bluetooth.this.mBleService = ((BleService.LocalBinder) iBinder).getService();
            if (Bluetooth.this.mBleService != null) {
                Bluetooth.this.mBleService.setBluetooth(Bluetooth.this);
            }
            if (!Bluetooth.this.mBleService.initialize()) {
                String unused2 = Bluetooth.TAG;
            } else {
                if (Bluetooth.this.mActiveDevice == null || Bluetooth.this.mBleService.connect(Bluetooth.this.mActiveDevice.device)) {
                    return;
                }
                String unused3 = Bluetooth.TAG;
            }
        }

        @Override // android.content.ServiceConnection
        public void onServiceDisconnected(ComponentName componentName) {
            String unused = Bluetooth.TAG;
            Bluetooth.this.mBleService = null;
        }
    };
    private BluetoothAdapter.LeScanCallback mLeScanCallback = new BluetoothAdapter.LeScanCallback() { // from class: com.smartsoft.ble.Bluetooth.4
        @Override // android.bluetooth.BluetoothAdapter.LeScanCallback
        public void onLeScan(BluetoothDevice bluetoothDevice, int i2, byte[] bArr) {
            JScanRecord fromBytes = JScanRecord.parseFromBytes(bArr);
            BleType bleTypeDeviceType = Bluetooth.this.deviceType(bArr);
            if (bleTypeDeviceType != BleType.Unknown && bleTypeDeviceType != null) {
                Bluetooth.this.addDevice(bluetoothDevice, bArr, bleTypeDeviceType.ordinal(), i2, fromBytes);
                return;
            }
            SparseArray<byte[]> manufacturerSpecificData = fromBytes.getManufacturerSpecificData();
            if (manufacturerSpecificData.size() != 0 && Bluetooth.isValidDevice(Bluetooth.bytesToHex(manufacturerSpecificData.valueAt(0)))) {
                Bluetooth.this.addDevice(bluetoothDevice, bArr, BleType.JDY_Other.ordinal(), i2, fromBytes);
            }
        }
    };

    public Bluetooth(Activity activity, long j2) {
        this.mScanCallback = null;
        MainActivity mainActivity = (MainActivity) activity;
        this.mActivity = mainActivity;
        this.mCppThis = j2;
        if (mainActivity != null) {
            mainActivity.mBluetooth = this;
        }
        if (mainActivity.getPackageManager().hasSystemFeature("android.hardware.bluetooth_le")) {
            this.mScanCallback = new ScanCallback() { // from class: com.smartsoft.ble.Bluetooth.1
                private void addDevice(ScanResult scanResult) {
                    byte[] bytes = scanResult.getScanRecord().getBytes();
                    JScanRecord fromBytes = JScanRecord.parseFromBytes(bytes);
                    if (fromBytes.getDeviceName() == null) {
                        return;
                    }
                    BleType bleTypeDeviceType = Bluetooth.this.deviceType(bytes);
                    if (bleTypeDeviceType != BleType.Unknown && bleTypeDeviceType != null) {
                        Bluetooth.this.addDevice(scanResult.getDevice(), bytes, bleTypeDeviceType.ordinal(), scanResult.getRssi(), fromBytes);
                        return;
                    }
                    SparseArray<byte[]> manufacturerSpecificData = fromBytes.getManufacturerSpecificData();
                    if (manufacturerSpecificData.size() != 0 && Bluetooth.isValidDevice(Bluetooth.bytesToHex(manufacturerSpecificData.valueAt(0)).substring(0, 4))) {
                        Bluetooth.this.addDevice(scanResult.getDevice(), bytes, BleType.JDY_Other.ordinal(), scanResult.getRssi(), fromBytes);
                    }
                }

                @Override // android.bluetooth.le.ScanCallback
                public void onBatchScanResults(List<ScanResult> list) {
                    super.onBatchScanResults(list);
                    Iterator<ScanResult> it = list.iterator();
                    while (it.hasNext()) {
                        addDevice(it.next());
                    }
                }

                @Override // android.bluetooth.le.ScanCallback
                public void onScanFailed(int i2) {
                    super.onScanFailed(i2);
                    String unused = Bluetooth.TAG;
                }

                @Override // android.bluetooth.le.ScanCallback
                public void onScanResult(int i2, ScanResult scanResult) {
                    super.onScanResult(i2, scanResult);
                    addDevice(scanResult);
                }
            };
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void addDevice(BluetoothDevice bluetoothDevice, byte[] bArr, int i2, int i3, JScanRecord jScanRecord) {
        String address = bluetoothDevice.getAddress();
        boolean z2 = false;
        BluetoothInfo bluetoothInfo = null;
        for (BluetoothInfo bluetoothInfo2 : this.mDevices) {
            if (bluetoothInfo2.device.equals(bluetoothDevice)) {
                if (bluetoothInfo2.device.getAddress().equals(address)) {
                    bluetoothInfo2.device = bluetoothDevice;
                    bluetoothInfo2.scanRecord = bArr;
                    bluetoothInfo2.type = i2;
                    String deviceName = jScanRecord.getDeviceName();
                    if (deviceName == null) {
                        deviceName = bluetoothDevice.getName();
                    }
                    if (deviceName != null && !deviceName.equals(bluetoothInfo2.name)) {
                        bluetoothInfo2.name = deviceName;
                        NativeClass.deviceUpdateName(this.mCppThis, address, deviceName);
                    }
                    if (bluetoothInfo2.rssi != i3) {
                        bluetoothInfo2.rssi = i3;
                        NativeClass.deviceUpdateRSSI(this.mCppThis, address, i3);
                    }
                    bluetoothInfo = bluetoothInfo2;
                }
                z2 = true;
            }
        }
        if (!z2) {
            bluetoothInfo = new BluetoothInfo();
            bluetoothInfo.device = bluetoothDevice;
            bluetoothInfo.scanRecord = bArr;
            bluetoothInfo.type = i2;
            bluetoothInfo.rssi = i3;
            String deviceName2 = jScanRecord.getDeviceName();
            bluetoothInfo.name = deviceName2;
            if (deviceName2 == null) {
                bluetoothInfo.name = bluetoothDevice.getName();
            }
            this.mDevices.add(bluetoothInfo);
        }
        if (bluetoothInfo != null) {
            String address2 = bluetoothInfo.device.getAddress();
            NativeClass.deviceAdded(this.mCppThis, bluetoothInfo.name, address2, address2, bluetoothInfo.type, bluetoothInfo.rssi);
        }
    }

    private List<ScanFilter> buildScanFilters() {
        ArrayList arrayList = new ArrayList();
        arrayList.add(new ScanFilter.Builder().build());
        return arrayList;
    }

    private ScanSettings buildScanSettings() {
        ScanSettings.Builder builder = new ScanSettings.Builder();
        builder.setScanMode(2);
        builder.setCallbackType(1);
        return builder.build();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String bytesToHex(byte[] bArr) {
        if (bArr == null) {
            return "<null>";
        }
        char[] cArr = new char[bArr.length * 2];
        for (int i2 = 0; i2 < bArr.length; i2++) {
            byte b2 = bArr[i2];
            int i3 = i2 * 2;
            char[] cArr2 = hexArray;
            cArr[i3] = cArr2[(b2 & 255) >>> 4];
            cArr[i3 + 1] = cArr2[b2 & 15];
        }
        return new String(cArr);
    }

    public static Bluetooth createBluetooth(Activity activity, long j2) {
        return new Bluetooth(activity, j2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public BleType deviceType(byte[] bArr) {
        if (bArr.length != 62) {
            return BleType.Unknown;
        }
        if (bArr[5] != -32 || bArr[6] != -1 || this.devVid != bArr[13]) {
            return BleType.Unknown;
        }
        byte b2 = bArr[14];
        return (b2 == -91 || b2 == -79 || b2 == -78 || b2 == -60 || b2 == -59) ? BleType.JDY_Other : BleType.JDY;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isValidDevice(String str) {
        int i2 = 0;
        while (true) {
            String[] strArr = deviceIds;
            if (i2 >= strArr.length) {
                return false;
            }
            if (strArr[i2].equals(str)) {
                return true;
            }
            i2++;
        }
    }

    private String nameByUuid(String str) {
        BluetoothInfo bluetoothInfoItemByUuid = itemByUuid(str);
        return bluetoothInfoItemByUuid == null ? "" : bluetoothInfoItemByUuid.name;
    }

    private String nameOfBluetoothInfo(BluetoothInfo bluetoothInfo) {
        if (bluetoothInfo == null || bluetoothInfo.device == null) {
            return null;
        }
        for (BluetoothInfo bluetoothInfo2 : this.mDevices) {
            if (bluetoothInfo2.device.getUuids().equals(bluetoothInfo.device.getUuids())) {
                return bluetoothInfo2.name;
            }
        }
        return bluetoothInfo.device.getName();
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code duplicated, block: B:28:0x0057 A[LOOP:2: B:26:0x0053->B:28:0x0057, LOOP_END] */
    /* JADX WARN: Code duplicated, block: B:30:0x0063 A[LOOP:3: B:29:0x0061->B:30:0x0063, LOOP_END] */
    /* JADX WARN: Code duplicated, block: B:35:0x0072 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:40:0x000e A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:44:? A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:46:? A[SYNTHETIC] */
    public static String parseDeviceName(byte[] bArr) {
        byte b2;
        int i2;
        if (bArr == null) {
            return null;
        }
        ByteBuffer byteBufferOrder = ByteBuffer.wrap(bArr).order(ByteOrder.LITTLE_ENDIAN);
        while (byteBufferOrder.remaining() > 2 && (b2 = byteBufferOrder.get()) != 0) {
            byte b3 = byteBufferOrder.get();
            int i3 = (byte) (b2 - 1);
            if (b3 != -1) {
                if (b3 == 20) {
                    while (i3 >= 2) {
                        byteBufferOrder.getShort();
                        i3 = (byte) (i3 - 2);
                    }
                } else if (b3 != 21) {
                    switch (b3) {
                        case RequestCode.LOCATION /* 1 */:
                            byteBufferOrder.get();
                            i2 = i3 - 1;
                            break;
                        case 2:
                        case 3:
                            while (i3 >= 2) {
                                byteBufferOrder.getShort();
                                i3 = (byte) (i3 - 2);
                            }
                            break;
                        case 4:
                        case 5:
                            while (i3 >= 4) {
                                byteBufferOrder.getInt();
                                i3 = (byte) (i3 - 4);
                            }
                            break;
                        case 6:
                        case 7:
                            while (i3 >= 16) {
                                byteBufferOrder.getLong();
                                byteBufferOrder.getLong();
                                i3 = (byte) (i3 - 16);
                            }
                            break;
                        case RequestCode.EXTERNAL /* 8 */:
                        case 9:
                            byte[] bArr2 = new byte[i3];
                            byteBufferOrder.get(bArr2, 0, i3);
                            return new String(bArr2).trim();
                    }
                } else {
                    while (i3 >= 16) {
                        byteBufferOrder.getLong();
                        byteBufferOrder.getLong();
                        i3 = (byte) (i3 - 16);
                    }
                }
                if (i3 > 0) {
                    byteBufferOrder.position(byteBufferOrder.position() + i3);
                }
            } else {
                byteBufferOrder.getShort();
                i2 = i3 - 2;
            }
            i3 = (byte) i2;
            if (i3 > 0) {
                byteBufferOrder.position(byteBufferOrder.position() + i3);
            }
        }
        return null;
    }

    public void clearDevice() {
        BleService bleService = this.mBleService;
        if (bleService != null) {
            bleService.close();
        }
        if (this.mActiveDevice != null) {
            this.mActiveDevice = null;
        }
        this.mDevices.clear();
    }

    public int connectState() {
        BleService bleService = this.mBleService;
        return (bleService == null || this.mActiveDevice == null) ? ConnectState.ConnectStateDisconnected.ordinal() : bleService.connectState();
    }

    public boolean connectTo(String str) {
        stopScan();
        BluetoothInfo bluetoothInfoItemByUuid = itemByUuid(str);
        if (bluetoothInfoItemByUuid == null) {
            return false;
        }
        BluetoothInfo bluetoothInfo = this.mActiveDevice;
        if (bluetoothInfo == bluetoothInfoItemByUuid && this.mConnected) {
            return true;
        }
        if (bluetoothInfo != null) {
            disconnectFrom(bluetoothInfo.device.getAddress());
        }
        this.mActiveDevice = bluetoothInfoItemByUuid;
        BleService bleService = this.mBleService;
        if (bleService == null) {
            return false;
        }
        return bleService.connect(bluetoothInfoItemByUuid.device);
    }

    public String currentUuid() {
        BluetoothInfo bluetoothInfo = this.mActiveDevice;
        return bluetoothInfo == null ? "" : bluetoothInfo.device.getAddress();
    }

    public void dataAvailableFunc(String str, byte[] bArr) {
        if (str == null || bArr == null || bArr.length == 0) {
            return;
        }
        NativeClass.dataReceived(this.mCppThis, str, bArr);
    }

    public void deviceConnected(String str) {
        if (str == null) {
            return;
        }
        this.mConnected = true;
        NativeClass.deviceConnected(this.mCppThis, str, nameByUuid(str));
    }

    public void deviceDisconnected(String str) {
        if (str == null) {
            return;
        }
        this.mConnected = false;
        NativeClass.deviceDisconnected(this.mCppThis, str, nameByUuid(str));
    }

    public int deviceState() {
        BluetoothAdapter bluetoothAdapter = this.mBluetoothAdapter;
        if (bluetoothAdapter == null || !bluetoothAdapter.isEnabled()) {
            return DeviceState.StateUnsupported.ordinal();
        }
        switch (this.mBluetoothAdapter.getState()) {
            case 10:
            case 11:
            case 13:
                return DeviceState.StatePoweredOff.ordinal();
            case 12:
                return DeviceState.StatePoweredOn.ordinal();
            default:
                return DeviceState.StateUnauthorized.ordinal();
        }
    }

    public void disconnectFrom(String str) {
        BleService bleService = this.mBleService;
        if (bleService != null) {
            bleService.close();
        }
        if (this.mActiveDevice != null) {
            this.mActiveDevice = null;
            this.mConnected = false;
        }
    }

    public void doStartLocation() {
        LocationUtils.requestLocation(this.mActivity, this);
        if (PermissionHelper.isLocServiceEnable(this.mActivity)) {
            return;
        }
        try {
            this.mActivity.runOnUiThread(new Runnable() { // from class: com.smartsoft.ble.Bluetooth.2
                @Override // java.lang.Runnable
                public void run() {
                    DialogUtil.showLocServiceDialog(Bluetooth.this.mActivity);
                }
            });
        } catch (Exception e2) {
            e2.printStackTrace();
        }
    }

    public ServiceConnection getServiceConnection() {
        return this.mServiceConnection;
    }

    public boolean isConnected(String str) {
        return itemByUuid(str) != null && this.mConnected && this.mActiveDevice != null && connectState() == ConnectState.ConnectStateConnected.ordinal();
    }

    public boolean isPermissionAllowed() {
        return this.mPermissionBleAllowed && this.mPermissionLocationAllowed;
    }

    public boolean isScanning() {
        if (this.mBluetoothAdapter == null) {
            return false;
        }
        return this.mScanning;
    }

    public BluetoothInfo itemByUuid(String str) {
        if (str != null && str.length() != 0) {
            for (BluetoothInfo bluetoothInfo : this.mDevices) {
                if (bluetoothInfo.device.getAddress().equals(str)) {
                    return bluetoothInfo;
                }
            }
        }
        return null;
    }

    public String notifyCharacteristicUuid() {
        return BleService.UUID_NOTIFY_CHARACTERISTIC;
    }

    public String notifyServerUuid() {
        return BleService.UUID_NOTIFY_SERVER;
    }

    public String permissionErrorString() {
        return this.mPermissionErrorString;
    }

    public String readCharacteristicUuid() {
        return BleService.UUID_READ_CHARACTERISTIC;
    }

    public void recvData(String str, byte[] bArr) {
        if (str != null) {
            NativeClass.dataReceived(this.mCppThis, str, bArr);
        }
    }

    public boolean requestPermission() {
        this.mActivity.requestScanPermission();
        return true;
    }

    public void serviceDiscovered(String str) {
        if (str == null) {
            return;
        }
        this.mBleService.enableBle(0);
        this.mBleService.delay(50);
        this.mBleService.enableBle(1);
        this.mBleService.delay(50);
        this.mBleService.enableBle(2);
        NativeClass.readyToWrite(this.mCppThis, str);
    }

    public void setBluetoothAdapter(BluetoothAdapter bluetoothAdapter) {
        this.mBluetoothAdapter = bluetoothAdapter;
    }

    public void setNotifyCharacteristicUuid(String str) {
        BleService.UUID_NOTIFY_CHARACTERISTIC = str;
    }

    public void setNotifyServerUuid(String str) {
        BleService.UUID_NOTIFY_SERVER = str;
    }

    public void setPermissionState(boolean z2, String str, String str2) {
        if (str2.equals("ble")) {
            this.mPermissionBleAllowed = z2;
        } else if (str2.equals("location")) {
            this.mPermissionLocationAllowed = z2;
        }
        this.mPermissionErrorString = str;
        NativeClass.permissionStateChanged(this.mCppThis, isPermissionAllowed(), str);
    }

    public void setReadCharacteristicUuid(String str) {
        BleService.UUID_READ_CHARACTERISTIC = str;
    }

    public void setWriteCharacteristicUuid(String str) {
        BleService.UUID_WRITE_CHARACTERISTIC = str;
    }

    public void setWriteServeUuid(String str) {
        BleService.UUID_WRITE_SERVER = str;
    }

    public boolean startScan() {
        if (!this.mPermissionBleAllowed && this.mBluetoothAdapter == null) {
            return false;
        }
        if (this.mScanCallback == null) {
            this.mScanning = false;
            return false;
        }
        BluetoothLeScanner bluetoothLeScanner = this.mBluetoothAdapter.getBluetoothLeScanner();
        if (bluetoothLeScanner == null) {
            this.mScanning = false;
            return false;
        }
        bluetoothLeScanner.startScan(buildScanFilters(), buildScanSettings(), (ScanCallback) this.mScanCallback);
        this.mScanning = true;
        return true;
    }

    public void stopScan() {
        BluetoothLeScanner bluetoothLeScanner;
        BluetoothAdapter bluetoothAdapter = this.mBluetoothAdapter;
        if (bluetoothAdapter == null) {
            this.mScanning = false;
        } else {
            if (!this.mScanning || this.mScanCallback == null || (bluetoothLeScanner = bluetoothAdapter.getBluetoothLeScanner()) == null) {
                return;
            }
            bluetoothLeScanner.stopScan((ScanCallback) this.mScanCallback);
            this.mScanning = false;
        }
    }

    public String writeCharacteristicUuid() {
        return BleService.UUID_WRITE_CHARACTERISTIC;
    }

    public int writeData(byte[] bArr) {
        BleService bleService = this.mBleService;
        if (bleService == null) {
            return 0;
        }
        return bleService.writeData(bArr);
    }

    public String writeServeUuid() {
        return BleService.UUID_WRITE_SERVER;
    }
}
