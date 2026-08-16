package org.qtproject.qt.android;

import android.app.Activity;
import android.app.UiModeManager;
import android.content.pm.PackageManager;
import android.os.Build;
import android.view.Window;
import java.util.HashMap;

/* JADX INFO: loaded from: classes.dex */
abstract class QtActivityDelegateBase {
    protected final QtAccessibilityDelegate m_accessibilityDelegate;
    protected final Activity m_activity;
    protected final QtDisplayManager m_displayManager;
    protected final QtInputDelegate m_inputDelegate;
    protected final HashMap<Integer, QtWindow> m_topLevelWindows = new HashMap<>();
    private boolean m_membersInitialized = false;
    private boolean m_contextMenuVisible = false;

    public QtActivityDelegateBase(Activity activity) {
        this.m_activity = activity;
        QtNative.setActivity(activity);
        final QtDisplayManager qtDisplayManager = new QtDisplayManager(activity);
        this.m_displayManager = qtDisplayManager;
        this.m_inputDelegate = new QtInputDelegate(new QtInputDelegate.KeyboardVisibilityListener() { // from class: org.qtproject.qt.android.p
            @Override // org.qtproject.qt.android.QtInputDelegate.KeyboardVisibilityListener
            public final void onKeyboardVisibilityChange() {
                qtDisplayManager.reinstateFullScreen();
            }
        });
        this.m_accessibilityDelegate = new QtAccessibilityDelegate();
    }

    public static native boolean canOverrideColorSchemeHint();

    public static native void updateUiContrast(float f2);

    public QtDisplayManager displayManager() {
        return this.m_displayManager;
    }

    public QtInputDelegate getInputDelegate() {
        return this.m_inputDelegate;
    }

    public void handleUiModeChange() {
        int i2 = this.m_activity.getResources().getConfiguration().uiMode & 48;
        if (this.m_displayManager.decorFitsSystemWindows()) {
            Window window = this.m_activity.getWindow();
            QtDisplayManager.enableSystemBarsBackgroundDrawing(window);
            QtDisplayManager.setStatusBarColor(window, QtDisplayManager.getThemeDefaultStatusBarColor(this.m_activity));
            QtDisplayManager.setNavigationBarColor(window, QtDisplayManager.getThemeDefaultNavigationBarColor(this.m_activity));
        }
        if (canOverrideColorSchemeHint()) {
            boolean z2 = i2 == 16;
            QtDisplayManager.setStatusBarColorHint(this.m_activity, z2);
            QtDisplayManager.setNavigationBarColorHint(this.m_activity, z2);
        }
        if (i2 == 16) {
            ExtractStyle.runIfNeeded(this.m_activity, false);
            QtDisplayManager.handleUiDarkModeChanged(0);
        } else if (i2 == 32) {
            ExtractStyle.runIfNeeded(this.m_activity, true);
            QtDisplayManager.handleUiDarkModeChanged(1);
        }
        if (Build.VERSION.SDK_INT >= 34) {
            updateUiContrast(((UiModeManager) this.m_activity.getSystemService("uimode")).getContrast());
        }
    }

    public void hideSplashScreen(int i2) {
    }

    public void initMembers() {
        this.m_membersInitialized = true;
        this.m_topLevelWindows.clear();
        this.m_displayManager.registerDisplayListener();
        this.m_inputDelegate.initInputMethodManager(this.m_activity);
        try {
            this.m_inputDelegate.setSoftInputMode(this.m_activity.getPackageManager().getActivityInfo(this.m_activity.getComponentName(), 0).softInputMode);
        } catch (PackageManager.NameNotFoundException e2) {
            e2.printStackTrace();
        }
        setUpLayout();
    }

    public boolean isContextMenuVisible() {
        return this.m_contextMenuVisible;
    }

    public void setActionBarVisibility(boolean z2) {
    }

    public void setContextMenuVisible(boolean z2) {
        this.m_contextMenuVisible = z2;
    }

    public void setUpLayout() {
    }

    public void setUpSplashScreen(int i2) {
    }

    public void startNativeApplication(String str, String str2) {
        if (this.m_membersInitialized) {
            return;
        }
        initMembers();
        startNativeApplicationImpl(str, str2);
    }

    public abstract void startNativeApplicationImpl(String str, String str2);

    public void hideSplashScreen() {
        hideSplashScreen(0);
    }
}
