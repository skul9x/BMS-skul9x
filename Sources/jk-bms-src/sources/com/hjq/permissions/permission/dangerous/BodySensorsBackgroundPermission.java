package com.hjq.permissions.permission.dangerous;

import B.a;
import android.os.Parcelable;
import com.hjq.permissions.permission.common.DangerousPermission;

/* JADX INFO: loaded from: classes.dex */
public final class BodySensorsBackgroundPermission extends DangerousPermission {
    public static final Parcelable.Creator<BodySensorsBackgroundPermission> CREATOR = new a(5);

    @Override // com.hjq.permissions.permission.base.IPermission
    public final String a() {
        return "android.permission.BODY_SENSORS_BACKGROUND";
    }
}
