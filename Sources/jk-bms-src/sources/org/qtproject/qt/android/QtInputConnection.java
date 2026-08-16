package org.qtproject.qt.android;

import android.annotation.TargetApi;
import android.os.Build;
import android.view.KeyEvent;
import android.view.inputmethod.BaseInputConnection;
import android.view.inputmethod.CompletionInfo;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.ExtractedTextRequest;
import android.view.inputmethod.InputMethodManager;
import android.view.inputmethod.TextAttribute;

/* JADX INFO: loaded from: classes.dex */
class QtInputConnection extends BaseInputConnection {
    private static final int ID_ADD_TO_DICTIONARY = 16908330;
    private static final int ID_COPY = 16908321;
    private static final int ID_COPY_URL = 16908323;
    private static final int ID_CUT = 16908320;
    private static final int ID_PASTE = 16908322;
    private static final int ID_SELECT_ALL = 16908319;
    private static final int ID_SWITCH_INPUT_METHOD = 16908324;
    private static final int KEYBOARD_CHECK_DELAY_MS = 100;
    private static final String QtTAG = "QtInputConnection";
    private boolean m_duringBatchEdit;
    private int m_extractedRequestToken;
    private final InputMethodManager m_imm;
    private boolean m_isComposing;
    private final QtInputConnectionListener m_qtInputConnectionListener;
    private final QtEditText m_view;

    public class HideKeyboardRunnable implements Runnable {
        private int m_numberOfAttempts = 10;

        public HideKeyboardRunnable() {
        }

        @Override // java.lang.Runnable
        public void run() {
            int i2;
            if (QtInputConnection.this.m_qtInputConnectionListener == null) {
                return;
            }
            if (QtInputConnection.this.m_qtInputConnectionListener.keyboardTransitionInProgress() && (i2 = this.m_numberOfAttempts) > 0) {
                this.m_numberOfAttempts = i2 - 1;
                QtInputConnection.this.m_view.postDelayed(this, 100L);
            } else if (QtInputConnection.this.m_qtInputConnectionListener.isKeyboardHidden()) {
                QtInputConnection.this.m_qtInputConnectionListener.onHideKeyboardRunnableDone(false, System.nanoTime());
            }
        }
    }

    public interface QtInputConnectionListener {
        boolean isKeyboardHidden();

        boolean keyboardTransitionInProgress();

        void onEditTextChanged(QtEditText qtEditText);

        void onHideKeyboardRunnableDone(boolean z2, long j2);

        void onSendKeyEventDefaultCase();

        void onSetClosing(boolean z2);
    }

    public QtInputConnection(QtEditText qtEditText, QtInputConnectionListener qtInputConnectionListener) {
        super(qtEditText, true);
        this.m_extractedRequestToken = 0;
        this.m_isComposing = false;
        this.m_duringBatchEdit = false;
        this.m_view = qtEditText;
        this.m_imm = (InputMethodManager) qtEditText.getContext().getSystemService("input_method");
        this.m_qtInputConnectionListener = qtInputConnectionListener;
    }

    private void setClosing(boolean z2) {
        if (Build.VERSION.SDK_INT < 30) {
            if (z2) {
                this.m_view.postDelayed(new HideKeyboardRunnable(), 100L);
                return;
            }
            QtInputConnectionListener qtInputConnectionListener = this.m_qtInputConnectionListener;
            if (qtInputConnectionListener != null) {
                qtInputConnectionListener.onSetClosing(false);
            }
        }
    }

    private void updateFullScreenExtractedText() {
        if (!QtNativeInputConnection.fullscreenMode() || this.m_duringBatchEdit || this.m_extractedRequestToken == 0) {
            return;
        }
        ExtractedTextRequest extractedTextRequest = new ExtractedTextRequest();
        extractedTextRequest.token = this.m_extractedRequestToken;
        this.m_imm.updateExtractedText(this.m_view, this.m_extractedRequestToken, getExtractedText(extractedTextRequest, 1));
    }

    @Override // android.view.inputmethod.BaseInputConnection, android.view.inputmethod.InputConnection
    public boolean beginBatchEdit() {
        setClosing(false);
        this.m_duringBatchEdit = true;
        return QtNativeInputConnection.beginBatchEdit();
    }

