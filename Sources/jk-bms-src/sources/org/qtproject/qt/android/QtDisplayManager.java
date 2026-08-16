package org.qtproject.qt.android;

import android.R;
import android.app.Activity;
import android.content.Context;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Rect;
import android.hardware.display.DisplayManager;
import android.os.Build;
import android.util.DisplayMetrics;
import android.util.Size;
import android.util.TypedValue;
import android.view.Display;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
class QtDisplayManager {
    private static String QtTAG = "QtDisplayManager";
    private static int m_previousRotation = -1;
    private final Activity m_activity;
    private boolean m_isFullScreen = false;
    private boolean m_expandedToCutout = false;
    private final DisplayManager.DisplayListener m_displayListener = new DisplayManager.DisplayListener() { // from class: org.qtproject.qt.android.QtDisplayManager.1
        @Override // android.hardware.display.DisplayManager.DisplayListener
        public void onDisplayAdded(int i2) {
            QtDisplayManager.handleScreenAdded(i2);
        }

        @Override // android.hardware.display.DisplayManager.DisplayListener
        public void onDisplayChanged(int i2) {
            QtDisplayManager.updateRefreshRate(QtDisplayManager.this.m_activity);
            QtDisplayManager.updateScreenDensity(QtDisplayManager.this.m_activity);
            QtDisplayManager.handleScreenChanged(i2);
        }

        @Override // android.hardware.display.DisplayManager.DisplayListener
        public void onDisplayRemoved(int i2) {
            QtDisplayManager.handleScreenRemoved(i2);
        }
    };

    public QtDisplayManager(Activity activity) {
        this.m_activity = activity;
    }

    private static boolean edgeToEdgeEnabled(Activity activity) {
        int i2 = Build.VERSION.SDK_INT;
        if (i2 > 35) {
            return true;
        }
        if (i2 < 35) {
            return false;
        }
        TypedArray typedArrayObtainStyledAttributes = activity.getTheme().obtainStyledAttributes(new int[]{R.attr.windowOptOutEdgeToEdgeEnforcement});
        try {
            return !typedArrayObtainStyledAttributes.getBoolean(0, false);
        } finally {
            typedArrayObtainStyledAttributes.recycle();
        }
    }

    public static void enableSystemBarsBackgroundDrawing(Window window) {
        window.addFlags(Integer.MIN_VALUE);
        window.clearFlags(201326592);
    }

    @UsedFromNativeCode
    public static List<Display> getAvailableDisplays(Context context) {
        DisplayManager displayManager = (DisplayManager) context.getSystemService("display");
        return displayManager != null ? Arrays.asList(displayManager.getDisplays()) : new ArrayList();
    }

    public static Display getDisplay(Context context) {
        Activity activity = (Activity) context;
        if (activity != null) {
            return Build.VERSION.SDK_INT < 30 ? activity.getWindowManager().getDefaultDisplay() : activity.getDisplay();
        }
        return ((DisplayManager) context.getSystemService(DisplayManager.class)).getDisplay(0);
    }

    @UsedFromNativeCode
    public static Size getDisplaySize(Context context, Display display) {
        if (display == null || context == null) {
            return new Size(0, 0);
        }
        if (Build.VERSION.SDK_INT < 30) {
            DisplayMetrics displayMetrics = new DisplayMetrics();
            display.getRealMetrics(displayMetrics);
            return new Size(displayMetrics.widthPixels, displayMetrics.heightPixels);
        }
        try {
            WindowManager windowManager = (WindowManager) context.createDisplayContext(display).getSystemService(WindowManager.class);
            if (windowManager != null) {
                Rect bounds = windowManager.getCurrentWindowMetrics().getBounds();
                return new Size(bounds.width(), bounds.height());
            }
            display.getDisplayId();
            return new Size(0, 0);
        } catch (Exception e2) {
            e2.toString();
        }
    }

    private static int getNativeOrientation(Activity activity, int i2) {
        int i3 = activity.getResources().getConfiguration().orientation;
        boolean z2 = i2 == 1 || i2 == 3;
        boolean z3 = i3 == 2;
        return ((!z3 || z2) && (z3 || !z2)) ? 1 : 2;
    }

