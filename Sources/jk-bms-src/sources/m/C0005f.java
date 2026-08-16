package m;

import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import androidx.core.widget.NestedScrollView;
import java.util.Objects;

/* JADX INFO: renamed from: m.f, reason: case insensitive filesystem */
/* JADX INFO: loaded from: classes.dex */
public final class C0005f {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public ViewParent f508a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public ViewParent f509b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public final ViewGroup f510c;

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public boolean f511d;

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public int[] f512e;

    public C0005f(ViewGroup viewGroup) {
        this.f510c = viewGroup;
    }

    public final boolean a(float f2, float f3, boolean z2) {
        ViewParent viewParentE;
        if (!this.f511d || (viewParentE = e(0)) == null) {
            return false;
        }
        try {
            return A.a(viewParentE, this.f510c, f2, f3, z2);
        } catch (AbstractMethodError unused) {
            Objects.toString(viewParentE);
            return false;
        }
    }

    public final boolean b(float f2, float f3) {
        ViewParent viewParentE;
        if (!this.f511d || (viewParentE = e(0)) == null) {
            return false;
        }
        try {
            return A.b(viewParentE, this.f510c, f2, f3);
        } catch (AbstractMethodError unused) {
            Objects.toString(viewParentE);
            return false;
        }
    }

    public final boolean c(int i2, int i3, int[] iArr, int[] iArr2, int i4) {
        ViewParent viewParentE;
        int i5;
        int i6;
        if (!this.f511d || (viewParentE = e(i4)) == null) {
            return false;
        }
        if (i2 == 0 && i3 == 0) {
            if (iArr2 == null) {
                return false;
            }
            iArr2[0] = 0;
            iArr2[1] = 0;
            return false;
        }
        ViewGroup viewGroup = this.f510c;
        if (iArr2 != null) {
            viewGroup.getLocationInWindow(iArr2);
            i5 = iArr2[0];
            i6 = iArr2[1];
        } else {
            i5 = 0;
            i6 = 0;
        }
        if (iArr == null) {
            if (this.f512e == null) {
                this.f512e = new int[2];
            }
            iArr = this.f512e;
        }
        iArr[0] = 0;
        iArr[1] = 0;
        if (viewParentE instanceof InterfaceC0006g) {
            ((InterfaceC0006g) viewParentE).a(i2, i3, iArr, i4);
        } else if (i4 == 0) {
            try {
                A.c(viewParentE, viewGroup, i2, i3, iArr);
            } catch (AbstractMethodError unused) {
                Objects.toString(viewParentE);
            }
        }
        if (iArr2 != null) {
            viewGroup.getLocationInWindow(iArr2);
            iArr2[0] = iArr2[0] - i5;
            iArr2[1] = iArr2[1] - i6;
        }
        return (iArr[0] == 0 && iArr[1] == 0) ? false : true;
    }

    public final boolean d(int i2, int i3, int i4, int i5, int[] iArr, int i6, int[] iArr2) {
        ViewParent viewParentE;
        int i7;
        int i8;
        int[] iArr3;
        if (!this.f511d || (viewParentE = e(i6)) == null) {
            return false;
        }
        if (i2 == 0 && i3 == 0 && i4 == 0 && i5 == 0) {
            if (iArr != null) {
                iArr[0] = 0;
                iArr[1] = 0;
            }
            return false;
        }
        ViewGroup viewGroup = this.f510c;
        if (iArr != null) {
            viewGroup.getLocationInWindow(iArr);
            i7 = iArr[0];
            i8 = iArr[1];
        } else {
            i7 = 0;
            i8 = 0;
        }
        if (iArr2 == null) {
            if (this.f512e == null) {
                this.f512e = new int[2];
            }
            iArr3 = this.f512e;
            iArr3[0] = 0;
            iArr3[1] = 0;
        } else {
            iArr3 = iArr2;
        }
        if (viewParentE instanceof InterfaceC0007h) {
            ((NestedScrollView) ((InterfaceC0007h) viewParentE)).l(iArr3, i5, i6);
        } else {
            iArr3[0] = iArr3[0] + i4;
            iArr3[1] = iArr3[1] + i5;
            if (viewParentE instanceof InterfaceC0006g) {
                ((InterfaceC0006g) viewParentE).b(i5, i6);
            } else if (i6 == 0) {
                try {
                    A.d(viewParentE, viewGroup, i2, i3, i4, i5);
                } catch (AbstractMethodError unused) {
                    Objects.toString(viewParentE);
                }
            }
        }
        if (iArr != null) {
            viewGroup.getLocationInWindow(iArr);
            iArr[0] = iArr[0] - i7;
            iArr[1] = iArr[1] - i8;
        }
        return true;
    }

    public final ViewParent e(int i2) {
        if (i2 == 0) {
            return this.f508a;
        }
        if (i2 != 1) {
            return null;
        }
        return this.f509b;
    }

    public final boolean f(int i2) {
        return e(i2) != null;
    }

    public final boolean g(int i2, int i3) {
        boolean zF;
        if (f(i3)) {
            return true;
        }
        if (this.f511d) {
            ViewGroup viewGroup = this.f510c;
            View view = viewGroup;
            for (ViewParent parent = viewGroup.getParent(); parent != null; parent = parent.getParent()) {
                boolean z2 = parent instanceof InterfaceC0006g;
                if (z2) {
                    zF = ((InterfaceC0006g) parent).d(i2, i3);
                } else if (i3 == 0) {
                    try {
                        zF = A.f(parent, view, viewGroup, i2);
                    } catch (AbstractMethodError unused) {
                        Objects.toString(parent);
                        zF = false;
                    }
                } else {
                    zF = false;
                }
                if (zF) {
                    if (i3 == 0) {
                        this.f508a = parent;
                    } else if (i3 == 1) {
                        this.f509b = parent;
                    }
                    if (z2) {
                        ((InterfaceC0006g) parent).c(view, viewGroup, i2, i3);
                    } else if (i3 == 0) {
                        try {
                            A.e(parent, view, viewGroup, i2);
                        } catch (AbstractMethodError unused2) {
                            Objects.toString(parent);
                        }
                    }
                    return true;
                }
                if (parent instanceof View) {
                    view = (View) parent;
                }
            }
        }
        return false;
    }

    public final void h(int i2) {
        ViewParent viewParentE = e(i2);
        if (viewParentE != null) {
            boolean z2 = viewParentE instanceof InterfaceC0006g;
            ViewGroup viewGroup = this.f510c;
            if (z2) {
                ((InterfaceC0006g) viewParentE).e(viewGroup, i2);
            } else if (i2 == 0) {
                try {
                    A.g(viewParentE, viewGroup);
                } catch (AbstractMethodError unused) {
                    Objects.toString(viewParentE);
                }
            }
            if (i2 == 0) {
                this.f508a = null;
            } else {
                if (i2 != 1) {
                    return;
                }
                this.f509b = null;
            }
        }
    }
}
