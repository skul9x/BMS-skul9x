package com.hjq.permissions.permission.special;

import B.a;
import android.os.Parcelable;
import com.hjq.permissions.permission.common.SpecialPermission;

/* JADX INFO: loaded from: classes.dex */
public final class AccessNotificationPolicyPermission extends SpecialPermission {
    public static final Parcelable.Creator<AccessNotificationPolicyPermission> CREATOR = new a(23);

    @Override // com.hjq.permissions.permission.base.IPermission
    public final String a() {
        return "android.permission.ACCESS_NOTIFICATION_POLICY";
    }
}
