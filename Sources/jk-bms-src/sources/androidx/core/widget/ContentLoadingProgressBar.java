package androidx.core.widget;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.ProgressBar;

/* JADX INFO: loaded from: classes.dex */
public class ContentLoadingProgressBar extends ProgressBar {

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public static final /* synthetic */ int f75c = 0;

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final a f76a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final a f77b;

    public ContentLoadingProgressBar(Context context) {
        this(context, null);
    }

    @Override // android.widget.ProgressBar, android.view.View
    public final void onAttachedToWindow() {
        super.onAttachedToWindow();
        removeCallbacks(this.f76a);
        removeCallbacks(this.f77b);
    }

    @Override // android.widget.ProgressBar, android.view.View
    public final void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        removeCallbacks(this.f76a);
        removeCallbacks(this.f77b);
    }

    /* JADX WARN: Type inference failed for: r2v1, types: [androidx.core.widget.a] */
    /* JADX WARN: Type inference failed for: r2v2, types: [androidx.core.widget.a] */
    public ContentLoadingProgressBar(Context context, AttributeSet attributeSet) {
        super(context, attributeSet, 0);
        final int i2 = 0;
        this.f76a = new Runnable(this) { // from class: androidx.core.widget.a

            /* JADX INFO: renamed from: b, reason: collision with root package name */
            public final /* synthetic */ ContentLoadingProgressBar f108b;

            {
                this.f108b = this;
            }

            @Override // java.lang.Runnable
            public final void run() {
                ContentLoadingProgressBar contentLoadingProgressBar = this.f108b;
                switch (i2) {
                    case 0:
                        int i3 = ContentLoadingProgressBar.f75c;
                        contentLoadingProgressBar.setVisibility(8);
                        break;
                    default:
                        int i4 = ContentLoadingProgressBar.f75c;
                        contentLoadingProgressBar.getClass();
                        System.currentTimeMillis();
                        contentLoadingProgressBar.setVisibility(0);
                        break;
                }
            }
        };
        final int i3 = 1;
        this.f77b = new Runnable(this) { // from class: androidx.core.widget.a

            /* JADX INFO: renamed from: b, reason: collision with root package name */
            public final /* synthetic */ ContentLoadingProgressBar f108b;

            {
                this.f108b = this;
            }

            @Override // java.lang.Runnable
            public final void run() {
                ContentLoadingProgressBar contentLoadingProgressBar = this.f108b;
                switch (i3) {
                    case 0:
                        int i4 = ContentLoadingProgressBar.f75c;
                        contentLoadingProgressBar.setVisibility(8);
                        break;
                    default:
                        int i5 = ContentLoadingProgressBar.f75c;
                        contentLoadingProgressBar.getClass();
                        System.currentTimeMillis();
                        contentLoadingProgressBar.setVisibility(0);
                        break;
                }
            }
        };
    }
}
