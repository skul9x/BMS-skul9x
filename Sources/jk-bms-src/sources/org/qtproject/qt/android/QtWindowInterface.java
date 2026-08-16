package org.qtproject.qt.android;

/* JADX INFO: loaded from: classes.dex */
@UsedFromNativeCode
interface QtWindowInterface {
    void addTopLevelWindow(QtWindow qtWindow);

    void bringChildToBack(int i2);

    void bringChildToFront(int i2);

    void removeTopLevelWindow(int i2);

    void setSystemUiVisibility(boolean z2, boolean z3);
}
