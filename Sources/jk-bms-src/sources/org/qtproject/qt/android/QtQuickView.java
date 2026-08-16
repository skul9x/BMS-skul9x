package org.qtproject.qt.android;

import android.content.Context;
import java.lang.ref.WeakReference;
import java.security.InvalidParameterException;

/* JADX INFO: loaded from: classes.dex */
public class QtQuickView extends QtView {
    private static final String TAG = "QtQuickView";
    private boolean m_hasQueuedStatus;
    private QtQmlStatus m_lastStatus;
    private WeakReference<QtQuickViewContent> m_loadedComponent;
    private String[] m_qmlImportPaths;
    private String m_qmlUri;
    private QtQmlStatusChangeListener m_statusChangeListener;

    public QtQuickView(Context context, String str, String str2) {
        this(context, str, str2, null);
    }

    private void handleStatusChange(int i2) {
        try {
            this.m_lastStatus = QtQmlStatus.fromInt(i2);
        } catch (IllegalArgumentException e2) {
            this.m_lastStatus = QtQmlStatus.NULL;
            e2.printStackTrace();
        }
        if (this.m_statusChangeListener == null) {
            this.m_hasQueuedStatus = true;
        } else {
            sendStatusChanged(this.m_lastStatus);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$sendStatusChanged$0(QtQmlStatus qtQmlStatus) {
        if (this.m_statusChangeListener != null) {
            WeakReference<QtQuickViewContent> weakReference = this.m_loadedComponent;
            QtQuickViewContent qtQuickViewContent = weakReference != null ? weakReference.get() : null;
            if (qtQuickViewContent == null) {
                this.m_statusChangeListener.onStatusChanged(qtQmlStatus);
            } else {
                this.m_statusChangeListener.onStatusChanged(qtQmlStatus, qtQuickViewContent);
            }
        }
    }

    private void sendStatusChanged(QtQmlStatus qtQmlStatus) {
        QtNative.runAction(new RunnableC0025l(this, qtQmlStatus, 12));
    }

    public native int addRootObjectSignalListener(long j2, String str, Class<?>[] clsArr, Object obj);

    /* JADX WARN: Multi-variable type inference failed */
    public <T> int connectSignalListener(String str, Class<T> cls, QtSignalListener<T> qtSignalListener) {
        return connectSignalListener(str, (Class<?>[]) new Class[]{cls}, qtSignalListener);
    }

    public native void createQuickView(String str, int i2, int i3, long j2, long j3, String[] strArr);

    @Override // org.qtproject.qt.android.QtView
    public void createWindow(long j2) {
        createQuickView(this.m_qmlUri, getWidth(), getHeight(), j2, getWindowReference(), this.m_qmlImportPaths);
    }

    public boolean disconnectSignalListener(int i2) {
        return removeRootObjectSignalListener(getWindowReference(), i2);
    }

    public <T> T getProperty(String str) {
        return (T) getRootObjectProperty(getWindowReference(), str);
    }

    public native Object getRootObjectProperty(long j2, String str);

    public QtQmlStatus getStatus() {
        return this.m_lastStatus;
    }

    public <T extends QtQuickViewContent> void loadContent(T t2, String[] strArr) {
        String libraryName = t2.getLibraryName();
        String filePath = t2.getFilePath();
        if (libraryName == null || libraryName.isEmpty()) {
            throw new InvalidParameterException("QtQuickViewContent: return value of getLibraryName() may not be empty or null");
        }
        if (filePath == null || filePath.isEmpty()) {
            throw new InvalidParameterException("QtQuickViewContent: return value of getFilePath() may not be empty or null");
        }
        this.m_qmlUri = filePath;
        this.m_qmlImportPaths = strArr;
        WeakReference<QtQuickViewContent> weakReference = this.m_loadedComponent;
        if (weakReference != null) {
            weakReference.clear();
        }
        this.m_loadedComponent = new WeakReference<>(t2);
        t2.detachView();
        t2.attachView(this);
        if (getWindowReference() == 0) {
            loadQtLibraries(libraryName);
        } else {
            createQuickView(this.m_qmlUri, getWidth(), getHeight(), 0L, getWindowReference(), this.m_qmlImportPaths);
        }
    }

    @Override // org.qtproject.qt.android.QtView, org.qtproject.qt.android.QtNative.AppStateDetailsListener
    public /* bridge */ /* synthetic */ void onAppStateDetailsChanged(QtNative.ApplicationStateDetails applicationStateDetails) {
        super.onAppStateDetailsChanged(applicationStateDetails);
    }

    @Override // org.qtproject.qt.android.QtView, android.view.ViewGroup, android.view.View
    public /* bridge */ /* synthetic */ void onLayout(boolean z2, int i2, int i3, int i4, int i5) {
        super.onLayout(z2, i2, i3, i4, i5);
    }

    public native boolean removeRootObjectSignalListener(long j2, int i2);

    public void setProperty(String str, Object obj) {
        setRootObjectProperty(getWindowReference(), str, obj);
    }

    public native void setRootObjectProperty(long j2, String str, Object obj);

    public void setStatusChangeListener(QtQmlStatusChangeListener qtQmlStatusChangeListener) {
        this.m_statusChangeListener = qtQmlStatusChangeListener;
        if (this.m_hasQueuedStatus) {
            sendStatusChanged(this.m_lastStatus);
            this.m_hasQueuedStatus = false;
        }
    }

    public QtQuickView(Context context, String str, String str2, String[] strArr) {
        super(context, str2);
        this.m_qmlImportPaths = null;
        this.m_statusChangeListener = null;
        this.m_lastStatus = QtQmlStatus.NULL;
        this.m_hasQueuedStatus = false;
        if (str == null || str.isEmpty()) {
            throw new InvalidParameterException("QtQuickView: argument 'qmlUri' may not be empty or null");
        }
        this.m_qmlUri = str;
        this.m_qmlImportPaths = strArr;
    }

    public int connectSignalListener(String str, Class<?>[] clsArr, Object obj) {
        return addRootObjectSignalListener(getWindowReference(), str, clsArr, obj);
    }

    public QtQuickView(Context context) {
        super(context);
        this.m_qmlImportPaths = null;
        this.m_statusChangeListener = null;
        this.m_lastStatus = QtQmlStatus.NULL;
        this.m_hasQueuedStatus = false;
    }

    public <T extends QtQuickViewContent> void loadContent(T t2) {
        loadContent(t2, null);
    }
}
