package org.qtproject.qt.android;

import android.R;
import android.annotation.SuppressLint;
import android.app.ActionBar;
import android.app.Activity;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Insets;
import android.os.Build;
import android.view.DisplayCutout;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.Surface;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import java.util.HashMap;

/* JADX INFO: Access modifiers changed from: package-private */
/* JADX INFO: loaded from: classes.dex */
@SuppressLint({"ViewConstructor"})
public class QtWindow extends QtLayout implements QtSurfaceInterface {
    private int m_actionBarHeight;
    private final HashMap<Integer, QtWindow> m_childWindows;
    private final QtEditText m_editText;
    private boolean m_firstSafeMarginsDelivered;
    private GestureDetector m_gestureDetector;
    private final QtInputConnection.QtInputConnectionListener m_inputConnectionListener;
    private View m_nativeView;
    private QtWindow m_parentWindow;
    private View m_surfaceContainer;

    /* JADX INFO: renamed from: org.qtproject.qt.android.QtWindow$3, reason: invalid class name */
    public class AnonymousClass3 implements ViewTreeObserver.OnPreDrawListener {
        public AnonymousClass3() {
        }

        /* JADX INFO: Access modifiers changed from: private */
        public /* synthetic */ void lambda$onPreDraw$0(WindowInsets windowInsets) {
            QtWindow qtWindow = QtWindow.this;
            qtWindow.reportSafeAreaMargins(windowInsets, qtWindow.getId());
        }

        @Override // android.view.ViewTreeObserver.OnPreDrawListener
        public boolean onPreDraw() {
            WindowInsets rootWindowInsets;
            if (!QtWindow.this.isAttachedToWindow() || (rootWindowInsets = QtWindow.this.getRootWindowInsets()) == null) {
                QtWindow.this.requestApplyInsets();
                return true;
            }
            QtWindow.this.getViewTreeObserver().removeOnPreDrawListener(this);
            QtWindow.this.getRootView().post(new RunnableC0025l(this, rootWindowInsets, 10));
            QtWindow.this.m_firstSafeMarginsDelivered = true;
            return true;
        }
    }

    public QtWindow(Context context, boolean z2, QtWindow qtWindow, QtInputConnection.QtInputConnectionListener qtInputConnectionListener) {
        super(context);
        this.m_childWindows = new HashMap<>();
        this.m_firstSafeMarginsDelivered = false;
        this.m_actionBarHeight = -1;
        setId(View.generateViewId());
        this.m_inputConnectionListener = qtInputConnectionListener;
        setParent(qtWindow);
        setFocusableInTouchMode(true);
        setDefaultFocusHighlightEnabled(false);
        setImportantForAccessibility(2);
        setVisible(false);
        if (z2 || !(context instanceof Activity)) {
            this.m_editText = null;
        } else {
            QtEditText qtEditText = new QtEditText(context, qtInputConnectionListener);
            this.m_editText = qtEditText;
            qtEditText.setImportantForAccessibility(2);
            QtNative.runAction(new RunnableC0025l(this, (Object) new QtLayout.LayoutParams(-2, -2), 7));
        }
        QtNative.runAction(new RunnableC0025l(this, (Object) context, 8));
        registerSafeAreaMarginsListener();
    }

