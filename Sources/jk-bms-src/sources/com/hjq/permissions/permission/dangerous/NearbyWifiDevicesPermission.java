package com.hjq.permissions.permission.dangerous;

import B.a;
import android.os.Parcelable;
import com.hjq.permissions.permission.common.DangerousPermission;

/* JADX INFO: loaded from: classes.dex */
public final class NearbyWifiDevicesPermission extends DangerousPermission {
    public static final Parcelable.Creator<NearbyWifiDevicesPermission> CREATOR = new a(8);

    @Override // com.hjq.permissions.permission.base.IPermission
    public final String a() {
        return "android.permission.NEARBY_WIFI_DEVICES";
    }
}
