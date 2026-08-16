package org.qtproject.qt.android;

import android.app.Activity;
import android.graphics.Rect;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.ResultReceiver;
import android.text.method.MetaKeyKeyListener;
import android.util.DisplayMetrics;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsAnimation;
import android.view.WindowInsetsAnimation$Callback;
import android.view.inputmethod.InputMethodManager;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
class QtInputDelegate implements QtInputConnection.QtInputConnectionListener, QtInputInterface {
    private static final float KEYBOARD_TO_SCREEN_RATIO = 0.15f;
    private static final String TAG = "QtInputDelegate";
    private static int m_oldX;
    private static int m_oldY;
    private static Boolean m_tabletEventSupported;
    private InputMethodManager m_imm;
    private final KeyboardVisibilityListener m_keyboardVisibilityListener;
    private long m_metaState;
    private QtEditText m_currentEditText = null;
    private boolean m_keyboardTransitionInProgress = false;
    private boolean m_keyboardIsVisible = false;
    private boolean m_isKeyboardHidingAnimationOngoing = false;
    private long m_showHideTimeStamp = System.nanoTime();
    private int m_portraitKeyboardHeight = 0;
    private int m_landscapeKeyboardHeight = 0;
    private int m_probeKeyboardHeightDelayMs = 50;
    private int m_softInputMode = 0;
    private int m_lastChar = 0;
    private boolean m_backKeyPressedSent = false;
    private final ViewTreeObserver.OnGlobalLayoutListener keyboardListener = new ViewTreeObserver.OnGlobalLayoutListener() { // from class: org.qtproject.qt.android.QtInputDelegate.1
        @Override // android.view.ViewTreeObserver.OnGlobalLayoutListener
        public void onGlobalLayout() {
            if (QtInputDelegate.this.isKeyboardHidden()) {
                return;
            }
            QtInputDelegate.this.setKeyboardTransitionInProgress(false);
        }
    };

    public interface KeyboardVisibilityListener {
        void onKeyboardVisibilityChange();
    }

    public QtInputDelegate(KeyboardVisibilityListener keyboardVisibilityListener) {
        this.m_keyboardVisibilityListener = keyboardVisibilityListener;
    }

    public static native boolean dispatchGenericMotionEvent(MotionEvent motionEvent);

    public static native boolean dispatchKeyEvent(KeyEvent keyEvent);

