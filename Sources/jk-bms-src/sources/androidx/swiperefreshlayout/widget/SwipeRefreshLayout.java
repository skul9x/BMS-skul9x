package androidx.swiperefreshlayout.widget;

import android.R;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.OvalShape;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.ListView;
import i.b;
import java.lang.reflect.Field;
import m.C0005f;
import m.C0008i;
import m.p;
import m.x;
import x.a;
import x.d;
import x.e;
import x.f;
import x.g;
import x.h;
import x.i;
import x.j;

/* JADX INFO: loaded from: classes.dex */
public class SwipeRefreshLayout extends ViewGroup {
    public static final int[] G = {R.attr.enabled};

    /* JADX INFO: renamed from: A, reason: collision with root package name */
    public h f274A;

    /* JADX INFO: renamed from: B, reason: collision with root package name */
    public h f275B;

    /* JADX INFO: renamed from: C, reason: collision with root package name */
    public int f276C;
    public final f D;

    /* JADX INFO: renamed from: E, reason: collision with root package name */
    public final g f277E;
    public final g F;

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public View f278a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public boolean f279b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public final int f280c;

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public float f281d;

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public float f282e;

    /* JADX INFO: renamed from: f, reason: collision with root package name */
    public final C0008i f283f;

    /* JADX INFO: renamed from: g, reason: collision with root package name */
    public final C0005f f284g;

    /* JADX INFO: renamed from: h, reason: collision with root package name */
    public final int[] f285h;

    /* JADX INFO: renamed from: i, reason: collision with root package name */
    public final int[] f286i;

    /* JADX INFO: renamed from: j, reason: collision with root package name */
    public boolean f287j;

    /* JADX INFO: renamed from: k, reason: collision with root package name */
    public final int f288k;

    /* JADX INFO: renamed from: l, reason: collision with root package name */
    public int f289l;

    /* JADX INFO: renamed from: m, reason: collision with root package name */
    public float f290m;

    /* JADX INFO: renamed from: n, reason: collision with root package name */
    public float f291n;

    /* JADX INFO: renamed from: o, reason: collision with root package name */
    public boolean f292o;

    /* JADX INFO: renamed from: p, reason: collision with root package name */
    public int f293p;

    /* JADX INFO: renamed from: q, reason: collision with root package name */
    public final DecelerateInterpolator f294q;

    /* JADX INFO: renamed from: r, reason: collision with root package name */
    public final a f295r;

    /* JADX INFO: renamed from: s, reason: collision with root package name */
    public int f296s;

    /* JADX INFO: renamed from: t, reason: collision with root package name */
    public int f297t;

    /* JADX INFO: renamed from: u, reason: collision with root package name */
    public final int f298u;

    /* JADX INFO: renamed from: v, reason: collision with root package name */
    public final int f299v;

    /* JADX INFO: renamed from: w, reason: collision with root package name */
    public int f300w;

    /* JADX INFO: renamed from: x, reason: collision with root package name */
    public final e f301x;
    public g y;

    /* JADX INFO: renamed from: z, reason: collision with root package name */
    public g f302z;

    public SwipeRefreshLayout(Context context) {
        this(context, null);
    }

    private void setColorViewAlpha(int i2) {
        this.f295r.getBackground().setAlpha(i2);
        this.f301x.setAlpha(i2);
    }

    public final boolean a() {
        View view = this.f278a;
        return view instanceof ListView ? ((ListView) view).canScrollList(-1) : view.canScrollVertically(-1);
    }

    public final void b() {
        if (this.f278a == null) {
            for (int i2 = 0; i2 < getChildCount(); i2++) {
                View childAt = getChildAt(i2);
                if (!childAt.equals(this.f295r)) {
                    this.f278a = childAt;
                    return;
                }
            }
        }
    }

