package com.hjq.permissions.permission.base;

import E.a;
import android.os.Parcel;

/* JADX INFO: loaded from: classes.dex */
public abstract class BasePermission implements IPermission {
    @Override // android.os.Parcelable
    public final int describeContents() {
        return 0;
    }

    public final boolean equals(Object obj) {
        if (obj == this) {
            return true;
        }
        if (obj instanceof IPermission) {
            return a.w(a(), ((IPermission) obj).a());
        }
        if (!(obj instanceof String)) {
            return false;
        }
        return a.w(a(), (String) obj);
    }

    public final String toString() {
        return a();
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i2) {
    }
}
