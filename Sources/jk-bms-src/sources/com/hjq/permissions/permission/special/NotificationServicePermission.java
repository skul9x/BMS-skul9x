package com.hjq.permissions.permission.special;

import B.a;
import android.os.Parcel;
import android.os.Parcelable;
import com.hjq.permissions.permission.common.SpecialPermission;

/* JADX INFO: loaded from: classes.dex */
public final class NotificationServicePermission extends SpecialPermission {
    public static final Parcelable.Creator<NotificationServicePermission> CREATOR = new a(29);

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final String f379a;

    public NotificationServicePermission(Parcel parcel) {
        this.f379a = parcel.readString();
    }

    @Override // com.hjq.permissions.permission.base.IPermission
    public final String a() {
        return "android.permission.NOTIFICATION_SERVICE";
    }

    @Override // com.hjq.permissions.permission.base.BasePermission, android.os.Parcelable
    public final void writeToParcel(Parcel parcel, int i2) {
        parcel.writeString(this.f379a);
    }
}
