package androidx.viewpager.widget;

import A.c;
import A.f;
import A.g;
import A.h;
import A.i;
import A.j;
import A.k;
import A.l;
import A.m;
import A.n;
import android.R;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Parcel;
import android.os.Parcelable;
import android.util.AttributeSet;
import android.view.FocusFinder;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.SoundEffectConstants;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.accessibility.AccessibilityEvent;
import android.widget.EdgeEffect;
import android.widget.Scroller;
import androidx.customview.view.AbsSavedState;
import java.lang.reflect.Field;
import java.util.ArrayList;
import m.p;
import m.x;

/* JADX INFO: loaded from: classes.dex */
public class ViewPager extends ViewGroup {
    public static final int[] I = {R.attr.layout_gravity};
    public static final f J = new f(0);

    /* JADX INFO: renamed from: A, reason: collision with root package name */
    public boolean f333A;

    /* JADX INFO: renamed from: B, reason: collision with root package name */
    public boolean f334B;

    /* JADX INFO: renamed from: C, reason: collision with root package name */
    public int f335C;
    public n D;

    /* JADX INFO: renamed from: E, reason: collision with root package name */
    public n f336E;
    public ArrayList F;
    public final g G;
    public int H;

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final ArrayList f337a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final j f338b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public final Rect f339c;

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public Parcelable f340d;

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public Scroller f341e;

    /* JADX INFO: renamed from: f, reason: collision with root package name */
    public int f342f;

    /* JADX INFO: renamed from: g, reason: collision with root package name */
    public Drawable f343g;

    /* JADX INFO: renamed from: h, reason: collision with root package name */
    public final float f344h;

    /* JADX INFO: renamed from: i, reason: collision with root package name */
    public final float f345i;

    /* JADX INFO: renamed from: j, reason: collision with root package name */
    public int f346j;

    /* JADX INFO: renamed from: k, reason: collision with root package name */
    public boolean f347k;

    /* JADX INFO: renamed from: l, reason: collision with root package name */
    public boolean f348l;

    /* JADX INFO: renamed from: m, reason: collision with root package name */
    public int f349m;

    /* JADX INFO: renamed from: n, reason: collision with root package name */
    public boolean f350n;

    /* JADX INFO: renamed from: o, reason: collision with root package name */
    public boolean f351o;

    /* JADX INFO: renamed from: p, reason: collision with root package name */
    public int f352p;

    /* JADX INFO: renamed from: q, reason: collision with root package name */
    public int f353q;

    /* JADX INFO: renamed from: r, reason: collision with root package name */
    public int f354r;

    /* JADX INFO: renamed from: s, reason: collision with root package name */
    public float f355s;

    /* JADX INFO: renamed from: t, reason: collision with root package name */
    public float f356t;

    /* JADX INFO: renamed from: u, reason: collision with root package name */
    public float f357u;

    /* JADX INFO: renamed from: v, reason: collision with root package name */
    public int f358v;

    /* JADX INFO: renamed from: w, reason: collision with root package name */
    public VelocityTracker f359w;

    /* JADX INFO: renamed from: x, reason: collision with root package name */
    public int f360x;
    public EdgeEffect y;

    /* JADX INFO: renamed from: z, reason: collision with root package name */
    public EdgeEffect f361z;

    public static class SavedState extends AbsSavedState {
        public static final Parcelable.Creator<SavedState> CREATOR = new a();

        /* JADX INFO: renamed from: c, reason: collision with root package name */
        public int f362c;

        /* JADX INFO: renamed from: d, reason: collision with root package name */
        public final Parcelable f363d;

        public SavedState(Parcel parcel, ClassLoader classLoader) {
            super(parcel, classLoader);
            classLoader = classLoader == null ? getClass().getClassLoader() : classLoader;
            this.f362c = parcel.readInt();
            this.f363d = parcel.readParcelable(classLoader);
        }

        public final String toString() {
            return "FragmentPager.SavedState{" + Integer.toHexString(System.identityHashCode(this)) + " position=" + this.f362c + "}";
        }

        @Override // androidx.customview.view.AbsSavedState, android.os.Parcelable
        public final void writeToParcel(Parcel parcel, int i2) {
            super.writeToParcel(parcel, i2);
            parcel.writeInt(this.f362c);
            parcel.writeParcelable(this.f363d, i2);
        }
    }

    public ViewPager(Context context) {
        super(context);
        this.f337a = new ArrayList();
        this.f338b = new j();
        this.f339c = new Rect();
        this.f344h = -3.4028235E38f;
        this.f345i = Float.MAX_VALUE;
        this.f349m = 1;
        this.f358v = -1;
        this.f333A = true;
        this.G = new g(this, 0);
        this.H = 0;
        g();
    }

