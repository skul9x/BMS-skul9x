package org.qtproject.qt.android;

import com.smartsoft.ble.util.RequestCode;

/* JADX INFO: renamed from: org.qtproject.qt.android.j, reason: case insensitive filesystem */
/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class RunnableC0023j implements Runnable {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ int f601a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final /* synthetic */ int f602b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public final /* synthetic */ int f603c;

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public final /* synthetic */ int f604d;

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public final /* synthetic */ int f605e;

    /* JADX INFO: renamed from: f, reason: collision with root package name */
    public final /* synthetic */ Object f606f;

    public /* synthetic */ RunnableC0023j(Object obj, int i2, int i3, int i4, int i5, int i6) {
        this.f601a = i6;
        this.f606f = obj;
        this.f602b = i2;
        this.f603c = i3;
        this.f604d = i4;
        this.f605e = i5;
    }

    @Override // java.lang.Runnable
    public final void run() {
        switch (this.f601a) {
            case 0:
                ((QtActivityDelegate) this.f606f).lambda$openContextMenu$3(this.f602b, this.f603c, this.f604d, this.f605e);
                break;
            case RequestCode.LOCATION /* 1 */:
                ((QtInputDelegate) this.f606f).lambda$updateSelection$1(this.f602b, this.f603c, this.f604d, this.f605e);
                break;
            default:
                ((QtWindow) this.f606f).lambda$setGeometry$9(this.f602b, this.f603c, this.f604d, this.f605e);
                break;
        }
    }
}
