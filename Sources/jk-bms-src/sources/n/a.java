package n;

import android.os.Bundle;
import android.text.style.ClickableSpan;
import android.view.View;

/* JADX INFO: loaded from: classes.dex */
public final class a extends ClickableSpan {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final int f531a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final j f532b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public final int f533c;

    public a(int i2, j jVar, int i3) {
        this.f531a = i2;
        this.f532b = jVar;
        this.f533c = i3;
    }

    @Override // android.text.style.ClickableSpan
    public final void onClick(View view) {
        Bundle bundle = new Bundle();
        bundle.putInt("ACCESSIBILITY_CLICKABLE_SPAN_ID", this.f531a);
        this.f532b.f543a.performAction(this.f533c, bundle);
    }
}
