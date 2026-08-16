package androidx.slidingpanelayout.widget;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Parcel;
import android.os.Parcelable;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import androidx.customview.view.AbsSavedState;
import java.lang.reflect.Field;
import java.util.ArrayList;
import m.x;

/* JADX INFO: loaded from: classes.dex */
public class SlidingPaneLayout extends ViewGroup {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public int f244a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public int f245b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public Drawable f246c;

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public Drawable f247d;

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public final int f248e;

    /* JADX INFO: renamed from: f, reason: collision with root package name */
    public boolean f249f;

    /* JADX INFO: renamed from: g, reason: collision with root package name */
    public View f250g;

    /* JADX INFO: renamed from: h, reason: collision with root package name */
    public float f251h;

    /* JADX INFO: renamed from: i, reason: collision with root package name */
    public float f252i;

    /* JADX INFO: renamed from: j, reason: collision with root package name */
    public int f253j;

    /* JADX INFO: renamed from: k, reason: collision with root package name */
    public boolean f254k;

    /* JADX INFO: renamed from: l, reason: collision with root package name */
    public int f255l;

    /* JADX INFO: renamed from: m, reason: collision with root package name */
    public float f256m;

    /* JADX INFO: renamed from: n, reason: collision with root package name */
    public float f257n;

    /* JADX INFO: renamed from: o, reason: collision with root package name */
    public final q.a f258o;

    /* JADX INFO: renamed from: p, reason: collision with root package name */
    public boolean f259p;

    /* JADX INFO: renamed from: q, reason: collision with root package name */
    public boolean f260q;

    /* JADX INFO: renamed from: r, reason: collision with root package name */
    public final Rect f261r;

    /* JADX INFO: renamed from: s, reason: collision with root package name */
    public final ArrayList f262s;

    public static class SavedState extends AbsSavedState {
        public static final Parcelable.Creator<SavedState> CREATOR = new f();

        /* JADX INFO: renamed from: c, reason: collision with root package name */
        public boolean f263c;

        public SavedState(Parcel parcel) {
            super(parcel, null);
            this.f263c = parcel.readInt() != 0;
        }

        @Override // androidx.customview.view.AbsSavedState, android.os.Parcelable
        public final void writeToParcel(Parcel parcel, int i2) {
            super.writeToParcel(parcel, i2);
            parcel.writeInt(this.f263c ? 1 : 0);
        }
    }

    public SlidingPaneLayout(Context context) {
        this(context, null);
    }

    public final void a(View view, float f2, int i2) {
        d dVar = (d) view.getLayoutParams();
        if (f2 <= 0.0f || i2 == 0) {
            if (view.getLayerType() != 0) {
                Paint paint = dVar.f273d;
                if (paint != null) {
                    paint.setColorFilter(null);
                }
                b bVar = new b(this, view);
                this.f262s.add(bVar);
                Field field = x.f528a;
                postOnAnimation(bVar);
                return;
            }
            return;
        }
        int i3 = (((int) ((((-16777216) & i2) >>> 24) * f2)) << 24) | (i2 & 16777215);
        if (dVar.f273d == null) {
            dVar.f273d = new Paint();
        }
        dVar.f273d.setColorFilter(new PorterDuffColorFilter(i3, PorterDuff.Mode.SRC_OVER));
        if (view.getLayerType() != 2) {
            view.setLayerType(2, dVar.f273d);
        }
        Paint paint2 = ((d) view.getLayoutParams()).f273d;
        Field field2 = x.f528a;
        view.setLayerPaint(paint2);
    }

    public final boolean b(View view) {
        if (view == null) {
            return false;
        }
        return this.f249f && ((d) view.getLayoutParams()).f272c && this.f251h > 0.0f;
    }

    public final boolean c() {
        Field field = x.f528a;
        return getLayoutDirection() == 1;
    }

    @Override // android.view.ViewGroup
    public final boolean checkLayoutParams(ViewGroup.LayoutParams layoutParams) {
        return (layoutParams instanceof d) && super.checkLayoutParams(layoutParams);
    }