    public static boolean b(View view, boolean z2, int i2, int i3, int i4) {
        int i5;
        if (view instanceof ViewGroup) {
            ViewGroup viewGroup = (ViewGroup) view;
            int scrollX = view.getScrollX();
            int scrollY = view.getScrollY();
            for (int childCount = viewGroup.getChildCount() - 1; childCount >= 0; childCount--) {
                View childAt = viewGroup.getChildAt(childCount);
                int i6 = i3 + scrollX;
                if (i6 >= childAt.getLeft() && i6 < childAt.getRight() && (i5 = i4 + scrollY) >= childAt.getTop() && i5 < childAt.getBottom() && b(childAt, true, i2, i6 - childAt.getLeft(), i5 - childAt.getTop())) {
                    return true;
                }
            }
        }
        return z2 && view.canScrollHorizontally(-i2);
    }

    private int getClientWidth() {
        return (getMeasuredWidth() - getPaddingLeft()) - getPaddingRight();
    }

    private void setScrollingCacheEnabled(boolean z2) {
        if (this.f348l != z2) {
            this.f348l = z2;
        }
    }

    public final boolean a(int i2) {
        View viewFindFocus = findFocus();
        if (viewFindFocus == this) {
            viewFindFocus = null;
            break;
        }
        if (viewFindFocus != null) {
            ViewParent parent = viewFindFocus.getParent();
            while (true) {
                if (!(parent instanceof ViewGroup)) {
                    for (ViewParent parent2 = viewFindFocus.getParent(); parent2 instanceof ViewGroup; parent2 = parent2.getParent()) {
                        parent2.getClass();
                    }
                    viewFindFocus = null;
                    break;
                }
                if (parent == this) {
                    break;
                }
                parent = parent.getParent();
            }
        }
        View viewFindNextFocus = FocusFinder.getInstance().findNextFocus(this, viewFindFocus, i2);
        boolean zRequestFocus = false;
        if (viewFindNextFocus != null && viewFindNextFocus != viewFindFocus) {
            Rect rect = this.f339c;
            if (i2 == 17) {
                int i3 = d(rect, viewFindNextFocus).left;
                int i4 = d(rect, viewFindFocus).left;
                if (viewFindFocus == null || i3 < i4) {
                    zRequestFocus = viewFindNextFocus.requestFocus();
                }
            } else if (i2 == 66) {
                int i5 = d(rect, viewFindNextFocus).left;
                int i6 = d(rect, viewFindFocus).left;
                if (viewFindFocus == null || i5 > i6) {
                    zRequestFocus = viewFindNextFocus.requestFocus();
                }
            }
        } else if (i2 != 17) {
        }
        if (zRequestFocus) {
            playSoundEffect(SoundEffectConstants.getContantForFocusDirection(i2));
        }
        return zRequestFocus;
    }

