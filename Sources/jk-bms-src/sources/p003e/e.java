package p003e;

import E.a;

/* JADX INFO: loaded from: classes.dex */
public final class e extends a {
    @Override // E.a
    public final boolean b(g gVar, c cVar) {
        c cVar2 = c.f410b;
        synchronized (gVar) {
            try {
                if (gVar.f425b != cVar) {
                    return false;
                }
                gVar.f425b = cVar2;
                return true;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // E.a
    public final boolean c(g gVar, Object obj, Object obj2) {
        synchronized (gVar) {
            try {
                if (gVar.f424a != obj) {
                    return false;
                }
                gVar.f424a = obj2;
                return true;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // E.a
    public final boolean d(g gVar, f fVar, f fVar2) {
        synchronized (gVar) {
            try {
                if (gVar.f426c != fVar) {
                    return false;
                }
                gVar.f426c = fVar2;
                return true;
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // E.a
    public final void u(f fVar, f fVar2) {
        fVar.f419b = fVar2;
    }

    @Override // E.a
    public final void v(f fVar, Thread thread) {
        fVar.f418a = thread;
    }
}
