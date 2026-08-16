package m;

import android.view.View;
import androidx.core.R$id;
import java.util.Objects;

/* JADX INFO: loaded from: classes.dex */
public abstract class s {
    public static void a(View view, v vVar) {
        d.g gVar = (d.g) view.getTag(R$id.tag_unhandled_key_listeners);
        if (gVar == null) {
            gVar = new d.g();
            view.setTag(R$id.tag_unhandled_key_listeners, gVar);
        }
        Objects.requireNonNull(vVar);
        View.OnUnhandledKeyEventListener rVar = new r();
        gVar.put(vVar, rVar);
        view.addOnUnhandledKeyEventListener(rVar);
    }

    public static CharSequence b(View view) {
        return view.getAccessibilityPaneTitle();
    }

    public static boolean c(View view) {
        return view.isAccessibilityHeading();
    }

    public static boolean d(View view) {
        return view.isScreenReaderFocusable();
    }

    public static void e(View view, v vVar) {
        View.OnUnhandledKeyEventListener onUnhandledKeyEventListener;
        d.g gVar = (d.g) view.getTag(R$id.tag_unhandled_key_listeners);
        if (gVar == null || (onUnhandledKeyEventListener = (View.OnUnhandledKeyEventListener) gVar.get(vVar)) == null) {
            return;
        }
        view.removeOnUnhandledKeyEventListener(onUnhandledKeyEventListener);
    }

    public static <T> T f(View view, int i2) {
        return (T) view.requireViewById(i2);
    }

    public static void g(View view, boolean z2) {
        view.setAccessibilityHeading(z2);
    }

    public static void h(View view, CharSequence charSequence) {
        view.setAccessibilityPaneTitle(charSequence);
    }

    public static void i(View view, o.a aVar) {
        view.setAutofillId(null);
    }

    public static void j(View view, boolean z2) {
        view.setScreenReaderFocusable(z2);
    }
}
