package com.smartsoft.ble;

import android.os.ParcelUuid;
import android.util.ArrayMap;
import android.util.SparseArray;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public final class JScanRecord {
    private static final int DATA_TYPE_FLAGS = 1;
    private static final int DATA_TYPE_LOCAL_NAME_COMPLETE = 9;
    private static final int DATA_TYPE_LOCAL_NAME_SHORT = 8;
    private static final int DATA_TYPE_MANUFACTURER_SPECIFIC_DATA = 255;
    private static final int DATA_TYPE_SERVICE_DATA_128_BIT = 33;
    private static final int DATA_TYPE_SERVICE_DATA_16_BIT = 22;
    private static final int DATA_TYPE_SERVICE_DATA_32_BIT = 32;
    private static final int DATA_TYPE_SERVICE_SOLICITATION_UUIDS_128_BIT = 21;
    private static final int DATA_TYPE_SERVICE_SOLICITATION_UUIDS_16_BIT = 20;
    private static final int DATA_TYPE_SERVICE_SOLICITATION_UUIDS_32_BIT = 31;
    private static final int DATA_TYPE_SERVICE_UUIDS_128_BIT_COMPLETE = 7;
    private static final int DATA_TYPE_SERVICE_UUIDS_128_BIT_PARTIAL = 6;
    private static final int DATA_TYPE_SERVICE_UUIDS_16_BIT_COMPLETE = 3;
    private static final int DATA_TYPE_SERVICE_UUIDS_16_BIT_PARTIAL = 2;
    private static final int DATA_TYPE_SERVICE_UUIDS_32_BIT_COMPLETE = 5;
    private static final int DATA_TYPE_SERVICE_UUIDS_32_BIT_PARTIAL = 4;
    private static final int DATA_TYPE_TX_POWER_LEVEL = 10;
    private static final String TAG = "JScanRecord";
    private final int mAdvertiseFlags;
    private final byte[] mBytes;
    private final String mDeviceName;
    private final SparseArray<byte[]> mManufacturerSpecificData;
    private final Map<ParcelUuid, byte[]> mServiceData;
    private final List<ParcelUuid> mServiceSolicitationUuids;
    private final List<ParcelUuid> mServiceUuids;
    private final int mTxPowerLevel;

    private JScanRecord(List<ParcelUuid> list, List<ParcelUuid> list2, SparseArray<byte[]> sparseArray, Map<ParcelUuid, byte[]> map, int i2, int i3, String str, byte[] bArr) {
        this.mServiceSolicitationUuids = list2;
        this.mServiceUuids = list;
        this.mManufacturerSpecificData = sparseArray;
        this.mServiceData = map;
        this.mDeviceName = str;
        this.mAdvertiseFlags = i2;
        this.mTxPowerLevel = i3;
        this.mBytes = bArr;
    }

    private static byte[] extractBytes(byte[] bArr, int i2, int i3) {
        byte[] bArr2 = new byte[i3];
        System.arraycopy(bArr, i2, bArr2, 0, i3);
        return bArr2;
    }

    /* JADX WARN: Code duplicated, block: B:39:0x00aa  */
    public static JScanRecord parseFromBytes(byte[] bArr) {
        if (bArr == null) {
            return null;
        }
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        SparseArray sparseArray = new SparseArray();
        ArrayMap arrayMap = new ArrayMap();
        int i2 = 0;
        int i3 = -1;
        byte b2 = -2147483648;
        String str = null;
        while (i2 < bArr.length) {
            try {
                int i4 = i2 + 1;
                int i5 = bArr[i2] & DATA_TYPE_MANUFACTURER_SPECIFIC_DATA;
                if (i5 == 0) {
                    if (arrayList.isEmpty()) {
                        arrayList = null;
                    }
                    return new JScanRecord(arrayList, arrayList2, sparseArray, arrayMap, i3, b2, str, bArr);
                }
                int i6 = i5 - 1;
                int i7 = i2 + 2;
                int i8 = bArr[i4] & DATA_TYPE_MANUFACTURER_SPECIFIC_DATA;
                if (i8 != DATA_TYPE_MANUFACTURER_SPECIFIC_DATA) {
                    int i9 = 16;
                    switch (i8) {
                        case 1:
                            i3 = bArr[i7] & 255;
                            break;
                        case 2:
                        case DATA_TYPE_SERVICE_UUIDS_16_BIT_COMPLETE /* 3 */:
                            parseServiceUuid(bArr, i7, i6, 2, arrayList);
                            break;
                        case 4:
                        case DATA_TYPE_SERVICE_UUIDS_32_BIT_COMPLETE /* 5 */:
                            parseServiceUuid(bArr, i7, i6, 4, arrayList);
                            break;
                        case DATA_TYPE_SERVICE_UUIDS_128_BIT_PARTIAL /* 6 */:
                        case DATA_TYPE_SERVICE_UUIDS_128_BIT_COMPLETE /* 7 */:
                            parseServiceUuid(bArr, i7, i6, 16, arrayList);
                            break;
                        case 8:
                        case DATA_TYPE_LOCAL_NAME_COMPLETE /* 9 */:
                            str = new String(extractBytes(bArr, i7, i6));
                            break;
                        case DATA_TYPE_TX_POWER_LEVEL /* 10 */:
                            b2 = bArr[i7];
                            break;
                        default:
                            switch (i8) {
                                case 20:
                                    parseServiceSolicitationUuid(bArr, i7, i6, 2, arrayList2);
                                    continue;
                                case DATA_TYPE_SERVICE_SOLICITATION_UUIDS_128_BIT /* 21 */:
                                    parseServiceSolicitationUuid(bArr, i7, i6, 16, arrayList2);
                                    continue;
                                case DATA_TYPE_SERVICE_DATA_16_BIT /* 22 */:
                                    break;
                                default:
                                    switch (i8) {
                                        case DATA_TYPE_SERVICE_SOLICITATION_UUIDS_32_BIT /* 31 */:
                                            parseServiceSolicitationUuid(bArr, i7, i6, 4, arrayList2);
                                            break;
                                        case DATA_TYPE_SERVICE_DATA_32_BIT /* 32 */:
                                        case DATA_TYPE_SERVICE_DATA_128_BIT /* 33 */:
                                            break;
                                        default:
                                            continue;
                                    }
                                    break;
                            }
                            if (i8 == DATA_TYPE_SERVICE_DATA_32_BIT) {
                                i9 = 4;
                            } else if (i8 != DATA_TYPE_SERVICE_DATA_128_BIT) {
                                i9 = 2;
                            }
                            arrayMap.put(JBluetoothUuid.parseUuidFrom(extractBytes(bArr, i7, i9)), extractBytes(bArr, i7 + i9, i6 - i9));
                            break;
                    }
                } else {
                    sparseArray.put(((bArr[i2 + DATA_TYPE_SERVICE_UUIDS_16_BIT_COMPLETE] & DATA_TYPE_MANUFACTURER_SPECIFIC_DATA) << 8) + (bArr[i7] & DATA_TYPE_MANUFACTURER_SPECIFIC_DATA), extractBytes(bArr, i7, i6));
                }
                i2 = i7 + i6;
            } catch (Exception unused) {
                Arrays.toString(bArr);
                return new JScanRecord(null, null, null, null, -1, Integer.MIN_VALUE, null, bArr);
            }
        }
        if (arrayList.isEmpty()) {
            arrayList = null;
        }
        return new JScanRecord(arrayList, arrayList2, sparseArray, arrayMap, i3, b2, str, bArr);
    }

    private static int parseServiceSolicitationUuid(byte[] bArr, int i2, int i3, int i4, List<ParcelUuid> list) {
        while (i3 > 0) {
            list.add(JBluetoothUuid.parseUuidFrom(extractBytes(bArr, i2, i4)));
            i3 -= i4;
            i2 += i4;
        }
        return i2;
    }

    private static int parseServiceUuid(byte[] bArr, int i2, int i3, int i4, List<ParcelUuid> list) {
        while (i3 > 0) {
            list.add(JBluetoothUuid.parseUuidFrom(extractBytes(bArr, i2, i4)));
            i3 -= i4;
            i2 += i4;
        }
        return i2;
    }

    public int getAdvertiseFlags() {
        return this.mAdvertiseFlags;
    }

    public byte[] getBytes() {
        return this.mBytes;
    }

    public String getDeviceName() {
        return this.mDeviceName;
    }

    public SparseArray<byte[]> getManufacturerSpecificData() {
        return this.mManufacturerSpecificData;
    }

    public Map<ParcelUuid, byte[]> getServiceData() {
        return this.mServiceData;
    }

    public List<ParcelUuid> getServiceSolicitationUuids() {
        return this.mServiceSolicitationUuids;
    }

    public List<ParcelUuid> getServiceUuids() {
        return this.mServiceUuids;
    }

    public int getTxPowerLevel() {
        return this.mTxPowerLevel;
    }

    public String toString() {
        return "ScanRecord [mAdvertiseFlags=" + this.mAdvertiseFlags + ", mServiceUuids=" + this.mServiceUuids + ", mServiceSolicitationUuids=" + this.mServiceSolicitationUuids + ", mManufacturerSpecificData=" + JBluetoothLeUtils.toString(this.mManufacturerSpecificData) + ", mServiceData=" + JBluetoothLeUtils.toString(this.mServiceData) + ", mTxPowerLevel=" + this.mTxPowerLevel + ", mDeviceName=" + this.mDeviceName + "]";
    }

    public byte[] getManufacturerSpecificData(int i2) {
        SparseArray<byte[]> sparseArray = this.mManufacturerSpecificData;
        if (sparseArray == null) {
            return null;
        }
        return sparseArray.get(i2);
    }

    public byte[] getServiceData(ParcelUuid parcelUuid) {
        Map<ParcelUuid, byte[]> map;
        if (parcelUuid == null || (map = this.mServiceData) == null) {
            return null;
        }
        return map.get(parcelUuid);
    }
}
