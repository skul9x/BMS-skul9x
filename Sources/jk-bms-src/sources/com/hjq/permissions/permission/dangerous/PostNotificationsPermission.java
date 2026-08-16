package com.hjq.permissions.permission.dangerous;

import B.a;
import android.os.Parcelable;
import com.hjq.permissions.permission.common.DangerousPermission;

/* JADX INFO: loaded from: classes.dex */
public final class PostNotificationsPermission extends DangerousPermission {
    public static final Parcelable.Creator<PostNotificationsPermission> CREATOR = new a(9);

    @Override // com.hjq.permissions.permission.base.IPermission
    public final String a() {
        return "android.permission.POST_NOTIFICATIONS";
    }
}
