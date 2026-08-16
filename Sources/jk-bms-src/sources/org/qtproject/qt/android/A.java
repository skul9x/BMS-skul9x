package org.qtproject.qt.android;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class A implements Runnable {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ int f544a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final /* synthetic */ QtMessageDialogHelper f545b;

    public /* synthetic */ A(QtMessageDialogHelper qtMessageDialogHelper, int i2) {
        this.f544a = i2;
        this.f545b = qtMessageDialogHelper;
    }

    @Override // java.lang.Runnable
    public final void run() {
        switch (this.f544a) {
            case 0:
                this.f545b.lambda$hide$3();
                break;
            default:
                this.f545b.lambda$show$2();
                break;
        }
    }
}
