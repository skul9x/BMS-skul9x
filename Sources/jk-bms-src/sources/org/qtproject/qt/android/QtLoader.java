package org.qtproject.qt.android;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Service;
import android.content.ComponentName;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.ComponentInfo;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.os.Build;
import android.os.Bundle;
import android.os.Debug;
import android.os.Process;
import android.system.Os;
import dalvik.system.DexClassLoader;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;

/* JADX INFO: loaded from: classes.dex */
abstract class QtLoader {
    protected static final String QtTAG = "QtLoader";
    protected static QtLoader m_instance;
    private ClassLoader m_classLoader;
    protected ComponentInfo m_contextInfo;
    protected boolean m_librariesLoaded;
    protected String m_mainLibName;
    protected String m_mainLibPath;
    private final String m_packageName;
    private final String m_preferredAbi;
    private final Resources m_resources;
    private String m_extractedNativeLibsDir = null;
    protected String m_applicationParameters = "";
    protected final HashMap<String, String> m_environmentVariables = new HashMap<>();

    public enum LoadingResult {
        Succeeded,
        AlreadyLoaded,
        Failed
    }

    public QtLoader(ContextWrapper contextWrapper) {
        this.m_resources = contextWrapper.getResources();
        this.m_packageName = contextWrapper.getPackageName();
        Context baseContext = contextWrapper.getBaseContext();
        if (!(baseContext instanceof Activity) && !(baseContext instanceof Service)) {
            throw new IllegalArgumentException("QtLoader: Context is not an instance of Activity or Service");
        }
        initClassLoader(baseContext);
        try {
            initContextInfo(baseContext);
            this.m_preferredAbi = resolvePreferredAbi();
        } catch (PackageManager.NameNotFoundException e2) {
            throw new IllegalArgumentException("QtLoader: No ComponentInfo found for given Context", e2);
        }
    }

    private String getApkNativeLibrariesDir() {
        return QtApkFileEngine.getAppApkFilePath() + "!/lib/" + this.m_preferredAbi + "/";
    }

    private String getApplicationMetaData(String str) {
        Bundle bundle;
        ApplicationInfo applicationInfo = this.m_contextInfo.applicationInfo;
        return (applicationInfo == null || (bundle = applicationInfo.metaData) == null || !bundle.containsKey(str)) ? "" : bundle.getString(str);
    }

    @SuppressLint({"DiscouragedApi"})
    private String[] getBundledLibs() {
        return this.m_resources.getStringArray(this.m_resources.getIdentifier("bundled_libs", "array", this.m_packageName));
    }

    private ArrayList<String> getLibrariesFullPaths(ArrayList<String> arrayList) {
        if (arrayList == null) {
            return null;
        }
        ArrayList<String> arrayList2 = new ArrayList<>();
        for (String strSubstring : arrayList) {
            if (isUncompressedNativeLibs()) {
                if (strSubstring.endsWith(".so")) {
                    strSubstring = strSubstring.substring(3, strSubstring.length() - 3);
                }
                arrayList2.add(strSubstring);
            } else {
                if (!strSubstring.endsWith(".so")) {
                    strSubstring = "lib" + strSubstring + ".so";
                }
                arrayList2.add(new File(this.m_extractedNativeLibsDir + strSubstring).getAbsolutePath());
            }
        }
        return arrayList2;
    }

    @SuppressLint({"DiscouragedApi"})
    private ArrayList<String> getLocalLibrariesList() {
        int identifier = this.m_resources.getIdentifier("load_local_libs", "array", this.m_packageName);
        ArrayList<String> arrayList = new ArrayList<>();
        Iterator<String> it = preferredAbiLibs(this.m_resources.getStringArray(identifier)).iterator();
        while (it.hasNext()) {
            Collections.addAll(arrayList, it.next().split(":"));
        }
        return arrayList;
    }

    @SuppressLint({"DiscouragedApi"})
    private ArrayList<String> getQtLibrariesList() {
        return preferredAbiLibs(this.m_resources.getStringArray(this.m_resources.getIdentifier("qt_libs", "array", this.m_packageName)));
    }

    @SuppressLint({"DiscouragedApi"})
    private String getSystemLibsPrefix() {
        return this.m_resources.getString(this.m_resources.getIdentifier("system_libs_prefix", "string", this.m_packageName));
    }

    private void initClassLoader(Context context) {
        DexClassLoader dexClassLoader = new DexClassLoader(context.getApplicationInfo().sourceDir, context.getDir("outdex", 0).getAbsolutePath(), null, context.getClassLoader());
        this.m_classLoader = dexClassLoader;
        QtNative.setClassLoader(dexClassLoader);
    }

    private String isBackgroundRunningBlocked() {
        return getMetaData("android.app.background_running").compareTo("true") == 0 ? "0" : "1";
    }

    @SuppressLint({"DiscouragedApi"})
    private boolean isBundleQtLibs() {
        return Integer.parseInt(this.m_resources.getString(this.m_resources.getIdentifier("bundle_local_qt_libs", "string", this.m_packageName))) == 1;
    }

