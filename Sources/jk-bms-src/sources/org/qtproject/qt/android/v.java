package org.qtproject.qt.android;

import android.view.View;
import com.smartsoft.ble.util.RequestCode;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class v implements Runnable {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ int f623a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final /* synthetic */ Object f624b;

    public /* synthetic */ v(Object obj, int i2) {
        this.f623a = i2;
        this.f624b = obj;
    }

    @Override // java.lang.Runnable
    public final void run() {
        switch (this.f623a) {
            case 0:
                ((View) this.f624b).requestApplyInsets();
                break;
            case RequestCode.LOCATION /* 1 */:
                ((QtEmbeddedDelegate) this.f624b).lambda$onNativePluginIntegrationReadyChanged$0();
                break;
            default:
                ((QtServiceEmbeddedDelegate) this.f624b).lambda$onNativePluginIntegrationReadyChanged$0();
                break;
        }
    }
}
