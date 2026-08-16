package z;

import android.os.Parcel;
import android.util.SparseIntArray;

/* JADX INFO: loaded from: classes.dex */
public final class b extends a {

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public final SparseIntArray f782d;

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public final Parcel f783e;

    /* JADX INFO: renamed from: f, reason: collision with root package name */
    public final int f784f;

    /* JADX INFO: renamed from: g, reason: collision with root package name */
    public final int f785g;

    /* JADX INFO: renamed from: h, reason: collision with root package name */
    public final String f786h;

    /* JADX INFO: renamed from: i, reason: collision with root package name */
    public int f787i;

    /* JADX INFO: renamed from: j, reason: collision with root package name */
    public int f788j;

    /* JADX INFO: renamed from: k, reason: collision with root package name */
    public int f789k;

    public b(Parcel parcel) {
        this(parcel, parcel.dataPosition(), parcel.dataSize(), "", new d.a(), new d.a(), new d.a());
    }

    @Override // z.a
    public final b a() {
        Parcel parcel = this.f783e;
        int iDataPosition = parcel.dataPosition();
        int i2 = this.f788j;
        if (i2 == this.f784f) {
            i2 = this.f785g;
        }
        return new b(parcel, iDataPosition, i2, this.f786h + "  ", this.f779a, this.f780b, this.f781c);
    }

    @Override // z.a
    public final boolean e(int i2) {
        while (this.f788j < this.f785g) {
            int i3 = this.f789k;
            if (i3 == i2) {
                return true;
            }
            if (String.valueOf(i3).compareTo(String.valueOf(i2)) > 0) {
                return false;
            }
            int i4 = this.f788j;
            Parcel parcel = this.f783e;
            parcel.setDataPosition(i4);
            int i5 = parcel.readInt();
            this.f789k = parcel.readInt();
            this.f788j += i5;
        }
        return this.f789k == i2;
    }

    @Override // z.a
    public final void h(int i2) {
        int i3 = this.f787i;
        SparseIntArray sparseIntArray = this.f782d;
        Parcel parcel = this.f783e;
        if (i3 >= 0) {
            int i4 = sparseIntArray.get(i3);
            int iDataPosition = parcel.dataPosition();
            parcel.setDataPosition(i4);
            parcel.writeInt(iDataPosition - i4);
            parcel.setDataPosition(iDataPosition);
        }
        this.f787i = i2;
        sparseIntArray.put(i2, parcel.dataPosition());
        parcel.writeInt(0);
        parcel.writeInt(i2);
    }

    public b(Parcel parcel, int i2, int i3, String str, d.a aVar, d.a aVar2, d.a aVar3) {
        super(aVar, aVar2, aVar3);
        this.f782d = new SparseIntArray();
        this.f787i = -1;
        this.f789k = -1;
        this.f783e = parcel;
        this.f784f = i2;
        this.f785g = i3;
        this.f788j = i2;
        this.f786h = str;
    }
}
