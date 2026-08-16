package org.qtproject.qt.android;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import java.util.Objects;

/* JADX INFO: loaded from: classes.dex */
public class QtServiceBase extends Service {
    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        IBinder iBinderOnBind;
        synchronized (this) {
            iBinderOnBind = QtNative.onBind(intent);
        }
        return iBinderOnBind;
    }

    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
        if (QtNative.getStateDetails().isStarted) {
            return;
        }
        QtNative.setService(this);
        try {
            QtServiceLoader serviceLoader = QtServiceLoader.getServiceLoader(this);
            QtLoader.LoadingResult loadingResultLoadQtLibraries = serviceLoader.loadQtLibraries();
            if (loadingResultLoadQtLibraries == QtLoader.LoadingResult.Succeeded) {
                QtNative.startApplication(serviceLoader.getApplicationParameters(), serviceLoader.getMainLibraryPath());
                QtNative.setApplicationState(1);
            } else if (loadingResultLoadQtLibraries == QtLoader.LoadingResult.Failed) {
                stopSelf();
            }
        } catch (IllegalArgumentException e2) {
            Objects.requireNonNull(e2.getMessage());
            stopSelf();
        }
    }

    @Override // android.app.Service
    public void onDestroy() {
        super.onDestroy();
        QtNative.quitQtCoreApplication();
        QtNative.terminateQt();
        QtNative.setService(null);
        QtNative.getQtThread().exit();
        System.exit(0);
    }
}
