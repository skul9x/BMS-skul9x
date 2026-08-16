package org.qtproject.qt.android;

import android.app.Activity;
import com.smartsoft.ble.util.RequestCode;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class G implements Runnable {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ int f549a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final /* synthetic */ Activity f550b;

    public /* synthetic */ G(Activity activity, int i2) {
        this.f549a = i2;
        this.f550b = activity;
    }

    @Override // java.lang.Runnable
    public final void run() {
        switch (this.f549a) {
            case 0:
                QtDisplayManager.handleOrientationChange(this.f550b);
                break;
            case RequestCode.LOCATION /* 1 */:
                this.f550b.closeContextMenu();
                break;
            case 2:
                this.f550b.invalidateOptionsMenu();
                break;
            default:
                this.f550b.openOptionsMenu();
                break;
        }
    }
}
