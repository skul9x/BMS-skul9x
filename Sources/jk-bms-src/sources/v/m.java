package v;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Objects;

/* JADX INFO: loaded from: classes.dex */
public final class m {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final int f722a;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final int f723b;

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public final long f724c;

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public final long f725d;

    public m(int i2, int i3, long j2, long j3) {
        this.f722a = i2;
        this.f723b = i3;
        this.f724c = j2;
        this.f725d = j3;
    }

    public static m a(File file) throws IOException {
        DataInputStream dataInputStream = new DataInputStream(new FileInputStream(file));
        try {
            m mVar = new m(dataInputStream.readInt(), dataInputStream.readInt(), dataInputStream.readLong(), dataInputStream.readLong());
            dataInputStream.close();
            return mVar;
        } catch (Throwable th) {
            try {
                dataInputStream.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    public final void b(File file) throws IOException {
        file.delete();
        DataOutputStream dataOutputStream = new DataOutputStream(new FileOutputStream(file));
        try {
            dataOutputStream.writeInt(this.f722a);
            dataOutputStream.writeInt(this.f723b);
            dataOutputStream.writeLong(this.f724c);
            dataOutputStream.writeLong(this.f725d);
            dataOutputStream.close();
        } catch (Throwable th) {
            try {
                dataOutputStream.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }

    public final boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || !(obj instanceof m)) {
            return false;
        }
        m mVar = (m) obj;
        return this.f723b == mVar.f723b && this.f724c == mVar.f724c && this.f722a == mVar.f722a && this.f725d == mVar.f725d;
    }

    public final int hashCode() {
        return Objects.hash(Integer.valueOf(this.f723b), Long.valueOf(this.f724c), Integer.valueOf(this.f722a), Long.valueOf(this.f725d));
    }
}
