package org.qtproject.qt.android;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import java.security.InvalidParameterException;
import java.util.Objects;

/* JADX INFO: loaded from: classes.dex */
abstract class QtView extends ViewGroup implements QtNative.AppStateDetailsListener {
    private static final String TAG = "QtView";
    private long m_parentWindowReference;
    private final QtEmbeddedViewInterface m_viewInterface;
    private QtWindow m_window;
    private QtWindowListener m_windowListener;
    private long m_windowReference;

    public interface QtWindowListener {
        void onQtWindowLoaded();
    }

    public QtView(Context context) {
        super(context);
        QtNative.registerAppStateListener(this);
        this.m_viewInterface = QtEmbeddedViewInterfaceFactory.create(context);
        addOnLayoutChangeListener(new H(this, 0));
        if (getId() == -1) {
            setId(View.generateViewId());
        }
    }

    public static native void createRootWindow(View view, int i2, int i3, int i4, int i5);

    public static native void deleteWindow(long j2);

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$addQtWindow$1(QtWindow qtWindow) {
        this.m_window = qtWindow;
        qtWindow.setLayoutParams(new ViewGroup.LayoutParams(-1, -1));
        addView(this.m_window, 0);
        setWindowVisible(true);
        QtWindowListener qtWindowListener = this.m_windowListener;
        if (qtWindowListener != null) {
            qtWindowListener.onQtWindowLoaded();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$new$0(View view, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9) {
        long j2 = this.m_windowReference;
        if (j2 != 0) {
            int i10 = i9 - i7;
            int i11 = i4 - i2;
            int i12 = i5 - i3;
            if (i8 - i6 == i11 && i10 == i12 && i2 == i6 && i3 == i7) {
                return;
            }
            resizeWindow(j2, i2, i3, i11, i12);
        }
    }

    private static native void resizeWindow(long j2, int i2, int i3, int i4, int i5);

    private static native void setWindowVisible(long j2, boolean z2);

    public void addQtWindow(QtWindow qtWindow, long j2, long j3) {
        setWindowReference(j2);
        this.m_parentWindowReference = j3;
        new Handler(Looper.getMainLooper()).post(new RunnableC0025l(this, qtWindow, 5));
    }

    public abstract void createWindow(long j2);

    public void destroyWindow() {
        long j2 = this.m_parentWindowReference;
        if (j2 != 0) {
            deleteWindow(j2);
        }
        this.m_parentWindowReference = 0L;
        setWindowReference(0L);
    }

    public long getParentWindowReference() {
        return this.m_parentWindowReference;
    }

    public QtWindow getQtWindow() {
        return this.m_window;
    }

    public QtEmbeddedViewInterface getViewInterface() {
        return this.m_viewInterface;
    }

    public QtWindowListener getWindowListener() {
        return this.m_windowListener;
    }

    public long getWindowReference() {
        return this.m_windowReference;
    }

    public void loadQtLibraries(String str) {
        try {
            QtEmbeddedLoader embeddedLoader = QtEmbeddedLoader.getEmbeddedLoader(getContext());
            embeddedLoader.setMainLibraryName(str);
            if (embeddedLoader.loadQtLibraries() == QtLoader.LoadingResult.Failed) {
                QtEmbeddedViewInterfaceFactory.remove(getContext());
            } else {
                this.m_viewInterface.startQtApplication(embeddedLoader.getApplicationParameters(), embeddedLoader.getMainLibraryPath());
            }
        } catch (IllegalArgumentException e2) {
            Objects.requireNonNull(e2.getMessage());
            QtEmbeddedViewInterfaceFactory.remove(getContext());
        }
    }

    public void onAppStateDetailsChanged(QtNative.ApplicationStateDetails applicationStateDetails) {
        ViewGroup viewGroup;
        if (applicationStateDetails.isStarted || (viewGroup = (ViewGroup) getParent()) == null) {
            return;
        }
        viewGroup.removeView(this);
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        this.m_viewInterface.addView(this);
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        destroyWindow();
        this.m_viewInterface.removeView(this);
    }

    @Override // android.view.ViewGroup, android.view.View
    public void onLayout(boolean z2, int i2, int i3, int i4, int i5) {
        QtWindow qtWindow = this.m_window;
        if (qtWindow != null) {
            qtWindow.layout(0, 0, i4 - i2, i5 - i3);
        }
    }

    @Override // android.view.View
    public void onMeasure(int i2, int i3) {
        measureChildren(i2, i3);
        int childCount = getChildCount();
        measureChildren(i2, i3);
        int iMax = 0;
        int iMax2 = 0;
        for (int i4 = 0; i4 < childCount; i4++) {
            View childAt = getChildAt(i4);
            if (childAt.getVisibility() != 8) {
                iMax2 = Math.max(iMax2, childAt.getMeasuredWidth());
                iMax = Math.max(iMax, childAt.getMeasuredHeight());
            }
        }
        setMeasuredDimension(View.resolveSize(Math.max(iMax2, getSuggestedMinimumWidth()), i2), View.resolveSize(Math.max(iMax, getSuggestedMinimumHeight()), i3));
    }

    @Override // org.qtproject.qt.android.QtNative.AppStateDetailsListener
    public final /* synthetic */ void onNativePluginIntegrationReadyChanged(boolean z2) {
        E.b(this, z2);
    }

    public void setParentWindowReference(long j2) {
        this.m_parentWindowReference = j2;
    }

    public void setQtWindow(QtWindow qtWindow) {
        this.m_window = qtWindow;
    }

    public void setQtWindowListener(QtWindowListener qtWindowListener) {
        this.m_windowListener = qtWindowListener;
    }

    public void setWindowListener(QtWindowListener qtWindowListener) {
        this.m_windowListener = qtWindowListener;
    }

    public void setWindowReference(long j2) {
        this.m_windowReference = j2;
    }

    public void setWindowVisible(boolean z2) {
        long j2 = this.m_windowReference;
        if (j2 != 0) {
            setWindowVisible(j2, true);
        }
    }

    public QtView(Context context, String str) {
        this(context);
        if (str != null && !str.isEmpty()) {
            loadQtLibraries(str);
            return;
        }
        throw new InvalidParameterException("QtView: argument 'appLibName' may not be empty or null");
    }
}
