package m;

import android.view.View;
import java.lang.reflect.Field;

/* JADX INFO: loaded from: classes.dex */
public abstract class B {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public static final Field f471a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public static final Field f472b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public static final Field f473c;

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public static final boolean f474d;

    static {
        try {
            Field declaredField = View.class.getDeclaredField("mAttachInfo");
            f471a = declaredField;
            declaredField.setAccessible(true);
            Class<?> cls = Class.forName("android.view.View$AttachInfo");
            Field declaredField2 = cls.getDeclaredField("mStableInsets");
            f472b = declaredField2;
            declaredField2.setAccessible(true);
            Field declaredField3 = cls.getDeclaredField("mContentInsets");
            f473c = declaredField3;
            declaredField3.setAccessible(true);
            f474d = true;
        } catch (ReflectiveOperationException e2) {
            e2.getMessage();
        }
    }
}
