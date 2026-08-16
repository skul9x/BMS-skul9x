package org.qtproject.qt.android;

import android.content.Context;
import com.smartsoft.ble.util.RequestCode;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.concurrent.Semaphore;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class u implements Runnable {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ int f619a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final /* synthetic */ Object f620b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public final /* synthetic */ Object f621c;

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public final /* synthetic */ Serializable f622d;

    public /* synthetic */ u(Object obj, Object obj2, Serializable serializable, int i2) {
        this.f619a = i2;
        this.f620b = obj;
        this.f621c = obj2;
        this.f622d = serializable;
    }

    @Override // java.lang.Runnable
    public final void run() {
        switch (this.f619a) {
            case 0:
                ((QtClipboardManager) this.f620b).lambda$registerClipboardManager$1((Context) this.f621c, (Semaphore) this.f622d);
                break;
            case RequestCode.LOCATION /* 1 */:
                ((QtLoader) this.f620b).lambda$loadLibraries$1((ArrayList) this.f621c, (boolean[]) this.f622d);
                break;
            default:
                ((QtLoader) this.f620b).lambda$loadMainLibrary$0((String) this.f621c, (boolean[]) this.f622d);
                break;
        }
    }
}
