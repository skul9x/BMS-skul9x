package x;

import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

/* JADX INFO: loaded from: classes.dex */
public final class d {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final RectF f742a = new RectF();

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final Paint f743b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public final Paint f744c;

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public final Paint f745d;

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public float f746e;

    /* JADX INFO: renamed from: f, reason: collision with root package name */
    public float f747f;

    /* JADX INFO: renamed from: g, reason: collision with root package name */
    public float f748g;

    /* JADX INFO: renamed from: h, reason: collision with root package name */
    public float f749h;

    /* JADX INFO: renamed from: i, reason: collision with root package name */
    public int[] f750i;

    /* JADX INFO: renamed from: j, reason: collision with root package name */
    public int f751j;

    /* JADX INFO: renamed from: k, reason: collision with root package name */
    public float f752k;

    /* JADX INFO: renamed from: l, reason: collision with root package name */
    public float f753l;

    /* JADX INFO: renamed from: m, reason: collision with root package name */
    public float f754m;

    /* JADX INFO: renamed from: n, reason: collision with root package name */
    public boolean f755n;

    /* JADX INFO: renamed from: o, reason: collision with root package name */
    public Path f756o;

    /* JADX INFO: renamed from: p, reason: collision with root package name */
    public float f757p;

    /* JADX INFO: renamed from: q, reason: collision with root package name */
    public float f758q;

    /* JADX INFO: renamed from: r, reason: collision with root package name */
    public int f759r;

    /* JADX INFO: renamed from: s, reason: collision with root package name */
    public int f760s;

    /* JADX INFO: renamed from: t, reason: collision with root package name */
    public int f761t;

    /* JADX INFO: renamed from: u, reason: collision with root package name */
    public int f762u;

    public d() {
        Paint paint = new Paint();
        this.f743b = paint;
        Paint paint2 = new Paint();
        this.f744c = paint2;
        Paint paint3 = new Paint();
        this.f745d = paint3;
        this.f746e = 0.0f;
        this.f747f = 0.0f;
        this.f748g = 0.0f;
        this.f749h = 5.0f;
        this.f757p = 1.0f;
        this.f761t = 255;
        paint.setStrokeCap(Paint.Cap.SQUARE);
        paint.setAntiAlias(true);
        paint.setStyle(Paint.Style.STROKE);
        paint2.setStyle(Paint.Style.FILL);
        paint2.setAntiAlias(true);
        paint3.setColor(0);
    }

    public final void a(int i2) {
        this.f751j = i2;
        this.f762u = this.f750i[i2];
    }
}
