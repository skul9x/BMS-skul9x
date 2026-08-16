package A;

import android.database.DataSetObserver;
import androidx.viewpager.widget.PagerTitleStrip;

/* JADX INFO: loaded from: classes.dex */
public final class c extends DataSetObserver implements n, m {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ PagerTitleStrip f2a;

    public c(PagerTitleStrip pagerTitleStrip) {
        this.f2a = pagerTitleStrip;
    }

    @Override // android.database.DataSetObserver
    public final void onChanged() {
        PagerTitleStrip pagerTitleStrip = this.f2a;
        int currentItem = pagerTitleStrip.f320a.getCurrentItem();
        pagerTitleStrip.f320a.getAdapter();
        pagerTitleStrip.b(currentItem);
        float f2 = pagerTitleStrip.f325f;
        if (f2 < 0.0f) {
            f2 = 0.0f;
        }
        pagerTitleStrip.c(pagerTitleStrip.f320a.getCurrentItem(), f2, true);
    }
}
