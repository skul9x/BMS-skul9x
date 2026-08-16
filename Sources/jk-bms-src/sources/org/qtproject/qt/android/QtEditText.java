package org.qtproject.qt.android;

import android.R;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.ExtractedTextRequest;
import android.view.inputmethod.InputConnection;

/* JADX INFO: loaded from: classes.dex */
@SuppressLint({"ViewConstructor"})
class QtEditText extends View {
    static final int CursorHandleNotShown = 0;
    static final int CursorHandleShowEdit = 256;
    static final int CursorHandleShowNormal = 1;
    static final int CursorHandleShowSelection = 2;
    private final int ImhDate;
    private final int ImhDialableCharactersOnly;
    private final int ImhDigitsOnly;
    private final int ImhEmailCharactersOnly;
    private final int ImhFormattedNumbersOnly;
    private final int ImhHiddenText;
    private final int ImhLatinOnly;
    private final int ImhLowercaseOnly;
    private final int ImhMultiLine;
    private final int ImhNoAutoUppercase;
    private final int ImhNoPredictiveText;
    private final int ImhPreferLatin;
    private final int ImhPreferLowercase;
    private final int ImhPreferNumbers;
    private final int ImhPreferUppercase;
    private final int ImhSensitiveData;
    private final int ImhTime;
    private final int ImhUppercaseOnly;
    private final int ImhUrlCharactersOnly;
    private CursorHandle m_cursorHandle;
    private final EditPopupMenu m_editPopupMenu;
    int m_imeOptions;
    int m_initialCapsMode;
    QtInputConnection m_inputConnection;
    int m_inputType;
    private CursorHandle m_leftSelectionHandle;
    boolean m_optionsChanged;
    private final QtInputConnection.QtInputConnectionListener m_qtInputConnectionListener;
    private CursorHandle m_rightSelectionHandle;

    public QtEditText(Context context, QtInputConnection.QtInputConnectionListener qtInputConnectionListener) {
        super(context);
        this.m_initialCapsMode = CursorHandleNotShown;
        this.m_imeOptions = CursorHandleNotShown;
        this.m_inputType = 1;
        this.m_optionsChanged = false;
        this.m_inputConnection = null;
        this.ImhHiddenText = 1;
        this.ImhSensitiveData = 2;
        this.ImhNoAutoUppercase = 4;
        this.ImhPreferNumbers = 8;
        this.ImhPreferUppercase = 16;
        this.ImhPreferLowercase = 32;
        this.ImhNoPredictiveText = 64;
        this.ImhDate = 128;
        this.ImhTime = CursorHandleShowEdit;
        this.ImhPreferLatin = 512;
        this.ImhMultiLine = 1024;
        this.ImhDigitsOnly = 65536;
        this.ImhFormattedNumbersOnly = 131072;
        this.ImhUppercaseOnly = 262144;
        this.ImhLowercaseOnly = 524288;
        this.ImhDialableCharactersOnly = 1048576;
        this.ImhEmailCharactersOnly = 2097152;
        this.ImhUrlCharactersOnly = 4194304;
        this.ImhLatinOnly = 8388608;
        setFocusable(true);
        setFocusableInTouchMode(true);
        this.m_qtInputConnectionListener = qtInputConnectionListener;
        this.m_editPopupMenu = new EditPopupMenu(this);
    }

    private int imeOptionsFromEnterKeyType(int i2) {
        if (i2 == 1) {
            return 1073741824;
        }
        if (i2 == 3) {
            return 2;
        }
        int i3 = 4;
        if (i2 != 4) {
            i3 = 5;
            if (i2 == 5) {
                return 3;
            }
            if (i2 != 6) {
                i3 = 7;
                if (i2 != 7) {
                    return 6;
                }
            }
        }
        return i3;
    }

    private boolean isDisablePredictiveTextWorkaround(int i2) {
        return ((i2 & 64) == 0 || System.getenv("QT_ANDROID_ENABLE_WORKAROUND_TO_DISABLE_PREDICTIVE_TEXT") == null) ? false : true;
    }

    private void setImeOptions(int i2) {
        if (this.m_imeOptions == i2) {
            return;
        }
        this.m_imeOptions = i2;
        this.m_optionsChanged = true;
    }

    private void setInitialCapsMode(int i2) {
        if (this.m_initialCapsMode == i2) {
            return;
        }
        this.m_initialCapsMode = i2;
        this.m_optionsChanged = true;
    }

    private void setInputType(int i2) {
        if (this.m_inputType == i2) {
            return;
        }
        this.m_inputType = i2;
        this.m_optionsChanged = true;
    }

    public int getSelectionHandleBottom() {
        CursorHandle cursorHandle = this.m_cursorHandle;
        if (cursorHandle != null) {
            return cursorHandle.bottom();
        }
        CursorHandle cursorHandle2 = this.m_leftSelectionHandle;
        return (cursorHandle2 == null || this.m_rightSelectionHandle == null) ? CursorHandleNotShown : Math.max(cursorHandle2.bottom(), this.m_rightSelectionHandle.bottom());
    }

    public int getSelectionHandleWidth() {
        CursorHandle cursorHandle = this.m_leftSelectionHandle;
        if (cursorHandle != null && this.m_rightSelectionHandle != null) {
            return Math.max(cursorHandle.width(), this.m_rightSelectionHandle.width());
        }
        CursorHandle cursorHandle2 = this.m_cursorHandle;
        return cursorHandle2 != null ? cursorHandle2.width() : CursorHandleNotShown;
    }

    @Override // android.view.View
    public boolean onCheckIsTextEditor() {
        return true;
    }

