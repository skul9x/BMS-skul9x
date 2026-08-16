package g;

import android.app.NotificationManager;
import android.content.Context;
import java.util.HashSet;

/* JADX INFO: loaded from: classes.dex */
public final class m {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final NotificationManager f455a;

    static {
        new HashSet();
    }

    public m(Context context) {
        this.f455a = (NotificationManager) context.getSystemService("notification");
    }
}
