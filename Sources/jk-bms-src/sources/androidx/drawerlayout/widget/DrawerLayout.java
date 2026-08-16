package androidx.drawerlayout.widget;

import A.l;
import android.R;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Parcel;
import android.os.Parcelable;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import androidx.customview.view.AbsSavedState;
import java.lang.reflect.Field;
import java.util.ArrayList;
import m.p;
import m.x;
import r.b;
import r.c;
import r.d;

/* JADX INFO: loaded from: classes.dex */
public class DrawerLayout extends ViewGroup {

    /* JADX INFO: renamed from: A, reason: collision with root package name */
    public static final int[] f113A = {R.attr.colorPrimaryDark};

    /* JADX INFO: renamed from: B, reason: collision with root package name */
    public static final int[] f114B = {R.attr.layout_gravity};

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public float f115a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final int f116b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public int f117c;

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public float f118d;

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public final Paint f119e;

    /* JADX INFO: renamed from: f, reason: collision with root package name */
    public final q.a f120f;

    /* JADX INFO: renamed from: g, reason: collision with root package name */
    public final q.a f121g;

    /* JADX INFO: renamed from: h, reason: collision with root package name */
    public final d f122h;

    /* JADX INFO: renamed from: i, reason: collision with root package name */
    public final d f123i;

    /* JADX INFO: renamed from: j, reason: collision with root package name */
    public int f124j;

    /* JADX INFO: renamed from: k, reason: collision with root package name */
    public boolean f125k;

    /* JADX INFO: renamed from: l, reason: collision with root package name */
    public boolean f126l;

    /* JADX INFO: renamed from: m, reason: collision with root package name */
    public int f127m;

    /* JADX INFO: renamed from: n, reason: collision with root package name */
    public int f128n;

    /* JADX INFO: renamed from: o, reason: collision with root package name */
    public int f129o;

    /* JADX INFO: renamed from: p, reason: collision with root package name */
    public int f130p;

    /* JADX INFO: renamed from: q, reason: collision with root package name */
    public boolean f131q;

    /* JADX INFO: renamed from: r, reason: collision with root package name */
    public ArrayList f132r;

    /* JADX INFO: renamed from: s, reason: collision with root package name */
    public float f133s;

    /* JADX INFO: renamed from: t, reason: collision with root package name */
    public float f134t;

    /* JADX INFO: renamed from: u, reason: collision with root package name */
    public Drawable f135u;

    /* JADX INFO: renamed from: v, reason: collision with root package name */
    public WindowInsets f136v;

    /* JADX INFO: renamed from: w, reason: collision with root package name */
    public boolean f137w;

    /* JADX INFO: renamed from: x, reason: collision with root package name */
    public final ArrayList f138x;
    public Rect y;

    /* JADX INFO: renamed from: z, reason: collision with root package name */
    public Matrix f139z;

    public static class SavedState extends AbsSavedState {
        public static final Parcelable.Creator<SavedState> CREATOR = new a();

        /* JADX INFO: renamed from: c, reason: collision with root package name */
        public int f140c;

        /* JADX INFO: renamed from: d, reason: collision with root package name */
        public int f141d;

        /* JADX INFO: renamed from: e, reason: collision with root package name */
        public int f142e;

        /* JADX INFO: renamed from: f, reason: collision with root package name */
        public int f143f;

        /* JADX INFO: renamed from: g, reason: collision with root package name */
        public int f144g;

        public SavedState(Parcel parcel, ClassLoader classLoader) {
            super(parcel, classLoader);
            this.f140c = 0;
            this.f140c = parcel.readInt();
            this.f141d = parcel.readInt();
            this.f142e = parcel.readInt();
            this.f143f = parcel.readInt();
            this.f144g = parcel.readInt();
        }

        @Override // androidx.customview.view.AbsSavedState, android.os.Parcelable
        public final void writeToParcel(Parcel parcel, int i2) {
            super.writeToParcel(parcel, i2);
            parcel.writeInt(this.f140c);
            parcel.writeInt(this.f141d);
            parcel.writeInt(this.f142e);
            parcel.writeInt(this.f143f);
            parcel.writeInt(this.f144g);
        }
    }

    public DrawerLayout(Context context) {
        this(context, null);
    }

    public static boolean i(View view) {
        return ((c) view.getLayoutParams()).f671a == 0;
    }

    public static boolean j(View view) {
        int i2 = ((c) view.getLayoutParams()).f671a;
        Field field = x.f528a;
        int absoluteGravity = Gravity.getAbsoluteGravity(i2, view.getLayoutDirection());
        return ((absoluteGravity & 3) == 0 && (absoluteGravity & 5) == 0) ? false : true;
    }

    public final boolean a(View view, int i2) {
        return (h(view) & i2) == i2;
    }

