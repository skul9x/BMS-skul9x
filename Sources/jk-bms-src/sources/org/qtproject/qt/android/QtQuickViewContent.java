package org.qtproject.qt.android;

import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;

/* JADX INFO: loaded from: classes.dex */
public abstract class QtQuickViewContent {
    private static final String TAG = "QtQuickViewContent";
    private WeakReference<QtQuickView> m_viewReference;
    private QtQmlStatusChangeListener m_statusChangeListener = null;
    private HashSet<Integer> m_signalListenerIds = new HashSet<>();

    public void attachView(QtQuickView qtQuickView) {
        this.m_viewReference = new WeakReference<>(qtQuickView);
        if (qtQuickView != null) {
            qtQuickView.setStatusChangeListener(this.m_statusChangeListener);
        }
    }

    public HashMap<String, Object> attributes() {
        return new HashMap<>();
    }

    /* JADX WARN: Multi-variable type inference failed */
    public <T> int connectSignalListener(String str, Class<T> cls, QtSignalListener<T> qtSignalListener) {
        return connectSignalListener(str, (Class<?>[]) new Class[]{cls}, qtSignalListener);
    }

    public void detachView() {
        QtQuickView quickView = getQuickView();
        if (quickView != null) {
            Iterator<Integer> it = this.m_signalListenerIds.iterator();
            while (it.hasNext()) {
                quickView.disconnectSignalListener(it.next().intValue());
            }
            quickView.setStatusChangeListener(null);
            this.m_viewReference.clear();
            QtQmlStatusChangeListener qtQmlStatusChangeListener = this.m_statusChangeListener;
            if (qtQmlStatusChangeListener != null) {
                qtQmlStatusChangeListener.onStatusChanged(QtQmlStatus.NULL);
            }
        }
    }

    public boolean disconnectSignalListener(int i2) {
        QtQuickView quickView = getQuickView();
        if (quickView == null) {
            return false;
        }
        this.m_signalListenerIds.remove(Integer.valueOf(i2));
        return quickView.disconnectSignalListener(i2);
    }

    public abstract String getFilePath();

    public abstract String getLibraryName();

    public abstract String getModuleName();

    public <T> T getProperty(String str) {
        QtQuickView quickView = getQuickView();
        if (quickView == null) {
            return null;
        }
        return (T) quickView.getProperty(str);
    }

    public QtQuickView getQuickView() {
        WeakReference<QtQuickView> weakReference = this.m_viewReference;
        if (weakReference != null) {
            return weakReference.get();
        }
        return null;
    }

    public boolean isViewAttached() {
        return getQuickView() != null;
    }

    public void setProperty(String str, Object obj) {
        QtQuickView quickView = getQuickView();
        if (quickView == null) {
            return;
        }
        quickView.setProperty(str, obj);
    }

    public void setStatusChangeListener(QtQmlStatusChangeListener qtQmlStatusChangeListener) {
        this.m_statusChangeListener = qtQmlStatusChangeListener;
        QtQuickView quickView = getQuickView();
        if (quickView != null) {
            quickView.setStatusChangeListener(qtQmlStatusChangeListener);
        }
    }

    public int connectSignalListener(String str, Class<?>[] clsArr, Object obj) {
        QtQuickView quickView = getQuickView();
        if (quickView == null) {
            return -1;
        }
        int iConnectSignalListener = quickView.connectSignalListener(str, clsArr, obj);
        this.m_signalListenerIds.add(Integer.valueOf(iConnectSignalListener));
        return iConnectSignalListener;
    }
}
