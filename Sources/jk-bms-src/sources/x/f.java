package x;

import android.view.animation.Animation;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

/* JADX INFO: loaded from: classes.dex */
public final class f implements Animation.AnimationListener {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ int f772a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final /* synthetic */ SwipeRefreshLayout f773b;

    public /* synthetic */ f(SwipeRefreshLayout swipeRefreshLayout, int i2) {
        this.f772a = i2;
        this.f773b = swipeRefreshLayout;
    }

    @Override // android.view.animation.Animation.AnimationListener
    public final void onAnimationEnd(Animation animation) {
        switch (this.f772a) {
            case 0:
                SwipeRefreshLayout swipeRefreshLayout = this.f773b;
                if (!swipeRefreshLayout.f279b) {
                    swipeRefreshLayout.f();
                } else {
                    swipeRefreshLayout.f301x.setAlpha(255);
                    swipeRefreshLayout.f301x.start();
                    swipeRefreshLayout.f289l = swipeRefreshLayout.f295r.getTop();
                }
                break;
            default:
                SwipeRefreshLayout swipeRefreshLayout2 = this.f773b;
                swipeRefreshLayout2.getClass();
                g gVar = new g(swipeRefreshLayout2, 1);
                swipeRefreshLayout2.f302z = gVar;
                gVar.setDuration(150L);
                a aVar = swipeRefreshLayout2.f295r;
                aVar.f737a = null;
                aVar.clearAnimation();
                swipeRefreshLayout2.f295r.startAnimation(swipeRefreshLayout2.f302z);
                break;
        }
    }

    @Override // android.view.animation.Animation.AnimationListener
    public final void onAnimationRepeat(Animation animation) {
        int i2 = this.f772a;
    }

    @Override // android.view.animation.Animation.AnimationListener
    public final void onAnimationStart(Animation animation) {
        int i2 = this.f772a;
    }

    private final void a(Animation animation) {
    }

    private final void b(Animation animation) {
    }

    private final void c(Animation animation) {
    }

    private final void d(Animation animation) {
    }
}
