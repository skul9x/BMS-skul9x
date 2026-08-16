package d;

import androidx.fragment.app.i;
import java.util.Collection;
import java.util.ConcurrentModificationException;
import java.util.Map;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
public final class a extends g implements Map {

    /* JADX INFO: renamed from: h, reason: collision with root package name */
    public i f380h;

    @Override // java.util.Map
    public final Set entrySet() {
        if (this.f380h == null) {
            this.f380h = new i(this);
        }
        i iVar = this.f380h;
        if (((d) iVar.f210a) == null) {
            iVar.f210a = new d(iVar, 0);
        }
        return (d) iVar.f210a;
    }

    @Override // java.util.Map
    public final Set keySet() {
        if (this.f380h == null) {
            this.f380h = new i(this);
        }
        i iVar = this.f380h;
        if (((d) iVar.f211b) == null) {
            iVar.f211b = new d(iVar, 1);
        }
        return (d) iVar.f211b;
    }

    @Override // java.util.Map
    public final void putAll(Map map) {
        int size = map.size() + this.f401c;
        int i2 = this.f401c;
        int[] iArr = this.f399a;
        if (iArr.length < size) {
            Object[] objArr = this.f400b;
            a(size);
            if (this.f401c > 0) {
                System.arraycopy(iArr, 0, this.f399a, 0, i2);
                System.arraycopy(objArr, 0, this.f400b, 0, i2 << 1);
            }
            g.b(iArr, objArr, i2);
        }
        if (this.f401c != i2) {
            throw new ConcurrentModificationException();
        }
        for (Map.Entry entry : map.entrySet()) {
            put(entry.getKey(), entry.getValue());
        }
    }

    @Override // java.util.Map
    public final Collection values() {
        if (this.f380h == null) {
            this.f380h = new i(this);
        }
        i iVar = this.f380h;
        if (((f) iVar.f212c) == null) {
            iVar.f212c = new f(iVar);
        }
        return (f) iVar.f212c;
    }
}
