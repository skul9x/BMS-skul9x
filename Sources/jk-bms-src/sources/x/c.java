package x;

import android.animation.Animator;

/* JADX INFO: loaded from: classes.dex */
public final class c implements Animator.AnimatorListener {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ d f740a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final /* synthetic */ e f741b;

    public c(e eVar, d dVar) {
        this.f741b = eVar;
        this.f740a = dVar;
    }

    @Override // android.animation.Animator.AnimatorListener
    public final void onAnimationRepeat(Animator animator) {
        e eVar = this.f741b;
        d dVar = this.f740a;
        eVar.a(1.0f, dVar, true);
        dVar.f752k = dVar.f746e;
        dVar.f753l = dVar.f747f;
        dVar.f754m = dVar.f748g;
        dVar.a((dVar.f751j + 1) % dVar.f750i.length);
        if (!eVar.f771f) {
            eVar.f770e += 1.0f;
            return;
        }
        eVar.f771f = false;
        animator.cancel();
        animator.setDuration(1332L);
        animator.start();
        if (dVar.f755n) {
            dVar.f755n = false;
        }
    }

    @Override // android.animation.Animator.AnimatorListener
    public final void onAnimationStart(Animator animator) {
        this.f741b.f770e = 0.0f;
    }

    @Override // android.animation.Animator.AnimatorListener
    public final void onAnimationCancel(Animator animator) {
    }

    @Override // android.animation.Animator.AnimatorListener
    public final void onAnimationEnd(Animator animator) {
    }
}
