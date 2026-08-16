package com.hjq.permissions.permission.dangerous;

import B.a;
import android.os.Parcelable;

/* JADX INFO: loaded from: classes.dex */
public final class ReadHealthDataHistoryPermission extends HealthDataBasePermission {
    public static final Parcelable.Creator<ReadHealthDataHistoryPermission> CREATOR = new a(11);

    @Override // com.hjq.permissions.permission.base.IPermission
    public final String a() {
        return "android.permission.health.READ_HEALTH_DATA_HISTORY";
    }
}
