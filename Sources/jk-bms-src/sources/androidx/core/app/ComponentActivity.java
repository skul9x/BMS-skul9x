package androidx.core.app;

import E.a;
import android.app.ActionBar;
import android.app.Activity;
import android.app.FragmentManager;
import android.os.Build;
import android.os.Bundle;
import android.util.SparseArray;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewParent;
import android.view.Window;
import androidx.core.R$id;
import androidx.lifecycle.e;
import androidx.lifecycle.f;
import androidx.lifecycle.g;
import androidx.lifecycle.k;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.WeakHashMap;
import m.w;
import m.x;

/* JADX INFO: loaded from: classes.dex */
public class ComponentActivity extends Activity implements f {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final g f44a = new g(this);

    @Override // androidx.lifecycle.f
    public g a() {
        return this.f44a;
    }

    /* JADX WARN: Code duplicated, block: B:21:0x006c  */
    @Override // android.app.Activity, android.view.Window.Callback
    public final boolean dispatchKeyEvent(KeyEvent keyEvent) {
        boolean zBooleanValue;
        boolean z2 = false;
        a.f(keyEvent, "event");
        View decorView = getWindow().getDecorView();
        a.e(decorView, "window.decorView");
        if (a.j(decorView, keyEvent)) {
            return true;
        }
        if (Build.VERSION.SDK_INT >= 28) {
            return super.dispatchKeyEvent(keyEvent);
        }
        onUserInteraction();
        Window window = getWindow();
        if (window.hasFeature(8)) {
            ActionBar actionBar = getActionBar();
            if (keyEvent.getKeyCode() == 82 && actionBar != null) {
                if (!a.f19a) {
                    try {
                        a.f20b = actionBar.getClass().getMethod("onMenuKeyEvent", KeyEvent.class);
                    } catch (NoSuchMethodException unused) {
                    }
                    a.f19a = true;
                }
                Method method = a.f20b;
                if (method != null) {
                    try {
                        Object objInvoke = method.invoke(actionBar, keyEvent);
                        if (objInvoke == null) {
                            zBooleanValue = false;
                        } else {
                            zBooleanValue = ((Boolean) objInvoke).booleanValue();
                        }
                    } catch (IllegalAccessException | InvocationTargetException unused2) {
                    }
                } else {
                    zBooleanValue = false;
                }
                if (zBooleanValue) {
                    return true;
                }
            }
        }
        if (window.superDispatchKeyEvent(keyEvent)) {
            return true;
        }
        View decorView2 = window.getDecorView();
        Field field = x.f528a;
        if (Build.VERSION.SDK_INT < 28) {
            ArrayList arrayList = w.f524d;
            w wVar = (w) decorView2.getTag(R$id.tag_unhandled_key_event_manager);
            if (wVar == null) {
                wVar = new w();
                wVar.f525a = null;
                wVar.f526b = null;
                wVar.f527c = null;
                decorView2.setTag(R$id.tag_unhandled_key_event_manager, wVar);
            }
            if (keyEvent.getAction() == 0) {
                WeakHashMap weakHashMap = wVar.f525a;
                if (weakHashMap != null) {
                    weakHashMap.clear();
                }
                ArrayList arrayList2 = w.f524d;
                if (!arrayList2.isEmpty()) {
                    synchronized (arrayList2) {
                        try {
                            if (wVar.f525a == null) {
                                wVar.f525a = new WeakHashMap();
                            }
                            for (int size = arrayList2.size() - 1; size >= 0; size--) {
                                ArrayList arrayList3 = w.f524d;
                                View view = (View) ((WeakReference) arrayList3.get(size)).get();
                                if (view == null) {
                                    arrayList3.remove(size);
                                } else {
                                    wVar.f525a.put(view, Boolean.TRUE);
                                    for (ViewParent parent = view.getParent(); parent instanceof View; parent = parent.getParent()) {
                                        wVar.f525a.put((View) parent, Boolean.TRUE);
                                    }
                                }
                            }
                        } catch (Throwable th) {
                            throw th;
                        }
                    }
                }
            }
            View viewA = wVar.a(decorView2);
            if (keyEvent.getAction() == 0) {
                int keyCode = keyEvent.getKeyCode();
                if (viewA != null && !KeyEvent.isModifierKey(keyCode)) {
                    if (wVar.f526b == null) {
                        wVar.f526b = new SparseArray();
                    }
                    wVar.f526b.put(keyCode, new WeakReference(viewA));
                }
            }
            if (viewA != null) {
                z2 = true;
            }
        }
        if (z2) {
            return true;
        }
        return keyEvent.dispatch(this, decorView2 != null ? decorView2.getKeyDispatcherState() : null, this);
    }

    @Override // android.app.Activity, android.view.Window.Callback
    public final boolean dispatchKeyShortcutEvent(KeyEvent keyEvent) {
        a.f(keyEvent, "event");
        View decorView = getWindow().getDecorView();
        a.e(decorView, "window.decorView");
        if (a.j(decorView, keyEvent)) {
            return true;
        }
        return super.dispatchKeyShortcutEvent(keyEvent);
    }

    @Override // android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        int i2 = k.f242a;
        if (Build.VERSION.SDK_INT >= 29) {
            k.a.Companion.getClass();
            registerActivityLifecycleCallbacks(new k.a());
        }
        FragmentManager fragmentManager = getFragmentManager();
        if (fragmentManager.findFragmentByTag("androidx.lifecycle.LifecycleDispatcher.report_fragment_tag") == null) {
            fragmentManager.beginTransaction().add(new k(), "androidx.lifecycle.LifecycleDispatcher.report_fragment_tag").commit();
            fragmentManager.executePendingTransactions();
        }
    }

    @Override // android.app.Activity
    public void onSaveInstanceState(Bundle bundle) {
        a.f(bundle, "outState");
        e eVar = e.CREATED;
        g gVar = this.f44a;
        gVar.getClass();
        a.f(eVar, "state");
        gVar.a("setCurrentState");
        gVar.b(eVar);
        super.onSaveInstanceState(bundle);
    }
}
