package u;

import d.h;
import java.util.HashMap;
import java.util.LinkedHashSet;

/* JADX INFO: loaded from: classes.dex */
public class b {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final HashMap f685a = new HashMap();

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final LinkedHashSet f686b = new LinkedHashSet();

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public final h f687c = new h();

    public final void a() {
        h hVar = this.f687c;
        if (hVar.b() > 0) {
            hVar.c(0).getClass();
            throw new ClassCastException();
        }
        int i2 = hVar.f406d;
        Object[] objArr = hVar.f405c;
        for (int i3 = 0; i3 < i2; i3++) {
            objArr[i3] = null;
        }
        hVar.f406d = 0;
        hVar.f403a = false;
    }
}
