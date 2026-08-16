package m;

import android.view.WindowInsets;

/* JADX INFO: loaded from: classes.dex */
public class H extends G {

    /* JADX INFO: renamed from: k, reason: collision with root package name */
    public j.b f490k;

    public H(N n2, WindowInsets windowInsets) {
        super(n2, windowInsets);
        this.f490k = null;
    }

    @Override // m.M
    public N b() {
        return N.c(this.f487c.consumeStableInsets(), null);
    }

    @Override // m.M
    public N c() {
        return N.c(this.f487c.consumeSystemWindowInsets(), null);
    }

    @Override // m.M
    public final j.b f() {
        if (this.f490k == null) {
            WindowInsets windowInsets = this.f487c;
            this.f490k = j.b.a(windowInsets.getStableInsetLeft(), windowInsets.getStableInsetTop(), windowInsets.getStableInsetRight(), windowInsets.getStableInsetBottom());
        }
        return this.f490k;
    }

    @Override // m.M
    public boolean h() {
        return this.f487c.isConsumed();
    }

    @Override // m.M
    public void l(j.b bVar) {
        this.f490k = bVar;
    }
}
