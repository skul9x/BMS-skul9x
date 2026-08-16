package x;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Animatable;
import android.graphics.drawable.Drawable;
import android.view.animation.LinearInterpolator;

/* JADX INFO: loaded from: classes.dex */
public final class e extends Drawable implements Animatable {

    /* JADX INFO: renamed from: g, reason: collision with root package name */
    public static final LinearInterpolator f763g = new LinearInterpolator();

    /* JADX INFO: renamed from: h, reason: collision with root package name */
    public static final s.a f764h = new s.a(s.a.f679c);

    /* JADX INFO: renamed from: i, reason: collision with root package name */
    public static final int[] f765i = {-16777216};

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final d f766a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public float f767b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public final Resources f768c;

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public final ValueAnimator f769d;

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public float f770e;

    /* JADX INFO: renamed from: f, reason: collision with root package name */
    public boolean f771f;

    public e(Context context) {
        context.getClass();
        this.f768c = context.getResources();
        d dVar = new d();
        this.f766a = dVar;
        dVar.f750i = f765i;
        dVar.a(0);
        dVar.f749h = 2.5f;
        dVar.f743b.setStrokeWidth(2.5f);
        invalidateSelf();
        ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, 1.0f);
        valueAnimatorOfFloat.addUpdateListener(new b(this, dVar));
        valueAnimatorOfFloat.setRepeatCount(-1);
        valueAnimatorOfFloat.setRepeatMode(1);
        valueAnimatorOfFloat.setInterpolator(f763g);
        valueAnimatorOfFloat.addListener(new c(this, dVar));
        this.f769d = valueAnimatorOfFloat;
    }

    public static void d(float f2, d dVar) {
        if (f2 <= 0.75f) {
            dVar.f762u = dVar.f750i[dVar.f751j];
            return;
        }
        float f3 = (f2 - 0.75f) / 0.25f;
        int[] iArr = dVar.f750i;
        int i2 = dVar.f751j;
        int i3 = iArr[i2];
        int i4 = iArr[(i2 + 1) % iArr.length];
        int i5 = (i3 >> 24) & 255;
        int i6 = (i3 >> 16) & 255;
        int i7 = (i3 >> 8) & 255;
        int i8 = i3 & 255;
        dVar.f762u = ((i5 + ((int) ((((i4 >> 24) & 255) - i5) * f3))) << 24) | ((i6 + ((int) ((((i4 >> 16) & 255) - i6) * f3))) << 16) | ((i7 + ((int) ((((i4 >> 8) & 255) - i7) * f3))) << 8) | (i8 + ((int) (f3 * ((i4 & 255) - i8))));
    }

    public final void a(float f2, d dVar, boolean z2) {
        float interpolation;
        float interpolation2;
        if (this.f771f) {
            d(f2, dVar);
            float fFloor = (float) (Math.floor(dVar.f754m / 0.8f) + 1.0d);
            float f3 = dVar.f752k;
            float f4 = dVar.f753l;
            dVar.f746e = (((f4 - 0.01f) - f3) * f2) + f3;
            dVar.f747f = f4;
            float f5 = dVar.f754m;
            dVar.f748g = ((fFloor - f5) * f2) + f5;
            return;
        }
        if (f2 != 1.0f || z2) {
            float f6 = dVar.f754m;
            s.a aVar = f764h;
            if (f2 < 0.5f) {
                interpolation = dVar.f752k;
                interpolation2 = (aVar.getInterpolation(f2 / 0.5f) * 0.79f) + 0.01f + interpolation;
            } else {
                float f7 = dVar.f752k + 0.79f;
                interpolation = f7 - (((1.0f - aVar.getInterpolation((f2 - 0.5f) / 0.5f)) * 0.79f) + 0.01f);
                interpolation2 = f7;
            }
            float f8 = (0.20999998f * f2) + f6;
            float f9 = (f2 + this.f770e) * 216.0f;
            dVar.f746e = interpolation;
            dVar.f747f = interpolation2;
            dVar.f748g = f8;
            this.f767b = f9;
        }
    }

    public final void b(float f2, float f3, float f4, float f5) {
        float f6 = this.f768c.getDisplayMetrics().density;
        float f7 = f3 * f6;
        d dVar = this.f766a;
        dVar.f749h = f7;
        dVar.f743b.setStrokeWidth(f7);
        dVar.f758q = f2 * f6;
        dVar.a(0);
        dVar.f759r = (int) (f4 * f6);
        dVar.f760s = (int) (f5 * f6);
    }

    public final void c(int i2) {
        if (i2 == 0) {
            b(11.0f, 3.0f, 12.0f, 6.0f);
        } else {
            b(7.5f, 2.5f, 10.0f, 5.0f);
        }
        invalidateSelf();
    }

    @Override // android.graphics.drawable.Drawable
    public final void draw(Canvas canvas) {
        Rect bounds = getBounds();
        canvas.save();
        canvas.rotate(this.f767b, bounds.exactCenterX(), bounds.exactCenterY());
        d dVar = this.f766a;
        RectF rectF = dVar.f742a;
        float f2 = dVar.f758q;
        float fMin = (dVar.f749h / 2.0f) + f2;
        if (f2 <= 0.0f) {
            fMin = (Math.min(bounds.width(), bounds.height()) / 2.0f) - Math.max((dVar.f759r * dVar.f757p) / 2.0f, dVar.f749h / 2.0f);
        }
        rectF.set(bounds.centerX() - fMin, bounds.centerY() - fMin, bounds.centerX() + fMin, bounds.centerY() + fMin);
        float f3 = dVar.f746e;
        float f4 = dVar.f748g;
        float f5 = (f3 + f4) * 360.0f;
        float f6 = ((dVar.f747f + f4) * 360.0f) - f5;
        Paint paint = dVar.f743b;
        paint.setColor(dVar.f762u);
        paint.setAlpha(dVar.f761t);
        float f7 = dVar.f749h / 2.0f;
        rectF.inset(f7, f7);
        canvas.drawCircle(rectF.centerX(), rectF.centerY(), rectF.width() / 2.0f, dVar.f745d);
        float f8 = -f7;
        rectF.inset(f8, f8);
        canvas.drawArc(rectF, f5, f6, false, paint);
        if (dVar.f755n) {
            Path path = dVar.f756o;
            if (path == null) {
                Path path2 = new Path();
                dVar.f756o = path2;
                path2.setFillType(Path.FillType.EVEN_ODD);
            } else {
                path.reset();
            }
            float fMin2 = Math.min(rectF.width(), rectF.height()) / 2.0f;
            float f9 = (dVar.f759r * dVar.f757p) / 2.0f;
            dVar.f756o.moveTo(0.0f, 0.0f);
            dVar.f756o.lineTo(dVar.f759r * dVar.f757p, 0.0f);
            Path path3 = dVar.f756o;
            float f10 = dVar.f759r;
            float f11 = dVar.f757p;
            path3.lineTo((f10 * f11) / 2.0f, dVar.f760s * f11);
            dVar.f756o.offset((rectF.centerX() + fMin2) - f9, (dVar.f749h / 2.0f) + rectF.centerY());
            dVar.f756o.close();
            Paint paint2 = dVar.f744c;
            paint2.setColor(dVar.f762u);
            paint2.setAlpha(dVar.f761t);
            canvas.save();
            canvas.rotate(f5 + f6, rectF.centerX(), rectF.centerY());
            canvas.drawPath(dVar.f756o, paint2);
            canvas.restore();
        }
        canvas.restore();
    }

    @Override // android.graphics.drawable.Drawable
    public final int getAlpha() {
        return this.f766a.f761t;
    }

    @Override // android.graphics.drawable.Drawable
    public final int getOpacity() {
        return -3;
    }

    @Override // android.graphics.drawable.Animatable
    public final boolean isRunning() {
        return this.f769d.isRunning();
    }

    @Override // android.graphics.drawable.Drawable
    public final void setAlpha(int i2) {
        this.f766a.f761t = i2;
        invalidateSelf();
    }

    @Override // android.graphics.drawable.Drawable
    public final void setColorFilter(ColorFilter colorFilter) {
        this.f766a.f743b.setColorFilter(colorFilter);
        invalidateSelf();
    }

    @Override // android.graphics.drawable.Animatable
    public final void start() {
        this.f769d.cancel();
        d dVar = this.f766a;
        float f2 = dVar.f746e;
        dVar.f752k = f2;
        float f3 = dVar.f747f;
        dVar.f753l = f3;
        dVar.f754m = dVar.f748g;
        if (f3 != f2) {
            this.f771f = true;
            this.f769d.setDuration(666L);
            this.f769d.start();
            return;
        }
        dVar.a(0);
        dVar.f752k = 0.0f;
        dVar.f753l = 0.0f;
        dVar.f754m = 0.0f;
        dVar.f746e = 0.0f;
        dVar.f747f = 0.0f;
        dVar.f748g = 0.0f;
        this.f769d.setDuration(1332L);
        this.f769d.start();
    }

    @Override // android.graphics.drawable.Animatable
    public final void stop() {
        this.f769d.cancel();
        this.f767b = 0.0f;
        d dVar = this.f766a;
        if (dVar.f755n) {
            dVar.f755n = false;
        }
        dVar.a(0);
        dVar.f752k = 0.0f;
        dVar.f753l = 0.0f;
        dVar.f754m = 0.0f;
        dVar.f746e = 0.0f;
        dVar.f747f = 0.0f;
        dVar.f748g = 0.0f;
        invalidateSelf();
    }
}