    @Override // android.view.View
    public InputConnection onCreateInputConnection(EditorInfo editorInfo) {
        editorInfo.inputType = this.m_inputType;
        editorInfo.imeOptions = this.m_imeOptions;
        editorInfo.initialCapsMode = this.m_initialCapsMode;
        QtInputConnection qtInputConnection = new QtInputConnection(this, this.m_qtInputConnectionListener);
        this.m_inputConnection = qtInputConnection;
        ExtractedText extractedText = qtInputConnection.getExtractedText(new ExtractedTextRequest(), CursorHandleNotShown);
        if (extractedText != null) {
            editorInfo.initialSelStart = extractedText.selectionStart;
            editorInfo.initialSelEnd = extractedText.selectionEnd;
        }
        return this.m_inputConnection;
    }

    @Override // android.view.View
    public void onDraw(Canvas canvas) {
        super.onDraw(canvas);
    }

    @Override // android.view.View, android.view.KeyEvent.Callback
    public boolean onKeyDown(int i2, KeyEvent keyEvent) {
        QtInputConnection qtInputConnection = this.m_inputConnection;
        if (qtInputConnection != null) {
            qtInputConnection.restartImmInput();
        }
        return super.onKeyDown(i2, keyEvent);
    }

    public void setEditTextOptions(int i2, int i3) {
        int i4;
        int i5;
        int iImeOptionsFromEnterKeyType = imeOptionsFromEnterKeyType(i2);
        int i6 = 196616 & i3;
        int i7 = CursorHandleNotShown;
        if (i6 != 0) {
            i5 = (i3 & 131072) != 0 ? 12290 : 2;
            if ((i3 & 1) != 0) {
                i5 |= 16;
            }
        } else if ((1048576 & i3) != 0) {
            i5 = 3;
        } else {
            int i8 = i3 & 384;
            if (i8 == 0) {
                if ((i3 & 1) != 0) {
                    i4 = 129;
                } else if ((i3 & 2) != 0 || isDisablePredictiveTextWorkaround(i3)) {
                    i4 = 145;
                } else if ((4194304 & i3) != 0) {
                    i4 = 17;
                    if (i2 == 0) {
                        iImeOptionsFromEnterKeyType = 2;
                    }
                } else {
                    i4 = (2097152 & i3) != 0 ? 33 : 1;
                }
                if ((i3 & 1024) != 0) {
                    i4 |= 131072;
                    iImeOptionsFromEnterKeyType = 6;
                }
                if ((i3 & 67) != 0) {
                    i4 |= 524288;
                }
                if ((262144 & i3) != 0) {
                    i5 = i4 | 4096;
                    i7 = 4096;
                } else if ((i3 & 524288) == 0 && (i3 & 4) == 0) {
                    i5 = i4 | 16384;
                    i7 = 16384;
                } else {
                    i5 = i4;
                }
            } else if (i8 != 384) {
                i5 = (i3 & 128) != 0 ? 20 : 36;
            } else {
                i5 = 4;
            }
        }
        if (i2 == 0 && (i3 & 1024) != 0) {
            iImeOptionsFromEnterKeyType = 1073741824;
        }
        setInitialCapsMode(i7);
        setImeOptions(iImeOptionsFromEnterKeyType);
        setInputType(i5);
    }

    public void updateHandles(int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, boolean z2) {
        int i10 = i2;
        int i11 = i10 & 255;
        if (i11 == 0) {
            CursorHandle cursorHandle = this.m_cursorHandle;
            if (cursorHandle != null) {
                cursorHandle.hide();
                this.m_cursorHandle = null;
            }
            CursorHandle cursorHandle2 = this.m_rightSelectionHandle;
            if (cursorHandle2 != null) {
                cursorHandle2.hide();
                this.m_leftSelectionHandle.hide();
                this.m_rightSelectionHandle = null;
                this.m_leftSelectionHandle = null;
            }
        } else if (i11 == 1) {
            if (this.m_cursorHandle == null) {
                this.m_cursorHandle = new CursorHandle((Activity) getContext(), this, 1, R.attr.textSelectHandle, false);
            }
            this.m_cursorHandle.setPosition(i6, i7);
            CursorHandle cursorHandle3 = this.m_rightSelectionHandle;
            if (cursorHandle3 != null) {
                cursorHandle3.hide();
                this.m_leftSelectionHandle.hide();
                this.m_rightSelectionHandle = null;
                this.m_leftSelectionHandle = null;
            }
        } else if (i11 == 2) {
            if (this.m_rightSelectionHandle == null) {
                this.m_leftSelectionHandle = new CursorHandle((Activity) getContext(), this, 2, !z2 ? 16843461 : 16843462, z2);
                this.m_rightSelectionHandle = new CursorHandle((Activity) getContext(), this, 3, !z2 ? 16843462 : 16843461, z2);
            }
            this.m_leftSelectionHandle.setPosition(i6, i7);
            this.m_rightSelectionHandle.setPosition(i8, i9);
            CursorHandle cursorHandle4 = this.m_cursorHandle;
            if (cursorHandle4 != null) {
                cursorHandle4.hide();
                this.m_cursorHandle = null;
            }
            i10 |= CursorHandleShowEdit;
        }
        int i12 = !QtClipboardManager.hasClipboardText(getContext()) ? i5 & (-5) : i5;
        if ((i10 & CursorHandleShowEdit) != CursorHandleShowEdit || i12 == 0) {
            this.m_editPopupMenu.hide();
        } else {
            this.m_editPopupMenu.setPosition(i3, i4, i12);
        }
    }
}
