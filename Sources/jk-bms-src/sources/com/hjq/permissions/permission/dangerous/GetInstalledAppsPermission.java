package com.hjq.permissions.permission.dangerous;

import B.a;
import android.os.Parcelable;
import com.hjq.permissions.permission.common.DangerousPermission;

/* JADX INFO: loaded from: classes.dex */
public final class GetInstalledAppsPermission extends DangerousPermission {
    public static final Parcelable.Creator<GetInstalledAppsPermission> CREATOR = new a(7);

    @Override // com.hjq.permissions.permission.base.IPermission
    public final String a() {
        return "com.android.permission.GET_INSTALLED_APPS";
    }
}
