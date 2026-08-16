package org.qtproject.qt.android;

import android.R;
import android.app.Activity;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.PopupWindow;

/* JADX INFO: loaded from: classes.dex */
class CursorHandle implements ViewTreeObserver.OnPreDrawListener {
    static final int IdCursorHandle = 1;
    static final int IdLeftHandle = 2;
    static final int IdRightHandle = 3;
    private static final String QtTag = "QtCursorHandle";
    private final Activity m_activity;
    private final int m_attr;
    private final int m_id;
    private int m_lastX;
    private int m_lastY;
    private final View m_layout;
    private final boolean m_rtl;
    int m_yShift;
    int tolerance;
    private CursorView m_cursorView = null;
    private PopupWindow m_popup = null;
    private int m_posX = 0;
    private int m_posY = 0;

    public CursorHandle(Activity activity, View view, int i2, int i3, boolean z2) {
        this.m_activity = activity;
        this.m_id = i2;
        this.m_attr = i3;
        this.m_layout = view;
        int iApplyDimension = (int) TypedValue.applyDimension(5, 1.0f, activity.getResources().getDisplayMetrics());
        this.m_yShift = iApplyDimension;
        int iMin = Math.min(1, (int) (iApplyDimension / 2.0f));
        this.tolerance = iMin;
        int i4 = (-1) - iMin;
        this.m_lastY = i4;
        this.m_lastX = i4;
        this.m_rtl = z2;
    }

    private void initOverlay() {
        if (this.m_popup != null) {
            return;
        }
        Context context = this.m_layout.getContext();
        TypedArray typedArrayObtainStyledAttributes = context.getTheme().obtainStyledAttributes(new int[]{this.m_attr});
        try {
            Drawable drawable = typedArrayObtainStyledAttributes.getDrawable(0);
            typedArrayObtainStyledAttributes.recycle();
            CursorView cursorView = new CursorView(context, this);
            this.m_cursorView = cursorView;
            cursorView.setImageDrawable(drawable);
            PopupWindow popupWindow = new PopupWindow(context, (AttributeSet) null, R.attr.textSelectHandleWindowStyle);
            this.m_popup = popupWindow;
            popupWindow.setSplitTouchEnabled(true);
            this.m_popup.setClippingEnabled(false);
            this.m_popup.setContentView(this.m_cursorView);
            if (drawable != null) {
                this.m_popup.setWidth(drawable.getIntrinsicWidth());
                this.m_popup.setHeight(drawable.getIntrinsicHeight());
            }
            this.m_layout.getViewTreeObserver().addOnPreDrawListener(this);
        } catch (Throwable th) {
            typedArrayObtainStyledAttributes.recycle();
            throw th;
        }
    }

    public int bottom() {
        initOverlay();
        int[] iArr = new int[2];
        this.m_cursorView.getLocationOnScreen(iArr);
        return this.m_cursorView.getHeight() + iArr[1];
    }

    public void hide() {
        PopupWindow popupWindow = this.m_popup;
        if (popupWindow != null) {
            popupWindow.dismiss();
        }
    }

    @Override // android.view.ViewTreeObserver.OnPreDrawListener
    public boolean onPreDraw() {
        PopupWindow popupWindow = this.m_popup;
        if (popupWindow == null || !popupWindow.isShowing()) {
            return true;
        }
        setPosition(this.m_posX, this.m_posY);
        return true;
    }

    public void setPosition(int i2, int i3) {
        int width;
        initOverlay();
        int[] iArr = new int[2];
        View view = (View) this.m_layout.getParent();
        if (view == null) {
            view = this.m_layout;
        }
        view.getLocationOnScreen(iArr);
        int[] iArr2 = new int[2];
        int[] iArr3 = new int[2];
        this.m_activity.getWindow().getDecorView().getLocationOnScreen(iArr2);
        this.m_activity.getWindow().getDecorView().getLocationInWindow(iArr3);
        int i4 = (iArr[0] + i2) - iArr2[0];
        int i5 = (iArr3[1] - iArr2[1]) + iArr[1] + i3 + this.m_yShift;
        int i6 = this.m_id;
        if (i6 == 1) {
            width = i4 - (this.m_popup.getWidth() / 2);
        } else {
            width = i4 - (((i6 != 2 || this.m_rtl) && !(i6 == IdRightHandle && this.m_rtl)) ? this.m_popup.getWidth() / 4 : (this.m_popup.getWidth() * IdRightHandle) / 4);
        }
        if (this.m_popup.isShowing()) {
            this.m_popup.update(width, i5, -1, -1);
            this.m_cursorView.adjusted(i2 - this.m_posX, i3 - this.m_posY);
        } else {
            this.m_popup.showAtLocation(view, 0, width, i5);
        }
        this.m_posX = i2;
        this.m_posY = i3;
    }

    public void updatePosition(int i2, int i3) {
        int i4 = i3 - this.m_yShift;
        if (Math.abs(this.m_lastX - i2) > this.tolerance || Math.abs(this.m_lastY - i4) > this.tolerance) {
            QtInputDelegate.handleLocationChanged(this.m_id, this.m_posX + i2, this.m_posY + i4);
            this.m_lastX = i2;
            this.m_lastY = i4;
        }
    }

    public int width() {
        CursorView cursorView = this.m_cursorView;
        if (cursorView == null) {
            return 0;
        }
        return cursorView.getDrawable().getIntrinsicWidth();
    }
}
