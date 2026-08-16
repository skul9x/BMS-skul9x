package q;

import A.f;
import A.g;
import android.content.Context;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.OverScroller;
import java.lang.reflect.Field;
import java.util.Arrays;
import m.x;

/* JADX INFO: loaded from: classes.dex */
public final class a {

    /* JADX INFO: renamed from: w, reason: collision with root package name */
    public static final f f648w = new f(1);

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public int f649a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public int f650b;

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public float[] f652d;

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public float[] f653e;

    /* JADX INFO: renamed from: f, reason: collision with root package name */
    public float[] f654f;

    /* JADX INFO: renamed from: g, reason: collision with root package name */
    public float[] f655g;

    /* JADX INFO: renamed from: h, reason: collision with root package name */
    public int[] f656h;

    /* JADX INFO: renamed from: i, reason: collision with root package name */
    public int[] f657i;

    /* JADX INFO: renamed from: j, reason: collision with root package name */
    public int[] f658j;

    /* JADX INFO: renamed from: k, reason: collision with root package name */
    public int f659k;

    /* JADX INFO: renamed from: l, reason: collision with root package name */
    public VelocityTracker f660l;

    /* JADX INFO: renamed from: m, reason: collision with root package name */
    public final float f661m;

    /* JADX INFO: renamed from: n, reason: collision with root package name */
    public float f662n;

    /* JADX INFO: renamed from: o, reason: collision with root package name */
    public final int f663o;

    /* JADX INFO: renamed from: p, reason: collision with root package name */
    public int f664p;

    /* JADX INFO: renamed from: q, reason: collision with root package name */
    public final OverScroller f665q;

    /* JADX INFO: renamed from: r, reason: collision with root package name */
    public final E.a f666r;

    /* JADX INFO: renamed from: s, reason: collision with root package name */
    public View f667s;

    /* JADX INFO: renamed from: t, reason: collision with root package name */
    public boolean f668t;

    /* JADX INFO: renamed from: u, reason: collision with root package name */
    public final ViewGroup f669u;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public int f651c = -1;

    /* JADX INFO: renamed from: v, reason: collision with root package name */
    public final g f670v = new g(this, 2);

    public a(Context context, ViewGroup viewGroup, E.a aVar) {
        this.f669u = viewGroup;
        this.f666r = aVar;
        ViewConfiguration viewConfiguration = ViewConfiguration.get(context);
        this.f663o = (int) ((context.getResources().getDisplayMetrics().density * 20.0f) + 0.5f);
        this.f650b = viewConfiguration.getScaledTouchSlop();
        this.f661m = viewConfiguration.getScaledMaximumFlingVelocity();
        this.f662n = viewConfiguration.getScaledMinimumFlingVelocity();
        this.f665q = new OverScroller(context, f648w);
    }

    public static a i(ViewGroup viewGroup, float f2, E.a aVar) {
        a aVar2 = new a(viewGroup.getContext(), viewGroup, aVar);
        aVar2.f650b = (int) ((1.0f / f2) * aVar2.f650b);
        return aVar2;
    }

    public static boolean l(View view, int i2, int i3) {
        return view != null && i2 >= view.getLeft() && i2 < view.getRight() && i3 >= view.getTop() && i3 < view.getBottom();
    }

    public final void a() {
        b();
        if (this.f649a == 2) {
            OverScroller overScroller = this.f665q;
            overScroller.getCurrX();
            overScroller.getCurrY();
            overScroller.abortAnimation();
            int currX = overScroller.getCurrX();
            overScroller.getCurrY();
            this.f666r.s(this.f667s, currX);
        }
        r(0);
    }

    public final void b() {
        this.f651c = -1;
        float[] fArr = this.f652d;
        if (fArr != null) {
            Arrays.fill(fArr, 0.0f);
            Arrays.fill(this.f653e, 0.0f);
            Arrays.fill(this.f654f, 0.0f);
            Arrays.fill(this.f655g, 0.0f);
            Arrays.fill(this.f656h, 0);
            Arrays.fill(this.f657i, 0);
            Arrays.fill(this.f658j, 0);
            this.f659k = 0;
        }
        VelocityTracker velocityTracker = this.f660l;
        if (velocityTracker != null) {
            velocityTracker.recycle();
            this.f660l = null;
        }
    }