    public final void c(float f2) {
        if (f2 > this.f281d) {
            g(true, true);
            return;
        }
        this.f279b = false;
        e eVar = this.f301x;
        d dVar = eVar.f766a;
        dVar.f746e = 0.0f;
        dVar.f747f = 0.0f;
        eVar.invalidateSelf();
        f fVar = new f(this, 1);
        this.f297t = this.f289l;
        g gVar = this.F;
        gVar.reset();
        gVar.setDuration(200L);
        gVar.setInterpolator(this.f294q);
        a aVar = this.f295r;
        aVar.f737a = fVar;
        aVar.clearAnimation();
        this.f295r.startAnimation(gVar);
        e eVar2 = this.f301x;
        d dVar2 = eVar2.f766a;
        if (dVar2.f755n) {
            dVar2.f755n = false;
        }
        eVar2.invalidateSelf();
    }

    public final void d(float f2) {
        h hVar;
        h hVar2;
        e eVar = this.f301x;
        d dVar = eVar.f766a;
        if (!dVar.f755n) {
            dVar.f755n = true;
        }
        eVar.invalidateSelf();
        float fMin = Math.min(1.0f, Math.abs(f2 / this.f281d));
        float fMax = (((float) Math.max(((double) fMin) - 0.4d, 0.0d)) * 5.0f) / 3.0f;
        float fAbs = Math.abs(f2) - this.f281d;
        int i2 = this.f300w;
        if (i2 <= 0) {
            i2 = this.f299v;
        }
        float f3 = i2;
        double dMax = Math.max(0.0f, Math.min(fAbs, f3 * 2.0f) / f3) / 4.0f;
        float fPow = ((float) (dMax - Math.pow(dMax, 2.0d))) * 2.0f;
        int i3 = this.f298u + ((int) ((f3 * fMin) + (f3 * fPow * 2.0f)));
        if (this.f295r.getVisibility() != 0) {
            this.f295r.setVisibility(0);
        }
        this.f295r.setScaleX(1.0f);
        this.f295r.setScaleY(1.0f);
        if (f2 < this.f281d) {
            if (this.f301x.f766a.f761t > 76 && ((hVar2 = this.f274A) == null || !hVar2.hasStarted() || hVar2.hasEnded())) {
                h hVar3 = new h(this, this.f301x.f766a.f761t, 76);
                hVar3.setDuration(300L);
                a aVar = this.f295r;
                aVar.f737a = null;
                aVar.clearAnimation();
                this.f295r.startAnimation(hVar3);
                this.f274A = hVar3;
            }
        } else if (this.f301x.f766a.f761t < 255 && ((hVar = this.f275B) == null || !hVar.hasStarted() || hVar.hasEnded())) {
            h hVar4 = new h(this, this.f301x.f766a.f761t, 255);
            hVar4.setDuration(300L);
            a aVar2 = this.f295r;
            aVar2.f737a = null;
            aVar2.clearAnimation();
            this.f295r.startAnimation(hVar4);
            this.f275B = hVar4;
        }
        e eVar2 = this.f301x;
        float fMin2 = Math.min(0.8f, fMax * 0.8f);
        d dVar2 = eVar2.f766a;
        dVar2.f746e = 0.0f;
        dVar2.f747f = fMin2;
        eVar2.invalidateSelf();
        e eVar3 = this.f301x;
        float fMin3 = Math.min(1.0f, fMax);
        d dVar3 = eVar3.f766a;
        if (fMin3 != dVar3.f757p) {
            dVar3.f757p = fMin3;
        }
        eVar3.invalidateSelf();
        e eVar4 = this.f301x;
        eVar4.f766a.f748g = ((fPow * 2.0f) + ((fMax * 0.4f) - 0.25f)) * 0.5f;
        eVar4.invalidateSelf();
        setTargetOffsetTopAndBottom(i3 - this.f289l);
    }

    @Override // android.view.View
    public final boolean dispatchNestedFling(float f2, float f3, boolean z2) {
        return this.f284g.a(f2, f3, z2);
    }

    @Override // android.view.View
    public final boolean dispatchNestedPreFling(float f2, float f3) {
        return this.f284g.b(f2, f3);
    }

    @Override // android.view.View
    public final boolean dispatchNestedPreScroll(int i2, int i3, int[] iArr, int[] iArr2) {
        return this.f284g.c(i2, i3, iArr, iArr2, 0);
    }

    @Override // android.view.View
    public final boolean dispatchNestedScroll(int i2, int i3, int i4, int i5, int[] iArr) {
        return this.f284g.d(i2, i3, i4, i5, iArr, 0, null);
    }

