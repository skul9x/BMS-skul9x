package m;

import android.os.Build;
import android.view.View;
import android.view.WindowInsets;
import java.lang.reflect.Field;
import java.util.Objects;

/* JADX INFO: loaded from: classes.dex */
public final class N {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final M f494a;

    static {
        if (Build.VERSION.SDK_INT >= 30) {
            int i2 = L.f491l;
        } else {
            int i3 = M.f492b;
        }
    }

    public N(WindowInsets windowInsets) {
        int i2 = Build.VERSION.SDK_INT;
        if (i2 >= 30) {
            this.f494a = new L(this, windowInsets);
            return;
        }
        if (i2 >= 29) {
            this.f494a = new J(this, windowInsets);
        } else if (i2 >= 28) {
            this.f494a = new I(this, windowInsets);
        } else {
            this.f494a = new H(this, windowInsets);
        }
    }

    public static N c(WindowInsets windowInsets, View view) {
        windowInsets.getClass();
        N n2 = new N(windowInsets);
        if (view != null && view.isAttachedToWindow()) {
            Field field = x.f528a;
            N nA = q.a(view);
            M m2 = n2.f494a;
            m2.k(nA);
            m2.d(view.getRootView());
        }
        return n2;
    }

    public final int a() {
        return this.f494a.g().f464b;
    }

    public final WindowInsets b() {
        M m2 = this.f494a;
        if (m2 instanceof G) {
            return ((G) m2).f487c;
        }
        return null;
    }

    public final boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof N)) {
            return false;
        }
        return Objects.equals(this.f494a, ((N) obj).f494a);
    }

    public final int hashCode() {
        M m2 = this.f494a;
        if (m2 == null) {
            return 0;
        }
        return m2.hashCode();
    }

    public N() {
        this.f494a = new M(this);
    }
}
