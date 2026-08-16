package androidx.fragment.app;

import android.transition.Transition;
import android.util.SparseArray;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public abstract class o {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public static final p f232a = new p();

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public static final p f233b;

    static {
        p pVar = null;
        try {
            pVar = (p) Class.forName("androidx.transition.FragmentTransitionSupport").getDeclaredConstructor(null).newInstance(null);
        } catch (Exception unused) {
        }
        f233b = pVar;
    }

    public static p a() {
        ArrayList arrayList = new ArrayList();
        if (arrayList.isEmpty()) {
            return null;
        }
        p pVar = f232a;
        int size = arrayList.size();
        for (int i2 = 0; i2 < size; i2++) {
            if (!(arrayList.get(i2) instanceof Transition)) {
                p pVar2 = f233b;
                if (pVar2 != null) {
                    int size2 = arrayList.size();
                    for (int i3 = 0; i3 < size2; i3++) {
                        if (arrayList.get(i3) instanceof Transition) {
                        }
                    }
                    return pVar2;
                }
                throw new IllegalArgumentException("Invalid Transition types");
            }
        }
        return pVar;
    }

    public static void b(l lVar, ArrayList arrayList, ArrayList arrayList2, int i2, int i3, boolean z2) {
        if (lVar.f223h < 1) {
            return;
        }
        SparseArray sparseArray = new SparseArray();
        int i4 = i2;
        while (true) {
            if (i4 >= i3) {
                break;
            }
            b bVar = (b) arrayList.get(i4);
            if (((Boolean) arrayList2.get(i4)).booleanValue()) {
                Window window = ((FragmentActivity) bVar.f191a.f225j.f211b).getWindow();
                if (window != null && window.peekDecorView() != null) {
                    ArrayList arrayList3 = bVar.f192b;
                    for (int size = arrayList3.size() - 1; size >= 0; size--) {
                        ((a) arrayList3.get(size)).getClass();
                    }
                }
            } else {
                int size2 = bVar.f192b.size();
                for (int i5 = 0; i5 < size2; i5++) {
                    ((a) bVar.f192b.get(i5)).getClass();
                }
            }
            i4++;
        }
        if (sparseArray.size() != 0) {
            new View((FragmentActivity) lVar.f224i.f210a);
            int size3 = sparseArray.size();
            for (int i6 = 0; i6 < size3; i6++) {
                int iKeyAt = sparseArray.keyAt(i6);
                for (int i7 = i3 - 1; i7 >= i2; i7--) {
                    ArrayList arrayList4 = ((b) arrayList.get(i7)).f192b;
                    int size4 = arrayList4.size();
                    for (int i8 = 0; i8 < size4; i8++) {
                        ((a) arrayList4.get(i8)).getClass();
                    }
                }
                n nVar = (n) sparseArray.valueAt(i6);
                ViewGroup viewGroup = null;
                if (z2) {
                    Window window2 = ((FragmentActivity) lVar.f225j.f211b).getWindow();
                    if (window2 != null && window2.peekDecorView() != null) {
                        viewGroup = (ViewGroup) ((FragmentActivity) lVar.f225j.f211b).findViewById(iKeyAt);
                    }
                    if (viewGroup != null) {
                        nVar.getClass();
                        if (a() != null) {
                            new ArrayList();
                            new ArrayList();
                        }
                    }
                } else {
                    Window window3 = ((FragmentActivity) lVar.f225j.f211b).getWindow();
                    if (window3 != null && window3.peekDecorView() != null) {
                        viewGroup = (ViewGroup) ((FragmentActivity) lVar.f225j.f211b).findViewById(iKeyAt);
                    }
                    if (viewGroup != null) {
                        nVar.getClass();
                        if (a() != null) {
                            new ArrayList();
                            new ArrayList();
                        }
                    }
                }
            }
        }
    }
}
