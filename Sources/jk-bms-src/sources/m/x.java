package m;

import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import java.lang.reflect.Field;
import java.util.WeakHashMap;

/* JADX INFO: loaded from: classes.dex */
public abstract class x {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public static Field f528a = null;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public static boolean f529b = false;

    static {
        new WeakHashMap();
    }

    /* JADX WARN: Code duplicated, block: B:17:0x0034 A[Catch: all -> 0x0037, TRY_LEAVE, TryCatch #0 {all -> 0x0037, blocks: (B:15:0x002a, B:17:0x0034), top: B:31:0x002a }] */
    /* JADX WARN: Code duplicated, block: B:9:0x0013  */
    public static void a(ViewGroup viewGroup, C0001b c0001b) {
        Object obj;
        View.AccessibilityDelegate accessibilityDelegateA;
        if (c0001b == null) {
            if (Build.VERSION.SDK_INT >= 29) {
                accessibilityDelegateA = t.a(viewGroup);
            } else if (f529b) {
                accessibilityDelegateA = null;
            } else if (f528a == null) {
                try {
                    Field declaredField = View.class.getDeclaredField("mAccessibilityDelegate");
                    f528a = declaredField;
                    declaredField.setAccessible(true);
                    try {
                        obj = f528a.get(viewGroup);
                        if (obj instanceof View.AccessibilityDelegate) {
                            accessibilityDelegateA = (View.AccessibilityDelegate) obj;
                        } else {
                            accessibilityDelegateA = null;
                        }
                    } catch (Throwable unused) {
                        f529b = true;
                    }
                } catch (Throwable unused2) {
                    f529b = true;
                }
            } else {
                obj = f528a.get(viewGroup);
                if (obj instanceof View.AccessibilityDelegate) {
                    accessibilityDelegateA = (View.AccessibilityDelegate) obj;
                } else {
                    accessibilityDelegateA = null;
                }
            }
            if (accessibilityDelegateA instanceof C0000a) {
                c0001b = new C0001b();
            }
        }
        if (viewGroup.getImportantForAccessibility() == 0) {
            viewGroup.setImportantForAccessibility(1);
        }
        viewGroup.setAccessibilityDelegate(c0001b != null ? c0001b.f498b : null);
    }
}