    private static boolean isUncompressedNativeLibs() {
        return (QtNative.getContext().getApplicationInfo().flags & 268435456) == 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$loadLibraries$1(ArrayList arrayList, boolean[] zArr) {
        for (int i2 = 0; i2 < arrayList.size(); i2++) {
            if (loadLibraryHelper((String) arrayList.get(i2)) == null) {
                zArr[0] = false;
                return;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$loadMainLibrary$0(String str, boolean[] zArr) {
        String strLoadLibraryHelper = loadLibraryHelper(str);
        this.m_mainLibPath = strLoadLibraryHelper;
        if (strLoadLibraryHelper == null) {
            zArr[0] = false;
            return;
        }
        if (isUncompressedNativeLibs()) {
            this.m_mainLibPath = getApkNativeLibrariesDir() + "lib" + this.m_mainLibPath + ".so";
        }
    }

    private boolean loadLibraries(ArrayList<String> arrayList) {
        int i2 = 1;
        if (arrayList == null) {
            return false;
        }
        boolean[] zArr = {true};
        QtNative.getQtThread().run(new u(this, getLibrariesFullPaths(arrayList), zArr, i2));
        return zArr[0];
    }

    @SuppressLint({"UnsafeDynamicallyLoadedCode"})
    private String loadLibraryHelper(String str) {
        try {
            File file = new File(str);
            if (!str.startsWith("/")) {
                System.loadLibrary(str);
            } else if (file.exists()) {
                System.load(str);
            } else {
                str = null;
            }
            return str;
        } catch (Exception unused) {
            return null;
        }
    }

    private boolean loadMainLibrary(String str) {
        boolean[] zArr = {true};
        QtNative.getQtThread().run(new u(this, getLibrariesFullPaths(new ArrayList<>(Collections.singletonList(str))).get(0), zArr, 2));
        return zArr[0];
    }

    private void parseNativeLibrariesDir() {
        if (this.m_contextInfo == null) {
            return;
        }
        if (isBundleQtLibs()) {
            String str = this.m_contextInfo.applicationInfo.nativeLibraryDir + "/";
            File file = new File(str);
            if (file.exists()) {
                String[] list = file.list();
                if (file.isDirectory() && list != null && list.length > 0) {
                    this.m_extractedNativeLibsDir = str;
                }
            }
        } else {
            String applicationMetaData = getApplicationMetaData("android.app.system_libs_prefix");
            if (applicationMetaData.isEmpty()) {
                applicationMetaData = getSystemLibsPrefix();
            }
            if (applicationMetaData.isEmpty()) {
                applicationMetaData = "/system/lib/";
            }
            File file2 = new File(applicationMetaData);
            String[] list2 = file2.list();
            if (file2.exists() && file2.isDirectory() && list2 != null && list2.length > 0) {
                this.m_extractedNativeLibsDir = applicationMetaData;
            }
        }
        String str2 = this.m_extractedNativeLibsDir;
        if (str2 == null || str2.endsWith("/")) {
            return;
        }
        this.m_extractedNativeLibsDir += "/";
    }

    private ArrayList<String> preferredAbiLibs(String[] strArr) {
        ArrayList<String> arrayList = new ArrayList<>();
        for (String str : strArr) {
            String[] strArrSplit = str.split(";", 2);
            if (strArrSplit != null && strArrSplit.length >= 2 && strArrSplit[0].equals(this.m_preferredAbi)) {
                arrayList.add(strArrSplit[1]);
            }
        }
        return arrayList;
    }

    @SuppressLint({"DiscouragedApi"})
    private String resolvePreferredAbi() {
        String[] stringArray = this.m_resources.getStringArray(this.m_resources.getIdentifier("qt_libs", "array", this.m_packageName));
        HashSet hashSet = new HashSet();
        for (String str : stringArray) {
            String[] strArrSplit = str.split(";", 2);
            if (strArrSplit != null && strArrSplit.length >= 2) {
                hashSet.add(strArrSplit[0]);
            }
        }
        boolean zIs64Bit = Process.is64Bit();
        for (String str2 : Build.SUPPORTED_ABIS) {
            if (hashSet.contains(str2) && str2.contains("64") == zIs64Bit) {
                return str2;
            }
        }
        return Build.SUPPORTED_ABIS[0];
    }

    @SuppressLint({"DiscouragedApi"})
    private boolean useLocalQtLibs() {
        return Integer.parseInt(this.m_resources.getString(this.m_resources.getIdentifier("use_local_qt_libs", "string", this.m_packageName))) == 1;
    }

    public void appendApplicationParameters(String str) {
        if (str == null || str.isEmpty()) {
            return;
        }
        if (!this.m_applicationParameters.isEmpty()) {
            this.m_applicationParameters += " ";
        }
        this.m_applicationParameters += str;
    }

    public void extractContextMetaData(Context context) {
        Intent intent;
        setEnvironmentVariable("QT_ANDROID_FONTS", "Roboto;Droid Sans;Droid Sans Fallback");
        setEnvironmentVariable("QT_ANDROID_FONTS_MONOSPACE", "Droid Sans Mono;Droid Sans;Droid Sans Fallback");
        setEnvironmentVariable("QT_ANDROID_FONTS_SERIF", "Droid Serif");
        setEnvironmentVariable("HOME", context.getFilesDir().getAbsolutePath());
        setEnvironmentVariable("TMPDIR", context.getCacheDir().getAbsolutePath());
        setEnvironmentVariable("QT_BLOCK_EVENT_LOOPS_WHEN_SUSPENDED", isBackgroundRunningBlocked());
        setEnvironmentVariable("QTRACE_LOCATION", getMetaData("android.app.trace_location"));
        appendApplicationParameters(getMetaData("android.app.arguments"));
        if (!(context instanceof Activity) || (intent = ((Activity) context).getIntent()) == null) {
            return;
        }
        appendApplicationParameters(intent.getStringExtra("applicationArguments"));
    }

    public String getApplicationParameters() {
        return this.m_applicationParameters;
    }

    public String getMainLibraryPath() {
        return this.m_mainLibPath;
    }

    public String getMetaData(String str) {
        Bundle bundle;
        ComponentInfo componentInfo = this.m_contextInfo;
        return (componentInfo == null || (bundle = componentInfo.metaData) == null || !bundle.containsKey(str)) ? "" : String.valueOf(bundle.get(str));
    }

    public void initContextInfo(Context context) {
        if (context instanceof Activity) {
            this.m_contextInfo = context.getPackageManager().getActivityInfo(((Activity) context).getComponentName(), 128);
        } else if (context instanceof Service) {
            this.m_contextInfo = context.getPackageManager().getServiceInfo(new ComponentName(context, context.getClass()), 128);
        }
    }

    public LoadingResult loadQtLibraries() {
        int i2;
        if (this.m_librariesLoaded) {
            return LoadingResult.AlreadyLoaded;
        }
        if (!useLocalQtLibs()) {
            return LoadingResult.Failed;
        }
        if (this.m_extractedNativeLibsDir == null) {
            parseNativeLibrariesDir();
        }
        if (isUncompressedNativeLibs()) {
            String apkNativeLibrariesDir = getApkNativeLibrariesDir();
            setEnvironmentVariable("QT_PLUGIN_PATH", apkNativeLibrariesDir);
            setEnvironmentVariable("QML_PLUGIN_PATH", apkNativeLibrariesDir);
        } else {
            String str = this.m_extractedNativeLibsDir;
            if (str == null || str.isEmpty()) {
                return LoadingResult.Failed;
            }
            setEnvironmentVariable("QT_PLUGIN_PATH", this.m_extractedNativeLibsDir);
            setEnvironmentVariable("QML_PLUGIN_PATH", this.m_extractedNativeLibsDir);
        }
        ArrayList<String> qtLibrariesList = getQtLibrariesList();
        qtLibrariesList.addAll(getLocalLibrariesList());
        if (Debug.isDebuggerConnected()) {
            if (Os.getenv("QT_ANDROID_DEBUGGER_MAIN_THREAD_SLEEP_MS") != null) {
                try {
                    i2 = Integer.parseInt(Os.getenv("QT_ANDROID_DEBUGGER_MAIN_THREAD_SLEEP_MS"));
                } catch (NumberFormatException unused) {
                    i2 = 3000;
                }
            } else {
                i2 = 3000;
            }
            if (i2 > 0) {
                QtNative.getQtThread().sleep(i2);
            }
        }
        if (!loadLibraries(qtLibrariesList)) {
            return LoadingResult.Failed;
        }
        if (!loadLibraries(new ArrayList<>(preferredAbiLibs(getBundledLibs())))) {
            return LoadingResult.Failed;
        }
        if (this.m_mainLibName == null) {
            this.m_mainLibName = getMetaData("android.app.lib_name");
        }
        if (!loadMainLibrary(this.m_mainLibName + "_" + this.m_preferredAbi)) {
            return LoadingResult.Failed;
        }
        this.m_librariesLoaded = true;
        return LoadingResult.Succeeded;
    }

    public void setEnvironmentVariable(String str, String str2) {
        try {
            Os.setenv(str, str2, true);
            this.m_environmentVariables.put(str, str2);
        } catch (Exception e2) {
            e2.printStackTrace();
        }
    }

    public void setEnvironmentVariables(String str) {
        if (str == null || str.isEmpty()) {
            return;
        }
        for (String str2 : str.replaceAll("\t", " ").split(" ")) {
            String[] strArrSplit = str2.split("=", 2);
            if (strArrSplit.length >= 2 && !strArrSplit[0].isEmpty()) {
                setEnvironmentVariable(strArrSplit[0], strArrSplit[1]);
            }
        }
    }

    public void setMainLibraryName(String str) {
        this.m_mainLibName = str;
    }
}
