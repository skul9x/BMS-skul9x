package androidx.fragment.app;

import android.content.Context;
import android.content.res.TypedArray;
import android.os.Looper;
import android.util.AttributeSet;
import android.util.SparseArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import com.smartsoft.ble.util.RequestCode;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.concurrent.CopyOnWriteArrayList;

/* JADX INFO: loaded from: classes.dex */
public final class l extends k implements LayoutInflater.Factory2 {

    /* JADX INFO: renamed from: q, reason: collision with root package name */
    public static final /* synthetic */ int f216q = 0;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public boolean f217b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public final ArrayList f218c = new ArrayList();

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public SparseArray f219d;

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public ArrayList f220e;

    /* JADX INFO: renamed from: f, reason: collision with root package name */
    public ArrayList f221f;

    /* JADX INFO: renamed from: g, reason: collision with root package name */
    public ArrayList f222g;

    /* JADX INFO: renamed from: h, reason: collision with root package name */
    public int f223h;

    /* JADX INFO: renamed from: i, reason: collision with root package name */
    public i f224i;

    /* JADX INFO: renamed from: j, reason: collision with root package name */
    public i f225j;

    /* JADX INFO: renamed from: k, reason: collision with root package name */
    public boolean f226k;

    /* JADX INFO: renamed from: l, reason: collision with root package name */
    public boolean f227l;

    /* JADX INFO: renamed from: m, reason: collision with root package name */
    public boolean f228m;

    /* JADX INFO: renamed from: n, reason: collision with root package name */
    public ArrayList f229n;

    /* JADX INFO: renamed from: o, reason: collision with root package name */
    public ArrayList f230o;

    /* JADX INFO: renamed from: p, reason: collision with root package name */
    public ArrayList f231p;

    static {
        new DecelerateInterpolator(2.5f);
        new DecelerateInterpolator(1.5f);
        new AccelerateInterpolator(2.5f);
        new AccelerateInterpolator(1.5f);
    }

    public l() {
        new CopyOnWriteArrayList();
        this.f223h = 0;
        new A.g(this, 1);
    }

    public final void a() {
        SparseArray sparseArray = this.f219d;
        if (sparseArray != null) {
            for (int size = sparseArray.size() - 1; size >= 0; size--) {
                if (this.f219d.valueAt(size) == null) {
                    SparseArray sparseArray2 = this.f219d;
                    sparseArray2.delete(sparseArray2.keyAt(size));
                }
            }
        }
    }

    public final void b() {
        this.f217b = false;
        this.f230o.clear();
        this.f229n.clear();
    }

    public final void c(int i2) {
        try {
            this.f217b = true;
            i(i2, false);
            this.f217b = false;
            f();
        } catch (Throwable th) {
            this.f217b = false;
            throw th;
        }
    }

