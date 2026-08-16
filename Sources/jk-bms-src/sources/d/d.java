package d;

import androidx.fragment.app.i;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
public final class d implements Set {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ int f388a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final /* synthetic */ i f389b;

    public /* synthetic */ d(i iVar, int i2) {
        this.f388a = i2;
        this.f389b = iVar;
    }

    @Override // java.util.Set, java.util.Collection
    public final boolean add(Object obj) {
        switch (this.f388a) {
            case 0:
                throw new UnsupportedOperationException();
            default:
                throw new UnsupportedOperationException();
        }
    }

    @Override // java.util.Set, java.util.Collection
    public final boolean addAll(Collection collection) {
        switch (this.f388a) {
            case 0:
                i iVar = this.f389b;
                int iD = iVar.d();
                Iterator it = collection.iterator();
                while (it.hasNext()) {
                    Map.Entry entry = (Map.Entry) it.next();
                    ((a) iVar.f213d).put(entry.getKey(), entry.getValue());
                }
                return iD != iVar.d();
            default:
                throw new UnsupportedOperationException();
        }
    }

    @Override // java.util.Set, java.util.Collection
    public final void clear() {
        switch (this.f388a) {
            case 0:
                this.f389b.a();
                break;
            default:
                this.f389b.a();
                break;
        }
    }

    @Override // java.util.Set, java.util.Collection
    public final boolean contains(Object obj) {
        switch (this.f388a) {
            case 0:
                if (!(obj instanceof Map.Entry)) {
                    return false;
                }
                Map.Entry entry = (Map.Entry) obj;
                Object key = entry.getKey();
                i iVar = this.f389b;
                int iE = iVar.e(key);
                if (iE < 0) {
                    return false;
                }
                Object objB = iVar.b(iE, 1);
                Object value = entry.getValue();
                return objB == value || (objB != null && objB.equals(value));
            default:
                return this.f389b.e(obj) >= 0;
        }
    }

    @Override // java.util.Set, java.util.Collection
    public final boolean containsAll(Collection collection) {
        switch (this.f388a) {
            case 0:
                Iterator it = collection.iterator();
                while (it.hasNext()) {
                    if (!contains(it.next())) {
                        return false;
                    }
                }
                return true;
            default:
                Map mapC = this.f389b.c();
                Iterator it2 = collection.iterator();
                while (it2.hasNext()) {
                    if (!mapC.containsKey(it2.next())) {
                        return false;
                    }
                }
                return true;
        }
    }

    @Override // java.util.Set, java.util.Collection
    public final boolean equals(Object obj) {
        switch (this.f388a) {
            case 0:
                break;
        }
        return i.i(this, obj);
    }

    @Override // java.util.Set, java.util.Collection
    public final int hashCode() {
        switch (this.f388a) {
            case 0:
                i iVar = this.f389b;
                int iHashCode = 0;
                for (int iD = iVar.d() - 1; iD >= 0; iD--) {
                    Object objB = iVar.b(iD, 0);
                    Object objB2 = iVar.b(iD, 1);
                    iHashCode += (objB == null ? 0 : objB.hashCode()) ^ (objB2 == null ? 0 : objB2.hashCode());
                }
                return iHashCode;
            default:
                i iVar2 = this.f389b;
                int iHashCode2 = 0;
                for (int iD2 = iVar2.d() - 1; iD2 >= 0; iD2--) {
                    Object objB3 = iVar2.b(iD2, 0);
                    iHashCode2 += objB3 == null ? 0 : objB3.hashCode();
                }
                return iHashCode2;
        }
    }

    @Override // java.util.Set, java.util.Collection
    public final boolean isEmpty() {
        switch (this.f388a) {
            case 0:
                return this.f389b.d() == 0;
            default:
                return this.f389b.d() == 0;
        }
    }

    @Override // java.util.Set, java.util.Collection, java.lang.Iterable
    public final Iterator iterator() {
        switch (this.f388a) {
            case 0:
                return new e(this.f389b);
            default:
                return new c(this.f389b, 0);
        }
    }

    @Override // java.util.Set, java.util.Collection
    public final boolean remove(Object obj) {
        switch (this.f388a) {
            case 0:
                throw new UnsupportedOperationException();
            default:
                i iVar = this.f389b;
                int iE = iVar.e(obj);
                if (iE < 0) {
                    return false;
                }
                iVar.g(iE);
                return true;
        }
    }

    @Override // java.util.Set, java.util.Collection
    public final boolean removeAll(Collection collection) {
        switch (this.f388a) {
            case 0:
                throw new UnsupportedOperationException();
            default:
                Map mapC = this.f389b.c();
                int size = mapC.size();
                Iterator it = collection.iterator();
                while (it.hasNext()) {
                    mapC.remove(it.next());
                }
                return size != mapC.size();
        }
    }

    @Override // java.util.Set, java.util.Collection
    public final boolean retainAll(Collection collection) {
        switch (this.f388a) {
            case 0:
                throw new UnsupportedOperationException();
            default:
                Map mapC = this.f389b.c();
                int size = mapC.size();
                Iterator it = mapC.keySet().iterator();
                while (it.hasNext()) {
                    if (!collection.contains(it.next())) {
                        it.remove();
                    }
                }
                return size != mapC.size();
        }
    }

    @Override // java.util.Set, java.util.Collection
    public final int size() {
        switch (this.f388a) {
            case 0:
                break;
        }
        return this.f389b.d();
    }

    @Override // java.util.Set, java.util.Collection
    public final Object[] toArray(Object[] objArr) {
        switch (this.f388a) {
            case 0:
                throw new UnsupportedOperationException();
            default:
                return this.f389b.j(objArr, 0);
        }
    }

    @Override // java.util.Set, java.util.Collection
    public final Object[] toArray() {
        switch (this.f388a) {
            case 0:
                throw new UnsupportedOperationException();
            default:
                i iVar = this.f389b;
                int iD = iVar.d();
                Object[] objArr = new Object[iD];
                for (int i2 = 0; i2 < iD; i2++) {
                    objArr[i2] = iVar.b(i2, 0);
                }
                return objArr;
        }
    }
}
