package androidx.core.graphics.drawable;

import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.PorterDuff;
import android.os.Build;
import android.os.Parcelable;
import androidx.versionedparcelable.CustomVersionedParcelable;
import com.smartsoft.ble.util.RequestCode;
import java.lang.reflect.InvocationTargetException;
import k.b;

/* JADX INFO: loaded from: classes.dex */
public class IconCompat extends CustomVersionedParcelable {

    /* JADX INFO: renamed from: k, reason: collision with root package name */
    public static final PorterDuff.Mode f64k = PorterDuff.Mode.SRC_IN;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public Object f66b;

    /* JADX INFO: renamed from: j, reason: collision with root package name */
    public String f74j;

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public int f65a = -1;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public byte[] f67c = null;

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public Parcelable f68d = null;

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public int f69e = 0;

    /* JADX INFO: renamed from: f, reason: collision with root package name */
    public int f70f = 0;

    /* JADX INFO: renamed from: g, reason: collision with root package name */
    public ColorStateList f71g = null;

    /* JADX INFO: renamed from: h, reason: collision with root package name */
    public PorterDuff.Mode f72h = f64k;

    /* JADX INFO: renamed from: i, reason: collision with root package name */
    public String f73i = null;

    public final String toString() {
        String str;
        int iIntValue;
        if (this.f65a == -1) {
            return String.valueOf(this.f66b);
        }
        StringBuilder sb = new StringBuilder("Icon(typ=");
        switch (this.f65a) {
            case RequestCode.LOCATION /* 1 */:
                str = "BITMAP";
                break;
            case 2:
                str = "RESOURCE";
                break;
            case 3:
                str = "DATA";
                break;
            case 4:
                str = "URI";
                break;
            case 5:
                str = "BITMAP_MASKABLE";
                break;
            case 6:
                str = "URI_MASKABLE";
                break;
            default:
                str = "UNKNOWN";
                break;
        }
        sb.append(str);
        switch (this.f65a) {
            case RequestCode.LOCATION /* 1 */:
            case 5:
                sb.append(" size=");
                sb.append(((Bitmap) this.f66b).getWidth());
                sb.append("x");
                sb.append(((Bitmap) this.f66b).getHeight());
                break;
            case 2:
                sb.append(" pkg=");
                sb.append(this.f74j);
                sb.append(" id=");
                int i2 = this.f65a;
                if (i2 == -1) {
                    int i3 = Build.VERSION.SDK_INT;
                    Object obj = this.f66b;
                    if (i3 >= 28) {
                        iIntValue = b.a(obj);
                    } else {
                        try {
                            iIntValue = ((Integer) obj.getClass().getMethod("getResId", null).invoke(obj, null)).intValue();
                        } catch (IllegalAccessException | NoSuchMethodException | InvocationTargetException unused) {
                            iIntValue = 0;
                        }
                    }
                } else {
                    if (i2 != 2) {
                        throw new IllegalStateException("called getResId() on " + this);
                    }
                    iIntValue = this.f69e;
                }
                sb.append(String.format("0x%08x", Integer.valueOf(iIntValue)));
                break;
            case 3:
                sb.append(" len=");
                sb.append(this.f69e);
                if (this.f70f != 0) {
                    sb.append(" off=");
                    sb.append(this.f70f);
                }
                break;
            case 4:
            case 6:
                sb.append(" uri=");
                sb.append(this.f66b);
                break;
        }
        if (this.f71g != null) {
            sb.append(" tint=");
            sb.append(this.f71g);
        }
        if (this.f72h != f64k) {
            sb.append(" mode=");
            sb.append(this.f72h);
        }
        sb.append(")");
        return sb.toString();
    }
}
