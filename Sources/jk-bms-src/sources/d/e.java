package d;

import androidx.fragment.app.i;
import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;

/* JADX INFO: loaded from: classes.dex */
public final class e implements Iterator, Map.Entry {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public int f390a;

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public final /* synthetic */ i f393d;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public boolean f392c = false;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public int f391b = -1;

    public e(i iVar) {
        this.f393d = iVar;
        this.f390a = iVar.d() - 1;
    }

    @Override // java.util.Map.Entry
    public final boolean equals(Object obj) {
        if (!this.f392c) {
            throw new IllegalStateException("This container does not support retaining Map.Entry objects");
        }
        if (!(obj instanceof Map.Entry)) {
            return false;
        }
        Map.Entry entry = (Map.Entry) obj;
        Object key = entry.getKey();
        int i2 = this.f391b;
        i iVar = this.f393d;
        Object objB = iVar.b(i2, 0);
        if (key != objB && (key == null || !key.equals(objB))) {
            return false;
        }
        Object value = entry.getValue();
        Object objB2 = iVar.b(this.f391b, 1);
        return value == objB2 || (value != null && value.equals(objB2));
    }

    @Override // java.util.Map.Entry
    public final Object getKey() {
        if (!this.f392c) {
            throw new IllegalStateException("This container does not support retaining Map.Entry objects");
        }
        return this.f393d.b(this.f391b, 0);
    }

    @Override // java.util.Map.Entry
    public final Object getValue() {
        if (!this.f392c) {
            throw new IllegalStateException("This container does not support retaining Map.Entry objects");
        }
        return this.f393d.b(this.f391b, 1);
    }

    @Override // java.util.Iterator
    public final boolean hasNext() {
        return this.f391b < this.f390a;
    }

    @Override // java.util.Map.Entry
    public final int hashCode() {
        if (!this.f392c) {
            throw new IllegalStateException("This container does not support retaining Map.Entry objects");
        }
        int i2 = this.f391b;
        i iVar = this.f393d;
        Object objB = iVar.b(i2, 0);
        Object objB2 = iVar.b(this.f391b, 1);
        return (objB == null ? 0 : objB.hashCode()) ^ (objB2 != null ? objB2.hashCode() : 0);
    }

    @Override // java.util.Iterator
    public final Object next() {
        if (!hasNext()) {
            throw new NoSuchElementException();
        }
        this.f391b++;
        this.f392c = true;
        return this;
    }

    @Override // java.util.Iterator
    public final void remove() {
        if (!this.f392c) {
            throw new IllegalStateException();
        }
        this.f393d.g(this.f391b);
        this.f391b--;
        this.f390a--;
        this.f392c = false;
    }

    @Override // java.util.Map.Entry
    public final Object setValue(Object obj) {
        if (!this.f392c) {
            throw new IllegalStateException("This container does not support retaining Map.Entry objects");
        }
        i iVar = this.f393d;
        int i2 = (this.f391b << 1) + 1;
        Object[] objArr = ((a) iVar.f213d).f400b;
        Object obj2 = objArr[i2];
        objArr[i2] = obj;
        return obj2;
    }

    public final String toString() {
        return getKey() + "=" + getValue();
    }
}
