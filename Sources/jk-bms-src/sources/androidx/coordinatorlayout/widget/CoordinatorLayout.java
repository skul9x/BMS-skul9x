package androidx.coordinatorlayout.widget;

import A.e;
import android.content.Context;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Parcel;
import android.os.Parcelable;
import android.util.AttributeSet;
import android.util.SparseArray;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import androidx.coordinatorlayout.R$attr;
import androidx.coordinatorlayout.R$style;
import androidx.coordinatorlayout.R$styleable;
import androidx.core.widget.f;
import androidx.customview.view.AbsSavedState;
import androidx.fragment.app.i;
import d.g;
import f.d;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import l.b;
import l.c;
import m.AbstractC0013n;
import m.C0008i;
import m.InterfaceC0006g;
import m.N;
import m.p;
import m.x;

/* JADX INFO: loaded from: classes.dex */
public class CoordinatorLayout extends ViewGroup implements InterfaceC0006g {

    /* JADX INFO: renamed from: p, reason: collision with root package name */
    public static final String f23p;

    /* JADX INFO: renamed from: q, reason: collision with root package name */
    public static final Class[] f24q;

    /* JADX INFO: renamed from: r, reason: collision with root package name */
    public static final ThreadLocal f25r;

    /* JADX INFO: renamed from: s, reason: collision with root package name */
    public static final e f26s;

    /* JADX INFO: renamed from: t, reason: collision with root package name */
    public static final c f27t;

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final ArrayList f28a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final i f29b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public final ArrayList f30c;

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public boolean f31d;

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public boolean f32e;

    /* JADX INFO: renamed from: f, reason: collision with root package name */
    public final int[] f33f;

    /* JADX INFO: renamed from: g, reason: collision with root package name */
    public View f34g;

    /* JADX INFO: renamed from: h, reason: collision with root package name */
    public d f35h;

    /* JADX INFO: renamed from: i, reason: collision with root package name */
    public boolean f36i;

    /* JADX INFO: renamed from: j, reason: collision with root package name */
    public N f37j;

    /* JADX INFO: renamed from: k, reason: collision with root package name */
    public boolean f38k;

    /* JADX INFO: renamed from: l, reason: collision with root package name */
    public Drawable f39l;

    /* JADX INFO: renamed from: m, reason: collision with root package name */
    public ViewGroup.OnHierarchyChangeListener f40m;

    /* JADX INFO: renamed from: n, reason: collision with root package name */
    public f f41n;

    /* JADX INFO: renamed from: o, reason: collision with root package name */
    public final C0008i f42o;

    public static class SavedState extends AbsSavedState {
        public static final Parcelable.Creator<SavedState> CREATOR = new a();

        /* JADX INFO: renamed from: c, reason: collision with root package name */
        public SparseArray f43c;

        public SavedState(Parcel parcel, ClassLoader classLoader) {
            super(parcel, classLoader);
            int i2 = parcel.readInt();
            int[] iArr = new int[i2];
            parcel.readIntArray(iArr);
            Parcelable[] parcelableArray = parcel.readParcelableArray(classLoader);
            this.f43c = new SparseArray(i2);
            for (int i3 = 0; i3 < i2; i3++) {
                this.f43c.append(iArr[i3], parcelableArray[i3]);
            }
        }

        @Override // androidx.customview.view.AbsSavedState, android.os.Parcelable
        public final void writeToParcel(Parcel parcel, int i2) {
            super.writeToParcel(parcel, i2);
            SparseArray sparseArray = this.f43c;
            int size = sparseArray != null ? sparseArray.size() : 0;
            parcel.writeInt(size);
            int[] iArr = new int[size];
            Parcelable[] parcelableArr = new Parcelable[size];
            for (int i3 = 0; i3 < size; i3++) {
                iArr[i3] = this.f43c.keyAt(i3);
                parcelableArr[i3] = (Parcelable) this.f43c.valueAt(i3);
            }
            parcel.writeIntArray(iArr);
            parcel.writeParcelableArray(parcelableArr, i2);
        }
    }

    static {
        Package r0 = CoordinatorLayout.class.getPackage();
        f23p = r0 != null ? r0.getName() : null;
        f26s = new e();
        f24q = new Class[]{Context.class, AttributeSet.class};
        f25r = new ThreadLocal();
        f27t = new c();
    }

    public CoordinatorLayout(Context context) {
        this(context, null);
    }

    public static Rect f() {
        Rect rect = (Rect) f27t.a();
        return rect == null ? new Rect() : rect;
    }

    public static void j(int i2, Rect rect, Rect rect2, f.c cVar, int i3, int i4) {
        int iWidth;
        int iHeight;
        int i5 = cVar.f429b;
        if (i5 == 0) {
            i5 = 17;
        }
        int absoluteGravity = Gravity.getAbsoluteGravity(i5, i2);
        int i6 = cVar.f430c;
        if ((i6 & 7) == 0) {
            i6 |= 8388611;
        }
        if ((i6 & 112) == 0) {
            i6 |= 48;
        }
        int absoluteGravity2 = Gravity.getAbsoluteGravity(i6, i2);
        int i7 = absoluteGravity & 7;
        int i8 = absoluteGravity & 112;
        int i9 = absoluteGravity2 & 7;
        int i10 = absoluteGravity2 & 112;
        if (i9 != 1) {
            iWidth = i9 != 5 ? rect.left : rect.right;
        } else {
            iWidth = rect.left + (rect.width() / 2);
        }
        if (i10 != 16) {
            iHeight = i10 != 80 ? rect.top : rect.bottom;
        } else {
            iHeight = rect.top + (rect.height() / 2);
        }
        if (i7 == 1) {
            iWidth -= i3 / 2;
        } else if (i7 != 5) {
            iWidth -= i3;
        }
        if (i8 == 16) {
            iHeight -= i4 / 2;
        } else if (i8 != 80) {
            iHeight -= i4;
        }
        rect2.set(iWidth, iHeight, i3 + iWidth, i4 + iHeight);
    }

