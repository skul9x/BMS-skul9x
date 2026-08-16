package l;

/* JADX INFO: loaded from: classes.dex */
public class b {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final Object[] f468a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public int f469b;

    public b(int i2) {
        if (i2 <= 0) {
            throw new IllegalArgumentException("The max pool size must be > 0");
        }
        this.f468a = new Object[i2];
    }

    public Object a() {
        int i2 = this.f469b;
        if (i2 <= 0) {
            return null;
        }
        int i3 = i2 - 1;
        Object[] objArr = this.f468a;
        Object obj = objArr[i3];
        if (obj != null) {
            objArr[i3] = null;
            this.f469b = i2 - 1;
            return obj;
        }
        NullPointerException nullPointerException = new NullPointerException("null cannot be cast to non-null type T of androidx.core.util.Pools.SimplePool");
        E.a.x(nullPointerException);
        throw nullPointerException;
    }

    public boolean b(Object obj) {
        int i2 = this.f469b;
        int i3 = 0;
        while (true) {
            Object[] objArr = this.f468a;
            if (i3 >= i2) {
                int i4 = this.f469b;
                if (i4 >= objArr.length) {
                    return false;
                }
                objArr[i4] = obj;
                this.f469b = i4 + 1;
                return true;
            }
            if (objArr[i3] == obj) {
                throw new IllegalStateException("Already in the pool!");
            }
            i3++;
        }
    }
}