    public final void e(float f2) {
        int i2 = this.f297t;
        setTargetOffsetTopAndBottom((i2 + ((int) ((this.f298u - i2) * f2))) - this.f295r.getTop());
    }

    public final void f() {
        this.f295r.clearAnimation();
        this.f301x.stop();
        this.f295r.setVisibility(8);
        setColorViewAlpha(255);
        setTargetOffsetTopAndBottom(this.f298u - this.f289l);
        this.f289l = this.f295r.getTop();
    }

    public final void g(boolean z2, boolean z3) {
        if (this.f279b != z2) {
            b();
            this.f279b = z2;
            f fVar = this.D;
            if (!z2) {
                g gVar = new g(this, 1);
                this.f302z = gVar;
                gVar.setDuration(150L);
                a aVar = this.f295r;
                aVar.f737a = fVar;
                aVar.clearAnimation();
                this.f295r.startAnimation(this.f302z);
                return;
            }
            this.f297t = this.f289l;
            g gVar2 = this.f277E;
            gVar2.reset();
            gVar2.setDuration(200L);
            gVar2.setInterpolator(this.f294q);
            if (fVar != null) {
                this.f295r.f737a = fVar;
            }
            this.f295r.clearAnimation();
            this.f295r.startAnimation(gVar2);
        }
    }

    @Override // android.view.ViewGroup
    public final int getChildDrawingOrder(int i2, int i3) {
        int i4 = this.f296s;
        if (i4 < 0) {
            return i3;
        }
        if (i3 == i2 - 1) {
            return i4;
        }
        return i3 >= i4 ? i3 + 1 : i3;
    }

    @Override // android.view.ViewGroup
    public int getNestedScrollAxes() {
        C0008i c0008i = this.f283f;
        return c0008i.f514b | c0008i.f513a;
    }

    public int getProgressCircleDiameter() {
        return this.f276C;
    }

    public int getProgressViewEndOffset() {
        return this.f299v;
    }

    public int getProgressViewStartOffset() {
        return this.f298u;
    }

    public final void h(float f2) {
        float f3 = this.f291n;
        float f4 = f2 - f3;
        float f5 = this.f280c;
        if (f4 <= f5 || this.f292o) {
            return;
        }
        this.f290m = f3 + f5;
        this.f292o = true;
        this.f301x.setAlpha(76);
    }

    @Override // android.view.View
    public final boolean hasNestedScrollingParent() {
        return this.f284g.f(0);
    }

    @Override // android.view.View
    public final boolean isNestedScrollingEnabled() {
        return this.f284g.f511d;
    }

