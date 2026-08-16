package org.qtproject.qt.android;

import android.content.Context;
import android.view.View;
import android.view.WindowInsets;
import com.smartsoft.ble.util.RequestCode;
import java.util.concurrent.Semaphore;

/* JADX INFO: renamed from: org.qtproject.qt.android.l, reason: case insensitive filesystem */
/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class RunnableC0025l implements Runnable {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ int f610a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final /* synthetic */ Object f611b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public final /* synthetic */ Object f612c;

    public /* synthetic */ RunnableC0025l(Object obj, Object obj2, int i2) {
        this.f610a = i2;
        this.f611b = obj;
        this.f612c = obj2;
    }

    @Override // java.lang.Runnable
    public final void run() {
        switch (this.f610a) {
            case 0:
                ((QtActivityDelegate) this.f611b).lambda$addTopLevelWindow$4((QtWindow) this.f612c);
                break;
            case RequestCode.LOCATION /* 1 */:
                ((QtEmbeddedDelegate) this.f611b).lambda$addView$1((QtView) this.f612c);
                break;
            case 2:
                ((QtEmbeddedDelegate) this.f611b).lambda$openContextMenu$3((QtEditText) this.f612c);
                break;
            case 3:
                ((QtServiceEmbeddedDelegate) this.f611b).lambda$addView$1((QtView) this.f612c);
                break;
            case 4:
                QtThread.lambda$run$0((Runnable) this.f611b, (Semaphore) this.f612c);
                break;
            case 5:
                ((QtView) this.f611b).lambda$addQtWindow$1((QtWindow) this.f612c);
                break;
            case 6:
                ((QtWindow) this.f612c).lambda$setNativeView$12((View) this.f611b);
                break;
            case 7:
                ((QtWindow) this.f612c).lambda$new$0((QtLayout.LayoutParams) this.f611b);
                break;
            case RequestCode.EXTERNAL /* 8 */:
                ((QtWindow) this.f612c).lambda$new$1((Context) this.f611b);
                break;
            case 9:
                ((QtWindow) this.f612c).lambda$addChildWindow$10((QtWindow) this.f611b);
                break;
            case 10:
                ((QtWindow.AnonymousClass3) this.f611b).lambda$onPreDraw$0((WindowInsets) this.f612c);
                break;
            case 11:
                QtNative.lambda$startApplication$1((String) this.f611b, (String) this.f612c);
                break;
            default:
                ((QtQuickView) this.f611b).lambda$sendStatusChanged$0((QtQmlStatus) this.f612c);
                break;
        }
    }

    public /* synthetic */ RunnableC0025l(QtWindow qtWindow, Object obj, int i2) {
        this.f610a = i2;
        this.f612c = qtWindow;
        this.f611b = obj;
    }
}
