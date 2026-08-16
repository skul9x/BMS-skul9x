package androidx.core.app;

import android.app.Service;
import android.content.ComponentName;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Build;
import android.os.IBinder;
import g.e;
import g.f;
import g.g;
import g.k;
import java.util.ArrayList;
import java.util.HashMap;

/* JADX INFO: loaded from: classes.dex */
@Deprecated
public abstract class JobIntentService extends Service {

    /* JADX INFO: renamed from: f, reason: collision with root package name */
    public static final HashMap f45f = new HashMap();

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public k f46a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public f f47b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public e f48c;

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public boolean f49d = false;

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public final ArrayList f50e;

    public JobIntentService() {
        if (Build.VERSION.SDK_INT >= 26) {
            this.f50e = null;
        } else {
            this.f50e = new ArrayList();
        }
    }

    public final void a(boolean z2) {
        if (this.f48c == null) {
            this.f48c = new e(this);
            f fVar = this.f47b;
            if (fVar != null && z2) {
                synchronized (fVar) {
                    try {
                        if (!fVar.f446c) {
                            fVar.f446c = true;
                            fVar.f445b.acquire(600000L);
                            fVar.f444a.release();
                        }
                    } catch (Throwable th) {
                        throw th;
                    }
                }
            }
            this.f48c.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, new Void[0]);
        }
    }

    public abstract void b();

    public final void c() {
        ArrayList arrayList = this.f50e;
        if (arrayList != null) {
            synchronized (arrayList) {
                try {
                    this.f48c = null;
                    ArrayList arrayList2 = this.f50e;
                    if (arrayList2 != null && arrayList2.size() > 0) {
                        a(false);
                    } else if (!this.f49d) {
                        this.f47b.a();
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
        }
    }

    @Override // android.app.Service
    public final IBinder onBind(Intent intent) {
        k kVar = this.f46a;
        if (kVar != null) {
            return kVar.getBinder();
        }
        return null;
    }

    @Override // android.app.Service
    public final void onCreate() {
        super.onCreate();
        int i2 = Build.VERSION.SDK_INT;
        if (i2 >= 26) {
            this.f46a = new k(this);
            this.f47b = null;
            return;
        }
        this.f46a = null;
        ComponentName componentName = new ComponentName(this, getClass());
        HashMap map = f45f;
        f fVar = (f) map.get(componentName);
        if (fVar == null) {
            if (i2 >= 26) {
                throw new IllegalArgumentException("Can't be here without a job id");
            }
            fVar = new f(this, componentName);
            map.put(componentName, fVar);
        }
        this.f47b = fVar;
    }

    @Override // android.app.Service
    public final void onDestroy() {
        super.onDestroy();
        ArrayList arrayList = this.f50e;
        if (arrayList != null) {
            synchronized (arrayList) {
                this.f49d = true;
                this.f47b.a();
            }
        }
    }

    @Override // android.app.Service
    public final int onStartCommand(Intent intent, int i2, int i3) {
        if (this.f50e == null) {
            return 2;
        }
        this.f47b.b();
        synchronized (this.f50e) {
            ArrayList arrayList = this.f50e;
            if (intent == null) {
                intent = new Intent();
            }
            arrayList.add(new g(this, intent, i3));
            a(true);
        }
        return 3;
    }
}
