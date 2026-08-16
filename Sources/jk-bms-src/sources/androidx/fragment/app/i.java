package androidx.fragment.app;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
public final class i {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public Object f210a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public Object f211b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public Object f212c;

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public final Object f213d;

    public i(FragmentActivity fragmentActivity) {
        this.f211b = fragmentActivity;
        h hVar = fragmentActivity.f158b;
        this.f213d = new l();
        this.f210a = fragmentActivity;
        if (hVar == null) {
            throw new NullPointerException("handler == null");
        }
        this.f212c = hVar;
    }

    public static boolean i(Set set, Object obj) {
        if (set == obj) {
            return true;
        }
        if (obj instanceof Set) {
            Set set2 = (Set) obj;
            try {
                return set.size() == set2.size() && set.containsAll(set2);
            } catch (ClassCastException | NullPointerException unused) {
            }
        }
        return false;
    }

    public void a() {
        ((d.a) this.f213d).clear();
    }

    public Object b(int i2, int i3) {
        return ((d.a) this.f213d).f400b[(i2 << 1) + i3];
    }

    public Map c() {
        return (d.a) this.f213d;
    }

    public int d() {
        return ((d.a) this.f213d).f401c;
    }

    public int e(Object obj) {
        return ((d.a) this.f213d).d(obj);
    }

    public int f(Object obj) {
        return ((d.a) this.f213d).f(obj);
    }

    public void g(int i2) {
        ((d.a) this.f213d).g(i2);
    }

    public void h(Object obj, ArrayList arrayList, HashSet hashSet) {
        if (arrayList.contains(obj)) {
            return;
        }
        if (hashSet.contains(obj)) {
            throw new RuntimeException("This graph contains cyclic dependencies");
        }
        hashSet.add(obj);
        ArrayList arrayList2 = (ArrayList) ((d.g) this.f211b).get(obj);
        if (arrayList2 != null) {
            int size = arrayList2.size();
            for (int i2 = 0; i2 < size; i2++) {
                h(arrayList2.get(i2), arrayList, hashSet);
            }
        }
        hashSet.remove(obj);
        arrayList.add(obj);
    }

    public Object[] j(Object[] objArr, int i2) {
        int iD = d();
        if (objArr.length < iD) {
            objArr = (Object[]) Array.newInstance(objArr.getClass().getComponentType(), iD);
        }
        for (int i3 = 0; i3 < iD; i3++) {
            objArr[i3] = b(i3, i2);
        }
        if (objArr.length > iD) {
            objArr[iD] = null;
        }
        return objArr;
    }

    public i(d.a aVar) {
        this.f213d = aVar;
    }

    public i() {
        this.f210a = new l.b(10);
        this.f211b = new d.g();
        this.f212c = new ArrayList();
        this.f213d = new HashSet();
    }
}
