package com.smartsoft.ble;

import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Parcelable;
import android.provider.Settings;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import android.view.DisplayCutout;
import android.view.Window;
import android.view.WindowInsets;
import androidx.core.content.FileProvider;
import androidx.fragment.app.FragmentActivity;
import com.smartsoft.ble.util.RequestCode;
import com.smartsoft.ble.util.XPermissionUtils;
import i.d;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import org.qtproject.qt.android.bindings.QtActivity;

/* JADX INFO: loaded from: classes.dex */
public class MainActivity extends QtActivity {
    private static final String TAG = "MainActivity";
    public Bluetooth mBluetooth = null;
    private List<String> mPermissionList = new ArrayList();

    public static void clearAllCache(Context context) {
        deleteDir(context.getCacheDir());
        if (Environment.getExternalStorageState().equals("mounted")) {
            deleteDir(context.getExternalCacheDir());
        }
    }

    private static boolean deleteDir(File file) {
        if (file != null && file.isDirectory()) {
            for (String str : file.list()) {
                if (!deleteDir(new File(file, str))) {
                    return false;
                }
            }
        }
        return file.delete();
    }

    public static final String getFileProviderName(Context context) {
        return context.getPackageName() + ".file-provider";
    }

    public static PackageInfo getPackage(Context context) {
        try {
            return context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
        } catch (PackageManager.NameNotFoundException e2) {
            e2.printStackTrace();
            return null;
        }
    }

    private void setStatusBarColor(int i2) {
        Window window = getWindow();
        window.addFlags(Integer.MIN_VALUE);
        window.setStatusBarColor(0);
    }

    private void setStatusBarFullTransparent() {
        getWindow().addFlags(67108864);
        getWindow().getDecorView().setSystemUiVisibility(1026);
        getWindow().addFlags(Integer.MIN_VALUE);
        getWindow().clearFlags(67108864);
        setStatusBarColor(0);
    }

