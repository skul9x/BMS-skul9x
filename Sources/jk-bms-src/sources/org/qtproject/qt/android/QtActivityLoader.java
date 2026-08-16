package org.qtproject.qt.android;

import android.R;
import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.os.Bundle;
import android.util.Base64;
import android.util.DisplayMetrics;
import java.nio.charset.StandardCharsets;

/* JADX INFO: loaded from: classes.dex */
class QtActivityLoader extends QtLoader {
    private final Activity m_activity;

    private QtActivityLoader(Activity activity) {
        super(new ContextWrapper(activity));
        this.m_activity = activity;
        extractContextMetaData(activity);
    }

    public static QtActivityLoader getActivityLoader(Activity activity) {
        if (QtLoader.m_instance == null) {
            QtLoader.m_instance = new QtActivityLoader(activity);
        }
        return (QtActivityLoader) QtLoader.m_instance;
    }

    private String getDecodedUtfString(String str) {
        return new String(Base64.decode(str, 0), StandardCharsets.UTF_8);
    }

    private void setupStyleExtraction() {
        int i2 = this.m_activity.getResources().getDisplayMetrics().densityDpi;
        setEnvironmentVariable("QT_ANDROID_THEME_DISPLAY_DPI", String.valueOf(i2));
        String metaData = getMetaData("android.app.extract_android_style");
        if (metaData.equals("full")) {
            setEnvironmentVariable("QT_USE_ANDROID_NATIVE_STYLE", String.valueOf(1));
        }
        setEnvironmentVariable("ANDROID_STYLE_PATH", ExtractStyle.setup(this.m_activity, metaData, i2));
    }

    @Override // org.qtproject.qt.android.QtLoader
    public void extractContextMetaData(Context context) {
        Bundle extras;
        super.extractContextMetaData(context);
        setEnvironmentVariable("QT_USE_ANDROID_NATIVE_DIALOGS", String.valueOf(1));
        setEnvironmentVariable("QT_ANDROID_APP_ICON_SIZE", String.valueOf(getAppIconSize()));
        setupStyleExtraction();
        Intent intent = this.m_activity.getIntent();
        if (intent == null || (extras = intent.getExtras()) == null || (this.m_activity.getApplicationInfo().flags & 2) == 0) {
            return;
        }
        if (extras.containsKey("extraenvvars")) {
            setEnvironmentVariables(getDecodedUtfString(extras.getString("extraenvvars")));
        }
        if (extras.containsKey("extraappparams")) {
            appendApplicationParameters(getDecodedUtfString(extras.getString("extraappparams")));
        }
    }

    public int getAppIconSize() {
        int dimensionPixelSize = this.m_activity.getResources().getDimensionPixelSize(R.dimen.app_icon_size);
        if (dimensionPixelSize >= 36 && dimensionPixelSize <= 512) {
            return dimensionPixelSize;
        }
        DisplayMetrics displayMetrics = new DisplayMetrics();
        QtDisplayManager.getDisplay(this.m_activity).getMetrics(displayMetrics);
        int i2 = (displayMetrics.densityDpi / 10) * 3;
        if (i2 < 36) {
            i2 = 36;
        }
        if (i2 > 512) {
            return 512;
        }
        return i2;
    }
}
