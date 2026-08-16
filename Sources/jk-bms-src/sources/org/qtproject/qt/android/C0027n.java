package org.qtproject.qt.android;

import android.widget.PopupMenu;

/* JADX INFO: renamed from: org.qtproject.qt.android.n, reason: case insensitive filesystem */
/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class C0027n implements PopupMenu.OnDismissListener {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ int f614a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final /* synthetic */ Object f615b;

    public /* synthetic */ C0027n(Object obj, int i2) {
        this.f614a = i2;
        this.f615b = obj;
    }

    @Override // android.widget.PopupMenu.OnDismissListener
    public final void onDismiss(PopupMenu popupMenu) {
        switch (this.f614a) {
            case 0:
                ((QtActivityDelegate.AnonymousClass3) this.f615b).lambda$onGlobalLayout$0(popupMenu);
                break;
            default:
                ((QtEmbeddedDelegate) this.f615b).lambda$openContextMenu$2(popupMenu);
                break;
        }
    }
}
