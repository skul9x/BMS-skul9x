package g;

import android.app.job.JobParameters;
import android.app.job.JobServiceEngine;
import android.app.job.JobWorkItem;
import androidx.core.app.JobIntentService;

/* JADX INFO: loaded from: classes.dex */
public final class k extends JobServiceEngine {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final JobIntentService f452a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final Object f453b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public JobParameters f454c;

    public k(JobIntentService jobIntentService) {
        super(jobIntentService);
        this.f453b = new Object();
        this.f452a = jobIntentService;
    }

    public final j a() {
        synchronized (this.f453b) {
            try {
                JobParameters jobParameters = this.f454c;
                if (jobParameters == null) {
                    return null;
                }
                JobWorkItem jobWorkItemDequeueWork = jobParameters.dequeueWork();
                if (jobWorkItemDequeueWork == null) {
                    return null;
                }
                jobWorkItemDequeueWork.getIntent().setExtrasClassLoader(this.f452a.getClassLoader());
                return new j(this, jobWorkItemDequeueWork);
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    public final boolean onStartJob(JobParameters jobParameters) {
        this.f454c = jobParameters;
        this.f452a.a(false);
        return true;
    }

    public final boolean onStopJob(JobParameters jobParameters) {
        e eVar = this.f452a.f48c;
        if (eVar != null) {
            eVar.cancel(false);
        }
        synchronized (this.f453b) {
            this.f454c = null;
        }
        return true;
    }
}