    @Override // android.view.inputmethod.BaseInputConnection, android.view.inputmethod.InputConnection
    public boolean commitCompletion(CompletionInfo completionInfo) {
        setClosing(false);
        updateFullScreenExtractedText();
        return QtNativeInputConnection.commitCompletion(completionInfo.getText().toString(), completionInfo.getPosition());
    }

    @Override // android.view.inputmethod.BaseInputConnection, android.view.inputmethod.InputConnection
    public boolean commitText(CharSequence charSequence, int i2) {
        setClosing(false);
        boolean zCommitText = QtNativeInputConnection.commitText(charSequence.toString(), i2);
        updateFullScreenExtractedText();
        return zCommitText;
    }

    @Override // android.view.inputmethod.BaseInputConnection, android.view.inputmethod.InputConnection
    public boolean deleteSurroundingText(int i2, int i3) {
        setClosing(false);
        boolean zDeleteSurroundingText = QtNativeInputConnection.deleteSurroundingText(i2, i3);
        updateFullScreenExtractedText();
        return zDeleteSurroundingText;
    }

    @Override // android.view.inputmethod.BaseInputConnection, android.view.inputmethod.InputConnection
    public boolean endBatchEdit() {
        setClosing(false);
        boolean zEndBatchEdit = QtNativeInputConnection.endBatchEdit();
        if (this.m_duringBatchEdit) {
            this.m_duringBatchEdit = false;
            updateFullScreenExtractedText();
        }
        return zEndBatchEdit;
    }

    @Override // android.view.inputmethod.BaseInputConnection, android.view.inputmethod.InputConnection
    public boolean finishComposingText() {
        setClosing(true);
        this.m_isComposing = false;
        updateFullScreenExtractedText();
        return QtNativeInputConnection.finishComposingText();
    }

    @Override // android.view.inputmethod.BaseInputConnection, android.view.inputmethod.InputConnection
    public int getCursorCapsMode(int i2) {
        return QtNativeInputConnection.getCursorCapsMode(i2);
    }

    @Override // android.view.inputmethod.BaseInputConnection, android.view.inputmethod.InputConnection
    public ExtractedText getExtractedText(ExtractedTextRequest extractedTextRequest, int i2) {
        QtExtractedText extractedText = QtNativeInputConnection.getExtractedText(extractedTextRequest.hintMaxChars, extractedTextRequest.hintMaxLines, i2);
        if (extractedText == null) {
            return null;
        }
        ExtractedText extractedText2 = new ExtractedText();
        extractedText2.partialEndOffset = extractedText.partialEndOffset;
        extractedText2.partialStartOffset = extractedText.partialStartOffset;
        extractedText2.selectionEnd = extractedText.selectionEnd;
        extractedText2.selectionStart = extractedText.selectionStart;
        extractedText2.startOffset = extractedText.startOffset;
        extractedText2.text = extractedText.text;
        if (i2 == 1) {
            this.m_extractedRequestToken = extractedTextRequest.token;
        }
        return extractedText2;
    }

    @Override // android.view.inputmethod.BaseInputConnection, android.view.inputmethod.InputConnection
    public CharSequence getSelectedText(int i2) {
        return QtNativeInputConnection.getSelectedText(i2);
    }

    @Override // android.view.inputmethod.BaseInputConnection, android.view.inputmethod.InputConnection
    public CharSequence getTextAfterCursor(int i2, int i3) {
        return QtNativeInputConnection.getTextAfterCursor(i2, i3);
    }

    @Override // android.view.inputmethod.BaseInputConnection, android.view.inputmethod.InputConnection
    public CharSequence getTextBeforeCursor(int i2, int i3) {
        return QtNativeInputConnection.getTextBeforeCursor(i2, i3);
    }

    @Override // android.view.inputmethod.BaseInputConnection, android.view.inputmethod.InputConnection
    public boolean performContextMenuAction(int i2) {
        if (i2 == 16908330) {
            return true;
        }
        switch (i2) {
            case 16908319:
                return QtNativeInputConnection.selectAll();
            case 16908320:
                return QtNativeInputConnection.cut();
            case 16908321:
                return QtNativeInputConnection.copy();
            case 16908322:
                return QtNativeInputConnection.paste();
            case 16908323:
                return QtNativeInputConnection.copyURL();
            case 16908324:
                InputMethodManager inputMethodManager = this.m_imm;
                if (inputMethodManager != null) {
                    inputMethodManager.showInputMethodPicker();
                }
                return true;
            default:
                return super.performContextMenuAction(i2);
        }
    }