    @Override // android.view.ViewGroup, android.view.View
    public final void addFocusables(ArrayList arrayList, int i2, int i3) {
        int size = arrayList.size();
        int descendantFocusability = getDescendantFocusability();
        if (descendantFocusability != 393216) {
            for (int i4 = 0; i4 < getChildCount(); i4++) {
                if (getChildAt(i4).getVisibility() == 0) {
                    e();
                }
            }
        }
        if ((descendantFocusability != 262144 || size == arrayList.size()) && isFocusable()) {
            if ((i3 & 1) == 1 && isInTouchMode() && !isFocusableInTouchMode()) {
                return;
            }
            arrayList.add(this);
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    public final void addTouchables(ArrayList arrayList) {
        for (int i2 = 0; i2 < getChildCount(); i2++) {
            if (getChildAt(i2).getVisibility() == 0) {
                e();
            }
        }
    }

    @Override // android.view.ViewGroup
    public final void addView(View view, int i2, ViewGroup.LayoutParams layoutParams) {
        if (!checkLayoutParams(layoutParams)) {
            layoutParams = generateDefaultLayoutParams();
        }
        k kVar = (k) layoutParams;
        boolean z2 = kVar.f13a | (view.getClass().getAnnotation(i.class) != null);
        kVar.f13a = z2;
        if (!this.f347k) {
            super.addView(view, i2, layoutParams);
        } else {
            if (z2) {
                throw new IllegalStateException("Cannot add pager decor view during layout");
            }
            addViewInLayout(view, i2, layoutParams);
        }
    }

    public final void c(boolean z2) {
        int i2 = 0;
        boolean z3 = this.H == 2;
        if (z3) {
            setScrollingCacheEnabled(false);
            if (!this.f341e.isFinished()) {
                this.f341e.abortAnimation();
                int scrollX = getScrollX();
                int scrollY = getScrollY();
                int currX = this.f341e.getCurrX();
                int currY = this.f341e.getCurrY();
                if (scrollX != currX || scrollY != currY) {
                    scrollTo(currX, currY);
                    if (currX != scrollX) {
                        i(currX);
                    }
                }
            }
        }
        while (true) {
            ArrayList arrayList = this.f337a;
            if (i2 >= arrayList.size()) {
                break;
            }
            ((j) arrayList.get(i2)).getClass();
            i2++;
        }
        if (z3) {
            g gVar = this.G;
            if (!z2) {
                gVar.run();
            } else {
                Field field = x.f528a;
                postOnAnimation(gVar);
            }
        }
    }

    @Override // android.view.View
    public final boolean canScrollHorizontally(int i2) {
        return false;
    }

    @Override // android.view.ViewGroup
    public final boolean checkLayoutParams(ViewGroup.LayoutParams layoutParams) {
        return (layoutParams instanceof k) && super.checkLayoutParams(layoutParams);
    }

    @Override // android.view.View
    public final void computeScroll() {
        if (this.f341e.isFinished() || !this.f341e.computeScrollOffset()) {
            c(true);
            return;
        }
        int scrollX = getScrollX();
        int scrollY = getScrollY();
        int currX = this.f341e.getCurrX();
        int currY = this.f341e.getCurrY();
        if (scrollX != currX || scrollY != currY) {
            scrollTo(currX, currY);
            if (!i(currX)) {
                this.f341e.abortAnimation();
                scrollTo(0, currY);
            }
        }
        Field field = x.f528a;
        postInvalidateOnAnimation();
    }

    public final Rect d(Rect rect, View view) {
        if (rect == null) {
            rect = new Rect();
        }
        if (view == null) {
            rect.set(0, 0, 0, 0);
            return rect;
        }
        rect.left = view.getLeft();
        rect.right = view.getRight();
        rect.top = view.getTop();
        rect.bottom = view.getBottom();
        ViewParent parent = view.getParent();
        while ((parent instanceof ViewGroup) && parent != this) {
            ViewGroup viewGroup = (ViewGroup) parent;
            rect.left = viewGroup.getLeft() + rect.left;
            rect.right = viewGroup.getRight() + rect.right;
            rect.top = viewGroup.getTop() + rect.top;
            rect.bottom = viewGroup.getBottom() + rect.bottom;
            parent = viewGroup.getParent();
        }
        return rect;
    }

    /* JADX WARN: Code duplicated, block: B:21:0x003c  */
    @Override // android.view.ViewGroup, android.view.View
    public final boolean dispatchKeyEvent(KeyEvent keyEvent) {
        boolean zA;
        if (super.dispatchKeyEvent(keyEvent)) {
            return true;
        }
        if (keyEvent.getAction() != 0) {
            zA = false;
        } else {
            int keyCode = keyEvent.getKeyCode();
            if (keyCode != 21) {
                if (keyCode != 22) {
                    if (keyCode != 61) {
                        zA = false;
                    } else if (keyEvent.hasNoModifiers()) {
                        zA = a(2);
                    } else if (keyEvent.hasModifiers(1)) {
                        zA = a(1);
                    } else {
                        zA = false;
                    }
                } else if (keyEvent.hasModifiers(2)) {
                    zA = false;
                } else {
                    zA = a(66);
                }
            } else if (keyEvent.hasModifiers(2)) {
                zA = false;
            } else {
                zA = a(17);
            }
        }
        return zA;
    }

    @Override // android.view.View
    public final boolean dispatchPopulateAccessibilityEvent(AccessibilityEvent accessibilityEvent) {
        if (accessibilityEvent.getEventType() == 4096) {
            return super.dispatchPopulateAccessibilityEvent(accessibilityEvent);
        }
        int childCount = getChildCount();
        for (int i2 = 0; i2 < childCount; i2++) {
            if (getChildAt(i2).getVisibility() == 0) {
                e();
            }
        }
        return false;
    }

    @Override // android.view.View
    public final void draw(Canvas canvas) {
        super.draw(canvas);
        boolean zDraw = false;
        if (getOverScrollMode() != 0) {
            this.y.finish();
            this.f361z.finish();
        } else {
            if (!this.y.isFinished()) {
                int iSave = canvas.save();
                int height = (getHeight() - getPaddingTop()) - getPaddingBottom();
                int width = getWidth();
                canvas.rotate(270.0f);
                canvas.translate(getPaddingTop() + (-height), this.f344h * width);
                this.y.setSize(height, width);
                zDraw = this.y.draw(canvas);
                canvas.restoreToCount(iSave);
            }
            if (!this.f361z.isFinished()) {
                int iSave2 = canvas.save();
                int width2 = getWidth();
                int height2 = (getHeight() - getPaddingTop()) - getPaddingBottom();
                canvas.rotate(90.0f);
                canvas.translate(-getPaddingTop(), (-(this.f345i + 1.0f)) * width2);
                this.f361z.setSize(height2, width2);
                zDraw |= this.f361z.draw(canvas);
                canvas.restoreToCount(iSave2);
            }
        }
        if (zDraw) {
            Field field = x.f528a;
            postInvalidateOnAnimation();
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    public final void drawableStateChanged() {
        super.drawableStateChanged();
        Drawable drawable = this.f343g;
        if (drawable == null || !drawable.isStateful()) {
            return;
        }
        drawable.setState(getDrawableState());
    }

    public final void e() {
        ArrayList arrayList = this.f337a;
        if (arrayList.size() <= 0) {
            return;
        }
        ((j) arrayList.get(0)).getClass();
        throw null;
    }

    public final j f() {
        int i2 = 0;
        while (true) {
            ArrayList arrayList = this.f337a;
            if (i2 >= arrayList.size()) {
                return null;
            }
            j jVar = (j) arrayList.get(i2);
            if (jVar.f11a == 0) {
                return jVar;
            }
            i2++;
        }
    }

    public final void g() {
        setWillNotDraw(false);
        setDescendantFocusability(262144);
        setFocusable(true);
        Context context = getContext();
        this.f341e = new Scroller(context, J);
        ViewConfiguration viewConfiguration = ViewConfiguration.get(context);
        float f2 = context.getResources().getDisplayMetrics().density;
        this.f354r = viewConfiguration.getScaledPagingTouchSlop();
        viewConfiguration.getScaledMaximumFlingVelocity();
        this.y = new EdgeEffect(context);
        this.f361z = new EdgeEffect(context);
        this.f360x = (int) (2.0f * f2);
        this.f352p = (int) (f2 * 16.0f);
        x.a(this, new l(this));
        if (getImportantForAccessibility() == 0) {
            setImportantForAccessibility(1);
        }
        p.u(this, new h(this));
    }

    @Override // android.view.ViewGroup
    public final ViewGroup.LayoutParams generateDefaultLayoutParams() {
        return new k(-1, -1);
    }

    @Override // android.view.ViewGroup
    public final ViewGroup.LayoutParams generateLayoutParams(ViewGroup.LayoutParams layoutParams) {
        return generateDefaultLayoutParams();
    }

    public A.a getAdapter() {
        return null;
    }

    @Override // android.view.ViewGroup
    public final int getChildDrawingOrder(int i2, int i3) {
        throw null;
    }

    public int getCurrentItem() {
        return 0;
    }

    public int getOffscreenPageLimit() {
        return this.f349m;
    }

    public int getPageMargin() {
        return this.f342f;
    }

    /* JADX WARN: Code duplicated, block: B:22:0x0065  */
    public final void h(int i2, float f2, int i3) {
        int iMax;
        int width;
        int left;
        if (this.f335C > 0) {
            int scrollX = getScrollX();
            int paddingLeft = getPaddingLeft();
            int paddingRight = getPaddingRight();
            int width2 = getWidth();
            int childCount = getChildCount();
            for (int i4 = 0; i4 < childCount; i4++) {
                View childAt = getChildAt(i4);
                k kVar = (k) childAt.getLayoutParams();
                if (kVar.f13a) {
                    int i5 = kVar.f14b & 7;
                    if (i5 != 1) {
                        if (i5 == 3) {
                            width = childAt.getWidth() + paddingLeft;
                        } else if (i5 != 5) {
                            width = paddingLeft;
                        } else {
                            iMax = (width2 - paddingRight) - childAt.getMeasuredWidth();
                            paddingRight += childAt.getMeasuredWidth();
                        }
                        left = (paddingLeft + scrollX) - childAt.getLeft();
                        if (left != 0) {
                            childAt.offsetLeftAndRight(left);
                        }
                        paddingLeft = width;
                    } else {
                        iMax = Math.max((width2 - childAt.getMeasuredWidth()) / 2, paddingLeft);
                    }
                    int i6 = iMax;
                    width = paddingLeft;
                    paddingLeft = i6;
                    left = (paddingLeft + scrollX) - childAt.getLeft();
                    if (left != 0) {
                        childAt.offsetLeftAndRight(left);
                    }
                    paddingLeft = width;
                }
            }
        }
        n nVar = this.D;
        if (nVar != null) {
            ((c) nVar).f2a.c(f2 > 0.5f ? i2 + 1 : i2, f2, false);
        }
        n nVar2 = this.f336E;
        if (nVar2 != null) {
            c cVar = (c) nVar2;
            if (f2 > 0.5f) {
                i2++;
            }
            cVar.f2a.c(i2, f2, false);
        }
        this.f334B = true;
    }

    public final boolean i(int i2) {
        int i3;
        ArrayList arrayList = this.f337a;
        if (arrayList.size() == 0) {
            if (this.f333A) {
                return false;
            }
            this.f334B = false;
            h(0, 0.0f, 0);
            if (this.f334B) {
                return false;
            }
            throw new IllegalStateException("onPageScrolled did not call superclass implementation");
        }
        int clientWidth = getClientWidth();
        float scrollX = clientWidth > 0 ? getScrollX() / clientWidth : 0.0f;
        float f2 = clientWidth > 0 ? this.f342f / clientWidth : 0.0f;
        int i4 = -1;
        boolean z2 = true;
        float f3 = 0.0f;
        int i5 = 0;
        j jVar = null;
        while (i5 < arrayList.size()) {
            j jVar2 = (j) arrayList.get(i5);
            if (!z2 && jVar2.f11a != (i3 = i4 + 1)) {
                j jVar3 = this.f338b;
                jVar3.f12b = f3 + 0.0f + f2;
                jVar3.f11a = i3;
                throw null;
            }
            f3 = jVar2.f12b;
            float f4 = f3 + 0.0f + f2;
            if (!z2 && scrollX < f3) {
                break;
            }
            if (scrollX < f4 || i5 == arrayList.size() - 1) {
                jVar = jVar2;
                break;
            }
            i4 = jVar2.f11a;
            i5++;
            z2 = false;
            jVar = jVar2;
        }
        int clientWidth2 = getClientWidth();
        int i6 = this.f342f;
        int i7 = clientWidth2 + i6;
        float f5 = clientWidth2;
        int i8 = jVar.f11a;
        float f6 = ((i2 / f5) - jVar.f12b) / (0.0f + (i6 / f5));
        this.f334B = false;
        h(i8, f6, (int) (i7 * f6));
        if (this.f334B) {
            return true;
        }
        throw new IllegalStateException("onPageScrolled did not call superclass implementation");
    }

    public final void j(int i2, int i3, int i4, int i5) {
        if (i3 > 0 && !this.f337a.isEmpty()) {
            if (!this.f341e.isFinished()) {
                this.f341e.setFinalX(getCurrentItem() * getClientWidth());
                return;
            } else {
                scrollTo((int) ((getScrollX() / (((i3 - getPaddingLeft()) - getPaddingRight()) + i5)) * (((i2 - getPaddingLeft()) - getPaddingRight()) + i4)), getScrollY());
                return;
            }
        }
        j jVarF = f();
        int iMin = (int) ((jVarF != null ? Math.min(jVarF.f12b, this.f345i) : 0.0f) * ((i2 - getPaddingLeft()) - getPaddingRight()));
        if (iMin != getScrollX()) {
            c(false);
            scrollTo(iMin, getScrollY());
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    public final void onAttachedToWindow() {
        super.onAttachedToWindow();
        this.f333A = true;
    }

    @Override // android.view.ViewGroup, android.view.View
    public final void onDetachedFromWindow() {
        removeCallbacks(this.G);
        Scroller scroller = this.f341e;
        if (scroller != null && !scroller.isFinished()) {
            this.f341e.abortAnimation();
        }
        super.onDetachedFromWindow();
    }

    @Override // android.view.View
    public final void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (this.f342f <= 0 || this.f343g == null) {
            return;
        }
        this.f337a.size();
    }

    @Override // android.view.ViewGroup
    public final boolean onInterceptTouchEvent(MotionEvent motionEvent) {
        int action = motionEvent.getAction() & 255;
        if (action == 3 || action == 1) {
            this.f358v = -1;
            this.f350n = false;
            this.f351o = false;
            VelocityTracker velocityTracker = this.f359w;
            if (velocityTracker != null) {
                velocityTracker.recycle();
                this.f359w = null;
            }
            this.y.onRelease();
            this.f361z.onRelease();
            if (!this.y.isFinished()) {
                this.f361z.isFinished();
            }
            return false;
        }
        if (action != 0) {
            if (this.f350n) {
                return true;
            }
            if (this.f351o) {
                return false;
            }
        }
        if (action == 0) {
            float x2 = motionEvent.getX();
            this.f356t = x2;
            this.f355s = x2;
            this.f357u = motionEvent.getY();
            this.f358v = motionEvent.getPointerId(0);
            this.f351o = false;
            this.f341e.computeScrollOffset();
            if (this.H != 2 || Math.abs(this.f341e.getFinalX() - this.f341e.getCurrX()) <= this.f360x) {
                c(false);
                this.f350n = false;
            } else {
                this.f341e.abortAnimation();
                this.f350n = true;
                ViewParent parent = getParent();
                if (parent != null) {
                    parent.requestDisallowInterceptTouchEvent(true);
                }
                setScrollState(1);
            }
        } else if (action == 2) {
            int i2 = this.f358v;
            if (i2 != -1) {
                int iFindPointerIndex = motionEvent.findPointerIndex(i2);
                float x3 = motionEvent.getX(iFindPointerIndex);
                float f2 = x3 - this.f355s;
                float fAbs = Math.abs(f2);
                float y = motionEvent.getY(iFindPointerIndex);
                float fAbs2 = Math.abs(y - this.f357u);
                if (f2 != 0.0f) {
                    float f3 = this.f355s;
                    if ((f3 >= this.f353q || f2 <= 0.0f) && ((f3 <= getWidth() - this.f353q || f2 >= 0.0f) && b(this, false, (int) f2, (int) x3, (int) y))) {
                        this.f355s = x3;
                        this.f351o = true;
                        return false;
                    }
                }
                float f4 = this.f354r;
                if (fAbs > f4 && fAbs * 0.5f > fAbs2) {
                    this.f350n = true;
                    ViewParent parent2 = getParent();
                    if (parent2 != null) {
                        parent2.requestDisallowInterceptTouchEvent(true);
                    }
                    setScrollState(1);
                    float f5 = this.f356t;
                    float f6 = this.f354r;
                    this.f355s = f2 > 0.0f ? f5 + f6 : f5 - f6;
                    setScrollingCacheEnabled(true);
                } else if (fAbs2 > f4) {
                    this.f351o = true;
                }
                if (this.f350n) {
                    this.f355s = x3;
                    getScrollX();
                    getClientWidth();
                    ArrayList arrayList = this.f337a;
                    j jVar = (j) arrayList.get(0);
                    j jVar2 = (j) arrayList.get(arrayList.size() - 1);
                    int i3 = jVar.f11a;
                    int i4 = jVar2.f11a;
                    throw null;
                }
            }
        } else if (action == 6) {
            int actionIndex = motionEvent.getActionIndex();
            if (motionEvent.getPointerId(actionIndex) == this.f358v) {
                int i5 = actionIndex == 0 ? 1 : 0;
                this.f355s = motionEvent.getX(i5);
                this.f358v = motionEvent.getPointerId(i5);
                VelocityTracker velocityTracker2 = this.f359w;
                if (velocityTracker2 != null) {
                    velocityTracker2.clear();
                }
            }
        }
        if (this.f359w == null) {
            this.f359w = VelocityTracker.obtain();
        }
        this.f359w.addMovement(motionEvent);
        return this.f350n;
    }

    /* JADX WARN: Code duplicated, block: B:22:0x0072  */
    /* JADX WARN: Code duplicated, block: B:24:0x0076  */
    /* JADX WARN: Code duplicated, block: B:26:0x007a  */
    /* JADX WARN: Code duplicated, block: B:27:0x007c  */
    /* JADX WARN: Code duplicated, block: B:29:0x008e  */
    /* JADX WARN: Code duplicated, block: B:30:0x0094  */
    @Override // android.view.ViewGroup, android.view.View
    public final void onLayout(boolean z2, int i2, int i3, int i4, int i5) {
        boolean z3;
        int iMax;
        int measuredWidth;
        int iMax2;
        int measuredHeight;
        int childCount = getChildCount();
        int i6 = i4 - i2;
        int i7 = i5 - i3;
        int paddingLeft = getPaddingLeft();
        int paddingTop = getPaddingTop();
        int paddingRight = getPaddingRight();
        int paddingBottom = getPaddingBottom();
        int scrollX = getScrollX();
        int i8 = 0;
        for (int i9 = 0; i9 < childCount; i9++) {
            View childAt = getChildAt(i9);
            if (childAt.getVisibility() != 8) {
                k kVar = (k) childAt.getLayoutParams();
                if (kVar.f13a) {
                    int i10 = kVar.f14b;
                    int i11 = i10 & 7;
                    int i12 = i10 & 112;
                    if (i11 != 1) {
                        if (i11 == 3) {
                            measuredWidth = childAt.getMeasuredWidth() + paddingLeft;
                        } else if (i11 != 5) {
                            measuredWidth = paddingLeft;
                        } else {
                            iMax = (i6 - paddingRight) - childAt.getMeasuredWidth();
                            paddingRight += childAt.getMeasuredWidth();
                        }
                        if (i12 != 16) {
                            if (i12 != 48) {
                                measuredHeight = childAt.getMeasuredHeight() + paddingTop;
                            } else if (i12 != 80) {
                                measuredHeight = paddingTop;
                            } else {
                                iMax2 = (i7 - paddingBottom) - childAt.getMeasuredHeight();
                                paddingBottom += childAt.getMeasuredHeight();
                            }
                            int i13 = paddingLeft + scrollX;
                            childAt.layout(i13, paddingTop, childAt.getMeasuredWidth() + i13, childAt.getMeasuredHeight() + paddingTop);
                            i8++;
                            paddingTop = measuredHeight;
                            paddingLeft = measuredWidth;
                        } else {
                            iMax2 = Math.max((i7 - childAt.getMeasuredHeight()) / 2, paddingTop);
                        }
                        int i14 = iMax2;
                        measuredHeight = paddingTop;
                        paddingTop = i14;
                        int i15 = paddingLeft + scrollX;
                        childAt.layout(i15, paddingTop, childAt.getMeasuredWidth() + i15, childAt.getMeasuredHeight() + paddingTop);
                        i8++;
                        paddingTop = measuredHeight;
                        paddingLeft = measuredWidth;
                    } else {
                        iMax = Math.max((i6 - childAt.getMeasuredWidth()) / 2, paddingLeft);
                    }
                    int i16 = iMax;
                    measuredWidth = paddingLeft;
                    paddingLeft = i16;
                    if (i12 != 16) {
                        if (i12 != 48) {
                            measuredHeight = childAt.getMeasuredHeight() + paddingTop;
                        } else if (i12 != 80) {
                            measuredHeight = paddingTop;
                        } else {
                            iMax2 = (i7 - paddingBottom) - childAt.getMeasuredHeight();
                            paddingBottom += childAt.getMeasuredHeight();
                        }
                        int i17 = paddingLeft + scrollX;
                        childAt.layout(i17, paddingTop, childAt.getMeasuredWidth() + i17, childAt.getMeasuredHeight() + paddingTop);
                        i8++;
                        paddingTop = measuredHeight;
                        paddingLeft = measuredWidth;
                    } else {
                        iMax2 = Math.max((i7 - childAt.getMeasuredHeight()) / 2, paddingTop);
                    }
                    int i18 = iMax2;
                    measuredHeight = paddingTop;
                    paddingTop = i18;
                    int i19 = paddingLeft + scrollX;
                    childAt.layout(i19, paddingTop, childAt.getMeasuredWidth() + i19, childAt.getMeasuredHeight() + paddingTop);
                    i8++;
                    paddingTop = measuredHeight;
                    paddingLeft = measuredWidth;
                }
            }
        }
        for (int i20 = 0; i20 < childCount; i20++) {
            View childAt2 = getChildAt(i20);
            if (childAt2.getVisibility() != 8 && !((k) childAt2.getLayoutParams()).f13a) {
                e();
            }
        }
        this.f335C = i8;
        if (this.f333A) {
            j jVarF = f();
            int iMax3 = jVarF != null ? (int) (Math.max(this.f344h, Math.min(jVarF.f12b, this.f345i)) * getClientWidth()) : 0;
            z3 = false;
            c(false);
            scrollTo(iMax3, 0);
            i(iMax3);
        } else {
            z3 = false;
        }
        this.f333A = z3;
    }

    @Override // android.view.View
    public final void onMeasure(int i2, int i3) {
        k kVar;
        k kVar2;
        int i4;
        setMeasuredDimension(View.getDefaultSize(0, i2), View.getDefaultSize(0, i3));
        int measuredWidth = getMeasuredWidth();
        this.f353q = Math.min(measuredWidth / 10, this.f352p);
        int paddingLeft = (measuredWidth - getPaddingLeft()) - getPaddingRight();
        int measuredHeight = (getMeasuredHeight() - getPaddingTop()) - getPaddingBottom();
        int childCount = getChildCount();
        int i5 = 0;
        while (true) {
            int i6 = 1073741824;
            if (i5 >= childCount) {
                break;
            }
            View childAt = getChildAt(i5);
            if (childAt.getVisibility() != 8 && (kVar2 = (k) childAt.getLayoutParams()) != null && kVar2.f13a) {
                int i7 = kVar2.f14b;
                int i8 = i7 & 7;
                int i9 = i7 & 112;
                boolean z2 = true;
                boolean z3 = i9 == 48 || i9 == 80;
                if (i8 != 3 && i8 != 5) {
                    z2 = false;
                }
                int i10 = Integer.MIN_VALUE;
                if (z3) {
                    i4 = Integer.MIN_VALUE;
                    i10 = 1073741824;
                } else {
                    i4 = z2 ? 1073741824 : Integer.MIN_VALUE;
                }
                int i11 = ((ViewGroup.LayoutParams) kVar2).width;
                if (i11 != -2) {
                    if (i11 == -1) {
                        i11 = paddingLeft;
                    }
                    i10 = 1073741824;
                } else {
                    i11 = paddingLeft;
                }
                int i12 = ((ViewGroup.LayoutParams) kVar2).height;
                if (i12 == -2) {
                    i12 = measuredHeight;
                    i6 = i4;
                } else if (i12 == -1) {
                    i12 = measuredHeight;
                }
                childAt.measure(View.MeasureSpec.makeMeasureSpec(i11, i10), View.MeasureSpec.makeMeasureSpec(i12, i6));
                if (z3) {
                    measuredHeight -= childAt.getMeasuredHeight();
                } else if (z2) {
                    paddingLeft -= childAt.getMeasuredWidth();
                }
            }
            i5++;
        }
        View.MeasureSpec.makeMeasureSpec(paddingLeft, 1073741824);
        this.f346j = View.MeasureSpec.makeMeasureSpec(measuredHeight, 1073741824);
        this.f347k = false;
        int childCount2 = getChildCount();
        for (int i13 = 0; i13 < childCount2; i13++) {
            View childAt2 = getChildAt(i13);
            if (childAt2.getVisibility() != 8 && ((kVar = (k) childAt2.getLayoutParams()) == null || !kVar.f13a)) {
                kVar.getClass();
                childAt2.measure(View.MeasureSpec.makeMeasureSpec((int) (paddingLeft * 0.0f), 1073741824), this.f346j);
            }
        }
    }

    @Override // android.view.ViewGroup
    public final boolean onRequestFocusInDescendants(int i2, Rect rect) {
        int i3;
        int i4;
        int i5;
        int childCount = getChildCount();
        if ((i2 & 2) != 0) {
            i4 = 1;
            i5 = childCount;
            i3 = 0;
        } else {
            i3 = childCount - 1;
            i4 = -1;
            i5 = -1;
        }
        while (i3 != i5) {
            if (getChildAt(i3).getVisibility() == 0) {
                e();
            }
            i3 += i4;
        }
        return false;
    }

    @Override // android.view.View
    public final void onRestoreInstanceState(Parcelable parcelable) {
        if (!(parcelable instanceof SavedState)) {
            super.onRestoreInstanceState(parcelable);
            return;
        }
        SavedState savedState = (SavedState) parcelable;
        super.onRestoreInstanceState(savedState.f112a);
        this.f340d = savedState.f363d;
    }

    @Override // android.view.View
    public final Parcelable onSaveInstanceState() {
        SavedState savedState = new SavedState(super.onSaveInstanceState());
        savedState.f362c = 0;
        return savedState;
    }

    @Override // android.view.View
    public final void onSizeChanged(int i2, int i3, int i4, int i5) {
        super.onSizeChanged(i2, i3, i4, i5);
        if (i2 != i4) {
            int i6 = this.f342f;
            j(i2, i4, i6, i6);
        }
    }

    @Override // android.view.View
    public final boolean onTouchEvent(MotionEvent motionEvent) {
        if (motionEvent.getAction() == 0) {
            motionEvent.getEdgeFlags();
        }
        return false;
    }

    @Override // android.view.ViewGroup, android.view.ViewManager
    public final void removeView(View view) {
        if (this.f347k) {
            removeViewInLayout(view);
        } else {
            super.removeView(view);
        }
    }

    public void setAdapter(A.a aVar) {
        ArrayList arrayList = this.F;
        if (arrayList == null || arrayList.isEmpty()) {
            return;
        }
        int size = this.F.size();
        for (int i2 = 0; i2 < size; i2++) {
            ((c) ((m) this.F.get(i2))).f2a.a();
        }
    }

    public void setCurrentItem(int i2) {
        setScrollingCacheEnabled(false);
    }

    public void setOffscreenPageLimit(int i2) {
        if (i2 < 1) {
            i2 = 1;
        }
        if (i2 != this.f349m) {
            this.f349m = i2;
        }
    }

    @Deprecated
    public void setOnPageChangeListener(n nVar) {
        this.D = nVar;
    }

    public void setPageMargin(int i2) {
        int i3 = this.f342f;
        this.f342f = i2;
        int width = getWidth();
        j(width, width, i2, i3);
        requestLayout();
    }

    public void setPageMarginDrawable(Drawable drawable) {
        this.f343g = drawable;
        if (drawable != null) {
            refreshDrawableState();
        }
        setWillNotDraw(drawable == null);
        invalidate();
    }

    public void setScrollState(int i2) {
        if (this.H == i2) {
            return;
        }
        this.H = i2;
    }

    @Override // android.view.View
    public final boolean verifyDrawable(Drawable drawable) {
        return super.verifyDrawable(drawable) || drawable == this.f343g;
    }

    @Override // android.view.ViewGroup
    public final ViewGroup.LayoutParams generateLayoutParams(AttributeSet attributeSet) {
        Context context = getContext();
        k kVar = new k(context, attributeSet);
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, I);
        kVar.f14b = typedArrayObtainStyledAttributes.getInteger(0, 48);
        typedArrayObtainStyledAttributes.recycle();
        return kVar;
    }

    public void setPageMarginDrawable(int i2) {
        setPageMarginDrawable(i.a.b(getContext(), i2));
    }

    public ViewPager(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.f337a = new ArrayList();
        this.f338b = new j();
        this.f339c = new Rect();
        this.f344h = -3.4028235E38f;
        this.f345i = Float.MAX_VALUE;
        this.f349m = 1;
        this.f358v = -1;
        this.f333A = true;
        this.G = new g(this, 0);
        this.H = 0;
        g();
    }
}
