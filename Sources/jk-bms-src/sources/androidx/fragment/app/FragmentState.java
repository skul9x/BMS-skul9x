package androidx.fragment.app;

import android.os.Bundle;
import android.os.Parcel;
import android.os.Parcelable;

/* JADX INFO: loaded from: classes.dex */
final class FragmentState implements Parcelable {
    public static final Parcelable.Creator<FragmentState> CREATOR = new c(2);

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final String f171a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final int f172b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public final boolean f173c;

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public final int f174d;

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public final int f175e;

    /* JADX INFO: renamed from: f, reason: collision with root package name */
    public final String f176f;

    /* JADX INFO: renamed from: g, reason: collision with root package name */
    public final boolean f177g;

    /* JADX INFO: renamed from: h, reason: collision with root package name */
    public final boolean f178h;

    /* JADX INFO: renamed from: i, reason: collision with root package name */
    public final Bundle f179i;

    /* JADX INFO: renamed from: j, reason: collision with root package name */
    public final boolean f180j;

    /* JADX INFO: renamed from: k, reason: collision with root package name */
    public final Bundle f181k;

    public FragmentState(Parcel parcel) {
        this.f171a = parcel.readString();
        this.f172b = parcel.readInt();
        this.f173c = parcel.readInt() != 0;
        this.f174d = parcel.readInt();
        this.f175e = parcel.readInt();
        this.f176f = parcel.readString();
        this.f177g = parcel.readInt() != 0;
        this.f178h = parcel.readInt() != 0;
        this.f179i = parcel.readBundle();
        this.f180j = parcel.readInt() != 0;
        this.f181k = parcel.readBundle();
    }

    @Override // android.os.Parcelable
    public final int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public final void writeToParcel(Parcel parcel, int i2) {
        parcel.writeString(this.f171a);
        parcel.writeInt(this.f172b);
        parcel.writeInt(this.f173c ? 1 : 0);
        parcel.writeInt(this.f174d);
        parcel.writeInt(this.f175e);
        parcel.writeString(this.f176f);
        parcel.writeInt(this.f177g ? 1 : 0);
        parcel.writeInt(this.f178h ? 1 : 0);
        parcel.writeBundle(this.f179i);
        parcel.writeInt(this.f180j ? 1 : 0);
        parcel.writeBundle(this.f181k);
    }
}