    public final void d(String str, PrintWriter printWriter) {
        int size;
        int size2;
        String str2;
        int size3;
        String str3 = str + "    ";
        SparseArray sparseArray = this.f219d;
        if (sparseArray != null && (size3 = sparseArray.size()) > 0) {
            printWriter.print(str);
            printWriter.print("Active Fragments in ");
            printWriter.print(Integer.toHexString(System.identityHashCode(this)));
            printWriter.println(":");
            for (int i2 = 0; i2 < size3; i2++) {
                if (this.f219d.valueAt(i2) != null) {
                    throw new ClassCastException();
                }
                printWriter.print(str);
                printWriter.print("  #");
                printWriter.print(i2);
                printWriter.print(": ");
                printWriter.println((Object) null);
            }
        }
        int size4 = this.f218c.size();
        if (size4 > 0) {
            printWriter.print(str);
            printWriter.println("Added Fragments:");
            if (size4 > 0) {
                if (this.f218c.get(0) != null) {
                    throw new ClassCastException();
                }
                printWriter.print(str);
                printWriter.print("  #");
                printWriter.print(0);
                printWriter.print(": ");
                throw null;
            }
        }
        ArrayList arrayList = this.f220e;
        if (arrayList != null && (size2 = arrayList.size()) > 0) {
            printWriter.print(str);
            printWriter.println("Back Stack:");
            for (int i3 = 0; i3 < size2; i3++) {
                b bVar = (b) this.f220e.get(i3);
                printWriter.print(str);
                printWriter.print("  #");
                printWriter.print(i3);
                printWriter.print(": ");
                printWriter.println(bVar.toString());
                printWriter.print(str3);
                printWriter.print("mName=");
                printWriter.print(bVar.f200j);
                printWriter.print(" mIndex=");
                printWriter.print(bVar.f201k);
                printWriter.print(" mCommitted=");
                printWriter.println(false);
                if (bVar.f197g != 0) {
                    printWriter.print(str3);
                    printWriter.print("mTransition=#");
                    printWriter.print(Integer.toHexString(bVar.f197g));
                    printWriter.print(" mTransitionStyle=#");
                    printWriter.println(Integer.toHexString(bVar.f198h));
                }
                if (bVar.f193c != 0 || bVar.f194d != 0) {
                    printWriter.print(str3);
                    printWriter.print("mEnterAnim=#");
                    printWriter.print(Integer.toHexString(bVar.f193c));
                    printWriter.print(" mExitAnim=#");
                    printWriter.println(Integer.toHexString(bVar.f194d));
                }
                if (bVar.f195e != 0 || bVar.f196f != 0) {
                    printWriter.print(str3);
                    printWriter.print("mPopEnterAnim=#");
                    printWriter.print(Integer.toHexString(bVar.f195e));
                    printWriter.print(" mPopExitAnim=#");
                    printWriter.println(Integer.toHexString(bVar.f196f));
                }
                if (bVar.f202l != 0 || bVar.f203m != null) {
                    printWriter.print(str3);
                    printWriter.print("mBreadCrumbTitleRes=#");
                    printWriter.print(Integer.toHexString(bVar.f202l));
                    printWriter.print(" mBreadCrumbTitleText=");
                    printWriter.println(bVar.f203m);
                }
                if (bVar.f204n != 0 || bVar.f205o != null) {
                    printWriter.print(str3);
                    printWriter.print("mBreadCrumbShortTitleRes=#");
                    printWriter.print(Integer.toHexString(bVar.f204n));
                    printWriter.print(" mBreadCrumbShortTitleText=");
                    printWriter.println(bVar.f205o);
                }
                ArrayList arrayList2 = bVar.f192b;
                if (!arrayList2.isEmpty()) {
                    printWriter.print(str3);
                    printWriter.println("Operations:");
                    int size5 = arrayList2.size();
                    for (int i4 = 0; i4 < size5; i4++) {
                        a aVar = (a) arrayList2.get(i4);
                        switch (aVar.f186a) {
                            case 0:
                                str2 = "NULL";
                                break;
                            case RequestCode.LOCATION /* 1 */:
                                str2 = "ADD";
                                break;
                            case 2:
                                str2 = "REPLACE";
                                break;
                            case 3:
                                str2 = "REMOVE";
                                break;
                            case 4:
                                str2 = "HIDE";
                                break;
                            case 5:
                                str2 = "SHOW";
                                break;
                            case 6:
                                str2 = "DETACH";
                                break;
                            case 7:
                                str2 = "ATTACH";
                                break;
                            case RequestCode.EXTERNAL /* 8 */:
                                str2 = "SET_PRIMARY_NAV";
                                break;
                            case 9:
                                str2 = "UNSET_PRIMARY_NAV";
                                break;
                            default:
                                str2 = "cmd=" + aVar.f186a;
                                break;
                        }
                        printWriter.print(str3);
                        printWriter.print("  Op #");
                        printWriter.print(i4);
                        printWriter.print(": ");
                        printWriter.print(str2);
                        printWriter.print(" ");
                        printWriter.println((Object) null);
                        if (aVar.f187b != 0 || aVar.f188c != 0) {
                            printWriter.print(str3);
                            printWriter.print("enterAnim=#");
                            printWriter.print(Integer.toHexString(aVar.f187b));
                            printWriter.print(" exitAnim=#");
                            printWriter.println(Integer.toHexString(aVar.f188c));
                        }
                        if (aVar.f189d != 0 || aVar.f190e != 0) {
                            printWriter.print(str3);
                            printWriter.print("popEnterAnim=#");
                            printWriter.print(Integer.toHexString(aVar.f189d));
                            printWriter.print(" popExitAnim=#");
                            printWriter.println(Integer.toHexString(aVar.f190e));
                        }
                    }
                }
            }
        }
        synchronized (this) {
            try {
                ArrayList arrayList3 = this.f221f;
                if (arrayList3 != null && (size = arrayList3.size()) > 0) {
                    printWriter.print(str);
                    printWriter.println("Back Stack Indices:");
                    for (int i5 = 0; i5 < size; i5++) {
                        b bVar2 = (b) this.f221f.get(i5);
                        printWriter.print(str);
                        printWriter.print("  #");
                        printWriter.print(i5);
                        printWriter.print(": ");
                        printWriter.println(bVar2);
                    }
                }
                ArrayList arrayList4 = this.f222g;
                if (arrayList4 != null && arrayList4.size() > 0) {
                    printWriter.print(str);
                    printWriter.print("mAvailBackStackIndices: ");
                    printWriter.println(Arrays.toString(this.f222g.toArray()));
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        printWriter.print(str);
        printWriter.println("FragmentManager misc state:");
        printWriter.print(str);
        printWriter.print("  mHost=");
        printWriter.println(this.f224i);
        printWriter.print(str);
        printWriter.print("  mContainer=");
        printWriter.println(this.f225j);
        printWriter.print(str);
        printWriter.print("  mCurState=");
        printWriter.print(this.f223h);
        printWriter.print(" mStateSaved=");
        printWriter.print(this.f226k);
        printWriter.print(" mStopped=");
        printWriter.print(this.f227l);
        printWriter.print(" mDestroyed=");
        printWriter.println(this.f228m);
    }

    public final void e() {
        if (this.f217b) {
            throw new IllegalStateException("FragmentManager is already executing transactions");
        }
        if (this.f224i == null) {
            throw new IllegalStateException("Fragment host has been destroyed");
        }
        if (Looper.myLooper() != ((h) this.f224i.f212c).getLooper()) {
            throw new IllegalStateException("Must be called from main thread of fragment host");
        }
        if (this.f229n == null) {
            this.f229n = new ArrayList();
            this.f230o = new ArrayList();
        }
        this.f217b = false;
    }

    public final boolean f() {
        e();
        synchronized (this) {
        }
        a();
        return false;
    }

    /* JADX WARN: Code duplicated, block: B:32:0x0081  */
    /* JADX WARN: Code duplicated, block: B:43:0x00a6  */
    /* JADX WARN: Code duplicated, block: B:44:0x00aa  */
    public final void g(ArrayList arrayList, ArrayList arrayList2, int i2, int i3) {
        int i4;
        int i5 = i2;
        boolean z2 = ((b) arrayList.get(i5)).f206p;
        ArrayList arrayList3 = this.f231p;
        if (arrayList3 == null) {
            this.f231p = new ArrayList();
        } else {
            arrayList3.clear();
        }
        this.f231p.addAll(this.f218c);
        int i6 = i5;
        boolean z3 = false;
        while (true) {
            int i7 = 1;
            int i8 = 3;
            if (i6 >= i3) {
                this.f231p.clear();
                if (!z2) {
                    o.b(this, arrayList, arrayList2, i2, i3, false);
                }
                int i9 = i5;
                while (i9 < i3) {
                    b bVar = (b) arrayList.get(i9);
                    if (((Boolean) arrayList2.get(i9)).booleanValue()) {
                        bVar.a();
                        boolean z4 = i9 == i3 + (-1);
                        ArrayList arrayList4 = bVar.f192b;
                        int size = arrayList4.size() - 1;
                        while (true) {
                            l lVar = bVar.f191a;
                            if (size >= 0) {
                                a aVar = (a) arrayList4.get(size);
                                aVar.getClass();
                                switch (aVar.f186a) {
                                    case RequestCode.LOCATION /* 1 */:
                                        throw null;
                                    case 2:
                                    default:
                                        throw new IllegalArgumentException("Unknown cmd: " + aVar.f186a);
                                    case 3:
                                        throw null;
                                    case 4:
                                        throw null;
                                    case 5:
                                        throw null;
                                    case 6:
                                        throw null;
                                    case 7:
                                        throw null;
                                    case RequestCode.EXTERNAL /* 8 */:
                                        lVar.getClass();
                                        break;
                                    case 9:
                                        lVar.getClass();
                                        break;
                                }
                                size--;
                            } else if (!bVar.f206p && z4) {
                                lVar.i(lVar.f223h, true);
                            }
                        }
                    } else {
                        bVar.a();
                        ArrayList arrayList5 = bVar.f192b;
                        int size2 = arrayList5.size();
                        int i10 = 0;
                        while (true) {
                            l lVar2 = bVar.f191a;
                            if (i10 < size2) {
                                a aVar2 = (a) arrayList5.get(i10);
                                aVar2.getClass();
                                switch (aVar2.f186a) {
                                    case RequestCode.LOCATION /* 1 */:
                                        throw null;
                                    case 2:
                                    default:
                                        throw new IllegalArgumentException("Unknown cmd: " + aVar2.f186a);
                                    case 3:
                                        throw null;
                                    case 4:
                                        throw null;
                                    case 5:
                                        throw null;
                                    case 6:
                                        throw null;
                                    case 7:
                                        throw null;
                                    case RequestCode.EXTERNAL /* 8 */:
                                        lVar2.getClass();
                                        break;
                                    case 9:
                                        lVar2.getClass();
                                        break;
                                }
                                i10++;
                            } else if (!bVar.f206p) {
                                lVar2.i(lVar2.f223h, true);
                                break;
                            }
                        }
                        i9++;
                    }
                    i9++;
                }
                if (z2) {
                    int i11 = this.f223h;
                    if (i11 >= 1) {
                        Math.min(i11, 3);
                        ArrayList arrayList6 = this.f218c;
                        if (arrayList6.size() > 0) {
                            arrayList6.get(0).getClass();
                            throw new ClassCastException();
                        }
                    }
                    for (int i12 = i3 - 1; i12 >= i5; i12--) {
                        b bVar2 = (b) arrayList.get(i12);
                        ((Boolean) arrayList2.get(i12)).getClass();
                        int i13 = 0;
                        while (true) {
                            ArrayList arrayList7 = bVar2.f192b;
                            if (i13 < arrayList7.size()) {
                                ((a) arrayList7.get(i13)).getClass();
                                i13++;
                            }
                        }
                    }
                }
                if (i3 != i5 && z2) {
                    o.b(this, arrayList, arrayList2, i2, i3, true);
                    i(this.f223h, true);
                }
                while (i5 < i3) {
                    b bVar3 = (b) arrayList.get(i5);
                    if (((Boolean) arrayList2.get(i5)).booleanValue() && (i4 = bVar3.f201k) >= 0) {
                        synchronized (this) {
                            try {
                                this.f221f.set(i4, null);
                                if (this.f222g == null) {
                                    this.f222g = new ArrayList();
                                }
                                this.f222g.add(Integer.valueOf(i4));
                            } catch (Throwable th) {
                                throw th;
                            }
                        }
                        bVar3.f201k = -1;
                    }
                    bVar3.getClass();
                    i5++;
                }
                return;
            }
            b bVar4 = (b) arrayList.get(i6);
            if (((Boolean) arrayList2.get(i6)).booleanValue()) {
                ArrayList arrayList8 = this.f231p;
                int i14 = 0;
                while (true) {
                    ArrayList arrayList9 = bVar4.f192b;
                    if (i14 < arrayList9.size()) {
                        int i15 = ((a) arrayList9.get(i14)).f186a;
                        if (i15 == 1) {
                            arrayList8.remove((Object) null);
                        } else if (i15 != 3) {
                            switch (i15) {
                                case 6:
                                    arrayList8.add(null);
                                    break;
                                case 7:
                                    arrayList8.remove((Object) null);
                                    break;
                            }
                        } else {
                            arrayList8.add(null);
                        }
                        i14++;
                    }
                }
            } else {
                ArrayList arrayList10 = this.f231p;
                int i16 = 0;
                while (true) {
                    ArrayList arrayList11 = bVar4.f192b;
                    if (i16 < arrayList11.size()) {
                        int i17 = ((a) arrayList11.get(i16)).f186a;
                        if (i17 == i7) {
                            arrayList10.add(null);
                        } else {
                            if (i17 == 2) {
                                throw null;
                            }
                            if (i17 == i8 || i17 == 6) {
                                arrayList10.remove((Object) null);
                                arrayList11.add(i16, new a(9));
                            } else if (i17 == 7) {
                                arrayList10.add(null);
                            } else if (i17 == 8) {
                                arrayList11.add(i16, new a(9));
                            }
                            i16++;
                        }
                        i16++;
                        i7 = 1;
                        i8 = 3;
                    }
                }
            }
            z3 = z3 || bVar4.f199i;
            i6++;
        }
    }

    public final void h() {
        ArrayList arrayList = this.f218c;
        for (int size = arrayList.size() - 1; size >= 0; size--) {
            if (arrayList.get(size) != null) {
                throw new ClassCastException();
            }
        }
        SparseArray sparseArray = this.f219d;
        if (sparseArray != null) {
            for (int size2 = sparseArray.size() - 1; size2 >= 0; size2--) {
                if (this.f219d.valueAt(size2) != null) {
                    throw new ClassCastException();
                }
            }
        }
    }

    public final void i(int i2, boolean z2) {
        if (this.f224i == null && i2 != 0) {
            throw new IllegalStateException("No activity");
        }
        if (z2 || i2 != this.f223h) {
            this.f223h = i2;
            if (this.f219d != null) {
                ArrayList arrayList = this.f218c;
                int size = arrayList.size();
                for (int i3 = 0; i3 < size; i3++) {
                    if (arrayList.get(i3) != null) {
                        throw new ClassCastException();
                    }
                }
                int size2 = this.f219d.size();
                for (int i4 = 0; i4 < size2; i4++) {
                    if (this.f219d.valueAt(i4) != null) {
                        throw new ClassCastException();
                    }
                }
                if (this.f219d == null) {
                    return;
                }
                for (int i5 = 0; i5 < this.f219d.size(); i5++) {
                    if (this.f219d.valueAt(i5) != null) {
                        throw new ClassCastException();
                    }
                }
            }
        }
    }

    public final void j(ArrayList arrayList, ArrayList arrayList2) {
        if (arrayList == null || arrayList.isEmpty()) {
            return;
        }
        if (arrayList2 == null || arrayList.size() != arrayList2.size()) {
            throw new IllegalStateException("Internal error with the back stack records");
        }
        int size = arrayList.size();
        int i2 = 0;
        int i3 = 0;
        while (i2 < size) {
            if (!((b) arrayList.get(i2)).f206p) {
                if (i3 != i2) {
                    g(arrayList, arrayList2, i3, i2);
                }
                i3 = i2 + 1;
                if (((Boolean) arrayList2.get(i2)).booleanValue()) {
                    while (i3 < size && ((Boolean) arrayList2.get(i3)).booleanValue() && !((b) arrayList.get(i3)).f206p) {
                        i3++;
                    }
                }
                g(arrayList, arrayList2, i2, i3);
                i2 = i3 - 1;
            }
            i2++;
        }
        if (i3 != size) {
            g(arrayList, arrayList2, i3, size);
        }
    }

    @Override // android.view.LayoutInflater.Factory2
    public final View onCreateView(View view, String str, Context context, AttributeSet attributeSet) {
        boolean zIsAssignableFrom;
        if (!"fragment".equals(str)) {
            return null;
        }
        String attributeValue = attributeSet.getAttributeValue(null, "class");
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, k.f215a);
        if (attributeValue == null) {
            attributeValue = typedArrayObtainStyledAttributes.getString(0);
        }
        int resourceId = typedArrayObtainStyledAttributes.getResourceId(1, -1);
        String string = typedArrayObtainStyledAttributes.getString(2);
        typedArrayObtainStyledAttributes.recycle();
        FragmentActivity fragmentActivity = (FragmentActivity) this.f224i.f210a;
        try {
            d.g gVar = g.f208a;
            Class<?> clsLoadClass = (Class) gVar.get(attributeValue);
            if (clsLoadClass == null) {
                clsLoadClass = fragmentActivity.getClassLoader().loadClass(attributeValue);
                gVar.put(attributeValue, clsLoadClass);
            }
            zIsAssignableFrom = g.class.isAssignableFrom(clsLoadClass);
        } catch (ClassNotFoundException unused) {
            zIsAssignableFrom = false;
        }
        if (!zIsAssignableFrom) {
            return null;
        }
        int id = view != null ? view.getId() : 0;
        if (id == -1 && resourceId == -1 && string == null) {
            throw new IllegalArgumentException(attributeSet.getPositionDescription() + ": Must specify unique android:id, android:tag, or have a parent with an id for " + attributeValue);
        }
        if (resourceId != -1) {
            h();
        }
        if (string != null) {
            ArrayList arrayList = this.f218c;
            for (int size = arrayList.size() - 1; size >= 0; size--) {
                if (arrayList.get(size) != null) {
                    throw new ClassCastException();
                }
            }
            SparseArray sparseArray = this.f219d;
            if (sparseArray != null) {
                for (int size2 = sparseArray.size() - 1; size2 >= 0; size2--) {
                    if (this.f219d.valueAt(size2) != null) {
                        throw new ClassCastException();
                    }
                }
            }
        }
        if (id != -1) {
            h();
        }
        this.f225j.getClass();
        g.b(context, attributeValue, null);
        throw null;
    }

    public final String toString() {
        StringBuilder sb = new StringBuilder(128);
        sb.append("FragmentManager{");
        sb.append(Integer.toHexString(System.identityHashCode(this)));
        sb.append(" in ");
        E.a.a(this.f224i, sb);
        sb.append("}}");
        return sb.toString();
    }

    @Override // android.view.LayoutInflater.Factory
    public final View onCreateView(String str, Context context, AttributeSet attributeSet) {
        onCreateView(null, str, context, attributeSet);
        return null;
    }
}
