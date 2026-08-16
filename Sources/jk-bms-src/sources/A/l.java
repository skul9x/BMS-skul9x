package A;

import android.graphics.Rect;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.viewpager.widget.ViewPager;
import com.smartsoft.ble.util.RequestCode;
import java.lang.reflect.Field;
import m.C0001b;
import m.x;

/* JADX INFO: loaded from: classes.dex */
public final class l extends C0001b {

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public final /* synthetic */ int f15d = 1;

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public final /* synthetic */ ViewGroup f16e;

    public l(DrawerLayout drawerLayout) {
        this.f16e = drawerLayout;
        new Rect();
    }

    @Override // m.C0001b
    public boolean a(View view, AccessibilityEvent accessibilityEvent) {
        switch (this.f15d) {
            case RequestCode.LOCATION /* 1 */:
                if (accessibilityEvent.getEventType() != 32) {
                    return this.f497a.dispatchPopulateAccessibilityEvent(view, accessibilityEvent);
                }
                accessibilityEvent.getText();
                DrawerLayout drawerLayout = (DrawerLayout) this.f16e;
                View viewF = drawerLayout.f();
                if (viewF != null) {
                    int iH = drawerLayout.h(viewF);
                    drawerLayout.getClass();
                    Field field = x.f528a;
                    Gravity.getAbsoluteGravity(iH, drawerLayout.getLayoutDirection());
                }
                return true;
            default:
                return super.a(view, accessibilityEvent);
        }
    }

    @Override // m.C0001b
    public final void b(View view, AccessibilityEvent accessibilityEvent) {
        switch (this.f15d) {
            case 0:
                super.b(view, accessibilityEvent);
                accessibilityEvent.setClassName(ViewPager.class.getName());
                ViewPager viewPager = (ViewPager) this.f16e;
                viewPager.getClass();
                accessibilityEvent.setScrollable(false);
                if (accessibilityEvent.getEventType() == 4096) {
                    viewPager.getClass();
                }
                break;
            default:
                super.b(view, accessibilityEvent);
                accessibilityEvent.setClassName(DrawerLayout.class.getName());
                break;
        }
    }

    @Override // m.C0001b
    public final void c(View view, n.j jVar) {
        View.AccessibilityDelegate accessibilityDelegate = this.f497a;
        switch (this.f15d) {
            case 0:
                AccessibilityNodeInfo accessibilityNodeInfo = jVar.f543a;
                accessibilityDelegate.onInitializeAccessibilityNodeInfo(view, accessibilityNodeInfo);
                accessibilityNodeInfo.setClassName(ViewPager.class.getName());
                ViewPager viewPager = (ViewPager) this.f16e;
                viewPager.getClass();
                accessibilityNodeInfo.setScrollable(false);
                viewPager.getClass();
                break;
            default:
                int[] iArr = DrawerLayout.f113A;
                AccessibilityNodeInfo accessibilityNodeInfo2 = jVar.f543a;
                accessibilityDelegate.onInitializeAccessibilityNodeInfo(view, accessibilityNodeInfo2);
                accessibilityNodeInfo2.setClassName(DrawerLayout.class.getName());
                accessibilityNodeInfo2.setFocusable(false);
                accessibilityNodeInfo2.setFocused(false);
                accessibilityNodeInfo2.removeAction((AccessibilityNodeInfo.AccessibilityAction) n.e.f534c.f540a);
                accessibilityNodeInfo2.removeAction((AccessibilityNodeInfo.AccessibilityAction) n.e.f535d.f540a);
                break;
        }
    }

    @Override // m.C0001b
    public boolean d(ViewGroup viewGroup, View view, AccessibilityEvent accessibilityEvent) {
        switch (this.f15d) {
            case RequestCode.LOCATION /* 1 */:
                int[] iArr = DrawerLayout.f113A;
                return this.f497a.onRequestSendAccessibilityEvent(viewGroup, view, accessibilityEvent);
            default:
                return super.d(viewGroup, view, accessibilityEvent);
        }
    }

    @Override // m.C0001b
    public boolean e(View view, int i2, Bundle bundle) {
        switch (this.f15d) {
            case 0:
                if (super.e(view, i2, bundle)) {
                    return true;
                }
                ViewPager viewPager = (ViewPager) this.f16e;
                if (i2 == 4096 || i2 == 8192) {
                    viewPager.getClass();
                }
                return false;
            default:
                return super.e(view, i2, bundle);
        }
    }

    public l(ViewPager viewPager) {
        this.f16e = viewPager;
    }
}
