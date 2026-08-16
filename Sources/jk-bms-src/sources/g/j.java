package g;

import android.app.job.JobParameters;
import android.app.job.JobWorkItem;
import android.content.Intent;

/* JADX INFO: loaded from: classes.dex */
public final class j implements h {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final JobWorkItem f450a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final /* synthetic */ k f451b;

    public j(k kVar, JobWorkItem jobWorkItem) {
        this.f451b = kVar;
        this.f450a = jobWorkItem;
    }

    @Override // g.h
    public final void a() {
        synchronized (this.f451b.f453b) {
            try {
                JobParameters jobParameters = this.f451b.f454c;
                if (jobParameters != null) {
                    jobParameters.completeWork(this.f450a);
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    @Override // g.h
    public final Intent b() {
        return this.f450a.getIntent();
    }
}