    public static f.c k(View view) {
        f.c cVar = (f.c) view.getLayoutParams();
        if (!cVar.f428a) {
            f.a aVar = null;
            for (Class<?> superclass = view.getClass(); superclass != null; superclass = superclass.getSuperclass()) {
                aVar = (f.a) superclass.getAnnotation(f.a.class);
                if (aVar != null) {
                    break;
                }
            }
            if (aVar != null) {
                try {
                    if (aVar.value().getDeclaredConstructor(null).newInstance(null) != null) {
                        throw new ClassCastException();
                    }
                } catch (Exception unused) {
                    aVar.value().getClass();
                }
            }
            cVar.f428a = true;
        }
        return cVar;
    }

    public static void p(View view, int i2) {
        f.c cVar = (f.c) view.getLayoutParams();
        int i3 = cVar.f435h;
        if (i3 != i2) {
            Field field = x.f528a;
            view.offsetLeftAndRight(i2 - i3);
            cVar.f435h = i2;
        }
    }

    public static void q(View view, int i2) {
        f.c cVar = (f.c) view.getLayoutParams();
        int i3 = cVar.f436i;
        if (i3 != i2) {
            Field field = x.f528a;
            view.offsetTopAndBottom(i2 - i3);
            cVar.f436i = i2;
        }
    }

    @Override // m.InterfaceC0006g
    public final void a(int i2, int i3, int[] iArr, int i4) {
        int childCount = getChildCount();
        for (int i5 = 0; i5 < childCount; i5++) {
            View childAt = getChildAt(i5);
            if (childAt.getVisibility() != 8) {
                ((f.c) childAt.getLayoutParams()).getClass();
            }
        }
        iArr[0] = 0;
        iArr[1] = 0;
    }

    @Override // m.InterfaceC0006g
    public final void b(int i2, int i3) {
        int childCount = getChildCount();
        for (int i4 = 0; i4 < childCount; i4++) {
            View childAt = getChildAt(i4);
            if (childAt.getVisibility() != 8) {
                ((f.c) childAt.getLayoutParams()).getClass();
            }
        }
    }

    @Override // m.InterfaceC0006g
    public final void c(View view, View view2, int i2, int i3) {
        C0008i c0008i = this.f42o;
        if (i3 == 1) {
            c0008i.f514b = i2;
        } else {
            c0008i.f513a = i2;
        }
        this.f34g = view2;
        int childCount = getChildCount();
        for (int i4 = 0; i4 < childCount; i4++) {
            ((f.c) getChildAt(i4).getLayoutParams()).getClass();
        }
    }

    @Override // android.view.ViewGroup
    public final boolean checkLayoutParams(ViewGroup.LayoutParams layoutParams) {
        return (layoutParams instanceof f.c) && super.checkLayoutParams(layoutParams);
    }

    @Override // m.InterfaceC0006g
    public final boolean d(int i2, int i3) {
        int childCount = getChildCount();
        for (int i4 = 0; i4 < childCount; i4++) {
            View childAt = getChildAt(i4);
            if (childAt.getVisibility() != 8) {
                ((f.c) childAt.getLayoutParams()).getClass();
            }
        }
        return false;
    }

    @Override // android.view.ViewGroup
    public final boolean drawChild(Canvas canvas, View view, long j2) {
        ((f.c) view.getLayoutParams()).getClass();
        return super.drawChild(canvas, view, j2);
    }

    @Override // android.view.ViewGroup, android.view.View
    public final void drawableStateChanged() {
        super.drawableStateChanged();
        int[] drawableState = getDrawableState();
        Drawable drawable = this.f39l;
        if ((drawable == null || !drawable.isStateful()) ? false : drawable.setState(drawableState)) {
            invalidate();
        }
    }

    @Override // m.InterfaceC0006g
    public final void e(View view, int i2) {
        C0008i c0008i = this.f42o;
        if (i2 == 1) {
            c0008i.f514b = 0;
        } else {
            c0008i.f513a = 0;
        }
        int childCount = getChildCount();
        for (int i3 = 0; i3 < childCount; i3++) {
            ((f.c) getChildAt(i3).getLayoutParams()).getClass();
        }
        this.f34g = null;
    }

    public final void g(f.c cVar, Rect rect, int i2, int i3) {
        int width = getWidth();
        int height = getHeight();
        int iMax = Math.max(getPaddingLeft() + ((ViewGroup.MarginLayoutParams) cVar).leftMargin, Math.min(rect.left, ((width - getPaddingRight()) - i2) - ((ViewGroup.MarginLayoutParams) cVar).rightMargin));
        int iMax2 = Math.max(getPaddingTop() + ((ViewGroup.MarginLayoutParams) cVar).topMargin, Math.min(rect.top, ((height - getPaddingBottom()) - i3) - ((ViewGroup.MarginLayoutParams) cVar).bottomMargin));
        rect.set(iMax, iMax2, i2 + iMax, i3 + iMax2);
    }

    @Override // android.view.ViewGroup
    public final ViewGroup.LayoutParams generateDefaultLayoutParams() {
        return new f.c();
    }

    @Override // android.view.ViewGroup
    public final ViewGroup.LayoutParams generateLayoutParams(AttributeSet attributeSet) {
        return new f.c(getContext(), attributeSet);
    }

    public final List<View> getDependencySortedChildren() {
        n();
        return Collections.unmodifiableList(this.f28a);
    }

    public final N getLastWindowInsets() {
        return this.f37j;
    }

    @Override // android.view.ViewGroup
    public int getNestedScrollAxes() {
        C0008i c0008i = this.f42o;
        return c0008i.f514b | c0008i.f513a;
    }

    public Drawable getStatusBarBackground() {
        return this.f39l;
    }

    @Override // android.view.View
    public int getSuggestedMinimumHeight() {
        return Math.max(super.getSuggestedMinimumHeight(), getPaddingBottom() + getPaddingTop());
    }

    @Override // android.view.View
    public int getSuggestedMinimumWidth() {
        return Math.max(super.getSuggestedMinimumWidth(), getPaddingRight() + getPaddingLeft());
    }

    public final void h(View view, Rect rect, boolean z2) {
        if (view.isLayoutRequested() || view.getVisibility() == 8) {
            rect.setEmpty();
        } else if (z2) {
            i(rect, view);
        } else {
            rect.set(view.getLeft(), view.getTop(), view.getRight(), view.getBottom());
        }
    }

