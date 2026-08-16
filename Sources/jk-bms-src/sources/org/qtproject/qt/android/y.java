package org.qtproject.qt.android;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class y implements Runnable {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ int f644a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final /* synthetic */ QtInputDelegate f645b;

    public /* synthetic */ y(QtInputDelegate qtInputDelegate, int i2) {
        this.f644a = i2;
        this.f645b = qtInputDelegate;
    }

    @Override // java.lang.Runnable
    public final void run() {
        switch (this.f644a) {
            case 0:
                this.f645b.lambda$hideSoftwareKeyboard$6();
                break;
            default:
                this.f645b.lambda$resetSoftwareKeyboard$5();
                break;
        }
    }
}
