package x;

import android.view.animation.Animation;
import android.view.animation.Transformation;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

/* JADX INFO: loaded from: classes.dex */
public final class h extends Animation {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ int f776a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final /* synthetic */ int f777b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public final /* synthetic */ SwipeRefreshLayout f778c;

    public h(SwipeRefreshLayout swipeRefreshLayout, int i2, int i3) {
        this.f778c = swipeRefreshLayout;
        this.f776a = i2;
        this.f777b = i3;
    }

    @Override // android.view.animation.Animation
    public final void applyTransformation(float f2, Transformation transformation) {
        e eVar = this.f778c.f301x;
        int i2 = this.f776a;
        eVar.setAlpha((int) (((this.f777b - i2) * f2) + i2));
    }
}
