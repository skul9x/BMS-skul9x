package androidx.core.widget;

import android.util.SparseArray;
import android.view.View;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.fragment.app.i;
import androidx.fragment.app.l;
import androidx.profileinstaller.ProfileInstallReceiver;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Objects;
import m.InterfaceC0009j;
import m.N;
import m.x;

/* JADX INFO: loaded from: classes.dex */
public final class f implements InterfaceC0009j, v.f {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final Object f110a;

    public /* synthetic */ f(Object obj) {
        this.f110a = obj;
    }

    @Override // m.InterfaceC0009j
    public N a(View view, N n2) {
        CoordinatorLayout coordinatorLayout = (CoordinatorLayout) this.f110a;
        if (!Objects.equals(coordinatorLayout.f37j, n2)) {
            coordinatorLayout.f37j = n2;
            boolean z2 = n2.a() > 0;
            coordinatorLayout.f38k = z2;
            coordinatorLayout.setWillNotDraw(!z2 && coordinatorLayout.getBackground() == null);
            if (!n2.f494a.h()) {
                int childCount = coordinatorLayout.getChildCount();
                for (int i2 = 0; i2 < childCount; i2++) {
                    View childAt = coordinatorLayout.getChildAt(i2);
                    Field field = x.f528a;
                    if (childAt.getFitsSystemWindows()) {
                        ((f.c) childAt.getLayoutParams()).getClass();
                    }
                }
            }
            coordinatorLayout.requestLayout();
        }
        return n2;
    }

    @Override // v.f
    public void b(int i2, Serializable serializable) {
        if (i2 == 6 || i2 == 7 || i2 == 8) {
        }
        ((ProfileInstallReceiver) this.f110a).setResultCode(i2);
    }

    public void c(String str) {
        l lVar = (l) ((i) this.f110a).f213d;
        SparseArray sparseArray = lVar.f219d;
        if (sparseArray != null) {
            for (int size = sparseArray.size() - 1; size >= 0; size--) {
                if (lVar.f219d.valueAt(size) != null) {
                    throw new ClassCastException();
                }
            }
        }
    }

    public void d() {
        l lVar = (l) ((i) this.f110a).f213d;
        lVar.getClass();
        lVar.f226k = false;
        lVar.f227l = false;
        ArrayList arrayList = lVar.f218c;
        int size = arrayList.size();
        for (int i2 = 0; i2 < size; i2++) {
            if (arrayList.get(i2) != null) {
                throw new ClassCastException();
            }
        }
    }

    public f() {
        this.f110a = new LinkedHashMap();
    }
}
