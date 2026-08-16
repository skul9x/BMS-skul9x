package m;

import android.os.Build;
import android.view.View;
import java.util.Objects;

/* JADX INFO: loaded from: classes.dex */
public class M {

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public static final /* synthetic */ int f492b = 0;

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final N f493a;

    static {
        F d2;
        int i2 = Build.VERSION.SDK_INT;
        if (i2 >= 30) {
            d2 = new E();
        } else {
            d2 = i2 >= 29 ? new D() : new C();
        }
        d2.b().f494a.a().f494a.b().f494a.c();
    }

    public M(N n2) {
        this.f493a = n2;
    }

    public N a() {
        return this.f493a;
    }

    public N b() {
        return this.f493a;
    }

    public N c() {
        return this.f493a;
    }

    public C0004e e() {
        return null;
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof M)) {
            return false;
        }
        M m2 = (M) obj;
        return i() == m2.i() && h() == m2.h() && Objects.equals(g(), m2.g()) && Objects.equals(f(), m2.f()) && Objects.equals(e(), m2.e());
    }

    public j.b f() {
        return j.b.f462e;
    }

    public j.b g() {
        return j.b.f462e;
    }

    public boolean h() {
        return false;
    }

    public int hashCode() {
        return Objects.hash(Boolean.valueOf(i()), Boolean.valueOf(h()), g(), f(), e());
    }

    public boolean i() {
        return false;
    }

    public void d(View view) {
    }

    public void j(j.b[] bVarArr) {
    }

    public void k(N n2) {
    }

    public void l(j.b bVar) {
    }
}
