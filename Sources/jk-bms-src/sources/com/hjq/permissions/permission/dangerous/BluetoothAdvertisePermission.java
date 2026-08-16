package com.hjq.permissions.permission.dangerous;

import B.a;
import android.os.Parcelable;
import com.hjq.permissions.permission.common.DangerousPermission;

/* JADX INFO: loaded from: classes.dex */
public final class BluetoothAdvertisePermission extends DangerousPermission {
    public static final Parcelable.Creator<BluetoothAdvertisePermission> CREATOR = new a(2);

    @Override // com.hjq.permissions.permission.base.IPermission
    public final String a() {
        return "android.permission.BLUETOOTH_ADVERTISE";
    }
}