    private int actionBarHeight() {
        if (this.m_actionBarHeight == -1) {
            TypedArray typedArrayObtainStyledAttributes = getContext().getTheme().obtainStyledAttributes(new int[]{R.attr.actionBarSize});
            try {
                this.m_actionBarHeight = typedArrayObtainStyledAttributes.getDimensionPixelSize(0, 0);
            } finally {
                typedArrayObtainStyledAttributes.recycle();
            }
        }
        return this.m_actionBarHeight;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$addChildWindow$10(QtWindow qtWindow) {
        this.m_childWindows.put(Integer.valueOf(qtWindow.getId()), qtWindow);
        addView(qtWindow, getChildCount());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$bringChildToBack$14(int i2) {
        QtWindow qtWindow = this.m_childWindows.get(Integer.valueOf(i2));
        if (qtWindow != null) {
            moveChild(qtWindow, 0);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$bringChildToFront$13(int i2) {
        QtWindow qtWindow = this.m_childWindows.get(Integer.valueOf(i2));
        if (qtWindow == null || getChildCount() <= 0) {
            return;
        }
        moveChild(qtWindow, getChildCount() - 1);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$createSurface$7(int i2, boolean z2, int i3, boolean z3) {
        View view = this.m_surfaceContainer;
        if (view != null) {
            removeView(view);
        }
        if (i2 == 0) {
            this.m_surfaceContainer = new QtSurface(getContext(), this, z2, i3);
        } else {
            this.m_surfaceContainer = new QtTextureView(getContext(), this, z3);
        }
        this.m_surfaceContainer.setLayoutParams(new QtLayout.LayoutParams(-1, -1));
        addView(this.m_surfaceContainer, 0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$destroySurface$8() {
        View view = this.m_surfaceContainer;
        if (view != null) {
            removeView(view);
            this.m_surfaceContainer = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$new$0(QtLayout.LayoutParams layoutParams) {
        addView(this.m_editText, layoutParams);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$new$1(Context context) {
        GestureDetector gestureDetector = new GestureDetector(context, new GestureDetector.SimpleOnGestureListener() { // from class: org.qtproject.qt.android.QtWindow.1
            @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnGestureListener
            public void onLongPress(MotionEvent motionEvent) {
                QtInputDelegate.longPress(QtWindow.this.getId(), (int) motionEvent.getX(), (int) motionEvent.getY());
            }
        });
        this.m_gestureDetector = gestureDetector;
        gestureDetector.setIsLongpressEnabled(true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ WindowInsets lambda$registerSafeAreaMarginsListener$2(View view, WindowInsets windowInsets) {
        WindowInsets windowInsetsOnApplyWindowInsets = view.onApplyWindowInsets(windowInsets);
        reportSafeAreaMargins(windowInsetsOnApplyWindowInsets, getId());
        return windowInsetsOnApplyWindowInsets;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$registerSafeAreaMarginsListener$3(WindowInsets windowInsets) {
        reportSafeAreaMargins(windowInsets, getId());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$registerSafeAreaMarginsListener$4(WindowInsets windowInsets) {
        reportSafeAreaMargins(windowInsets, getId());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$registerSafeAreaMarginsListener$5(View view, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9) {
        WindowInsets rootWindowInsets = getRootWindowInsets();
        if (rootWindowInsets != null) {
            getRootView().post(new M(this, rootWindowInsets, 0));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$removeChildWindow$11(int i2) {
        if (this.m_childWindows.containsKey(Integer.valueOf(i2))) {
            removeView(this.m_childWindows.remove(Integer.valueOf(i2)));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$removeNativeView$15() {
        View view = this.m_nativeView;
        if (view != null) {
            removeView(view);
            this.m_nativeView = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$setGeometry$9(int i2, int i3, int i4, int i5) {
        if (getContext() instanceof QtActivityBase) {
            setLayoutParams(new QtLayout.LayoutParams(i2, i3, i4, i5));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$setNativeView$12(View view) {
        View view2 = this.m_nativeView;
        if (view2 != null) {
            removeView(view2);
        }
        this.m_nativeView = view;
        view.setLayoutParams(new QtLayout.LayoutParams(-1, -1));
        addView(this.m_nativeView);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$setVisible$6(boolean z2) {
        setVisibility(z2 ? 0 : 4);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void reportSafeAreaMargins(WindowInsets windowInsets, int i2) {
        View rootView = getRootView();
        int[] iArr = new int[2];
        rootView.getLocationOnScreen(iArr);
        int i3 = iArr[0];
        int i4 = iArr[1];
        int[] iArr2 = new int[2];
        getLocationOnScreen(iArr2);
        int i5 = iArr2[0];
        int i6 = iArr2[1];
        int width = (rootView.getWidth() + i3) - (getWidth() + i5);
        int height = (rootView.getHeight() + i4) - (getHeight() + i6);
        Insets safeInsets = getSafeInsets(rootView, windowInsets);
        safeAreaMarginsChanged(Insets.of(Math.max(0, Math.min(safeInsets.left, safeInsets.left - (i5 - i3))), Math.max(0, Math.min(safeInsets.top, safeInsets.top - (i6 - i4))), Math.max(0, Math.min(safeInsets.right, safeInsets.right - width)), Math.max(0, Math.min(safeInsets.bottom, safeInsets.bottom - height))), i2);
    }

    private static native void safeAreaMarginsChanged(Insets insets, int i2);

    private static native void setSurface(int i2, Surface surface);

    public static native void updateWindows();

    public static native void windowFocusChanged(boolean z2, int i2);

    public void addChildWindow(QtWindow qtWindow) {
        QtNative.runAction(new RunnableC0025l(this, (Object) qtWindow, 9));
    }

    @UsedFromNativeCode
    public void bringChildToBack(int i2) {
        QtNative.runAction(new I(this, i2, 0));
    }

    @UsedFromNativeCode
    public void bringChildToFront(int i2) {
        QtNative.runAction(new I(this, i2, 2));
    }

    @UsedFromNativeCode
    public void createSurface(final boolean z2, final int i2, final boolean z3, final int i3) {
        QtNative.runAction(new Runnable() { // from class: org.qtproject.qt.android.L
            @Override // java.lang.Runnable
            public final void run() {
                this.f561a.lambda$createSurface$7(i3, z2, i2, z3);
            }
        });
    }

    @UsedFromNativeCode
    public void destroySurface() {
        QtNative.runAction(new K(this, 0), false);
    }

    public Insets getSafeInsets(View view, WindowInsets windowInsets) {
        int iActionBarHeight;
        if (Build.VERSION.SDK_INT >= 30) {
            return windowInsets.getInsets(WindowInsets.Type.displayCutout() | WindowInsets.Type.systemBars());
        }
        int systemWindowInsetLeft = windowInsets.getSystemWindowInsetLeft();
        int systemWindowInsetTop = windowInsets.getSystemWindowInsetTop();
        int systemWindowInsetRight = windowInsets.getSystemWindowInsetRight();
        int systemWindowInsetBottom = windowInsets.getSystemWindowInsetBottom();
        DisplayCutout displayCutout = windowInsets.getDisplayCutout();
        if (displayCutout != null) {
            systemWindowInsetLeft = Math.max(systemWindowInsetLeft, displayCutout.getSafeInsetLeft());
            systemWindowInsetTop = Math.max(systemWindowInsetTop, displayCutout.getSafeInsetTop());
            systemWindowInsetRight = Math.max(systemWindowInsetRight, displayCutout.getSafeInsetRight());
            systemWindowInsetBottom = Math.max(systemWindowInsetBottom, displayCutout.getSafeInsetBottom());
        }
        ActionBar actionBar = ((Activity) getContext()).getActionBar();
        if ((actionBar == null || !actionBar.isShowing()) && (iActionBarHeight = systemWindowInsetTop - actionBarHeight()) > 0) {
            systemWindowInsetTop = iActionBarHeight;
        }
        return Insets.of(systemWindowInsetLeft, systemWindowInsetTop, systemWindowInsetRight, systemWindowInsetBottom);
    }

    @Override // android.view.View
    public boolean onGenericMotionEvent(MotionEvent motionEvent) {
        return QtInputDelegate.sendGenericMotionEvent(motionEvent, getId());
    }

    @Override // org.qtproject.qt.android.QtSurfaceInterface
    public void onSurfaceChanged(Surface surface) {
        setSurface(getId(), surface);
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        QtInputConnection.QtInputConnectionListener qtInputConnectionListener;
        windowFocusChanged(true, getId());
        QtEditText qtEditText = this.m_editText;
        if (qtEditText != null && (qtInputConnectionListener = this.m_inputConnectionListener) != null) {
            qtInputConnectionListener.onEditTextChanged(qtEditText);
        }
        QtInputDelegate.sendTouchEvent(motionEvent, getId());
        this.m_gestureDetector.onTouchEvent(motionEvent);
        return true;
    }

    @Override // android.view.View
    public boolean onTrackballEvent(MotionEvent motionEvent) {
        QtInputDelegate.sendTrackballEvent(motionEvent, getId());
        return true;
    }

    public void registerSafeAreaMarginsListener() {
        if (getContext() instanceof QtActivityBase) {
            setOnApplyWindowInsetsListener(new z(this, 1));
            if (isAttachedToWindow()) {
                WindowInsets rootWindowInsets = getRootWindowInsets();
                if (rootWindowInsets != null) {
                    getRootView().post(new M(this, rootWindowInsets, 1));
                    this.m_firstSafeMarginsDelivered = true;
                }
            } else {
                addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() { // from class: org.qtproject.qt.android.QtWindow.2
                    @Override // android.view.View.OnAttachStateChangeListener
                    public void onViewAttachedToWindow(View view) {
                        view.removeOnAttachStateChangeListener(this);
                        view.requestApplyInsets();
                    }

                    @Override // android.view.View.OnAttachStateChangeListener
                    public void onViewDetachedFromWindow(View view) {
                    }
                });
            }
            if (!this.m_firstSafeMarginsDelivered) {
                getViewTreeObserver().addOnPreDrawListener(new AnonymousClass3());
            }
            addOnLayoutChangeListener(new H(this, 1));
        }
    }

    public void removeChildWindow(int i2) {
        QtNative.runAction(new I(this, i2, 1));
    }

    @UsedFromNativeCode
    public void removeNativeView() {
        QtNative.runAction(new K(this, 1));
    }

    @UsedFromNativeCode
    public void removeWindow() {
        QtWindow qtWindow = this.m_parentWindow;
        if (qtWindow != null) {
            qtWindow.removeChildWindow(getId());
        }
    }

    @UsedFromNativeCode
    public void setGeometry(int i2, int i3, int i4, int i5) {
        QtNative.runAction(new RunnableC0023j(this, i4, i5, i2, i3, 2));
    }

    @UsedFromNativeCode
    public void setNativeView(View view) {
        QtNative.runAction(new RunnableC0025l(this, (Object) view, 6));
    }

    public void setParent(QtWindow qtWindow) {
        QtWindow qtWindow2 = this.m_parentWindow;
        if (qtWindow2 == qtWindow) {
            return;
        }
        if (qtWindow2 != null) {
            qtWindow2.removeChildWindow(getId());
        }
        this.m_parentWindow = qtWindow;
        if (qtWindow != null) {
            qtWindow.addChildWindow(this);
        }
    }

    @UsedFromNativeCode
    public void setVisible(boolean z2) {
        QtNative.runAction(new J(this, z2, 0));
    }

    @UsedFromNativeCode
    public void updateFocusedEditText() {
        QtInputConnection.QtInputConnectionListener qtInputConnectionListener;
        QtEditText qtEditText = this.m_editText;
        if (qtEditText == null || (qtInputConnectionListener = this.m_inputConnectionListener) == null) {
            return;
        }
        qtInputConnectionListener.onEditTextChanged(qtEditText);
    }
}