    @Override // android.view.inputmethod.BaseInputConnection, android.view.inputmethod.InputConnection
    @TargetApi(34)
    public boolean replaceText(int i2, int i3, CharSequence charSequence, int i4, TextAttribute textAttribute) {
        setClosing(false);
        updateFullScreenExtractedText();
        return QtNativeInputConnection.replaceText(i2, i3, charSequence.toString(), i4);
    }

    @Override // android.view.inputmethod.BaseInputConnection, android.view.inputmethod.InputConnection
    public boolean reportFullscreenMode(boolean z2) {
        QtNativeInputConnection.reportFullscreenMode(z2);
        return Build.VERSION.SDK_INT < 26;
    }

    public void restartImmInput() {
        InputMethodManager inputMethodManager;
        if (!QtNativeInputConnection.fullscreenMode() || this.m_duringBatchEdit || (inputMethodManager = this.m_imm) == null) {
            return;
        }
        inputMethodManager.restartInput(this.m_view);
    }

    @Override // android.view.inputmethod.BaseInputConnection, android.view.inputmethod.InputConnection
    public boolean sendKeyEvent(KeyEvent keyEvent) {
        QtEditText qtEditText;
        finishComposingText();
        if (keyEvent.getKeyCode() == 66 && (qtEditText = this.m_view) != null) {
            int i2 = qtEditText.m_imeOptions;
            if (i2 == 5) {
                return super.sendKeyEvent(new KeyEvent(keyEvent.getDownTime(), keyEvent.getEventTime(), keyEvent.getAction(), 61, keyEvent.getRepeatCount(), keyEvent.getMetaState()));
            }
            if (i2 == 7) {
                return super.sendKeyEvent(new KeyEvent(keyEvent.getDownTime(), keyEvent.getEventTime(), keyEvent.getAction(), 61, keyEvent.getRepeatCount(), 1));
            }
            if (i2 != 1073741824) {
                QtInputConnectionListener qtInputConnectionListener = this.m_qtInputConnectionListener;
                if (qtInputConnectionListener != null) {
                    qtInputConnectionListener.onSendKeyEventDefaultCase();
                }
            } else {
                restartImmInput();
            }
        }
        return super.sendKeyEvent(keyEvent);
    }

    @Override // android.view.inputmethod.InputConnection
    @TargetApi(33)
    public boolean setComposingRegion(int i2, int i3, TextAttribute textAttribute) {
        return setComposingRegion(i2, i3);
    }

    @Override // android.view.inputmethod.BaseInputConnection, android.view.inputmethod.InputConnection
    public boolean setComposingText(CharSequence charSequence, int i2) {
        setClosing(false);
        this.m_isComposing = true;
        boolean composingText = QtNativeInputConnection.setComposingText(charSequence.toString(), i2);
        updateFullScreenExtractedText();
        return composingText;
    }

    @Override // android.view.inputmethod.BaseInputConnection, android.view.inputmethod.InputConnection
    public boolean setSelection(int i2, int i3) {
        setClosing(false);
        if (this.m_isComposing) {
            return true;
        }
        boolean selection = QtNativeInputConnection.setSelection(i2, i3);
        updateFullScreenExtractedText();
        return selection;
    }

    @Override // android.view.inputmethod.BaseInputConnection, android.view.inputmethod.InputConnection
    public boolean setComposingRegion(int i2, int i3) {
        setClosing(false);
        updateFullScreenExtractedText();
        return QtNativeInputConnection.setComposingRegion(i2, i3);
    }

    @Override // android.view.inputmethod.InputConnection
    @TargetApi(33)
    public boolean commitText(CharSequence charSequence, int i2, TextAttribute textAttribute) {
        return commitText(charSequence, i2);
    }

    @Override // android.view.inputmethod.InputConnection
    @TargetApi(33)
    public boolean setComposingText(CharSequence charSequence, int i2, TextAttribute textAttribute) {
        return setComposingText(charSequence, i2);
    }
}
