package androidx.slidingpanelayout.widget;

import android.graphics.Paint;
import android.view.View;
import android.view.ViewParent;
import java.lang.reflect.Field;
import m.x;

/* JADX INFO: loaded from: classes.dex */
public final class b implements Runnable {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final View f266a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final /* synthetic */ SlidingPaneLayout f267b;

    public b(SlidingPaneLayout slidingPaneLayout, View view) {
        this.f267b = slidingPaneLayout;
        this.f266a = view;
    }

    @Override // java.lang.Runnable
    public final void run() {
        View view = this.f266a;
        ViewParent parent = view.getParent();
        SlidingPaneLayout slidingPaneLayout = this.f267b;
        if (parent == slidingPaneLayout) {
            view.setLayerType(0, null);
            slidingPaneLayout.getClass();
            Paint paint = ((d) view.getLayoutParams()).f273d;
            Field field = x.f528a;
            view.setLayerPaint(paint);
        }
        slidingPaneLayout.f262s.remove(this);
    }
}
