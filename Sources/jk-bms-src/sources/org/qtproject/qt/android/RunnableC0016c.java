package org.qtproject.qt.android;

/* JADX INFO: renamed from: org.qtproject.qt.android.c, reason: case insensitive filesystem */
/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class RunnableC0016c implements Runnable {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ int f577a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final /* synthetic */ QtAccessibilityDelegate f578b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public final /* synthetic */ int f579c;

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public final /* synthetic */ String f580d;

    public /* synthetic */ RunnableC0016c(QtAccessibilityDelegate qtAccessibilityDelegate, int i2, String str, int i3) {
        this.f577a = i3;
        this.f578b = qtAccessibilityDelegate;
        this.f579c = i2;
        this.f580d = str;
    }

    @Override // java.lang.Runnable
    public final void run() {
        switch (this.f577a) {
            case 0:
                this.f578b.lambda$notifyValueChanged$5(this.f579c, this.f580d);
                break;
            default:
                this.f578b.lambda$notifyAnnouncementEvent$6(this.f579c, this.f580d);
                break;
        }
    }
}
