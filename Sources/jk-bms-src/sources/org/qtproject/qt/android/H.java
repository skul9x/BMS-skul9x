package org.qtproject.qt.android;

import android.view.View;
import android.view.ViewGroup;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class H implements View.OnLayoutChangeListener {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ int f551a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final /* synthetic */ ViewGroup f552b;

    public /* synthetic */ H(ViewGroup viewGroup, int i2) {
        this.f551a = i2;
        this.f552b = viewGroup;
    }

    @Override // android.view.View.OnLayoutChangeListener
    public final void onLayoutChange(View view, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9) {
        switch (this.f551a) {
            case 0:
                ((QtView) this.f552b).lambda$new$0(view, i2, i3, i4, i5, i6, i7, i8, i9);
                break;
            default:
                ((QtWindow) this.f552b).lambda$registerSafeAreaMarginsListener$5(view, i2, i3, i4, i5, i6, i7, i8, i9);
                break;
        }
    }
}
