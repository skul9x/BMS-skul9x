package com.hjq.permissions.permission.special;

import C.a;
import android.os.Parcelable;
import com.hjq.permissions.permission.common.SpecialPermission;

/* JADX INFO: loaded from: classes.dex */
public final class PictureInPicturePermission extends SpecialPermission {
    public static final Parcelable.Creator<PictureInPicturePermission> CREATOR = new a(1);

    @Override // com.hjq.permissions.permission.base.IPermission
    public final String a() {
        return "android.permission.PICTURE_IN_PICTURE";
    }
}
