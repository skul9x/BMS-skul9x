package v;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.AssetManager;
import android.os.Build;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Iterator;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.Executor;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.Inflater;

/* JADX INFO: loaded from: classes.dex */
public abstract class g {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public static final u.a f709a = new u.a(1);

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public static final byte[] f710b = {112, 114, 111, 0};

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public static final byte[] f711c = {112, 114, 109, 0};

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public static final byte[] f712d = {48, 49, 53, 0};

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public static final byte[] f713e = {48, 49, 48, 0};

    /* JADX INFO: renamed from: f, reason: collision with root package name */
    public static final byte[] f714f = {48, 48, 57, 0};

    /* JADX INFO: renamed from: g, reason: collision with root package name */
    public static final byte[] f715g = {48, 48, 53, 0};

    /* JADX INFO: renamed from: h, reason: collision with root package name */
    public static final byte[] f716h = {48, 48, 49, 0};

    /* JADX INFO: renamed from: i, reason: collision with root package name */
    public static final byte[] f717i = {48, 48, 49, 0};

    /* JADX INFO: renamed from: j, reason: collision with root package name */
    public static final byte[] f718j = {48, 48, 50, 0};

    public static byte[] a(byte[] bArr) {
        Deflater deflater = new Deflater(1);
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        try {
            DeflaterOutputStream deflaterOutputStream = new DeflaterOutputStream(byteArrayOutputStream, deflater);
            try {
                deflaterOutputStream.write(bArr);
                deflaterOutputStream.close();
                deflater.end();
                return byteArrayOutputStream.toByteArray();
            } catch (Throwable th) {
                try {
                    deflaterOutputStream.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        } catch (Throwable th3) {
            deflater.end();
            throw th3;
        }
    }

    public static byte[] b(c[] cVarArr, byte[] bArr) throws IOException {
        int length = 0;
        for (c cVar : cVarArr) {
            length += ((((cVar.f705g * 2) + 7) & (-8)) / 8) + (cVar.f703e * 2) + d(cVar.f699a, cVar.f700b, bArr).getBytes(StandardCharsets.UTF_8).length + 16 + cVar.f704f;
        }
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream(length);
        if (Arrays.equals(bArr, f714f)) {
            for (c cVar2 : cVarArr) {
                p(byteArrayOutputStream, cVar2, d(cVar2.f699a, cVar2.f700b, bArr));
                r(byteArrayOutputStream, cVar2);
                int[] iArr = cVar2.f706h;
                int length2 = iArr.length;
                int i2 = 0;
                int i3 = 0;
                while (i2 < length2) {
                    int i4 = iArr[i2];
                    u(byteArrayOutputStream, i4 - i3);
                    i2++;
                    i3 = i4;
                }
                q(byteArrayOutputStream, cVar2);
            }
        } else {
            for (c cVar3 : cVarArr) {
                p(byteArrayOutputStream, cVar3, d(cVar3.f699a, cVar3.f700b, bArr));
            }
            for (c cVar4 : cVarArr) {
                r(byteArrayOutputStream, cVar4);
                int[] iArr2 = cVar4.f706h;
                int length3 = iArr2.length;
                int i5 = 0;
                int i6 = 0;
                while (i5 < length3) {
                    int i7 = iArr2[i5];
                    u(byteArrayOutputStream, i7 - i6);
                    i5++;
                    i6 = i7;
                }
                q(byteArrayOutputStream, cVar4);
            }
        }
        if (byteArrayOutputStream.size() == length) {
            return byteArrayOutputStream.toByteArray();
        }
        throw new IllegalStateException("The bytes saved do not match expectation. actual=" + byteArrayOutputStream.size() + " expected=" + length);
    }

    public static boolean c(File file) {
        if (!file.isDirectory()) {
            file.delete();
            return true;
        }
        File[] fileArrListFiles = file.listFiles();
        if (fileArrListFiles == null) {
            return false;
        }
        boolean z2 = true;
        for (File file2 : fileArrListFiles) {
            z2 = c(file2) && z2;
        }
        return z2;
    }

    public static String d(String str, String str2, byte[] bArr) {
        byte[] bArr2 = f716h;
        boolean zEquals = Arrays.equals(bArr, bArr2);
        byte[] bArr3 = f715g;
        Object obj = (zEquals || Arrays.equals(bArr, bArr3)) ? ":" : "!";
        if (str.length() <= 0) {
            if ("!".equals(obj)) {
                return str2.replace(":", "!");
            }
            return ":".equals(obj) ? str2.replace("!", ":") : str2;
        }
        if (str2.equals("classes.dex")) {
            return str;
        }
        if (str2.contains("!") || str2.contains(":")) {
            if ("!".equals(obj)) {
                return str2.replace(":", "!");
            }
            return ":".equals(obj) ? str2.replace("!", ":") : str2;
        }
        if (str2.endsWith(".apk")) {
            return str2;
        }
        StringBuilder sb = new StringBuilder();
        sb.append(str);
        sb.append((Arrays.equals(bArr, bArr2) || Arrays.equals(bArr, bArr3)) ? ":" : "!");
        sb.append(str2);
        return sb.toString();
    }

    public static void e(PackageInfo packageInfo, File file) {
        try {
            DataOutputStream dataOutputStream = new DataOutputStream(new FileOutputStream(new File(file, "profileinstaller_profileWrittenFor_lastUpdateTime.dat")));
            try {
                dataOutputStream.writeLong(packageInfo.lastUpdateTime);
                dataOutputStream.close();
            } catch (Throwable th) {
                try {
                    dataOutputStream.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        } catch (IOException unused) {
        }
    }

    public static byte[] f(InputStream inputStream, int i2) throws IOException {
        byte[] bArr = new byte[i2];
        int i3 = 0;
        while (i3 < i2) {
            int i4 = inputStream.read(bArr, i3, i2 - i3);
            if (i4 < 0) {
                throw new IllegalStateException("Not enough bytes to read: " + i2);
            }
            i3 += i4;
        }
        return bArr;
    }

    public static int[] g(ByteArrayInputStream byteArrayInputStream, int i2) {
        int[] iArr = new int[i2];
        int iM = 0;
        for (int i3 = 0; i3 < i2; i3++) {
            iM += (int) m(byteArrayInputStream, 2);
            iArr[i3] = iM;
        }
        return iArr;
    }

    public static byte[] h(FileInputStream fileInputStream, int i2, int i3) {
        Inflater inflater = new Inflater();
        try {
            byte[] bArr = new byte[i3];
            byte[] bArr2 = new byte[2048];
            int i4 = 0;
            int iInflate = 0;
            while (!inflater.finished() && !inflater.needsDictionary() && i4 < i2) {
                int i5 = fileInputStream.read(bArr2);
                if (i5 < 0) {
                    throw new IllegalStateException("Invalid zip data. Stream ended after $totalBytesRead bytes. Expected " + i2 + " bytes");
                }
                inflater.setInput(bArr2, 0, i5);
                try {
                    iInflate += inflater.inflate(bArr, iInflate, i3 - iInflate);
                    i4 += i5;
                } catch (DataFormatException e2) {
                    throw new IllegalStateException(e2.getMessage());
                }
            }
            if (i4 == i2) {
                if (!inflater.finished()) {
                    throw new IllegalStateException("Inflater did not finish");
                }
                inflater.end();
                return bArr;
            }
            throw new IllegalStateException("Didn't read enough bytes during decompression. expected=" + i2 + " actual=" + i4);
        } catch (Throwable th) {
            inflater.end();
            throw th;
        }
    }

    public static c[] i(FileInputStream fileInputStream, byte[] bArr, byte[] bArr2, c[] cVarArr) throws IOException {
        byte[] bArr3 = f717i;
        if (!Arrays.equals(bArr, bArr3)) {
            if (!Arrays.equals(bArr, f718j)) {
                throw new IllegalStateException("Unsupported meta version");
            }
            int iM = (int) m(fileInputStream, 2);
            byte[] bArrH = h(fileInputStream, (int) m(fileInputStream, 4), (int) m(fileInputStream, 4));
            if (fileInputStream.read() > 0) {
                throw new IllegalStateException("Content found after the end of file");
            }
            ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(bArrH);
            try {
                c[] cVarArrK = k(byteArrayInputStream, bArr2, iM, cVarArr);
                byteArrayInputStream.close();
                return cVarArrK;
            } catch (Throwable th) {
                try {
                    byteArrayInputStream.close();
                } catch (Throwable th2) {
                    th.addSuppressed(th2);
                }
                throw th;
            }
        }
        if (Arrays.equals(f712d, bArr2)) {
            throw new IllegalStateException("Requires new Baseline Profile Metadata. Please rebuild the APK with Android Gradle Plugin 7.2 Canary 7 or higher");
        }
        if (!Arrays.equals(bArr, bArr3)) {
            throw new IllegalStateException("Unsupported meta version");
        }
        int iM2 = (int) m(fileInputStream, 1);
        byte[] bArrH2 = h(fileInputStream, (int) m(fileInputStream, 4), (int) m(fileInputStream, 4));
        if (fileInputStream.read() > 0) {
            throw new IllegalStateException("Content found after the end of file");
        }
        ByteArrayInputStream byteArrayInputStream2 = new ByteArrayInputStream(bArrH2);
        try {
            c[] cVarArrJ = j(byteArrayInputStream2, iM2, cVarArr);
            byteArrayInputStream2.close();
            return cVarArrJ;
        } catch (Throwable th3) {
            try {
                byteArrayInputStream2.close();
            } catch (Throwable th4) {
                th3.addSuppressed(th4);
            }
            throw th3;
        }
    }

    public static c[] j(ByteArrayInputStream byteArrayInputStream, int i2, c[] cVarArr) {
        if (byteArrayInputStream.available() == 0) {
            return new c[0];
        }
        if (i2 != cVarArr.length) {
            throw new IllegalStateException("Mismatched number of dex files found in metadata");
        }
        String[] strArr = new String[i2];
        int[] iArr = new int[i2];
        for (int i3 = 0; i3 < i2; i3++) {
            int iM = (int) m(byteArrayInputStream, 2);
            iArr[i3] = (int) m(byteArrayInputStream, 2);
            strArr[i3] = new String(f(byteArrayInputStream, iM), StandardCharsets.UTF_8);
        }
        for (int i4 = 0; i4 < i2; i4++) {
            c cVar = cVarArr[i4];
            if (!cVar.f700b.equals(strArr[i4])) {
                throw new IllegalStateException("Order of dexfiles in metadata did not match baseline");
            }
            int i5 = iArr[i4];
            cVar.f703e = i5;
            cVar.f706h = g(byteArrayInputStream, i5);
        }
        return cVarArr;
    }

    public static c[] k(ByteArrayInputStream byteArrayInputStream, byte[] bArr, int i2, c[] cVarArr) throws IOException {
        if (byteArrayInputStream.available() == 0) {
            return new c[0];
        }
        if (i2 != cVarArr.length) {
            throw new IllegalStateException("Mismatched number of dex files found in metadata");
        }
        for (int i3 = 0; i3 < i2; i3++) {
            m(byteArrayInputStream, 2);
            String str = new String(f(byteArrayInputStream, (int) m(byteArrayInputStream, 2)), StandardCharsets.UTF_8);
            long jM = m(byteArrayInputStream, 4);
            int iM = (int) m(byteArrayInputStream, 2);
            c cVar = null;
            if (cVarArr.length > 0) {
                int iIndexOf = str.indexOf("!");
                if (iIndexOf < 0) {
                    iIndexOf = str.indexOf(":");
                }
                String strSubstring = iIndexOf > 0 ? str.substring(iIndexOf + 1) : str;
                for (int i4 = 0; i4 < cVarArr.length; i4++) {
                    if (cVarArr[i4].f700b.equals(strSubstring)) {
                        cVar = cVarArr[i4];
                        break;
                    }
                }
            }
            if (cVar == null) {
                throw new IllegalStateException("Missing profile key: ".concat(str));
            }
            cVar.f702d = jM;
            int[] iArrG = g(byteArrayInputStream, iM);
            if (Arrays.equals(bArr, f716h)) {
                cVar.f703e = iM;
                cVar.f706h = iArrG;
            }
        }
        return cVarArr;
    }

    public static c[] l(FileInputStream fileInputStream, byte[] bArr, String str) throws IOException {
        if (!Arrays.equals(bArr, f713e)) {
            throw new IllegalStateException("Unsupported version");
        }
        int iM = (int) m(fileInputStream, 1);
        byte[] bArrH = h(fileInputStream, (int) m(fileInputStream, 4), (int) m(fileInputStream, 4));
        if (fileInputStream.read() > 0) {
            throw new IllegalStateException("Content found after the end of file");
        }
        ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(bArrH);
        try {
            c[] cVarArrN = n(byteArrayInputStream, str, iM);
            byteArrayInputStream.close();
            return cVarArrN;
        } catch (Throwable th) {
            try {
                byteArrayInputStream.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    public static long m(InputStream inputStream, int i2) throws IOException {
        byte[] bArrF = f(inputStream, i2);
        long j2 = 0;
        for (int i3 = 0; i3 < i2; i3++) {
            j2 += ((long) (bArrF[i3] & 255)) << (i3 * 8);
        }
        return j2;
    }

    public static c[] n(ByteArrayInputStream byteArrayInputStream, String str, int i2) throws IOException {
        TreeMap treeMap;
        if (byteArrayInputStream.available() == 0) {
            return new c[0];
        }
        c[] cVarArr = new c[i2];
        for (int i3 = 0; i3 < i2; i3++) {
            int iM = (int) m(byteArrayInputStream, 2);
            int iM2 = (int) m(byteArrayInputStream, 2);
            cVarArr[i3] = new c(str, new String(f(byteArrayInputStream, iM), StandardCharsets.UTF_8), m(byteArrayInputStream, 4), iM2, (int) m(byteArrayInputStream, 4), (int) m(byteArrayInputStream, 4), new int[iM2], new TreeMap());
        }
        for (int i4 = 0; i4 < i2; i4++) {
            c cVar = cVarArr[i4];
            int iAvailable = byteArrayInputStream.available() - cVar.f704f;
            int iM3 = 0;
            while (true) {
                int iAvailable2 = byteArrayInputStream.available();
                treeMap = cVar.f707i;
                if (iAvailable2 <= iAvailable) {
                    break;
                }
                iM3 += (int) m(byteArrayInputStream, 2);
                treeMap.put(Integer.valueOf(iM3), 1);
                for (int iM4 = (int) m(byteArrayInputStream, 2); iM4 > 0; iM4--) {
                    m(byteArrayInputStream, 2);
                    int iM5 = (int) m(byteArrayInputStream, 1);
                    if (iM5 != 6 && iM5 != 7) {
                        while (iM5 > 0) {
                            m(byteArrayInputStream, 1);
                            for (int iM6 = (int) m(byteArrayInputStream, 1); iM6 > 0; iM6--) {
                                m(byteArrayInputStream, 2);
                            }
                            iM5--;
                        }
                    }
                }
            }
            if (byteArrayInputStream.available() != iAvailable) {
                throw new IllegalStateException("Read too much data during profile line parse");
            }
            cVar.f706h = g(byteArrayInputStream, cVar.f703e);
            int i5 = cVar.f705g;
            BitSet bitSetValueOf = BitSet.valueOf(f(byteArrayInputStream, (((i5 * 2) + 7) & (-8)) / 8));
            for (int i6 = 0; i6 < i5; i6++) {
                int i7 = bitSetValueOf.get(i6) ? 2 : 0;
                if (bitSetValueOf.get(i6 + i5)) {
                    i7 |= 4;
                }
                if (i7 != 0) {
                    Integer num = (Integer) treeMap.get(Integer.valueOf(i6));
                    if (num == null) {
                        num = 0;
                    }
                    treeMap.put(Integer.valueOf(i6), Integer.valueOf(i7 | num.intValue()));
                }
            }
        }
        return cVarArr;
    }

    public static boolean o(ByteArrayOutputStream byteArrayOutputStream, byte[] bArr, c[] cVarArr) throws IOException {
        ArrayList arrayList;
        int length;
        byte[] bArr2 = f712d;
        int i2 = 0;
        if (!Arrays.equals(bArr, bArr2)) {
            byte[] bArr3 = f713e;
            if (Arrays.equals(bArr, bArr3)) {
                byte[] bArrB = b(cVarArr, bArr3);
                t(byteArrayOutputStream, cVarArr.length, 1);
                t(byteArrayOutputStream, bArrB.length, 4);
                byte[] bArrA = a(bArrB);
                t(byteArrayOutputStream, bArrA.length, 4);
                byteArrayOutputStream.write(bArrA);
                return true;
            }
            byte[] bArr4 = f715g;
            if (Arrays.equals(bArr, bArr4)) {
                t(byteArrayOutputStream, cVarArr.length, 1);
                for (c cVar : cVarArr) {
                    int size = cVar.f707i.size() * 4;
                    String strD = d(cVar.f699a, cVar.f700b, bArr4);
                    Charset charset = StandardCharsets.UTF_8;
                    u(byteArrayOutputStream, strD.getBytes(charset).length);
                    u(byteArrayOutputStream, cVar.f706h.length);
                    t(byteArrayOutputStream, size, 4);
                    t(byteArrayOutputStream, cVar.f701c, 4);
                    byteArrayOutputStream.write(strD.getBytes(charset));
                    Iterator it = cVar.f707i.keySet().iterator();
                    while (it.hasNext()) {
                        u(byteArrayOutputStream, ((Integer) it.next()).intValue());
                        u(byteArrayOutputStream, 0);
                    }
                    for (int i3 : cVar.f706h) {
                        u(byteArrayOutputStream, i3);
                    }
                }
                return true;
            }
            byte[] bArr5 = f714f;
            if (Arrays.equals(bArr, bArr5)) {
                byte[] bArrB2 = b(cVarArr, bArr5);
                t(byteArrayOutputStream, cVarArr.length, 1);
                t(byteArrayOutputStream, bArrB2.length, 4);
                byte[] bArrA2 = a(bArrB2);
                t(byteArrayOutputStream, bArrA2.length, 4);
                byteArrayOutputStream.write(bArrA2);
                return true;
            }
            byte[] bArr6 = f716h;
            if (!Arrays.equals(bArr, bArr6)) {
                return false;
            }
            u(byteArrayOutputStream, cVarArr.length);
            for (c cVar2 : cVarArr) {
                String strD2 = d(cVar2.f699a, cVar2.f700b, bArr6);
                Charset charset2 = StandardCharsets.UTF_8;
                u(byteArrayOutputStream, strD2.getBytes(charset2).length);
                TreeMap treeMap = cVar2.f707i;
                u(byteArrayOutputStream, treeMap.size());
                u(byteArrayOutputStream, cVar2.f706h.length);
                t(byteArrayOutputStream, cVar2.f701c, 4);
                byteArrayOutputStream.write(strD2.getBytes(charset2));
                Iterator it2 = treeMap.keySet().iterator();
                while (it2.hasNext()) {
                    u(byteArrayOutputStream, ((Integer) it2.next()).intValue());
                }
                for (int i4 : cVar2.f706h) {
                    u(byteArrayOutputStream, i4);
                }
            }
            return true;
        }
        ArrayList arrayList2 = new ArrayList(3);
        ArrayList arrayList3 = new ArrayList(3);
        ByteArrayOutputStream byteArrayOutputStream2 = new ByteArrayOutputStream();
        try {
            u(byteArrayOutputStream2, cVarArr.length);
            int i5 = 2;
            int i6 = 2;
            for (c cVar3 : cVarArr) {
                t(byteArrayOutputStream2, cVar3.f701c, 4);
                t(byteArrayOutputStream2, cVar3.f702d, 4);
                t(byteArrayOutputStream2, cVar3.f705g, 4);
                String strD3 = d(cVar3.f699a, cVar3.f700b, bArr2);
                Charset charset3 = StandardCharsets.UTF_8;
                int length2 = strD3.getBytes(charset3).length;
                u(byteArrayOutputStream2, length2);
                i6 = i6 + 14 + length2;
                byteArrayOutputStream2.write(strD3.getBytes(charset3));
            }
            byte[] byteArray = byteArrayOutputStream2.toByteArray();
            if (i6 != byteArray.length) {
                throw new IllegalStateException("Expected size " + i6 + ", does not match actual size " + byteArray.length);
            }
            o oVar = new o(d.DEX_FILES, byteArray, false);
            byteArrayOutputStream2.close();
            arrayList2.add(oVar);
            ByteArrayOutputStream byteArrayOutputStream3 = new ByteArrayOutputStream();
            int i7 = 0;
            int i8 = 0;
            while (i7 < cVarArr.length) {
                try {
                    c cVar4 = cVarArr[i7];
                    u(byteArrayOutputStream3, i7);
                    u(byteArrayOutputStream3, cVar4.f703e);
                    i8 = i8 + 4 + (cVar4.f703e * 2);
                    int[] iArr = cVar4.f706h;
                    int length3 = iArr.length;
                    int i9 = i2;
                    int i10 = i9;
                    while (i9 < length3) {
                        int i11 = iArr[i9];
                        u(byteArrayOutputStream3, i11 - i10);
                        i9++;
                        i10 = i11;
                    }
                    i7++;
                    i2 = 0;
                } catch (Throwable th) {
                    try {
                        byteArrayOutputStream3.close();
                        throw th;
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                        throw th;
                    }
                }
            }
            byte[] byteArray2 = byteArrayOutputStream3.toByteArray();
            if (i8 != byteArray2.length) {
                throw new IllegalStateException("Expected size " + i8 + ", does not match actual size " + byteArray2.length);
            }
            o oVar2 = new o(d.CLASSES, byteArray2, true);
            byteArrayOutputStream3.close();
            arrayList2.add(oVar2);
            ByteArrayOutputStream byteArrayOutputStream4 = new ByteArrayOutputStream();
            int i12 = 0;
            int i13 = 0;
            while (i12 < cVarArr.length) {
                try {
                    c cVar5 = cVarArr[i12];
                    Iterator it3 = cVar5.f707i.entrySet().iterator();
                    int iIntValue = 0;
                    while (it3.hasNext()) {
                        iIntValue |= ((Integer) ((Map.Entry) it3.next()).getValue()).intValue();
                    }
                    ByteArrayOutputStream byteArrayOutputStream5 = new ByteArrayOutputStream();
                    try {
                        q(byteArrayOutputStream5, cVar5);
                        byte[] byteArray3 = byteArrayOutputStream5.toByteArray();
                        byteArrayOutputStream5.close();
                        ByteArrayOutputStream byteArrayOutputStream6 = new ByteArrayOutputStream();
                        try {
                            r(byteArrayOutputStream6, cVar5);
                            byte[] byteArray4 = byteArrayOutputStream6.toByteArray();
                            byteArrayOutputStream6.close();
                            u(byteArrayOutputStream4, i12);
                            int length4 = byteArray3.length + i5 + byteArray4.length;
                            int i14 = i13 + 6;
                            ArrayList arrayList4 = arrayList3;
                            t(byteArrayOutputStream4, length4, 4);
                            u(byteArrayOutputStream4, iIntValue);
                            byteArrayOutputStream4.write(byteArray3);
                            byteArrayOutputStream4.write(byteArray4);
                            i13 = i14 + length4;
                            i12++;
                            arrayList3 = arrayList4;
                            i5 = 2;
                        } catch (Throwable th3) {
                            try {
                                byteArrayOutputStream6.close();
                                throw th3;
                            } catch (Throwable th4) {
                                th3.addSuppressed(th4);
                                throw th3;
                            }
                        }
                    } catch (Throwable th5) {
                        try {
                            byteArrayOutputStream5.close();
                            throw th5;
                        } catch (Throwable th6) {
                            th5.addSuppressed(th6);
                            throw th5;
                        }
                    }
                } catch (Throwable th7) {
                    try {
                        byteArrayOutputStream4.close();
                        throw th7;
                    } catch (Throwable th8) {
                        th7.addSuppressed(th8);
                        throw th7;
                    }
                }
            }
            ArrayList arrayList5 = arrayList3;
            byte[] byteArray5 = byteArrayOutputStream4.toByteArray();
            if (i13 != byteArray5.length) {
                throw new IllegalStateException("Expected size " + i13 + ", does not match actual size " + byteArray5.length);
            }
            o oVar3 = new o(d.METHODS, byteArray5, true);
            byteArrayOutputStream4.close();
            arrayList2.add(oVar3);
            long j2 = 4;
            long size2 = j2 + j2 + 4 + ((long) (arrayList2.size() * 16));
            t(byteArrayOutputStream, arrayList2.size(), 4);
            int i15 = 0;
            while (i15 < arrayList2.size()) {
                o oVar4 = (o) arrayList2.get(i15);
                t(byteArrayOutputStream, oVar4.f729a.getValue(), 4);
                t(byteArrayOutputStream, size2, 4);
                byte[] bArr7 = oVar4.f730b;
                if (oVar4.f731c) {
                    long length5 = bArr7.length;
                    byte[] bArrA3 = a(bArr7);
                    arrayList = arrayList5;
                    arrayList.add(bArrA3);
                    t(byteArrayOutputStream, bArrA3.length, 4);
                    t(byteArrayOutputStream, length5, 4);
                    length = bArrA3.length;
                } else {
                    arrayList = arrayList5;
                    arrayList.add(bArr7);
                    t(byteArrayOutputStream, bArr7.length, 4);
                    t(byteArrayOutputStream, 0L, 4);
                    length = bArr7.length;
                }
                size2 += (long) length;
                i15++;
                arrayList5 = arrayList;
            }
            ArrayList arrayList6 = arrayList5;
            for (int i16 = 0; i16 < arrayList6.size(); i16++) {
                byteArrayOutputStream.write((byte[]) arrayList6.get(i16));
            }
            return true;
        } catch (Throwable th9) {
            try {
                byteArrayOutputStream2.close();
                throw th9;
            } catch (Throwable th10) {
                th9.addSuppressed(th10);
                throw th9;
            }
        }
    }

    public static void p(ByteArrayOutputStream byteArrayOutputStream, c cVar, String str) throws IOException {
        Charset charset = StandardCharsets.UTF_8;
        u(byteArrayOutputStream, str.getBytes(charset).length);
        u(byteArrayOutputStream, cVar.f703e);
        t(byteArrayOutputStream, cVar.f704f, 4);
        t(byteArrayOutputStream, cVar.f701c, 4);
        t(byteArrayOutputStream, cVar.f705g, 4);
        byteArrayOutputStream.write(str.getBytes(charset));
    }

    public static void q(ByteArrayOutputStream byteArrayOutputStream, c cVar) throws IOException {
        byte[] bArr = new byte[(((cVar.f705g * 2) + 7) & (-8)) / 8];
        for (Map.Entry entry : cVar.f707i.entrySet()) {
            int iIntValue = ((Integer) entry.getKey()).intValue();
            int iIntValue2 = ((Integer) entry.getValue()).intValue();
            if ((iIntValue2 & 2) != 0) {
                int i2 = iIntValue / 8;
                bArr[i2] = (byte) (bArr[i2] | (1 << (iIntValue % 8)));
            }
            if ((iIntValue2 & 4) != 0) {
                int i3 = iIntValue + cVar.f705g;
                int i4 = i3 / 8;
                bArr[i4] = (byte) ((1 << (i3 % 8)) | bArr[i4]);
            }
        }
        byteArrayOutputStream.write(bArr);
    }

    public static void r(ByteArrayOutputStream byteArrayOutputStream, c cVar) throws IOException {
        int i2 = 0;
        for (Map.Entry entry : cVar.f707i.entrySet()) {
            int iIntValue = ((Integer) entry.getKey()).intValue();
            if ((((Integer) entry.getValue()).intValue() & 1) != 0) {
                u(byteArrayOutputStream, iIntValue - i2);
                u(byteArrayOutputStream, 0);
                i2 = iIntValue;
            }
        }
    }

    /* JADX WARN: Code duplicated, block: B:100:0x015e A[Catch: all -> 0x0174, TRY_LEAVE, TryCatch #10 {all -> 0x0174, blocks: (B:98:0x0152, B:100:0x015e, B:111:0x0177, B:112:0x017c), top: B:239:0x0152 }] */
    /* JADX WARN: Code duplicated, block: B:111:0x0177 A[Catch: all -> 0x0174, TRY_ENTER, TryCatch #10 {all -> 0x0174, blocks: (B:98:0x0152, B:100:0x015e, B:111:0x0177, B:112:0x017c), top: B:239:0x0152 }] */
    /* JADX WARN: Code duplicated, block: B:119:0x0187 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:120:0x0189 A[Catch: IllegalStateException -> 0x016d, IOException -> 0x016f, FileNotFoundException -> 0x0172, TRY_LEAVE, TryCatch #28 {FileNotFoundException -> 0x0172, IOException -> 0x016f, IllegalStateException -> 0x016d, blocks: (B:96:0x014a, B:101:0x0168, B:120:0x0189, B:118:0x0186, B:117:0x0183), top: B:270:0x014a }] */
    /* JADX WARN: Code duplicated, block: B:127:0x019f  */
    /* JADX WARN: Code duplicated, block: B:130:0x01a8  */
    /* JADX WARN: Code duplicated, block: B:138:0x01c2 A[Catch: all -> 0x01d1, TRY_LEAVE, TryCatch #28 {all -> 0x01d1, blocks: (B:136:0x01b6, B:138:0x01c2, B:147:0x01d4), top: B:259:0x01b6 }] */
    /* JADX WARN: Code duplicated, block: B:147:0x01d4 A[Catch: all -> 0x01d1, TRY_ENTER, TRY_LEAVE, TryCatch #28 {all -> 0x01d1, blocks: (B:136:0x01b6, B:138:0x01c2, B:147:0x01d4), top: B:259:0x01b6 }] */
    /* JADX WARN: Code duplicated, block: B:159:0x01f2  */
    /* JADX WARN: Code duplicated, block: B:163:0x01fc  */
    /* JADX WARN: Code duplicated, block: B:164:0x0200  */
    /* JADX WARN: Code duplicated, block: B:172:0x021a A[Catch: all -> 0x023d, TRY_LEAVE, TryCatch #15 {all -> 0x023d, blocks: (B:169:0x0212, B:170:0x0214, B:172:0x021a), top: B:240:0x0212 }] */
    /* JADX WARN: Code duplicated, block: B:215:0x026c  */
    /* JADX WARN: Code duplicated, block: B:217:0x0271 A[ADDED_TO_REGION] */
    /* JADX WARN: Code duplicated, block: B:219:0x0275  */
    /* JADX WARN: Code duplicated, block: B:224:0x027f  */
    /* JADX WARN: Code duplicated, block: B:239:0x0152 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:264:0x0204 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:269:0x01b1 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:270:0x014a A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:271:0x021f A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:86:0x0134  */
    /* JADX WARN: Code duplicated, block: B:92:0x0142  */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r11v4 */
    /* JADX WARN: Type inference failed for: r11v5, types: [boolean] */
    /* JADX WARN: Type inference failed for: r11v6 */
    /* JADX WARN: Type inference failed for: r4v12 */
    /* JADX WARN: Type inference failed for: r4v13 */
    /* JADX WARN: Type inference failed for: r4v14 */
    /* JADX WARN: Type inference failed for: r4v15 */
    /* JADX WARN: Type inference failed for: r4v16 */
    /* JADX WARN: Type inference failed for: r4v18 */
    /* JADX WARN: Type inference failed for: r4v19 */
    /* JADX WARN: Type inference failed for: r4v23 */
    /* JADX WARN: Type inference failed for: r4v24 */
    /* JADX WARN: Type inference failed for: r4v25 */
    /* JADX WARN: Type inference failed for: r4v26 */
    /* JADX WARN: Type inference failed for: r4v27 */
    /* JADX WARN: Type inference failed for: r4v28 */
    /* JADX WARN: Type inference failed for: r4v29 */
    /* JADX WARN: Type inference failed for: r4v3 */
    /* JADX WARN: Type inference failed for: r4v30 */
    /* JADX WARN: Type inference failed for: r4v31 */
    /* JADX WARN: Type inference failed for: r4v4 */
    /* JADX WARN: Type inference failed for: r4v5 */
    /* JADX WARN: Type inference failed for: r4v6 */
    /* JADX WARN: Type inference failed for: r4v7 */
    /* JADX WARN: Type inference failed for: r4v8 */
    public static void s(Context context, Executor executor, f fVar, boolean z2) {
        FileInputStream fileInputStreamA;
        IOException iOException;
        int i2;
        c[] cVarArrL;
        c[] cVarArr;
        f fVar2;
        c[] cVarArr2;
        ?? r4;
        byte[] bArr;
        ?? r5;
        boolean z3;
        ByteArrayInputStream byteArrayInputStream;
        FileOutputStream fileOutputStream;
        Throwable th;
        byte[] bArr2;
        int i3;
        ?? r6;
        byte[] bArr3;
        ?? r7;
        ByteArrayOutputStream byteArrayOutputStream;
        int i4;
        b bVar;
        FileInputStream fileInputStreamA2;
        ?? r11;
        boolean z4;
        Context applicationContext = context.getApplicationContext();
        String packageName = applicationContext.getPackageName();
        ApplicationInfo applicationInfo = applicationContext.getApplicationInfo();
        AssetManager assets = applicationContext.getAssets();
        String name = new File(applicationInfo.sourceDir).getName();
        try {
            PackageInfo packageInfo = context.getPackageManager().getPackageInfo(packageName, 0);
            File filesDir = context.getFilesDir();
            if (!z2) {
                File file = new File(filesDir, "profileinstaller_profileWrittenFor_lastUpdateTime.dat");
                if (file.exists()) {
                    try {
                        DataInputStream dataInputStream = new DataInputStream(new FileInputStream(file));
                        try {
                            long j2 = dataInputStream.readLong();
                            dataInputStream.close();
                            z4 = j2 == packageInfo.lastUpdateTime;
                            if (z4) {
                                fVar.b(2, null);
                            }
                        } catch (Throwable th2) {
                            try {
                                dataInputStream.close();
                                throw th2;
                            } catch (Throwable th3) {
                                th2.addSuppressed(th3);
                                throw th2;
                            }
                        }
                    } catch (IOException unused) {
                        z4 = false;
                    }
                } else {
                    z4 = false;
                }
                if (z4) {
                    context.getPackageName();
                    n.c(context, false);
                    return;
                }
            }
            context.getPackageName();
            int i5 = Build.VERSION.SDK_INT;
            File file2 = new File(new File("/data/misc/profiles/cur/0", packageName), "primary.prof");
            b bVar2 = new b(assets, executor, fVar, name, file2);
            byte[] bArr4 = bVar2.f693c;
            if (bArr4 != null) {
                if (file2.canWrite()) {
                    bVar2.f696f = true;
                    byte[] bArr5 = f710b;
                    try {
                        fileInputStreamA = bVar2.a(assets, "dexopt/baseline.prof");
                    } catch (FileNotFoundException e2) {
                        fVar.b(6, e2);
                        fileInputStreamA = null;
                    } catch (IOException e3) {
                        fVar.b(7, e3);
                        fileInputStreamA = null;
                    }
                    try {
                        if (fileInputStreamA != null) {
                            try {
                                if (!Arrays.equals(bArr5, f(fileInputStreamA, 4))) {
                                    throw new IllegalStateException("Invalid magic");
                                }
                                cVarArrL = l(fileInputStreamA, f(fileInputStreamA, 4), bVar2.f695e);
                                try {
                                    fileInputStreamA.close();
                                } catch (IOException e4) {
                                    fVar.b(7, e4);
                                }
                                bVar2.f697g = cVarArrL;
                            } catch (IOException e5) {
                                i2 = 7;
                                fVar.b(7, e5);
                                try {
                                    fileInputStreamA.close();
                                } catch (IOException e6) {
                                    iOException = e6;
                                    fVar.b(i2, iOException);
                                    cVarArrL = null;
                                    bVar2.f697g = cVarArrL;
                                    cVarArr = bVar2.f697g;
                                    if (cVarArr != null) {
                                        if (i4 == 24) {
                                            try {
                                                fileInputStreamA2 = bVar2.a(assets, "dexopt/baseline.profm");
                                                if (fileInputStreamA2 == null) {
                                                    try {
                                                        if (Arrays.equals(f711c, f(fileInputStreamA2, 4))) {
                                                            throw new IllegalStateException("Invalid magic");
                                                        }
                                                        bVar2.f697g = i(fileInputStreamA2, f(fileInputStreamA2, 4), bArr4, cVarArr);
                                                        fileInputStreamA2.close();
                                                        bVar = bVar2;
                                                    } catch (Throwable th4) {
                                                        try {
                                                            fileInputStreamA2.close();
                                                            throw th4;
                                                        } catch (Throwable th5) {
                                                            th4.addSuppressed(th5);
                                                            throw th4;
                                                        }
                                                    }
                                                } else {
                                                    if (fileInputStreamA2 != null) {
                                                        fileInputStreamA2.close();
                                                    }
                                                    bVar = null;
                                                }
                                            } catch (FileNotFoundException e7) {
                                                fVar.b(9, e7);
                                            } catch (IOException e8) {
                                                fVar.b(7, e8);
                                            } catch (IllegalStateException e9) {
                                                bVar2.f697g = null;
                                                fVar.b(8, e9);
                                            }
                                            if (bVar != null) {
                                                bVar2 = bVar;
                                            }
                                        } else {
                                            fileInputStreamA2 = bVar2.a(assets, "dexopt/baseline.profm");
                                            if (fileInputStreamA2 == null) {
                                                if (fileInputStreamA2 != null) {
                                                    fileInputStreamA2.close();
                                                }
                                                bVar = null;
                                            } else {
                                                if (Arrays.equals(f711c, f(fileInputStreamA2, 4))) {
                                                    throw new IllegalStateException("Invalid magic");
                                                }
                                                bVar2.f697g = i(fileInputStreamA2, f(fileInputStreamA2, 4), bArr4, cVarArr);
                                                fileInputStreamA2.close();
                                                bVar = bVar2;
                                            }
                                            if (bVar != null) {
                                                bVar2 = bVar;
                                            }
                                        }
                                    }
                                    fVar2 = bVar2.f692b;
                                    cVarArr2 = bVar2.f697g;
                                    r4 = bArr5;
                                    if (cVarArr2 != null) {
                                        if (bVar2.f696f) {
                                            r4 = bArr5;
                                            throw new IllegalStateException("This device doesn't support aot. Did you call deviceSupportsAotProfile()?");
                                        }
                                        try {
                                            r4 = bArr5;
                                            byteArrayOutputStream = new ByteArrayOutputStream();
                                            try {
                                                byteArrayOutputStream.write(bArr5);
                                                byteArrayOutputStream.write(bArr3);
                                                if (o(byteArrayOutputStream, bArr3, cVarArr2)) {
                                                    bVar2.f698h = byteArrayOutputStream.toByteArray();
                                                    byteArrayOutputStream.close();
                                                    r7 = bArr5;
                                                    bVar2.f697g = null;
                                                    r4 = r7;
                                                } else {
                                                    fVar2.b(5, null);
                                                    bVar2.f697g = null;
                                                    byteArrayOutputStream.close();
                                                    r4 = bArr5;
                                                }
                                            } catch (Throwable th6) {
                                                try {
                                                    byteArrayOutputStream.close();
                                                    throw th6;
                                                } catch (Throwable th7) {
                                                    th6.addSuppressed(th7);
                                                    throw th6;
                                                }
                                            }
                                        } catch (IOException e10) {
                                            r7 = 7;
                                            fVar2.b(7, e10);
                                        } catch (IllegalStateException e11) {
                                            fVar2.b(8, e11);
                                            r7 = bArr5;
                                        }
                                    }
                                    r4 = bArr5;
                                    bArr = bVar2.f698h;
                                    if (bArr != null) {
                                        z3 = false;
                                        r6 = 1;
                                    } else {
                                        try {
                                            if (bVar2.f696f) {
                                                throw new IllegalStateException("This device doesn't support aot. Did you call deviceSupportsAotProfile()?");
                                            }
                                            try {
                                                try {
                                                    byteArrayInputStream = new ByteArrayInputStream(bArr);
                                                    try {
                                                        fileOutputStream = new FileOutputStream(bVar2.f694d);
                                                        try {
                                                            try {
                                                                bArr2 = new byte[512];
                                                                while (true) {
                                                                    i3 = byteArrayInputStream.read(bArr2);
                                                                    if (i3 > 0) {
                                                                        fileOutputStream.write(bArr2, 0, i3);
                                                                    } else {
                                                                        r6 = 1;
                                                                        try {
                                                                            bVar2.b(1, null);
                                                                            fileOutputStream.close();
                                                                            byteArrayInputStream.close();
                                                                            bVar2.f698h = null;
                                                                            bVar2.f697g = null;
                                                                            z3 = true;
                                                                        } catch (Throwable th8) {
                                                                            th = th8;
                                                                        }
                                                                    }
                                                                    th = th;
                                                                    try {
                                                                        fileOutputStream.close();
                                                                        throw th;
                                                                    } catch (Throwable th9) {
                                                                        th.addSuppressed(th9);
                                                                        throw th;
                                                                    }
                                                                }
                                                            } catch (Throwable th10) {
                                                                th = th10;
                                                                Throwable th11 = th;
                                                                try {
                                                                    byteArrayInputStream.close();
                                                                    throw th11;
                                                                } catch (Throwable th12) {
                                                                    th11.addSuppressed(th12);
                                                                    throw th11;
                                                                }
                                                            }
                                                        } catch (Throwable th13) {
                                                            th = th13;
                                                        }
                                                    } catch (Throwable th14) {
                                                        th = th14;
                                                    }
                                                } catch (FileNotFoundException e12) {
                                                    e = e12;
                                                    bVar2.b(6, e);
                                                    r5 = r4;
                                                    bVar2.f698h = null;
                                                    bVar2.f697g = null;
                                                    z3 = false;
                                                    r6 = r5;
                                                } catch (IOException e13) {
                                                    e = e13;
                                                    bVar2.b(7, e);
                                                    r5 = r4;
                                                    bVar2.f698h = null;
                                                    bVar2.f697g = null;
                                                    z3 = false;
                                                    r6 = r5;
                                                }
                                            } catch (FileNotFoundException e14) {
                                                e = e14;
                                                r4 = 1;
                                                bVar2.b(6, e);
                                                r5 = r4;
                                                bVar2.f698h = null;
                                                bVar2.f697g = null;
                                                z3 = false;
                                                r6 = r5;
                                            } catch (IOException e15) {
                                                e = e15;
                                                r4 = 1;
                                                bVar2.b(7, e);
                                                r5 = r4;
                                                bVar2.f698h = null;
                                                bVar2.f697g = null;
                                                z3 = false;
                                                r6 = r5;
                                            }
                                        } catch (Throwable th15) {
                                            bVar2.f698h = null;
                                            bVar2.f697g = null;
                                            throw th15;
                                        }
                                    }
                                    if (z3) {
                                        e(packageInfo, filesDir);
                                    }
                                    if (z3) {
                                        r11 = 0;
                                    } else {
                                        r11 = 0;
                                    }
                                    n.c(context, r11);
                                }
                                cVarArrL = null;
                            } catch (IllegalStateException e16) {
                                try {
                                    fVar.b(8, e16);
                                    try {
                                        fileInputStreamA.close();
                                    } catch (IOException e17) {
                                        iOException = e17;
                                        i2 = 7;
                                        fVar.b(i2, iOException);
                                        cVarArrL = null;
                                        bVar2.f697g = cVarArrL;
                                        cVarArr = bVar2.f697g;
                                        if (cVarArr != null) {
                                            if (i4 == 24) {
                                                fileInputStreamA2 = bVar2.a(assets, "dexopt/baseline.profm");
                                                if (fileInputStreamA2 == null) {
                                                    if (fileInputStreamA2 != null) {
                                                        fileInputStreamA2.close();
                                                    }
                                                    bVar = null;
                                                } else {
                                                    if (Arrays.equals(f711c, f(fileInputStreamA2, 4))) {
                                                        throw new IllegalStateException("Invalid magic");
                                                    }
                                                    bVar2.f697g = i(fileInputStreamA2, f(fileInputStreamA2, 4), bArr4, cVarArr);
                                                    fileInputStreamA2.close();
                                                    bVar = bVar2;
                                                }
                                                if (bVar != null) {
                                                    bVar2 = bVar;
                                                }
                                            } else {
                                                fileInputStreamA2 = bVar2.a(assets, "dexopt/baseline.profm");
                                                if (fileInputStreamA2 == null) {
                                                    if (fileInputStreamA2 != null) {
                                                        fileInputStreamA2.close();
                                                    }
                                                    bVar = null;
                                                } else {
                                                    if (Arrays.equals(f711c, f(fileInputStreamA2, 4))) {
                                                        throw new IllegalStateException("Invalid magic");
                                                    }
                                                    bVar2.f697g = i(fileInputStreamA2, f(fileInputStreamA2, 4), bArr4, cVarArr);
                                                    fileInputStreamA2.close();
                                                    bVar = bVar2;
                                                }
                                                if (bVar != null) {
                                                    bVar2 = bVar;
                                                }
                                            }
                                        }
                                        fVar2 = bVar2.f692b;
                                        cVarArr2 = bVar2.f697g;
                                        r4 = bArr5;
                                        if (cVarArr2 != null) {
                                            if (bVar2.f696f) {
                                                r4 = bArr5;
                                                throw new IllegalStateException("This device doesn't support aot. Did you call deviceSupportsAotProfile()?");
                                            }
                                            r4 = bArr5;
                                            byteArrayOutputStream = new ByteArrayOutputStream();
                                            byteArrayOutputStream.write(bArr5);
                                            byteArrayOutputStream.write(bArr3);
                                            if (o(byteArrayOutputStream, bArr3, cVarArr2)) {
                                                fVar2.b(5, null);
                                                bVar2.f697g = null;
                                                byteArrayOutputStream.close();
                                                r4 = bArr5;
                                            } else {
                                                bVar2.f698h = byteArrayOutputStream.toByteArray();
                                                byteArrayOutputStream.close();
                                                r7 = bArr5;
                                                bVar2.f697g = null;
                                                r4 = r7;
                                            }
                                        }
                                        r4 = bArr5;
                                        bArr = bVar2.f698h;
                                        if (bArr != null) {
                                            if (bVar2.f696f) {
                                                throw new IllegalStateException("This device doesn't support aot. Did you call deviceSupportsAotProfile()?");
                                            }
                                            byteArrayInputStream = new ByteArrayInputStream(bArr);
                                            fileOutputStream = new FileOutputStream(bVar2.f694d);
                                            bArr2 = new byte[512];
                                            while (true) {
                                                i3 = byteArrayInputStream.read(bArr2);
                                                if (i3 > 0) {
                                                    fileOutputStream.write(bArr2, 0, i3);
                                                } else {
                                                    r6 = 1;
                                                    bVar2.b(1, null);
                                                    fileOutputStream.close();
                                                    byteArrayInputStream.close();
                                                    bVar2.f698h = null;
                                                    bVar2.f697g = null;
                                                    z3 = true;
                                                }
                                                th = th;
                                                fileOutputStream.close();
                                                throw th;
                                            }
                                        }
                                        z3 = false;
                                        r6 = 1;
                                        if (z3) {
                                            e(packageInfo, filesDir);
                                        }
                                        if (z3) {
                                            r11 = 0;
                                        } else {
                                            r11 = 0;
                                        }
                                        n.c(context, r11);
                                    }
                                    cVarArrL = null;
                                } catch (Throwable th16) {
                                    th = th16;
                                    Throwable th17 = th;
                                    try {
                                        fileInputStreamA.close();
                                        throw th17;
                                    } catch (IOException e18) {
                                        fVar.b(7, e18);
                                        throw th17;
                                    }
                                }
                            }
                        }
                        cVarArr = bVar2.f697g;
                        if (cVarArr != null && (i4 = Build.VERSION.SDK_INT) >= 24 && i4 <= 33) {
                            if (i4 == 24 && i4 != 25) {
                                switch (i4) {
                                    case 31:
                                    case 32:
                                    case 33:
                                        fileInputStreamA2 = bVar2.a(assets, "dexopt/baseline.profm");
                                        if (fileInputStreamA2 == null) {
                                            if (fileInputStreamA2 != null) {
                                                fileInputStreamA2.close();
                                            }
                                            bVar = null;
                                        } else {
                                            if (Arrays.equals(f711c, f(fileInputStreamA2, 4))) {
                                                throw new IllegalStateException("Invalid magic");
                                            }
                                            bVar2.f697g = i(fileInputStreamA2, f(fileInputStreamA2, 4), bArr4, cVarArr);
                                            fileInputStreamA2.close();
                                            bVar = bVar2;
                                        }
                                        if (bVar != null) {
                                            bVar2 = bVar;
                                            break;
                                        }
                                    default:
                                        fVar2 = bVar2.f692b;
                                        cVarArr2 = bVar2.f697g;
                                        r4 = bArr5;
                                        if (cVarArr2 != null && (bArr3 = bVar2.f693c) != null) {
                                            if (bVar2.f696f) {
                                                r4 = bArr5;
                                                throw new IllegalStateException("This device doesn't support aot. Did you call deviceSupportsAotProfile()?");
                                            }
                                            r4 = bArr5;
                                            byteArrayOutputStream = new ByteArrayOutputStream();
                                            byteArrayOutputStream.write(bArr5);
                                            byteArrayOutputStream.write(bArr3);
                                            if (o(byteArrayOutputStream, bArr3, cVarArr2)) {
                                                fVar2.b(5, null);
                                                bVar2.f697g = null;
                                                byteArrayOutputStream.close();
                                                r4 = bArr5;
                                            } else {
                                                bVar2.f698h = byteArrayOutputStream.toByteArray();
                                                byteArrayOutputStream.close();
                                                r7 = bArr5;
                                                bVar2.f697g = null;
                                                r4 = r7;
                                            }
                                        }
                                        r4 = bArr5;
                                        bArr = bVar2.f698h;
                                        if (bArr != null) {
                                            if (bVar2.f696f) {
                                                throw new IllegalStateException("This device doesn't support aot. Did you call deviceSupportsAotProfile()?");
                                            }
                                            byteArrayInputStream = new ByteArrayInputStream(bArr);
                                            fileOutputStream = new FileOutputStream(bVar2.f694d);
                                            bArr2 = new byte[512];
                                            while (true) {
                                                i3 = byteArrayInputStream.read(bArr2);
                                                if (i3 > 0) {
                                                    fileOutputStream.write(bArr2, 0, i3);
                                                } else {
                                                    r6 = 1;
                                                    bVar2.b(1, null);
                                                    fileOutputStream.close();
                                                    byteArrayInputStream.close();
                                                    bVar2.f698h = null;
                                                    bVar2.f697g = null;
                                                    z3 = true;
                                                }
                                                th = th;
                                                fileOutputStream.close();
                                                throw th;
                                            }
                                        }
                                        z3 = false;
                                        r6 = 1;
                                        if (z3) {
                                            e(packageInfo, filesDir);
                                        }
                                        break;
                                }
                            } else {
                                fileInputStreamA2 = bVar2.a(assets, "dexopt/baseline.profm");
                                if (fileInputStreamA2 == null) {
                                    if (fileInputStreamA2 != null) {
                                        fileInputStreamA2.close();
                                    }
                                    bVar = null;
                                } else {
                                    if (Arrays.equals(f711c, f(fileInputStreamA2, 4))) {
                                        throw new IllegalStateException("Invalid magic");
                                    }
                                    bVar2.f697g = i(fileInputStreamA2, f(fileInputStreamA2, 4), bArr4, cVarArr);
                                    fileInputStreamA2.close();
                                    bVar = bVar2;
                                }
                                if (bVar != null) {
                                    bVar2 = bVar;
                                }
                            }
                        }
                        fVar2 = bVar2.f692b;
                        cVarArr2 = bVar2.f697g;
                        r4 = bArr5;
                        if (cVarArr2 != null) {
                            if (bVar2.f696f) {
                                r4 = bArr5;
                                throw new IllegalStateException("This device doesn't support aot. Did you call deviceSupportsAotProfile()?");
                            }
                            r4 = bArr5;
                            byteArrayOutputStream = new ByteArrayOutputStream();
                            byteArrayOutputStream.write(bArr5);
                            byteArrayOutputStream.write(bArr3);
                            if (o(byteArrayOutputStream, bArr3, cVarArr2)) {
                                fVar2.b(5, null);
                                bVar2.f697g = null;
                                byteArrayOutputStream.close();
                                r4 = bArr5;
                            } else {
                                bVar2.f698h = byteArrayOutputStream.toByteArray();
                                byteArrayOutputStream.close();
                                r7 = bArr5;
                                bVar2.f697g = null;
                                r4 = r7;
                            }
                        }
                        r4 = bArr5;
                        bArr = bVar2.f698h;
                        if (bArr != null) {
                            if (bVar2.f696f) {
                                throw new IllegalStateException("This device doesn't support aot. Did you call deviceSupportsAotProfile()?");
                            }
                            byteArrayInputStream = new ByteArrayInputStream(bArr);
                            fileOutputStream = new FileOutputStream(bVar2.f694d);
                            bArr2 = new byte[512];
                            while (true) {
                                i3 = byteArrayInputStream.read(bArr2);
                                if (i3 > 0) {
                                    fileOutputStream.write(bArr2, 0, i3);
                                } else {
                                    r6 = 1;
                                    bVar2.b(1, null);
                                    fileOutputStream.close();
                                    byteArrayInputStream.close();
                                    bVar2.f698h = null;
                                    bVar2.f697g = null;
                                    z3 = true;
                                }
                                th = th;
                                fileOutputStream.close();
                                throw th;
                            }
                        }
                        z3 = false;
                        r6 = 1;
                        if (z3) {
                            e(packageInfo, filesDir);
                        }
                    } catch (Throwable th18) {
                        th = th18;
                    }
                } else {
                    bVar2.b(4, null);
                }
                if (z3 || !z2) {
                    r11 = 0;
                } else {
                    r11 = r6;
                }
                n.c(context, r11);
            }
            bVar2.b(3, Integer.valueOf(i5));
            r6 = 1;
            z3 = false;
            if (z3) {
                r11 = 0;
            } else {
                r11 = 0;
            }
            n.c(context, r11);
        } catch (PackageManager.NameNotFoundException e19) {
            fVar.b(7, e19);
            n.c(context, false);
        }
    }

    public static void t(ByteArrayOutputStream byteArrayOutputStream, long j2, int i2) throws IOException {
        byte[] bArr = new byte[i2];
        for (int i3 = 0; i3 < i2; i3++) {
            bArr[i3] = (byte) ((j2 >> (i3 * 8)) & 255);
        }
        byteArrayOutputStream.write(bArr);
    }

    public static void u(ByteArrayOutputStream byteArrayOutputStream, int i2) throws IOException {
        t(byteArrayOutputStream, i2, 2);
    }
}
