package com.hjq.permissions.permission.special;

import C.a;
import android.os.Parcelable;
import com.hjq.permissions.permission.common.SpecialPermission;

/* JADX INFO: loaded from: classes.dex */
public final class UseFullScreenIntentPermission extends SpecialPermission {
    public static final Parcelable.Creator<UseFullScreenIntentPermission> CREATOR = new a(6);

    @Override // com.hjq.permissions.permission.base.IPermission
    public final String a() {
        return "android.permission.USE_FULL_SCREEN_INTENT";
    }
}
