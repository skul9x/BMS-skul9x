package com.hjq.permissions.permission.special;

import C.a;
import android.os.Parcelable;
import com.hjq.permissions.permission.common.SpecialPermission;

/* JADX INFO: loaded from: classes.dex */
public final class SystemAlertWindowPermission extends SpecialPermission {
    public static final Parcelable.Creator<SystemAlertWindowPermission> CREATOR = new a(5);

    @Override // com.hjq.permissions.permission.base.IPermission
    public final String a() {
        return "android.permission.SYSTEM_ALERT_WINDOW";
    }
}
