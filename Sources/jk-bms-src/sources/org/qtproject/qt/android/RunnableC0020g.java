package org.qtproject.qt.android;

import com.smartsoft.ble.util.RequestCode;

/* JADX INFO: renamed from: org.qtproject.qt.android.g, reason: case insensitive filesystem */
/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class RunnableC0020g implements Runnable {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ int f590a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final /* synthetic */ QtActivityDelegate f591b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public final /* synthetic */ int f592c;

    public /* synthetic */ RunnableC0020g(QtActivityDelegate qtActivityDelegate, int i2, int i3) {
        this.f590a = i3;
        this.f591b = qtActivityDelegate;
        this.f592c = i2;
    }

    @Override // java.lang.Runnable
    public final void run() {
        switch (this.f590a) {
            case 0:
                this.f591b.lambda$removeTopLevelWindow$5(this.f592c);
                break;
            case RequestCode.LOCATION /* 1 */:
                this.f591b.lambda$bringChildToFront$6(this.f592c);
                break;
            case 2:
                this.f591b.lambda$bringChildToBack$7(this.f592c);
                break;
            default:
                this.f591b.lambda$hideSplashScreen$2(this.f592c);
                break;
        }
    }
}
