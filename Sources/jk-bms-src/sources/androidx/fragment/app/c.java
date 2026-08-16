package androidx.fragment.app;

import android.os.Parcel;
import android.os.Parcelable;
import com.smartsoft.ble.util.RequestCode;

/* JADX INFO: loaded from: classes.dex */
public final class c implements Parcelable.Creator {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ int f207a;

    @Override // android.os.Parcelable.Creator
    public final Object createFromParcel(Parcel parcel) {
        switch (this.f207a) {
            case 0:
                return new BackStackState(parcel);
            case RequestCode.LOCATION /* 1 */:
                FragmentManagerState fragmentManagerState = new FragmentManagerState();
                fragmentManagerState.f169d = -1;
                fragmentManagerState.f166a = (FragmentState[]) parcel.createTypedArray(FragmentState.CREATOR);
                fragmentManagerState.f167b = parcel.createIntArray();
                fragmentManagerState.f168c = (BackStackState[]) parcel.createTypedArray(BackStackState.CREATOR);
                fragmentManagerState.f169d = parcel.readInt();
                fragmentManagerState.f170e = parcel.readInt();
                return fragmentManagerState;
            default:
                return new FragmentState(parcel);
        }
    }

    @Override // android.os.Parcelable.Creator
    public final Object[] newArray(int i2) {
        switch (this.f207a) {
            case 0:
                return new BackStackState[i2];
            case RequestCode.LOCATION /* 1 */:
                return new FragmentManagerState[i2];
            default:
                return new FragmentState[i2];
        }
    }
}
