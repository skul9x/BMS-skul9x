package org.qtproject.qt.android;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;

/* JADX INFO: loaded from: classes.dex */
class QtRootLayout extends QtLayout {
    public QtRootLayout(Context context) {
        super(context);
    }

    @Override // android.view.View
    public void onConfigurationChanged(Configuration configuration) {
        Activity activity = (Activity) getContext();
        if (activity == null) {
            return;
        }
        QtNative.runAction(new G(activity, 0));
    }

    @Override // android.view.View
    public void onSizeChanged(int i2, int i3, int i4, int i5) {
        if (((Activity) getContext()) != null) {
            if (i2 == i4 && i3 == i5) {
                return;
            }
            QtDisplayManager.handleLayoutSizeChanged(i2, i3);
        }
    }
}
