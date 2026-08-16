package com.hjq.permissions.permission.dangerous;

import B.a;
import android.os.Parcelable;
import com.hjq.permissions.permission.common.DangerousPermission;

/* JADX INFO: loaded from: classes.dex */
public final class AccessBackgroundLocationPermission extends DangerousPermission {
    public static final Parcelable.Creator<AccessBackgroundLocationPermission> CREATOR = new a(0);

    @Override // com.hjq.permissions.permission.base.IPermission
    public final String a() {
        return "android.permission.ACCESS_BACKGROUND_LOCATION";
    }
}
