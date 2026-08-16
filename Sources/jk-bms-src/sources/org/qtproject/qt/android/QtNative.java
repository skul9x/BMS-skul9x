package org.qtproject.qt.android;

import android.app.Activity;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.UriPermission;
import android.content.res.AssetManager;
import android.net.Uri;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.system.Os;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.View;
import java.lang.ref.WeakReference;
import java.security.KeyStore;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactory;
import javax.net.ssl.X509TrustManager;

/* JADX INFO: loaded from: classes.dex */
public class QtNative {
    static final String QtTAG = "Qt JAVA";
    private static WeakReference<Activity> m_activity;
    private static WeakReference<Service> m_service;
    private static final Object m_mainActivityMutex = new Object();
    private static final ApplicationStateDetails m_stateDetails = new ApplicationStateDetails();
    private static final BackgroundActionsTracker m_backgroundActionsTracker = new BackgroundActionsTracker();
    private static QtThread m_qtThread = null;
    private static final Object m_qtThreadLock = new Object();
    private static ClassLoader m_classLoader = null;
    private static final Runnable runPendingCppRunnablesRunnable = new D(0);
    private static final ArrayList<AppStateDetailsListener> m_appStateListeners = new ArrayList<>();
    private static final Object m_appStateListenersLock = new Object();

    public interface AppStateDetailsListener {
        void onAppStateDetailsChanged(ApplicationStateDetails applicationStateDetails);

        void onNativePluginIntegrationReadyChanged(boolean z2);
    }

    public static class ApplicationState {
        static final int ApplicationActive = 4;
        static final int ApplicationHidden = 1;
        static final int ApplicationInactive = 2;
        static final int ApplicationSuspended = 0;
    }

    public static class ApplicationStateDetails {
        int state = 0;
        boolean nativePluginIntegrationReady = false;
        boolean isStarted = false;
    }

    @UsedFromNativeCode
    public static Activity activity() {
        Activity activity;
        synchronized (m_mainActivityMutex) {
            try {
                WeakReference<Activity> weakReference = m_activity;
                activity = weakReference != null ? weakReference.get() : null;
            } catch (Throwable th) {
                throw th;
            }
        }
        return activity;
    }

    @UsedFromNativeCode
    public static int checkSelfPermission(String str) {
        int iCheckPermission;
        synchronized (m_mainActivityMutex) {
            Context context = getContext();
            iCheckPermission = context.getPackageManager().checkPermission(str, context.getPackageName());
        }
        return iCheckPermission;
    }

    @UsedFromNativeCode
    public static ClassLoader classLoader() {
        return m_classLoader;
    }

    public static native void fillContextMenu(Menu menu);

    @UsedFromNativeCode
    public static Context getContext() {
        return isActivityValid() ? m_activity.get() : service();
    }

    private static String getCurrentMethodNameLog() {
        return new Exception().getStackTrace()[1].getMethodName() + ": ";
    }

    public static QtThread getQtThread() {
        QtThread qtThread;
        QtThread qtThread2 = m_qtThread;
        if (qtThread2 != null) {
            return qtThread2;
        }
        synchronized (m_qtThreadLock) {
            try {
                if (m_qtThread == null) {
                    m_qtThread = new QtThread();
                }
                qtThread = m_qtThread;
            } catch (Throwable th) {
                throw th;
            }
        }
        return qtThread;
    }

    @UsedFromNativeCode
    private static byte[][] getSSLCertificates() {
        ArrayList arrayList = new ArrayList();
        try {
            TrustManagerFactory trustManagerFactory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
            trustManagerFactory.init((KeyStore) null);
            for (TrustManager trustManager : trustManagerFactory.getTrustManagers()) {
                if (trustManager instanceof X509TrustManager) {
                    for (X509Certificate x509Certificate : ((X509TrustManager) trustManager).getAcceptedIssuers()) {
                        arrayList.add(x509Certificate.getEncoded());
                    }
                }
            }
        } catch (Exception unused) {
        }
        return (byte[][]) arrayList.toArray(new byte[arrayList.size()][]);
    }

    public static ApplicationStateDetails getStateDetails() {
        return m_stateDetails;
    }

    @UsedFromNativeCode
    public static String[] getStringArray(String str) {
        return str.split(",");
    }

    private static Uri getUriWithValidPermission(Context context, String str, String str2) {
        try {
            Uri uri = Uri.parse(str);
            try {
                String scheme = uri.getScheme();
                if (scheme != null && scheme.compareTo("content") != 0) {
                    return uri;
                }
                List<UriPermission> persistedUriPermissions = context.getContentResolver().getPersistedUriPermissions();
                String path = uri.getPath();
                for (int i2 = 0; i2 < persistedUriPermissions.size(); i2++) {
                    Uri uri2 = persistedUriPermissions.get(i2).getUri();
                    boolean zIsReadPermission = persistedUriPermissions.get(i2).isReadPermission();
                    if (!str2.equals("r")) {
                        zIsReadPermission = persistedUriPermissions.get(i2).isWritePermission();
                    }
                    if (Objects.equals(uri2.getPath(), path) && zIsReadPermission) {
                        return uri2;
                    }
                }
                return uri;
            } catch (SecurityException e2) {
                getCurrentMethodNameLog();
                e2.toString();
                return uri;
            }
        } catch (NullPointerException e3) {
            e3.printStackTrace();
            return null;
        }
    }

