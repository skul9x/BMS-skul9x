package v;

import android.content.res.AssetManager;
import android.os.Build;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.Serializable;
import java.util.concurrent.Executor;

/* JADX INFO: loaded from: classes.dex */
public final class b {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final Executor f691a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final f f692b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public final byte[] f693c;

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public final File f694d;

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public final String f695e;

    /* JADX INFO: renamed from: f, reason: collision with root package name */
    public boolean f696f = false;

    /* JADX INFO: renamed from: g, reason: collision with root package name */
    public c[] f697g;

    /* JADX INFO: renamed from: h, reason: collision with root package name */
    public byte[] f698h;

    public b(AssetManager assetManager, Executor executor, f fVar, String str, File file) {
        this.f691a = executor;
        this.f692b = fVar;
        this.f695e = str;
        this.f694d = file;
        int i2 = Build.VERSION.SDK_INT;
        byte[] bArr = null;
        if (i2 >= 24 && i2 <= 33) {
            switch (i2) {
                case 24:
                case 25:
                    bArr = g.f716h;
                    break;
                case 26:
                    bArr = g.f715g;
                    break;
                case 27:
                    bArr = g.f714f;
                    break;
                case 28:
                case 29:
                case 30:
                    bArr = g.f713e;
                    break;
                case 31:
                case 32:
                case 33:
                    bArr = g.f712d;
                    break;
            }
        }
        this.f693c = bArr;
    }

    public final FileInputStream a(AssetManager assetManager, String str) {
        try {
            return assetManager.openFd(str).createInputStream();
        } catch (FileNotFoundException e2) {
            String message = e2.getMessage();
            if (message != null) {
                message.contains("compressed");
            }
            return null;
        }
    }

    public final void b(final int i2, final Serializable serializable) {
        this.f691a.execute(new Runnable() { // from class: v.a
            @Override // java.lang.Runnable
            public final void run() {
                this.f688a.f692b.b(i2, serializable);
            }
        });
    }
}
