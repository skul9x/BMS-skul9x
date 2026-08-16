package androidx.lifecycle;

/* JADX WARN: Failed to restore enum class, 'enum' modifier and super class removed */
/* JADX WARN: Unknown enum class pattern. Please report as an issue! */
/* JADX INFO: loaded from: classes.dex */
public final class e {
    public static final e CREATED;
    public static final e DESTROYED;
    public static final e INITIALIZED;
    public static final e RESUMED;
    public static final e STARTED;

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public static final /* synthetic */ e[] f236a;

    static {
        e eVar = new e("DESTROYED", 0);
        DESTROYED = eVar;
        e eVar2 = new e("INITIALIZED", 1);
        INITIALIZED = eVar2;
        e eVar3 = new e("CREATED", 2);
        CREATED = eVar3;
        e eVar4 = new e("STARTED", 3);
        STARTED = eVar4;
        e eVar5 = new e("RESUMED", 4);
        RESUMED = eVar5;
        f236a = new e[]{eVar, eVar2, eVar3, eVar4, eVar5};
    }

    public static e valueOf(String str) {
        return (e) Enum.valueOf(e.class, str);
    }

    public static e[] values() {
        return (e[]) f236a.clone();
    }

    public final boolean isAtLeast(e eVar) {
        E.a.f(eVar, "state");
        return compareTo(eVar) >= 0;
    }
}
