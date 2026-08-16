package org.qtproject.qt.android;

import com.smartsoft.ble.util.RequestCode;

/* JADX INFO: renamed from: org.qtproject.qt.android.b, reason: case insensitive filesystem */
/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class RunnableC0015b implements Runnable {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ int f574a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final /* synthetic */ QtAccessibilityDelegate f575b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public final /* synthetic */ int f576c;

    public /* synthetic */ RunnableC0015b(QtAccessibilityDelegate qtAccessibilityDelegate, int i2, int i3) {
        this.f574a = i3;
        this.f575b = qtAccessibilityDelegate;
        this.f576c = i2;
    }

    @Override // java.lang.Runnable
    public final void run() {
        switch (this.f574a) {
            case 0:
                this.f575b.lambda$notifyLocationChange$1(this.f576c);
                break;
            case RequestCode.LOCATION /* 1 */:
                this.f575b.lambda$notifyObjectShow$3(this.f576c);
                break;
            case 2:
                this.f575b.lambda$notifyScrolledEvent$0(this.f576c);
                break;
            default:
                this.f575b.lambda$notifyObjectFocus$4(this.f576c);
                break;
        }
    }
}