    @Override // android.view.View
    public final void computeScroll() {
        q.a aVar = this.f258o;
        if (aVar.h()) {
            if (!this.f249f) {
                aVar.a();
            } else {
                Field field = x.f528a;
                postInvalidateOnAnimation();
            }
        }
    }

    /* JADX WARN: Code duplicated, block: B:9:0x001c  */
    public final void d(float f2) {
        boolean z2;
        boolean zC = c();
        d dVar = (d) this.f250g.getLayoutParams();
        if (!dVar.f272c) {
            z2 = false;
        } else if ((zC ? ((ViewGroup.MarginLayoutParams) dVar).rightMargin : ((ViewGroup.MarginLayoutParams) dVar).leftMargin) <= 0) {
            z2 = true;
        } else {
            z2 = false;
        }
        int childCount = getChildCount();
        for (int i2 = 0; i2 < childCount; i2++) {
            View childAt = getChildAt(i2);
            if (childAt != this.f250g) {
                float f3 = 1.0f - this.f252i;
                int i3 = this.f255l;
                this.f252i = f2;
                int i4 = ((int) (f3 * i3)) - ((int) ((1.0f - f2) * i3));
                if (zC) {
                    i4 = -i4;
                }
                childAt.offsetLeftAndRight(i4);
                if (z2) {
                    float f4 = this.f252i;
                    a(childAt, zC ? f4 - 1.0f : 1.0f - f4, this.f245b);
                }
            }
        }
    }

    @Override // android.view.View
    public final void draw(Canvas canvas) {
        int i2;
        int right;
        super.draw(canvas);
        Drawable drawable = c() ? this.f247d : this.f246c;
        View childAt = getChildCount() > 1 ? getChildAt(1) : null;
        if (childAt == null || drawable == null) {
            return;
        }
        int top = childAt.getTop();
        int bottom = childAt.getBottom();
        int intrinsicWidth = drawable.getIntrinsicWidth();
        if (c()) {
            right = childAt.getRight();
            i2 = intrinsicWidth + right;
        } else {
            int left = childAt.getLeft();
            int i3 = left - intrinsicWidth;
            i2 = left;
            right = i3;
        }
        drawable.setBounds(right, top, i2, bottom);
        drawable.draw(canvas);
    }

    @Override // android.view.ViewGroup
    public final boolean drawChild(Canvas canvas, View view, long j2) {
        d dVar = (d) view.getLayoutParams();
        int iSave = canvas.save();
        if (this.f249f && !dVar.f271b && this.f250g != null) {
            Rect rect = this.f261r;
            canvas.getClipBounds(rect);
            if (c()) {
                rect.left = Math.max(rect.left, this.f250g.getRight());
            } else {
                rect.right = Math.min(rect.right, this.f250g.getLeft());
            }
            canvas.clipRect(rect);
        }
        boolean zDrawChild = super.drawChild(canvas, view, j2);
        canvas.restoreToCount(iSave);
        return zDrawChild;
    }

    public final boolean e(float f2) {
        int paddingLeft;
        if (!this.f249f) {
            return false;
        }
        boolean zC = c();
        d dVar = (d) this.f250g.getLayoutParams();
        if (zC) {
            int paddingRight = getPaddingRight() + ((ViewGroup.MarginLayoutParams) dVar).rightMargin;
            paddingLeft = (int) (getWidth() - (((f2 * this.f253j) + paddingRight) + this.f250g.getWidth()));
        } else {
            paddingLeft = (int) ((f2 * this.f253j) + getPaddingLeft() + ((ViewGroup.MarginLayoutParams) dVar).leftMargin);
        }
        View view = this.f250g;
        if (!this.f258o.u(view, paddingLeft, view.getTop())) {
            return false;
        }
        int childCount = getChildCount();
        for (int i2 = 0; i2 < childCount; i2++) {
            View childAt = getChildAt(i2);
            if (childAt.getVisibility() == 4) {
                childAt.setVisibility(0);
            }
        }
        Field field = x.f528a;
        postInvalidateOnAnimation();
        return true;
    }

