package androidx.customview.view;

import android.os.Parcel;
import android.os.Parcelable;

/* JADX INFO: loaded from: classes.dex */
public abstract class AbsSavedState implements Parcelable {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final Parcelable f112a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public static final AbsSavedState f111b = new AnonymousClass1();
    public static final Parcelable.Creator<AbsSavedState> CREATOR = new a();

    /* JADX INFO: renamed from: androidx.customview.view.AbsSavedState$1, reason: invalid class name */
    public static class AnonymousClass1 extends AbsSavedState {
    }

    public AbsSavedState() {
        this.f112a = null;
    }

    @Override // android.os.Parcelable
    public final int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i2) {
        parcel.writeParcelable(this.f112a, i2);
    }

    public AbsSavedState(Parcelable parcelable) {
        if (parcelable != null) {
            this.f112a = parcelable == f111b ? null : parcelable;
            return;
        }
        throw new IllegalArgumentException("superState must not be null");
    }

    public AbsSavedState(Parcel parcel, ClassLoader classLoader) {
        Parcelable parcelable = parcel.readParcelable(classLoader);
        this.f112a = parcelable == null ? f111b : parcelable;
    }
}
