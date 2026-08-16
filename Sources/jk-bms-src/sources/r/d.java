package r;

import A.g;
import android.view.View;
import androidx.drawerlayout.widget.DrawerLayout;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public final class d extends E.a {

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public final int f675e;

    /* JADX INFO: renamed from: f, reason: collision with root package name */
    public q.a f676f;

    /* JADX INFO: renamed from: g, reason: collision with root package name */
    public final g f677g = new g(this, 3);

    /* JADX INFO: renamed from: h, reason: collision with root package name */
    public final /* synthetic */ DrawerLayout f678h;

    public d(DrawerLayout drawerLayout, int i2) {
        this.f678h = drawerLayout;
        this.f675e = i2;
    }

    @Override // E.a
    public final int h(View view, int i2) {
        DrawerLayout drawerLayout = this.f678h;
        if (drawerLayout.a(view, 3)) {
            return Math.max(-view.getWidth(), Math.min(i2, 0));
        }
        int width = drawerLayout.getWidth();
        return Math.max(width - view.getWidth(), Math.min(i2, width));
    }

    @Override // E.a
    public final int i(View view) {
        return view.getTop();
    }

    @Override // E.a
    public final int l(View view) {
        this.f678h.getClass();
        if (DrawerLayout.j(view)) {
            return view.getWidth();
        }
        return 0;
    }

    @Override // E.a
    public final void n(int i2, int i3) {
        int i4 = i2 & 1;
        DrawerLayout drawerLayout = this.f678h;
        View viewD = i4 == 1 ? drawerLayout.d(3) : drawerLayout.d(5);
        if (viewD == null || drawerLayout.g(viewD) != 0) {
            return;
        }
        this.f676f.c(viewD, i3);
    }

    @Override // E.a
    public final void o() {
        this.f678h.postDelayed(this.f677g, 160L);
    }

    @Override // E.a
    public final void q(View view) {
        ((c) view.getLayoutParams()).f673c = false;
        int i2 = this.f675e == 3 ? 5 : 3;
        DrawerLayout drawerLayout = this.f678h;
        View viewD = drawerLayout.d(i2);
        if (viewD != null) {
            drawerLayout.b(viewD);
        }
    }

    @Override // E.a
    public final void r(int i2) {
        int i3;
        int size;
        int size2;
        View rootView;
        int size3;
        View view = this.f676f.f667s;
        DrawerLayout drawerLayout = this.f678h;
        int i4 = drawerLayout.f120f.f649a;
        int i5 = drawerLayout.f121g.f649a;
        if (i4 == 1 || i5 == 1) {
            i3 = 1;
        } else {
            i3 = 2;
            if (i4 != 2 && i5 != 2) {
                i3 = 0;
            }
        }
        if (view != null && i2 == 0) {
            float f2 = ((c) view.getLayoutParams()).f672b;
            if (f2 == 0.0f) {
                c cVar = (c) view.getLayoutParams();
                if ((cVar.f674d & 1) == 1) {
                    cVar.f674d = 0;
                    ArrayList arrayList = drawerLayout.f132r;
                    if (arrayList != null && (size3 = arrayList.size() - 1) >= 0) {
                        drawerLayout.f132r.get(size3).getClass();
                        throw new ClassCastException();
                    }
                    drawerLayout.n(view, false);
                    if (drawerLayout.hasWindowFocus() && (rootView = drawerLayout.getRootView()) != null) {
                        rootView.sendAccessibilityEvent(32);
                    }
                }
            } else if (f2 == 1.0f) {
                c cVar2 = (c) view.getLayoutParams();
                if ((cVar2.f674d & 1) == 0) {
                    cVar2.f674d = 1;
                    ArrayList arrayList2 = drawerLayout.f132r;
                    if (arrayList2 != null && (size2 = arrayList2.size() - 1) >= 0) {
                        drawerLayout.f132r.get(size2).getClass();
                        throw new ClassCastException();
                    }
                    drawerLayout.n(view, true);
                    if (drawerLayout.hasWindowFocus()) {
                        drawerLayout.sendAccessibilityEvent(32);
                    }
                }
            }
        }
        if (i3 != drawerLayout.f124j) {
            drawerLayout.f124j = i3;
            ArrayList arrayList3 = drawerLayout.f132r;
            if (arrayList3 == null || (size = arrayList3.size() - 1) < 0) {
                return;
            }
            drawerLayout.f132r.get(size).getClass();
            throw new ClassCastException();
        }
    }

    @Override // E.a
    public final void s(View view, int i2) {
        int width = view.getWidth();
        DrawerLayout drawerLayout = this.f678h;
        float width2 = (drawerLayout.a(view, 3) ? i2 + width : drawerLayout.getWidth() - i2) / width;
        drawerLayout.m(view, width2);
        view.setVisibility(width2 == 0.0f ? 4 : 0);
        drawerLayout.invalidate();
    }

    @Override // E.a
    public final void t(View view, float f2) {
        int i2;
        DrawerLayout drawerLayout = this.f678h;
        drawerLayout.getClass();
        float f3 = ((c) view.getLayoutParams()).f672b;
        int width = view.getWidth();
        if (drawerLayout.a(view, 3)) {
            i2 = (f2 > 0.0f || (f2 == 0.0f && f3 > 0.5f)) ? 0 : -width;
        } else {
            int width2 = drawerLayout.getWidth();
            if (f2 < 0.0f || (f2 == 0.0f && f3 > 0.5f)) {
                width2 -= width;
            }
            i2 = width2;
        }
        this.f676f.s(i2, view.getTop());
        drawerLayout.invalidate();
    }

    @Override // E.a
    public final boolean y(View view) {
        DrawerLayout drawerLayout = this.f678h;
        drawerLayout.getClass();
        return DrawerLayout.j(view) && drawerLayout.a(view, this.f675e) && drawerLayout.g(view) == 0;
    }
}
