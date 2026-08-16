package d;

import java.util.ConcurrentModificationException;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public class g {

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public static Object[] f395d;

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public static int f396e;

    /* JADX INFO: renamed from: f, reason: collision with root package name */
    public static Object[] f397f;

    /* JADX INFO: renamed from: g, reason: collision with root package name */
    public static int f398g;

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public int[] f399a = b.f381a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public Object[] f400b = b.f382b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public int f401c = 0;

    public static void b(int[] iArr, Object[] objArr, int i2) {
        if (iArr.length == 8) {
            synchronized (a.class) {
                try {
                    if (f398g < 10) {
                        objArr[0] = f397f;
                        objArr[1] = iArr;
                        for (int i3 = (i2 << 1) - 1; i3 >= 2; i3--) {
                            objArr[i3] = null;
                        }
                        f397f = objArr;
                        f398g++;
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
            return;
        }
        if (iArr.length == 4) {
            synchronized (a.class) {
                try {
                    if (f396e < 10) {
                        objArr[0] = f395d;
                        objArr[1] = iArr;
                        for (int i4 = (i2 << 1) - 1; i4 >= 2; i4--) {
                            objArr[i4] = null;
                        }
                        f395d = objArr;
                        f396e++;
                    }
                } catch (Throwable th2) {
                    throw th2;
                }
            }
        }
    }

    public final void a(int i2) {
        if (i2 == 8) {
            synchronized (a.class) {
                try {
                    Object[] objArr = f397f;
                    if (objArr != null) {
                        this.f400b = objArr;
                        f397f = (Object[]) objArr[0];
                        this.f399a = (int[]) objArr[1];
                        objArr[1] = null;
                        objArr[0] = null;
                        f398g--;
                        return;
                    }
                } catch (Throwable th) {
                    throw th;
                }
            }
        } else if (i2 == 4) {
            synchronized (a.class) {
                try {
                    Object[] objArr2 = f395d;
                    if (objArr2 != null) {
                        this.f400b = objArr2;
                        f395d = (Object[]) objArr2[0];
                        this.f399a = (int[]) objArr2[1];
                        objArr2[1] = null;
                        objArr2[0] = null;
                        f396e--;
                        return;
                    }
                } catch (Throwable th2) {
                    throw th2;
                }
            }
        }
        this.f399a = new int[i2];
        this.f400b = new Object[i2 << 1];
    }

    public final int c(Object obj, int i2) {
        int i3 = this.f401c;
        if (i3 == 0) {
            return -1;
        }
        try {
            int iA = b.a(this.f399a, i3, i2);
            if (iA < 0 || obj.equals(this.f400b[iA << 1])) {
                return iA;
            }
            int i4 = iA + 1;
            while (i4 < i3 && this.f399a[i4] == i2) {
                if (obj.equals(this.f400b[i4 << 1])) {
                    return i4;
                }
                i4++;
            }
            for (int i5 = iA - 1; i5 >= 0 && this.f399a[i5] == i2; i5--) {
                if (obj.equals(this.f400b[i5 << 1])) {
                    return i5;
                }
            }
            return ~i4;
        } catch (ArrayIndexOutOfBoundsException unused) {
            throw new ConcurrentModificationException();
        }
    }

    public final void clear() {
        int i2 = this.f401c;
        if (i2 > 0) {
            int[] iArr = this.f399a;
            Object[] objArr = this.f400b;
            this.f399a = b.f381a;
            this.f400b = b.f382b;
            this.f401c = 0;
            b(iArr, objArr, i2);
        }
        if (this.f401c > 0) {
            throw new ConcurrentModificationException();
        }
    }

    public final boolean containsKey(Object obj) {
        return d(obj) >= 0;
    }

    public final boolean containsValue(Object obj) {
        return f(obj) >= 0;
    }

    public final int d(Object obj) {
        return obj == null ? e() : c(obj, obj.hashCode());
    }

    public final int e() {
        int i2 = this.f401c;
        if (i2 == 0) {
            return -1;
        }
        try {
            int iA = b.a(this.f399a, i2, 0);
            if (iA < 0 || this.f400b[iA << 1] == null) {
                return iA;
            }
            int i3 = iA + 1;
            while (i3 < i2 && this.f399a[i3] == 0) {
                if (this.f400b[i3 << 1] == null) {
                    return i3;
                }
                i3++;
            }
            for (int i4 = iA - 1; i4 >= 0 && this.f399a[i4] == 0; i4--) {
                if (this.f400b[i4 << 1] == null) {
                    return i4;
                }
            }
            return ~i3;
        } catch (ArrayIndexOutOfBoundsException unused) {
            throw new ConcurrentModificationException();
        }
    }

    public final boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj instanceof g) {
            g gVar = (g) obj;
            if (this.f401c != gVar.f401c) {
                return false;
            }
            for (int i2 = 0; i2 < this.f401c; i2++) {
                try {
                    Object obj2 = this.f400b[i2 << 1];
                    Object objH = h(i2);
                    Object obj3 = gVar.get(obj2);
                    if (objH == null) {
                        if (obj3 != null || !gVar.containsKey(obj2)) {
                            return false;
                        }
                    } else if (!objH.equals(obj3)) {
                        return false;
                    }
                } catch (ClassCastException | NullPointerException unused) {
                    return false;
                }
            }
            return true;
        }
        if (obj instanceof Map) {
            Map map = (Map) obj;
            if (this.f401c != map.size()) {
                return false;
            }
            for (int i3 = 0; i3 < this.f401c; i3++) {
                try {
                    Object obj4 = this.f400b[i3 << 1];
                    Object objH2 = h(i3);
                    Object obj5 = map.get(obj4);
                    if (objH2 == null) {
                        if (obj5 != null || !map.containsKey(obj4)) {
                            return false;
                        }
                    } else if (!objH2.equals(obj5)) {
                        return false;
                    }
                } catch (ClassCastException | NullPointerException unused2) {
                }
            }
            return true;
        }
        return false;
    }

    public final int f(Object obj) {
        int i2 = this.f401c * 2;
        Object[] objArr = this.f400b;
        if (obj == null) {
            for (int i3 = 1; i3 < i2; i3 += 2) {
                if (objArr[i3] == null) {
                    return i3 >> 1;
                }
            }
            return -1;
        }
        for (int i4 = 1; i4 < i2; i4 += 2) {
            if (obj.equals(objArr[i4])) {
                return i4 >> 1;
            }
        }
        return -1;
    }

    public final Object g(int i2) {
        Object[] objArr = this.f400b;
        int i3 = i2 << 1;
        Object obj = objArr[i3 + 1];
        int i4 = this.f401c;
        int i5 = 0;
        if (i4 <= 1) {
            b(this.f399a, objArr, i4);
            this.f399a = b.f381a;
            this.f400b = b.f382b;
        } else {
            int i6 = i4 - 1;
            int[] iArr = this.f399a;
            if (iArr.length <= 8 || i4 >= iArr.length / 3) {
                if (i2 < i6) {
                    int i7 = i2 + 1;
                    int i8 = i6 - i2;
                    System.arraycopy(iArr, i7, iArr, i2, i8);
                    Object[] objArr2 = this.f400b;
                    System.arraycopy(objArr2, i7 << 1, objArr2, i3, i8 << 1);
                }
                Object[] objArr3 = this.f400b;
                int i9 = i6 << 1;
                objArr3[i9] = null;
                objArr3[i9 + 1] = null;
            } else {
                a(i4 > 8 ? i4 + (i4 >> 1) : 8);
                if (i4 != this.f401c) {
                    throw new ConcurrentModificationException();
                }
                if (i2 > 0) {
                    System.arraycopy(iArr, 0, this.f399a, 0, i2);
                    System.arraycopy(objArr, 0, this.f400b, 0, i3);
                }
                if (i2 < i6) {
                    int i10 = i2 + 1;
                    int i11 = i6 - i2;
                    System.arraycopy(iArr, i10, this.f399a, i2, i11);
                    System.arraycopy(objArr, i10 << 1, this.f400b, i3, i11 << 1);
                }
            }
            i5 = i6;
        }
        if (i4 != this.f401c) {
            throw new ConcurrentModificationException();
        }
        this.f401c = i5;
        return obj;
    }

    public final Object get(Object obj) {
        int iD = d(obj);
        if (iD >= 0) {
            return this.f400b[(iD << 1) + 1];
        }
        return null;
    }

    public final Object h(int i2) {
        return this.f400b[(i2 << 1) + 1];
    }

    public final int hashCode() {
        int[] iArr = this.f399a;
        Object[] objArr = this.f400b;
        int i2 = this.f401c;
        int i3 = 1;
        int i4 = 0;
        int iHashCode = 0;
        while (i4 < i2) {
            Object obj = objArr[i3];
            iHashCode += (obj == null ? 0 : obj.hashCode()) ^ iArr[i4];
            i4++;
            i3 += 2;
        }
        return iHashCode;
    }

    public final boolean isEmpty() {
        return this.f401c <= 0;
    }

    public final Object put(Object obj, Object obj2) {
        int i2;
        int iC;
        int i3 = this.f401c;
        if (obj == null) {
            iC = e();
            i2 = 0;
        } else {
            int iHashCode = obj.hashCode();
            i2 = iHashCode;
            iC = c(obj, iHashCode);
        }
        if (iC >= 0) {
            int i4 = (iC << 1) + 1;
            Object[] objArr = this.f400b;
            Object obj3 = objArr[i4];
            objArr[i4] = obj2;
            return obj3;
        }
        int i5 = ~iC;
        int[] iArr = this.f399a;
        if (i3 >= iArr.length) {
            int i6 = 8;
            if (i3 >= 8) {
                i6 = (i3 >> 1) + i3;
            } else if (i3 < 4) {
                i6 = 4;
            }
            Object[] objArr2 = this.f400b;
            a(i6);
            if (i3 != this.f401c) {
                throw new ConcurrentModificationException();
            }
            int[] iArr2 = this.f399a;
            if (iArr2.length > 0) {
                System.arraycopy(iArr, 0, iArr2, 0, iArr.length);
                System.arraycopy(objArr2, 0, this.f400b, 0, objArr2.length);
            }
            b(iArr, objArr2, i3);
        }
        if (i5 < i3) {
            int[] iArr3 = this.f399a;
            int i7 = i5 + 1;
            System.arraycopy(iArr3, i5, iArr3, i7, i3 - i5);
            Object[] objArr3 = this.f400b;
            System.arraycopy(objArr3, i5 << 1, objArr3, i7 << 1, (this.f401c - i5) << 1);
        }
        int i8 = this.f401c;
        if (i3 == i8) {
            int[] iArr4 = this.f399a;
            if (i5 < iArr4.length) {
                iArr4[i5] = i2;
                Object[] objArr4 = this.f400b;
                int i9 = i5 << 1;
                objArr4[i9] = obj;
                objArr4[i9 + 1] = obj2;
                this.f401c = i8 + 1;
                return null;
            }
        }
        throw new ConcurrentModificationException();
    }

    public final Object remove(Object obj) {
        int iD = d(obj);
        if (iD >= 0) {
            return g(iD);
        }
        return null;
    }

    public final int size() {
        return this.f401c;
    }

    public final String toString() {
        if (isEmpty()) {
            return "{}";
        }
        StringBuilder sb = new StringBuilder(this.f401c * 28);
        sb.append('{');
        for (int i2 = 0; i2 < this.f401c; i2++) {
            if (i2 > 0) {
                sb.append(", ");
            }
            Object obj = this.f400b[i2 << 1];
            if (obj != this) {
                sb.append(obj);
            } else {
                sb.append("(this Map)");
            }
            sb.append('=');
            Object objH = h(i2);
            if (objH != this) {
                sb.append(objH);
            } else {
                sb.append("(this Map)");
            }
        }
        sb.append('}');
        return sb.toString();
    }
}
