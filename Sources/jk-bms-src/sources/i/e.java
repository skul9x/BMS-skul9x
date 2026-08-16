package i;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import androidx.core.content.UnusedAppRestrictionsBackportService;

/* JADX INFO: loaded from: classes.dex */
public final class e extends Binder implements h.c {

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public final /* synthetic */ UnusedAppRestrictionsBackportService f461c;

    public e(UnusedAppRestrictionsBackportService unusedAppRestrictionsBackportService) {
        this.f461c = unusedAppRestrictionsBackportService;
        attachInterface(this, h.c.f458b);
    }

    @Override // android.os.Binder
    public final boolean onTransact(int i2, Parcel parcel, Parcel parcel2, int i3) {
        h.b bVar;
        String str = h.c.f458b;
        if (i2 >= 1 && i2 <= 16777215) {
            parcel.enforceInterface(str);
        }
        if (i2 == 1598968902) {
            parcel2.writeString(str);
            return true;
        }
        if (i2 != 1) {
            return super.onTransact(i2, parcel, parcel2, i3);
        }
        IBinder strongBinder = parcel.readStrongBinder();
        if (strongBinder == null) {
            bVar = null;
        } else {
            IInterface iInterfaceQueryLocalInterface = strongBinder.queryLocalInterface(h.b.f457a);
            if (iInterfaceQueryLocalInterface == null || !(iInterfaceQueryLocalInterface instanceof h.b)) {
                h.a aVar = new h.a();
                aVar.f456c = strongBinder;
                bVar = aVar;
            } else {
                bVar = (h.b) iInterfaceQueryLocalInterface;
            }
        }
        if (bVar != null) {
            this.f461c.a();
        }
        return true;
    }

    @Override // android.os.IInterface
    public final IBinder asBinder() {
        return this;
    }
}
