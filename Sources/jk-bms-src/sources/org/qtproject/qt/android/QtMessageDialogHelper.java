package org.qtproject.qt.android;

import android.R;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.DialogInterface;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.drawable.Drawable;
import android.text.Html;
import android.text.Spanned;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
class QtMessageDialogHelper {
    private static final String QtTAG = "QtMessageDialogHelper";
    private final Activity m_activity;
    private ArrayList<ButtonStruct> m_buttonsList;
    private Spanned m_detailedText;
    private AlertDialog m_dialog;
    private Spanned m_informativeText;
    private Spanned m_text;
    private Resources.Theme m_theme;
    private Spanned m_title;
    private int m_standardIcon = 0;
    private long m_handler = 0;

    public QtMessageDialogHelper(Activity activity) {
        this.m_activity = activity;
    }

    private Drawable getIconDrawable() {
        int i2 = this.m_standardIcon;
        if (i2 == 0) {
            return null;
        }
        if (i2 == 1) {
            return this.m_activity.getResources().getDrawable(R.drawable.ic_dialog_info, this.m_activity.getTheme());
        }
        if (i2 == 2) {
            return this.m_activity.getResources().getDrawable(R.drawable.stat_sys_warning, this.m_activity.getTheme());
        }
        if (i2 == 3) {
            return this.m_activity.getResources().getDrawable(R.drawable.ic_dialog_alert, this.m_activity.getTheme());
        }
        if (i2 != 4) {
            return null;
        }
        return this.m_activity.getResources().getDrawable(R.drawable.ic_menu_help, this.m_activity.getTheme());
    }