    public final void f(View view) {
        int left;
        int right;
        int top;
        int bottom;
        View childAt;
        View view2 = view;
        boolean zC = c();
        int width = zC ? getWidth() - getPaddingRight() : getPaddingLeft();
        int paddingLeft = zC ? getPaddingLeft() : getWidth() - getPaddingRight();
        int paddingTop = getPaddingTop();
        int height = getHeight() - getPaddingBottom();
        if (view2 == null || !view.isOpaque()) {
            left = 0;
            right = 0;
            top = 0;
            bottom = 0;
        } else {
            left = view.getLeft();
            right = view.getRight();
            top = view.getTop();
            bottom = view.getBottom();
        }
        int childCount = getChildCount();
        int i2 = 0;
        while (i2 < childCount && (childAt = getChildAt(i2)) != view2) {
            if (childAt.getVisibility() != 8) {
                childAt.setVisibility((Math.max(zC ? paddingLeft : width, childAt.getLeft()) < left || Math.max(paddingTop, childAt.getTop()) < top || Math.min(zC ? width : paddingLeft, childAt.getRight()) > right || Math.min(height, childAt.getBottom()) > bottom) ? 0 : 4);
            }
            i2++;
            view2 = view;
            zC = zC;
        }
    }

    @Override // android.view.ViewGroup
    public final ViewGroup.LayoutParams generateDefaultLayoutParams() {
        d dVar = new d(-1, -1);
        dVar.f270a = 0.0f;
        return dVar;
    }

    @Override // android.view.ViewGroup
    public final ViewGroup.LayoutParams generateLayoutParams(ViewGroup.LayoutParams layoutParams) {
        if (layoutParams instanceof ViewGroup.MarginLayoutParams) {
            d dVar = new d((ViewGroup.MarginLayoutParams) layoutParams);
            dVar.f270a = 0.0f;
            return dVar;
        }
        d dVar2 = new d(layoutParams);
        dVar2.f270a = 0.0f;
        return dVar2;
    }

    public int getCoveredFadeColor() {
        return this.f245b;
    }

    public int getParallaxDistance() {
        return this.f255l;
    }

    public int getSliderFadeColor() {
        return this.f244a;
    }

    @Override // android.view.ViewGroup, android.view.View
    public final void onAttachedToWindow() {
        super.onAttachedToWindow();
        this.f260q = true;
    }

