package A;

import android.view.View;
import java.lang.reflect.Field;
import java.util.Comparator;
import m.p;
import m.x;

/* JADX INFO: loaded from: classes.dex */
public final class e implements Comparator {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ int f4a = 1;

    @Override // java.util.Comparator
    public final int compare(Object obj, Object obj2) {
        switch (this.f4a) {
            case 0:
                return ((j) obj).f11a - ((j) obj2).f11a;
            default:
                Field field = x.f528a;
                float fM = p.m((View) obj);
                float fM2 = p.m((View) obj2);
                if (fM > fM2) {
                    return -1;
                }
                return fM < fM2 ? 1 : 0;
        }
    }
}
