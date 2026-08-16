package p001b;

import com.smartsoft.ble.util.RequestCode;
import java.util.concurrent.Executors;

/* JADX INFO: loaded from: classes.dex */
public final class a extends E.a {

    /* JADX INFO: renamed from: f, reason: collision with root package name */
    public static volatile a f364f;

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public final Object f365e;

    public a(int i2) {
        switch (i2) {
            case RequestCode.LOCATION /* 1 */:
                this.f365e = new Object();
                Executors.newFixedThreadPool(4, new b());
                break;
            default:
                this.f365e = new a(1);
                break;
        }
    }
}
