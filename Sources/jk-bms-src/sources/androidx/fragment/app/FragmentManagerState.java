package androidx.fragment.app;

import android.os.Parcel;
import android.os.Parcelable;

/* JADX INFO: loaded from: classes.dex */
final class FragmentManagerState implements Parcelable {
    public static final Parcelable.Creator<FragmentManagerState> CREATOR = new c(1);

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public FragmentState[] f166a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public int[] f167b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public BackStackState[] f168c;

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public int f169d;

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public int f170e;

    @Override // android.os.Parcelable
    public final int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public final void writeToParcel(Parcel parcel, int i2) {
        parcel.writeTypedArray(this.f166a, i2);
        parcel.writeIntArray(this.f167b);
        parcel.writeTypedArray(this.f168c, i2);
        parcel.writeInt(this.f169d);
        parcel.writeInt(this.f170e);
    }
}
