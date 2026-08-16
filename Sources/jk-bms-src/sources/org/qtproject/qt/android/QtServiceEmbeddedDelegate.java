package org.qtproject.qt.android;

import android.app.Service;
import android.content.res.Resources;
import android.util.DisplayMetrics;
import java.util.HashSet;

/* JADX INFO: loaded from: classes.dex */
class QtServiceEmbeddedDelegate implements QtEmbeddedViewInterface, QtNative.AppStateDetailsListener {
    private final Service m_service;
    private final HashSet<QtView> m_views = new HashSet<>();

    public QtServiceEmbeddedDelegate(Service service) {
        this.m_service = service;
        QtNative.registerAppStateListener(this);
        QtNative.setService(service);
    }

    private void cleanup() {
        QtNative.setApplicationState(0);
        QtNative.unregisterAppStateListener(this);
        QtEmbeddedViewInterfaceFactory.remove(this.m_service);
        QtNative.terminateQt();
        QtNative.setService(null);
        QtNative.getQtThread().exit();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: renamed from: createRootWindow, reason: merged with bridge method [inline-methods] */
    public void lambda$addView$1(QtView qtView) {
        if (this.m_views.contains(qtView)) {
            QtView.createRootWindow(qtView, qtView.getLeft(), qtView.getTop(), qtView.getWidth(), qtView.getHeight());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onNativePluginIntegrationReadyChanged$0() {
        DisplayMetrics displayMetrics = Resources.getSystem().getDisplayMetrics();
        QtDisplayManager.handleLayoutSizeChanged(displayMetrics.widthPixels, displayMetrics.heightPixels);
        QtDisplayManager.updateRefreshRate(this.m_service);
        QtDisplayManager.handleScreenDensityChanged(displayMetrics.density);
    }

    @Override // org.qtproject.qt.android.QtEmbeddedViewInterface
    public void addView(QtView qtView) {
        if (this.m_views.add(qtView)) {
            QtNative.runAction(new RunnableC0025l(this, qtView, 3));
        }
    }

    @Override // org.qtproject.qt.android.QtNative.AppStateDetailsListener
    public final /* synthetic */ void onAppStateDetailsChanged(QtNative.ApplicationStateDetails applicationStateDetails) {
        E.a(this, applicationStateDetails);
    }

    @Override // org.qtproject.qt.android.QtNative.AppStateDetailsListener
    public void onNativePluginIntegrationReadyChanged(boolean z2) {
        synchronized (this) {
            if (z2) {
                try {
                    QtNative.runAction(new v(this, 2));
                } catch (Throwable th) {
                    throw th;
                }
            }
        }
    }

    @Override // org.qtproject.qt.android.QtEmbeddedViewInterface
    public void removeView(QtView qtView) {
        this.m_views.remove(qtView);
        if (this.m_views.isEmpty()) {
            cleanup();
        }
    }

    @Override // org.qtproject.qt.android.QtEmbeddedViewInterface
    public void startQtApplication(String str, String str2) {
        QtNative.startApplication(str, str2);
    }
}
