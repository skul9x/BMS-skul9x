package d;

/* JADX INFO: loaded from: classes.dex */
public final class h implements Cloneable {

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public static final Object f402e = new Object();

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public boolean f403a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public int[] f404b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public Object[] f405c;

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public int f406d;

    public h() {
        this(10);
    }

    public final void a() {
        int i2 = this.f406d;
        int[] iArr = this.f404b;
        Object[] objArr = this.f405c;
        int i3 = 0;
        for (int i4 = 0; i4 < i2; i4++) {
            Object obj = objArr[i4];
            if (obj != f402e) {
                if (i4 != i3) {
                    iArr[i3] = iArr[i4];
                    objArr[i3] = obj;
                    objArr[i4] = null;
                }
                i3++;
            }
        }
        this.f403a = false;
        this.f406d = i3;
    }

    public final int b() {
        if (this.f403a) {
            a();
        }
        return this.f406d;
    }

    public final Object c(int i2) {
        if (this.f403a) {
            a();
        }
        return this.f405c[i2];
    }

    public final Object clone() {
        try {
            h hVar = (h) super.clone();
            hVar.f404b = (int[]) this.f404b.clone();
            hVar.f405c = (Object[]) this.f405c.clone();
            return hVar;
        } catch (CloneNotSupportedException e2) {
            throw new AssertionError(e2);
        }
    }

    public final String toString() {
        if (b() <= 0) {
            return "{}";
        }
        StringBuilder sb = new StringBuilder(this.f406d * 28);
        sb.append('{');
        for (int i2 = 0; i2 < this.f406d; i2++) {
            if (i2 > 0) {
                sb.append(", ");
            }
            if (this.f403a) {
                a();
            }
            sb.append(this.f404b[i2]);
            sb.append('=');
            Object objC = c(i2);
            if (objC != this) {
                sb.append(objC);
            } else {
                sb.append("(this Map)");
            }
        }
        sb.append('}');
        return sb.toString();
    }

    public h(int i2) {
        this.f403a = false;
        if (i2 == 0) {
            this.f404b = b.f381a;
            this.f405c = b.f382b;
        } else {
            int i3 = i2 * 4;
            for (int i4 = 4; i4 < 32; i4++) {
                int i5 = (1 << i4) - 12;
                if (i3 <= i5) {
                    i3 = i5;
                    break;
                }
            }
            int i6 = i3 / 4;
            this.f404b = new int[i6];
            this.f405c = new Object[i6];
        }
        this.f406d = 0;
    }
}
