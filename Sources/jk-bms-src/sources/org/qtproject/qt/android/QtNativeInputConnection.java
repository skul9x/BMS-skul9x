package org.qtproject.qt.android;

/* JADX INFO: loaded from: classes.dex */
class QtNativeInputConnection {
    public static native boolean beginBatchEdit();

    public static native boolean commitCompletion(String str, int i2);

    public static native boolean commitText(String str, int i2);

    public static native boolean copy();

    public static native boolean copyURL();

    public static native boolean cut();

    public static native boolean deleteSurroundingText(int i2, int i3);

    public static native boolean endBatchEdit();

    public static native boolean finishComposingText();

    public static native boolean fullscreenMode();

    public static native int getCursorCapsMode(int i2);

    public static native QtExtractedText getExtractedText(int i2, int i3, int i4);

    public static native String getSelectedText(int i2);

    public static native String getTextAfterCursor(int i2, int i3);

    public static native String getTextBeforeCursor(int i2, int i3);

    public static native boolean paste();

    public static native boolean replaceText(int i2, int i3, String str, int i4);

    public static native void reportFullscreenMode(boolean z2);

    public static native boolean selectAll();

    public static native boolean setComposingRegion(int i2, int i3);

    public static native boolean setComposingText(String str, int i2);

    public static native boolean setSelection(int i2, int i3);

    public static native boolean updateCursorPosition();
}
