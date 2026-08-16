package androidx.versionedparcelable;

import C.a;
import android.annotation.SuppressLint;
import android.os.Parcel;
import android.os.Parcelable;
import z.b;
import z.c;

/* JADX INFO: loaded from: classes.dex */
@SuppressLint({"BanParcelableUsage"})
public class ParcelImpl implements Parcelable {
    public static final Parcelable.Creator<ParcelImpl> CREATOR = new a(8);

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final c f303a;

    public ParcelImpl(Parcel parcel) {
        this.f303a = new b(parcel).g();
    }

    @Override // android.os.Parcelable
    public final int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public final void writeToParcel(Parcel parcel, int i2) {
        new b(parcel).i(this.f303a);
    }
}
