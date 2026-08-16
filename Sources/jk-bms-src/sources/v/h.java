package v;

import android.content.Context;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import androidx.profileinstaller.ProfileInstallerInitializer;
import com.smartsoft.ble.util.RequestCode;
import java.util.Random;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class h implements Runnable {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ int f719a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final /* synthetic */ Context f720b;

    public /* synthetic */ h(Context context, int i2) {
        this.f719a = i2;
        this.f720b = context;
    }

    @Override // java.lang.Runnable
    public final void run() {
        switch (this.f719a) {
            case 0:
                (Build.VERSION.SDK_INT >= 28 ? k.a(Looper.getMainLooper()) : new Handler(Looper.getMainLooper())).postDelayed(new h(this.f720b, 1), new Random().nextInt(Math.max(1000, 1)) + 5000);
                break;
            case RequestCode.LOCATION /* 1 */:
                new ThreadPoolExecutor(0, 1, 0L, TimeUnit.MILLISECONDS, new LinkedBlockingQueue()).execute(new h(this.f720b, 2));
                break;
            default:
                g.s(this.f720b, new e(), g.f709a, false);
                break;
        }
    }

    public /* synthetic */ h(ProfileInstallerInitializer profileInstallerInitializer, Context context) {
        this.f719a = 0;
        this.f720b = context;
    }
}
