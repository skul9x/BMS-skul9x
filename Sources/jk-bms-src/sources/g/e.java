package g;

import android.os.AsyncTask;
import androidx.core.app.JobIntentService;

/* JADX INFO: loaded from: classes.dex */
public final class e extends AsyncTask {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ JobIntentService f443a;

    public e(JobIntentService jobIntentService) {
        this.f443a = jobIntentService;
    }

    @Override // android.os.AsyncTask
    public final Object doInBackground(Object[] objArr) {
        h hVarA;
        while (true) {
            JobIntentService jobIntentService = this.f443a;
            k kVar = jobIntentService.f46a;
            if (kVar != null) {
                hVarA = kVar.a();
            } else {
                synchronized (jobIntentService.f50e) {
                    try {
                        hVarA = jobIntentService.f50e.size() > 0 ? (h) jobIntentService.f50e.remove(0) : null;
                    } catch (Throwable th) {
                        throw th;
                    }
                }
            }
            if (hVarA == null) {
                return null;
            }
            JobIntentService jobIntentService2 = this.f443a;
            hVarA.b();
            jobIntentService2.b();
            hVarA.a();
        }
    }

    @Override // android.os.AsyncTask
    public final void onCancelled(Object obj) {
        this.f443a.c();
    }

    @Override // android.os.AsyncTask
    public final void onPostExecute(Object obj) {
        this.f443a.c();
    }
}
