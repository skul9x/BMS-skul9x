package org.qtproject.qt.android;

import com.smartsoft.ble.util.RequestCode;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class D implements Runnable {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ int f548a;

    public /* synthetic */ D(int i2) {
        this.f548a = i2;
    }

    @Override // java.lang.Runnable
    public final void run() {
        switch (this.f548a) {
            case 0:
                QtNative.runPendingCppRunnables();
                break;
            case RequestCode.LOCATION /* 1 */:
                QtNative.lambda$quitQt$3();
                break;
            case 2:
                QtNative.lambda$quitApp$2();
                break;
            default:
                QtNative.startQtApplication();
                break;
        }
    }
}
