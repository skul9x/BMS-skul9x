package org.qtproject.qt.android;

/* JADX INFO: loaded from: classes.dex */
@UsedFromNativeCode
interface QtAccessibilityInterface {
    void notifyAnnouncementEvent(int i2, String str);

    void notifyDescriptionOrNameChanged(int i2, String str);

    void notifyLocationChange(int i2);

    void notifyObjectFocus(int i2);

    void notifyObjectHide(int i2, int i3);

    void notifyObjectShow(int i2);

    void notifyScrolledEvent(int i2);

    void notifyValueChanged(int i2, String str);
}
