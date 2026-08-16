package androidx.lifecycle;

import android.app.Activity;

/* JADX INFO: loaded from: classes.dex */
public abstract class h {
    /* JADX WARN: Multi-variable type inference failed */
    public static void a(Activity activity, d dVar) {
        E.a.f(activity, "activity");
        E.a.f(dVar, "event");
        if (activity instanceof f) {
            g gVarA = ((f) activity).a();
            if (gVarA instanceof g) {
                gVarA.getClass();
                gVarA.a("handleLifecycleEvent");
                gVarA.b(dVar.getTargetState());
            }
        }
    }
}
