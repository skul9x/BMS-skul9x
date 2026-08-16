package org.qtproject.qt.android.extras;

import android.os.Binder;
import android.os.Parcel;
import org.qtproject.qt.android.UsedFromNativeCode;

/* JADX INFO: loaded from: classes.dex */
class QtAndroidBinder extends Binder {
    private long m_id;

    @UsedFromNativeCode
    public QtAndroidBinder(long j2) {
        this.m_id = j2;
    }

    @Override // android.os.Binder
    public boolean onTransact(int i2, Parcel parcel, Parcel parcel2, int i3) {
        boolean zOnTransact;
        synchronized (this) {
            zOnTransact = QtNative.onTransact(this.m_id, i2, parcel, parcel2, i3);
        }
        return zOnTransact;
    }

    public void setId(long j2) {
        synchronized (this) {
            this.m_id = j2;
        }
    }
}
