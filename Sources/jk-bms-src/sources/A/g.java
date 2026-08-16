package A;

import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.viewpager.widget.ViewPager;
import com.smartsoft.ble.util.RequestCode;

/* JADX INFO: loaded from: classes.dex */
public final class g implements Runnable {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ int f6a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final /* synthetic */ Object f7b;

    public /* synthetic */ g(Object obj, int i2) {
        this.f6a = i2;
        this.f7b = obj;
    }

    @Override // java.lang.Runnable
    public final void run() {
        View viewD;
        int width;
        switch (this.f6a) {
            case 0:
                ((ViewPager) this.f7b).setScrollState(0);
                break;
            case RequestCode.LOCATION /* 1 */:
                ((androidx.fragment.app.l) this.f7b).f();
                break;
            case 2:
                ((q.a) this.f7b).r(0);
                break;
            default:
                r.d dVar = (r.d) this.f7b;
                int i2 = dVar.f676f.f663o;
                int i3 = dVar.f675e;
                boolean z2 = i3 == 3;
                DrawerLayout drawerLayout = dVar.f678h;
                if (z2) {
                    viewD = drawerLayout.d(3);
                    width = (viewD != null ? -viewD.getWidth() : 0) + i2;
                } else {
                    viewD = drawerLayout.d(5);
                    width = drawerLayout.getWidth() - i2;
                }
                if (viewD != null) {
                    if (((z2 && viewD.getLeft() < width) || (!z2 && viewD.getLeft() > width)) && drawerLayout.g(viewD) == 0) {
                        r.c cVar = (r.c) viewD.getLayoutParams();
                        dVar.f676f.u(viewD, width, viewD.getTop());
                        cVar.f673c = true;
                        drawerLayout.invalidate();
                        View viewD2 = drawerLayout.d(i3 == 3 ? 5 : 3);
                        if (viewD2 != null) {
                            drawerLayout.b(viewD2);
                        }
                        if (!drawerLayout.f131q) {
                            long jUptimeMillis = SystemClock.uptimeMillis();
                            MotionEvent motionEventObtain = MotionEvent.obtain(jUptimeMillis, jUptimeMillis, 3, 0.0f, 0.0f, 0);
                            int childCount = drawerLayout.getChildCount();
                            for (int i4 = 0; i4 < childCount; i4++) {
                                drawerLayout.getChildAt(i4).dispatchTouchEvent(motionEventObtain);
                            }
                            motionEventObtain.recycle();
                            drawerLayout.f131q = true;
                        }
                        break;
                    }
                }
                break;
        }
    }
}
