package A;

import android.graphics.Rect;
import android.os.Build;
import android.view.View;
import android.view.WindowInsets;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager.widget.ViewPager;
import com.smartsoft.ble.util.RequestCode;
import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import m.AbstractC0013n;
import m.C;
import m.D;
import m.E;
import m.F;
import m.InterfaceC0009j;
import m.M;
import m.N;
import m.x;

/* JADX INFO: loaded from: classes.dex */
public final class h implements InterfaceC0009j {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ int f8a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final Object f9b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public final Object f10c;

    public h(FragmentActivity fragmentActivity, androidx.core.widget.f fVar) {
        u.b bVar;
        this.f8a = 1;
        this.f9b = fragmentActivity;
        E.a.f(fVar, "store");
        t.a aVar = t.a.f682b;
        E.a.f(aVar, "defaultCreationExtras");
        String canonicalName = u.b.class.getCanonicalName();
        if (canonicalName == null) {
            throw new IllegalArgumentException("Local and anonymous classes can not be ViewModels");
        }
        String strConcat = "androidx.lifecycle.ViewModelProvider.DefaultKey:".concat(canonicalName);
        E.a.f(strConcat, "key");
        LinkedHashMap linkedHashMap = (LinkedHashMap) fVar.f110a;
        u.b bVar2 = (u.b) linkedHashMap.get(strConcat);
        if (!u.b.class.isInstance(bVar2)) {
            LinkedHashMap linkedHashMap2 = new LinkedHashMap();
            linkedHashMap2.putAll(aVar.f683a);
            linkedHashMap2.put(androidx.lifecycle.l.f243a, strConcat);
            try {
                bVar = new u.b();
            } catch (AbstractMethodError unused) {
                bVar = new u.b();
            }
            bVar2 = bVar;
            u.b bVar3 = (u.b) linkedHashMap.put(strConcat, bVar2);
            if (bVar3 != null) {
                bVar3.a();
            }
        } else if (bVar2 == null) {
            NullPointerException nullPointerException = new NullPointerException("null cannot be cast to non-null type T of androidx.lifecycle.ViewModelProvider.get");
            E.a.x(nullPointerException);
            throw nullPointerException;
        }
        this.f10c = bVar2;
    }

    /* JADX WARN: Code duplicated, block: B:17:0x0065  */
    @Override // m.InterfaceC0009j
    public N a(View view, N n2) {
        N nC;
        Field field = x.f528a;
        WindowInsets windowInsetsB = n2.b();
        if (windowInsetsB != null) {
            WindowInsets windowInsetsB2 = AbstractC0013n.b(view, windowInsetsB);
            if (!windowInsetsB2.equals(windowInsetsB)) {
                n2 = N.c(windowInsetsB2, view);
            }
        }
        M m2 = n2.f494a;
        if (m2.h()) {
            return n2;
        }
        int i2 = m2.g().f463a;
        Rect rect = (Rect) this.f9b;
        rect.left = i2;
        rect.top = n2.a();
        rect.right = m2.g().f465c;
        rect.bottom = m2.g().f466d;
        ViewPager viewPager = (ViewPager) this.f10c;
        int childCount = viewPager.getChildCount();
        for (int i3 = 0; i3 < childCount; i3++) {
            View childAt = viewPager.getChildAt(i3);
            WindowInsets windowInsetsB3 = n2.b();
            if (windowInsetsB3 != null) {
                WindowInsets windowInsetsA = AbstractC0013n.a(childAt, windowInsetsB3);
                if (windowInsetsA.equals(windowInsetsB3)) {
                    nC = n2;
                } else {
                    nC = N.c(windowInsetsA, childAt);
                }
            } else {
                nC = n2;
            }
            M m3 = nC.f494a;
            rect.left = Math.min(m3.g().f463a, rect.left);
            rect.top = Math.min(nC.a(), rect.top);
            rect.right = Math.min(m3.g().f465c, rect.right);
            rect.bottom = Math.min(m3.g().f466d, rect.bottom);
        }
        int i4 = rect.left;
        int i5 = rect.top;
        int i6 = rect.right;
        int i7 = rect.bottom;
        int i8 = Build.VERSION.SDK_INT;
        F e2 = i8 >= 30 ? new E(n2) : i8 >= 29 ? new D(n2) : new C(n2);
        e2.d(j.b.a(i4, i5, i6, i7));
        return e2.b();
    }

    public String toString() {
        switch (this.f8a) {
            case RequestCode.LOCATION /* 1 */:
                StringBuilder sb = new StringBuilder(128);
                sb.append("LoaderManager{");
                sb.append(Integer.toHexString(System.identityHashCode(this)));
                sb.append(" in ");
                E.a.a((FragmentActivity) this.f9b, sb);
                sb.append("}}");
                return sb.toString();
            default:
                return super.toString();
        }
    }

    public h(ViewPager viewPager) {
        this.f8a = 0;
        this.f10c = viewPager;
        this.f9b = new Rect();
    }
}
