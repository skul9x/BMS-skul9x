package org.qtproject.qt.android.view;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.GeolocationPermissions;
import android.webkit.URLUtil;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import java.lang.reflect.Method;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

/* JADX INFO: loaded from: classes.dex */
class QtAndroidWebViewController {
    private static final String TAG = "QtAndroidWebViewController";
    private final Activity m_activity;
    private boolean m_hasLocationPermission;
    private final long m_id;
    private WebView m_webView = null;
    private final int INIT_STATE = 0;
    private final int STARTED_STATE = 1;
    private final int LOADING_STATE = 2;
    private final int FINISHED_STATE = 3;
    private volatile int m_loadingState = 0;
    private volatile int m_progress = 0;
    private volatile int m_frameCount = 0;
    private Method m_webViewOnResume = null;
    private Method m_webViewOnPause = null;
    private Method m_webSettingsSetDisplayZoomControls = null;
    private Method m_webViewEvaluateJavascript = null;
    private final long BLOCKING_TIMEOUT = 250;

    public class QtAndroidWebChromeClient extends WebChromeClient {
        public QtAndroidWebChromeClient() {
        }

        @Override // android.webkit.WebChromeClient
        public void onGeolocationPermissionsShowPrompt(String str, GeolocationPermissions.Callback callback) {
            callback.invoke(str, QtAndroidWebViewController.this.m_hasLocationPermission, false);
        }

        @Override // android.webkit.WebChromeClient
        public void onProgressChanged(WebView webView, int i2) {
            super.onProgressChanged(webView, i2);
            QtAndroidWebViewController.this.m_progress = i2;
            QtAndroidWebViewController qtAndroidWebViewController = QtAndroidWebViewController.this;
            qtAndroidWebViewController.c_onProgressChanged(qtAndroidWebViewController.m_id, i2);
        }

        @Override // android.webkit.WebChromeClient
        public void onReceivedIcon(WebView webView, Bitmap bitmap) {
            super.onReceivedIcon(webView, bitmap);
            QtAndroidWebViewController qtAndroidWebViewController = QtAndroidWebViewController.this;
            qtAndroidWebViewController.c_onReceivedIcon(qtAndroidWebViewController.m_id, bitmap);
        }

        @Override // android.webkit.WebChromeClient
        public void onReceivedTitle(WebView webView, String str) {
            super.onReceivedTitle(webView, str);
            QtAndroidWebViewController qtAndroidWebViewController = QtAndroidWebViewController.this;
            qtAndroidWebViewController.c_onReceivedTitle(qtAndroidWebViewController.m_id, str);
        }
    }

    public class QtAndroidWebViewClient extends WebViewClient {
        public QtAndroidWebViewClient() {
        }

        @Override // android.webkit.WebViewClient
        public void onLoadResource(WebView webView, String str) {
            super.onLoadResource(webView, str);
        }

        @Override // android.webkit.WebViewClient
        public void onPageFinished(WebView webView, String str) {
            super.onPageFinished(webView, str);
            QtAndroidWebViewController.this.m_frameCount = 0;
            if (QtAndroidWebViewController.this.m_loadingState == 0) {
                QtAndroidWebViewController.this.m_loadingState = 3;
                return;
            }
            QtAndroidWebViewController.this.m_loadingState = 3;
            QtAndroidWebViewController qtAndroidWebViewController = QtAndroidWebViewController.this;
            qtAndroidWebViewController.c_onPageFinished(qtAndroidWebViewController.m_id, str);
        }

        @Override // android.webkit.WebViewClient
        public void onPageStarted(WebView webView, String str, Bitmap bitmap) {
            super.onPageStarted(webView, str, bitmap);
            if (QtAndroidWebViewController.access$004(QtAndroidWebViewController.this) == 1) {
                QtAndroidWebViewController.this.m_loadingState = 2;
                QtAndroidWebViewController qtAndroidWebViewController = QtAndroidWebViewController.this;
                qtAndroidWebViewController.c_onPageStarted(qtAndroidWebViewController.m_id, str, bitmap);
            }
        }

