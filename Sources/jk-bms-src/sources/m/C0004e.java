package m;

import android.view.DisplayCutout;
import java.util.Objects;

/* JADX INFO: renamed from: m.e, reason: case insensitive filesystem */
/* JADX INFO: loaded from: classes.dex */
public final class C0004e {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final DisplayCutout f507a;

    public C0004e(DisplayCutout displayCutout) {
        this.f507a = displayCutout;
    }

    public final boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || C0004e.class != obj.getClass()) {
            return false;
        }
        return Objects.equals(this.f507a, ((C0004e) obj).f507a);
    }

    public final int hashCode() {
        return this.f507a.hashCode();
    }

    public final String toString() {
        return "DisplayCutoutCompat{" + this.f507a + "}";
    }
}
