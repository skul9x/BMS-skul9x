package com.hjq.permissions.permission.dangerous;

import B.a;
import android.os.Parcelable;

/* JADX INFO: loaded from: classes.dex */
public final class ReadHealthRatePermission extends HealthDataBasePermission {
    public static final Parcelable.Creator<ReadHealthRatePermission> CREATOR = new a(13);

    @Override // com.hjq.permissions.permission.base.IPermission
    public final String a() {
        return "android.permission.health.READ_HEART_RATE";
    }
}