        @Override // android.webkit.WebViewClient
        public void onReceivedError(WebView webView, int i2, String str, String str2) {
            super.onReceivedError(webView, i2, str, str2);
            QtAndroidWebViewController.this.resetLoadingState(0);
            QtAndroidWebViewController qtAndroidWebViewController = QtAndroidWebViewController.this;
            qtAndroidWebViewController.c_onReceivedError(qtAndroidWebViewController.m_id, i2, str, str2);
        }

        @Override // android.webkit.WebViewClient
        public boolean shouldOverrideUrlLoading(WebView webView, String str) {
            if (URLUtil.isValidUrl(str)) {
                return false;
            }
            try {
                webView.getContext().startActivity(new Intent("android.intent.action.VIEW", Uri.parse(str)));
                return true;
            } catch (Exception e2) {
                e2.printStackTrace();
                return false;
            }
        }
    }

    public QtAndroidWebViewController(Activity activity, long j2) {
        this.m_activity = activity;
        this.m_id = j2;
        final Semaphore semaphore = new Semaphore(0);
        activity.runOnUiThread(new Runnable() { // from class: org.qtproject.qt.android.view.QtAndroidWebViewController.1
            @Override // java.lang.Runnable
            public void run() {
                QtAndroidWebViewController.this.m_webView = new WebView(QtAndroidWebViewController.this.m_activity);
                QtAndroidWebViewController qtAndroidWebViewController = QtAndroidWebViewController.this;
                qtAndroidWebViewController.m_hasLocationPermission = QtAndroidWebViewController.hasLocationPermission(qtAndroidWebViewController.m_webView);
                WebSettings settings = QtAndroidWebViewController.this.m_webView.getSettings();
                settings.setDatabaseEnabled(true);
                settings.setDomStorageEnabled(true);
                try {
                    QtAndroidWebViewController qtAndroidWebViewController2 = QtAndroidWebViewController.this;
                    qtAndroidWebViewController2.m_webViewOnResume = qtAndroidWebViewController2.m_webView.getClass().getMethod("onResume", null);
                    QtAndroidWebViewController qtAndroidWebViewController3 = QtAndroidWebViewController.this;
                    qtAndroidWebViewController3.m_webViewOnPause = qtAndroidWebViewController3.m_webView.getClass().getMethod("onPause", null);
                    QtAndroidWebViewController.this.m_webSettingsSetDisplayZoomControls = settings.getClass().getMethod("setDisplayZoomControls", Boolean.TYPE);
                    QtAndroidWebViewController qtAndroidWebViewController4 = QtAndroidWebViewController.this;
                    qtAndroidWebViewController4.m_webViewEvaluateJavascript = qtAndroidWebViewController4.m_webView.getClass().getMethod("evaluateJavascript", String.class, ValueCallback.class);
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
                settings.setGeolocationEnabled(QtAndroidWebViewController.this.m_hasLocationPermission);
                settings.setJavaScriptEnabled(true);
                if (QtAndroidWebViewController.this.m_webSettingsSetDisplayZoomControls != null) {
                    try {
                        QtAndroidWebViewController.this.m_webSettingsSetDisplayZoomControls.invoke(settings, Boolean.FALSE);
                    } catch (Exception e3) {
                        e3.printStackTrace();
                    }
                }
                settings.setBuiltInZoomControls(true);
                settings.setPluginState(WebSettings.PluginState.ON);
                QtAndroidWebViewController.this.m_webView.setWebViewClient(QtAndroidWebViewController.this.new QtAndroidWebViewClient());
                QtAndroidWebViewController.this.m_webView.setWebChromeClient(QtAndroidWebViewController.this.new QtAndroidWebChromeClient());
                semaphore.release();
            }
        });
        try {
            semaphore.acquire();
        } catch (Exception e2) {
            e2.printStackTrace();
        }
    }

    public static /* synthetic */ int access$004(QtAndroidWebViewController qtAndroidWebViewController) {
        int i2 = qtAndroidWebViewController.m_frameCount + 1;
        qtAndroidWebViewController.m_frameCount = i2;
        return i2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static native void c_onCookieAdded(long j2, boolean z2, String str, String str2);

    /* JADX INFO: Access modifiers changed from: private */
    public static native void c_onCookieRemoved(long j2, boolean z2, String str, String str2);

    /* JADX INFO: Access modifiers changed from: private */
    public native void c_onPageFinished(long j2, String str);

    /* JADX INFO: Access modifiers changed from: private */
    public native void c_onPageStarted(long j2, String str, Bitmap bitmap);

    /* JADX INFO: Access modifiers changed from: private */
    public native void c_onProgressChanged(long j2, int i2);

    /* JADX INFO: Access modifiers changed from: private */
    public native void c_onReceivedError(long j2, int i2, String str, String str2);

    /* JADX INFO: Access modifiers changed from: private */
    public native void c_onReceivedIcon(long j2, Bitmap bitmap);

    /* JADX INFO: Access modifiers changed from: private */
    public native void c_onReceivedTitle(long j2, String str);

    /* JADX INFO: Access modifiers changed from: private */
    public native void c_onRunJavaScriptResult(long j2, long j3, String str);

    private static String getExpireString() {
        return "expires=\"Thu, 1 Jan 1970 00:00:00 GMT\"";
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean hasLocationPermission(View view) {
        return view.getContext().getPackageManager().checkPermission("android.permission.ACCESS_FINE_LOCATION", view.getContext().getPackageName()) == 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean hasValidCookie(String str, String str2) {
        CookieManager cookieManager = CookieManager.getInstance();
        cookieManager.removeExpiredCookie();
        String cookie = cookieManager.getCookie(str);
        if (cookie == null) {
            return false;
        }
        for (String str3 : cookie.split(";")) {
            if (str3.startsWith(str2)) {
                return !str3.endsWith("=");
            }
        }
        return false;
    }

    public static void removeCookie(final long j2, final String str, final String str2) {
        final boolean zHasValidCookie = hasValidCookie(str, str2);
        if (zHasValidCookie) {
            setCookieImp(str, str2 + ";" + getExpireString(), new ValueCallback<Boolean>() { // from class: org.qtproject.qt.android.view.QtAndroidWebViewController.27
                @Override // android.webkit.ValueCallback
                public void onReceiveValue(Boolean bool) {
                    try {
                        QtAndroidWebViewController.c_onCookieRemoved(j2, zHasValidCookie && !QtAndroidWebViewController.hasValidCookie(str, str2), str, str2.split("=")[0]);
                    } catch (Exception e2) {
                        e2.printStackTrace();
                    }
                }
            });
        }
    }

    public static void removeCookies() {
        try {
            CookieManager.getInstance().removeAllCookies(null);
        } catch (Exception e2) {
            e2.printStackTrace();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void resetLoadingState(int i2) {
        this.m_progress = 0;
        this.m_frameCount = 0;
        this.m_loadingState = i2;
    }

    public static void setCookie(final long j2, final String str, final String str2) {
        setCookieImp(str, str2, new ValueCallback<Boolean>() { // from class: org.qtproject.qt.android.view.QtAndroidWebViewController.26
            @Override // android.webkit.ValueCallback
            public void onReceiveValue(Boolean bool) {
                try {
                    QtAndroidWebViewController.c_onCookieAdded(j2, bool.booleanValue(), str, str2.split("=")[0]);
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }
        });
    }

    private static void setCookieImp(String str, String str2, ValueCallback<Boolean> valueCallback) {
        CookieManager cookieManager = CookieManager.getInstance();
        cookieManager.setAcceptCookie(true);
        try {
            cookieManager.setCookie(str, str2, valueCallback);
        } catch (Exception e2) {
            e2.printStackTrace();
        }
    }

    public boolean canGoBack() {
        final boolean[] zArr = {false};
        final Semaphore semaphore = new Semaphore(0);
        this.m_activity.runOnUiThread(new Runnable() { // from class: org.qtproject.qt.android.view.QtAndroidWebViewController.16
            @Override // java.lang.Runnable
            public void run() {
                zArr[0] = QtAndroidWebViewController.this.m_webView.canGoBack();
                semaphore.release();
            }
        });
        try {
            semaphore.tryAcquire(250L, TimeUnit.MILLISECONDS);
        } catch (Exception e2) {
            e2.printStackTrace();
        }
        return zArr[0];
    }

    public boolean canGoForward() {
        final boolean[] zArr = {false};
        final Semaphore semaphore = new Semaphore(0);
        this.m_activity.runOnUiThread(new Runnable() { // from class: org.qtproject.qt.android.view.QtAndroidWebViewController.18
            @Override // java.lang.Runnable
            public void run() {
                zArr[0] = QtAndroidWebViewController.this.m_webView.canGoForward();
                semaphore.release();
            }
        });
        try {
            semaphore.tryAcquire(250L, TimeUnit.MILLISECONDS);
        } catch (Exception e2) {
            e2.printStackTrace();
        }
        return zArr[0];
    }

    public void destroy() {
        this.m_activity.runOnUiThread(new Runnable() { // from class: org.qtproject.qt.android.view.QtAndroidWebViewController.25
            @Override // java.lang.Runnable
            public void run() {
                QtAndroidWebViewController.this.m_webView.destroy();
            }
        });
    }

    public int getProgress() {
        return this.m_progress;
    }

    public String getTitle() {
        final String[] strArr = {""};
        final Semaphore semaphore = new Semaphore(0);
        this.m_activity.runOnUiThread(new Runnable() { // from class: org.qtproject.qt.android.view.QtAndroidWebViewController.21
            @Override // java.lang.Runnable
            public void run() {
                strArr[0] = QtAndroidWebViewController.this.m_webView.getTitle();
                semaphore.release();
            }
        });
        try {
            semaphore.tryAcquire(250L, TimeUnit.MILLISECONDS);
        } catch (Exception e2) {
            e2.printStackTrace();
        }
        return strArr[0];
    }

    public String getUserAgent() {
        final String[] strArr = {""};
        final Semaphore semaphore = new Semaphore(0);
        this.m_activity.runOnUiThread(new Runnable() { // from class: org.qtproject.qt.android.view.QtAndroidWebViewController.10
            @Override // java.lang.Runnable
            public void run() {
                strArr[0] = QtAndroidWebViewController.this.m_webView.getSettings().getUserAgentString();
                semaphore.release();
            }
        });
        try {
            semaphore.tryAcquire(250L, TimeUnit.MILLISECONDS);
        } catch (Exception e2) {
            e2.printStackTrace();
        }
        return strArr[0];
    }

    public WebView getWebView() {
        return this.m_webView;
    }

    public void goBack() {
        this.m_activity.runOnUiThread(new Runnable() { // from class: org.qtproject.qt.android.view.QtAndroidWebViewController.15
            @Override // java.lang.Runnable
            public void run() {
                QtAndroidWebViewController.this.m_webView.goBack();
            }
        });
    }

    public void goForward() {
        this.m_activity.runOnUiThread(new Runnable() { // from class: org.qtproject.qt.android.view.QtAndroidWebViewController.17
            @Override // java.lang.Runnable
            public void run() {
                QtAndroidWebViewController.this.m_webView.goForward();
            }
        });
    }

    public boolean isAllowFileAccessEnabled() {
        final boolean[] zArr = {true};
        final Semaphore semaphore = new Semaphore(0);
        this.m_activity.runOnUiThread(new Runnable() { // from class: org.qtproject.qt.android.view.QtAndroidWebViewController.9
            @Override // java.lang.Runnable
            public void run() {
                zArr[0] = QtAndroidWebViewController.this.m_webView.getSettings().getAllowFileAccess();
                semaphore.release();
            }
        });
        try {
            semaphore.tryAcquire(250L, TimeUnit.MILLISECONDS);
        } catch (Exception e2) {
            e2.printStackTrace();
        }
        return zArr[0];
    }

    public boolean isAllowFileAccessFromFileURLsEnabled() {
        final boolean[] zArr = {true};
        final Semaphore semaphore = new Semaphore(0);
        this.m_activity.runOnUiThread(new Runnable() { // from class: org.qtproject.qt.android.view.QtAndroidWebViewController.7
            @Override // java.lang.Runnable
            public void run() {
                zArr[0] = QtAndroidWebViewController.this.m_webView.getSettings().getAllowFileAccessFromFileURLs();
                semaphore.release();
            }
        });
        try {
            semaphore.tryAcquire(250L, TimeUnit.MILLISECONDS);
        } catch (Exception e2) {
            e2.printStackTrace();
        }
        return zArr[0];
    }

    public boolean isJavaScriptEnabled() {
        final boolean[] zArr = {true};
        final Semaphore semaphore = new Semaphore(0);
        this.m_activity.runOnUiThread(new Runnable() { // from class: org.qtproject.qt.android.view.QtAndroidWebViewController.5
            @Override // java.lang.Runnable
            public void run() {
                zArr[0] = QtAndroidWebViewController.this.m_webView.getSettings().getJavaScriptEnabled();
                semaphore.release();
            }
        });
        try {
            semaphore.tryAcquire(250L, TimeUnit.MILLISECONDS);
        } catch (Exception e2) {
            e2.printStackTrace();
        }
        return zArr[0];
    }

    public boolean isLoading() {
        if (this.m_loadingState == 2 || this.m_loadingState == 1) {
            return true;
        }
        return this.m_progress > 0 && this.m_progress < 100;
    }

    public boolean isLocalStorageEnabled() {
        final boolean[] zArr = {true};
        final Semaphore semaphore = new Semaphore(0);
        this.m_activity.runOnUiThread(new Runnable() { // from class: org.qtproject.qt.android.view.QtAndroidWebViewController.3
            @Override // java.lang.Runnable
            public void run() {
                WebSettings settings = QtAndroidWebViewController.this.m_webView.getSettings();
                zArr[0] = settings.getDatabaseEnabled() && settings.getDomStorageEnabled();
                semaphore.release();
            }
        });
        try {
            semaphore.tryAcquire(250L, TimeUnit.MILLISECONDS);
        } catch (Exception e2) {
            e2.printStackTrace();
        }
        return zArr[0];
    }

    public void loadData(final String str, final String str2, final String str3) {
        if (str == null) {
            return;
        }
        resetLoadingState(1);
        this.m_activity.runOnUiThread(new Runnable() { // from class: org.qtproject.qt.android.view.QtAndroidWebViewController.13
            @Override // java.lang.Runnable
            public void run() {
                QtAndroidWebViewController.this.m_webView.loadData(str, str2, str3);
            }
        });
    }

    public void loadDataWithBaseURL(final String str, final String str2, final String str3, final String str4, final String str5) {
        if (str2 == null) {
            return;
        }
        resetLoadingState(1);
        this.m_activity.runOnUiThread(new Runnable() { // from class: org.qtproject.qt.android.view.QtAndroidWebViewController.14
            @Override // java.lang.Runnable
            public void run() {
                QtAndroidWebViewController.this.m_webView.loadDataWithBaseURL(str, str2, str3, str4, str5);
            }
        });
    }

    public void loadUrl(final String str) {
        if (str == null) {
            return;
        }
        resetLoadingState(1);
        this.m_activity.runOnUiThread(new Runnable() { // from class: org.qtproject.qt.android.view.QtAndroidWebViewController.12
            @Override // java.lang.Runnable
            public void run() {
                QtAndroidWebViewController.this.m_webView.loadUrl(str);
            }
        });
    }

    public void onPause() {
        if (this.m_webViewOnPause == null) {
            return;
        }
        this.m_activity.runOnUiThread(new Runnable() { // from class: org.qtproject.qt.android.view.QtAndroidWebViewController.23
            @Override // java.lang.Runnable
            public void run() {
                try {
                    QtAndroidWebViewController.this.m_webViewOnPause.invoke(QtAndroidWebViewController.this.m_webView, null);
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }
        });
    }

    public void onResume() {
        if (this.m_webViewOnResume == null) {
            return;
        }
        this.m_activity.runOnUiThread(new Runnable() { // from class: org.qtproject.qt.android.view.QtAndroidWebViewController.24
            @Override // java.lang.Runnable
            public void run() {
                try {
                    QtAndroidWebViewController.this.m_webViewOnResume.invoke(QtAndroidWebViewController.this.m_webView, null);
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }
        });
    }

    public void reload() {
        this.m_activity.runOnUiThread(new Runnable() { // from class: org.qtproject.qt.android.view.QtAndroidWebViewController.20
            @Override // java.lang.Runnable
            public void run() {
                QtAndroidWebViewController.this.m_webView.reload();
            }
        });
    }

    public void runJavaScript(final String str, final long j2) {
        if (str == null || this.m_webViewEvaluateJavascript == null) {
            return;
        }
        this.m_activity.runOnUiThread(new Runnable() { // from class: org.qtproject.qt.android.view.QtAndroidWebViewController.22
            @Override // java.lang.Runnable
            public void run() {
                try {
                    QtAndroidWebViewController.this.m_webViewEvaluateJavascript.invoke(QtAndroidWebViewController.this.m_webView, str, j2 == -1 ? null : new ValueCallback<String>() { // from class: org.qtproject.qt.android.view.QtAndroidWebViewController.22.1
                        @Override // android.webkit.ValueCallback
                        public void onReceiveValue(String str2) {
                            QtAndroidWebViewController qtAndroidWebViewController = QtAndroidWebViewController.this;
                            qtAndroidWebViewController.c_onRunJavaScriptResult(qtAndroidWebViewController.m_id, j2, str2);
                        }
                    });
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }
        });
    }

    public void setAllowFileAccess(final boolean z2) {
        this.m_activity.runOnUiThread(new Runnable() { // from class: org.qtproject.qt.android.view.QtAndroidWebViewController.8
            @Override // java.lang.Runnable
            public void run() {
                QtAndroidWebViewController.this.m_webView.getSettings().setAllowFileAccess(z2);
            }
        });
    }

    public void setAllowFileAccessFromFileURLs(final boolean z2) {
        this.m_activity.runOnUiThread(new Runnable() { // from class: org.qtproject.qt.android.view.QtAndroidWebViewController.6
            @Override // java.lang.Runnable
            public void run() {
                QtAndroidWebViewController.this.m_webView.getSettings().setAllowFileAccessFromFileURLs(z2);
            }
        });
    }

    public void setJavaScriptEnabled(final boolean z2) {
        this.m_activity.runOnUiThread(new Runnable() { // from class: org.qtproject.qt.android.view.QtAndroidWebViewController.4
            @Override // java.lang.Runnable
            public void run() {
                QtAndroidWebViewController.this.m_webView.getSettings().setJavaScriptEnabled(z2);
            }
        });
    }

    public void setLocalStorageEnabled(final boolean z2) {
        this.m_activity.runOnUiThread(new Runnable() { // from class: org.qtproject.qt.android.view.QtAndroidWebViewController.2
            @Override // java.lang.Runnable
            public void run() {
                WebSettings settings = QtAndroidWebViewController.this.m_webView.getSettings();
                settings.setDatabaseEnabled(z2);
                settings.setDomStorageEnabled(z2);
            }
        });
    }

    public void setUserAgent(final String str) {
        final Semaphore semaphore = new Semaphore(0);
        this.m_activity.runOnUiThread(new Runnable() { // from class: org.qtproject.qt.android.view.QtAndroidWebViewController.11
            @Override // java.lang.Runnable
            public void run() {
                QtAndroidWebViewController.this.m_webView.getSettings().setUserAgentString(str);
                semaphore.release();
            }
        });
        try {
            semaphore.tryAcquire(250L, TimeUnit.MILLISECONDS);
        } catch (Exception e2) {
            e2.printStackTrace();
        }
    }

    public void stopLoading() {
        this.m_activity.runOnUiThread(new Runnable() { // from class: org.qtproject.qt.android.view.QtAndroidWebViewController.19
            @Override // java.lang.Runnable
            public void run() {
                QtAndroidWebViewController.this.m_webView.stopLoading();
            }
        });
    }
}
