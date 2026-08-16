package org.qtproject.qt.android;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.MotionEvent;
import android.widget.ImageView;

/* JADX INFO: loaded from: classes.dex */
@SuppressLint({"ViewConstructor"})
class CursorView extends ImageView {
    private final CursorHandle mHandle;
    private float m_offsetX;
    private float m_offsetY;
    private boolean m_pressed;

    public CursorView(Context context, CursorHandle cursorHandle) {
        super(context);
        this.m_pressed = false;
        this.mHandle = cursorHandle;
    }

    public void adjusted(int i2, int i3) {
        this.m_offsetX += i2;
        this.m_offsetY += i3;
    }

    /* JADX WARN: Code duplicated, block: B:15:0x0032  */
    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked == 0) {
            this.m_offsetX = motionEvent.getRawX();
            this.m_offsetY = (getHeight() / 2.0f) + motionEvent.getRawY();
            this.m_pressed = true;
        } else if (actionMasked == 1) {
            this.m_pressed = false;
        } else if (actionMasked != 2) {
            if (actionMasked == 3) {
                this.m_pressed = false;
            }
        } else {
            if (!this.m_pressed) {
                return false;
            }
            this.mHandle.updatePosition(Math.round(motionEvent.getRawX() - this.m_offsetX), Math.round(motionEvent.getRawY() - this.m_offsetY));
        }
        return true;
    }
}