    public static int getThemeDefaultNavigationBarColor(Activity activity) {
        if (Build.VERSION.SDK_INT >= 35) {
            return -1;
        }
        return resolveColorAttribute(activity, R.attr.navigationBarColor);
    }

    public static int getThemeDefaultStatusBarColor(Activity activity) {
        if (Build.VERSION.SDK_INT >= 35) {
            return -1;
        }
        return resolveColorAttribute(activity, R.attr.statusBarColor);
    }

    @UsedFromNativeCode
    public static float getXDpi(DisplayMetrics displayMetrics) {
        float f2 = displayMetrics.xdpi;
        if (f2 < 120.0f) {
            return 120.0f;
        }
        return f2;
    }

    @UsedFromNativeCode
    public static float getYDpi(DisplayMetrics displayMetrics) {
        float f2 = displayMetrics.ydpi;
        if (f2 < 120.0f) {
            return 120.0f;
        }
        return f2;
    }

    public static native void handleLayoutSizeChanged(int i2, int i3);

    public static void handleOrientationChange(Activity activity) {
        Display display = getDisplay(activity);
        int rotation = display != null ? display.getRotation() : 0;
        if (m_previousRotation == rotation) {
            return;
        }
        handleOrientationChanged(rotation, getNativeOrientation(activity, rotation));
        m_previousRotation = rotation;
    }

    public static native void handleOrientationChanged(int i2, int i3);

    public static native void handleRefreshRateChanged(float f2);

    public static native void handleScreenAdded(int i2);

    public static native void handleScreenChanged(int i2);

    public static native void handleScreenDensityChanged(double d2);

    public static native void handleScreenRemoved(int i2);

    public static native void handleUiDarkModeChanged(int i2);

    public static int resolveColorAttribute(Activity activity, int i2) {
        Resources.Theme theme = activity.getTheme();
        Resources resources = activity.getResources();
        TypedValue typedValue = new TypedValue();
        if (!theme.resolveAttribute(i2, typedValue, true)) {
            return -1;
        }
        int i3 = typedValue.resourceId;
        if (i3 != 0) {
            return resources.getColor(i3, theme);
        }
        int i4 = typedValue.type;
        if (i4 < 28 || i4 > 31) {
            return -1;
        }
        return typedValue.data;
    }

    public static void setNavigationBarColor(Window window, int i2) {
        if (Build.VERSION.SDK_INT >= 35) {
            return;
        }
        window.setNavigationBarColor(i2);
    }

    @UsedFromNativeCode
    public static void setNavigationBarColorHint(Activity activity, boolean z2) {
        Window window = activity.getWindow();
        if (Build.VERSION.SDK_INT < 30) {
            int systemUiVisibility = window.getDecorView().getSystemUiVisibility();
            setSystemUiVisibility(window.getDecorView(), z2 ? systemUiVisibility | 16 : systemUiVisibility & (-17));
        } else {
            WindowInsetsController insetsController = window.getInsetsController();
            if (insetsController != null) {
                insetsController.setSystemBarsAppearance(z2 ? 16 : 0, 16);
            }
        }
    }

    public static void setStatusBarColor(Window window, int i2) {
        if (Build.VERSION.SDK_INT >= 35) {
            return;
        }
        window.setStatusBarColor(i2);
    }

    @UsedFromNativeCode
    public static void setStatusBarColorHint(Activity activity, boolean z2) {
        Window window = activity.getWindow();
        if (Build.VERSION.SDK_INT < 30) {
            int systemUiVisibility = window.getDecorView().getSystemUiVisibility();
            setSystemUiVisibility(window.getDecorView(), z2 ? systemUiVisibility | 8192 : systemUiVisibility & (-8193));
        } else {
            WindowInsetsController insetsController = window.getInsetsController();
            if (insetsController != null) {
                insetsController.setSystemBarsAppearance(z2 ? 8 : 0, 8);
            }
        }
    }

    public static void updateRefreshRate(Context context) {
        Display display = getDisplay(context);
        handleRefreshRateChanged(display != null ? display.getRefreshRate() : 60.0f);
    }

