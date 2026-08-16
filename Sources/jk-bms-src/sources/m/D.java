package m;

import android.view.WindowInsets;

/* JADX INFO: loaded from: classes.dex */
public class D extends F {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final WindowInsets.Builder f481a;

    public D() {
        this.f481a = androidx.lifecycle.i.d();
    }

    @Override // m.F
    public N b() {
        a();
        N nC = N.c(this.f481a.build(), null);
        nC.f494a.j(null);
        return nC;
    }

    @Override // m.F
    public void c(j.b bVar) {
        this.f481a.setStableInsets(bVar.b());
    }

    @Override // m.F
    public void d(j.b bVar) {
        this.f481a.setSystemWindowInsets(bVar.b());
    }

    public D(N n2) {
        WindowInsets.Builder builderD;
        super(n2);
        WindowInsets windowInsetsB = n2.b();
        if (windowInsetsB != null) {
            builderD = androidx.lifecycle.i.e(windowInsetsB);
        } else {
            builderD = androidx.lifecycle.i.d();
        }
        this.f481a = builderD;
    }
}
