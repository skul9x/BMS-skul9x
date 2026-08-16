package m;

import android.view.View;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;

/* JADX INFO: loaded from: classes.dex */
public abstract /* synthetic */ class K {
    public static /* synthetic */ AccessibilityEvent j(int i2) {
        return new AccessibilityEvent(i2);
    }

    public static /* synthetic */ AccessibilityNodeInfo.CollectionInfo l(int i2, int i3, boolean z2) {
        return new AccessibilityNodeInfo.CollectionInfo(i2, i3, z2);
    }

    public static /* synthetic */ AccessibilityNodeInfo m() {
        return new AccessibilityNodeInfo();
    }

    public static /* synthetic */ AccessibilityNodeInfo n(View view) {
        return new AccessibilityNodeInfo(view);
    }
}