    @Override // android.view.ViewGroup, android.view.View
    public final void addFocusables(ArrayList arrayList, int i2, int i3) {
        if (getDescendantFocusability() == 393216) {
            return;
        }
        int childCount = getChildCount();
        int i4 = 0;
        boolean z2 = false;
        while (true) {
            ArrayList arrayList2 = this.f138x;
            if (i4 >= childCount) {
                if (!z2) {
                    int size = arrayList2.size();
                    for (int i5 = 0; i5 < size; i5++) {
                        View view = (View) arrayList2.get(i5);
                        if (view.getVisibility() == 0) {
                            view.addFocusables(arrayList, i2, i3);
                        }
                    }
                }
                arrayList2.clear();
                return;
            }
            View childAt = getChildAt(i4);
            if (!j(childAt)) {
                arrayList2.add(childAt);
            } else {
                if (!j(childAt)) {
                    throw new IllegalArgumentException("View " + childAt + " is not a drawer");
                }
                if ((((c) childAt.getLayoutParams()).f674d & 1) == 1) {
                    childAt.addFocusables(arrayList, i2, i3);
                    z2 = true;
                }
            }
            i4++;
        }
    }

    @Override // android.view.ViewGroup
    public final void addView(View view, int i2, ViewGroup.LayoutParams layoutParams) {
        super.addView(view, i2, layoutParams);
        if (e() != null || j(view)) {
            Field field = x.f528a;
            view.setImportantForAccessibility(4);
        } else {
            Field field2 = x.f528a;
            view.setImportantForAccessibility(1);
        }
    }

    public final void b(View view) {
        if (!j(view)) {
            throw new IllegalArgumentException("View " + view + " is not a sliding drawer");
        }
        c cVar = (c) view.getLayoutParams();
        if (this.f126l) {
            cVar.f672b = 0.0f;
            cVar.f674d = 0;
        } else {
            cVar.f674d |= 4;
            if (a(view, 3)) {
                this.f120f.u(view, -view.getWidth(), view.getTop());
            } else {
                this.f121g.u(view, getWidth(), view.getTop());
            }
        }
        invalidate();
    }

    public final void c(boolean z2) {
        int childCount = getChildCount();
        boolean zU = false;
        for (int i2 = 0; i2 < childCount; i2++) {
            View childAt = getChildAt(i2);
            c cVar = (c) childAt.getLayoutParams();
            if (j(childAt) && (!z2 || cVar.f673c)) {
                zU |= a(childAt, 3) ? this.f120f.u(childAt, -childAt.getWidth(), childAt.getTop()) : this.f121g.u(childAt, getWidth(), childAt.getTop());
                cVar.f673c = false;
            }
        }
        d dVar = this.f122h;
        dVar.f678h.removeCallbacks(dVar.f677g);
        d dVar2 = this.f123i;
        dVar2.f678h.removeCallbacks(dVar2.f677g);
        if (zU) {
            invalidate();
        }
    }

    @Override // android.view.ViewGroup
    public final boolean checkLayoutParams(ViewGroup.LayoutParams layoutParams) {
        return (layoutParams instanceof c) && super.checkLayoutParams(layoutParams);
    }

    @Override // android.view.View
    public final void computeScroll() {
        int childCount = getChildCount();
        float fMax = 0.0f;
        for (int i2 = 0; i2 < childCount; i2++) {
            fMax = Math.max(fMax, ((c) getChildAt(i2).getLayoutParams()).f672b);
        }
        this.f118d = fMax;
        boolean zH = this.f120f.h();
        boolean zH2 = this.f121g.h();
        if (zH || zH2) {
            Field field = x.f528a;
            postInvalidateOnAnimation();
        }
    }

    public final View d(int i2) {
        Field field = x.f528a;
        int absoluteGravity = Gravity.getAbsoluteGravity(i2, getLayoutDirection()) & 7;
        int childCount = getChildCount();
        for (int i3 = 0; i3 < childCount; i3++) {
            View childAt = getChildAt(i3);
            if ((h(childAt) & 7) == absoluteGravity) {
                return childAt;
            }
        }
        return null;
    }

