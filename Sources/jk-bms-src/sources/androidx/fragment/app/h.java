package androidx.fragment.app;

import android.os.Handler;
import android.os.Message;

/* JADX INFO: loaded from: classes.dex */
public final class h extends Handler {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ FragmentActivity f209a;

    public h(FragmentActivity fragmentActivity) {
        this.f209a = fragmentActivity;
    }

    @Override // android.os.Handler
    public final void handleMessage(Message message) {
        if (message.what != 2) {
            super.handleMessage(message);
            return;
        }
        FragmentActivity fragmentActivity = this.f209a;
        l lVar = (l) ((i) fragmentActivity.f159c.f110a).f213d;
        lVar.f226k = false;
        lVar.f227l = false;
        lVar.c(4);
        ((l) ((i) fragmentActivity.f159c.f110a).f213d).f();
    }
}