    public final void i(Rect rect, View view) {
        ThreadLocal threadLocal = f.e.f441a;
        rect.set(0, 0, view.getWidth(), view.getHeight());
        ThreadLocal threadLocal2 = f.e.f441a;
        Matrix matrix = (Matrix) threadLocal2.get();
        if (matrix == null) {
            matrix = new Matrix();
            threadLocal2.set(matrix);
        } else {
            matrix.reset();
        }
        f.e.a(this, view, matrix);
        ThreadLocal threadLocal3 = f.e.f442b;
        RectF rectF = (RectF) threadLocal3.get();
        if (rectF == null) {
            rectF = new RectF();
            threadLocal3.set(rectF);
        }
        rectF.set(rect);
        matrix.mapRect(rectF);
        rect.set((int) (rectF.left + 0.5f), (int) (rectF.top + 0.5f), (int) (rectF.right + 0.5f), (int) (rectF.bottom + 0.5f));
    }

    /* JADX WARN: Code duplicated, block: B:26:0x00db  */
    /* JADX WARN: Code duplicated, block: B:94:0x0261  */
    public final void l(int i2) {
        int i3;
        Rect rect;
        int i4;
        Rect rect2;
        int i5;
        Rect rect3;
        int i6;
        ArrayList arrayList;
        boolean z2;
        int i7;
        int i8;
        int i9;
        int width;
        int i10;
        int i11;
        int i12;
        int height;
        int i13;
        int i14;
        int i15;
        c cVar;
        int i16 = i2;
        Field field = x.f528a;
        int layoutDirection = getLayoutDirection();
        ArrayList arrayList2 = this.f28a;
        int size = arrayList2.size();
        Rect rectF = f();
        Rect rectF2 = f();
        Rect rectF3 = f();
        int i17 = 0;
        while (true) {
            c cVar2 = f27t;
            if (i17 >= size) {
                Rect rect4 = rectF3;
                Rect rect5 = rectF2;
                Rect rect6 = rectF;
                rect6.setEmpty();
                cVar2.b(rect6);
                rect5.setEmpty();
                cVar2.b(rect5);
                rect4.setEmpty();
                cVar2.b(rect4);
                return;
            }
            View view = (View) arrayList2.get(i17);
            f.c cVar3 = (f.c) view.getLayoutParams();
            if (i16 == 0 && view.getVisibility() == 8) {
                i5 = i16;
                i4 = layoutDirection;
                i3 = i17;
                rect3 = rectF3;
                rect = rectF2;
                rect2 = rectF;
                i6 = size;
                arrayList = arrayList2;
            } else {
                int i18 = 0;
                while (i18 < i17) {
                    if (cVar3.f438k == ((View) arrayList2.get(i18))) {
                        f.c cVar4 = (f.c) view.getLayoutParams();
                        if (cVar4.f437j != null) {
                            Rect rectF4 = f();
                            Rect rectF5 = f();
                            Rect rectF6 = f();
                            i(rectF4, cVar4.f437j);
                            h(view, rectF5, false);
                            int measuredWidth = view.getMeasuredWidth();
                            int measuredHeight = view.getMeasuredHeight();
                            cVar = cVar2;
                            j(layoutDirection, rectF4, rectF6, cVar4, measuredWidth, measuredHeight);
                            if (rectF6.left == rectF5.left) {
                                int i19 = rectF6.top;
                                int i20 = rectF5.top;
                            }
                            g(cVar4, rectF6, measuredWidth, measuredHeight);
                            int i21 = rectF6.left - rectF5.left;
                            int i22 = rectF6.top - rectF5.top;
                            if (i21 != 0) {
                                Field field2 = x.f528a;
                                view.offsetLeftAndRight(i21);
                            }
                            if (i22 != 0) {
                                Field field3 = x.f528a;
                                view.offsetTopAndBottom(i22);
                            }
                            rectF4.setEmpty();
                            cVar.b(rectF4);
                            rectF5.setEmpty();
                            cVar.b(rectF5);
                            rectF6.setEmpty();
                            cVar.b(rectF6);
                        } else {
                            cVar = cVar2;
                        }
                    } else {
                        cVar = cVar2;
                    }
                    i18++;
                    cVar2 = cVar;
                    size = size;
                    arrayList2 = arrayList2;
                    layoutDirection = layoutDirection;
                    cVar3 = cVar3;
                    i17 = i17;
                    rectF3 = rectF3;
                    rectF2 = rectF2;
                    rectF = rectF;
                }
                f.c cVar5 = cVar3;
                int i23 = layoutDirection;
                b bVar = cVar2;
                i3 = i17;
                Rect rect7 = rectF3;
                rect = rectF2;
                Rect rect8 = rectF;
                ArrayList arrayList3 = arrayList2;
                int i24 = size;
                h(view, rect, true);
                if (cVar5.f433f == 0 || rect.isEmpty()) {
                    i4 = i23;
                    rect2 = rect8;
                } else {
                    i4 = i23;
                    int absoluteGravity = Gravity.getAbsoluteGravity(cVar5.f433f, i4);
                    int i25 = absoluteGravity & 112;
                    if (i25 == 48) {
                        rect2 = rect8;
                        rect2.top = Math.max(rect2.top, rect.bottom);
                    } else if (i25 != 80) {
                        rect2 = rect8;
                    } else {
                        rect2 = rect8;
                        rect2.bottom = Math.max(rect2.bottom, getHeight() - rect.top);
                    }
                    int i26 = absoluteGravity & 7;
                    if (i26 == 3) {
                        rect2.left = Math.max(rect2.left, rect.right);
                    } else if (i26 == 5) {
                        rect2.right = Math.max(rect2.right, getWidth() - rect.left);
                    }
                }
                if (cVar5.f434g != 0 && view.getVisibility() == 0) {
                    Field field4 = x.f528a;
                    if (view.isLaidOut() && view.getWidth() > 0 && view.getHeight() > 0) {
                        f.c cVar6 = (f.c) view.getLayoutParams();
                        cVar6.getClass();
                        Rect rectF7 = f();
                        Rect rectF8 = f();
                        rectF8.set(view.getLeft(), view.getTop(), view.getRight(), view.getBottom());
                        rectF7.set(rectF8);
                        rectF8.setEmpty();
                        bVar.b(rectF8);
                        if (rectF7.isEmpty()) {
                            rectF7.setEmpty();
                            bVar.b(rectF7);
                        } else {
                            int absoluteGravity2 = Gravity.getAbsoluteGravity(cVar6.f434g, i4);
                            if ((absoluteGravity2 & 48) != 48 || (i14 = (rectF7.top - ((ViewGroup.MarginLayoutParams) cVar6).topMargin) - cVar6.f436i) >= (i15 = rect2.top)) {
                                z2 = false;
                            } else {
                                q(view, i15 - i14);
                                z2 = true;
                            }
                            if ((absoluteGravity2 & 80) == 80 && (height = ((getHeight() - rectF7.bottom) - ((ViewGroup.MarginLayoutParams) cVar6).bottomMargin) + cVar6.f436i) < (i13 = rect2.bottom)) {
                                q(view, height - i13);
                                z2 = true;
                            }
                            if (z2) {
                                i7 = 0;
                            } else {
                                i7 = 0;
                                q(view, 0);
                            }
                            if ((absoluteGravity2 & 3) != 3 || (i11 = (rectF7.left - ((ViewGroup.MarginLayoutParams) cVar6).leftMargin) - cVar6.f435h) >= (i12 = rect2.left)) {
                                i8 = i7;
                            } else {
                                p(view, i12 - i11);
                                i8 = 1;
                            }
                            if ((absoluteGravity2 & 5) != 5 || (width = ((getWidth() - rectF7.right) - ((ViewGroup.MarginLayoutParams) cVar6).rightMargin) + cVar6.f435h) >= (i10 = rect2.right)) {
                                i9 = i8;
                            } else {
                                p(view, width - i10);
                                i9 = 1;
                            }
                            if (i9 == 0) {
                                p(view, i7);
                            }
                            rectF7.setEmpty();
                            bVar.b(rectF7);
                        }
                    }
                }
                i5 = i2;
                if (i5 != 2) {
                    rect3 = rect7;
                    rect3.set(((f.c) view.getLayoutParams()).f439l);
                    if (rect3.equals(rect)) {
                        i6 = i24;
                        arrayList = arrayList3;
                    } else {
                        ((f.c) view.getLayoutParams()).f439l.set(rect);
                    }
                } else {
                    rect3 = rect7;
                }
                int i27 = i3 + 1;
                i6 = i24;
                while (true) {
                    arrayList = arrayList3;
                    if (i27 < i6) {
                        ((f.c) ((View) arrayList.get(i27)).getLayoutParams()).getClass();
                        i27++;
                        arrayList3 = arrayList;
                    }
                }
            }
            i17 = i3 + 1;
            rectF2 = rect;
            i16 = i5;
            rectF3 = rect3;
            arrayList2 = arrayList;
            size = i6;
            rectF = rect2;
            layoutDirection = i4;
        }
    }

