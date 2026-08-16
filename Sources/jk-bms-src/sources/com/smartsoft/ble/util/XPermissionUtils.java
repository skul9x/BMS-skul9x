package com.smartsoft.ble.util;

import E.a;
import android.annotation.TargetApi;
import android.app.Activity;
import android.content.Context;
import android.os.Build;
import android.text.TextUtils;
import g.b;
import g.c;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
public class XPermissionUtils {
    private static OnPermissionListener sListener = null;
    private static int sRequestCode = -1;

    public interface OnPermissionListener {
        void onPermissionDenied(String[] strArr, boolean z2);

        void onPermissionGranted();
    }

    public static void clear() {
        sListener = null;
        sRequestCode = -1;
    }

    private static String[] getDeniedPermissions(Context context, String[] strArr) {
        ArrayList arrayList = new ArrayList();
        for (String str : strArr) {
            if (a.g(context, str) == -1) {
                arrayList.add(str);
            }
        }
        return (String[]) arrayList.toArray(new String[arrayList.size()]);
    }

    private static boolean hasAlwaysDeniedPermission(Context context, String... strArr) {
        boolean zB;
        for (String str : strArr) {
            Activity activity = (Activity) context;
            int i2 = Build.VERSION.SDK_INT;
            if (i2 < 33 && TextUtils.equals("android.permission.POST_NOTIFICATIONS", str)) {
                zB = false;
            } else if (i2 >= 32) {
                zB = c.a(activity, str);
            } else {
                zB = i2 == 31 ? b.b(activity, str) : g.a.c(activity, str);
            }
            if (!zB) {
                return true;
            }
        }
        return false;
    }

    public static void onRequestPermissionsResult(Activity activity, int i2, String[] strArr, int[] iArr) {
        int i3 = sRequestCode;
        if (i3 == -1 || i2 != i3 || sListener == null) {
            return;
        }
        String[] deniedPermissions = getDeniedPermissions(activity, strArr);
        if (deniedPermissions.length <= 0) {
            sListener.onPermissionGranted();
        } else {
            sListener.onPermissionDenied(deniedPermissions, hasAlwaysDeniedPermission(activity, strArr));
        }
    }

    public static void requestPermissions(Context context, int i2, String[] strArr, OnPermissionListener onPermissionListener) {
        sRequestCode = i2;
        sListener = onPermissionListener;
        if (getDeniedPermissions(context, strArr).length > 0) {
            requestPermissionsAgain(context, strArr, i2);
            return;
        }
        OnPermissionListener onPermissionListener2 = sListener;
        if (onPermissionListener2 != null) {
            onPermissionListener2.onPermissionGranted();
        }
    }

    @TargetApi(23)
    public static void requestPermissionsAgain(Context context, String[] strArr, int i2) {
        if (!(context instanceof Activity)) {
            throw new IllegalArgumentException("Context must be an Activity");
        }
        ((Activity) context).requestPermissions(strArr, i2);
    }
}
