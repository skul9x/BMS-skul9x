package org.qtproject.qt.android;

import android.view.View;
import android.view.WindowInsets;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class z implements View.OnApplyWindowInsetsListener {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ int f646a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final /* synthetic */ Object f647b;

    public /* synthetic */ z(Object obj, int i2) {
        this.f646a = i2;
        this.f647b = obj;
    }

    @Override // android.view.View.OnApplyWindowInsetsListener
    public final WindowInsets onApplyWindowInsets(View view, WindowInsets windowInsets) {
        switch (this.f646a) {
            case 0:
                return ((QtInputDelegate) this.f647b).lambda$initInputMethodManager$0(view, windowInsets);
            default:
                return ((QtWindow) this.f647b).lambda$registerSafeAreaMarginsListener$2(view, windowInsets);
        }
    }
}
