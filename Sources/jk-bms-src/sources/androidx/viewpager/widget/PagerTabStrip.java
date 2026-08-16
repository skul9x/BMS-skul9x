package androidx.viewpager.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import android.widget.TextView;
import i.b;

/* JADX INFO: loaded from: classes.dex */
public class PagerTabStrip extends PagerTitleStrip {

    /* JADX INFO: renamed from: A, reason: collision with root package name */
    public final int f304A;

    /* JADX INFO: renamed from: B, reason: collision with root package name */
    public boolean f305B;

    /* JADX INFO: renamed from: C, reason: collision with root package name */
    public float f306C;
    public float D;

    /* JADX INFO: renamed from: E, reason: collision with root package name */
    public final int f307E;

    /* JADX INFO: renamed from: p, reason: collision with root package name */
    public int f308p;

    /* JADX INFO: renamed from: q, reason: collision with root package name */
    public final int f309q;

    /* JADX INFO: renamed from: r, reason: collision with root package name */
    public final int f310r;

    /* JADX INFO: renamed from: s, reason: collision with root package name */
    public final int f311s;

    /* JADX INFO: renamed from: t, reason: collision with root package name */
    public final int f312t;

    /* JADX INFO: renamed from: u, reason: collision with root package name */
    public final int f313u;

    /* JADX INFO: renamed from: v, reason: collision with root package name */
    public final Paint f314v;

    /* JADX INFO: renamed from: w, reason: collision with root package name */
    public final Rect f315w;

    /* JADX INFO: renamed from: x, reason: collision with root package name */
    public int f316x;
    public boolean y;

    /* JADX INFO: renamed from: z, reason: collision with root package name */
    public boolean f317z;

    public PagerTabStrip(Context context) {
        this(context, null);
    }

    @Override // androidx.viewpager.widget.PagerTitleStrip
    public final void c(int i2, float f2, boolean z2) {
        int height = getHeight();
        TextView textView = this.f322c;
        int left = textView.getLeft();
        int i3 = this.f313u;
        int right = textView.getRight() + i3;
        int i4 = height - this.f309q;
        Rect rect = this.f315w;
        rect.set(left - i3, i4, right, height);
        super.c(i2, f2, z2);
        this.f316x = (int) (Math.abs(f2 - 0.5f) * 2.0f * 255.0f);
        rect.union(textView.getLeft() - i3, i4, textView.getRight() + i3, height);
        invalidate(rect);
    }

    public boolean getDrawFullUnderline() {
        return this.y;
    }

    @Override // androidx.viewpager.widget.PagerTitleStrip
    public int getMinHeight() {
        return Math.max(super.getMinHeight(), this.f312t);
    }

    public int getTabIndicatorColor() {
        return this.f308p;
    }

    @Override // android.view.View
    public final void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int height = getHeight();
        TextView textView = this.f322c;
        int left = textView.getLeft();
        int i2 = this.f313u;
        int i3 = left - i2;
        int right = textView.getRight() + i2;
        int i4 = height - this.f309q;
        Paint paint = this.f314v;
        paint.setColor((this.f316x << 24) | (this.f308p & 16777215));
        float f2 = right;
        float f3 = height;
        canvas.drawRect(i3, i4, f2, f3, paint);
        if (this.y) {
            paint.setColor((this.f308p & 16777215) | (-16777216));
            canvas.drawRect(getPaddingLeft(), height - this.f304A, getWidth() - getPaddingRight(), f3, paint);
        }
    }

    @Override // android.view.View
    public final boolean onTouchEvent(MotionEvent motionEvent) {
        int action = motionEvent.getAction();
        if (action != 0 && this.f305B) {
            return false;
        }
        float x2 = motionEvent.getX();
        float y = motionEvent.getY();
        if (action == 0) {
            this.f306C = x2;
            this.D = y;
            this.f305B = false;
        } else if (action == 1) {
            TextView textView = this.f322c;
            int left = textView.getLeft();
            int i2 = this.f313u;
            if (x2 < left - i2) {
                ViewPager viewPager = this.f320a;
                viewPager.setCurrentItem(viewPager.getCurrentItem() - 1);
            } else if (x2 > textView.getRight() + i2) {
                ViewPager viewPager2 = this.f320a;
                viewPager2.setCurrentItem(viewPager2.getCurrentItem() + 1);
            }
        } else if (action == 2) {
            float fAbs = Math.abs(x2 - this.f306C);
            float f2 = this.f307E;
            if (fAbs > f2 || Math.abs(y - this.D) > f2) {
                this.f305B = true;
            }
        }
        return true;
    }

    @Override // android.view.View
    public void setBackgroundColor(int i2) {
        super.setBackgroundColor(i2);
        if (this.f317z) {
            return;
        }
        this.y = (i2 & (-16777216)) == 0;
    }

    @Override // android.view.View
    public void setBackgroundDrawable(Drawable drawable) {
        super.setBackgroundDrawable(drawable);
        if (this.f317z) {
            return;
        }
        this.y = drawable == null;
    }

    @Override // android.view.View
    public void setBackgroundResource(int i2) {
        super.setBackgroundResource(i2);
        if (this.f317z) {
            return;
        }
        this.y = i2 == 0;
    }

    public void setDrawFullUnderline(boolean z2) {
        this.y = z2;
        this.f317z = true;
        invalidate();
    }

    @Override // android.view.View
    public final void setPadding(int i2, int i3, int i4, int i5) {
        int i6 = this.f310r;
        if (i5 < i6) {
            i5 = i6;
        }
        super.setPadding(i2, i3, i4, i5);
    }

    public void setTabIndicatorColor(int i2) {
        this.f308p = i2;
        this.f314v.setColor(i2);
        invalidate();
    }

    public void setTabIndicatorColorResource(int i2) {
        setTabIndicatorColor(b.a(getContext(), i2));
    }

    @Override // androidx.viewpager.widget.PagerTitleStrip
    public void setTextSpacing(int i2) {
        int i3 = this.f311s;
        if (i2 < i3) {
            i2 = i3;
        }
        super.setTextSpacing(i2);
    }

    public PagerTabStrip(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        Paint paint = new Paint();
        this.f314v = paint;
        this.f315w = new Rect();
        this.f316x = 255;
        this.y = false;
        this.f317z = false;
        int i2 = this.f332m;
        this.f308p = i2;
        paint.setColor(i2);
        float f2 = context.getResources().getDisplayMetrics().density;
        this.f309q = (int) ((3.0f * f2) + 0.5f);
        this.f310r = (int) ((6.0f * f2) + 0.5f);
        this.f311s = (int) (64.0f * f2);
        this.f313u = (int) ((16.0f * f2) + 0.5f);
        this.f304A = (int) ((1.0f * f2) + 0.5f);
        this.f312t = (int) ((f2 * 32.0f) + 0.5f);
        this.f307E = ViewConfiguration.get(context).getScaledTouchSlop();
        setPadding(getPaddingLeft(), getPaddingTop(), getPaddingRight(), getPaddingBottom());
        setTextSpacing(getTextSpacing());
        setWillNotDraw(false);
        this.f321b.setFocusable(true);
        this.f321b.setOnClickListener(new A.b(this, 0));
        this.f323d.setFocusable(true);
        this.f323d.setOnClickListener(new A.b(this, 1));
        if (getBackground() == null) {
            this.y = true;
        }
    }
}
