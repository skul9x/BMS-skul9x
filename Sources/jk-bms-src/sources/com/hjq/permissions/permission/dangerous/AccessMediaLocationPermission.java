package com.hjq.permissions.permission.dangerous;

import B.a;
import android.os.Parcelable;
import com.hjq.permissions.permission.common.DangerousPermission;

/* JADX INFO: loaded from: classes.dex */
public final class AccessMediaLocationPermission extends DangerousPermission {
    public static final Parcelable.Creator<AccessMediaLocationPermission> CREATOR = new a(1);

    @Override // com.hjq.permissions.permission.base.IPermission
    public final String a() {
        return "android.permission.ACCESS_MEDIA_LOCATION";
    }
}