    public static void updateScreenDensity(Activity activity) {
        handleScreenDensityChanged((activity == null ? Resources.getSystem() : activity.getResources()).getDisplayMetrics().density);
    }

    public boolean decorFitsSystemWindows() {
        return (isFullScreen() || expandedToCutout()) ? false : true;
    }

    public boolean expandedToCutout() {
        return this.m_expandedToCutout;
    }

    public void initDisplayProperties() {
        handleOrientationChange(this.m_activity);
        updateRefreshRate(this.m_activity);
        updateScreenDensity(this.m_activity);
    }

    public boolean isFullScreen() {
        return this.m_isFullScreen;
    }

    public void registerDisplayListener() {
        ((DisplayManager) this.m_activity.getSystemService("display")).registerDisplayListener(this.m_displayListener, null);
    }

    public void reinstateFullScreen() {
        if (this.m_isFullScreen) {
            this.m_isFullScreen = false;
            setSystemUiVisibility(true, this.m_expandedToCutout);
        }
    }

    public void setSystemUiVisibility(boolean z2, boolean z3) {
        int i2;
        int i3;
        if (this.m_isFullScreen == z2 && this.m_expandedToCutout == z3) {
            return;
        }
        this.m_isFullScreen = z2;
        this.m_expandedToCutout = z3;
        Window window = this.m_activity.getWindow();
        View decorView = window.getDecorView();
        int i4 = Build.VERSION.SDK_INT;
        if (i4 >= 30) {
            if (this.m_isFullScreen || this.m_expandedToCutout) {
                window.setDecorFitsSystemWindows(false);
                i2 = 1;
            } else {
                window.setDecorFitsSystemWindows(true);
                i2 = 0;
            }
            WindowManager.LayoutParams attributes = window.getAttributes();
            attributes.layoutInDisplayCutoutMode = i2;
            window.setAttributes(attributes);
            WindowInsetsController insetsController = window.getInsetsController();
            if (insetsController != null) {
                if (this.m_isFullScreen) {
                    insetsController.hide(WindowInsets.Type.systemBars());
                    i3 = 2;
                } else {
                    insetsController.show(WindowInsets.Type.systemBars());
                    i3 = 1;
                }
                insetsController.setSystemBarsBehavior(i3);
            }
        } else {
            setSystemUiVisibilityPreAndroidR(decorView);
        }
        if (!z2 && !edgeToEdgeEnabled(this.m_activity)) {
            window.clearFlags(201326592);
            window.addFlags(Integer.MIN_VALUE);
            if (!this.m_expandedToCutout) {
                Resources.Theme theme = this.m_activity.getTheme();
                TypedValue typedValue = new TypedValue();
                theme.resolveAttribute(R.attr.statusBarColor, typedValue, true);
                window.setStatusBarColor(typedValue.data);
                theme.resolveAttribute(R.attr.navigationBarColor, typedValue, true);
                window.setNavigationBarColor(typedValue.data);
            } else if (i4 >= 29) {
                window.setStatusBarColor(0);
                window.setNavigationBarColor(0);
            } else {
                window.setStatusBarColor(window.getStatusBarColor() & 16777215);
                window.setNavigationBarColor(window.getNavigationBarColor() & Integer.MAX_VALUE);
            }
        }
        decorView.post(new v(decorView, 0));
    }

    public void setSystemUiVisibilityPreAndroidR(View view) {
        int i2;
        boolean z2 = this.m_isFullScreen;
        if (z2 || this.m_expandedToCutout) {
            i2 = z2 ? 5894 : 1536;
        } else {
            i2 = 0;
        }
        view.setSystemUiVisibility(i2);
    }

    public void unregisterDisplayListener() {
        ((DisplayManager) this.m_activity.getSystemService("display")).unregisterDisplayListener(this.m_displayListener);
    }

    @UsedFromNativeCode
    public static Display getDisplay(Context context, int i2) {
        DisplayManager displayManager = (DisplayManager) context.getSystemService("display");
        if (displayManager != null) {
            return displayManager.getDisplay(i2);
        }
        return null;
    }

    private static void setSystemUiVisibility(View view, int i2) {
        view.setSystemUiVisibility(i2);
    }
}
