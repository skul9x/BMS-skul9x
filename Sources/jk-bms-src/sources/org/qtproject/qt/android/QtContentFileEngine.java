package org.qtproject.qt.android;

import android.content.ContentResolver;
import android.database.Cursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.os.Process;
import java.util.Objects;

/* JADX INFO: loaded from: classes.dex */
class QtContentFileEngine {
    private static String QtTag = "QtContentFileEngine";

    public static boolean hasPermission(Uri uri, int i2) {
        return QtNative.getContext().checkUriPermission(uri, Process.myPid(), Process.myUid(), i2) == 0;
    }

    public static ParcelFileDescriptor openFileDescriptor(ContentResolver contentResolver, Uri uri, String str) {
        try {
            int i2 = str.contains("w") ? 2 : 0;
            if (str.contains("r")) {
                i2 |= 1;
            }
            if (hasPermission(uri, i2)) {
                return contentResolver.openFileDescriptor(uri, str);
            }
            Objects.toString(uri);
            return null;
        } catch (Exception e2) {
            e2.toString();
            return null;
        }
    }

    public static Cursor query(ContentResolver contentResolver, Uri uri, String[] strArr, String str, String[] strArr2, String str2) {
        try {
            if (hasPermission(uri, 1)) {
                return contentResolver.query(uri, strArr, str, strArr2, str2);
            }
            return null;
        } catch (Exception unused) {
            return null;
        }
    }
}
