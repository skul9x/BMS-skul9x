package m;

import android.annotation.SuppressLint;
import android.graphics.Rect;
import android.os.Build;
import android.view.View;
import android.view.WindowInsets;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Objects;

/* JADX INFO: loaded from: classes.dex */
public abstract class G extends M {

    /* JADX INFO: renamed from: f, reason: collision with root package name */
    public static boolean f482f = false;

    /* JADX INFO: renamed from: g, reason: collision with root package name */
    public static Method f483g;

    /* JADX INFO: renamed from: h, reason: collision with root package name */
    public static Class f484h;

    /* JADX INFO: renamed from: i, reason: collision with root package name */
    public static Field f485i;

    /* JADX INFO: renamed from: j, reason: collision with root package name */
    public static Field f486j;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public final WindowInsets f487c;

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public j.b f488d;

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public j.b f489e;

    public G(N n2, WindowInsets windowInsets) {
        super(n2);
        this.f488d = null;
        this.f487c = windowInsets;
    }

    private j.b m(View view) {
        if (Build.VERSION.SDK_INT >= 30) {
            throw new UnsupportedOperationException("getVisibleInsets() should not be called on API >= 30. Use WindowInsets.isVisible() instead.");
        }
        if (!f482f) {
            n();
        }
        Method method = f483g;
        if (method != null && f484h != null && f485i != null) {
            try {
                Object objInvoke = method.invoke(view, null);
                if (objInvoke == null) {
                    return null;
                }
                Rect rect = (Rect) f485i.get(f486j.get(objInvoke));
                if (rect != null) {
                    return j.b.a(rect.left, rect.top, rect.right, rect.bottom);
                }
                return null;
            } catch (ReflectiveOperationException e2) {
                e2.getMessage();
            }
        }
        return null;
    }

    @SuppressLint({"PrivateApi"})
    private static void n() {
        try {
            f483g = View.class.getDeclaredMethod("getViewRootImpl", null);
            Class<?> cls = Class.forName("android.view.View$AttachInfo");
            f484h = cls;
            f485i = cls.getDeclaredField("mVisibleInsets");
            f486j = Class.forName("android.view.ViewRootImpl").getDeclaredField("mAttachInfo");
            f485i.setAccessible(true);
            f486j.setAccessible(true);
        } catch (ReflectiveOperationException e2) {
            e2.getMessage();
        }
        f482f = true;
    }

    @Override // m.M
    public void d(View view) {
        j.b bVarM = m(view);
        if (bVarM == null) {
            bVarM = j.b.f462e;
        }
        o(bVarM);
    }

    @Override // m.M
    public boolean equals(Object obj) {
        if (super.equals(obj)) {
            return Objects.equals(this.f489e, ((G) obj).f489e);
        }
        return false;
    }

    @Override // m.M
    public final j.b g() {
        if (this.f488d == null) {
            WindowInsets windowInsets = this.f487c;
            this.f488d = j.b.a(windowInsets.getSystemWindowInsetLeft(), windowInsets.getSystemWindowInsetTop(), windowInsets.getSystemWindowInsetRight(), windowInsets.getSystemWindowInsetBottom());
        }
        return this.f488d;
    }

    @Override // m.M
    public boolean i() {
        return this.f487c.isRound();
    }

    public void o(j.b bVar) {
        this.f489e = bVar;
    }

    @Override // m.M
    public void j(j.b[] bVarArr) {
    }

    @Override // m.M
    public void k(N n2) {
    }
}
