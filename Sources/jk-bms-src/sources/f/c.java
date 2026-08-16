package f;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Rect;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import androidx.coordinatorlayout.R$styleable;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public final class c extends ViewGroup.MarginLayoutParams {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public boolean f428a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final int f429b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public final int f430c;

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public final int f431d;

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public final int f432e;

    /* JADX INFO: renamed from: f, reason: collision with root package name */
    public final int f433f;

    /* JADX INFO: renamed from: g, reason: collision with root package name */
    public final int f434g;

    /* JADX INFO: renamed from: h, reason: collision with root package name */
    public int f435h;

    /* JADX INFO: renamed from: i, reason: collision with root package name */
    public int f436i;

    /* JADX INFO: renamed from: j, reason: collision with root package name */
    public View f437j;

    /* JADX INFO: renamed from: k, reason: collision with root package name */
    public View f438k;

    /* JADX INFO: renamed from: l, reason: collision with root package name */
    public final Rect f439l;

    public c() {
        super(-2, -2);
        this.f428a = false;
        this.f429b = 0;
        this.f430c = 0;
        this.f431d = -1;
        this.f432e = -1;
        this.f433f = 0;
        this.f434g = 0;
        this.f439l = new Rect();
    }

    public c(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.f428a = false;
        this.f429b = 0;
        this.f430c = 0;
        this.f431d = -1;
        this.f432e = -1;
        this.f433f = 0;
        this.f434g = 0;
        this.f439l = new Rect();
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, R$styleable.CoordinatorLayout_Layout);
        this.f429b = typedArrayObtainStyledAttributes.getInteger(R$styleable.CoordinatorLayout_Layout_android_layout_gravity, 0);
        this.f432e = typedArrayObtainStyledAttributes.getResourceId(R$styleable.CoordinatorLayout_Layout_layout_anchor, -1);
        this.f430c = typedArrayObtainStyledAttributes.getInteger(R$styleable.CoordinatorLayout_Layout_layout_anchorGravity, 0);
        this.f431d = typedArrayObtainStyledAttributes.getInteger(R$styleable.CoordinatorLayout_Layout_layout_keyline, -1);
        this.f433f = typedArrayObtainStyledAttributes.getInt(R$styleable.CoordinatorLayout_Layout_layout_insetEdge, 0);
        this.f434g = typedArrayObtainStyledAttributes.getInt(R$styleable.CoordinatorLayout_Layout_layout_dodgeInsetEdges, 0);
        boolean zHasValue = typedArrayObtainStyledAttributes.hasValue(R$styleable.CoordinatorLayout_Layout_layout_behavior);
        this.f428a = zHasValue;
        if (zHasValue) {
            String string = typedArrayObtainStyledAttributes.getString(R$styleable.CoordinatorLayout_Layout_layout_behavior);
            String str = CoordinatorLayout.f23p;
            if (!TextUtils.isEmpty(string)) {
                if (string.startsWith(".")) {
                    string = context.getPackageName() + string;
                } else if (string.indexOf(46) < 0) {
                    String str2 = CoordinatorLayout.f23p;
                    if (!TextUtils.isEmpty(str2)) {
                        string = str2 + '.' + string;
                    }
                }
                try {
                    ThreadLocal threadLocal = CoordinatorLayout.f25r;
                    Map map = (Map) threadLocal.get();
                    if (map == null) {
                        map = new HashMap();
                        threadLocal.set(map);
                    }
                    Constructor<?> constructor = (Constructor) map.get(string);
                    if (constructor == null) {
                        constructor = context.getClassLoader().loadClass(string).getConstructor(CoordinatorLayout.f24q);
                        constructor.setAccessible(true);
                        map.put(string, constructor);
                    }
                    if (constructor.newInstance(context, attributeSet) != null) {
                        throw new ClassCastException();
                    }
                } catch (Exception e2) {
                    throw new RuntimeException("Could not inflate Behavior subclass " + string, e2);
                }
            }
        }
        typedArrayObtainStyledAttributes.recycle();
    }

    public c(c cVar) {
        super((ViewGroup.MarginLayoutParams) cVar);
        this.f428a = false;
        this.f429b = 0;
        this.f430c = 0;
        this.f431d = -1;
        this.f432e = -1;
        this.f433f = 0;
        this.f434g = 0;
        this.f439l = new Rect();
    }

    public c(ViewGroup.MarginLayoutParams marginLayoutParams) {
        super(marginLayoutParams);
        this.f428a = false;
        this.f429b = 0;
        this.f430c = 0;
        this.f431d = -1;
        this.f432e = -1;
        this.f433f = 0;
        this.f434g = 0;
        this.f439l = new Rect();
    }

    public c(ViewGroup.LayoutParams layoutParams) {
        super(layoutParams);
        this.f428a = false;
        this.f429b = 0;
        this.f430c = 0;
        this.f431d = -1;
        this.f432e = -1;
        this.f433f = 0;
        this.f434g = 0;
        this.f439l = new Rect();
    }
}
