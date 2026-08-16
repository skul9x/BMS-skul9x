package com.hjq.permissions.permission.dangerous;

import B.a;
import android.os.Parcelable;

/* JADX INFO: loaded from: classes.dex */
public final class ReadHealthDataInBackgroundPermission extends HealthDataBasePermission {
    public static final Parcelable.Creator<ReadHealthDataInBackgroundPermission> CREATOR = new a(12);

    @Override // com.hjq.permissions.permission.base.IPermission
    public final String a() {
        return "android.permission.health.READ_HEALTH_DATA_IN_BACKGROUND";
    }
}