    public final void c(View view, int i2) {
        ViewParent parent = view.getParent();
        ViewGroup viewGroup = this.f669u;
        if (parent != viewGroup) {
            throw new IllegalArgumentException("captureChildView: parameter must be a descendant of the ViewDragHelper's tracked parent view (" + viewGroup + ")");
        }
        this.f667s = view;
        this.f651c = i2;
        this.f666r.q(view);
        r(1);
    }

    public final boolean d(float f2, float f3, int i2, int i3) {
        float fAbs = Math.abs(f2);
        float fAbs2 = Math.abs(f3);
        if ((this.f656h[i2] & i3) != i3 || (this.f664p & i3) == 0 || (this.f658j[i2] & i3) == i3) {
            return false;
        }
        int i4 = this.f657i[i2];
        if ((i4 & i3) == i3) {
            return false;
        }
        int i5 = this.f650b;
        float f4 = i5;
        return (fAbs > f4 || fAbs2 > f4) && (i4 & i3) == 0 && fAbs > ((float) i5);
    }

    public final boolean e(View view, float f2) {
        return view != null && this.f666r.l(view) > 0 && Math.abs(f2) > ((float) this.f650b);
    }

    public final void f(int i2) {
        float[] fArr = this.f652d;
        if (fArr != null) {
            int i3 = this.f659k;
            int i4 = 1 << i2;
            if ((i3 & i4) != 0) {
                fArr[i2] = 0.0f;
                this.f653e[i2] = 0.0f;
                this.f654f[i2] = 0.0f;
                this.f655g[i2] = 0.0f;
                this.f656h[i2] = 0;
                this.f657i[i2] = 0;
                this.f658j[i2] = 0;
                this.f659k = (~i4) & i3;
            }
        }
    }

    public final int g(int i2, int i3, int i4) {
        if (i2 == 0) {
            return 0;
        }
        int width = this.f669u.getWidth();
        float f2 = width / 2;
        float fSin = (((float) Math.sin((Math.min(1.0f, Math.abs(i2) / width) - 0.5f) * 0.47123894f)) * f2) + f2;
        int iAbs = Math.abs(i3);
        return Math.min(iAbs > 0 ? Math.round(Math.abs(fSin / iAbs) * 1000.0f) * 4 : (int) (((Math.abs(i2) / i4) + 1.0f) * 256.0f), 600);
    }

    public final boolean h() {
        if (this.f649a == 2) {
            OverScroller overScroller = this.f665q;
            boolean zComputeScrollOffset = overScroller.computeScrollOffset();
            int currX = overScroller.getCurrX();
            int currY = overScroller.getCurrY();
            int left = currX - this.f667s.getLeft();
            int top = currY - this.f667s.getTop();
            if (left != 0) {
                View view = this.f667s;
                Field field = x.f528a;
                view.offsetLeftAndRight(left);
            }
            if (top != 0) {
                View view2 = this.f667s;
                Field field2 = x.f528a;
                view2.offsetTopAndBottom(top);
            }
            if (left != 0 || top != 0) {
                this.f666r.s(this.f667s, currX);
            }
            if (zComputeScrollOffset && currX == overScroller.getFinalX() && currY == overScroller.getFinalY()) {
                overScroller.abortAnimation();
                zComputeScrollOffset = false;
            }
            if (!zComputeScrollOffset) {
                this.f669u.post(this.f670v);
            }
        }
        return this.f649a == 2;
    }

    public final View j(int i2, int i3) {
        ViewGroup viewGroup = this.f669u;
        for (int childCount = viewGroup.getChildCount() - 1; childCount >= 0; childCount--) {
            this.f666r.getClass();
            View childAt = viewGroup.getChildAt(childCount);
            if (i2 >= childAt.getLeft() && i2 < childAt.getRight() && i3 >= childAt.getTop() && i3 < childAt.getBottom()) {
                return childAt;
            }
        }
        return null;
    }