    @Override // android.view.View
    public final boolean dispatchGenericMotionEvent(MotionEvent motionEvent) {
        boolean zDispatchGenericMotionEvent;
        if ((motionEvent.getSource() & 2) == 0 || motionEvent.getAction() == 10 || this.f118d <= 0.0f) {
            return super.dispatchGenericMotionEvent(motionEvent);
        }
        int childCount = getChildCount();
        if (childCount == 0) {
            return false;
        }
        float x2 = motionEvent.getX();
        float y = motionEvent.getY();
        for (int i2 = childCount - 1; i2 >= 0; i2--) {
            View childAt = getChildAt(i2);
            if (this.y == null) {
                this.y = new Rect();
            }
            childAt.getHitRect(this.y);
            if (this.y.contains((int) x2, (int) y) && !i(childAt)) {
                if (childAt.getMatrix().isIdentity()) {
                    float scrollX = getScrollX() - childAt.getLeft();
                    float scrollY = getScrollY() - childAt.getTop();
                    motionEvent.offsetLocation(scrollX, scrollY);
                    zDispatchGenericMotionEvent = childAt.dispatchGenericMotionEvent(motionEvent);
                    motionEvent.offsetLocation(-scrollX, -scrollY);
                } else {
                    float scrollX2 = getScrollX() - childAt.getLeft();
                    float scrollY2 = getScrollY() - childAt.getTop();
                    MotionEvent motionEventObtain = MotionEvent.obtain(motionEvent);
                    motionEventObtain.offsetLocation(scrollX2, scrollY2);
                    Matrix matrix = childAt.getMatrix();
                    if (!matrix.isIdentity()) {
                        if (this.f139z == null) {
                            this.f139z = new Matrix();
                        }
                        matrix.invert(this.f139z);
                        motionEventObtain.transform(this.f139z);
                    }
                    zDispatchGenericMotionEvent = childAt.dispatchGenericMotionEvent(motionEventObtain);
                    motionEventObtain.recycle();
                }
                if (zDispatchGenericMotionEvent) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override // android.view.ViewGroup
    public final boolean drawChild(Canvas canvas, View view, long j2) {
        Drawable background;
        int height = getHeight();
        boolean zI = i(view);
        int width = getWidth();
        int iSave = canvas.save();
        int i2 = 0;
        if (zI) {
            int childCount = getChildCount();
            int i3 = 0;
            for (int i4 = 0; i4 < childCount; i4++) {
                View childAt = getChildAt(i4);
                if (childAt != view && childAt.getVisibility() == 0 && (background = childAt.getBackground()) != null && background.getOpacity() == -1 && j(childAt) && childAt.getHeight() >= height) {
                    if (a(childAt, 3)) {
                        int right = childAt.getRight();
                        if (right > i3) {
                            i3 = right;
                        }
                    } else {
                        int left = childAt.getLeft();
                        if (left < width) {
                            width = left;
                        }
                    }
                }
            }
            canvas.clipRect(i3, 0, width, getHeight());
            i2 = i3;
        }
        boolean zDrawChild = super.drawChild(canvas, view, j2);
        canvas.restoreToCount(iSave);
        float f2 = this.f118d;
        if (f2 > 0.0f && zI) {
            int i5 = this.f117c;
            Paint paint = this.f119e;
            paint.setColor((((int) ((((-16777216) & i5) >>> 24) * f2)) << 24) | (i5 & 16777215));
            canvas.drawRect(i2, 0.0f, width, getHeight(), paint);
        }
        return zDrawChild;
    }

    public final View e() {
        int childCount = getChildCount();
        for (int i2 = 0; i2 < childCount; i2++) {
            View childAt = getChildAt(i2);
            if ((((c) childAt.getLayoutParams()).f674d & 1) == 1) {
                return childAt;
            }
        }
        return null;
    }

    public final View f() {
        int childCount = getChildCount();
        for (int i2 = 0; i2 < childCount; i2++) {
            View childAt = getChildAt(i2);
            if (j(childAt)) {
                if (!j(childAt)) {
                    throw new IllegalArgumentException("View " + childAt + " is not a drawer");
                }
                if (((c) childAt.getLayoutParams()).f672b > 0.0f) {
                    return childAt;
                }
            }
        }
        return null;
    }

    public final int g(View view) {
        if (!j(view)) {
            throw new IllegalArgumentException("View " + view + " is not a drawer");
        }
        int i2 = ((c) view.getLayoutParams()).f671a;
        Field field = x.f528a;
        int layoutDirection = getLayoutDirection();
        if (i2 == 3) {
            int i3 = this.f127m;
            if (i3 != 3) {
                return i3;
            }
            int i4 = layoutDirection == 0 ? this.f129o : this.f130p;
            if (i4 != 3) {
                return i4;
            }
        } else if (i2 == 5) {
            int i5 = this.f128n;
            if (i5 != 3) {
                return i5;
            }
            int i6 = layoutDirection == 0 ? this.f130p : this.f129o;
            if (i6 != 3) {
                return i6;
            }
        } else if (i2 == 8388611) {
            int i7 = this.f129o;
            if (i7 != 3) {
                return i7;
            }
            int i8 = layoutDirection == 0 ? this.f127m : this.f128n;
            if (i8 != 3) {
                return i8;
            }
        } else if (i2 == 8388613) {
            int i9 = this.f130p;
            if (i9 != 3) {
                return i9;
            }
            int i10 = layoutDirection == 0 ? this.f128n : this.f127m;
            if (i10 != 3) {
                return i10;
            }
        }
        return 0;
    }

    @Override // android.view.ViewGroup
    public final ViewGroup.LayoutParams generateDefaultLayoutParams() {
        c cVar = new c(-1, -1);
        cVar.f671a = 0;
        return cVar;
    }

    @Override // android.view.ViewGroup
    public final ViewGroup.LayoutParams generateLayoutParams(ViewGroup.LayoutParams layoutParams) {
        if (layoutParams instanceof c) {
            c cVar = (c) layoutParams;
            c cVar2 = new c(cVar);
            cVar2.f671a = 0;
            cVar2.f671a = cVar.f671a;
            return cVar2;
        }
        if (layoutParams instanceof ViewGroup.MarginLayoutParams) {
            c cVar3 = new c((ViewGroup.MarginLayoutParams) layoutParams);
            cVar3.f671a = 0;
            return cVar3;
        }
        c cVar4 = new c(layoutParams);
        cVar4.f671a = 0;
        return cVar4;
    }

    public float getDrawerElevation() {
        return this.f115a;
    }

    public Drawable getStatusBarBackgroundDrawable() {
        return this.f135u;
    }

    public final int h(View view) {
        int i2 = ((c) view.getLayoutParams()).f671a;
        Field field = x.f528a;
        return Gravity.getAbsoluteGravity(i2, getLayoutDirection());
    }

    public final void k(View view) {
        if (!j(view)) {
            throw new IllegalArgumentException("View " + view + " is not a sliding drawer");
        }
        c cVar = (c) view.getLayoutParams();
        if (this.f126l) {
            cVar.f672b = 1.0f;
            cVar.f674d = 1;
            n(view, true);
        } else {
            cVar.f674d |= 2;
            if (a(view, 3)) {
                this.f120f.u(view, 0, view.getTop());
            } else {
                this.f121g.u(view, getWidth() - view.getWidth(), view.getTop());
            }
        }
        invalidate();
    }

    public final void l(int i2, int i3) {
        View viewD;
        Field field = x.f528a;
        int absoluteGravity = Gravity.getAbsoluteGravity(i3, getLayoutDirection());
        if (i3 == 3) {
            this.f127m = i2;
        } else if (i3 == 5) {
            this.f128n = i2;
        } else if (i3 == 8388611) {
            this.f129o = i2;
        } else if (i3 == 8388613) {
            this.f130p = i2;
        }
        if (i2 != 0) {
            (absoluteGravity == 3 ? this.f120f : this.f121g).b();
        }
        if (i2 != 1) {
            if (i2 == 2 && (viewD = d(absoluteGravity)) != null) {
                k(viewD);
                return;
            }
            return;
        }
        View viewD2 = d(absoluteGravity);
        if (viewD2 != null) {
            b(viewD2);
        }
    }

    public final void m(View view, float f2) {
        int size;
        c cVar = (c) view.getLayoutParams();
        if (f2 == cVar.f672b) {
            return;
        }
        cVar.f672b = f2;
        ArrayList arrayList = this.f132r;
        if (arrayList == null || (size = arrayList.size() - 1) < 0) {
            return;
        }
        this.f132r.get(size).getClass();
        throw new ClassCastException();
    }

    public final void n(View view, boolean z2) {
        int childCount = getChildCount();
        for (int i2 = 0; i2 < childCount; i2++) {
            View childAt = getChildAt(i2);
            if ((z2 || j(childAt)) && !(z2 && childAt == view)) {
                Field field = x.f528a;
                childAt.setImportantForAccessibility(4);
            } else {
                Field field2 = x.f528a;
                childAt.setImportantForAccessibility(1);
            }
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    public final void onAttachedToWindow() {
        super.onAttachedToWindow();
        this.f126l = true;
    }

    @Override // android.view.ViewGroup, android.view.View
    public final void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        this.f126l = true;
    }

    @Override // android.view.View
    public final void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (!this.f137w || this.f135u == null) {
            return;
        }
        WindowInsets windowInsets = this.f136v;
        int systemWindowInsetTop = windowInsets != null ? windowInsets.getSystemWindowInsetTop() : 0;
        if (systemWindowInsetTop > 0) {
            this.f135u.setBounds(0, 0, getWidth(), systemWindowInsetTop);
            this.f135u.draw(canvas);
        }
    }

    /* JADX WARN: Code duplicated, block: B:18:0x005e  */
    @Override // android.view.ViewGroup
    public final boolean onInterceptTouchEvent(MotionEvent motionEvent) {
        boolean z2;
        View viewJ;
        int actionMasked = motionEvent.getActionMasked();
        q.a aVar = this.f120f;
        boolean zT = aVar.t(motionEvent) | this.f121g.t(motionEvent);
        if (actionMasked != 0) {
            if (actionMasked == 1) {
                c(true);
                this.f131q = false;
            } else if (actionMasked == 2) {
                int length = aVar.f652d.length;
                for (int i2 = 0; i2 < length; i2++) {
                    if ((aVar.f659k & (1 << i2)) != 0) {
                        float f2 = aVar.f654f[i2] - aVar.f652d[i2];
                        float f3 = aVar.f655g[i2] - aVar.f653e[i2];
                        float f4 = (f3 * f3) + (f2 * f2);
                        int i3 = aVar.f650b;
                        if (f4 > i3 * i3) {
                            d dVar = this.f122h;
                            dVar.f678h.removeCallbacks(dVar.f677g);
                            d dVar2 = this.f123i;
                            dVar2.f678h.removeCallbacks(dVar2.f677g);
                            break;
                        }
                    }
                }
            } else if (actionMasked == 3) {
                c(true);
                this.f131q = false;
            }
            z2 = false;
        } else {
            float x2 = motionEvent.getX();
            float y = motionEvent.getY();
            this.f133s = x2;
            this.f134t = y;
            z2 = this.f118d > 0.0f && (viewJ = aVar.j((int) x2, (int) y)) != null && i(viewJ);
            this.f131q = false;
        }
        if (zT || z2) {
            return true;
        }
        int childCount = getChildCount();
        for (int i4 = 0; i4 < childCount; i4++) {
            if (((c) getChildAt(i4).getLayoutParams()).f673c) {
                return true;
            }
        }
        return this.f131q;
    }

    @Override // android.view.View, android.view.KeyEvent.Callback
    public final boolean onKeyDown(int i2, KeyEvent keyEvent) {
        if (i2 != 4 || f() == null) {
            return super.onKeyDown(i2, keyEvent);
        }
        keyEvent.startTracking();
        return true;
    }

    @Override // android.view.View, android.view.KeyEvent.Callback
    public final boolean onKeyUp(int i2, KeyEvent keyEvent) {
        if (i2 != 4) {
            return super.onKeyUp(i2, keyEvent);
        }
        View viewF = f();
        if (viewF != null && g(viewF) == 0) {
            c(false);
        }
        return viewF != null;
    }

    @Override // android.view.ViewGroup, android.view.View
    public final void onLayout(boolean z2, int i2, int i3, int i4, int i5) {
        float f2;
        int i6;
        boolean z3 = true;
        this.f125k = true;
        int i7 = i4 - i2;
        int childCount = getChildCount();
        int i8 = 0;
        while (i8 < childCount) {
            View childAt = getChildAt(i8);
            if (childAt.getVisibility() != 8) {
                c cVar = (c) childAt.getLayoutParams();
                if (i(childAt)) {
                    int i9 = ((ViewGroup.MarginLayoutParams) cVar).leftMargin;
                    childAt.layout(i9, ((ViewGroup.MarginLayoutParams) cVar).topMargin, childAt.getMeasuredWidth() + i9, childAt.getMeasuredHeight() + ((ViewGroup.MarginLayoutParams) cVar).topMargin);
                } else {
                    int measuredWidth = childAt.getMeasuredWidth();
                    int measuredHeight = childAt.getMeasuredHeight();
                    if (a(childAt, 3)) {
                        float f3 = measuredWidth;
                        i6 = (-measuredWidth) + ((int) (cVar.f672b * f3));
                        f2 = (measuredWidth + i6) / f3;
                    } else {
                        float f4 = measuredWidth;
                        int i10 = i7 - ((int) (cVar.f672b * f4));
                        f2 = (i7 - i10) / f4;
                        i6 = i10;
                    }
                    boolean z4 = f2 != cVar.f672b ? z3 : false;
                    int i11 = cVar.f671a & 112;
                    if (i11 == 16) {
                        int i12 = i5 - i3;
                        int i13 = (i12 - measuredHeight) / 2;
                        int i14 = ((ViewGroup.MarginLayoutParams) cVar).topMargin;
                        if (i13 < i14) {
                            i13 = i14;
                        } else {
                            int i15 = i13 + measuredHeight;
                            int i16 = i12 - ((ViewGroup.MarginLayoutParams) cVar).bottomMargin;
                            if (i15 > i16) {
                                i13 = i16 - measuredHeight;
                            }
                        }
                        childAt.layout(i6, i13, measuredWidth + i6, measuredHeight + i13);
                    } else if (i11 != 80) {
                        int i17 = ((ViewGroup.MarginLayoutParams) cVar).topMargin;
                        childAt.layout(i6, i17, measuredWidth + i6, measuredHeight + i17);
                    } else {
                        int i18 = i5 - i3;
                        childAt.layout(i6, (i18 - ((ViewGroup.MarginLayoutParams) cVar).bottomMargin) - childAt.getMeasuredHeight(), measuredWidth + i6, i18 - ((ViewGroup.MarginLayoutParams) cVar).bottomMargin);
                    }
                    if (z4) {
                        m(childAt, f2);
                    }
                    int i19 = cVar.f672b > 0.0f ? 0 : 4;
                    if (childAt.getVisibility() != i19) {
                        childAt.setVisibility(i19);
                    }
                }
            }
            i8++;
            z3 = true;
        }
        this.f125k = false;
        this.f126l = false;
    }

    /* JADX WARN: Code duplicated, block: B:21:0x0041  */
    @Override // android.view.View
    public final void onMeasure(int i2, int i3) {
        boolean z2;
        String hexString;
        int i4 = 3;
        int mode = View.MeasureSpec.getMode(i2);
        int mode2 = View.MeasureSpec.getMode(i3);
        int size = View.MeasureSpec.getSize(i2);
        int size2 = View.MeasureSpec.getSize(i3);
        char c2 = 0;
        if (mode != 1073741824 || mode2 != 1073741824) {
            if (!isInEditMode()) {
                throw new IllegalArgumentException("DrawerLayout must be measured with MeasureSpec.EXACTLY.");
            }
            if (mode != Integer.MIN_VALUE && mode == 0) {
                size = 300;
            }
            if (mode2 != Integer.MIN_VALUE && mode2 == 0) {
                size2 = 300;
            }
        }
        setMeasuredDimension(size, size2);
        if (this.f136v != null) {
            Field field = x.f528a;
            if (getFitsSystemWindows()) {
                z2 = true;
            } else {
                z2 = false;
            }
        } else {
            z2 = false;
        }
        Field field2 = x.f528a;
        int layoutDirection = getLayoutDirection();
        int childCount = getChildCount();
        int i5 = 0;
        boolean z3 = false;
        boolean z4 = false;
        while (i5 < childCount) {
            View childAt = getChildAt(i5);
            if (childAt.getVisibility() != 8) {
                c cVar = (c) childAt.getLayoutParams();
                if (z2) {
                    int absoluteGravity = Gravity.getAbsoluteGravity(cVar.f671a, layoutDirection);
                    if (childAt.getFitsSystemWindows()) {
                        WindowInsets windowInsetsReplaceSystemWindowInsets = this.f136v;
                        if (absoluteGravity == i4) {
                            windowInsetsReplaceSystemWindowInsets = windowInsetsReplaceSystemWindowInsets.replaceSystemWindowInsets(windowInsetsReplaceSystemWindowInsets.getSystemWindowInsetLeft(), windowInsetsReplaceSystemWindowInsets.getSystemWindowInsetTop(), 0, windowInsetsReplaceSystemWindowInsets.getSystemWindowInsetBottom());
                        } else if (absoluteGravity == 5) {
                            windowInsetsReplaceSystemWindowInsets = windowInsetsReplaceSystemWindowInsets.replaceSystemWindowInsets(0, windowInsetsReplaceSystemWindowInsets.getSystemWindowInsetTop(), windowInsetsReplaceSystemWindowInsets.getSystemWindowInsetRight(), windowInsetsReplaceSystemWindowInsets.getSystemWindowInsetBottom());
                        }
                        childAt.dispatchApplyWindowInsets(windowInsetsReplaceSystemWindowInsets);
                    } else {
                        WindowInsets windowInsetsReplaceSystemWindowInsets2 = this.f136v;
                        if (absoluteGravity == 3) {
                            windowInsetsReplaceSystemWindowInsets2 = windowInsetsReplaceSystemWindowInsets2.replaceSystemWindowInsets(windowInsetsReplaceSystemWindowInsets2.getSystemWindowInsetLeft(), windowInsetsReplaceSystemWindowInsets2.getSystemWindowInsetTop(), 0, windowInsetsReplaceSystemWindowInsets2.getSystemWindowInsetBottom());
                        } else if (absoluteGravity == 5) {
                            windowInsetsReplaceSystemWindowInsets2 = windowInsetsReplaceSystemWindowInsets2.replaceSystemWindowInsets(0, windowInsetsReplaceSystemWindowInsets2.getSystemWindowInsetTop(), windowInsetsReplaceSystemWindowInsets2.getSystemWindowInsetRight(), windowInsetsReplaceSystemWindowInsets2.getSystemWindowInsetBottom());
                        }
                        ((ViewGroup.MarginLayoutParams) cVar).leftMargin = windowInsetsReplaceSystemWindowInsets2.getSystemWindowInsetLeft();
                        ((ViewGroup.MarginLayoutParams) cVar).topMargin = windowInsetsReplaceSystemWindowInsets2.getSystemWindowInsetTop();
                        ((ViewGroup.MarginLayoutParams) cVar).rightMargin = windowInsetsReplaceSystemWindowInsets2.getSystemWindowInsetRight();
                        ((ViewGroup.MarginLayoutParams) cVar).bottomMargin = windowInsetsReplaceSystemWindowInsets2.getSystemWindowInsetBottom();
                    }
                }
                if (i(childAt)) {
                    childAt.measure(View.MeasureSpec.makeMeasureSpec((size - ((ViewGroup.MarginLayoutParams) cVar).leftMargin) - ((ViewGroup.MarginLayoutParams) cVar).rightMargin, 1073741824), View.MeasureSpec.makeMeasureSpec((size2 - ((ViewGroup.MarginLayoutParams) cVar).topMargin) - ((ViewGroup.MarginLayoutParams) cVar).bottomMargin, 1073741824));
                } else {
                    if (!j(childAt)) {
                        throw new IllegalStateException("Child " + childAt + " at index " + i5 + " does not have a valid layout_gravity - must be Gravity.LEFT, Gravity.RIGHT or Gravity.NO_GRAVITY");
                    }
                    float fI = p.i(childAt);
                    float f2 = this.f115a;
                    if (fI != f2) {
                        p.s(childAt, f2);
                    }
                    int iH = h(childAt);
                    int i6 = iH & 7;
                    boolean z5 = i6 == 3;
                    if ((z5 && z3) || (!z5 && z4)) {
                        StringBuilder sb = new StringBuilder("Child drawer has absolute gravity ");
                        if ((iH & 3) != 3) {
                            hexString = (iH & 5) == 5 ? "RIGHT" : Integer.toHexString(i6);
                        } else {
                            hexString = "LEFT";
                        }
                        sb.append(hexString);
                        sb.append(" but this DrawerLayout already has a drawer view along that edge");
                        throw new IllegalStateException(sb.toString());
                    }
                    if (z5) {
                        z3 = true;
                    } else {
                        z4 = true;
                    }
                    childAt.measure(ViewGroup.getChildMeasureSpec(i2, this.f116b + ((ViewGroup.MarginLayoutParams) cVar).leftMargin + ((ViewGroup.MarginLayoutParams) cVar).rightMargin, ((ViewGroup.MarginLayoutParams) cVar).width), ViewGroup.getChildMeasureSpec(i3, ((ViewGroup.MarginLayoutParams) cVar).topMargin + ((ViewGroup.MarginLayoutParams) cVar).bottomMargin, ((ViewGroup.MarginLayoutParams) cVar).height));
                }
                i5++;
                i4 = 3;
                c2 = 0;
            }
            i5++;
            i4 = 3;
            c2 = 0;
        }
    }

    @Override // android.view.View
    public final void onRestoreInstanceState(Parcelable parcelable) {
        View viewD;
        if (!(parcelable instanceof SavedState)) {
            super.onRestoreInstanceState(parcelable);
            return;
        }
        SavedState savedState = (SavedState) parcelable;
        super.onRestoreInstanceState(savedState.f112a);
        int i2 = savedState.f140c;
        if (i2 != 0 && (viewD = d(i2)) != null) {
            k(viewD);
        }
        int i3 = savedState.f141d;
        if (i3 != 3) {
            l(i3, 3);
        }
        int i4 = savedState.f142e;
        if (i4 != 3) {
            l(i4, 5);
        }
        int i5 = savedState.f143f;
        if (i5 != 3) {
            l(i5, 8388611);
        }
        int i6 = savedState.f144g;
        if (i6 != 3) {
            l(i6, 8388613);
        }
    }

    @Override // android.view.View
    public final void onRtlPropertiesChanged(int i2) {
    }

    @Override // android.view.View
    public final Parcelable onSaveInstanceState() {
        SavedState savedState = new SavedState(super.onSaveInstanceState());
        savedState.f140c = 0;
        int childCount = getChildCount();
        for (int i2 = 0; i2 < childCount; i2++) {
            c cVar = (c) getChildAt(i2).getLayoutParams();
            int i3 = cVar.f674d;
            boolean z2 = i3 == 1;
            boolean z3 = i3 == 2;
            if (z2 || z3) {
                savedState.f140c = cVar.f671a;
                break;
            }
        }
        savedState.f141d = this.f127m;
        savedState.f142e = this.f128n;
        savedState.f143f = this.f129o;
        savedState.f144g = this.f130p;
        return savedState;
    }

    /* JADX WARN: Code duplicated, block: B:19:0x0054  */
    @Override // android.view.View
    public final boolean onTouchEvent(MotionEvent motionEvent) {
        boolean z2;
        View viewE;
        q.a aVar = this.f120f;
        aVar.m(motionEvent);
        this.f121g.m(motionEvent);
        int action = motionEvent.getAction() & 255;
        if (action == 0) {
            float x2 = motionEvent.getX();
            float y = motionEvent.getY();
            this.f133s = x2;
            this.f134t = y;
            this.f131q = false;
        } else if (action == 1) {
            float x3 = motionEvent.getX();
            float y2 = motionEvent.getY();
            View viewJ = aVar.j((int) x3, (int) y2);
            if (viewJ != null && i(viewJ)) {
                float f2 = x3 - this.f133s;
                float f3 = y2 - this.f134t;
                int i2 = aVar.f650b;
                z2 = (f3 * f3) + (f2 * f2) >= ((float) (i2 * i2)) || (viewE = e()) == null || g(viewE) == 2;
            }
            c(z2);
        } else if (action == 3) {
            c(true);
            this.f131q = false;
        }
        return true;
    }

    @Override // android.view.ViewGroup, android.view.ViewParent
    public final void requestDisallowInterceptTouchEvent(boolean z2) {
        super.requestDisallowInterceptTouchEvent(z2);
        if (z2) {
            c(true);
        }
    }

    @Override // android.view.View, android.view.ViewParent
    public final void requestLayout() {
        if (this.f125k) {
            return;
        }
        super.requestLayout();
    }

    public void setDrawerElevation(float f2) {
        this.f115a = f2;
        for (int i2 = 0; i2 < getChildCount(); i2++) {
            View childAt = getChildAt(i2);
            if (j(childAt)) {
                float f3 = this.f115a;
                Field field = x.f528a;
                p.s(childAt, f3);
            }
        }
    }

    @Deprecated
    public void setDrawerListener(b bVar) {
        if (bVar != null) {
            if (this.f132r == null) {
                this.f132r = new ArrayList();
            }
            this.f132r.add(bVar);
        }
    }

    public void setDrawerLockMode(int i2) {
        l(i2, 3);
        l(i2, 5);
    }

    public void setScrimColor(int i2) {
        this.f117c = i2;
        invalidate();
    }

    public void setStatusBarBackground(Drawable drawable) {
        this.f135u = drawable;
        invalidate();
    }

    public void setStatusBarBackgroundColor(int i2) {
        this.f135u = new ColorDrawable(i2);
        invalidate();
    }

    public DrawerLayout(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public DrawerLayout(Context context, AttributeSet attributeSet, int i2) {
        super(context, attributeSet, i2);
        new androidx.core.widget.d(1);
        this.f117c = -1728053248;
        this.f119e = new Paint();
        this.f126l = true;
        this.f127m = 3;
        this.f128n = 3;
        this.f129o = 3;
        this.f130p = 3;
        setDescendantFocusability(262144);
        float f2 = getResources().getDisplayMetrics().density;
        this.f116b = (int) ((64.0f * f2) + 0.5f);
        float f3 = 400.0f * f2;
        d dVar = new d(this, 3);
        this.f122h = dVar;
        d dVar2 = new d(this, 5);
        this.f123i = dVar2;
        q.a aVarI = q.a.i(this, 1.0f, dVar);
        this.f120f = aVarI;
        aVarI.f664p = 1;
        aVarI.f662n = f3;
        dVar.f676f = aVarI;
        q.a aVarI2 = q.a.i(this, 1.0f, dVar2);
        this.f121g = aVarI2;
        aVarI2.f664p = 2;
        aVarI2.f662n = f3;
        dVar2.f676f = aVarI2;
        setFocusableInTouchMode(true);
        Field field = x.f528a;
        setImportantForAccessibility(1);
        x.a(this, new l(this));
        setMotionEventSplittingEnabled(false);
        if (getFitsSystemWindows()) {
            setOnApplyWindowInsetsListener(new r.a());
            setSystemUiVisibility(1280);
            TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(f113A);
            try {
                this.f135u = typedArrayObtainStyledAttributes.getDrawable(0);
                typedArrayObtainStyledAttributes.recycle();
            } catch (Throwable th) {
                typedArrayObtainStyledAttributes.recycle();
                throw th;
            }
        }
        this.f115a = f2 * 10.0f;
        this.f138x = new ArrayList();
    }

    public void setStatusBarBackground(int i2) {
        this.f135u = i2 != 0 ? i.a.b(getContext(), i2) : null;
        invalidate();
    }

    @Override // android.view.ViewGroup
    public final ViewGroup.LayoutParams generateLayoutParams(AttributeSet attributeSet) {
        Context context = getContext();
        c cVar = new c(context, attributeSet);
        cVar.f671a = 0;
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, f114B);
        cVar.f671a = typedArrayObtainStyledAttributes.getInt(0, 0);
        typedArrayObtainStyledAttributes.recycle();
        return cVar;
    }
}
