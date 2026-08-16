package androidx.core.app;

import android.app.PendingIntent;
import android.os.Parcel;
import android.text.TextUtils;
import androidx.core.graphics.drawable.IconCompat;
import z.a;
import z.b;
import z.c;

/* JADX INFO: loaded from: classes.dex */
public class RemoteActionCompatParcelizer {
    public static RemoteActionCompat read(a aVar) {
        RemoteActionCompat remoteActionCompat = new RemoteActionCompat();
        c cVarG = remoteActionCompat.f51a;
        if (aVar.e(1)) {
            cVarG = aVar.g();
        }
        remoteActionCompat.f51a = (IconCompat) cVarG;
        CharSequence charSequence = remoteActionCompat.f52b;
        if (aVar.e(2)) {
            charSequence = (CharSequence) TextUtils.CHAR_SEQUENCE_CREATOR.createFromParcel(((b) aVar).f783e);
        }
        remoteActionCompat.f52b = charSequence;
        CharSequence charSequence2 = remoteActionCompat.f53c;
        if (aVar.e(3)) {
            charSequence2 = (CharSequence) TextUtils.CHAR_SEQUENCE_CREATOR.createFromParcel(((b) aVar).f783e);
        }
        remoteActionCompat.f53c = charSequence2;
        remoteActionCompat.f54d = (PendingIntent) aVar.f(remoteActionCompat.f54d, 4);
        boolean z2 = remoteActionCompat.f55e;
        if (aVar.e(5)) {
            z2 = ((b) aVar).f783e.readInt() != 0;
        }
        remoteActionCompat.f55e = z2;
        boolean z3 = remoteActionCompat.f56f;
        if (aVar.e(6)) {
            z3 = ((b) aVar).f783e.readInt() != 0;
        }
        remoteActionCompat.f56f = z3;
        return remoteActionCompat;
    }

    public static void write(RemoteActionCompat remoteActionCompat, a aVar) {
        aVar.getClass();
        IconCompat iconCompat = remoteActionCompat.f51a;
        aVar.h(1);
        aVar.i(iconCompat);
        CharSequence charSequence = remoteActionCompat.f52b;
        aVar.h(2);
        Parcel parcel = ((b) aVar).f783e;
        TextUtils.writeToParcel(charSequence, parcel, 0);
        CharSequence charSequence2 = remoteActionCompat.f53c;
        aVar.h(3);
        TextUtils.writeToParcel(charSequence2, parcel, 0);
        PendingIntent pendingIntent = remoteActionCompat.f54d;
        aVar.h(4);
        parcel.writeParcelable(pendingIntent, 0);
        boolean z2 = remoteActionCompat.f55e;
        aVar.h(5);
        parcel.writeInt(z2 ? 1 : 0);
        boolean z3 = remoteActionCompat.f56f;
        aVar.h(6);
        parcel.writeInt(z3 ? 1 : 0);
    }
}
