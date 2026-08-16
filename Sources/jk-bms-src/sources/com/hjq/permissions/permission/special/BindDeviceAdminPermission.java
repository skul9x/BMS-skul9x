package com.hjq.permissions.permission.special;

import B.a;
import android.os.Parcel;
import android.os.Parcelable;
import com.hjq.permissions.permission.common.SpecialPermission;
import java.util.Objects;

/* JADX INFO: loaded from: classes.dex */
public final class BindDeviceAdminPermission extends SpecialPermission {
    public static final Parcelable.Creator<BindDeviceAdminPermission> CREATOR = new a(25);

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final String f376a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final String f377b;

    public BindDeviceAdminPermission(Parcel parcel) {
        String string = parcel.readString();
        Objects.requireNonNull(string);
        String string2 = parcel.readString();
        this.f376a = string;
        this.f377b = string2;
    }

    @Override // com.hjq.permissions.permission.base.IPermission
    public final String a() {
        return "android.permission.BIND_DEVICE_ADMIN";
    }

    @Override // com.hjq.permissions.permission.base.BasePermission, android.os.Parcelable
    public final void writeToParcel(Parcel parcel, int i2) {
        parcel.writeString(this.f376a);
        parcel.writeString(this.f377b);
    }
}