    @Override // android.view.ViewGroup, android.view.View
    public final void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        this.f260q = true;
        ArrayList arrayList = this.f262s;
        int size = arrayList.size();
        for (int i2 = 0; i2 < size; i2++) {
            ((b) arrayList.get(i2)).run();
        }
        arrayList.clear();
    }

    @Override // android.view.ViewGroup
    public final boolean onInterceptTouchEvent(MotionEvent motionEvent) {
        boolean z2;
        View childAt;
        int actionMasked = motionEvent.getActionMasked();
        boolean z3 = this.f249f;
        q.a aVar = this.f258o;
        if (!z3 && actionMasked == 0 && getChildCount() > 1 && (childAt = getChildAt(1)) != null) {
            int x2 = (int) motionEvent.getX();
            int y = (int) motionEvent.getY();
            aVar.getClass();
            this.f259p = !q.a.l(childAt, x2, y);
        }
        if (!this.f249f || (this.f254k && actionMasked != 0)) {
            aVar.b();
            return super.onInterceptTouchEvent(motionEvent);
        }
        if (actionMasked == 3 || actionMasked == 1) {
            aVar.b();
            return false;
        }
        if (actionMasked == 0) {
            this.f254k = false;
            float x3 = motionEvent.getX();
            float y2 = motionEvent.getY();
            this.f256m = x3;
            this.f257n = y2;
            aVar.getClass();
            if (q.a.l(this.f250g, (int) x3, (int) y2) && b(this.f250g)) {
                z2 = true;
            }
            return aVar.t(motionEvent) || z2;
        }
        if (actionMasked == 2) {
            float x4 = motionEvent.getX();
            float y3 = motionEvent.getY();
            float fAbs = Math.abs(x4 - this.f256m);
            float fAbs2 = Math.abs(y3 - this.f257n);
            if (fAbs > aVar.f650b && fAbs2 > fAbs) {
                aVar.b();
                this.f254k = true;
                return false;
            }
        }
        z2 = false;
        if (aVar.t(motionEvent)) {
            return true;
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    public final void onLayout(boolean z2, int i2, int i3, int i4, int i5) {
        int i6;
        int i7;
        int i8;
        int i9;
        int i10;
        boolean zC = c();
        q.a aVar = this.f258o;
        if (zC) {
            aVar.f664p = 2;
        } else {
            aVar.f664p = 1;
        }
        int i11 = i4 - i2;
        int paddingRight = zC ? getPaddingRight() : getPaddingLeft();
        int paddingLeft = zC ? getPaddingLeft() : getPaddingRight();
        int paddingTop = getPaddingTop();
        int childCount = getChildCount();
        if (this.f260q) {
            this.f251h = (this.f249f && this.f259p) ? 1.0f : 0.0f;
        }
        int i12 = paddingRight;
        for (int i13 = 0; i13 < childCount; i13++) {
            View childAt = getChildAt(i13);
            if (childAt.getVisibility() != 8) {
                d dVar = (d) childAt.getLayoutParams();
                int measuredWidth = childAt.getMeasuredWidth();
                if (dVar.f271b) {
                    int i14 = i11 - paddingLeft;
                    int iMin = (Math.min(paddingRight, i14 - this.f248e) - i12) - (((ViewGroup.MarginLayoutParams) dVar).leftMargin + ((ViewGroup.MarginLayoutParams) dVar).rightMargin);
                    this.f253j = iMin;
                    int i15 = zC ? ((ViewGroup.MarginLayoutParams) dVar).rightMargin : ((ViewGroup.MarginLayoutParams) dVar).leftMargin;
                    dVar.f272c = (measuredWidth / 2) + ((i12 + i15) + iMin) > i14;
                    float f2 = iMin;
                    int i16 = (int) (this.f251h * f2);
                    i6 = i15 + i16 + i12;
                    this.f251h = i16 / f2;
                    i7 = 0;
                } else if (!this.f249f || (i8 = this.f255l) == 0) {
                    i6 = paddingRight;
                    i7 = 0;
                } else {
                    i7 = (int) ((1.0f - this.f251h) * i8);
                    i6 = paddingRight;
                }
                if (zC) {
                    i10 = (i11 - i6) + i7;
                    i9 = i10 - measuredWidth;
                } else {
                    i9 = i6 - i7;
                    i10 = i9 + measuredWidth;
                }
                childAt.layout(i9, paddingTop, i10, childAt.getMeasuredHeight() + paddingTop);
                i12 = i6;
                paddingRight = childAt.getWidth() + paddingRight;
            }
        }
        if (this.f260q) {
            if (this.f249f) {
                if (this.f255l != 0) {
                    d(this.f251h);
                }
                if (((d) this.f250g.getLayoutParams()).f272c) {
                    a(this.f250g, this.f251h, this.f244a);
                }
            } else {
                for (int i17 = 0; i17 < childCount; i17++) {
                    a(getChildAt(i17), 0.0f, this.f244a);
                }
            }
            f(this.f250g);
        }
        this.f260q = false;
    }

    /* JADX WARN: Code duplicated, block: B:129:0x0106 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:37:0x00a0 A[PHI: r13
  0x00a0: PHI (r13v2 float) = (r13v1 float), (r13v3 float) binds: [B:33:0x0098, B:35:0x009d] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Code duplicated, block: B:39:0x00aa  */
    /* JADX WARN: Code duplicated, block: B:40:0x00b5  */
    /* JADX WARN: Code duplicated, block: B:42:0x00b8  */
    /* JADX WARN: Code duplicated, block: B:43:0x00c2  */
    /* JADX WARN: Code duplicated, block: B:46:0x00cd  */
    /* JADX WARN: Code duplicated, block: B:47:0x00d4  */
    /* JADX WARN: Code duplicated, block: B:49:0x00d7  */
    /* JADX WARN: Code duplicated, block: B:50:0x00de  */
    /* JADX WARN: Code duplicated, block: B:57:0x00fc  */
    /* JADX WARN: Code duplicated, block: B:58:0x00fe  */
    /* JADX WARN: Code duplicated, block: B:61:0x0104  */
    /* JADX WARN: Code duplicated, block: B:70:0x0127  */
    @Override // android.view.View
    public final void onMeasure(int i2, int i3) {
        int paddingTop;
        int iMin;
        int i4;
        int i5;
        int i6;
        int iMakeMeasureSpec;
        int i7;
        int iMakeMeasureSpec2;
        int i8;
        int i9;
        int iMakeMeasureSpec3;
        int i10;
        int iMakeMeasureSpec4;
        int measuredHeight;
        boolean z2;
        int mode = View.MeasureSpec.getMode(i2);
        int size = View.MeasureSpec.getSize(i2);
        int mode2 = View.MeasureSpec.getMode(i3);
        int size2 = View.MeasureSpec.getSize(i3);
        if (mode != 1073741824) {
            if (!isInEditMode()) {
                throw new IllegalStateException("Width must have an exact value or MATCH_PARENT");
            }
            if (mode != Integer.MIN_VALUE && mode == 0) {
                size = 300;
            }
        } else if (mode2 == 0) {
            if (!isInEditMode()) {
                throw new IllegalStateException("Height must not be UNSPECIFIED");
            }
            if (mode2 == 0) {
                size2 = 300;
                mode2 = Integer.MIN_VALUE;
            }
        }
        boolean z3 = false;
        if (mode2 != Integer.MIN_VALUE) {
            iMin = mode2 != 1073741824 ? 0 : (size2 - getPaddingTop()) - getPaddingBottom();
            paddingTop = iMin;
        } else {
            paddingTop = (size2 - getPaddingTop()) - getPaddingBottom();
            iMin = 0;
        }
        int paddingLeft = (size - getPaddingLeft()) - getPaddingRight();
        int childCount = getChildCount();
        this.f250g = null;
        int i11 = 0;
        boolean z4 = false;
        int i12 = paddingLeft;
        float f2 = 0.0f;
        while (true) {
            i4 = 8;
            if (i11 >= childCount) {
                break;
            }
            View childAt = getChildAt(i11);
            d dVar = (d) childAt.getLayoutParams();
            if (childAt.getVisibility() == 8) {
                dVar.f272c = z3;
            } else {
                float f3 = dVar.f270a;
                if (f3 > 0.0f) {
                    f2 += f3;
                    if (((ViewGroup.MarginLayoutParams) dVar).width != 0) {
                        i8 = ((ViewGroup.MarginLayoutParams) dVar).leftMargin + ((ViewGroup.MarginLayoutParams) dVar).rightMargin;
                        i9 = ((ViewGroup.MarginLayoutParams) dVar).width;
                        if (i9 == -2) {
                            iMakeMeasureSpec3 = View.MeasureSpec.makeMeasureSpec(paddingLeft - i8, Integer.MIN_VALUE);
                        } else if (i9 == -1) {
                            iMakeMeasureSpec3 = View.MeasureSpec.makeMeasureSpec(paddingLeft - i8, 1073741824);
                        } else {
                            iMakeMeasureSpec3 = View.MeasureSpec.makeMeasureSpec(i9, 1073741824);
                        }
                        i10 = ((ViewGroup.MarginLayoutParams) dVar).height;
                        if (i10 == -2) {
                            iMakeMeasureSpec4 = View.MeasureSpec.makeMeasureSpec(paddingTop, Integer.MIN_VALUE);
                        } else if (i10 == -1) {
                            iMakeMeasureSpec4 = View.MeasureSpec.makeMeasureSpec(paddingTop, 1073741824);
                        } else {
                            iMakeMeasureSpec4 = View.MeasureSpec.makeMeasureSpec(i10, 1073741824);
                        }
                        childAt.measure(iMakeMeasureSpec3, iMakeMeasureSpec4);
                        int measuredWidth = childAt.getMeasuredWidth();
                        measuredHeight = childAt.getMeasuredHeight();
                        if (mode2 == Integer.MIN_VALUE && measuredHeight > iMin) {
                            iMin = Math.min(measuredHeight, paddingTop);
                        }
                        i12 -= measuredWidth;
                        if (i12 < 0) {
                            z2 = true;
                        } else {
                            z2 = false;
                        }
                        dVar.f271b = z2;
                        z4 |= z2;
                        if (z2) {
                            this.f250g = childAt;
                        }
                    }
                } else {
                    i8 = ((ViewGroup.MarginLayoutParams) dVar).leftMargin + ((ViewGroup.MarginLayoutParams) dVar).rightMargin;
                    i9 = ((ViewGroup.MarginLayoutParams) dVar).width;
                    if (i9 == -2) {
                        iMakeMeasureSpec3 = View.MeasureSpec.makeMeasureSpec(paddingLeft - i8, Integer.MIN_VALUE);
                    } else if (i9 == -1) {
                        iMakeMeasureSpec3 = View.MeasureSpec.makeMeasureSpec(paddingLeft - i8, 1073741824);
                    } else {
                        iMakeMeasureSpec3 = View.MeasureSpec.makeMeasureSpec(i9, 1073741824);
                    }
                    i10 = ((ViewGroup.MarginLayoutParams) dVar).height;
                    if (i10 == -2) {
                        iMakeMeasureSpec4 = View.MeasureSpec.makeMeasureSpec(paddingTop, Integer.MIN_VALUE);
                    } else if (i10 == -1) {
                        iMakeMeasureSpec4 = View.MeasureSpec.makeMeasureSpec(paddingTop, 1073741824);
                    } else {
                        iMakeMeasureSpec4 = View.MeasureSpec.makeMeasureSpec(i10, 1073741824);
                    }
                    childAt.measure(iMakeMeasureSpec3, iMakeMeasureSpec4);
                    int measuredWidth2 = childAt.getMeasuredWidth();
                    measuredHeight = childAt.getMeasuredHeight();
                    if (mode2 == Integer.MIN_VALUE) {
                        iMin = Math.min(measuredHeight, paddingTop);
                    }
                    i12 -= measuredWidth2;
                    if (i12 < 0) {
                        z2 = true;
                    } else {
                        z2 = false;
                    }
                    dVar.f271b = z2;
                    z4 |= z2;
                    if (z2) {
                        this.f250g = childAt;
                    }
                }
            }
            i11++;
            z3 = false;
        }
        if (z4 || f2 > 0.0f) {
            int i13 = paddingLeft - this.f248e;
            int i14 = 0;
            while (i14 < childCount) {
                View childAt2 = getChildAt(i14);
                if (childAt2.getVisibility() == i4) {
                    i5 = childCount;
                } else {
                    d dVar2 = (d) childAt2.getLayoutParams();
                    if (childAt2.getVisibility() == i4) {
                        i5 = childCount;
                    } else {
                        int i15 = ((ViewGroup.MarginLayoutParams) dVar2).width;
                        float f4 = dVar2.f270a;
                        boolean z5 = i15 == 0 && f4 > 0.0f;
                        int measuredWidth3 = z5 ? 0 : childAt2.getMeasuredWidth();
                        i5 = childCount;
                        if (!z4 || childAt2 == this.f250g) {
                            if (f4 > 0.0f) {
                                if (((ViewGroup.MarginLayoutParams) dVar2).width == 0) {
                                    int i16 = ((ViewGroup.MarginLayoutParams) dVar2).height;
                                    if (i16 == -2) {
                                        iMakeMeasureSpec = View.MeasureSpec.makeMeasureSpec(paddingTop, Integer.MIN_VALUE);
                                        i6 = 1073741824;
                                    } else if (i16 == -1) {
                                        i6 = 1073741824;
                                        iMakeMeasureSpec = View.MeasureSpec.makeMeasureSpec(paddingTop, 1073741824);
                                    } else {
                                        i6 = 1073741824;
                                        iMakeMeasureSpec = View.MeasureSpec.makeMeasureSpec(i16, 1073741824);
                                    }
                                } else {
                                    i6 = 1073741824;
                                    iMakeMeasureSpec = View.MeasureSpec.makeMeasureSpec(childAt2.getMeasuredHeight(), 1073741824);
                                }
                                if (z4) {
                                    int i17 = paddingLeft - (((ViewGroup.MarginLayoutParams) dVar2).leftMargin + ((ViewGroup.MarginLayoutParams) dVar2).rightMargin);
                                    int iMakeMeasureSpec5 = View.MeasureSpec.makeMeasureSpec(i17, i6);
                                    if (measuredWidth3 != i17) {
                                        childAt2.measure(iMakeMeasureSpec5, iMakeMeasureSpec);
                                    }
                                } else {
                                    childAt2.measure(View.MeasureSpec.makeMeasureSpec(measuredWidth3 + ((int) ((f4 * Math.max(0, i12)) / f2)), 1073741824), iMakeMeasureSpec);
                                }
                            }
                        } else if (((ViewGroup.MarginLayoutParams) dVar2).width < 0 && (measuredWidth3 > i13 || f4 > 0.0f)) {
                            if (z5) {
                                int i18 = ((ViewGroup.MarginLayoutParams) dVar2).height;
                                if (i18 == -2) {
                                    iMakeMeasureSpec2 = View.MeasureSpec.makeMeasureSpec(paddingTop, Integer.MIN_VALUE);
                                    i7 = 1073741824;
                                } else if (i18 == -1) {
                                    i7 = 1073741824;
                                    iMakeMeasureSpec2 = View.MeasureSpec.makeMeasureSpec(paddingTop, 1073741824);
                                } else {
                                    i7 = 1073741824;
                                    iMakeMeasureSpec2 = View.MeasureSpec.makeMeasureSpec(i18, 1073741824);
                                }
                            } else {
                                i7 = 1073741824;
                                iMakeMeasureSpec2 = View.MeasureSpec.makeMeasureSpec(childAt2.getMeasuredHeight(), 1073741824);
                            }
                            childAt2.measure(View.MeasureSpec.makeMeasureSpec(i13, i7), iMakeMeasureSpec2);
                        }
                    }
                }
                i14++;
                childCount = i5;
                i4 = 8;
            }
        }
        setMeasuredDimension(size, getPaddingBottom() + getPaddingTop() + iMin);
        this.f249f = z4;
        q.a aVar = this.f258o;
        if (aVar.f649a == 0 || z4) {
            return;
        }
        aVar.a();
    }

    @Override // android.view.View
    public final void onRestoreInstanceState(Parcelable parcelable) {
        if (!(parcelable instanceof SavedState)) {
            super.onRestoreInstanceState(parcelable);
            return;
        }
        SavedState savedState = (SavedState) parcelable;
        super.onRestoreInstanceState(savedState.f112a);
        if (savedState.f263c) {
            if (this.f260q || e(1.0f)) {
                this.f259p = true;
            }
        } else if (this.f260q || e(0.0f)) {
            this.f259p = false;
        }
        this.f259p = savedState.f263c;
    }

    @Override // android.view.View
    public final Parcelable onSaveInstanceState() {
        boolean z2;
        SavedState savedState = new SavedState(super.onSaveInstanceState());
        boolean z3 = this.f249f;
        if (z3) {
            z2 = !z3 || this.f251h == 1.0f;
        } else {
            z2 = this.f259p;
        }
        savedState.f263c = z2;
        return savedState;
    }

    @Override // android.view.View
    public final void onSizeChanged(int i2, int i3, int i4, int i5) {
        super.onSizeChanged(i2, i3, i4, i5);
        if (i2 != i4) {
            this.f260q = true;
        }
    }

    @Override // android.view.View
    public final boolean onTouchEvent(MotionEvent motionEvent) {
        if (!this.f249f) {
            return super.onTouchEvent(motionEvent);
        }
        q.a aVar = this.f258o;
        aVar.m(motionEvent);
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked == 0) {
            float x2 = motionEvent.getX();
            float y = motionEvent.getY();
            this.f256m = x2;
            this.f257n = y;
        } else if (actionMasked == 1 && b(this.f250g)) {
            float x3 = motionEvent.getX();
            float y2 = motionEvent.getY();
            float f2 = x3 - this.f256m;
            float f3 = y2 - this.f257n;
            int i2 = aVar.f650b;
            if ((f3 * f3) + (f2 * f2) < i2 * i2 && q.a.l(this.f250g, (int) x3, (int) y2) && (this.f260q || e(0.0f))) {
                this.f259p = false;
            }
        }
        return true;
    }

    @Override // android.view.ViewGroup, android.view.ViewParent
    public final void requestChildFocus(View view, View view2) {
        super.requestChildFocus(view, view2);
        if (isInTouchMode() || this.f249f) {
            return;
        }
        this.f259p = view == this.f250g;
    }

    public void setCoveredFadeColor(int i2) {
        this.f245b = i2;
    }

    public void setPanelSlideListener(e eVar) {
    }

    public void setParallaxDistance(int i2) {
        this.f255l = i2;
        requestLayout();
    }

    @Deprecated
    public void setShadowDrawable(Drawable drawable) {
        setShadowDrawableLeft(drawable);
    }

    public void setShadowDrawableLeft(Drawable drawable) {
        this.f246c = drawable;
    }

    public void setShadowDrawableRight(Drawable drawable) {
        this.f247d = drawable;
    }

    @Deprecated
    public void setShadowResource(int i2) {
        setShadowDrawable(getResources().getDrawable(i2));
    }

    public void setShadowResourceLeft(int i2) {
        setShadowDrawableLeft(i.a.b(getContext(), i2));
    }

    public void setShadowResourceRight(int i2) {
        setShadowDrawableRight(i.a.b(getContext(), i2));
    }

    public void setSliderFadeColor(int i2) {
        this.f244a = i2;
    }

    public SlidingPaneLayout(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public SlidingPaneLayout(Context context, AttributeSet attributeSet, int i2) {
        super(context, attributeSet, i2);
        this.f244a = -858993460;
        this.f260q = true;
        this.f261r = new Rect();
        this.f262s = new ArrayList();
        float f2 = context.getResources().getDisplayMetrics().density;
        this.f248e = (int) ((32.0f * f2) + 0.5f);
        setWillNotDraw(false);
        x.a(this, new a(this));
        setImportantForAccessibility(1);
        q.a aVarI = q.a.i(this, 0.5f, new c(this));
        this.f258o = aVarI;
        aVarI.f662n = f2 * 400.0f;
    }

    @Override // android.view.ViewGroup
    public final ViewGroup.LayoutParams generateLayoutParams(AttributeSet attributeSet) {
        Context context = getContext();
        d dVar = new d(context, attributeSet);
        dVar.f270a = 0.0f;
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, d.f269e);
        dVar.f270a = typedArrayObtainStyledAttributes.getFloat(0, 0.0f);
        typedArrayObtainStyledAttributes.recycle();
        return dVar;
    }
}
