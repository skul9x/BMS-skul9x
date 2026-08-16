package m;

import android.graphics.Rect;
import android.view.WindowInsets;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/* JADX INFO: loaded from: classes.dex */
public final class C extends F {

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public static Field f475c = null;

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public static boolean f476d = false;

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public static Constructor f477e = null;

    /* JADX INFO: renamed from: f, reason: collision with root package name */
    public static boolean f478f = false;

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public WindowInsets f479a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public j.b f480b;

    public C() {
        this.f479a = e();
    }

    private static WindowInsets e() {
        if (!f476d) {
            try {
                f475c = WindowInsets.class.getDeclaredField("CONSUMED");
            } catch (ReflectiveOperationException unused) {
            }
            f476d = true;
        }
        Field field = f475c;
        if (field != null) {
            try {
                WindowInsets windowInsets = (WindowInsets) field.get(null);
                if (windowInsets != null) {
                    return new WindowInsets(windowInsets);
                }
            } catch (ReflectiveOperationException unused2) {
            }
        }
        if (!f478f) {
            try {
                f477e = WindowInsets.class.getConstructor(Rect.class);
            } catch (ReflectiveOperationException unused3) {
            }
            f478f = true;
        }
        Constructor constructor = f477e;
        if (constructor != null) {
            try {
                return (WindowInsets) constructor.newInstance(new Rect());
            } catch (ReflectiveOperationException unused4) {
            }
        }
        return null;
    }

    @Override // m.F
    public N b() {
        a();
        N nC = N.c(this.f479a, null);
        M m2 = nC.f494a;
        m2.j(null);
        m2.l(this.f480b);
        return nC;
    }

    @Override // m.F
    public void c(j.b bVar) {
        this.f480b = bVar;
    }

    @Override // m.F
    public void d(j.b bVar) {
        WindowInsets windowInsets = this.f479a;
        if (windowInsets != null) {
            this.f479a = windowInsets.replaceSystemWindowInsets(bVar.f463a, bVar.f464b, bVar.f465c, bVar.f466d);
        }
    }

    public C(N n2) {
        super(n2);
        this.f479a = n2.b();
    }
}