    public final boolean k(int i2, int i3, int i4, int i5) {
        float f2;
        float f3;
        float f4;
        float f5;
        int left = this.f667s.getLeft();
        int top = this.f667s.getTop();
        int i6 = i2 - left;
        int i7 = i3 - top;
        OverScroller overScroller = this.f665q;
        if (i6 == 0 && i7 == 0) {
            overScroller.abortAnimation();
            r(0);
            return false;
        }
        View view = this.f667s;
        int i8 = (int) this.f662n;
        int i9 = (int) this.f661m;
        int iAbs = Math.abs(i4);
        if (iAbs < i8) {
            i4 = 0;
        } else if (iAbs > i9) {
            i4 = i4 > 0 ? i9 : -i9;
        }
        int i10 = (int) this.f662n;
        int iAbs2 = Math.abs(i5);
        if (iAbs2 < i10) {
            i5 = 0;
        } else if (iAbs2 > i9) {
            i5 = i5 > 0 ? i9 : -i9;
        }
        int iAbs3 = Math.abs(i6);
        int iAbs4 = Math.abs(i7);
        int iAbs5 = Math.abs(i4);
        int iAbs6 = Math.abs(i5);
        int i11 = iAbs5 + iAbs6;
        int i12 = iAbs3 + iAbs4;
        if (i4 != 0) {
            f2 = iAbs5;
            f3 = i11;
        } else {
            f2 = iAbs3;
            f3 = i12;
        }
        float f6 = f2 / f3;
        if (i5 != 0) {
            f4 = iAbs6;
            f5 = i11;
        } else {
            f4 = iAbs4;
            f5 = i12;
        }
        overScroller.startScroll(left, top, i6, i7, (int) ((g(i7, i5, 0) * (f4 / f5)) + (g(i6, i4, this.f666r.l(view)) * f6)));
        r(2);
        return true;
    }

    public final void m(MotionEvent motionEvent) {
        int i2;
        int actionMasked = motionEvent.getActionMasked();
        int actionIndex = motionEvent.getActionIndex();
        if (actionMasked == 0) {
            b();
        }
        if (this.f660l == null) {
            this.f660l = VelocityTracker.obtain();
        }
        this.f660l.addMovement(motionEvent);
        E.a aVar = this.f666r;
        int i3 = 0;
        if (actionMasked == 0) {
            float x2 = motionEvent.getX();
            float y = motionEvent.getY();
            int pointerId = motionEvent.getPointerId(0);
            View viewJ = j((int) x2, (int) y);
            p(x2, y, pointerId);
            v(viewJ, pointerId);
            if ((this.f656h[pointerId] & this.f664p) != 0) {
                aVar.o();
                return;
            }
            return;
        }
        if (actionMasked == 1) {
            if (this.f649a == 1) {
                n();
            }
            b();
            return;
        }
        if (actionMasked != 2) {
            if (actionMasked == 3) {
                if (this.f649a == 1) {
                    this.f668t = true;
                    aVar.t(this.f667s, 0.0f);
                    this.f668t = false;
                    if (this.f649a == 1) {
                        r(0);
                    }
                }
                b();
                return;
            }
            if (actionMasked == 5) {
                int pointerId2 = motionEvent.getPointerId(actionIndex);
                float x3 = motionEvent.getX(actionIndex);
                float y2 = motionEvent.getY(actionIndex);
                p(x3, y2, pointerId2);
                if (this.f649a != 0) {
                    if (l(this.f667s, (int) x3, (int) y2)) {
                        v(this.f667s, pointerId2);
                        return;
                    }
                    return;
                } else {
                    v(j((int) x3, (int) y2), pointerId2);
                    if ((this.f656h[pointerId2] & this.f664p) != 0) {
                        aVar.o();
                        return;
                    }
                    return;
                }
            }
            if (actionMasked != 6) {
                return;
            }
            int pointerId3 = motionEvent.getPointerId(actionIndex);
            if (this.f649a == 1 && pointerId3 == this.f651c) {
                int pointerCount = motionEvent.getPointerCount();
                while (true) {
                    if (i3 >= pointerCount) {
                        i2 = -1;
                        break;
                    }
                    int pointerId4 = motionEvent.getPointerId(i3);
                    if (pointerId4 != this.f651c) {
                        View viewJ2 = j((int) motionEvent.getX(i3), (int) motionEvent.getY(i3));
                        View view = this.f667s;
                        if (viewJ2 == view && v(view, pointerId4)) {
                            i2 = this.f651c;
                            break;
                        }
                    }
                    i3++;
                }
                if (i2 == -1) {
                    n();
                }
            }
            f(pointerId3);
            return;
        }
        if (this.f649a != 1) {
            int pointerCount2 = motionEvent.getPointerCount();
            for (int i4 = 0; i4 < pointerCount2; i4++) {
                int pointerId5 = motionEvent.getPointerId(i4);
                if ((this.f659k & (1 << pointerId5)) != 0) {
                    float x4 = motionEvent.getX(i4);
                    float y3 = motionEvent.getY(i4);
                    float f2 = x4 - this.f652d[pointerId5];
                    o(f2, y3 - this.f653e[pointerId5], pointerId5);
                    if (this.f649a == 1) {
                        break;
                    }
                    View viewJ3 = j((int) x4, (int) y3);
                    if (e(viewJ3, f2) && v(viewJ3, pointerId5)) {
                        break;
                    }
                }
            }
            q(motionEvent);
            return;
        }
        int i5 = this.f651c;
        if ((this.f659k & (1 << i5)) != 0) {
            int iFindPointerIndex = motionEvent.findPointerIndex(i5);
            float x5 = motionEvent.getX(iFindPointerIndex);
            float y4 = motionEvent.getY(iFindPointerIndex);
            float[] fArr = this.f654f;
            int i6 = this.f651c;
            int i7 = (int) (x5 - fArr[i6]);
            int i8 = (int) (y4 - this.f655g[i6]);
            int left = this.f667s.getLeft() + i7;
            this.f667s.getTop();
            int left2 = this.f667s.getLeft();
            int top = this.f667s.getTop();
            if (i7 != 0) {
                left = aVar.h(this.f667s, left);
                Field field = x.f528a;
                this.f667s.offsetLeftAndRight(left - left2);
            }
            if (i8 != 0) {
                int i9 = aVar.i(this.f667s);
                View view2 = this.f667s;
                int i10 = i9 - top;
                Field field2 = x.f528a;
                view2.offsetTopAndBottom(i10);
            }
            if (i7 != 0 || i8 != 0) {
                aVar.s(this.f667s, left);
            }
            q(motionEvent);
        }
    }

