package org.qtproject.qt.android;

import android.app.Activity;

/* JADX INFO: loaded from: classes.dex */
@UsedFromNativeCode
interface QtInputInterface {
    QtInputConnection.QtInputConnectionListener getInputConnectionListener();

    int getSelectionHandleWidth();

    void hideSoftwareKeyboard();

    boolean isSoftwareKeyboardVisible();

    void resetSoftwareKeyboard();

    void showSoftwareKeyboard(Activity activity, int i2, int i3, int i4, int i5, int i6, int i7);

    void updateHandles(int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, boolean z2);

    void updateSelection(int i2, int i3, int i4, int i5);
}
