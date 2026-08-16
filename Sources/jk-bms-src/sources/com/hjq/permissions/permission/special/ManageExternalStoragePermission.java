package com.hjq.permissions.permission.special;

import B.a;
import android.os.Parcelable;
import com.hjq.permissions.permission.common.SpecialPermission;

/* JADX INFO: loaded from: classes.dex */
public final class ManageExternalStoragePermission extends SpecialPermission {
    public static final Parcelable.Creator<ManageExternalStoragePermission> CREATOR = new a(28);

    @Override // com.hjq.permissions.permission.base.IPermission
    public final String a() {
        return "android.permission.MANAGE_EXTERNAL_STORAGE";
    }
}