    public String getExternalStorageDir() {
        if (Build.VERSION.SDK_INT < 29) {
            return Environment.getExternalStorageState().equals("mounted") ? Environment.getExternalStorageDirectory().getAbsolutePath() : getFilesDir().getAbsolutePath();
        }
        File externalStoragePublicDirectory = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS);
        if (externalStoragePublicDirectory == null) {
            File externalFilesDir = getExternalFilesDir(null);
            return externalFilesDir != null ? externalFilesDir.getAbsolutePath() : Environment.getExternalStorageDirectory().getAbsolutePath();
        }
        if (!externalStoragePublicDirectory.exists()) {
            externalStoragePublicDirectory.mkdirs();
        }
        return externalStoragePublicDirectory.getAbsolutePath();
    }

    public String getSerialNumber() {
        Context applicationContext = getApplicationContext();
        if (Build.VERSION.SDK_INT >= 29) {
            return Settings.Secure.getString(applicationContext.getContentResolver(), "android_id");
        }
        TelephonyManager telephonyManager = (TelephonyManager) applicationContext.getSystemService("phone");
        return telephonyManager.getDeviceId() != null ? telephonyManager.getDeviceId() : Settings.Secure.getString(applicationContext.getContentResolver(), "android_id");
    }

    public int getTitleBarHeight() {
        DisplayCutout displayCutout;
        if (Build.VERSION.SDK_INT < 28) {
            int identifier = getResources().getIdentifier("status_bar_height", "dimen", "android");
            if (identifier > 0) {
                return getResources().getDimensionPixelSize(identifier);
            }
            return -1;
        }
        WindowInsets rootWindowInsets = getWindow().getDecorView().getRootWindowInsets();
        if (rootWindowInsets == null || (displayCutout = rootWindowInsets.getDisplayCutout()) == null) {
            return 0;
        }
        return displayCutout.getSafeInsetTop();
    }

    @Override // org.qtproject.qt.android.QtActivityBase, android.app.Activity
    public void onActivityResult(int i2, int i3, Intent intent) {
        Bluetooth bluetooth;
        super.onActivityResult(i2, i3, intent);
        if (i2 == 18) {
            Bluetooth bluetooth2 = this.mBluetooth;
            if (bluetooth2 != null) {
                bluetooth2.setPermissionState(true, "", "location");
                return;
            }
            return;
        }
        if (i2 != 20 || (bluetooth = this.mBluetooth) == null) {
            return;
        }
        bluetooth.setPermissionState(true, "", "ble");
    }

    @Override // org.qtproject.qt.android.bindings.QtActivity, org.qtproject.qt.android.QtActivityBase, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setStatusBarFullTransparent();
    }

    @Override // org.qtproject.qt.android.QtActivityBase, android.app.Activity
    public void onRequestPermissionsResult(int i2, String[] strArr, int[] iArr) {
        XPermissionUtils.onRequestPermissionsResult(this, i2, strArr, iArr);
        if (i2 == 1001) {
            BluetoothAdapter adapter = ((BluetoothManager) getSystemService("bluetooth")).getAdapter();
            this.mBluetooth.setBluetoothAdapter(adapter);
            if (adapter == null) {
                return;
            }
            adapter.getBondedDevices();
            if (adapter.isEnabled()) {
                this.mBluetooth.setPermissionState(true, "", "ble");
            } else {
                startActivityForResult(new Intent("android.bluetooth.adapter.action.REQUEST_ENABLE"), 20);
            }
            Context applicationContext = getApplicationContext();
            applicationContext.bindService(new Intent(applicationContext, (Class<?>) BleService.class), this.mBluetooth.getServiceConnection(), 1);
            this.mBluetooth.doStartLocation();
        }
    }

    public boolean openUri(String str) {
        Activity activity;
        ArrayList<? extends Parcelable> arrayList;
        String fileProviderName = getFileProviderName(this);
        File file = new File(str);
        d dVarC = FileProvider.c(this, fileProviderName);
        try {
            String canonicalPath = file.getCanonicalPath();
            Map.Entry entry = null;
            for (Map.Entry entry2 : dVarC.f460b.entrySet()) {
                String path = ((File) entry2.getValue()).getPath();
                if (d.a(canonicalPath, path) && (entry == null || path.length() > ((File) entry.getValue()).getPath().length())) {
                    entry = entry2;
                }
            }
            if (entry == null) {
                throw new IllegalArgumentException("Failed to find configured root that contains " + canonicalPath);
            }
            String path2 = ((File) entry.getValue()).getPath();
            Uri uriBuild = new Uri.Builder().scheme("content").authority(dVarC.f459a).encodedPath(Uri.encode((String) entry.getKey()) + '/' + Uri.encode(path2.endsWith("/") ? canonicalPath.substring(path2.length()) : canonicalPath.substring(path2.length() + 1), "/")).build();
            Intent action = new Intent().setAction("android.intent.action.SEND");
            action.putExtra("androidx.core.app.EXTRA_CALLING_PACKAGE", getPackageName());
            action.putExtra("android.support.v4.app.EXTRA_CALLING_PACKAGE", getPackageName());
            action.addFlags(524288);
            Context baseContext = this;
            while (true) {
                if (!(baseContext instanceof ContextWrapper)) {
                    activity = null;
                    break;
                }
                if (baseContext instanceof Activity) {
                    activity = (Activity) baseContext;
                    break;
                }
                baseContext = ((ContextWrapper) baseContext).getBaseContext();
            }
            if (activity != null) {
                ComponentName componentName = activity.getComponentName();
                action.putExtra("androidx.core.app.EXTRA_CALLING_ACTIVITY", componentName);
                action.putExtra("android.support.v4.app.EXTRA_CALLING_ACTIVITY", componentName);
            }
            if (uriBuild != null) {
                arrayList = new ArrayList<>();
                arrayList.add(uriBuild);
            } else {
                arrayList = null;
            }
            action.setType("text/html");
            if (arrayList == null || arrayList.size() <= 1) {
                action.setAction("android.intent.action.SEND");
                if (arrayList == null || arrayList.isEmpty()) {
                    action.removeExtra("android.intent.extra.STREAM");
                    action.setClipData(null);
                    action.setFlags(action.getFlags() & (-2));
                } else {
                    action.putExtra("android.intent.extra.STREAM", arrayList.get(0));
                    E.a.m(action, arrayList);
                }
            } else {
                action.setAction("android.intent.action.SEND_MULTIPLE");
                action.putParcelableArrayListExtra("android.intent.extra.STREAM", arrayList);
                E.a.m(action, arrayList);
            }
            startActivity(Intent.createChooser(action.setAction("android.intent.action.VIEW").setDataAndType(uriBuild, "text/html").addFlags(1), "select application"));
            return true;
        } catch (IOException unused) {
            throw new IllegalArgumentException("Failed to resolve canonical path for " + file);
        }
    }

    public byte[] readContentUri(String str) {
        try {
            InputStream inputStreamOpenInputStream = getContentResolver().openInputStream(Uri.parse(str));
            if (inputStreamOpenInputStream == null) {
                return null;
            }
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            byte[] bArr = new byte[4096];
            while (true) {
                int i2 = inputStreamOpenInputStream.read(bArr, 0, 4096);
                if (i2 == -1) {
                    inputStreamOpenInputStream.close();
                    return byteArrayOutputStream.toByteArray();
                }
                byteArrayOutputStream.write(bArr, 0, i2);
            }
        } catch (Exception e2) {
            e2.printStackTrace();
            return null;
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    public void requestScanPermission() {
        this.mPermissionList.add("android.permission.CAMERA");
        if (Build.VERSION.SDK_INT >= 31) {
            this.mPermissionList.add("android.permission.BLUETOOTH_SCAN");
            this.mPermissionList.add("android.permission.BLUETOOTH_ADVERTISE");
            this.mPermissionList.add("android.permission.BLUETOOTH_CONNECT");
        } else {
            this.mPermissionList.add("android.permission.ACCESS_COARSE_LOCATION");
            this.mPermissionList.add("android.permission.ACCESS_FINE_LOCATION");
        }
        this.mPermissionList.add("android.permission.WRITE_EXTERNAL_STORAGE");
        String[] strArr = (String[]) this.mPermissionList.toArray(new String[0]);
        HashSet hashSet = new HashSet();
        for (int i2 = 0; i2 < strArr.length; i2++) {
            if (TextUtils.isEmpty(strArr[i2])) {
                throw new IllegalArgumentException("Permission request for permissions " + Arrays.toString(strArr) + " must not contain null or empty values");
            }
            if (Build.VERSION.SDK_INT < 33 && TextUtils.equals(strArr[i2], "android.permission.POST_NOTIFICATIONS")) {
                hashSet.add(Integer.valueOf(i2));
            }
        }
        int size = hashSet.size();
        String[] strArr2 = size > 0 ? new String[strArr.length - size] : strArr;
        if (size > 0) {
            if (size == strArr.length) {
                return;
            }
            int i3 = 0;
            for (int i4 = 0; i4 < strArr.length; i4++) {
                if (!hashSet.contains(Integer.valueOf(i4))) {
                    strArr2[i3] = strArr[i4];
                    i3++;
                }
            }
        }
        if (this instanceof g.d) {
            FragmentActivity.b(RequestCode.BLUETOOTH_LOCATION_ACCESS);
        }
        g.a.b(this, strArr, RequestCode.BLUETOOTH_LOCATION_ACCESS);
    }
}
