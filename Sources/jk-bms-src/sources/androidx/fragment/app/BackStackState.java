package androidx.fragment.app;

import android.os.Parcel;
import android.os.Parcelable;
import android.text.TextUtils;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
final class BackStackState implements Parcelable {
    public static final Parcelable.Creator<BackStackState> CREATOR = new c(0);

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final int[] f145a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final int f146b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public final int f147c;

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public final String f148d;

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public final int f149e;

    /* JADX INFO: renamed from: f, reason: collision with root package name */
    public final int f150f;

    /* JADX INFO: renamed from: g, reason: collision with root package name */
    public final CharSequence f151g;

    /* JADX INFO: renamed from: h, reason: collision with root package name */
    public final int f152h;

    /* JADX INFO: renamed from: i, reason: collision with root package name */
    public final CharSequence f153i;

    /* JADX INFO: renamed from: j, reason: collision with root package name */
    public final ArrayList f154j;

    /* JADX INFO: renamed from: k, reason: collision with root package name */
    public final ArrayList f155k;

    /* JADX INFO: renamed from: l, reason: collision with root package name */
    public final boolean f156l;

    public BackStackState(Parcel parcel) {
        this.f145a = parcel.createIntArray();
        this.f146b = parcel.readInt();
        this.f147c = parcel.readInt();
        this.f148d = parcel.readString();
        this.f149e = parcel.readInt();
        this.f150f = parcel.readInt();
        Parcelable.Creator creator = TextUtils.CHAR_SEQUENCE_CREATOR;
        this.f151g = (CharSequence) creator.createFromParcel(parcel);
        this.f152h = parcel.readInt();
        this.f153i = (CharSequence) creator.createFromParcel(parcel);
        this.f154j = parcel.createStringArrayList();
        this.f155k = parcel.createStringArrayList();
        this.f156l = parcel.readInt() != 0;
    }

    @Override // android.os.Parcelable
    public final int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public final void writeToParcel(Parcel parcel, int i2) {
        parcel.writeIntArray(this.f145a);
        parcel.writeInt(this.f146b);
        parcel.writeInt(this.f147c);
        parcel.writeString(this.f148d);
        parcel.writeInt(this.f149e);
        parcel.writeInt(this.f150f);
        TextUtils.writeToParcel(this.f151g, parcel, 0);
        parcel.writeInt(this.f152h);
        TextUtils.writeToParcel(this.f153i, parcel, 0);
        parcel.writeStringList(this.f154j);
        parcel.writeStringList(this.f155k);
        parcel.writeInt(this.f156l ? 1 : 0);
    }
}