    public final void n() {
        VelocityTracker velocityTracker = this.f660l;
        float f2 = this.f661m;
        velocityTracker.computeCurrentVelocity(1000, f2);
        float xVelocity = this.f660l.getXVelocity(this.f651c);
        float f3 = this.f662n;
        float fAbs = Math.abs(xVelocity);
        if (fAbs < f3) {
            xVelocity = 0.0f;
        } else if (fAbs > f2) {
            if (xVelocity <= 0.0f) {
                f2 = -f2;
            }
            xVelocity = f2;
        }
        Math.abs(this.f660l.getYVelocity(this.f651c));
        this.f668t = true;
        this.f666r.t(this.f667s, xVelocity);
        this.f668t = false;
        if (this.f649a == 1) {
            r(0);
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r0v11 */
    /* JADX WARN: Type inference failed for: r0v12 */
    /* JADX WARN: Type inference failed for: r0v13 */
    /* JADX WARN: Type inference failed for: r0v14 */
    /* JADX WARN: Type inference failed for: r0v15 */
    /* JADX WARN: Type inference failed for: r0v16 */
    /* JADX WARN: Type inference failed for: r0v2 */
    /* JADX WARN: Type inference failed for: r0v3 */
    /* JADX WARN: Type inference failed for: r0v4, types: [int] */
    /* JADX WARN: Type inference failed for: r3v3, types: [E.a] */
    /* JADX WARN: Type inference failed for: r4v2 */
    /* JADX WARN: Type inference fix 'apply assigned field type' failed
    java.lang.UnsupportedOperationException: ArgType.getObject(), call class: class jadx.core.dex.instructions.args.ArgType$UnknownArg
    	at jadx.core.dex.instructions.args.ArgType.getObject(ArgType.java:596)
    	at jadx.core.dex.attributes.nodes.ClassTypeVarsAttr.getTypeVarsMapFor(ClassTypeVarsAttr.java:35)
    	at jadx.core.dex.nodes.utils.TypeUtils.replaceClassGenerics(TypeUtils.java:177)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.insertExplicitUseCast(FixTypesVisitor.java:397)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.tryFieldTypeWithNewCasts(FixTypesVisitor.java:359)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.applyFieldType(FixTypesVisitor.java:309)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.visit(FixTypesVisitor.java:94)
     */
    public final void o(float f2, float f3, int i2) {
        int i3;
        boolean zD = d(f2, f3, i2, 1);
        ?? r0 = zD;
        if (d(f3, f2, i2, 4)) {
            r0 = (zD ? 1 : 0) | 4;
        }
        ?? r1 = r0;
        if (d(f2, f3, i2, 2)) {
            r1 = (r0 == true ? 1 : 0) | 2;
        }
        ?? r2 = r1;
        if (d(f3, f2, i2, 8)) {
            i3 = (r1 == true ? 1 : 0) | 8;
        }
        if (r2 == 0) {
            r2 = i3;
            return;
        }
        r2 = i3;
        int[] iArr = this.f657i;
        iArr[i2] = (iArr[i2] | r2) == true ? 1 : 0;
        this.f666r.n(r2, i2);
    }

    public final void p(float f2, float f3, int i2) {
        float[] fArr = this.f652d;
        if (fArr == null || fArr.length <= i2) {
            int i3 = i2 + 1;
            float[] fArr2 = new float[i3];
            float[] fArr3 = new float[i3];
            float[] fArr4 = new float[i3];
            float[] fArr5 = new float[i3];
            int[] iArr = new int[i3];
            int[] iArr2 = new int[i3];
            int[] iArr3 = new int[i3];
            if (fArr != null) {
                System.arraycopy(fArr, 0, fArr2, 0, fArr.length);
                float[] fArr6 = this.f653e;
                System.arraycopy(fArr6, 0, fArr3, 0, fArr6.length);
                float[] fArr7 = this.f654f;
                System.arraycopy(fArr7, 0, fArr4, 0, fArr7.length);
                float[] fArr8 = this.f655g;
                System.arraycopy(fArr8, 0, fArr5, 0, fArr8.length);
                int[] iArr4 = this.f656h;
                System.arraycopy(iArr4, 0, iArr, 0, iArr4.length);
                int[] iArr5 = this.f657i;
                System.arraycopy(iArr5, 0, iArr2, 0, iArr5.length);
                int[] iArr6 = this.f658j;
                System.arraycopy(iArr6, 0, iArr3, 0, iArr6.length);
            }
            this.f652d = fArr2;
            this.f653e = fArr3;
            this.f654f = fArr4;
            this.f655g = fArr5;
            this.f656h = iArr;
            this.f657i = iArr2;
            this.f658j = iArr3;
        }
        float[] fArr9 = this.f652d;
        this.f654f[i2] = f2;
        fArr9[i2] = f2;
        float[] fArr10 = this.f653e;
        this.f655g[i2] = f3;
        fArr10[i2] = f3;
        int[] iArr7 = this.f656h;
        int i4 = (int) f2;
        int i5 = (int) f3;
        ViewGroup viewGroup = this.f669u;
        int left = viewGroup.getLeft();
        int i6 = this.f663o;
        int i7 = i4 < left + i6 ? 1 : 0;
        if (i5 < viewGroup.getTop() + i6) {
            i7 |= 4;
        }
        if (i4 > viewGroup.getRight() - i6) {
            i7 |= 2;
        }
        if (i5 > viewGroup.getBottom() - i6) {
            i7 |= 8;
        }
        iArr7[i2] = i7;
        this.f659k |= 1 << i2;
    }

    public final void q(MotionEvent motionEvent) {
        int pointerCount = motionEvent.getPointerCount();
        for (int i2 = 0; i2 < pointerCount; i2++) {
            int pointerId = motionEvent.getPointerId(i2);
            if ((this.f659k & (1 << pointerId)) != 0) {
                float x2 = motionEvent.getX(i2);
                float y = motionEvent.getY(i2);
                this.f654f[pointerId] = x2;
                this.f655g[pointerId] = y;
            }
        }
    }

    public final void r(int i2) {
        this.f669u.removeCallbacks(this.f670v);
        if (this.f649a != i2) {
            this.f649a = i2;
            this.f666r.r(i2);
            if (this.f649a == 0) {
                this.f667s = null;
            }
        }
    }

    public final void s(int i2, int i3) {
        if (!this.f668t) {
            throw new IllegalStateException("Cannot settleCapturedViewAt outside of a call to Callback#onViewReleased");
        }
        k(i2, i3, (int) this.f660l.getXVelocity(this.f651c), (int) this.f660l.getYVelocity(this.f651c));
    }

    /* JADX WARN: Code duplicated, block: B:50:0x00cb  */
    /* JADX WARN: Code duplicated, block: B:59:0x00e3  */
    public final boolean t(MotionEvent motionEvent) {
        View viewJ;
        int actionMasked = motionEvent.getActionMasked();
        int actionIndex = motionEvent.getActionIndex();
        if (actionMasked == 0) {
            b();
        }
        if (this.f660l == null) {
            this.f660l = VelocityTracker.obtain();
        }
        this.f660l.addMovement(motionEvent);
        E.a aVar = this.f666r;
        if (actionMasked == 0) {
            float x2 = motionEvent.getX();
            float y = motionEvent.getY();
            int pointerId = motionEvent.getPointerId(0);
            p(x2, y, pointerId);
            View viewJ2 = j((int) x2, (int) y);
            if (viewJ2 == this.f667s && this.f649a == 2) {
                v(viewJ2, pointerId);
            }
            if ((this.f656h[pointerId] & this.f664p) != 0) {
                aVar.o();
            }
        } else if (actionMasked == 1) {
            b();
        } else if (actionMasked != 2) {
            if (actionMasked == 3) {
                b();
            } else if (actionMasked == 5) {
                int pointerId2 = motionEvent.getPointerId(actionIndex);
                float x3 = motionEvent.getX(actionIndex);
                float y2 = motionEvent.getY(actionIndex);
                p(x3, y2, pointerId2);
                int i2 = this.f649a;
                if (i2 == 0) {
                    if ((this.f656h[pointerId2] & this.f664p) != 0) {
                        aVar.o();
                    }
                } else if (i2 == 2 && (viewJ = j((int) x3, (int) y2)) == this.f667s) {
                    v(viewJ, pointerId2);
                }
            } else if (actionMasked == 6) {
                f(motionEvent.getPointerId(actionIndex));
            }
        } else if (this.f652d != null && this.f653e != null) {
            int pointerCount = motionEvent.getPointerCount();
            for (int i3 = 0; i3 < pointerCount; i3++) {
                int pointerId3 = motionEvent.getPointerId(i3);
                if ((this.f659k & (1 << pointerId3)) != 0) {
                    float x4 = motionEvent.getX(i3);
                    float y3 = motionEvent.getY(i3);
                    float f2 = x4 - this.f652d[pointerId3];
                    float f3 = y3 - this.f653e[pointerId3];
                    View viewJ3 = j((int) x4, (int) y3);
                    boolean z2 = viewJ3 != null && e(viewJ3, f2);
                    if (!z2) {
                        o(f2, f3, pointerId3);
                        if (this.f649a != 1) {
                            break;
                        }
                    } else {
                        int left = viewJ3.getLeft();
                        int iH = aVar.h(viewJ3, ((int) f2) + left);
                        viewJ3.getTop();
                        aVar.i(viewJ3);
                        int iL = aVar.l(viewJ3);
                        if (iL == 0 || (iL > 0 && iH == left)) {
                            break;
                        }
                        o(f2, f3, pointerId3);
                        if (this.f649a != 1 || (z2 && v(viewJ3, pointerId3))) {
                            break;
                        }
                    }
                }
            }
            q(motionEvent);
        }
        return this.f649a == 1;
    }

    public final boolean u(View view, int i2, int i3) {
        this.f667s = view;
        this.f651c = -1;
        boolean zK = k(i2, i3, 0, 0);
        if (!zK && this.f649a == 0 && this.f667s != null) {
            this.f667s = null;
        }
        return zK;
    }

    public final boolean v(View view, int i2) {
        if (view == this.f667s && this.f651c == i2) {
            return true;
        }
        if (view == null || !this.f666r.y(view)) {
            return false;
        }
        this.f651c = i2;
        c(view, i2);
        return true;
    }
}
