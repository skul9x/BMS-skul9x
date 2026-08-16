package org.qtproject.qt.android.extras;

import android.content.ComponentName;
import android.content.ServiceConnection;
import android.os.IBinder;
import org.qtproject.qt.android.UsedFromNativeCode;

/* JADX INFO: loaded from: classes.dex */
class QtAndroidServiceConnection implements ServiceConnection {
    private long m_id;

    @UsedFromNativeCode
    public QtAndroidServiceConnection(long j2) {
        this.m_id = j2;
    }

    @Override // android.content.ServiceConnection
    public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
        synchronized (this) {
            QtNative.onServiceConnected(this.m_id, componentName.flattenToString(), iBinder);
        }
    }

    @Override // android.content.ServiceConnection
    public void onServiceDisconnected(ComponentName componentName) {
        synchronized (this) {
            QtNative.onServiceDisconnected(this.m_id, componentName.flattenToString());
        }
    }

    public void setId(long j2) {
        synchronized (this) {
            this.m_id = j2;
        }
    }
}
