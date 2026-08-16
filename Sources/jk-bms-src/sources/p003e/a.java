package p003e;

import java.util.concurrent.CancellationException;

/* JADX INFO: loaded from: classes.dex */
public final class a {

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public static final a f407b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public static final a f408c;

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final CancellationException f409a;

    static {
        if (g.f420d) {
            f408c = null;
            f407b = null;
        } else {
            f408c = new a(false, null);
            f407b = new a(true, null);
        }
    }

    public a(boolean z2, CancellationException cancellationException) {
        this.f409a = cancellationException;
    }
}
