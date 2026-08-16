package org.qtproject.qt.android;

import android.app.Service;
import android.content.ContextWrapper;

/* JADX INFO: loaded from: classes.dex */
class QtServiceLoader extends QtLoader {
    public QtServiceLoader(Service service) {
        super(new ContextWrapper(service));
        extractContextMetaData(service);
    }

    public static QtServiceLoader getServiceLoader(Service service) {
        if (QtLoader.m_instance == null) {
            QtLoader.m_instance = new QtServiceLoader(service);
        }
        return (QtServiceLoader) QtLoader.m_instance;
    }
}
