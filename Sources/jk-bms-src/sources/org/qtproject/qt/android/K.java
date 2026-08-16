package org.qtproject.qt.android;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class K implements Runnable {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ int f559a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final /* synthetic */ QtWindow f560b;

    public /* synthetic */ K(QtWindow qtWindow, int i2) {
        this.f559a = i2;
        this.f560b = qtWindow;
    }

    @Override // java.lang.Runnable
    public final void run() {
        switch (this.f559a) {
            case 0:
                this.f560b.lambda$destroySurface$8();
                break;
            default:
                this.f560b.lambda$removeNativeView$15();
                break;
        }
    }
}
