package androidx.lifecycle;

import android.os.Looper;
import androidx.core.app.ComponentActivity;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicReference;

/* JADX INFO: loaded from: classes.dex */
public final class g {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final boolean f237a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public p002c.a f238b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public e f239c;

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public final WeakReference f240d;

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public boolean f241e;

    public g(ComponentActivity componentActivity) {
        new AtomicReference();
        this.f237a = true;
        this.f238b = new p002c.a();
        this.f239c = e.INITIALIZED;
        new ArrayList();
        this.f240d = new WeakReference(componentActivity);
    }

    public final void a(String str) {
        p001b.a aVar;
        if (this.f237a) {
            if (p001b.a.f364f != null) {
                aVar = p001b.a.f364f;
            } else {
                synchronized (p001b.a.class) {
                    try {
                        if (p001b.a.f364f == null) {
                            p001b.a.f364f = new p001b.a(0);
                        }
                    } catch (Throwable th) {
                        throw th;
                    }
                }
                aVar = p001b.a.f364f;
            }
            ((p001b.a) aVar.f365e).getClass();
            if (Looper.getMainLooper().getThread() == Thread.currentThread()) {
                return;
            }
            throw new IllegalStateException(("Method " + str + " must be called on the main thread").toString());
        }
    }

    public final void b(e eVar) {
        e eVar2 = this.f239c;
        if (eVar2 == eVar) {
            return;
        }
        e eVar3 = e.INITIALIZED;
        WeakReference weakReference = this.f240d;
        if (eVar2 == eVar3 && eVar == e.DESTROYED) {
            throw new IllegalStateException(("no event down from " + this.f239c + " in component " + weakReference.get()).toString());
        }
        this.f239c = eVar;
        if (this.f241e) {
            return;
        }
        this.f241e = true;
        if (((f) weakReference.get()) == null) {
            throw new IllegalStateException("LifecycleOwner of this LifecycleRegistry is already garbage collected. It is too late to change lifecycle state.");
        }
        this.f238b.getClass();
        this.f241e = false;
        if (this.f239c == e.DESTROYED) {
            this.f238b = new p002c.a();
        }
    }
}