    @Override // android.view.ViewGroup, android.view.View
    public final void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        f();
    }

    /* JADX WARN: Code duplicated, block: B:33:0x0057  */
    @Override // android.view.ViewGroup
    public final boolean onInterceptTouchEvent(MotionEvent motionEvent) {
        int iFindPointerIndex;
        b();
        int actionMasked = motionEvent.getActionMasked();
        if (!isEnabled() || a() || this.f279b || this.f287j) {
            return false;
        }
        if (actionMasked == 0) {
            setTargetOffsetTopAndBottom(this.f298u - this.f295r.getTop());
            int pointerId = motionEvent.getPointerId(0);
            this.f293p = pointerId;
            this.f292o = false;
            int iFindPointerIndex2 = motionEvent.findPointerIndex(pointerId);
            if (iFindPointerIndex2 < 0) {
                return false;
            }
            this.f291n = motionEvent.getY(iFindPointerIndex2);
        } else if (actionMasked == 1) {
            this.f292o = false;
            this.f293p = -1;
        } else if (actionMasked == 2) {
            int i2 = this.f293p;
            if (i2 == -1 || (iFindPointerIndex = motionEvent.findPointerIndex(i2)) < 0) {
                return false;
            }
            h(motionEvent.getY(iFindPointerIndex));
        } else if (actionMasked == 3) {
            this.f292o = false;
            this.f293p = -1;
        } else if (actionMasked == 6) {
            int actionIndex = motionEvent.getActionIndex();
            if (motionEvent.getPointerId(actionIndex) == this.f293p) {
                this.f293p = motionEvent.getPointerId(actionIndex == 0 ? 1 : 0);
            }
        }
        return this.f292o;
    }

    @Override // android.view.ViewGroup, android.view.View
    public final void onLayout(boolean z2, int i2, int i3, int i4, int i5) {
        int measuredWidth = getMeasuredWidth();
        int measuredHeight = getMeasuredHeight();
        if (getChildCount() == 0) {
            return;
        }
        if (this.f278a == null) {
            b();
        }
        View view = this.f278a;
        if (view == null) {
            return;
        }
        int paddingLeft = getPaddingLeft();
        int paddingTop = getPaddingTop();
        view.layout(paddingLeft, paddingTop, ((measuredWidth - getPaddingLeft()) - getPaddingRight()) + paddingLeft, ((measuredHeight - getPaddingTop()) - getPaddingBottom()) + paddingTop);
        int measuredWidth2 = this.f295r.getMeasuredWidth();
        int measuredHeight2 = this.f295r.getMeasuredHeight();
        int i6 = measuredWidth / 2;
        int i7 = measuredWidth2 / 2;
        int i8 = this.f289l;
        this.f295r.layout(i6 - i7, i8, i6 + i7, measuredHeight2 + i8);
    }

    @Override // android.view.View
    public final void onMeasure(int i2, int i3) {
        super.onMeasure(i2, i3);
        if (this.f278a == null) {
            b();
        }
        View view = this.f278a;
        if (view == null) {
            return;
        }
        view.measure(View.MeasureSpec.makeMeasureSpec((getMeasuredWidth() - getPaddingLeft()) - getPaddingRight(), 1073741824), View.MeasureSpec.makeMeasureSpec((getMeasuredHeight() - getPaddingTop()) - getPaddingBottom(), 1073741824));
        this.f295r.measure(View.MeasureSpec.makeMeasureSpec(this.f276C, 1073741824), View.MeasureSpec.makeMeasureSpec(this.f276C, 1073741824));
        this.f296s = -1;
        for (int i4 = 0; i4 < getChildCount(); i4++) {
            if (getChildAt(i4) == this.f295r) {
                this.f296s = i4;
                return;
            }
        }
    }

    @Override // android.view.ViewGroup, android.view.ViewParent
    public final boolean onNestedFling(View view, float f2, float f3, boolean z2) {
        return this.f284g.a(f2, f3, z2);
    }

    @Override // android.view.ViewGroup, android.view.ViewParent
    public final boolean onNestedPreFling(View view, float f2, float f3) {
        return this.f284g.b(f2, f3);
    }

    @Override // android.view.ViewGroup, android.view.ViewParent
    public final void onNestedPreScroll(View view, int i2, int i3, int[] iArr) {
        if (i3 > 0) {
            float f2 = this.f282e;
            if (f2 > 0.0f) {
                float f3 = i3;
                if (f3 > f2) {
                    iArr[1] = i3 - ((int) f2);
                    this.f282e = 0.0f;
                } else {
                    this.f282e = f2 - f3;
                    iArr[1] = i3;
                }
                d(this.f282e);
            }
        }
        int i4 = i2 - iArr[0];
        int i5 = i3 - iArr[1];
        C0005f c0005f = this.f284g;
        int[] iArr2 = this.f285h;
        if (c0005f.c(i4, i5, iArr2, null, 0)) {
            iArr[0] = iArr[0] + iArr2[0];
            iArr[1] = iArr[1] + iArr2[1];
        }
    }

    @Override // android.view.ViewGroup, android.view.ViewParent
    public final void onNestedScroll(View view, int i2, int i3, int i4, int i5) {
        dispatchNestedScroll(i2, i3, i4, i5, this.f286i);
        int i6 = i5 + this.f286i[1];
        if (i6 >= 0 || a()) {
            return;
        }
        float fAbs = this.f282e + Math.abs(i6);
        this.f282e = fAbs;
        d(fAbs);
    }

    @Override // android.view.ViewGroup, android.view.ViewParent
    public final void onNestedScrollAccepted(View view, View view2, int i2) {
        this.f283f.f513a = i2;
        startNestedScroll(i2 & 2);
        this.f282e = 0.0f;
        this.f287j = true;
    }

    @Override // android.view.ViewGroup, android.view.ViewParent
    public final boolean onStartNestedScroll(View view, View view2, int i2) {
        return (!isEnabled() || this.f279b || (i2 & 2) == 0) ? false : true;
    }

    @Override // android.view.ViewGroup, android.view.ViewParent
    public final void onStopNestedScroll(View view) {
        this.f283f.f513a = 0;
        this.f287j = false;
        float f2 = this.f282e;
        if (f2 > 0.0f) {
            c(f2);
            this.f282e = 0.0f;
        }
        stopNestedScroll();
    }

    @Override // android.view.View
    public final boolean onTouchEvent(MotionEvent motionEvent) {
        int actionMasked = motionEvent.getActionMasked();
        if (!isEnabled() || a() || this.f279b || this.f287j) {
            return false;
        }
        if (actionMasked == 0) {
            this.f293p = motionEvent.getPointerId(0);
            this.f292o = false;
        } else {
            if (actionMasked == 1) {
                int iFindPointerIndex = motionEvent.findPointerIndex(this.f293p);
                if (iFindPointerIndex < 0) {
                    return false;
                }
                if (this.f292o) {
                    float y = (motionEvent.getY(iFindPointerIndex) - this.f290m) * 0.5f;
                    this.f292o = false;
                    c(y);
                }
                this.f293p = -1;
                return false;
            }
            if (actionMasked == 2) {
                int iFindPointerIndex2 = motionEvent.findPointerIndex(this.f293p);
                if (iFindPointerIndex2 < 0) {
                    return false;
                }
                float y2 = motionEvent.getY(iFindPointerIndex2);
                h(y2);
                if (this.f292o) {
                    float f2 = (y2 - this.f290m) * 0.5f;
                    if (f2 <= 0.0f) {
                        return false;
                    }
                    d(f2);
                }
            } else {
                if (actionMasked == 3) {
                    return false;
                }
                if (actionMasked == 5) {
                    int actionIndex = motionEvent.getActionIndex();
                    if (actionIndex < 0) {
                        return false;
                    }
                    this.f293p = motionEvent.getPointerId(actionIndex);
                } else if (actionMasked == 6) {
                    int actionIndex2 = motionEvent.getActionIndex();
                    if (motionEvent.getPointerId(actionIndex2) == this.f293p) {
                        this.f293p = motionEvent.getPointerId(actionIndex2 == 0 ? 1 : 0);
                    }
                }
            }
        }
        return true;
    }

    @Override // android.view.ViewGroup, android.view.ViewParent
    public final void requestDisallowInterceptTouchEvent(boolean z2) {
        View view = this.f278a;
        if (view != null) {
            Field field = x.f528a;
            if (!p.p(view)) {
                return;
            }
        }
        super.requestDisallowInterceptTouchEvent(z2);
    }

    public void setAnimationProgress(float f2) {
        this.f295r.setScaleX(f2);
        this.f295r.setScaleY(f2);
    }

    @Deprecated
    public void setColorScheme(int... iArr) {
        setColorSchemeResources(iArr);
    }

    public void setColorSchemeColors(int... iArr) {
        b();
        e eVar = this.f301x;
        d dVar = eVar.f766a;
        dVar.f750i = iArr;
        dVar.a(0);
        dVar.a(0);
        eVar.invalidateSelf();
    }

    public void setColorSchemeResources(int... iArr) {
        Context context = getContext();
        int[] iArr2 = new int[iArr.length];
        for (int i2 = 0; i2 < iArr.length; i2++) {
            iArr2[i2] = b.a(context, iArr[i2]);
        }
        setColorSchemeColors(iArr2);
    }

    public void setDistanceToTriggerSync(int i2) {
        this.f281d = i2;
    }

    @Override // android.view.View
    public void setEnabled(boolean z2) {
        super.setEnabled(z2);
        if (z2) {
            return;
        }
        f();
    }

    @Override // android.view.View
    public void setNestedScrollingEnabled(boolean z2) {
        C0005f c0005f = this.f284g;
        if (c0005f.f511d) {
            Field field = x.f528a;
            p.z(c0005f.f510c);
        }
        c0005f.f511d = z2;
    }

    @Deprecated
    public void setProgressBackgroundColor(int i2) {
        setProgressBackgroundColorSchemeResource(i2);
    }

    public void setProgressBackgroundColorSchemeColor(int i2) {
        this.f295r.setBackgroundColor(i2);
    }

    public void setProgressBackgroundColorSchemeResource(int i2) {
        setProgressBackgroundColorSchemeColor(b.a(getContext(), i2));
    }

    public void setRefreshing(boolean z2) {
        if (!z2 || this.f279b == z2) {
            g(z2, false);
            return;
        }
        this.f279b = z2;
        setTargetOffsetTopAndBottom((this.f299v + this.f298u) - this.f289l);
        f fVar = this.D;
        this.f295r.setVisibility(0);
        this.f301x.setAlpha(255);
        g gVar = new g(this, 0);
        this.y = gVar;
        gVar.setDuration(this.f288k);
        if (fVar != null) {
            this.f295r.f737a = fVar;
        }
        this.f295r.clearAnimation();
        this.f295r.startAnimation(this.y);
    }

    public void setSize(int i2) {
        if (i2 == 0 || i2 == 1) {
            DisplayMetrics displayMetrics = getResources().getDisplayMetrics();
            if (i2 == 0) {
                this.f276C = (int) (displayMetrics.density * 56.0f);
            } else {
                this.f276C = (int) (displayMetrics.density * 40.0f);
            }
            this.f295r.setImageDrawable(null);
            this.f301x.c(i2);
            this.f295r.setImageDrawable(this.f301x);
        }
    }

    public void setSlingshotDistance(int i2) {
        this.f300w = i2;
    }

    public void setTargetOffsetTopAndBottom(int i2) {
        a aVar = this.f295r;
        aVar.bringToFront();
        Field field = x.f528a;
        aVar.offsetTopAndBottom(i2);
        this.f289l = aVar.getTop();
    }

    @Override // android.view.View
    public final boolean startNestedScroll(int i2) {
        return this.f284g.g(i2, 0);
    }

    @Override // android.view.View
    public final void stopNestedScroll() {
        this.f284g.h(0);
    }

    public SwipeRefreshLayout(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.f279b = false;
        this.f281d = -1.0f;
        this.f285h = new int[2];
        this.f286i = new int[2];
        this.f293p = -1;
        this.f296s = -1;
        this.D = new f(this, 0);
        this.f277E = new g(this, 2);
        this.F = new g(this, 3);
        this.f280c = ViewConfiguration.get(context).getScaledTouchSlop();
        this.f288k = getResources().getInteger(R.integer.config_mediumAnimTime);
        setWillNotDraw(false);
        this.f294q = new DecelerateInterpolator(2.0f);
        DisplayMetrics displayMetrics = getResources().getDisplayMetrics();
        this.f276C = (int) (displayMetrics.density * 40.0f);
        a aVar = new a(getContext());
        float f2 = aVar.getContext().getResources().getDisplayMetrics().density;
        ShapeDrawable shapeDrawable = new ShapeDrawable(new OvalShape());
        Field field = x.f528a;
        p.s(aVar, f2 * 4.0f);
        shapeDrawable.getPaint().setColor(-328966);
        aVar.setBackground(shapeDrawable);
        this.f295r = aVar;
        e eVar = new e(getContext());
        this.f301x = eVar;
        eVar.c(1);
        this.f295r.setImageDrawable(this.f301x);
        this.f295r.setVisibility(8);
        addView(this.f295r);
        setChildrenDrawingOrderEnabled(true);
        int i2 = (int) (displayMetrics.density * 64.0f);
        this.f299v = i2;
        this.f281d = i2;
        this.f283f = new C0008i();
        this.f284g = new C0005f(this);
        setNestedScrollingEnabled(true);
        int i3 = -this.f276C;
        this.f289l = i3;
        this.f298u = i3;
        e(1.0f);
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, G);
        setEnabled(typedArrayObtainStyledAttributes.getBoolean(0, true));
        typedArrayObtainStyledAttributes.recycle();
    }

    public void setOnChildScrollUpCallback(i iVar) {
    }

    public void setOnRefreshListener(j jVar) {
    }
}
