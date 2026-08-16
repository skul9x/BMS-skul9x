package org.qtproject.qt.android;

import android.view.WindowInsets;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class M implements Runnable {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ int f566a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final /* synthetic */ QtWindow f567b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public final /* synthetic */ WindowInsets f568c;

    public /* synthetic */ M(QtWindow qtWindow, WindowInsets windowInsets, int i2) {
        this.f566a = i2;
        this.f567b = qtWindow;
        this.f568c = windowInsets;
    }

    @Override // java.lang.Runnable
    public final void run() {
        switch (this.f566a) {
            case 0:
                this.f567b.lambda$registerSafeAreaMarginsListener$4(this.f568c);
                break;
            default:
                this.f567b.lambda$registerSafeAreaMarginsListener$3(this.f568c);
                break;
        }
    }
}
