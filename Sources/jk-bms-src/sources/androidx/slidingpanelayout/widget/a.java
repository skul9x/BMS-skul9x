package androidx.slidingpanelayout.widget;

import android.graphics.Rect;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import java.lang.reflect.Field;
import m.C0001b;
import m.x;
import n.j;

/* JADX INFO: loaded from: classes.dex */
public final class a extends C0001b {

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public final Rect f264d = new Rect();

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public final /* synthetic */ SlidingPaneLayout f265e;

    public a(SlidingPaneLayout slidingPaneLayout) {
        this.f265e = slidingPaneLayout;
    }

    @Override // m.C0001b
    public final void b(View view, AccessibilityEvent accessibilityEvent) {
        super.b(view, accessibilityEvent);
        accessibilityEvent.setClassName(SlidingPaneLayout.class.getName());
    }

    @Override // m.C0001b
    public final void c(View view, j jVar) {
        AccessibilityNodeInfo accessibilityNodeInfo = jVar.f543a;
        AccessibilityNodeInfo accessibilityNodeInfoObtain = AccessibilityNodeInfo.obtain(accessibilityNodeInfo);
        this.f497a.onInitializeAccessibilityNodeInfo(view, accessibilityNodeInfoObtain);
        Rect rect = this.f264d;
        accessibilityNodeInfoObtain.getBoundsInParent(rect);
        accessibilityNodeInfo.setBoundsInParent(rect);
        accessibilityNodeInfoObtain.getBoundsInScreen(rect);
        accessibilityNodeInfo.setBoundsInScreen(rect);
        accessibilityNodeInfo.setVisibleToUser(accessibilityNodeInfoObtain.isVisibleToUser());
        accessibilityNodeInfo.setPackageName(accessibilityNodeInfoObtain.getPackageName());
        accessibilityNodeInfo.setClassName(accessibilityNodeInfoObtain.getClassName());
        accessibilityNodeInfo.setContentDescription(accessibilityNodeInfoObtain.getContentDescription());
        accessibilityNodeInfo.setEnabled(accessibilityNodeInfoObtain.isEnabled());
        accessibilityNodeInfo.setClickable(accessibilityNodeInfoObtain.isClickable());
        accessibilityNodeInfo.setFocusable(accessibilityNodeInfoObtain.isFocusable());
        accessibilityNodeInfo.setFocused(accessibilityNodeInfoObtain.isFocused());
        accessibilityNodeInfo.setAccessibilityFocused(accessibilityNodeInfoObtain.isAccessibilityFocused());
        accessibilityNodeInfo.setSelected(accessibilityNodeInfoObtain.isSelected());
        accessibilityNodeInfo.setLongClickable(accessibilityNodeInfoObtain.isLongClickable());
        accessibilityNodeInfo.addAction(accessibilityNodeInfoObtain.getActions());
        accessibilityNodeInfo.setMovementGranularities(accessibilityNodeInfoObtain.getMovementGranularities());
        accessibilityNodeInfo.setClassName(SlidingPaneLayout.class.getName());
        accessibilityNodeInfo.setSource(view);
        Field field = x.f528a;
        Object parentForAccessibility = view.getParentForAccessibility();
        if (parentForAccessibility instanceof View) {
            accessibilityNodeInfo.setParent((View) parentForAccessibility);
        }
        SlidingPaneLayout slidingPaneLayout = this.f265e;
        int childCount = slidingPaneLayout.getChildCount();
        for (int i2 = 0; i2 < childCount; i2++) {
            View childAt = slidingPaneLayout.getChildAt(i2);
            if (!slidingPaneLayout.b(childAt) && childAt.getVisibility() == 0) {
                childAt.setImportantForAccessibility(1);
                accessibilityNodeInfo.addChild(childAt);
            }
        }
    }

    @Override // m.C0001b
    public final boolean d(ViewGroup viewGroup, View view, AccessibilityEvent accessibilityEvent) {
        if (this.f265e.b(view)) {
            return false;
        }
        return this.f497a.onRequestSendAccessibilityEvent(viewGroup, view, accessibilityEvent);
    }
}
