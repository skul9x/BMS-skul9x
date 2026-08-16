package androidx.core.graphics.drawable;

import android.content.res.ColorStateList;
import android.graphics.PorterDuff;
import android.os.Parcel;
import android.os.Parcelable;
import com.smartsoft.ble.util.RequestCode;
import java.nio.charset.Charset;
import z.a;
import z.b;

/* JADX INFO: loaded from: classes.dex */
public class IconCompatParcelizer {
    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    public static IconCompat read(a aVar) {
        IconCompat iconCompat = new IconCompat();
        int i2 = iconCompat.f65a;
        if (aVar.e(1)) {
            i2 = ((b) aVar).f783e.readInt();
        }
        iconCompat.f65a = i2;
        byte[] bArr = iconCompat.f67c;
        if (aVar.e(2)) {
            Parcel parcel = ((b) aVar).f783e;
            int i3 = parcel.readInt();
            if (i3 < 0) {
                bArr = null;
            } else {
                byte[] bArr2 = new byte[i3];
                parcel.readByteArray(bArr2);
                bArr = bArr2;
            }
        }
        iconCompat.f67c = bArr;
        iconCompat.f68d = aVar.f(iconCompat.f68d, 3);
        int i4 = iconCompat.f69e;
        if (aVar.e(4)) {
            i4 = ((b) aVar).f783e.readInt();
        }
        iconCompat.f69e = i4;
        int i5 = iconCompat.f70f;
        if (aVar.e(5)) {
            i5 = ((b) aVar).f783e.readInt();
        }
        iconCompat.f70f = i5;
        iconCompat.f71g = (ColorStateList) aVar.f(iconCompat.f71g, 6);
        String string = iconCompat.f73i;
        if (aVar.e(7)) {
            string = ((b) aVar).f783e.readString();
        }
        iconCompat.f73i = string;
        String string2 = iconCompat.f74j;
        if (aVar.e(8)) {
            string2 = ((b) aVar).f783e.readString();
        }
        iconCompat.f74j = string2;
        iconCompat.f72h = PorterDuff.Mode.valueOf(iconCompat.f73i);
        switch (iconCompat.f65a) {
            case -1:
                Parcelable parcelable = iconCompat.f68d;
                if (parcelable == null) {
                    throw new IllegalArgumentException("Invalid icon");
                }
                iconCompat.f66b = parcelable;
                return iconCompat;
            case 0:
            default:
                return iconCompat;
            case RequestCode.LOCATION /* 1 */:
            case 5:
                Parcelable parcelable2 = iconCompat.f68d;
                if (parcelable2 != null) {
                    iconCompat.f66b = parcelable2;
                } else {
                    byte[] bArr3 = iconCompat.f67c;
                    iconCompat.f66b = bArr3;
                    iconCompat.f65a = 3;
                    iconCompat.f69e = 0;
                    iconCompat.f70f = bArr3.length;
                }
                return iconCompat;
            case 2:
            case 4:
            case 6:
                String str = new String(iconCompat.f67c, Charset.forName("UTF-16"));
                iconCompat.f66b = str;
                if (iconCompat.f65a == 2 && iconCompat.f74j == null) {
                    iconCompat.f74j = str.split(":", -1)[0];
                }
                return iconCompat;
            case 3:
                iconCompat.f66b = iconCompat.f67c;
                return iconCompat;
        }
    }

    public static void write(IconCompat iconCompat, a aVar) {
        aVar.getClass();
        iconCompat.f73i = iconCompat.f72h.name();
        switch (iconCompat.f65a) {
            case -1:
                iconCompat.f68d = (Parcelable) iconCompat.f66b;
                break;
            case RequestCode.LOCATION /* 1 */:
            case 5:
                iconCompat.f68d = (Parcelable) iconCompat.f66b;
                break;
            case 2:
                iconCompat.f67c = ((String) iconCompat.f66b).getBytes(Charset.forName("UTF-16"));
                break;
            case 3:
                iconCompat.f67c = (byte[]) iconCompat.f66b;
                break;
            case 4:
            case 6:
                iconCompat.f67c = iconCompat.f66b.toString().getBytes(Charset.forName("UTF-16"));
                break;
        }
        int i2 = iconCompat.f65a;
        if (-1 != i2) {
            aVar.h(1);
            ((b) aVar).f783e.writeInt(i2);
        }
        byte[] bArr = iconCompat.f67c;
        if (bArr != null) {
            aVar.h(2);
            int length = bArr.length;
            Parcel parcel = ((b) aVar).f783e;
            parcel.writeInt(length);
            parcel.writeByteArray(bArr);
        }
        Parcelable parcelable = iconCompat.f68d;
        if (parcelable != null) {
            aVar.h(3);
            ((b) aVar).f783e.writeParcelable(parcelable, 0);
        }
        int i3 = iconCompat.f69e;
        if (i3 != 0) {
            aVar.h(4);
            ((b) aVar).f783e.writeInt(i3);
        }
        int i4 = iconCompat.f70f;
        if (i4 != 0) {
            aVar.h(5);
            ((b) aVar).f783e.writeInt(i4);
        }
        ColorStateList colorStateList = iconCompat.f71g;
        if (colorStateList != null) {
            aVar.h(6);
            ((b) aVar).f783e.writeParcelable(colorStateList, 0);
        }
        String str = iconCompat.f73i;
        if (str != null) {
            aVar.h(7);
            ((b) aVar).f783e.writeString(str);
        }
        String str2 = iconCompat.f74j;
        if (str2 != null) {
            aVar.h(8);
            ((b) aVar).f783e.writeString(str2);
        }
    }
}
