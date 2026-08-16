package com.hjq.permissions.permission.dangerous;

import B.a;
import android.os.Parcel;
import android.os.Parcelable;
import com.hjq.permissions.permission.common.DangerousPermission;
import java.util.Objects;

/* JADX INFO: loaded from: classes.dex */
public final class StandardDangerousPermission extends DangerousPermission {
    public static final Parcelable.Creator<StandardDangerousPermission> CREATOR = new a(19);

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final String f368a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final String f369b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public final int f370c;

    public StandardDangerousPermission(Parcel parcel) {
        String string = parcel.readString();
        Objects.requireNonNull(string);
        String string2 = parcel.readString();
        int i2 = parcel.readInt();
        this.f368a = string;
        this.f369b = string2;
        this.f370c = i2;
    }

    @Override // com.hjq.permissions.permission.base.IPermission
    public final String a() {
        return this.f368a;
    }

    @Override // com.hjq.permissions.permission.base.BasePermission, android.os.Parcelable
    public final void writeToParcel(Parcel parcel, int i2) {
        parcel.writeString(this.f368a);
        parcel.writeString(this.f369b);
        parcel.writeInt(this.f370c);
    }
}
