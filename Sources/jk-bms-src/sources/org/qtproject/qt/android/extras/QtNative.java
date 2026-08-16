package org.qtproject.qt.android.extras;

import android.os.IBinder;
import android.os.Parcel;

/* JADX INFO: loaded from: classes.dex */
class QtNative {
    public static native void onServiceConnected(long j2, String str, IBinder iBinder);

    public static native void onServiceDisconnected(long j2, String str);

    public static native boolean onTransact(long j2, int i2, Parcel parcel, Parcel parcel2, int i3);
}
