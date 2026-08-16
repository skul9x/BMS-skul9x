package androidx.viewpager.widget;

import A.c;
import A.d;
import A.i;
import A.n;
import android.R;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.TextView;
import java.util.ArrayList;

/* JADX INFO: loaded from: classes.dex */
@i
public class PagerTitleStrip extends ViewGroup {

    /* JADX INFO: renamed from: n, reason: collision with root package name */
    public static final int[] f318n = {R.attr.textAppearance, R.attr.textSize, R.attr.textColor, R.attr.gravity};

    /* JADX INFO: renamed from: o, reason: collision with root package name */
    public static final int[] f319o = {R.attr.textAllCaps};

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public ViewPager f320a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final TextView f321b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public final TextView f322c;

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public final TextView f323d;

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public int f324e;

    /* JADX INFO: renamed from: f, reason: collision with root package name */
    public float f325f;

    /* JADX INFO: renamed from: g, reason: collision with root package name */
    public int f326g;

    /* JADX INFO: renamed from: h, reason: collision with root package name */
    public int f327h;

    /* JADX INFO: renamed from: i, reason: collision with root package name */
    public boolean f328i;

    /* JADX INFO: renamed from: j, reason: collision with root package name */
    public boolean f329j;

    /* JADX INFO: renamed from: k, reason: collision with root package name */
    public final c f330k;

    /* JADX INFO: renamed from: l, reason: collision with root package name */
    public int f331l;

    /* JADX INFO: renamed from: m, reason: collision with root package name */
    public int f332m;

    public PagerTitleStrip(Context context) {
        this(context, null);
    }

    private static void setSingleLineAllCaps(TextView textView) {
        Context context = textView.getContext();
        d dVar = new d();
        dVar.f3a = context.getResources().getConfiguration().locale;
        textView.setTransformationMethod(dVar);
    }

    public final void a() {
        ViewPager viewPager = this.f320a;
        if (viewPager != null) {
            this.f324e = -1;
            this.f325f = -1.0f;
            b(viewPager.getCurrentItem());
            requestLayout();
        }
    }

    public final void b(int i2) {
        this.f328i = true;
        TextView textView = this.f321b;
        textView.setText((CharSequence) null);
        TextView textView2 = this.f322c;
        textView2.setText((CharSequence) null);
        TextView textView3 = this.f323d;
        textView3.setText((CharSequence) null);
        int iMakeMeasureSpec = View.MeasureSpec.makeMeasureSpec(Math.max(0, (int) (((getWidth() - getPaddingLeft()) - getPaddingRight()) * 0.8f)), Integer.MIN_VALUE);
        int iMakeMeasureSpec2 = View.MeasureSpec.makeMeasureSpec(Math.max(0, (getHeight() - getPaddingTop()) - getPaddingBottom()), Integer.MIN_VALUE);
        textView.measure(iMakeMeasureSpec, iMakeMeasureSpec2);
        textView2.measure(iMakeMeasureSpec, iMakeMeasureSpec2);
        textView3.measure(iMakeMeasureSpec, iMakeMeasureSpec2);
        this.f324e = i2;
        if (!this.f329j) {
            c(i2, this.f325f, false);
        }
        this.f328i = false;
    }

