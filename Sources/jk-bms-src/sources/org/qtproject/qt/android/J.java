package org.qtproject.qt.android;

import android.view.View;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class J implements Runnable {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ int f556a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final /* synthetic */ boolean f557b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public final /* synthetic */ View f558c;

    public /* synthetic */ J(View view, boolean z2, int i2) {
        this.f556a = i2;
        this.f558c = view;
        this.f557b = z2;
    }

    @Override // java.lang.Runnable
    public final void run() {
        switch (this.f556a) {
            case 0:
                ((QtWindow) this.f558c).lambda$setVisible$6(this.f557b);
                break;
            default:
                QtNative.lambda$setViewVisibility$0(this.f558c, this.f557b);
                break;
        }
    }
}
