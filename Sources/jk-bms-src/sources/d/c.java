package d;

import androidx.fragment.app.i;
import java.util.Iterator;
import java.util.NoSuchElementException;

/* JADX INFO: loaded from: classes.dex */
public final class c implements Iterator {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final int f383a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public int f384b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public int f385c;

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public boolean f386d = false;

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public final /* synthetic */ i f387e;

    public c(i iVar, int i2) {
        this.f387e = iVar;
        this.f383a = i2;
        this.f384b = iVar.d();
    }

    @Override // java.util.Iterator
    public final boolean hasNext() {
        return this.f385c < this.f384b;
    }

    @Override // java.util.Iterator
    public final Object next() {
        if (!hasNext()) {
            throw new NoSuchElementException();
        }
        Object objB = this.f387e.b(this.f385c, this.f383a);
        this.f385c++;
        this.f386d = true;
        return objB;
    }

    @Override // java.util.Iterator
    public final void remove() {
        if (!this.f386d) {
            throw new IllegalStateException();
        }
        int i2 = this.f385c - 1;
        this.f385c = i2;
        this.f384b--;
        this.f386d = false;
        this.f387e.g(i2);
    }
}
