package com.hjq.permissions.permission.special;

import B.a;
import android.os.Parcelable;
import com.hjq.permissions.permission.common.SpecialPermission;

/* JADX INFO: loaded from: classes.dex */
public final class BindVpnServicePermission extends SpecialPermission {
    public static final Parcelable.Creator<BindVpnServicePermission> CREATOR = new a(27);

    @Override // com.hjq.permissions.permission.base.IPermission
    public final String a() {
        return "android.permission.BIND_VPN_SERVICE";
    }
}
