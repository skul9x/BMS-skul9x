package com.hjq.permissions.permission.special;

import B.a;
import android.os.Parcel;
import android.os.Parcelable;
import com.hjq.permissions.permission.common.SpecialPermission;
import java.util.Objects;

/* JADX INFO: loaded from: classes.dex */
public final class BindAccessibilityServicePermission extends SpecialPermission {
    public static final Parcelable.Creator<BindAccessibilityServicePermission> CREATOR = new a(24);

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final String f375a;

    public BindAccessibilityServicePermission(Parcel parcel) {
        String string = parcel.readString();
        Objects.requireNonNull(string);
        this.f375a = string;
    }

    @Override // com.hjq.permissions.permission.base.IPermission
    public final String a() {
        return "android.permission.BIND_ACCESSIBILITY_SERVICE";
    }

    @Override // com.hjq.permissions.permission.base.BasePermission, android.os.Parcelable
    public final void writeToParcel(Parcel parcel, int i2) {
        parcel.writeString(this.f375a);
    }
}
