package androidx.fragment.app;

import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public final class b {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final l f191a;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public int f193c;

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public int f194d;

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public int f195e;

    /* JADX INFO: renamed from: f, reason: collision with root package name */
    public int f196f;

    /* JADX INFO: renamed from: g, reason: collision with root package name */
    public int f197g;

    /* JADX INFO: renamed from: h, reason: collision with root package name */
    public int f198h;

    /* JADX INFO: renamed from: i, reason: collision with root package name */
    public boolean f199i;

    /* JADX INFO: renamed from: j, reason: collision with root package name */
    public String f200j;

    /* JADX INFO: renamed from: l, reason: collision with root package name */
    public int f202l;

    /* JADX INFO: renamed from: m, reason: collision with root package name */
    public CharSequence f203m;

    /* JADX INFO: renamed from: n, reason: collision with root package name */
    public int f204n;

    /* JADX INFO: renamed from: o, reason: collision with root package name */
    public CharSequence f205o;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final ArrayList f192b = new ArrayList();

    /* JADX INFO: renamed from: k, reason: collision with root package name */
    public int f201k = -1;

    /* JADX INFO: renamed from: p, reason: collision with root package name */
    public boolean f206p = false;

    public b(l lVar) {
        this.f191a = lVar;
    }

    public final void a() {
        if (this.f199i) {
            int i2 = l.f216q;
            ArrayList arrayList = this.f192b;
            int size = arrayList.size();
            for (int i3 = 0; i3 < size; i3++) {
                ((a) arrayList.get(i3)).getClass();
            }
        }
    }

    public final String toString() {
        StringBuilder sb = new StringBuilder(128);
        sb.append("BackStackEntry{");
        sb.append(Integer.toHexString(System.identityHashCode(this)));
        if (this.f201k >= 0) {
            sb.append(" #");
            sb.append(this.f201k);
        }
        if (this.f200j != null) {
            sb.append(" ");
            sb.append(this.f200j);
        }
        sb.append("}");
        return sb.toString();
    }
}