    public final void m(MotionEvent motionEvent) {
        motionEvent.getActionMasked();
        ArrayList arrayList = this.f30c;
        arrayList.clear();
        boolean zIsChildrenDrawingOrderEnabled = isChildrenDrawingOrderEnabled();
        int childCount = getChildCount();
        for (int i2 = childCount - 1; i2 >= 0; i2--) {
            arrayList.add(getChildAt(zIsChildrenDrawingOrderEnabled ? getChildDrawingOrder(childCount, i2) : i2));
        }
        e eVar = f26s;
        if (eVar != null) {
            Collections.sort(arrayList, eVar);
        }
        int size = arrayList.size();
        for (int i3 = 0; i3 < size; i3++) {
            ((f.c) ((View) arrayList.get(i3)).getLayoutParams()).getClass();
        }
        arrayList.clear();
    }

    /* JADX WARN: Code duplicated, block: B:100:0x0089 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:33:0x007c A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:34:0x007e  */
    /* JADX WARN: Code duplicated, block: B:36:0x0084  */
    /* JADX WARN: Code duplicated, block: B:39:0x0091  */
    /*  JADX ERROR: JadxRuntimeException in pass: RegionMakerVisitor
        jadx.core.utils.exceptions.JadxRuntimeException: Not found exit edge by exit block: B:40:0x0095
        	at jadx.core.dex.visitors.regions.maker.LoopRegionMaker.checkLoopExits(LoopRegionMaker.java:272)
        	at jadx.core.dex.visitors.regions.maker.LoopRegionMaker.makeLoopRegion(LoopRegionMaker.java:237)
        	at jadx.core.dex.visitors.regions.maker.LoopRegionMaker.process(LoopRegionMaker.java:80)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.traverse(RegionMaker.java:92)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.makeRegion(RegionMaker.java:69)
        	at jadx.core.dex.visitors.regions.maker.IfRegionMaker.process(IfRegionMaker.java:117)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.traverse(RegionMaker.java:109)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.makeRegion(RegionMaker.java:69)
        	at jadx.core.dex.visitors.regions.maker.IfRegionMaker.process(IfRegionMaker.java:111)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.traverse(RegionMaker.java:109)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.makeRegion(RegionMaker.java:69)
        	at jadx.core.dex.visitors.regions.maker.IfRegionMaker.process(IfRegionMaker.java:111)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.traverse(RegionMaker.java:109)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.makeRegion(RegionMaker.java:69)
        	at jadx.core.dex.visitors.regions.maker.IfRegionMaker.process(IfRegionMaker.java:111)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.traverse(RegionMaker.java:109)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.makeRegion(RegionMaker.java:69)
        	at jadx.core.dex.visitors.regions.maker.LoopRegionMaker.makeEndlessLoop(LoopRegionMaker.java:590)
        	at jadx.core.dex.visitors.regions.maker.LoopRegionMaker.process(LoopRegionMaker.java:82)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.traverse(RegionMaker.java:92)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.makeRegion(RegionMaker.java:69)
        	at jadx.core.dex.visitors.regions.maker.IfRegionMaker.process(IfRegionMaker.java:117)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.traverse(RegionMaker.java:109)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.makeRegion(RegionMaker.java:69)
        	at jadx.core.dex.visitors.regions.maker.IfRegionMaker.process(IfRegionMaker.java:117)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.traverse(RegionMaker.java:109)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.makeRegion(RegionMaker.java:69)
        	at jadx.core.dex.visitors.regions.maker.IfRegionMaker.process(IfRegionMaker.java:111)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.traverse(RegionMaker.java:109)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.makeRegion(RegionMaker.java:69)
        	at jadx.core.dex.visitors.regions.maker.LoopRegionMaker.makeEndlessLoop(LoopRegionMaker.java:590)
        	at jadx.core.dex.visitors.regions.maker.LoopRegionMaker.process(LoopRegionMaker.java:82)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.traverse(RegionMaker.java:92)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.makeRegion(RegionMaker.java:69)
        	at jadx.core.dex.visitors.regions.maker.RegionMaker.makeMthRegion(RegionMaker.java:49)
        	at jadx.core.dex.visitors.regions.RegionMakerVisitor.visit(RegionMakerVisitor.java:25)
        */
    public final void n() {
        /*
            Method dump skipped, instruction units count: 393
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: androidx.coordinatorlayout.widget.CoordinatorLayout.n():void");
    }

    public final void o() {
        int childCount = getChildCount();
        for (int i2 = 0; i2 < childCount; i2++) {
            ((f.c) getChildAt(i2).getLayoutParams()).getClass();
        }
        for (int i3 = 0; i3 < childCount; i3++) {
            ((f.c) getChildAt(i3).getLayoutParams()).getClass();
        }
        this.f31d = false;
    }

    @Override // android.view.ViewGroup, android.view.View
    public final void onAttachedToWindow() {
        super.onAttachedToWindow();
        o();
        if (this.f36i) {
            if (this.f35h == null) {
                this.f35h = new d(this);
            }
            getViewTreeObserver().addOnPreDrawListener(this.f35h);
        }
        if (this.f37j == null) {
            Field field = x.f528a;
            if (getFitsSystemWindows()) {
                AbstractC0013n.c(this);
            }
        }
        this.f32e = true;
    }

    @Override // android.view.ViewGroup, android.view.View
    public final void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        o();
        if (this.f36i && this.f35h != null) {
            getViewTreeObserver().removeOnPreDrawListener(this.f35h);
        }
        View view = this.f34g;
        if (view != null) {
            e(view, 0);
        }
        this.f32e = false;
    }

    @Override // android.view.View
    public final void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (!this.f38k || this.f39l == null) {
            return;
        }
        N n2 = this.f37j;
        int iA = n2 != null ? n2.a() : 0;
        if (iA > 0) {
            this.f39l.setBounds(0, 0, getWidth(), iA);
            this.f39l.draw(canvas);
        }
    }

    @Override // android.view.ViewGroup
    public final boolean onInterceptTouchEvent(MotionEvent motionEvent) {
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked == 0) {
            o();
        }
        m(motionEvent);
        if (actionMasked != 1 && actionMasked != 3) {
            return false;
        }
        o();
        return false;
    }

    @Override // android.view.ViewGroup, android.view.View
    public final void onLayout(boolean z2, int i2, int i3, int i4, int i5) throws Throwable {
        ArrayList arrayList;
        int i6;
        int i7;
        Rect rect;
        Field field = x.f528a;
        int layoutDirection = getLayoutDirection();
        ArrayList arrayList2 = this.f28a;
        int size = arrayList2.size();
        int i8 = 0;
        while (i8 < size) {
            View view = (View) arrayList2.get(i8);
            if (view.getVisibility() == 8) {
                arrayList = arrayList2;
            } else {
                ((f.c) view.getLayoutParams()).getClass();
                f.c cVar = (f.c) view.getLayoutParams();
                View view2 = cVar.f437j;
                if (view2 == null && cVar.f432e != -1) {
                    throw new IllegalStateException("An anchor may not be changed after CoordinatorLayout measurement begins before layout is complete.");
                }
                c cVar2 = f27t;
                if (view2 != null) {
                    Rect rectF = f();
                    Rect rectF2 = f();
                    try {
                        i(rectF, view2);
                        f.c cVar3 = (f.c) view.getLayoutParams();
                        int measuredWidth = view.getMeasuredWidth();
                        int measuredHeight = view.getMeasuredHeight();
                        arrayList = arrayList2;
                        rect = rectF2;
                        try {
                            j(layoutDirection, rectF, rectF2, cVar3, measuredWidth, measuredHeight);
                            g(cVar3, rect, measuredWidth, measuredHeight);
                            view.layout(rect.left, rect.top, rect.right, rect.bottom);
                            rectF.setEmpty();
                            cVar2.b(rectF);
                            rect.setEmpty();
                            cVar2.b(rect);
                        } catch (Throwable th) {
                            th = th;
                            rectF.setEmpty();
                            cVar2.b(rectF);
                            rect.setEmpty();
                            cVar2.b(rect);
                            throw th;
                        }
                    } catch (Throwable th2) {
                        th = th2;
                        rect = rectF2;
                    }
                } else {
                    arrayList = arrayList2;
                    int i9 = cVar.f431d;
                    if (i9 >= 0) {
                        f.c cVar4 = (f.c) view.getLayoutParams();
                        int i10 = cVar4.f429b;
                        if (i10 == 0) {
                            i10 = 8388661;
                        }
                        int absoluteGravity = Gravity.getAbsoluteGravity(i10, layoutDirection);
                        int i11 = absoluteGravity & 7;
                        int i12 = absoluteGravity & 112;
                        int width = getWidth();
                        int height = getHeight();
                        int measuredWidth2 = view.getMeasuredWidth();
                        int measuredHeight2 = view.getMeasuredHeight();
                        if (layoutDirection == 1) {
                            i9 = width - i9;
                        }
                        int[] iArr = this.f33f;
                        if (iArr != null && i9 >= 0 && i9 < iArr.length) {
                            i6 = iArr[i9];
                        } else {
                            toString();
                            i6 = 0;
                        }
                        int i13 = i6 - measuredWidth2;
                        if (i11 == 1) {
                            i13 += measuredWidth2 / 2;
                        } else if (i11 == 5) {
                            i13 += measuredWidth2;
                        }
                        if (i12 != 16) {
                            i7 = i12 != 80 ? 0 : measuredHeight2;
                        } else {
                            i7 = measuredHeight2 / 2;
                        }
                        int iMax = Math.max(getPaddingLeft() + ((ViewGroup.MarginLayoutParams) cVar4).leftMargin, Math.min(i13, ((width - getPaddingRight()) - measuredWidth2) - ((ViewGroup.MarginLayoutParams) cVar4).rightMargin));
                        int iMax2 = Math.max(getPaddingTop() + ((ViewGroup.MarginLayoutParams) cVar4).topMargin, Math.min(i7, ((height - getPaddingBottom()) - measuredHeight2) - ((ViewGroup.MarginLayoutParams) cVar4).bottomMargin));
                        view.layout(iMax, iMax2, measuredWidth2 + iMax, measuredHeight2 + iMax2);
                    } else {
                        f.c cVar5 = (f.c) view.getLayoutParams();
                        Rect rectF3 = f();
                        rectF3.set(getPaddingLeft() + ((ViewGroup.MarginLayoutParams) cVar5).leftMargin, getPaddingTop() + ((ViewGroup.MarginLayoutParams) cVar5).topMargin, (getWidth() - getPaddingRight()) - ((ViewGroup.MarginLayoutParams) cVar5).rightMargin, (getHeight() - getPaddingBottom()) - ((ViewGroup.MarginLayoutParams) cVar5).bottomMargin);
                        if (this.f37j != null) {
                            Field field2 = x.f528a;
                            if (getFitsSystemWindows() && !view.getFitsSystemWindows()) {
                                rectF3.left = this.f37j.f494a.g().f463a + rectF3.left;
                                rectF3.top = this.f37j.a() + rectF3.top;
                                rectF3.right -= this.f37j.f494a.g().f465c;
                                rectF3.bottom -= this.f37j.f494a.g().f466d;
                            }
                        }
                        Rect rectF4 = f();
                        int i14 = cVar5.f429b;
                        if ((i14 & 7) == 0) {
                            i14 |= 8388611;
                        }
                        if ((i14 & 112) == 0) {
                            i14 |= 48;
                        }
                        Gravity.apply(i14, view.getMeasuredWidth(), view.getMeasuredHeight(), rectF3, rectF4, layoutDirection);
                        view.layout(rectF4.left, rectF4.top, rectF4.right, rectF4.bottom);
                        rectF3.setEmpty();
                        cVar2.b(rectF3);
                        rectF4.setEmpty();
                        cVar2.b(rectF4);
                    }
                }
            }
            i8++;
            arrayList2 = arrayList;
        }
    }

    /* JADX WARN: Code duplicated, block: B:62:0x00fb  */
    /* JADX WARN: Code duplicated, block: B:71:0x011c A[ADDED_TO_REGION] */
    /* JADX WARN: Code duplicated, block: B:72:0x011e  */
    /* JADX WARN: Code duplicated, block: B:80:0x0137  */
    /* JADX WARN: Code duplicated, block: B:83:0x0173  */
    @Override // android.view.View
    public final void onMeasure(int i2, int i3) {
        boolean z2;
        int i4;
        int i5;
        int iMax;
        int i6;
        int i7;
        int i8;
        int i9;
        int i10;
        int absoluteGravity;
        n();
        int childCount = getChildCount();
        int i11 = 0;
        loop0: while (true) {
            if (i11 >= childCount) {
                z2 = false;
                break;
            }
            View childAt = getChildAt(i11);
            g gVar = (g) this.f29b.f211b;
            int i12 = gVar.f401c;
            for (int i13 = 0; i13 < i12; i13++) {
                ArrayList arrayList = (ArrayList) gVar.h(i13);
                if (arrayList != null && arrayList.contains(childAt)) {
                    z2 = true;
                    break loop0;
                }
            }
            i11++;
        }
        if (z2 != this.f36i) {
            if (z2) {
                if (this.f32e) {
                    if (this.f35h == null) {
                        this.f35h = new d(this);
                    }
                    getViewTreeObserver().addOnPreDrawListener(this.f35h);
                }
                this.f36i = true;
            } else {
                if (this.f32e && this.f35h != null) {
                    getViewTreeObserver().removeOnPreDrawListener(this.f35h);
                }
                this.f36i = false;
            }
        }
        int paddingLeft = getPaddingLeft();
        int paddingTop = getPaddingTop();
        int paddingRight = getPaddingRight();
        int paddingBottom = getPaddingBottom();
        Field field = x.f528a;
        int layoutDirection = getLayoutDirection();
        boolean z3 = layoutDirection == 1;
        int mode = View.MeasureSpec.getMode(i2);
        int size = View.MeasureSpec.getSize(i2);
        int mode2 = View.MeasureSpec.getMode(i3);
        int size2 = View.MeasureSpec.getSize(i3);
        int i14 = paddingLeft + paddingRight;
        int i15 = paddingTop + paddingBottom;
        int suggestedMinimumWidth = getSuggestedMinimumWidth();
        int suggestedMinimumHeight = getSuggestedMinimumHeight();
        boolean z4 = this.f37j != null && getFitsSystemWindows();
        ArrayList arrayList2 = this.f28a;
        int size3 = arrayList2.size();
        int i16 = suggestedMinimumWidth;
        int i17 = suggestedMinimumHeight;
        int iCombineMeasuredStates = 0;
        int i18 = 0;
        while (i18 < size3) {
            View view = (View) arrayList2.get(i18);
            if (view.getVisibility() == 8) {
                i8 = i18;
            } else {
                f.c cVar = (f.c) view.getLayoutParams();
                int i19 = cVar.f431d;
                if (i19 < 0 || mode == 0) {
                    i4 = iCombineMeasuredStates;
                    i5 = i18;
                } else {
                    i4 = iCombineMeasuredStates;
                    int[] iArr = this.f33f;
                    if (iArr == null) {
                        toString();
                        i5 = i18;
                    } else {
                        i5 = i18;
                        if (i19 < 0 || i19 >= iArr.length) {
                            toString();
                        } else {
                            i9 = iArr[i19];
                        }
                        i10 = cVar.f429b;
                        if (i10 == 0) {
                            i10 = 8388661;
                        }
                        absoluteGravity = Gravity.getAbsoluteGravity(i10, layoutDirection) & 7;
                        if (!(absoluteGravity == 3 || z3) || (absoluteGravity == 5 && z3)) {
                            iMax = Math.max(0, (size - paddingRight) - i9);
                        } else if ((absoluteGravity != 5 && !z3) || (absoluteGravity == 3 && z3)) {
                            iMax = Math.max(0, i9 - paddingLeft);
                        }
                        if (z4 || view.getFitsSystemWindows()) {
                            i6 = i2;
                            i7 = i3;
                        } else {
                            int i20 = this.f37j.f494a.g().f465c + this.f37j.f494a.g().f463a;
                            int iA = this.f37j.f494a.g().f466d + this.f37j.a();
                            int iMakeMeasureSpec = View.MeasureSpec.makeMeasureSpec(size - i20, mode);
                            int iMakeMeasureSpec2 = View.MeasureSpec.makeMeasureSpec(size2 - iA, mode2);
                            i6 = iMakeMeasureSpec;
                            i7 = iMakeMeasureSpec2;
                        }
                        int i21 = i4;
                        i8 = i5;
                        measureChildWithMargins(view, i6, iMax, i7, 0);
                        int iMax2 = Math.max(i16, view.getMeasuredWidth() + i14 + ((ViewGroup.MarginLayoutParams) cVar).leftMargin + ((ViewGroup.MarginLayoutParams) cVar).rightMargin);
                        int iMax3 = Math.max(i17, view.getMeasuredHeight() + i15 + ((ViewGroup.MarginLayoutParams) cVar).topMargin + ((ViewGroup.MarginLayoutParams) cVar).bottomMargin);
                        i16 = iMax2;
                        iCombineMeasuredStates = View.combineMeasuredStates(i21, view.getMeasuredState());
                        i17 = iMax3;
                    }
                    i9 = 0;
                    i10 = cVar.f429b;
                    if (i10 == 0) {
                        i10 = 8388661;
                    }
                    absoluteGravity = Gravity.getAbsoluteGravity(i10, layoutDirection) & 7;
                    if (absoluteGravity == 3) {
                        if (absoluteGravity != 5) {
                        }
                    } else if (absoluteGravity != 5) {
                    }
                    if (z4) {
                        i6 = i2;
                        i7 = i3;
                    } else {
                        i6 = i2;
                        i7 = i3;
                    }
                    int i22 = i4;
                    i8 = i5;
                    measureChildWithMargins(view, i6, iMax, i7, 0);
                    int iMax4 = Math.max(i16, view.getMeasuredWidth() + i14 + ((ViewGroup.MarginLayoutParams) cVar).leftMargin + ((ViewGroup.MarginLayoutParams) cVar).rightMargin);
                    int iMax5 = Math.max(i17, view.getMeasuredHeight() + i15 + ((ViewGroup.MarginLayoutParams) cVar).topMargin + ((ViewGroup.MarginLayoutParams) cVar).bottomMargin);
                    i16 = iMax4;
                    iCombineMeasuredStates = View.combineMeasuredStates(i22, view.getMeasuredState());
                    i17 = iMax5;
                }
                iMax = 0;
                if (z4) {
                    i6 = i2;
                    i7 = i3;
                } else {
                    i6 = i2;
                    i7 = i3;
                }
                int i23 = i4;
                i8 = i5;
                measureChildWithMargins(view, i6, iMax, i7, 0);
                int iMax6 = Math.max(i16, view.getMeasuredWidth() + i14 + ((ViewGroup.MarginLayoutParams) cVar).leftMargin + ((ViewGroup.MarginLayoutParams) cVar).rightMargin);
                int iMax7 = Math.max(i17, view.getMeasuredHeight() + i15 + ((ViewGroup.MarginLayoutParams) cVar).topMargin + ((ViewGroup.MarginLayoutParams) cVar).bottomMargin);
                i16 = iMax6;
                iCombineMeasuredStates = View.combineMeasuredStates(i23, view.getMeasuredState());
                i17 = iMax7;
            }
            i18 = i8 + 1;
            size3 = size3;
            arrayList2 = arrayList2;
        }
        int i24 = i16;
        int i25 = iCombineMeasuredStates;
        setMeasuredDimension(View.resolveSizeAndState(i24, i2, (-16777216) & i25), View.resolveSizeAndState(i17, i3, i25 << 16));
    }

    @Override // android.view.ViewGroup, android.view.ViewParent
    public final boolean onNestedFling(View view, float f2, float f3, boolean z2) {
        int childCount = getChildCount();
        for (int i2 = 0; i2 < childCount; i2++) {
            View childAt = getChildAt(i2);
            if (childAt.getVisibility() != 8) {
                ((f.c) childAt.getLayoutParams()).getClass();
            }
        }
        return false;
    }

    @Override // android.view.ViewGroup, android.view.ViewParent
    public final boolean onNestedPreFling(View view, float f2, float f3) {
        int childCount = getChildCount();
        for (int i2 = 0; i2 < childCount; i2++) {
            View childAt = getChildAt(i2);
            if (childAt.getVisibility() != 8) {
                ((f.c) childAt.getLayoutParams()).getClass();
            }
        }
        return false;
    }

    @Override // android.view.ViewGroup, android.view.ViewParent
    public final void onNestedPreScroll(View view, int i2, int i3, int[] iArr) {
        a(i2, i3, iArr, 0);
    }

    @Override // android.view.ViewGroup, android.view.ViewParent
    public final void onNestedScroll(View view, int i2, int i3, int i4, int i5) {
        b(i5, 0);
    }

    @Override // android.view.ViewGroup, android.view.ViewParent
    public final void onNestedScrollAccepted(View view, View view2, int i2) {
        c(view, view2, i2, 0);
    }

    @Override // android.view.View
    public final void onRestoreInstanceState(Parcelable parcelable) {
        if (!(parcelable instanceof SavedState)) {
            super.onRestoreInstanceState(parcelable);
            return;
        }
        super.onRestoreInstanceState(((SavedState) parcelable).f112a);
        int childCount = getChildCount();
        for (int i2 = 0; i2 < childCount; i2++) {
            View childAt = getChildAt(i2);
            childAt.getId();
            k(childAt);
        }
    }

    @Override // android.view.View
    public final Parcelable onSaveInstanceState() {
        SavedState savedState = new SavedState(super.onSaveInstanceState());
        SparseArray sparseArray = new SparseArray();
        int childCount = getChildCount();
        for (int i2 = 0; i2 < childCount; i2++) {
            View childAt = getChildAt(i2);
            childAt.getId();
            ((f.c) childAt.getLayoutParams()).getClass();
        }
        savedState.f43c = sparseArray;
        return savedState;
    }

    @Override // android.view.ViewGroup, android.view.ViewParent
    public final boolean onStartNestedScroll(View view, View view2, int i2) {
        d(i2, 0);
        return false;
    }

    @Override // android.view.ViewGroup, android.view.ViewParent
    public final void onStopNestedScroll(View view) {
        e(view, 0);
    }

    @Override // android.view.View
    public final boolean onTouchEvent(MotionEvent motionEvent) {
        int actionMasked = motionEvent.getActionMasked();
        m(motionEvent);
        boolean zOnTouchEvent = super.onTouchEvent(motionEvent);
        if (actionMasked == 1 || actionMasked == 3) {
            o();
        }
        return zOnTouchEvent;
    }

    public final void r() {
        Field field = x.f528a;
        if (!getFitsSystemWindows()) {
            p.u(this, null);
            return;
        }
        if (this.f41n == null) {
            this.f41n = new f(this);
        }
        p.u(this, this.f41n);
        setSystemUiVisibility(1280);
    }

    @Override // android.view.ViewGroup, android.view.ViewParent
    public final boolean requestChildRectangleOnScreen(View view, Rect rect, boolean z2) {
        ((f.c) view.getLayoutParams()).getClass();
        return super.requestChildRectangleOnScreen(view, rect, z2);
    }

    @Override // android.view.ViewGroup, android.view.ViewParent
    public final void requestDisallowInterceptTouchEvent(boolean z2) {
        super.requestDisallowInterceptTouchEvent(z2);
        if (!z2 || this.f31d) {
            return;
        }
        o();
        this.f31d = true;
    }

    @Override // android.view.View
    public void setFitsSystemWindows(boolean z2) {
        super.setFitsSystemWindows(z2);
        r();
    }

    @Override // android.view.ViewGroup
    public void setOnHierarchyChangeListener(ViewGroup.OnHierarchyChangeListener onHierarchyChangeListener) {
        this.f40m = onHierarchyChangeListener;
    }

    public void setStatusBarBackground(Drawable drawable) {
        Drawable drawable2 = this.f39l;
        if (drawable2 != drawable) {
            if (drawable2 != null) {
                drawable2.setCallback(null);
            }
            Drawable drawableMutate = drawable != null ? drawable.mutate() : null;
            this.f39l = drawableMutate;
            if (drawableMutate != null) {
                if (drawableMutate.isStateful()) {
                    this.f39l.setState(getDrawableState());
                }
                Drawable drawable3 = this.f39l;
                Field field = x.f528a;
                k.a.b(drawable3, getLayoutDirection());
                this.f39l.setVisible(getVisibility() == 0, false);
                this.f39l.setCallback(this);
            }
            Field field2 = x.f528a;
            postInvalidateOnAnimation();
        }
    }

    public void setStatusBarBackgroundColor(int i2) {
        setStatusBarBackground(new ColorDrawable(i2));
    }

    public void setStatusBarBackgroundResource(int i2) {
        setStatusBarBackground(i2 != 0 ? i.a.b(getContext(), i2) : null);
    }

    @Override // android.view.View
    public void setVisibility(int i2) {
        super.setVisibility(i2);
        boolean z2 = i2 == 0;
        Drawable drawable = this.f39l;
        if (drawable == null || drawable.isVisible() == z2) {
            return;
        }
        this.f39l.setVisible(z2, false);
    }

    @Override // android.view.View
    public final boolean verifyDrawable(Drawable drawable) {
        return super.verifyDrawable(drawable) || drawable == this.f39l;
    }

    public CoordinatorLayout(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, R$attr.coordinatorLayoutStyle);
    }

