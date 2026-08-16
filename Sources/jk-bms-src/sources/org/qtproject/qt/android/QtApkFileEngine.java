package org.qtproject.qt.android;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.res.AssetFileDescriptor;
import android.content.res.AssetManager;
import android.os.Build;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.ByteOrder;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.function.Predicate;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/* JADX INFO: loaded from: classes.dex */
@UsedFromNativeCode
class QtApkFileEngine {
    private static final String QtTAG = "QtApkFileEngine";
    private static String m_appApkPath;
    private AssetFileDescriptor m_assetFd;
    private FileInputStream m_assetInputStream;
    private final AssetManager m_assetManager;
    private long m_pos = -1;

    public static class JFileInfo {
        boolean isDir;
        String relativePath;
        long size;
    }

    public QtApkFileEngine(Context context) {
        this.m_assetManager = context.getAssets();
    }

    public static ArrayList<JFileInfo> getApkFileInfos(String str) {
        ArrayList<JFileInfo> arrayList = new ArrayList<>();
        HashSet<String> hashSet = new HashSet();
        HashSet<String> hashSet2 = new HashSet();
        try {
            ZipFile zipFile = new ZipFile(str);
            try {
                Enumeration<? extends ZipEntry> enumerationEntries = zipFile.entries();
                while (enumerationEntries.hasMoreElements()) {
                    ZipEntry zipEntryNextElement = enumerationEntries.nextElement();
                    String name = zipEntryNextElement.getName();
                    if (name.startsWith("lib/")) {
                        JFileInfo jFileInfo = new JFileInfo();
                        jFileInfo.relativePath = name;
                        jFileInfo.isDir = zipEntryNextElement.isDirectory();
                        jFileInfo.size = zipEntryNextElement.getSize();
                        arrayList.add(jFileInfo);
                        hashSet.add(name.substring(0, name.lastIndexOf("/") + 1));
                    }
                }
                for (String str2 : hashSet) {
                    int iIndexOf = 0;
                    while (true) {
                        iIndexOf = str2.indexOf("/", iIndexOf + 1);
                        if (iIndexOf != -1) {
                            hashSet2.add(str2.substring(0, iIndexOf));
                        }
                    }
                }
                for (String str3 : hashSet2) {
                    JFileInfo jFileInfo2 = new JFileInfo();
                    jFileInfo2.relativePath = str3;
                    jFileInfo2.isDir = true;
                    jFileInfo2.size = -1L;
                    arrayList.add(jFileInfo2);
                }
                arrayList.sort(Comparator.comparing(new s()));
                zipFile.close();
            } catch (Throwable th) {
                try {
                    zipFile.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        } catch (Exception e2) {
            e2.toString();
        }
        return arrayList;
    }

    public static String getAppApkFilePath() {
        String str = m_appApkPath;
        if (str != null) {
            return str;
        }
        try {
            Context context = QtNative.getContext();
            ApplicationInfo applicationInfo = context.getPackageManager().getApplicationInfo(context.getPackageName(), 0);
            String[] strArr = applicationInfo.splitSourceDirs;
            if (strArr != null) {
                m_appApkPath = (String) Arrays.stream(strArr).filter(new q()).findFirst().orElse(null);
            }
            if (m_appApkPath == null) {
                m_appApkPath = applicationInfo.sourceDir;
            }
            return m_appApkPath;
        } catch (PackageManager.NameNotFoundException e2) {
            e2.toString();
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static /* synthetic */ boolean lambda$getAppApkFilePath$0(String str, String str2) {
        return str.endsWith(str2.replace('-', '_') + ".apk");
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Type inference failed for: r1v0, types: [org.qtproject.qt.android.r] */
    public static /* synthetic */ boolean lambda$getAppApkFilePath$1(final String str) {
        return Arrays.stream(Build.SUPPORTED_ABIS).anyMatch(new Predicate() { // from class: org.qtproject.qt.android.r
            @Override // java.util.function.Predicate
            public final boolean test(Object obj) {
                return QtApkFileEngine.lambda$getAppApkFilePath$0(str, (String) obj);
            }
        });
    }

    public boolean close() {
        try {
            FileInputStream fileInputStream = this.m_assetInputStream;
            if (fileInputStream != null) {
                fileInputStream.close();
            }
            AssetFileDescriptor assetFileDescriptor = this.m_assetFd;
            if (assetFileDescriptor != null) {
                assetFileDescriptor.close();
            }
        } catch (IOException e2) {
            e2.toString();
        }
        return this.m_assetInputStream == null && this.m_assetFd == null;
    }

    public MappedByteBuffer getMappedByteBuffer(long j2, long j3) {
        try {
            FileChannel channel = this.m_assetInputStream.getChannel();
            MappedByteBuffer map = channel.map(FileChannel.MapMode.READ_ONLY, channel.position() + j2, j3);
            map.order(ByteOrder.LITTLE_ENDIAN);
            channel.close();
            return map;
        } catch (Exception e2) {
            e2.toString();
            return null;
        }
    }

    public boolean open(String str) {
        try {
            AssetFileDescriptor assetFileDescriptorOpenNonAssetFd = this.m_assetManager.openNonAssetFd(str);
            this.m_assetFd = assetFileDescriptorOpenNonAssetFd;
            this.m_assetInputStream = assetFileDescriptorOpenNonAssetFd.createInputStream();
        } catch (IOException e2) {
            e2.toString();
        }
        return this.m_assetInputStream != null;
    }

    public long pos() {
        return this.m_pos;
    }

    public byte[] read(long j2) {
        if (this.m_assetInputStream == null) {
            return null;
        }
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byte[] bArr = new byte[1024];
        int i2 = 0;
        while (i2 < j2) {
            try {
                int i3 = this.m_assetInputStream.read(bArr, 0, Math.min(1024, ((int) j2) - i2));
                if (i3 == -1) {
                    break;
                }
                byteArrayOutputStream.write(bArr, 0, i3);
                i2 += i3;
            } catch (IOException e2) {
                e2.toString();
            }
        }
        byteArrayOutputStream.close();
        return byteArrayOutputStream.toByteArray();
    }

    public boolean seek(int i2) {
        FileInputStream fileInputStream = this.m_assetInputStream;
        if (fileInputStream == null || !fileInputStream.markSupported()) {
            return false;
        }
        try {
            this.m_assetInputStream.mark(i2);
            this.m_assetInputStream.reset();
            this.m_pos = i2;
            return true;
        } catch (IOException unused) {
            return false;
        }
    }
}
