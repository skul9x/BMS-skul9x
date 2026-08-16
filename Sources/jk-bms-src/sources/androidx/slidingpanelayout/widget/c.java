package androidx.slidingpanelayout.widget;

import android.view.View;
import android.view.ViewGroup;

/* JADX INFO: loaded from: classes.dex */
public final class c extends E.a {

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public final /* synthetic */ SlidingPaneLayout f268e;

    public c(SlidingPaneLayout slidingPaneLayout) {
        this.f268e = slidingPaneLayout;
    }

    @Override // E.a
    public final int h(View view, int i2) {
        SlidingPaneLayout slidingPaneLayout = this.f268e;
        d dVar = (d) slidingPaneLayout.f250g.getLayoutParams();
        if (!slidingPaneLayout.c()) {
            int paddingLeft = slidingPaneLayout.getPaddingLeft() + ((ViewGroup.MarginLayoutParams) dVar).leftMargin;
            return Math.min(Math.max(i2, paddingLeft), slidingPaneLayout.f253j + paddingLeft);
        }
        int width = slidingPaneLayout.getWidth() - (slidingPaneLayout.f250g.getWidth() + (slidingPaneLayout.getPaddingRight() + ((ViewGroup.MarginLayoutParams) dVar).rightMargin));
        return Math.max(Math.min(i2, width), width - slidingPaneLayout.f253j);
    }

    @Override // E.a
    public final int i(View view) {
        return view.getTop();
    }

    @Override // E.a
    public final int l(View view) {
        return this.f268e.f253j;
    }

    @Override // E.a
    public final void n(int i2, int i3) {
        SlidingPaneLayout slidingPaneLayout = this.f268e;
        slidingPaneLayout.f258o.c(slidingPaneLayout.f250g, i3);
    }

    @Override // E.a
    public final void q(View view) {
        SlidingPaneLayout slidingPaneLayout = this.f268e;
        int childCount = slidingPaneLayout.getChildCount();
        for (int i2 = 0; i2 < childCount; i2++) {
            View childAt = slidingPaneLayout.getChildAt(i2);
            if (childAt.getVisibility() == 4) {
                childAt.setVisibility(0);
            }
        }
    }

    @Override // E.a
    public final void r(int i2) {
        SlidingPaneLayout slidingPaneLayout = this.f268e;
        if (slidingPaneLayout.f258o.f649a == 0) {
            if (slidingPaneLayout.f251h != 0.0f) {
                slidingPaneLayout.sendAccessibilityEvent(32);
                slidingPaneLayout.f259p = true;
            } else {
                slidingPaneLayout.f(slidingPaneLayout.f250g);
                slidingPaneLayout.sendAccessibilityEvent(32);
                slidingPaneLayout.f259p = false;
            }
        }
    }

    @Override // E.a
    public final void s(View view, int i2) {
        SlidingPaneLayout slidingPaneLayout = this.f268e;
        if (slidingPaneLayout.f250g == null) {
            slidingPaneLayout.f251h = 0.0f;
        } else {
            boolean zC = slidingPaneLayout.c();
            d dVar = (d) slidingPaneLayout.f250g.getLayoutParams();
            int width = slidingPaneLayout.f250g.getWidth();
            if (zC) {
                i2 = (slidingPaneLayout.getWidth() - i2) - width;
            }
            float paddingRight = (i2 - ((zC ? slidingPaneLayout.getPaddingRight() : slidingPaneLayout.getPaddingLeft()) + (zC ? ((ViewGroup.MarginLayoutParams) dVar).rightMargin : ((ViewGroup.MarginLayoutParams) dVar).leftMargin))) / slidingPaneLayout.f253j;
            slidingPaneLayout.f251h = paddingRight;
            if (slidingPaneLayout.f255l != 0) {
                slidingPaneLayout.d(paddingRight);
            }
            if (dVar.f272c) {
                slidingPaneLayout.a(slidingPaneLayout.f250g, slidingPaneLayout.f251h, slidingPaneLayout.f244a);
            }
        }
        slidingPaneLayout.invalidate();
    }

    @Override // E.a
    public final void t(View view, float f2) {
        int paddingLeft;
        d dVar = (d) view.getLayoutParams();
        SlidingPaneLayout slidingPaneLayout = this.f268e;
        if (slidingPaneLayout.c()) {
            int paddingRight = slidingPaneLayout.getPaddingRight() + ((ViewGroup.MarginLayoutParams) dVar).rightMargin;
            if (f2 < 0.0f || (f2 == 0.0f && slidingPaneLayout.f251h > 0.5f)) {
                paddingRight += slidingPaneLayout.f253j;
            }
            paddingLeft = (slidingPaneLayout.getWidth() - paddingRight) - slidingPaneLayout.f250g.getWidth();
        } else {
            paddingLeft = ((ViewGroup.MarginLayoutParams) dVar).leftMargin + slidingPaneLayout.getPaddingLeft();
            if (f2 > 0.0f || (f2 == 0.0f && slidingPaneLayout.f251h > 0.5f)) {
                paddingLeft += slidingPaneLayout.f253j;
            }
        }
        slidingPaneLayout.f258o.s(paddingLeft, view.getTop());
        slidingPaneLayout.invalidate();
    }

    @Override // E.a
    public final boolean y(View view) {
        if (this.f268e.f254k) {
            return false;
        }
        return ((d) view.getLayoutParams()).f271b;
    }
}
