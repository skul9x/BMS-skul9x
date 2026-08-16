package j;

import android.graphics.Insets;

/* JADX INFO: loaded from: classes.dex */
public final class b {

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public static final b f462e = new b(0, 0, 0, 0);

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final int f463a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final int f464b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public final int f465c;

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public final int f466d;

    public b(int i2, int i3, int i4, int i5) {
        this.f463a = i2;
        this.f464b = i3;
        this.f465c = i4;
        this.f466d = i5;
    }

    public static b a(int i2, int i3, int i4, int i5) {
        return (i2 == 0 && i3 == 0 && i4 == 0 && i5 == 0) ? f462e : new b(i2, i3, i4, i5);
    }

    public final Insets b() {
        return a.a(this.f463a, this.f464b, this.f465c, this.f466d);
    }

    public final boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || b.class != obj.getClass()) {
            return false;
        }
        b bVar = (b) obj;
        return this.f466d == bVar.f466d && this.f463a == bVar.f463a && this.f465c == bVar.f465c && this.f464b == bVar.f464b;
    }

    public final int hashCode() {
        return (((((this.f463a * 31) + this.f464b) * 31) + this.f465c) * 31) + this.f466d;
    }

    public final String toString() {
        return "Insets{left=" + this.f463a + ", top=" + this.f464b + ", right=" + this.f465c + ", bottom=" + this.f466d + '}';
    }
}
