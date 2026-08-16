package m;

import android.view.DisplayCutout;
import android.view.WindowInsets;
import java.util.Objects;

/* JADX INFO: loaded from: classes.dex */
public class I extends H {
    public I(N n2, WindowInsets windowInsets) {
        super(n2, windowInsets);
    }

    @Override // m.M
    public N a() {
        return N.c(this.f487c.consumeDisplayCutout(), null);
    }

    @Override // m.M
    public C0004e e() {
        DisplayCutout displayCutout = this.f487c.getDisplayCutout();
        if (displayCutout == null) {
            return null;
        }
        return new C0004e(displayCutout);
    }

    @Override // m.G, m.M
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof I)) {
            return false;
        }
        I i2 = (I) obj;
        return Objects.equals(this.f487c, i2.f487c) && Objects.equals(this.f489e, i2.f489e);
    }

    @Override // m.M
    public int hashCode() {
        return this.f487c.hashCode();
    }
}
