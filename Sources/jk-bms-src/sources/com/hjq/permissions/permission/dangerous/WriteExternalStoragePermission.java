package com.hjq.permissions.permission.dangerous;

import B.a;
import android.os.Parcelable;
import com.hjq.permissions.permission.common.DangerousPermission;

/* JADX INFO: loaded from: classes.dex */
public final class WriteExternalStoragePermission extends DangerousPermission {
    public static final Parcelable.Creator<WriteExternalStoragePermission> CREATOR = new a(22);

    @Override // com.hjq.permissions.permission.base.IPermission
    public final String a() {
        return "android.permission.WRITE_EXTERNAL_STORAGE";
    }
}
