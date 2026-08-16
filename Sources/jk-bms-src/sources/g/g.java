package g;

import android.content.Intent;
import androidx.core.app.JobIntentService;

/* JADX INFO: loaded from: classes.dex */
public final class g implements h {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final Intent f447a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final int f448b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public final /* synthetic */ JobIntentService f449c;

    public g(JobIntentService jobIntentService, Intent intent, int i2) {
        this.f449c = jobIntentService;
        this.f447a = intent;
        this.f448b = i2;
    }

    @Override // g.h
    public final void a() {
        this.f449c.stopSelf(this.f448b);
    }

    @Override // g.h
    public final Intent b() {
        return this.f447a;
    }
}
