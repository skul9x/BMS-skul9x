package org.qtproject.qt.android;

import android.graphics.Rect;
import android.os.Build;
import android.os.Bundle;
import android.system.Os;
import android.text.TextUtils;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityManager;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityNodeProvider;
import java.util.Objects;

/* JADX INFO: loaded from: classes.dex */
class QtAccessibilityDelegate extends View.AccessibilityDelegate {
    static final int INVALID_ID = 333;
    private static final String TAG = "Qt A11Y";
    private QtLayout m_layout;
    private AccessibilityManager m_manager;
    private View m_view = null;
    private int m_focusedVirtualViewId = INVALID_ID;
    private int m_hoveredVirtualViewId = INVALID_ID;
    private final int[] m_globalOffset = new int[2];
    private int m_oldOffsetX = 0;
    private int m_oldOffsetY = 0;
    private final AccessibilityNodeProvider m_nodeProvider = new AccessibilityNodeProvider() { // from class: org.qtproject.qt.android.QtAccessibilityDelegate.1
        @Override // android.view.accessibility.AccessibilityNodeProvider
        public AccessibilityNodeInfo createAccessibilityNodeInfo(int i2) {
            return (i2 == -1 || QtAccessibilityDelegate.this.m_layout.getChildCount() == 0) ? QtAccessibilityDelegate.this.getNodeForView() : QtAccessibilityDelegate.this.getNodeForVirtualViewId(i2);
        }

        @Override // android.view.accessibility.AccessibilityNodeProvider
        public boolean performAction(int i2, int i3, Bundle bundle) {
            boolean z2 = false;
            if (QtAccessibilityDelegate.this.m_view == null) {
                return false;
            }
            if (i3 == 128) {
                if (QtAccessibilityDelegate.this.m_focusedVirtualViewId == i2) {
                    QtAccessibilityDelegate.this.m_focusedVirtualViewId = QtAccessibilityDelegate.INVALID_ID;
                }
                QtAccessibilityDelegate.this.m_view.invalidate();
                QtAccessibilityDelegate.this.sendEventForVirtualViewId(i2, 65536);
                z2 = true;
            } else if (i2 == -1) {
                return QtAccessibilityDelegate.this.m_view.performAccessibilityAction(i3, bundle);
            }
            return QtAccessibilityDelegate.this.performActionForVirtualViewId(i2, i3) | z2;
        }
    };

    public class AccessibilityManagerListener implements AccessibilityManager.AccessibilityStateChangeListener {
        private AccessibilityManagerListener() {
        }

        @Override // android.view.accessibility.AccessibilityManager.AccessibilityStateChangeListener
        public void onAccessibilityStateChanged(boolean z2) {
            if (QtAccessibilityDelegate.this.m_layout == null) {
                return;
            }
            String str = Os.getenv("QT_ANDROID_DISABLE_ACCESSIBILITY");
            if (str == null || !(str.equalsIgnoreCase("true") || str.equals("1"))) {
                if (!z2) {
                    if (QtAccessibilityDelegate.this.m_view != null) {
                        QtAccessibilityDelegate.this.m_layout.removeView(QtAccessibilityDelegate.this.m_view);
                        QtAccessibilityDelegate.this.m_view = null;
                    }
                    QtNativeAccessibility.setActive(z2);
                    return;
                }
                try {
                    View view = QtAccessibilityDelegate.this.m_view;
                    if (view == null) {
                        view = new View(QtAccessibilityDelegate.this.m_layout.getContext());
                        view.setId(-1);
                    }
                    view.setAccessibilityDelegate(QtAccessibilityDelegate.this);
                    if (QtAccessibilityDelegate.this.m_view == null) {
                        QtAccessibilityDelegate.this.m_layout.addView(view, QtAccessibilityDelegate.this.m_layout.getChildCount(), new ViewGroup.LayoutParams(-1, -1));
                    }
                    QtAccessibilityDelegate.this.m_view = view;
                    QtAccessibilityDelegate.this.m_view.setOnHoverListener(new HoverEventListener());
                } catch (Exception e2) {
                    e2.toString();
                }
                QtNativeAccessibility.setActive(z2);
            }
        }
    }

    public class HoverEventListener implements View.OnHoverListener {
        private HoverEventListener() {
        }