    private static int getAction(int i2, MotionEvent motionEvent) {
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked != 2) {
            if (actionMasked == 0 || (actionMasked == 5 && i2 == motionEvent.getActionIndex())) {
                return 0;
            }
            if (actionMasked != 1) {
                return (actionMasked == 6 && i2 == motionEvent.getActionIndex()) ? 3 : 2;
            }
            return 3;
        }
        int historySize = motionEvent.getHistorySize();
        if (historySize <= 0) {
            return 1;
        }
        float x2 = motionEvent.getX(i2);
        float y = motionEvent.getY(i2);
        for (int i3 = 0; i3 < historySize; i3++) {
            if (motionEvent.getHistoricalX(i2, i3) != x2 || motionEvent.getHistoricalY(i2, i3) != y) {
                return 1;
            }
        }
        return 2;
    }

    public static native void handleLocationChanged(int i2, int i3, int i4);

    public static native boolean isTabletEventSupported();

    public static native void keyDown(int i2, int i3, int i4, boolean z2);

    public static native void keyUp(int i2, int i3, int i4, boolean z2);

    public static native void keyboardGeometryChanged(int i2, int i3, int i4, int i5);

    public static native void keyboardVisibilityChanged(boolean z2);

    private void keyboardVisibilityUpdated(boolean z2) {
        this.m_isKeyboardHidingAnimationOngoing = false;
        keyboardVisibilityChanged(z2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$hideSoftwareKeyboard$6() {
        QtEditText qtEditText;
        InputMethodManager inputMethodManager = this.m_imm;
        if (inputMethodManager == null || (qtEditText = this.m_currentEditText) == null) {
            return;
        }
        if (Build.VERSION.SDK_INT < 30) {
            inputMethodManager.hideSoftInputFromWindow(qtEditText.getWindowToken(), 0, new ResultReceiver(new Handler()) { // from class: org.qtproject.qt.android.QtInputDelegate.4
                @Override // android.os.ResultReceiver
                public void onReceiveResult(int i2, Bundle bundle) {
                    if (i2 != 0) {
                        if (i2 != 1) {
                            if (i2 != 2) {
                                if (i2 != 3) {
                                    return;
                                }
                            }
                        }
                        QtInputDelegate.this.setKeyboardVisibility(false, System.nanoTime());
                        return;
                    }
                    QtInputDelegate.this.setKeyboardVisibility(true, System.nanoTime());
                }
            });
            return;
        }
        Activity activity = QtNative.activity();
        if (activity == null) {
            return;
        }
        activity.getWindow().getInsetsController().hide(WindowInsets.Type.ime());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ WindowInsets lambda$initInputMethodManager$0(View view, WindowInsets windowInsets) {
        WindowInsets windowInsetsOnApplyWindowInsets = view.onApplyWindowInsets(windowInsets);
        if (this.m_keyboardIsVisible != windowInsetsOnApplyWindowInsets.isVisible(WindowInsets.Type.ime())) {
            setKeyboardVisibility_internal(!this.m_keyboardIsVisible, System.nanoTime());
        }
        return windowInsetsOnApplyWindowInsets;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$probeForKeyboardHeight$7(Activity activity, int i2, int i3, int i4, int i5, int i6, int i7) {
        if (this.m_keyboardIsVisible) {
            DisplayMetrics displayMetrics = new DisplayMetrics();
            QtDisplayManager.getDisplay(activity).getMetrics(displayMetrics);
            Rect rect = new Rect();
            activity.getWindow().getDecorView().getWindowVisibleDisplayFrame(rect);
            int i8 = displayMetrics.heightPixels;
            int i9 = rect.bottom;
            if (i8 == i9) {
                int i10 = this.m_probeKeyboardHeightDelayMs;
                if (i10 < 1000) {
                    this.m_probeKeyboardHeightDelayMs = i10 * 2;
                    return;
                }
                return;
            }
            if (displayMetrics.widthPixels > i8) {
                if (this.m_landscapeKeyboardHeight != i9) {
                    this.m_landscapeKeyboardHeight = i9;
                    showSoftwareKeyboard(activity, i2, i3, i4, i5, i6, i7);
                    return;
                }
                return;
            }
            if (this.m_portraitKeyboardHeight != i9) {
                this.m_portraitKeyboardHeight = i9;
                showSoftwareKeyboard(activity, i2, i3, i4, i5, i6, i7);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$resetSoftwareKeyboard$5() {
        QtEditText qtEditText;
        InputMethodManager inputMethodManager = this.m_imm;
        if (inputMethodManager == null || (qtEditText = this.m_currentEditText) == null) {
            return;
        }
        inputMethodManager.restartInput(qtEditText);
        this.m_currentEditText.m_optionsChanged = false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$showSoftwareKeyboard$2(Activity activity, int i2, int i3, int i4, int i5, int i6, int i7) {
        showKeyboard(activity, i2, i3, i4, i5, i6, i7);
        QtEditText qtEditText = this.m_currentEditText;
        if (qtEditText.m_optionsChanged) {
            this.m_imm.restartInput(qtEditText);
            this.m_currentEditText.m_optionsChanged = false;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$showSoftwareKeyboard$3(Activity activity, int i2, int i3, int i4, int i5, int i6, int i7) {
        if (this.m_imm == null || this.m_currentEditText == null || updateSoftInputMode(activity, i2)) {
            return;
        }
        this.m_currentEditText.setEditTextOptions(i3, i4);
        this.m_currentEditText.setLayoutParams(new QtLayout.LayoutParams(i5, i2, i6, i7));
        this.m_currentEditText.requestFocus();
        this.m_currentEditText.postDelayed(new w(this, activity, i6, i7, i5, i2, i4, i3, 1), 15L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$updateHandles$4(int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, boolean z2) {
        QtEditText qtEditText = this.m_currentEditText;
        if (qtEditText != null) {
            qtEditText.updateHandles(i2, i3, i4, i5, i6, i7, i8, i9, z2);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$updateSelection$1(int i2, int i3, int i4, int i5) {
        InputMethodManager inputMethodManager = this.m_imm;
        if (inputMethodManager != null) {
            inputMethodManager.updateSelection(this.m_currentEditText, i2, i3, i4, i5);
        }
    }

    public static native void longPress(int i2, int i3, int i4);

    public static native void mouseDown(int i2, int i3, int i4, int i5);

    public static native void mouseMove(int i2, int i3, int i4, int i5);

    public static native void mouseUp(int i2, int i3, int i4, int i5);

    public static native void mouseWheel(int i2, int i3, int i4, float f2, float f3);

    /* JADX INFO: Access modifiers changed from: private */
    public void probeForKeyboardHeight(Activity activity, int i2, int i3, int i4, int i5, int i6, int i7) {
        QtEditText qtEditText = this.m_currentEditText;
        if (qtEditText == null) {
            return;
        }
        qtEditText.postDelayed(new w(this, activity, i2, i3, i4, i5, i6, i7, 0), this.m_probeKeyboardHeightDelayMs);
    }

    public static boolean sendGenericMotionEvent(MotionEvent motionEvent, int i2) {
        boolean z2 = (motionEvent.getSource() & 2) == 2;
        if ((motionEvent.getAction() & 15) == 0 || !z2) {
            return false;
        }
        return sendMouseEvent(motionEvent, i2);
    }

    public static boolean sendMouseEvent(MotionEvent motionEvent, int i2) {
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked == 0) {
            mouseDown(i2, (int) motionEvent.getX(), (int) motionEvent.getY(), motionEvent.getButtonState());
            m_oldX = (int) motionEvent.getX();
            m_oldY = (int) motionEvent.getY();
        } else if (actionMasked == 1) {
            mouseUp(i2, (int) motionEvent.getX(), (int) motionEvent.getY(), motionEvent.getButtonState());
        } else if (actionMasked == 2 || actionMasked == 7) {
            if (motionEvent.getToolType(0) == 3) {
                mouseMove(i2, (int) motionEvent.getX(), (int) motionEvent.getY(), motionEvent.getButtonState());
            } else {
                int x2 = (int) (motionEvent.getX() - m_oldX);
                int y = (int) (motionEvent.getY() - m_oldY);
                if (Math.abs(x2) > 5 || Math.abs(y) > 5) {
                    mouseMove(i2, (int) motionEvent.getX(), (int) motionEvent.getY(), motionEvent.getButtonState());
                    m_oldX = (int) motionEvent.getX();
                    m_oldY = (int) motionEvent.getY();
                }
            }
        } else {
            if (actionMasked != 8) {
                return false;
            }
            mouseWheel(i2, (int) motionEvent.getX(), (int) motionEvent.getY(), motionEvent.getAxisValue(10), motionEvent.getAxisValue(9));
        }
        return true;
    }

    public static void sendTouchEvent(MotionEvent motionEvent, int i2) {
        int i3;
        if (m_tabletEventSupported == null) {
            m_tabletEventSupported = Boolean.valueOf(isTabletEventSupported());
        }
        int toolType = motionEvent.getToolType(0);
        if (toolType != 2) {
            i3 = toolType != 4 ? 0 : 3;
        } else {
            i3 = 1;
        }
        if (motionEvent.getToolType(0) == 3) {
            sendMouseEvent(motionEvent, i2);
            return;
        }
        if (m_tabletEventSupported.booleanValue() && i3 != 0) {
            tabletEvent(i2, motionEvent.getDeviceId(), motionEvent.getEventTime(), motionEvent.getActionMasked(), i3, motionEvent.getButtonState(), motionEvent.getX(), motionEvent.getY(), motionEvent.getPressure());
            return;
        }
        touchBegin(i2);
        int i4 = 0;
        while (i4 < motionEvent.getPointerCount()) {
            touchAdd(i2, motionEvent.getPointerId(i4), getAction(i4, motionEvent), i4 == 0, (int) motionEvent.getX(i4), (int) motionEvent.getY(i4), motionEvent.getTouchMajor(i4), motionEvent.getTouchMinor(i4), motionEvent.getOrientation(i4), motionEvent.getPressure(i4));
            i4++;
        }
        int action = motionEvent.getAction();
        if (action == 0) {
            touchEnd(i2, 0);
            return;
        }
        if (action == 1) {
            touchEnd(i2, 2);
        } else if (action != 3) {
            touchEnd(i2, 1);
        } else {
            touchCancel(i2);
        }
    }

    public static void sendTrackballEvent(MotionEvent motionEvent, int i2) {
        sendMouseEvent(motionEvent, i2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setKeyboardTransitionInProgress(boolean z2) {
        QtEditText qtEditText;
        if (this.m_keyboardTransitionInProgress == z2 || (qtEditText = this.m_currentEditText) == null) {
            return;
        }
        this.m_keyboardTransitionInProgress = z2;
        ViewTreeObserver viewTreeObserver = qtEditText.getViewTreeObserver();
        if (z2) {
            viewTreeObserver.addOnGlobalLayoutListener(this.keyboardListener);
        } else {
            viewTreeObserver.removeOnGlobalLayoutListener(this.keyboardListener);
        }
    }

    private void setKeyboardVisibility_internal(boolean z2, long j2) {
        if (this.m_showHideTimeStamp > j2) {
            return;
        }
        this.m_showHideTimeStamp = j2;
        if (this.m_keyboardIsVisible == z2) {
            return;
        }
        this.m_keyboardIsVisible = z2;
        keyboardVisibilityUpdated(z2);
        setKeyboardTransitionInProgress(z2);
        if (z2) {
            return;
        }
        this.m_keyboardVisibilityListener.onKeyboardVisibilityChange();
        QtEditText qtEditText = this.m_currentEditText;
        if (qtEditText != null) {
            qtEditText.clearFocus();
        }
    }

    private void showKeyboard(final Activity activity, final int i2, final int i3, final int i4, final int i5, final int i6, final int i7) {
        if (Build.VERSION.SDK_INT >= 30) {
            Window window = activity.getWindow();
            final View decorView = window.getDecorView();
            decorView.setWindowInsetsAnimationCallback(new WindowInsetsAnimation$Callback(1) { // from class: org.qtproject.qt.android.QtInputDelegate.2
                public void onEnd(WindowInsetsAnimation windowInsetsAnimation) {
                    decorView.setWindowInsetsAnimationCallback(null);
                    if ((windowInsetsAnimation.getTypeMask() & WindowInsets.Type.ime()) == 0) {
                        QtNativeInputConnection.updateCursorPosition();
                        if (QtInputDelegate.this.m_softInputMode == 0) {
                            QtInputDelegate.this.probeForKeyboardHeight(activity, i2, i3, i4, i5, i6, i7);
                        }
                    }
                }

                public WindowInsets onProgress(WindowInsets windowInsets, List<WindowInsetsAnimation> list) {
                    return windowInsets;
                }
            });
            window.getInsetsController().show(WindowInsets.Type.ime());
            return;
        }
        InputMethodManager inputMethodManager = this.m_imm;
        if (inputMethodManager == null) {
            return;
        }
        inputMethodManager.showSoftInput(this.m_currentEditText, 0, new ResultReceiver(new Handler()) { // from class: org.qtproject.qt.android.QtInputDelegate.3
            @Override // android.os.ResultReceiver
            public void onReceiveResult(int i8, Bundle bundle) {
                if (i8 != 0) {
                    if (i8 != 1) {
                        if (i8 == 2) {
                            QtNativeInputConnection.updateCursorPosition();
                        } else if (i8 != 3) {
                            return;
                        }
                    }
                    QtInputDelegate.this.setKeyboardVisibility(false, System.nanoTime());
                    return;
                }
                QtInputDelegate.this.setKeyboardVisibility(true, System.nanoTime());
                if (QtInputDelegate.this.m_softInputMode == 0) {
                    QtInputDelegate.this.probeForKeyboardHeight(activity, i2, i3, i4, i5, i6, i7);
                }
            }
        });
    }

    public static native void tabletEvent(int i2, int i3, long j2, int i4, int i5, int i6, float f2, float f3, float f4);

    public static native void touchAdd(int i2, int i3, int i4, boolean z2, int i5, int i6, float f2, float f3, float f4, float f5);

    public static native void touchBegin(int i2);

    public static native void touchCancel(int i2);

    public static native void touchEnd(int i2, int i3);

    private boolean updateSoftInputMode(Activity activity, int i2) {
        int i3;
        DisplayMetrics displayMetrics = new DisplayMetrics();
        QtDisplayManager.getDisplay(activity).getMetrics(displayMetrics);
        int i4 = displayMetrics.widthPixels;
        int i5 = displayMetrics.heightPixels;
        if (i4 < i5) {
            i3 = this.m_portraitKeyboardHeight;
            if (i3 == 0) {
                i3 = (i5 * 3) / 5;
            }
        } else {
            i3 = this.m_landscapeKeyboardHeight;
            if (i3 == 0) {
                i3 = i5 / 3;
            }
        }
        if (this.m_softInputMode != 0) {
            activity.getWindow().setSoftInputMode(this.m_softInputMode);
            return (this.m_softInputMode & 2) != 0;
        }
        if (i2 > i3) {
            activity.getWindow().setSoftInputMode(17);
        } else {
            activity.getWindow().setSoftInputMode(33);
        }
        return false;
    }

    public QtEditText getCurrentQtEditText() {
        return this.m_currentEditText;
    }

    @Override // org.qtproject.qt.android.QtInputInterface
    public QtInputConnection.QtInputConnectionListener getInputConnectionListener() {
        return this;
    }

    @Override // org.qtproject.qt.android.QtInputInterface
    public int getSelectionHandleWidth() {
        QtEditText qtEditText = this.m_currentEditText;
        if (qtEditText == null) {
            return 0;
        }
        return qtEditText.getSelectionHandleWidth();
    }

    public boolean handleDispatchGenericMotionEvent(MotionEvent motionEvent) {
        return dispatchGenericMotionEvent(motionEvent);
    }

    public boolean handleDispatchKeyEvent(KeyEvent keyEvent) {
        if (keyEvent.getAction() == 2 && keyEvent.getCharacters() != null) {
            if (keyEvent.getCharacters().length() == 1 && keyEvent.getKeyCode() == 0) {
                keyDown(0, keyEvent.getCharacters().charAt(0), keyEvent.getMetaState(), keyEvent.getRepeatCount() > 0);
                keyUp(0, keyEvent.getCharacters().charAt(0), keyEvent.getMetaState(), keyEvent.getRepeatCount() > 0);
            }
        }
        return dispatchKeyEvent(keyEvent);
    }

    @Override // org.qtproject.qt.android.QtInputInterface
    public void hideSoftwareKeyboard() {
        if (this.m_imm == null || this.m_currentEditText == null) {
            return;
        }
        this.m_isKeyboardHidingAnimationOngoing = true;
        QtNative.runAction(new y(this, 0));
    }

    public void initInputMethodManager(Activity activity) {
        this.m_imm = (InputMethodManager) activity.getSystemService("input_method");
        if (Build.VERSION.SDK_INT >= 30) {
            activity.getWindow().getDecorView().setOnApplyWindowInsetsListener(new z(this, 0));
        }
    }

    @Override // org.qtproject.qt.android.QtInputConnection.QtInputConnectionListener
    public boolean isKeyboardHidden() {
        Activity activity = QtNative.activity();
        if (activity == null) {
            return true;
        }
        if (Build.VERSION.SDK_INT >= 30) {
            return !this.m_keyboardIsVisible;
        }
        Rect rect = new Rect();
        activity.getWindow().getDecorView().getWindowVisibleDisplayFrame(rect);
        DisplayMetrics displayMetrics = new DisplayMetrics();
        QtDisplayManager.getDisplay(activity).getMetrics(displayMetrics);
        int i2 = displayMetrics.heightPixels;
        return ((float) (i2 - rect.bottom)) < ((float) i2) * KEYBOARD_TO_SCREEN_RATIO;
    }

    public boolean isKeyboardVisible() {
        return this.m_keyboardIsVisible;
    }

    @Override // org.qtproject.qt.android.QtInputInterface
    public boolean isSoftwareKeyboardVisible() {
        return isKeyboardVisible() && !this.m_isKeyboardHidingAnimationOngoing;
    }

    @Override // org.qtproject.qt.android.QtInputConnection.QtInputConnectionListener
    public boolean keyboardTransitionInProgress() {
        return this.m_keyboardTransitionInProgress;
    }

    @Override // org.qtproject.qt.android.QtInputConnection.QtInputConnectionListener
    public void onEditTextChanged(QtEditText qtEditText) {
        setFocusedView(qtEditText);
    }

    @Override // org.qtproject.qt.android.QtInputConnection.QtInputConnectionListener
    public void onHideKeyboardRunnableDone(boolean z2, long j2) {
        setKeyboardVisibility(z2, j2);
    }

    public boolean onKeyDown(int i2, KeyEvent keyEvent) {
        int deadChar;
        long jHandleKeyDown = MetaKeyKeyListener.handleKeyDown(this.m_metaState, i2, keyEvent);
        this.m_metaState = jHandleKeyDown;
        int unicodeChar = keyEvent.getUnicodeChar(MetaKeyKeyListener.getMetaState(jHandleKeyDown) | keyEvent.getMetaState());
        this.m_metaState = MetaKeyKeyListener.adjustMetaAfterKeypress(this.m_metaState);
        if ((Integer.MIN_VALUE & unicodeChar) != 0) {
            deadChar = KeyEvent.getDeadChar(this.m_lastChar, Integer.MAX_VALUE & unicodeChar);
        } else {
            deadChar = unicodeChar;
        }
        if ((i2 == 24 || i2 == 25 || i2 == 91) && System.getenv("QT_ANDROID_VOLUME_KEYS") == null) {
            return false;
        }
        this.m_lastChar = unicodeChar;
        if (i2 == 4) {
            boolean zIsKeyboardVisible = isKeyboardVisible();
            this.m_backKeyPressedSent = !zIsKeyboardVisible;
            if (zIsKeyboardVisible) {
                return true;
            }
        }
        keyDown(i2, deadChar, keyEvent.getMetaState(), keyEvent.getRepeatCount() > 0);
        return true;
    }

    public boolean onKeyUp(int i2, KeyEvent keyEvent) {
        if ((i2 == 24 || i2 == 25 || i2 == 91) && System.getenv("QT_ANDROID_VOLUME_KEYS") == null) {
            return false;
        }
        if (i2 != 4 || this.m_backKeyPressedSent) {
            this.m_metaState = MetaKeyKeyListener.handleKeyUp(this.m_metaState, i2, keyEvent);
            keyUp(i2, keyEvent.getUnicodeChar(), keyEvent.getMetaState(), keyEvent.getRepeatCount() > 0);
            return true;
        }
        hideSoftwareKeyboard();
        setKeyboardVisibility(false, System.nanoTime());
        return true;
    }

    @Override // org.qtproject.qt.android.QtInputConnection.QtInputConnectionListener
    public void onSendKeyEventDefaultCase() {
        hideSoftwareKeyboard();
    }

    @Override // org.qtproject.qt.android.QtInputConnection.QtInputConnectionListener
    public void onSetClosing(boolean z2) {
        if (z2) {
            return;
        }
        setKeyboardVisibility(true, System.nanoTime());
    }

    @Override // org.qtproject.qt.android.QtInputInterface
    public void resetSoftwareKeyboard() {
        QtEditText qtEditText;
        if (this.m_imm == null || (qtEditText = this.m_currentEditText) == null) {
            return;
        }
        qtEditText.postDelayed(new y(this, 1), 5L);
    }

    public void setFocusedView(QtEditText qtEditText) {
        setKeyboardTransitionInProgress(false);
        this.m_currentEditText = qtEditText;
    }

    public void setKeyboardVisibility(boolean z2, long j2) {
        if (Build.VERSION.SDK_INT < 30) {
            setKeyboardVisibility_internal(z2, j2);
        }
    }

    public void setSoftInputMode(int i2) {
        this.m_softInputMode = i2;
    }

    @Override // org.qtproject.qt.android.QtInputInterface
    public void showSoftwareKeyboard(Activity activity, int i2, int i3, int i4, int i5, int i6, int i7) {
        if (this.m_imm == null) {
            return;
        }
        QtNative.runAction(new w(this, activity, i5, i7, i6, i4, i2, i3, 2));
    }

    @Override // org.qtproject.qt.android.QtInputInterface
    public void updateHandles(final int i2, final int i3, final int i4, final int i5, final int i6, final int i7, final int i8, final int i9, final boolean z2) {
        QtNative.runAction(new Runnable() { // from class: org.qtproject.qt.android.x
            @Override // java.lang.Runnable
            public final void run() {
                this.f634a.lambda$updateHandles$4(i2, i3, i4, i5, i6, i7, i8, i9, z2);
            }
        });
    }

    @Override // org.qtproject.qt.android.QtInputInterface
    public void updateSelection(int i2, int i3, int i4, int i5) {
        if (this.m_imm != null) {
            QtNative.runAction(new RunnableC0023j(this, i2, i3, i4, i5, 1));
        }
    }
}