    public void c(int i2, float f2, boolean z2) {
        int i3;
        int i4;
        int i5;
        int i6;
        if (i2 != this.f324e) {
            this.f320a.getAdapter();
            b(i2);
        } else if (!z2 && f2 == this.f325f) {
            return;
        }
        this.f329j = true;
        TextView textView = this.f321b;
        int measuredWidth = textView.getMeasuredWidth();
        TextView textView2 = this.f322c;
        int measuredWidth2 = textView2.getMeasuredWidth();
        TextView textView3 = this.f323d;
        int measuredWidth3 = textView3.getMeasuredWidth();
        int i7 = measuredWidth2 / 2;
        int width = getWidth();
        int height = getHeight();
        int paddingLeft = getPaddingLeft();
        int paddingRight = getPaddingRight();
        int paddingTop = getPaddingTop();
        int paddingBottom = getPaddingBottom();
        int i8 = paddingRight + i7;
        int i9 = (width - (paddingLeft + i7)) - i8;
        float f3 = f2 + 0.5f;
        if (f3 > 1.0f) {
            f3 -= 1.0f;
        }
        int i10 = ((width - i8) - ((int) (i9 * f3))) - i7;
        int i11 = measuredWidth2 + i10;
        int baseline = textView.getBaseline();
        int baseline2 = textView2.getBaseline();
        int baseline3 = textView3.getBaseline();
        int iMax = Math.max(Math.max(baseline, baseline2), baseline3);
        int i12 = iMax - baseline;
        int i13 = iMax - baseline2;
        int i14 = iMax - baseline3;
        int iMax2 = Math.max(Math.max(textView.getMeasuredHeight() + i12, textView2.getMeasuredHeight() + i13), textView3.getMeasuredHeight() + i14);
        int i15 = this.f327h & 112;
        if (i15 != 16) {
            if (i15 != 80) {
                i4 = i12 + paddingTop;
                i5 = i13 + paddingTop;
                i6 = paddingTop + i14;
            } else {
                i3 = (height - paddingBottom) - iMax2;
            }
            textView2.layout(i10, i5, i11, textView2.getMeasuredHeight() + i5);
            int iMin = Math.min(paddingLeft, (i10 - this.f326g) - measuredWidth);
            textView.layout(iMin, i4, measuredWidth + iMin, textView.getMeasuredHeight() + i4);
            int iMax3 = Math.max((width - paddingRight) - measuredWidth3, i11 + this.f326g);
            textView3.layout(iMax3, i6, iMax3 + measuredWidth3, textView3.getMeasuredHeight() + i6);
            this.f325f = f2;
            this.f329j = false;
        }
        i3 = (((height - paddingTop) - paddingBottom) - iMax2) / 2;
        i4 = i12 + i3;
        i5 = i13 + i3;
        i6 = i3 + i14;
        textView2.layout(i10, i5, i11, textView2.getMeasuredHeight() + i5);
        int iMin2 = Math.min(paddingLeft, (i10 - this.f326g) - measuredWidth);
        textView.layout(iMin2, i4, measuredWidth + iMin2, textView.getMeasuredHeight() + i4);
        int iMax4 = Math.max((width - paddingRight) - measuredWidth3, i11 + this.f326g);
        textView3.layout(iMax4, i6, iMax4 + measuredWidth3, textView3.getMeasuredHeight() + i6);
        this.f325f = f2;
        this.f329j = false;
    }

    public int getMinHeight() {
        Drawable background = getBackground();
        if (background != null) {
            return background.getIntrinsicHeight();
        }
        return 0;
    }

    public int getTextSpacing() {
        return this.f326g;
    }

    @Override // android.view.ViewGroup, android.view.View
    public final void onAttachedToWindow() {
        super.onAttachedToWindow();
        ViewParent parent = getParent();
        if (!(parent instanceof ViewPager)) {
            throw new IllegalStateException("PagerTitleStrip must be a direct child of a ViewPager.");
        }
        ViewPager viewPager = (ViewPager) parent;
        viewPager.getAdapter();
        c cVar = this.f330k;
        viewPager.f336E = cVar;
        if (viewPager.F == null) {
            viewPager.F = new ArrayList();
        }
        viewPager.F.add(cVar);
        this.f320a = viewPager;
        a();
    }

