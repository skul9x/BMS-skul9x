package org.qtproject.qt.android;

import android.app.Activity;
import android.app.Application;
import android.content.res.Resources;
import android.os.Build;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.widget.PopupMenu;
import java.util.HashSet;
import java.util.Objects;

/* JADX INFO: loaded from: classes.dex */
class QtEmbeddedDelegate extends QtActivityDelegateBase implements QtNative.AppStateDetailsListener, QtEmbeddedViewInterface, QtWindowInterface, QtMenuInterface {
    private static final String QtTAG = "QtEmbeddedDelegate";
    private boolean m_backendsRegistered;
    private QtNative.ApplicationStateDetails m_stateDetails;
    private final HashSet<QtView> m_views;

    public QtEmbeddedDelegate(Activity activity) {
        super(activity);
        this.m_views = new HashSet<>();
        this.m_backendsRegistered = false;
        this.m_stateDetails = QtNative.getStateDetails();
        QtNative.registerAppStateListener(this);
        this.m_activity.getApplication().registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() { // from class: org.qtproject.qt.android.QtEmbeddedDelegate.1
            @Override // android.app.Application.ActivityLifecycleCallbacks
            public void onActivityCreated(Activity activity2, Bundle bundle) {
            }

            @Override // android.app.Application.ActivityLifecycleCallbacks
            public void onActivityDestroyed(Activity activity2) {
                QtEmbeddedDelegate qtEmbeddedDelegate = QtEmbeddedDelegate.this;
                if (qtEmbeddedDelegate.m_activity == activity2 && qtEmbeddedDelegate.m_stateDetails.isStarted && !activity2.isChangingConfigurations()) {
                    QtEmbeddedDelegate.this.m_activity.getApplication().unregisterActivityLifecycleCallbacks(this);
                    QtNative.unregisterAppStateListener(QtEmbeddedDelegate.this);
                    QtEmbeddedViewInterfaceFactory.remove(QtEmbeddedDelegate.this.m_activity);
                    QtNative.quitQt();
                    QtNative.setActivity(null);
                }
            }

            @Override // android.app.Application.ActivityLifecycleCallbacks
            public void onActivityPaused(Activity activity2) {
                QtEmbeddedDelegate qtEmbeddedDelegate = QtEmbeddedDelegate.this;
                if (qtEmbeddedDelegate.m_activity == activity2 && qtEmbeddedDelegate.m_stateDetails.isStarted) {
                    if (Build.VERSION.SDK_INT < 24 || !activity2.isInMultiWindowMode()) {
                        QtNative.setApplicationState(2);
                    }
                }
            }

            @Override // android.app.Application.ActivityLifecycleCallbacks
            public void onActivityResumed(Activity activity2) {
                QtEmbeddedDelegate qtEmbeddedDelegate = QtEmbeddedDelegate.this;
                if (qtEmbeddedDelegate.m_activity == activity2 && qtEmbeddedDelegate.m_stateDetails.isStarted) {
                    QtNative.setApplicationState(4);
                    QtWindow.updateWindows();
                }
            }

            @Override // android.app.Application.ActivityLifecycleCallbacks
            public void onActivitySaveInstanceState(Activity activity2, Bundle bundle) {
            }

            @Override // android.app.Application.ActivityLifecycleCallbacks
            public void onActivityStarted(Activity activity2) {
            }

            @Override // android.app.Application.ActivityLifecycleCallbacks
            public void onActivityStopped(Activity activity2) {
                QtEmbeddedDelegate qtEmbeddedDelegate = QtEmbeddedDelegate.this;
                if (qtEmbeddedDelegate.m_activity == activity2 && qtEmbeddedDelegate.m_stateDetails.isStarted) {
                    QtNative.setApplicationState(0);
                }
            }
        });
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
        this.m_displayManager.initDisplayProperties();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$openContextMenu$2(PopupMenu popupMenu) {
        this.m_activity.onContextMenuClosed(popupMenu.getMenu());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$openContextMenu$3(QtEditText qtEditText) {
        PopupMenu popupMenu = new PopupMenu(this.m_activity, qtEditText);
        QtNative.fillContextMenu(popupMenu.getMenu());
        Activity activity = this.m_activity;
        Objects.requireNonNull(activity);
        popupMenu.setOnMenuItemClickListener(new C0026m(activity));
        popupMenu.setOnDismissListener(new C0027n(this, 1));
        popupMenu.show();
    }

    @Override // org.qtproject.qt.android.QtWindowInterface
    public final /* synthetic */ void addTopLevelWindow(QtWindow qtWindow) {
        N.a(this, qtWindow);
    }

    @Override // org.qtproject.qt.android.QtEmbeddedViewInterface
    public void addView(QtView qtView) {
        if (this.m_views.add(qtView)) {
            QtNative.runAction(new RunnableC0025l(this, qtView, 1));
        }
    }

    @Override // org.qtproject.qt.android.QtWindowInterface
    public final /* synthetic */ void bringChildToBack(int i2) {
        N.b(this, i2);
    }

    @Override // org.qtproject.qt.android.QtWindowInterface
    public final /* synthetic */ void bringChildToFront(int i2) {
        N.c(this, i2);
    }

    @Override // org.qtproject.qt.android.QtMenuInterface
    public void closeContextMenu() {
        Activity activity = this.m_activity;
        Objects.requireNonNull(activity);
        QtNative.runAction(new G(activity, 1));
    }

    @Override // org.qtproject.qt.android.QtNative.AppStateDetailsListener
    public void onAppStateDetailsChanged(QtNative.ApplicationStateDetails applicationStateDetails) {
        synchronized (this) {
            try {
                this.m_stateDetails = applicationStateDetails;
                boolean z2 = applicationStateDetails.isStarted;
                if (!z2 || this.m_backendsRegistered) {
                    if (!z2 && this.m_backendsRegistered) {
                        this.m_backendsRegistered = false;
                        if (BackendRegister.isNull()) {
                            return;
                        }
                        BackendRegister.unregisterBackend(QtWindowInterface.class);
                        BackendRegister.unregisterBackend(QtMenuInterface.class);
                        BackendRegister.unregisterBackend(QtInputInterface.class);
                    }
                } else {
                    if (BackendRegister.isNull()) {
                        return;
                    }
                    this.m_backendsRegistered = true;
                    BackendRegister.registerBackend(QtWindowInterface.class, this);
                    BackendRegister.registerBackend(QtMenuInterface.class, this);
                    BackendRegister.registerBackend(QtInputInterface.class, this.m_inputDelegate);
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // org.qtproject.qt.android.QtNative.AppStateDetailsListener
    public void onNativePluginIntegrationReadyChanged(boolean z2) {
        if (z2) {
            QtNative.runAction(new v(this, 1));
        }
    }

    @Override // org.qtproject.qt.android.QtMenuInterface
    public void openContextMenu(int i2, int i3, int i4, int i5) {
        QtEditText currentQtEditText = this.m_inputDelegate.getCurrentQtEditText();
        if (currentQtEditText == null) {
            return;
        }
        currentQtEditText.postDelayed(new RunnableC0025l(this, currentQtEditText, 2), 100L);
    }

    @Override // org.qtproject.qt.android.QtMenuInterface
    public void openOptionsMenu() {
        Activity activity = this.m_activity;
        Objects.requireNonNull(activity);
        QtNative.runAction(new G(activity, 3));
    }

    @Override // org.qtproject.qt.android.QtWindowInterface
    public final /* synthetic */ void removeTopLevelWindow(int i2) {
        N.d(this, i2);
    }

    @Override // org.qtproject.qt.android.QtEmbeddedViewInterface
    public void removeView(QtView qtView) {
        this.m_views.remove(qtView);
    }

    @Override // org.qtproject.qt.android.QtMenuInterface
    public void resetOptionsMenu() {
        Activity activity = this.m_activity;
        Objects.requireNonNull(activity);
        QtNative.runAction(new G(activity, 2));
    }

    @Override // org.qtproject.qt.android.QtWindowInterface
    public final /* synthetic */ void setSystemUiVisibility(boolean z2, boolean z3) {
        N.e(this, z2, z3);
    }

    @Override // org.qtproject.qt.android.QtActivityDelegateBase
    public void startNativeApplicationImpl(String str, String str2) {
        QtNative.startApplication(str, str2);
    }

    @Override // org.qtproject.qt.android.QtEmbeddedViewInterface
    public void startQtApplication(String str, String str2) {
        super.startNativeApplication(str, str2);
    }
}
