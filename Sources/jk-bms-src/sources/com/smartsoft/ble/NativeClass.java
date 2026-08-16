package com.smartsoft.ble;

/* JADX INFO: loaded from: classes.dex */
class NativeClass {
    public static native void dataReceived(long j2, String str, byte[] bArr);

    public static native void deviceAdded(long j2, String str, String str2, String str3, int i2, int i3);

    public static native void deviceConnected(long j2, String str, String str2);

    public static native void deviceDisconnected(long j2, String str, String str2);

    public static native void deviceUpdateName(long j2, String str, String str2);

    public static native void deviceUpdateRSSI(long j2, String str, int i2);

    public static native void permissionStateChanged(long j2, boolean z2, String str);

    public static native void readyToWrite(long j2, String str);

    public static native void requestPermissionFinished(long j2, int i2, int i3);
}