    public static boolean isActivityValid() {
        WeakReference<Activity> weakReference = m_activity;
        return (weakReference == null || weakReference.get() == null) ? false : true;
    }

    public static boolean isServiceValid() {
        WeakReference<Service> weakReference = m_service;
        return (weakReference == null || weakReference.get() == null) ? false : true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$quitApp$2() {
        quitQtAndroidPlugin();
        if (isActivityValid()) {
            m_activity.get().finish();
        }
        if (isServiceValid()) {
            m_service.get().stopSelf();
        }
        ApplicationStateDetails applicationStateDetails = m_stateDetails;
        applicationStateDetails.isStarted = false;
        notifyAppStateDetailsChanged(applicationStateDetails);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$quitQt$3() {
        terminateQt();
        ApplicationStateDetails applicationStateDetails = m_stateDetails;
        applicationStateDetails.isStarted = false;
        notifyAppStateDetailsChanged(applicationStateDetails);
        getQtThread().exit();
        synchronized (m_qtThreadLock) {
            m_qtThread = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$setViewVisibility$0(View view, boolean z2) {
        view.setVisibility(z2 ? 0 : 8);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ void lambda$startApplication$1(String str, String str2) {
        startQtAndroidPlugin(str + " " + str2);
    }

    @UsedFromNativeCode
    private static String[] listAssetContent(AssetManager assetManager, String str) {
        ArrayList arrayList = new ArrayList();
        try {
            String[] list = assetManager.list(str);
            if (list != null) {
                for (String str2 : list) {
                    try {
                        String[] list2 = assetManager.list(str.isEmpty() ? str2 : str + "/" + str2);
                        if (list2 != null && list2.length > 0) {
                            str2 = str2 + "/";
                        }
                        arrayList.add(str2);
                    } catch (Exception e2) {
                        e2.printStackTrace();
                    }
                }
            }
        } catch (Exception e3) {
            e3.printStackTrace();
        }
        return (String[]) arrayList.toArray(new String[0]);
    }

    public static void notifyAppStateDetailsChanged(ApplicationStateDetails applicationStateDetails) {
        synchronized (m_appStateListenersLock) {
            try {
                Iterator<AppStateDetailsListener> it = m_appStateListeners.iterator();
                while (it.hasNext()) {
                    it.next().onAppStateDetailsChanged(applicationStateDetails);
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @UsedFromNativeCode
    public static void notifyNativePluginIntegrationReady(boolean z2) {
        ApplicationStateDetails applicationStateDetails = m_stateDetails;
        applicationStateDetails.nativePluginIntegrationReady = z2;
        notifyNativePluginIntegrationReadyChanged(z2);
        notifyAppStateDetailsChanged(applicationStateDetails);
        String str = Os.getenv("QT_ANDROID_BACKGROUND_ACTIONS_QUEUE_SIZE");
        if (str != null) {
            try {
                m_backgroundActionsTracker.setMaxAllowedActions(Integer.parseInt(str));
            } catch (NumberFormatException unused) {
            }
        }
    }

    public static void notifyNativePluginIntegrationReadyChanged(boolean z2) {
        synchronized (m_appStateListenersLock) {
            try {
                Iterator<AppStateDetailsListener> it = m_appStateListeners.iterator();
                while (it.hasNext()) {
                    it.next().onNativePluginIntegrationReadyChanged(z2);
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    public static native void onActivityResult(int i2, int i3, Intent intent);

    public static native IBinder onBind(Intent intent);

    public static native boolean onContextItemSelected(int i2, boolean z2);

    public static native void onContextMenuClosed(Menu menu);

    public static native void onCreateContextMenu(ContextMenu contextMenu);

    public static native void onNewIntent(Intent intent);

    public static native boolean onOptionsItemSelected(int i2, boolean z2);

    public static native void onOptionsMenuClosed(Menu menu);

    public static native boolean onPrepareOptionsMenu(Menu menu);

    @UsedFromNativeCode
    public static boolean openURL(Context context, String str, String str2) {
        Uri uriWithValidPermission = getUriWithValidPermission(context, str, "r");
        if (uriWithValidPermission == null) {
            getCurrentMethodNameLog();
            return false;
        }
        try {
            Intent intent = new Intent("android.intent.action.VIEW", uriWithValidPermission);
            intent.addFlags(1);
            if (!str2.isEmpty()) {
                intent.setDataAndType(uriWithValidPermission, str2);
            }
            Activity activity = activity();
            if (activity == null) {
                return false;
            }
            activity.startActivity(intent);
            return true;
        } catch (Exception e2) {
            getCurrentMethodNameLog();
            e2.toString();
            return false;
        }
    }

    public static void quitApp() {
        runAction(new D(2));
    }

    public static void quitQt() {
        runAction(new D(1));
    }

    public static native void quitQtAndroidPlugin();

    public static native void quitQtCoreApplication();

    public static void registerAppStateListener(AppStateDetailsListener appStateDetailsListener) {
        synchronized (m_appStateListenersLock) {
            try {
                ArrayList<AppStateDetailsListener> arrayList = m_appStateListeners;
                if (!arrayList.contains(appStateDetailsListener)) {
                    arrayList.add(appStateDetailsListener);
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    public static void runAction(Runnable runnable) {
        runAction(runnable, true);
    }

    public static native void runPendingCppRunnables();

    @UsedFromNativeCode
    private static void runPendingCppRunnablesOnAndroidThread() {
        synchronized (m_mainActivityMutex) {
            try {
                if (!isActivityValid()) {
                    Looper mainLooper = Looper.getMainLooper();
                    if (mainLooper.getThread().equals(Thread.currentThread())) {
                        runPendingCppRunnablesRunnable.run();
                    } else {
                        new Handler(mainLooper).post(runPendingCppRunnablesRunnable);
                    }
                } else if (m_stateDetails.state == 4) {
                    m_activity.get().runOnUiThread(runPendingCppRunnablesRunnable);
                } else {
                    runAction(runPendingCppRunnablesRunnable);
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    public static native void sendRequestPermissionsResult(int i2, int[] iArr);

    @UsedFromNativeCode
    public static Service service() {
        Service service;
        synchronized (m_mainActivityMutex) {
            try {
                WeakReference<Service> weakReference = m_service;
                service = weakReference != null ? weakReference.get() : null;
            } catch (Throwable th) {
                throw th;
            }
        }
        return service;
    }

    public static void setActivity(Activity activity) {
        synchronized (m_mainActivityMutex) {
            m_activity = new WeakReference<>(activity);
            try {
                if (m_stateDetails.isStarted) {
                    updateNativeActivity();
                }
            } catch (UnsatisfiedLinkError unused) {
            }
        }
    }

    public static void setApplicationState(int i2) {
        ApplicationStateDetails applicationStateDetails;
        synchronized (m_mainActivityMutex) {
            try {
                applicationStateDetails = m_stateDetails;
                applicationStateDetails.state = i2;
                if (i2 == 4) {
                    m_backgroundActionsTracker.processActions();
                }
            } catch (Throwable th) {
                throw th;
            }
        }
        updateApplicationState(i2);
        notifyAppStateDetailsChanged(applicationStateDetails);
    }

    public static void setClassLoader(ClassLoader classLoader) {
        m_classLoader = classLoader;
    }

    public static void setService(Service service) {
        synchronized (m_mainActivityMutex) {
            m_service = new WeakReference<>(service);
        }
    }

    public static void setStarted(boolean z2) {
        ApplicationStateDetails applicationStateDetails = m_stateDetails;
        applicationStateDetails.isStarted = z2;
        notifyAppStateDetailsChanged(applicationStateDetails);
    }

    @UsedFromNativeCode
    private static void setViewVisibility(View view, boolean z2) {
        runAction(new J(view, z2, 1));
    }

    public static void startApplication(String str, String str2) {
        ApplicationStateDetails applicationStateDetails = m_stateDetails;
        if (applicationStateDetails.isStarted) {
            return;
        }
        QtThread qtThread = getQtThread();
        qtThread.run(new RunnableC0025l(str2, str, 11));
        qtThread.post(new D(3));
        waitForServiceSetup();
        applicationStateDetails.isStarted = true;
        notifyAppStateDetailsChanged(applicationStateDetails);
    }

    public static native boolean startQtAndroidPlugin(String str);

    public static native void startQtApplication();

    public static native void terminateQt();

    public static void unregisterAppStateListener(AppStateDetailsListener appStateDetailsListener) {
        synchronized (m_appStateListenersLock) {
            m_appStateListeners.remove(appStateDetailsListener);
        }
    }

    public static native void updateApplicationState(int i2);

    public static native void updateLocale();

    public static native boolean updateNativeActivity();

    public static native void waitForServiceSetup();

    /* JADX WARN: Code duplicated, block: B:11:0x0018  */
    public static void runAction(Runnable runnable, boolean z2) {
        boolean z3;
        synchronized (m_mainActivityMutex) {
            try {
                Handler handler = new Handler(Looper.getMainLooper());
                if (z2) {
                    int i2 = m_stateDetails.state;
                    if (i2 != 0) {
                        z3 = true;
                        if (i2 == 1) {
                            z3 = false;
                        }
                    } else {
                        z3 = false;
                    }
                    if (((!isActivityValid() || !z3) && !isServiceValid()) || !handler.post(runnable)) {
                        m_backgroundActionsTracker.enqueue(runnable);
                    }
                } else {
                    handler.post(runnable);
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }
}
