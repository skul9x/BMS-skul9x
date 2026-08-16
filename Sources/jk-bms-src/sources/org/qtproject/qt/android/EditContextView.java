package org.qtproject.qt.android;

import android.R;
import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Point;
import android.text.TextUtils;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.HashMap;

/* JADX INFO: loaded from: classes.dex */
@SuppressLint({"ViewConstructor"})
class EditContextView extends LinearLayout implements View.OnClickListener {
    static final int COPY_BUTTON = 2;
    static final int CUT_BUTTON = 1;
    static final int PASTE_BUTTON = 4;
    static final int SELECT_ALL_BUTTON = 8;
    final HashMap<Integer, ContextButton> m_buttons;
    final OnClickListener m_onClickListener;

    public class ContextButton extends TextView {
        int m_buttonId;

        public ContextButton(Context context, int i2) {
            super(context);
            this.m_buttonId = i2;
            setText(i2);
            setLayoutParams(new LinearLayout.LayoutParams(-2, -2, 1.0f));
            setGravity(17);
            setTextColor(getResources().getColor(R.color.widget_edittext_dark, context.getTheme()));
            EditContextView.this.setBackground(getResources().getDrawable(R.drawable.editbox_background_normal, context.getTheme()));
            float f2 = getResources().getDisplayMetrics().density;
            int i3 = (int) ((16.0f * f2) + 0.5f);
            int i4 = (int) ((f2 * 8.0f) + 0.5f);
            setPadding(i3, i4, i3, i4);
            setSingleLine();
            setEllipsize(TextUtils.TruncateAt.END);
            setOnClickListener(EditContextView.this);
        }
    }

    public interface OnClickListener {
        void contextButtonClicked(int i2);
    }

    public EditContextView(Context context, OnClickListener onClickListener) {
        super(context);
        this.m_buttons = new HashMap<>(4);
        this.m_onClickListener = onClickListener;
        setLayoutParams(new LinearLayout.LayoutParams(-2, -2));
        addButton(R.string.cut);
        addButton(R.string.copy);
        addButton(R.string.paste);
        addButton(R.string.selectAll);
    }

    public void addButton(int i2) {
        ContextButton contextButton = new ContextButton(getContext(), i2);
        this.m_buttons.put(Integer.valueOf(i2), contextButton);
        addView(contextButton);
    }

    public Point getCalculatedSize() {
        Point point = new Point(0, 0);
        for (ContextButton contextButton : this.m_buttons.values()) {
            if (contextButton.getVisibility() == 0) {
                contextButton.measure(0, 0);
                point.x = contextButton.getMeasuredWidth() + point.x;
                point.y = Math.max(point.y, contextButton.getMeasuredHeight());
            }
        }
        point.x = getPaddingRight() + getPaddingLeft() + point.x;
        point.y = getPaddingBottom() + getPaddingTop() + point.y;
        return point;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        this.m_onClickListener.contextButtonClicked(((ContextButton) view).m_buttonId);
    }

    public void updateButtons(int i2) {
        ContextButton contextButton = this.m_buttons.get(Integer.valueOf(R.string.cut));
        if (contextButton != null) {
            contextButton.setVisibility((i2 & 1) != 0 ? 0 : 8);
        }
        ContextButton contextButton2 = this.m_buttons.get(Integer.valueOf(R.string.copy));
        if (contextButton2 != null) {
            contextButton2.setVisibility((i2 & 2) != 0 ? 0 : 8);
        }
        ContextButton contextButton3 = this.m_buttons.get(Integer.valueOf(R.string.paste));
        if (contextButton3 != null) {
            contextButton3.setVisibility((i2 & 4) != 0 ? 0 : 8);
        }
        ContextButton contextButton4 = this.m_buttons.get(Integer.valueOf(R.string.selectAll));
        if (contextButton4 != null) {
            contextButton4.setVisibility((i2 & 8) == 0 ? 8 : 0);
        }
    }
}
