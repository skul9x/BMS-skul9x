package com.hjq.permissions.permission.special;

import C.a;
import android.os.Parcelable;
import com.hjq.permissions.permission.common.SpecialPermission;

/* JADX INFO: loaded from: classes.dex */
public final class ScheduleExactAlarmPermission extends SpecialPermission {
    public static final Parcelable.Creator<ScheduleExactAlarmPermission> CREATOR = new a(4);

    @Override // com.hjq.permissions.permission.base.IPermission
    public final String a() {
        return "android.permission.SCHEDULE_EXACT_ALARM";
    }
}