        @Override // android.view.View.OnHoverListener
        public boolean onHover(View view, MotionEvent motionEvent) {
            return QtAccessibilityDelegate.this.dispatchHoverEvent(motionEvent);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean dispatchHoverEvent(MotionEvent motionEvent) {
        AccessibilityManager accessibilityManager = this.m_manager;
        if (accessibilityManager == null || !accessibilityManager.isTouchExplorationEnabled()) {
            return false;
        }
        int iHitTest = QtNativeAccessibility.hitTest(motionEvent.getX(), motionEvent.getY());
        if (iHitTest == INVALID_ID) {
            iHitTest = -1;
        }
        int action = motionEvent.getAction();
        if (action != 7 && action != 9 && action != 10) {
            return true;
        }
        setHoveredVirtualViewId(iHitTest);
        return true;
    }

    private void dumpNodes(int i2) {
        QtNativeAccessibility.parentId(i2);
        QtNativeAccessibility.descriptionForAccessibleObject(i2);
        Objects.toString(QtNativeAccessibility.screenRect(i2));
        Objects.toString(getNodeForVirtualViewId(i2));
        for (int i3 : QtNativeAccessibility.childIdListForAccessibleObject(i2)) {
            dumpNodes(i3);
        }
    }

    private void getBoundsInParent(AccessibilityNodeInfo accessibilityNodeInfo, Rect rect) {
        accessibilityNodeInfo.getBoundsInParent(rect);
    }

    private AccessibilityEvent getEventForVirtualViewId(int i2, int i3) {
        QtLayout qtLayout;
        AccessibilityManager accessibilityManager = this.m_manager;
        boolean z2 = accessibilityManager != null && accessibilityManager.isEnabled();
        if (this.m_view == null || !z2 || i2 == INVALID_ID || (qtLayout = this.m_layout) == null || qtLayout.getChildCount() == 0) {
            return null;
        }
        AccessibilityEvent accessibilityEventObtainAccessibilityEvent = obtainAccessibilityEvent(i3);
        accessibilityEventObtainAccessibilityEvent.setEnabled(true);
        accessibilityEventObtainAccessibilityEvent.setClassName(getNodeForVirtualViewId(i2).getClassName());
        accessibilityEventObtainAccessibilityEvent.setContentDescription(QtNativeAccessibility.descriptionForAccessibleObject(i2));
        if (accessibilityEventObtainAccessibilityEvent.getText().isEmpty()) {
            TextUtils.isEmpty(accessibilityEventObtainAccessibilityEvent.getContentDescription());
        }
        accessibilityEventObtainAccessibilityEvent.setPackageName(this.m_view.getContext().getPackageName());
        accessibilityEventObtainAccessibilityEvent.setSource(this.m_view, i2);
        return accessibilityEventObtainAccessibilityEvent;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public AccessibilityNodeInfo getNodeForView() {
        View view = this.m_view;
        if (view == null || this.m_layout == null) {
            return obtainAccessibilityNodeInfo();
        }
        AccessibilityNodeInfo accessibilityNodeInfoObtainAccessibilityNodeInfo = obtainAccessibilityNodeInfo(view);
        AccessibilityNodeInfo accessibilityNodeInfoObtainAccessibilityNodeInfo2 = obtainAccessibilityNodeInfo(this.m_view);
        this.m_view.onInitializeAccessibilityNodeInfo(accessibilityNodeInfoObtainAccessibilityNodeInfo2);
        this.m_view.getLocationOnScreen(this.m_globalOffset);
        int[] iArr = this.m_globalOffset;
        int i2 = iArr[0];
        int i3 = iArr[1];
        Rect rect = new Rect();
        getBoundsInParent(accessibilityNodeInfoObtainAccessibilityNodeInfo2, rect);
        setBoundsInParent(accessibilityNodeInfoObtainAccessibilityNodeInfo, rect);
        Rect rect2 = new Rect();
        accessibilityNodeInfoObtainAccessibilityNodeInfo2.getBoundsInScreen(rect2);
        rect2.offset(i2, i3);
        accessibilityNodeInfoObtainAccessibilityNodeInfo.setBoundsInScreen(rect2);
        Object parent = this.m_view.getParent();
        if (parent instanceof View) {
            accessibilityNodeInfoObtainAccessibilityNodeInfo.setParent((View) parent);
        }
        accessibilityNodeInfoObtainAccessibilityNodeInfo.setVisibleToUser(accessibilityNodeInfoObtainAccessibilityNodeInfo2.isVisibleToUser());
        accessibilityNodeInfoObtainAccessibilityNodeInfo.setPackageName(accessibilityNodeInfoObtainAccessibilityNodeInfo2.getPackageName());
        accessibilityNodeInfoObtainAccessibilityNodeInfo.setClassName(accessibilityNodeInfoObtainAccessibilityNodeInfo2.getClassName());
        if (this.m_layout.getChildCount() != 0) {
            for (int i4 : QtNativeAccessibility.childIdListForAccessibleObject(-1)) {
                accessibilityNodeInfoObtainAccessibilityNodeInfo.addChild(this.m_view, i4);
            }
        }
        if (this.m_oldOffsetX != i2 || this.m_oldOffsetY != i3) {
            this.m_oldOffsetX = i2;
            this.m_oldOffsetY = i3;
            int i5 = this.m_focusedVirtualViewId;
            if (i5 != INVALID_ID) {
                this.m_nodeProvider.performAction(i5, 128, new Bundle());
                this.m_nodeProvider.performAction(this.m_focusedVirtualViewId, 64, new Bundle());
            }
        }
        return accessibilityNodeInfoObtainAccessibilityNodeInfo;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public AccessibilityNodeInfo getNodeForVirtualViewId(int i2) {
        if (this.m_view == null || this.m_layout == null) {
            return obtainAccessibilityNodeInfo();
        }
        AccessibilityNodeInfo accessibilityNodeInfoObtainAccessibilityNodeInfo = obtainAccessibilityNodeInfo();
        accessibilityNodeInfoObtainAccessibilityNodeInfo.setPackageName(this.m_view.getContext().getPackageName());
        if (this.m_layout.getChildCount() != 0 && QtNativeAccessibility.populateNode(i2, accessibilityNodeInfoObtainAccessibilityNodeInfo)) {
            accessibilityNodeInfoObtainAccessibilityNodeInfo.setSource(this.m_view, i2);
            if (TextUtils.isEmpty(accessibilityNodeInfoObtainAccessibilityNodeInfo.getText())) {
                TextUtils.isEmpty(accessibilityNodeInfoObtainAccessibilityNodeInfo.getContentDescription());
            }
            int iParentId = QtNativeAccessibility.parentId(i2);
            accessibilityNodeInfoObtainAccessibilityNodeInfo.setParent(this.m_view, iParentId);
            Rect rectScreenRect = QtNativeAccessibility.screenRect(i2);
            int[] iArr = this.m_globalOffset;
            rectScreenRect.offset(iArr[0], iArr[1]);
            accessibilityNodeInfoObtainAccessibilityNodeInfo.setBoundsInScreen(rectScreenRect);
            Rect rectScreenRect2 = QtNativeAccessibility.screenRect(iParentId);
            rectScreenRect.offset(-rectScreenRect2.left, -rectScreenRect2.top);
            setBoundsInParent(accessibilityNodeInfoObtainAccessibilityNodeInfo, rectScreenRect);
            if (this.m_focusedVirtualViewId == i2) {
                accessibilityNodeInfoObtainAccessibilityNodeInfo.setAccessibilityFocused(true);
                accessibilityNodeInfoObtainAccessibilityNodeInfo.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_CLEAR_ACCESSIBILITY_FOCUS);
            } else {
                accessibilityNodeInfoObtainAccessibilityNodeInfo.setAccessibilityFocused(false);
                accessibilityNodeInfoObtainAccessibilityNodeInfo.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_ACCESSIBILITY_FOCUS);
            }
            int[] iArrChildIdListForAccessibleObject = QtNativeAccessibility.childIdListForAccessibleObject(i2);
            for (int i3 : iArrChildIdListForAccessibleObject) {
                accessibilityNodeInfoObtainAccessibilityNodeInfo.addChild(this.m_view, i3);
            }
            if (accessibilityNodeInfoObtainAccessibilityNodeInfo.isScrollable()) {
                setCollectionInfo(accessibilityNodeInfoObtainAccessibilityNodeInfo, iArrChildIdListForAccessibleObject.length, 1, false);
            }
        }
        return accessibilityNodeInfoObtainAccessibilityNodeInfo;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$notifyAnnouncementEvent$6(int i2, String str) {
        if (this.m_view == null || i2 == INVALID_ID || !this.m_manager.isEnabled()) {
            return;
        }
        AccessibilityEvent accessibilityEventObtainAccessibilityEvent = obtainAccessibilityEvent(16384);
        accessibilityEventObtainAccessibilityEvent.getText().add(str);
        accessibilityEventObtainAccessibilityEvent.setClassName(getNodeForVirtualViewId(i2).getClassName());
        accessibilityEventObtainAccessibilityEvent.setPackageName(this.m_view.getContext().getPackageName());
        sendAccessibilityEvent(accessibilityEventObtainAccessibilityEvent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$notifyLocationChange$1(int i2) {
        int i3 = this.m_focusedVirtualViewId;
        if (i3 == i2) {
            lambda$notifyObjectShow$3(i3);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$notifyObjectFocus$4(int i2) {
        View view = this.m_view;
        if (view == null) {
            return;
        }
        this.m_focusedVirtualViewId = i2;
        view.invalidate();
        sendEventForVirtualViewId(i2, 32768);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$notifyObjectHide$2(int i2, int i3) {
        View view = this.m_view;
        if (view != null && this.m_focusedVirtualViewId == i2) {
            this.m_focusedVirtualViewId = INVALID_ID;
            view.invalidate();
            sendEventForVirtualViewId(i2, 65536);
        }
        lambda$notifyObjectShow$3(i3);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$notifyScrolledEvent$0(int i2) {
        sendEventForVirtualViewId(i2, 4096);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$notifyValueChanged$5(int i2, String str) {
        ViewGroup viewGroup;
        if (this.m_view == null || i2 == INVALID_ID || !this.m_manager.isEnabled() || (viewGroup = (ViewGroup) this.m_view.getParent()) == null) {
            return;
        }
        AccessibilityEvent accessibilityEventObtainAccessibilityEvent = obtainAccessibilityEvent(16384);
        accessibilityEventObtainAccessibilityEvent.setEnabled(true);
        accessibilityEventObtainAccessibilityEvent.setClassName(getNodeForVirtualViewId(i2).getClassName());
        accessibilityEventObtainAccessibilityEvent.setContentDescription(str);
        if (accessibilityEventObtainAccessibilityEvent.getText().isEmpty() && TextUtils.isEmpty(accessibilityEventObtainAccessibilityEvent.getContentDescription())) {
            Objects.toString(accessibilityEventObtainAccessibilityEvent.getClassName());
            return;
        }
        accessibilityEventObtainAccessibilityEvent.setPackageName(this.m_view.getContext().getPackageName());
        accessibilityEventObtainAccessibilityEvent.setSource(this.m_view, i2);
        if (viewGroup.requestSendAccessibilityEvent(this.m_view, accessibilityEventObtainAccessibilityEvent)) {
            return;
        }
        Objects.toString(accessibilityEventObtainAccessibilityEvent.getClassName());
    }

    private AccessibilityEvent obtainAccessibilityEvent(int i2) {
        return Build.VERSION.SDK_INT >= 30 ? m.K.j(i2) : AccessibilityEvent.obtain(i2);
    }

    private AccessibilityNodeInfo obtainAccessibilityNodeInfo() {
        return Build.VERSION.SDK_INT >= 30 ? m.K.m() : AccessibilityNodeInfo.obtain();
    }

    private void setBoundsInParent(AccessibilityNodeInfo accessibilityNodeInfo, Rect rect) {
        accessibilityNodeInfo.setBoundsInParent(rect);
    }

    private void setCollectionInfo(AccessibilityNodeInfo accessibilityNodeInfo, int i2, int i3, boolean z2) {
        if (Build.VERSION.SDK_INT >= 30) {
            accessibilityNodeInfo.setCollectionInfo(m.K.l(i2, i3, z2));
        } else {
            accessibilityNodeInfo.setCollectionInfo(AccessibilityNodeInfo.CollectionInfo.obtain(i2, i3, z2));
        }
    }

    private void setHoveredVirtualViewId(int i2) {
        int i3 = this.m_hoveredVirtualViewId;
        if (i3 == i2) {
            return;
        }
        this.m_hoveredVirtualViewId = i2;
        sendEventForVirtualViewId(i2, 128);
        sendEventForVirtualViewId(i3, 256);
    }

    @Override // android.view.View.AccessibilityDelegate
    public AccessibilityNodeProvider getAccessibilityNodeProvider(View view) {
        return this.m_nodeProvider;
    }

    public void initLayoutAccessibility(QtLayout qtLayout) {
        if (qtLayout == null) {
            return;
        }
        this.m_layout = qtLayout;
        AccessibilityManager accessibilityManager = (AccessibilityManager) qtLayout.getContext().getSystemService(AccessibilityManager.class);
        this.m_manager = accessibilityManager;
        if (accessibilityManager != null) {
            AccessibilityManagerListener accessibilityManagerListener = new AccessibilityManagerListener();
            this.m_manager.addAccessibilityStateChangeListener(accessibilityManagerListener);
            if (this.m_manager.isEnabled()) {
                accessibilityManagerListener.onAccessibilityStateChanged(true);
            }
        }
    }

    /* JADX INFO: renamed from: invalidateVirtualViewId, reason: merged with bridge method [inline-methods] */
    public void lambda$notifyObjectShow$3(int i2) {
        AccessibilityEvent eventForVirtualViewId = getEventForVirtualViewId(i2, 2048);
        if (eventForVirtualViewId == null) {
            return;
        }
        eventForVirtualViewId.setContentChangeTypes(1);
        sendAccessibilityEvent(eventForVirtualViewId);
    }

    public void notifyAnnouncementEvent(int i2, String str) {
        QtNative.runAction(new RunnableC0016c(this, i2, str, 1));
    }

    public void notifyDescriptionOrNameChanged(int i2, String str) {
        if (i2 == this.m_focusedVirtualViewId) {
            notifyValueChanged(i2, str);
        }
    }

    public void notifyLocationChange(int i2) {
        QtNative.runAction(new RunnableC0015b(this, i2, 0));
    }

    public void notifyObjectFocus(int i2) {
        QtNative.runAction(new RunnableC0015b(this, i2, 3));
    }

    public void notifyObjectHide(final int i2, final int i3) {
        QtNative.runAction(new Runnable() { // from class: org.qtproject.qt.android.d
            @Override // java.lang.Runnable
            public final void run() {
                this.f581a.lambda$notifyObjectHide$2(i2, i3);
            }
        });
    }

    public void notifyObjectShow(int i2) {
        QtNative.runAction(new RunnableC0015b(this, i2, 1));
    }

    public void notifyScrolledEvent(int i2) {
        QtNative.runAction(new RunnableC0015b(this, i2, 2));
    }

    public void notifyValueChanged(int i2, String str) {
        if (this.m_manager == null) {
            return;
        }
        QtNative.runAction(new RunnableC0016c(this, i2, str, 0));
    }

    public boolean performActionForVirtualViewId(int i2, int i3) {
        boolean zClickAction;
        if (i3 != 16) {
            if (i3 != 64) {
                if (i3 == 4096) {
                    return QtNativeAccessibility.scrollForward(i2);
                }
                if (i3 == 8192) {
                    return QtNativeAccessibility.scrollBackward(i2);
                }
            } else if (this.m_focusedVirtualViewId != i2) {
                zClickAction = QtNativeAccessibility.focusAction(i2);
                if (!zClickAction) {
                    notifyObjectFocus(i2);
                    return true;
                }
            }
            return false;
        }
        zClickAction = QtNativeAccessibility.clickAction(i2);
        if (zClickAction) {
            sendEventForVirtualViewId(i2, 1);
        }
        return zClickAction;
    }

    public void sendAccessibilityEvent(AccessibilityEvent accessibilityEvent) {
        ViewGroup viewGroup;
        View view = this.m_view;
        if (view == null || accessibilityEvent == null || (viewGroup = (ViewGroup) view.getParent()) == null) {
            return;
        }
        viewGroup.requestSendAccessibilityEvent(this.m_view, accessibilityEvent);
    }

    public void sendEventForVirtualViewId(int i2, int i3) {
        sendAccessibilityEvent(getEventForVirtualViewId(i2, i3));
    }

    private AccessibilityNodeInfo obtainAccessibilityNodeInfo(View view) {
        if (Build.VERSION.SDK_INT >= 30) {
            return m.K.n(view);
        }
        return AccessibilityNodeInfo.obtain(view);
    }
}