    @Override // android.view.ViewGroup
    public final ViewGroup.LayoutParams generateLayoutParams(ViewGroup.LayoutParams layoutParams) {
        if (layoutParams instanceof f.c) {
            return new f.c((f.c) layoutParams);
        }
        return layoutParams instanceof ViewGroup.MarginLayoutParams ? new f.c((ViewGroup.MarginLayoutParams) layoutParams) : new f.c(layoutParams);
    }

    public CoordinatorLayout(Context context, AttributeSet attributeSet, int i2) {
        TypedArray typedArrayObtainStyledAttributes;
        super(context, attributeSet, i2);
        this.f28a = new ArrayList();
        this.f29b = new i();
        this.f30c = new ArrayList();
        new ArrayList();
        this.f42o = new C0008i();
        if (i2 == 0) {
            typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, R$styleable.CoordinatorLayout, 0, R$style.Widget_Support_CoordinatorLayout);
        } else {
            typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, R$styleable.CoordinatorLayout, i2, 0);
        }
        int resourceId = typedArrayObtainStyledAttributes.getResourceId(R$styleable.CoordinatorLayout_keylines, 0);
        if (resourceId != 0) {
            Resources resources = context.getResources();
            int[] intArray = resources.getIntArray(resourceId);
            this.f33f = intArray;
            float f2 = resources.getDisplayMetrics().density;
            int length = intArray.length;
            for (int i3 = 0; i3 < length; i3++) {
                int[] iArr = this.f33f;
                iArr[i3] = (int) (iArr[i3] * f2);
            }
        }
        this.f39l = typedArrayObtainStyledAttributes.getDrawable(R$styleable.CoordinatorLayout_statusBarBackground);
        typedArrayObtainStyledAttributes.recycle();
        r();
        super.setOnHierarchyChangeListener(new f.b(this));
    }
}
