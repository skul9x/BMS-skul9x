package org.qtproject.qt.android;

import com.smartsoft.ble.util.RequestCode;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class I implements Runnable {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ int f553a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final /* synthetic */ QtWindow f554b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public final /* synthetic */ int f555c;

    public /* synthetic */ I(QtWindow qtWindow, int i2, int i3) {
        this.f553a = i3;
        this.f554b = qtWindow;
        this.f555c = i2;
    }

    @Override // java.lang.Runnable
    public final void run() {
        switch (this.f553a) {
            case 0:
                this.f554b.lambda$bringChildToBack$14(this.f555c);
                break;
            case RequestCode.LOCATION /* 1 */:
                this.f554b.lambda$removeChildWindow$11(this.f555c);
                break;
            default:
                this.f554b.lambda$bringChildToFront$13(this.f555c);
                break;
        }
    }
}