    private Drawable getStyledDrawable(int i2) {
        TypedArray typedArrayObtainStyledAttributes = this.m_theme.obtainStyledAttributes(new int[]{i2});
        try {
            return typedArrayObtainStyledAttributes.getDrawable(0);
        } finally {
            typedArrayObtainStyledAttributes.recycle();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$hide$3() {
        AlertDialog alertDialog = this.m_dialog;
        if (alertDialog != null && alertDialog.isShowing()) {
            this.m_dialog.dismiss();
        }
        reset();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$show$0(DialogInterface dialogInterface) {
        QtNativeDialogHelper.dialogResult(handler(), -1);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ boolean lambda$show$1(View view) {
        TextView textView = (TextView) view;
        if (textView == null) {
            return true;
        }
        ((ClipboardManager) this.m_activity.getSystemService("clipboard")).setPrimaryClip(ClipData.newPlainText(textView.getText(), textView.getText()));
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$show$2() {
        int i2;
        View view;
        View view2;
        Button button;
        AlertDialog alertDialog = this.m_dialog;
        if (alertDialog != null && alertDialog.isShowing()) {
            this.m_dialog.dismiss();
        }
        AlertDialog alertDialogCreate = new AlertDialog.Builder(this.m_activity).create();
        this.m_dialog = alertDialogCreate;
        Window window = alertDialogCreate.getWindow();
        if (window != null) {
            this.m_theme = window.getContext().getTheme();
        }
        Spanned spanned = this.m_title;
        if (spanned != null) {
            this.m_dialog.setTitle(spanned);
        }
        this.m_dialog.setOnCancelListener(new DialogInterface.OnCancelListener() { // from class: org.qtproject.qt.android.B
            @Override // android.content.DialogInterface.OnCancelListener
            public final void onCancel(DialogInterface dialogInterface) {
                this.f546a.lambda$show$0(dialogInterface);
            }
        });
        this.m_dialog.setCancelable(this.m_buttonsList == null);
        this.m_dialog.setCanceledOnTouchOutside(this.m_buttonsList == null);
        this.m_dialog.setIcon(getIconDrawable());
        ScrollView scrollView = new ScrollView(this.m_activity);
        RelativeLayout relativeLayout = new RelativeLayout(this.m_activity);
        View.OnLongClickListener onLongClickListener = new View.OnLongClickListener() { // from class: org.qtproject.qt.android.C
            @Override // android.view.View.OnLongClickListener
            public final boolean onLongClick(View view3) {
                return this.f547a.lambda$show$1(view3);
            }
        };
        if (this.m_text != null) {
            TextView textView = new TextView(this.m_activity);
            textView.setId(1);
            textView.setOnLongClickListener(onLongClickListener);
            textView.setLongClickable(true);
            textView.setText(this.m_text);
            textView.setTextAppearance(R.style.TextAppearance.Medium);
            RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(-1, -2);
            layoutParams.setMargins(16, 8, 16, 8);
            layoutParams.addRule(10);
            relativeLayout.addView(textView, layoutParams);
            i2 = 2;
            view = textView;
        } else {
            i2 = 1;
            view = null;
        }
        View view3 = view;
        if (this.m_informativeText != null) {
            TextView textView2 = new TextView(this.m_activity);
            int i3 = i2 + 1;
            textView2.setId(i2);
            textView2.setOnLongClickListener(onLongClickListener);
            textView2.setLongClickable(true);
            textView2.setText(this.m_informativeText);
            textView2.setTextAppearance(R.style.TextAppearance.Medium);
            RelativeLayout.LayoutParams layoutParams2 = new RelativeLayout.LayoutParams(-1, -2);
            layoutParams2.setMargins(16, 8, 16, 8);
            if (view != null) {
                layoutParams2.addRule(3, view.getId());
            } else {
                layoutParams2.addRule(10);
            }
            relativeLayout.addView(textView2, layoutParams2);
            i2 = i3;
            view3 = textView2;
        }
        View view4 = view3;
        if (this.m_detailedText != null) {
            TextView textView3 = new TextView(this.m_activity);
            int i4 = i2 + 1;
            textView3.setId(i2);
            textView3.setOnLongClickListener(onLongClickListener);
            textView3.setLongClickable(true);
            textView3.setText(this.m_detailedText);
            textView3.setTextAppearance(R.style.TextAppearance.Small);
            RelativeLayout.LayoutParams layoutParams3 = new RelativeLayout.LayoutParams(-1, -2);
            layoutParams3.setMargins(16, 8, 16, 8);
            if (view3 != null) {
                layoutParams3.addRule(3, view3.getId());
            } else {
                layoutParams3.addRule(10);
            }
            relativeLayout.addView(textView3, layoutParams3);
            view4 = textView3;
            i2 = i4;
        }
        if (this.m_buttonsList != null) {
            LinearLayout linearLayout = new LinearLayout(this.m_activity);
            linearLayout.setOrientation(0);
            int i5 = i2 + 1;
            linearLayout.setId(i2);
            boolean z2 = true;
            for (ButtonStruct buttonStruct : this.m_buttonsList) {
                try {
                    try {
                        button = new Button(this.m_activity, null, R.attr.borderlessButtonStyle);
                    } catch (Exception e2) {
                        e = e2;
                        button = new Button(this.m_activity);
                        e.printStackTrace();
                    }
                } catch (Exception e3) {
                    e = e3;
                }
                button.setText(buttonStruct.m_text);
                button.setOnClickListener(buttonStruct);
                if (!z2) {
                    View view5 = new View(this.m_activity);
                    try {
                        LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(1, -1);
                        view5.setBackground(getStyledDrawable(R.attr.dividerVertical));
                        linearLayout.addView(view5, layoutParams4);
                    } catch (Exception e4) {
                        e4.printStackTrace();
                    }
                }
                linearLayout.addView(button, new LinearLayout.LayoutParams(-1, -2, 1.0f));
                z2 = false;
            }
            try {
                View view6 = new View(this.m_activity);
                view6.setId(i5);
                view6.setBackground(getStyledDrawable(R.attr.dividerHorizontal));
                RelativeLayout.LayoutParams layoutParams5 = new RelativeLayout.LayoutParams(-1, 1);
                layoutParams5.setMargins(0, 10, 0, 0);
                if (view4 != null) {
                    layoutParams5.addRule(3, view4.getId());
                } else {
                    layoutParams5.addRule(10);
                }
                relativeLayout.addView(view6, layoutParams5);
                view2 = view6;
            } catch (Exception e5) {
                e5.printStackTrace();
                view2 = view4;
            }
            RelativeLayout.LayoutParams layoutParams6 = new RelativeLayout.LayoutParams(-1, -2);
            if (view2 != null) {
                layoutParams6.addRule(3, view2.getId());
            } else {
                layoutParams6.addRule(10);
            }
            layoutParams6.setMargins(2, 0, 2, 0);
            relativeLayout.addView(linearLayout, layoutParams6);
        }
        scrollView.addView(relativeLayout);
        this.m_dialog.setView(scrollView);
        this.m_dialog.show();
    }

    @UsedFromNativeCode
    public void addButton(int i2, String str) {
        if (this.m_buttonsList == null) {
            this.m_buttonsList = new ArrayList<>();
        }
        this.m_buttonsList.add(new ButtonStruct(this, i2, str));
    }

    public long handler() {
        return this.m_handler;
    }

    @UsedFromNativeCode
    public void hide() {
        this.m_activity.runOnUiThread(new A(this, 0));
    }

    public void reset() {
        this.m_standardIcon = 0;
        this.m_title = null;
        this.m_text = null;
        this.m_informativeText = null;
        this.m_detailedText = null;
        this.m_buttonsList = null;
        this.m_dialog = null;
        this.m_handler = 0L;
    }

    @UsedFromNativeCode
    public void setDetailedText(String str) {
        this.m_detailedText = Html.fromHtml(str, 0);
    }

    @UsedFromNativeCode
    public void setInformativeText(String str) {
        this.m_informativeText = Html.fromHtml(str, 0);
    }

    @UsedFromNativeCode
    public void setStandardIcon(int i2) {
        this.m_standardIcon = i2;
    }

    @UsedFromNativeCode
    public void setText(String str) {
        this.m_text = Html.fromHtml(str, 0);
    }

    @UsedFromNativeCode
    public void setTile(String str) {
        this.m_title = Html.fromHtml(str, 0);
    }

    @UsedFromNativeCode
    public void show(long j2) {
        this.m_handler = j2;
        this.m_activity.runOnUiThread(new A(this, 1));
    }
}
