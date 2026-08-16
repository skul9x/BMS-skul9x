package x;

import android.view.animation.Animation;
import android.view.animation.Transformation;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.smartsoft.ble.util.RequestCode;

/* JADX INFO: loaded from: classes.dex */
public final class g extends Animation {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ int f774a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final /* synthetic */ SwipeRefreshLayout f775b;

    public /* synthetic */ g(SwipeRefreshLayout swipeRefreshLayout, int i2) {
        this.f774a = i2;
        this.f775b = swipeRefreshLayout;
    }

    @Override // android.view.animation.Animation
    public final void applyTransformation(float f2, Transformation transformation) {
        switch (this.f774a) {
            case 0:
                this.f775b.setAnimationProgress(f2);
                break;
            case RequestCode.LOCATION /* 1 */:
                this.f775b.setAnimationProgress(1.0f - f2);
                break;
            case 2:
                SwipeRefreshLayout swipeRefreshLayout = this.f775b;
                swipeRefreshLayout.getClass();
                int iAbs = swipeRefreshLayout.f299v - Math.abs(swipeRefreshLayout.f298u);
                int i2 = swipeRefreshLayout.f297t;
                swipeRefreshLayout.setTargetOffsetTopAndBottom((i2 + ((int) ((iAbs - i2) * f2))) - swipeRefreshLayout.f295r.getTop());
                e eVar = swipeRefreshLayout.f301x;
                float f3 = 1.0f - f2;
                d dVar = eVar.f766a;
                if (f3 != dVar.f757p) {
                    dVar.f757p = f3;
                }
                eVar.invalidateSelf();
                break;
            default:
                this.f775b.e(f2);
                break;
        }
    }
}
