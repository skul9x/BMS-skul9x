package w;

import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.os.Trace;
import androidx.profileinstaller.ProfileInstallerInitializer;
import androidx.startup.R$string;
import java.lang.reflect.InvocationTargetException;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import v.h;
import v.j;

/* JADX INFO: loaded from: classes.dex */
public final class a {

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public static volatile a f732d;

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public static final Object f733e = new Object();

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public final Context f736c;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final HashSet f735b = new HashSet();

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final HashMap f734a = new HashMap();

    public a(Context context) {
        this.f736c = context.getApplicationContext();
    }

    public final void a(Bundle bundle) {
        HashSet hashSet;
        String string = this.f736c.getString(R$string.androidx_startup);
        if (bundle != null) {
            try {
                HashSet hashSet2 = new HashSet();
                Iterator<String> it = bundle.keySet().iterator();
                while (true) {
                    boolean zHasNext = it.hasNext();
                    hashSet = this.f735b;
                    if (!zHasNext) {
                        break;
                    }
                    String next = it.next();
                    if (string.equals(bundle.getString(next, null))) {
                        Class<?> cls = Class.forName(next);
                        if (ProfileInstallerInitializer.class.isAssignableFrom(cls)) {
                            hashSet.add(cls);
                        }
                    }
                }
                Iterator it2 = hashSet.iterator();
                while (it2.hasNext()) {
                    b((Class) it2.next(), hashSet2);
                }
            } catch (ClassNotFoundException e2) {
                throw new b(e2);
            }
        }
    }

    public final void b(Class cls, HashSet hashSet) {
        boolean zIsEnabled;
        u.a aVar;
        boolean zBooleanValue = false;
        try {
            if (E.a.f22d == null) {
                zIsEnabled = Trace.isEnabled();
            } else {
                try {
                    if (E.a.f22d == null) {
                        E.a.f21c = Trace.class.getField("TRACE_TAG_APP").getLong(null);
                        E.a.f22d = Trace.class.getMethod("isTagEnabled", Long.TYPE);
                    }
                    zBooleanValue = ((Boolean) E.a.f22d.invoke(null, Long.valueOf(E.a.f21c))).booleanValue();
                } catch (Exception e2) {
                    if (e2 instanceof InvocationTargetException) {
                        Throwable cause = e2.getCause();
                        if (!(cause instanceof RuntimeException)) {
                            throw new RuntimeException(cause);
                        }
                        throw ((RuntimeException) cause);
                    }
                }
                zIsEnabled = zBooleanValue;
            }
        } catch (NoClassDefFoundError | NoSuchMethodError unused) {
        }
        if (zIsEnabled) {
            try {
                Trace.beginSection(cls.getSimpleName());
            } catch (Throwable th) {
                Trace.endSection();
                throw th;
            }
        }
        if (hashSet.contains(cls)) {
            throw new IllegalStateException("Cannot initialize " + cls.getName() + ". Cycle detected.");
        }
        HashMap map = this.f734a;
        if (map.containsKey(cls)) {
            map.get(cls);
        } else {
            hashSet.add(cls);
            try {
                ProfileInstallerInitializer profileInstallerInitializer = (ProfileInstallerInitializer) cls.getDeclaredConstructor(null).newInstance(null);
                profileInstallerInitializer.getClass();
                List<Class> listEmptyList = Collections.emptyList();
                if (!listEmptyList.isEmpty()) {
                    for (Class cls2 : listEmptyList) {
                        if (!map.containsKey(cls2)) {
                            b(cls2, hashSet);
                        }
                    }
                }
                Context context = this.f736c;
                if (Build.VERSION.SDK_INT < 24) {
                    aVar = new u.a(3);
                } else {
                    j.a(new h(profileInstallerInitializer, context.getApplicationContext()));
                    aVar = new u.a(3);
                }
                hashSet.remove(cls);
                map.put(cls, aVar);
            } catch (Throwable th2) {
                throw new b(th2);
            }
        }
        Trace.endSection();
    }
}
