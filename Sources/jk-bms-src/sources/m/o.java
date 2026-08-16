package m;

import android.os.Build;
import android.view.View;
import android.view.WindowInsets;
import java.lang.reflect.Field;

/* JADX INFO: loaded from: classes.dex */
public final class o implements View.OnApplyWindowInsetsListener {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public N f521a = null;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final /* synthetic */ View f522b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public final /* synthetic */ InterfaceC0009j f523c;

    public o(View view, InterfaceC0009j interfaceC0009j) {
        this.f522b = view;
        this.f523c = interfaceC0009j;
    }

    @Override // android.view.View.OnApplyWindowInsetsListener
    public WindowInsets onApplyWindowInsets(View view, WindowInsets windowInsets) {
        N nC = N.c(windowInsets, view);
        int i2 = Build.VERSION.SDK_INT;
        InterfaceC0009j interfaceC0009j = this.f523c;
        if (i2 < 30) {
            p.a(windowInsets, this.f522b);
            if (nC.equals(this.f521a)) {
                return interfaceC0009j.a(view, nC).b();
            }
        }
        this.f521a = nC;
        N nA = interfaceC0009j.a(view, nC);
        if (i2 >= 30) {
            return nA.b();
        }
        Field field = x.f528a;
        AbstractC0013n.c(view);
        return nA.b();
    }
}