    @Override // android.view.ViewGroup, android.view.View
    public final void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        ViewPager viewPager = this.f320a;
        if (viewPager != null) {
            viewPager.getAdapter();
            a();
            ViewPager viewPager2 = this.f320a;
            n nVar = viewPager2.f336E;
            viewPager2.f336E = null;
            ArrayList arrayList = viewPager2.F;
            if (arrayList != null) {
                arrayList.remove(this.f330k);
            }
            this.f320a = null;
        }
    }

    @Override // android.view.ViewGroup, android.view.View
    public final void onLayout(boolean z2, int i2, int i3, int i4, int i5) {
        if (this.f320a != null) {
            float f2 = this.f325f;
            if (f2 < 0.0f) {
                f2 = 0.0f;
            }
            c(this.f324e, f2, true);
        }
    }

    @Override // android.view.View
    public final void onMeasure(int i2, int i3) {
        int iMax;
        if (View.MeasureSpec.getMode(i2) != 1073741824) {
            throw new IllegalStateException("Must measure with an exact width");
        }
        int paddingBottom = getPaddingBottom() + getPaddingTop();
        int childMeasureSpec = ViewGroup.getChildMeasureSpec(i3, paddingBottom, -2);
        int size = View.MeasureSpec.getSize(i2);
        int childMeasureSpec2 = ViewGroup.getChildMeasureSpec(i2, (int) (size * 0.2f), -2);
        this.f321b.measure(childMeasureSpec2, childMeasureSpec);
        TextView textView = this.f322c;
        textView.measure(childMeasureSpec2, childMeasureSpec);
        this.f323d.measure(childMeasureSpec2, childMeasureSpec);
        if (View.MeasureSpec.getMode(i3) == 1073741824) {
            iMax = View.MeasureSpec.getSize(i3);
        } else {
            iMax = Math.max(getMinHeight(), textView.getMeasuredHeight() + paddingBottom);
        }
        setMeasuredDimension(size, View.resolveSizeAndState(iMax, i3, textView.getMeasuredState() << 16));
    }

    @Override // android.view.View, android.view.ViewParent
    public final void requestLayout() {
        if (this.f328i) {
            return;
        }
        super.requestLayout();
    }

    public void setGravity(int i2) {
        this.f327h = i2;
        requestLayout();
    }

    public void setNonPrimaryAlpha(float f2) {
        int i2 = ((int) (f2 * 255.0f)) & 255;
        this.f331l = i2;
        int i3 = (i2 << 24) | (this.f332m & 16777215);
        this.f321b.setTextColor(i3);
        this.f323d.setTextColor(i3);
    }

    public void setTextColor(int i2) {
        this.f332m = i2;
        this.f322c.setTextColor(i2);
        int i3 = (this.f331l << 24) | (this.f332m & 16777215);
        this.f321b.setTextColor(i3);
        this.f323d.setTextColor(i3);
    }

    public void setTextSpacing(int i2) {
        this.f326g = i2;
        requestLayout();
    }

    public PagerTitleStrip(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.f324e = -1;
        this.f325f = -1.0f;
        this.f330k = new c(this);
        TextView textView = new TextView(context);
        this.f321b = textView;
        addView(textView);
        TextView textView2 = new TextView(context);
        this.f322c = textView2;
        addView(textView2);
        TextView textView3 = new TextView(context);
        this.f323d = textView3;
        addView(textView3);
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, f318n);
        boolean z2 = false;
        int resourceId = typedArrayObtainStyledAttributes.getResourceId(0, 0);
        if (resourceId != 0) {
            textView.setTextAppearance(resourceId);
            textView2.setTextAppearance(resourceId);
            textView3.setTextAppearance(resourceId);
        }
        int dimensionPixelSize = typedArrayObtainStyledAttributes.getDimensionPixelSize(1, 0);
        if (dimensionPixelSize != 0) {
            float f2 = dimensionPixelSize;
            textView.setTextSize(0, f2);
            textView2.setTextSize(0, f2);
            textView3.setTextSize(0, f2);
        }
        if (typedArrayObtainStyledAttributes.hasValue(2)) {
            int color = typedArrayObtainStyledAttributes.getColor(2, 0);
            textView.setTextColor(color);
            textView2.setTextColor(color);
            textView3.setTextColor(color);
        }
        this.f327h = typedArrayObtainStyledAttributes.getInteger(3, 80);
        typedArrayObtainStyledAttributes.recycle();
        this.f332m = textView2.getTextColors().getDefaultColor();
        setNonPrimaryAlpha(0.6f);
        TextUtils.TruncateAt truncateAt = TextUtils.TruncateAt.END;
        textView.setEllipsize(truncateAt);
        textView2.setEllipsize(truncateAt);
        textView3.setEllipsize(truncateAt);
        if (resourceId != 0) {
            TypedArray typedArrayObtainStyledAttributes2 = context.obtainStyledAttributes(resourceId, f319o);
            z2 = typedArrayObtainStyledAttributes2.getBoolean(0, false);
            typedArrayObtainStyledAttributes2.recycle();
        }
        if (z2) {
            setSingleLineAllCaps(textView);
            setSingleLineAllCaps(textView2);
            setSingleLineAllCaps(textView3);
        } else {
            textView.setSingleLine();
            textView2.setSingleLine();
            textView3.setSingleLine();
        }
        this.f326g = (int) (context.getResources().getDisplayMetrics().density * 16.0f);
    }
}
