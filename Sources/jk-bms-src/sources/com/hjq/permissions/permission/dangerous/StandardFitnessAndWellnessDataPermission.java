package com.hjq.permissions.permission.dangerous;

import B.a;
import android.os.Parcel;
import android.os.Parcelable;
import java.util.Objects;

/* JADX INFO: loaded from: classes.dex */
public final class StandardFitnessAndWellnessDataPermission extends HealthDataBasePermission {
    public static final Parcelable.Creator<StandardFitnessAndWellnessDataPermission> CREATOR = new a(20);

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final String f371a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final int f372b;

    public StandardFitnessAndWellnessDataPermission(Parcel parcel) {
        String string = parcel.readString();
        Objects.requireNonNull(string);
        int i2 = parcel.readInt();
        this.f371a = string;
        this.f372b = i2;
    }

    @Override // com.hjq.permissions.permission.base.IPermission
    public final String a() {
        return this.f371a;
    }

    @Override // com.hjq.permissions.permission.base.BasePermission, android.os.Parcelable
    public final void writeToParcel(Parcel parcel, int i2) {
        parcel.writeString(this.f371a);
        parcel.writeInt(this.f372b);
    }
}
