package org.qtproject.qt.android;

import android.app.Activity;
import android.view.MenuItem;
import android.widget.PopupMenu;

/* JADX INFO: renamed from: org.qtproject.qt.android.m, reason: case insensitive filesystem */
/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class C0026m implements PopupMenu.OnMenuItemClickListener {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ Activity f613a;

    public /* synthetic */ C0026m(Activity activity) {
        this.f613a = activity;
    }

    @Override // android.widget.PopupMenu.OnMenuItemClickListener
    public final boolean onMenuItemClick(MenuItem menuItem) {
        return this.f613a.onContextItemSelected(menuItem);
    }
}
