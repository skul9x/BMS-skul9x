package l;

/* JADX INFO: loaded from: classes.dex */
public final class c extends b {

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public final Object f470c;

    public c() {
        super(12);
        this.f470c = new Object();
    }

    @Override // l.b
    public final Object a() {
        Object objA;
        synchronized (this.f470c) {
            objA = super.a();
        }
        return objA;
    }

    @Override // l.b
    public final boolean b(Object obj) {
        boolean zB;
        synchronized (this.f470c) {
            zB = super.b(obj);
        }
        return zB;
    }
}
