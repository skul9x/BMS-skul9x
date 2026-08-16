package org.qtproject.qt.android;

import android.app.Activity;
import com.smartsoft.ble.util.RequestCode;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class w implements Runnable {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ int f625a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final /* synthetic */ QtInputDelegate f626b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public final /* synthetic */ Activity f627c;

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public final /* synthetic */ int f628d;

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public final /* synthetic */ int f629e;

    /* JADX INFO: renamed from: f, reason: collision with root package name */
    public final /* synthetic */ int f630f;

    /* JADX INFO: renamed from: g, reason: collision with root package name */
    public final /* synthetic */ int f631g;

    /* JADX INFO: renamed from: h, reason: collision with root package name */
    public final /* synthetic */ int f632h;

    /* JADX INFO: renamed from: i, reason: collision with root package name */
    public final /* synthetic */ int f633i;

    public /* synthetic */ w(QtInputDelegate qtInputDelegate, Activity activity, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
        this.f625a = i8;
        this.f626b = qtInputDelegate;
        this.f627c = activity;
        this.f628d = i2;
        this.f629e = i3;
        this.f630f = i4;
        this.f631g = i5;
        this.f632h = i6;
        this.f633i = i7;
    }

    @Override // java.lang.Runnable
    public final void run() {
        switch (this.f625a) {
            case 0:
                this.f626b.lambda$probeForKeyboardHeight$7(this.f627c, this.f628d, this.f629e, this.f630f, this.f631g, this.f632h, this.f633i);
                break;
            case RequestCode.LOCATION /* 1 */:
                this.f626b.lambda$showSoftwareKeyboard$2(this.f627c, this.f628d, this.f629e, this.f630f, this.f631g, this.f632h, this.f633i);
                break;
            default:
                this.f626b.lambda$showSoftwareKeyboard$3(this.f627c, this.f628d, this.f629e, this.f630f, this.f631g, this.f632h, this.f633i);
                break;
        }
    }
}
