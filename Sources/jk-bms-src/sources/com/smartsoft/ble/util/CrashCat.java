package com.smartsoft.ble.util;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;

/* JADX INFO: loaded from: classes.dex */
public class CrashCat implements Thread.UncaughtExceptionHandler {
    private static String DEVICE_INFO = "";
    private static String FILE_NAME = "";
    private static CrashCat crashCat;
    private BufferedOutputStream bufferedOutputStream;
    private File fileName;
    private FileOutputStream fileOutputStream;
    private Intent intent;
    private Context mContext;
    private Thread.UncaughtExceptionHandler mDefaultHandler;
    private PackageInfo packageInfo;
    private PackageManager packageManager;
    private File path;

    private CrashCat(Context context, String str, String str2) {
        init(context, str, str2);
    }

    public static CrashCat getInstance(Context context, String str, String str2) {
        CrashCat crashCat2 = new CrashCat(context, str, str2);
        crashCat = crashCat2;
        return crashCat2;
    }

    private void handlerException(String str) {
        if (str != null) {
            try {
                writeLog(DEVICE_INFO + str.toString());
            } finally {
                try {
                    this.mContext.startActivity(this.intent);
                    System.exit(1);
                } catch (Exception e2) {
                    e2.toString();
                }
            }
        }
    }

    private void init(Context context, String str, String str2) {
        this.mContext = context;
        FILE_NAME = str2;
        try {
            PackageManager packageManager = context.getPackageManager();
            this.packageManager = packageManager;
            this.packageInfo = packageManager.getPackageInfo(this.mContext.getPackageName(), 0);
            Intent launchIntentForPackage = this.packageManager.getLaunchIntentForPackage(this.mContext.getPackageName());
            this.intent = launchIntentForPackage;
            launchIntentForPackage.addFlags(67108864);
        } catch (Exception e2) {
            writeLog(e2.toString());
            this.intent = null;
        }
        File file = new File(str);
        this.path = file;
        if (!file.exists()) {
            this.path.mkdirs();
        }
        StringBuffer stringBuffer = new StringBuffer();
        stringBuffer.append("DeviceID=" + Build.ID + "\n");
        stringBuffer.append("AndroidApi=" + Build.VERSION.SDK_INT + "\n");
        stringBuffer.append("AndroidVersion=" + Build.VERSION.RELEASE + "\n");
        stringBuffer.append("Brand=" + Build.BRAND + "\n");
        stringBuffer.append("ManuFacture=" + Build.MANUFACTURER + "\n");
        stringBuffer.append("Model=" + Build.MODEL + "\n");
        stringBuffer.append("PackageName=" + this.mContext.getPackageName() + "\n");
        stringBuffer.append("CurrentVersionName=" + this.packageInfo.versionName + "\n");
        DEVICE_INFO = stringBuffer.toString();
        writeLog("Application Start");
    }

    private void writeLog(String str) {
        String str2 = "----------" + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(System.currentTimeMillis())).toString() + "----------\n" + str + "\n";
        try {
            File file = new File(this.path + FILE_NAME);
            this.fileName = file;
            if (file.exists() && this.fileName.length() > 10485760) {
                this.fileName.delete();
            }
            this.fileOutputStream = new FileOutputStream(this.fileName, true);
            BufferedOutputStream bufferedOutputStream = new BufferedOutputStream(this.fileOutputStream);
            this.bufferedOutputStream = bufferedOutputStream;
            bufferedOutputStream.write(str2.getBytes());
            this.bufferedOutputStream.flush();
            this.fileOutputStream.close();
            this.bufferedOutputStream.close();
        } catch (Exception e2) {
            e2.toString();
        }
    }

    public void start() {
        this.mDefaultHandler = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler(this);
    }

    @Override // java.lang.Thread.UncaughtExceptionHandler
    public void uncaughtException(Thread thread, Throwable th) {
        StackTraceElement[] stackTrace = th.getStackTrace();
        StringBuffer stringBuffer = new StringBuffer(th.toString() + "\n");
        for (StackTraceElement stackTraceElement : stackTrace) {
            stringBuffer.append(stackTraceElement.toString() + "\n");
        }
        handlerException(stringBuffer.toString());
    }
}
