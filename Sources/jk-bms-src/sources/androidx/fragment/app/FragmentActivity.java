package androidx.fragment.app;

import android.content.Context;
import android.content.Intent;
import android.content.IntentSender;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Bundle;
import android.os.Parcelable;
import android.util.AttributeSet;
import android.util.SparseArray;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import androidx.core.app.ComponentActivity;
import java.io.Closeable;
import java.io.FileDescriptor;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class FragmentActivity extends ComponentActivity implements g.d {

    /* JADX INFO: renamed from: d, reason: collision with root package name */
    public androidx.core.widget.f f160d;

    /* JADX INFO: renamed from: e, reason: collision with root package name */
    public boolean f161e;

    /* JADX INFO: renamed from: f, reason: collision with root package name */
    public boolean f162f;

    /* JADX INFO: renamed from: h, reason: collision with root package name */
    public int f164h;

    /* JADX INFO: renamed from: i, reason: collision with root package name */
    public d.h f165i;

    /* JADX INFO: renamed from: b, reason: collision with root package name */
    public final h f158b = new h(this);

    /* JADX INFO: renamed from: c, reason: collision with root package name */
    public final androidx.core.widget.f f159c = new androidx.core.widget.f(new i(this));

    /* JADX INFO: renamed from: g, reason: collision with root package name */
    public boolean f163g = true;

    public static void b(int i2) {
        if ((i2 & (-65536)) != 0) {
            throw new IllegalArgumentException("Can only use lower 16 bits for requestCode");
        }
    }

    @Override // androidx.core.app.ComponentActivity, androidx.lifecycle.f
    public final androidx.lifecycle.g a() {
        return this.f44a;
    }

    @Override // android.app.Activity
    public final void dump(String str, FileDescriptor fileDescriptor, PrintWriter printWriter, String[] strArr) {
        super.dump(str, fileDescriptor, printWriter, strArr);
        printWriter.print(str);
        printWriter.print("Local FragmentActivity ");
        printWriter.print(Integer.toHexString(System.identityHashCode(this)));
        printWriter.println(" State:");
        String str2 = str + "  ";
        printWriter.print(str2);
        printWriter.print("mCreated=");
        printWriter.print(this.f161e);
        printWriter.print(" mResumed=");
        printWriter.print(this.f162f);
        printWriter.print(" mStopped=");
        printWriter.print(this.f163g);
        if (getApplication() != null) {
            if (getApplication() == null) {
                throw new IllegalStateException("Your activity is not yet attached to the Application instance. You can't request ViewModel before onCreate call.");
            }
            if (this.f160d == null) {
                j jVar = (j) getLastNonConfigurationInstance();
                if (jVar != null) {
                    this.f160d = jVar.f214a;
                }
                if (this.f160d == null) {
                    this.f160d = new androidx.core.widget.f();
                }
            }
            d.h hVar = ((u.b) new A.h(this, this.f160d).f10c).f687c;
            if (hVar.b() > 0) {
                printWriter.print(str2);
                printWriter.println("Loaders:");
                if (hVar.b() > 0) {
                    if (hVar.c(0) != null) {
                        throw new ClassCastException();
                    }
                    printWriter.print(str2);
                    printWriter.print("  #");
                    if (hVar.f403a) {
                        hVar.a();
                    }
                    printWriter.print(hVar.f404b[0]);
                    printWriter.print(": ");
                    throw null;
                }
            }
        }
        ((l) ((i) this.f159c.f110a).f213d).d(str, printWriter);
    }

    @Override // android.app.Activity
    public final void onActivityResult(int i2, int i3, Intent intent) {
        Object obj;
        androidx.core.widget.f fVar = this.f159c;
        fVar.d();
        int i4 = i2 >> 16;
        if (i4 == 0) {
            super.onActivityResult(i2, i3, intent);
            return;
        }
        int i5 = i4 - 1;
        d.h hVar = this.f165i;
        int iA = d.b.a(hVar.f404b, hVar.f406d, i5);
        Object obj2 = d.h.f402e;
        if (iA < 0 || (obj = hVar.f405c[iA]) == obj2) {
            obj = null;
        }
        String str = (String) obj;
        d.h hVar2 = this.f165i;
        int iA2 = d.b.a(hVar2.f404b, hVar2.f406d, i5);
        if (iA2 >= 0) {
            Object[] objArr = hVar2.f405c;
            if (objArr[iA2] != obj2) {
                objArr[iA2] = obj2;
                hVar2.f403a = true;
            }
        }
        if (str == null) {
            return;
        }
        fVar.c(str);
    }

    @Override // android.app.Activity
    public final void onBackPressed() {
        int size;
        l lVar = (l) ((i) this.f159c.f110a).f213d;
        boolean z2 = lVar.f226k;
        boolean z3 = false;
        boolean z4 = z2 || lVar.f227l;
        if (!z4 || Build.VERSION.SDK_INT > 25) {
            if (!z4) {
                if (z2 || lVar.f227l) {
                    throw new IllegalStateException("Can not perform this action after onSaveInstanceState");
                }
                lVar.f();
                lVar.e();
                ArrayList arrayList = lVar.f229n;
                ArrayList arrayList2 = lVar.f230o;
                ArrayList arrayList3 = lVar.f220e;
                if (arrayList3 != null && (size = arrayList3.size() - 1) >= 0) {
                    arrayList.add(lVar.f220e.remove(size));
                    arrayList2.add(Boolean.TRUE);
                    z3 = true;
                }
                if (z3) {
                    lVar.f217b = true;
                    try {
                        lVar.j(lVar.f229n, lVar.f230o);
                        lVar.b();
                    } catch (Throwable th) {
                        lVar.b();
                        throw th;
                    }
                }
                lVar.a();
                if (z3) {
                    return;
                }
            }
            super.onBackPressed();
        }
    }

    @Override // android.app.Activity, android.content.ComponentCallbacks
    public final void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        androidx.core.widget.f fVar = this.f159c;
        fVar.d();
        i iVar = (i) fVar.f110a;
        int i2 = 0;
        while (true) {
            ArrayList arrayList = ((l) iVar.f213d).f218c;
            if (i2 >= arrayList.size()) {
                return;
            }
            if (arrayList.get(i2) != null) {
                throw new ClassCastException();
            }
            i2++;
        }
    }

    /* JADX WARN: Code duplicated, block: B:113:0x024b  */
    /* JADX WARN: Code duplicated, block: B:120:0x0267  */
    /* JADX WARN: Code duplicated, block: B:123:0x0270  */
    /* JADX WARN: Code duplicated, block: B:126:0x0278 A[LOOP:5: B:121:0x026c->B:126:0x0278, LOOP_END] */
    /* JADX WARN: Code duplicated, block: B:130:0x0296  */
    /* JADX WARN: Code duplicated, block: B:164:0x0276 A[SYNTHETIC] */
    @Override // androidx.core.app.ComponentActivity, android.app.Activity
    public final void onCreate(Bundle bundle) {
        boolean z2;
        int i2;
        int i3;
        int i4;
        int i5;
        int i6;
        androidx.core.widget.f fVar;
        androidx.core.widget.f fVar2 = this.f159c;
        i iVar = (i) fVar2.f110a;
        l lVar = (l) iVar.f213d;
        if (lVar.f224i != null) {
            throw new IllegalStateException("Already attached");
        }
        lVar.f224i = iVar;
        lVar.f225j = iVar;
        super.onCreate(bundle);
        j jVar = (j) getLastNonConfigurationInstance();
        if (jVar != null && (fVar = jVar.f214a) != null && this.f160d == null) {
            this.f160d = fVar;
        }
        int i7 = 0;
        if (bundle != null) {
            Parcelable parcelable = bundle.getParcelable("android:support:fragments");
            l lVar2 = (l) ((i) fVar2.f110a).f213d;
            lVar2.getClass();
            if (parcelable != null) {
                FragmentManagerState fragmentManagerState = (FragmentManagerState) parcelable;
                if (fragmentManagerState.f166a != null) {
                    lVar2.f219d = new SparseArray(fragmentManagerState.f166a.length);
                    int i8 = 0;
                    while (true) {
                        FragmentState[] fragmentStateArr = fragmentManagerState.f166a;
                        if (i8 >= fragmentStateArr.length) {
                            lVar2.f218c.clear();
                            int[] iArr = fragmentManagerState.f167b;
                            if (iArr != null && iArr.length > 0) {
                                if (lVar2.f219d.get(iArr[0]) != null) {
                                    throw new ClassCastException();
                                }
                                IllegalStateException illegalStateException = new IllegalStateException("No instantiated fragment for index #" + fragmentManagerState.f167b[0]);
                                illegalStateException.getMessage();
                                PrintWriter printWriter = new PrintWriter(new l.a());
                                i iVar2 = lVar2.f224i;
                                try {
                                    if (iVar2 != null) {
                                        ((FragmentActivity) iVar2.f211b).dump("  ", null, printWriter, new String[0]);
                                    } else {
                                        lVar2.d("  ", printWriter);
                                    }
                                    throw illegalStateException;
                                } catch (Exception unused) {
                                    throw illegalStateException;
                                }
                            }
                            if (fragmentManagerState.f168c != null) {
                                lVar2.f220e = new ArrayList(fragmentManagerState.f168c.length);
                                int i9 = 0;
                                while (true) {
                                    BackStackState[] backStackStateArr = fragmentManagerState.f168c;
                                    if (i9 >= backStackStateArr.length) {
                                        break;
                                    }
                                    BackStackState backStackState = backStackStateArr[i9];
                                    backStackState.getClass();
                                    b bVar = new b(lVar2);
                                    int i10 = i7;
                                    while (true) {
                                        int[] iArr2 = backStackState.f145a;
                                        if (i10 < iArr2.length) {
                                            a aVar = new a();
                                            aVar.f186a = iArr2[i10];
                                            int i11 = i10 + 2;
                                            int i12 = iArr2[i10 + 1];
                                            if (i12 >= 0 && lVar2.f219d.get(i12) != null) {
                                                throw new ClassCastException();
                                            }
                                            int i13 = iArr2[i11];
                                            aVar.f187b = i13;
                                            int i14 = iArr2[i10 + 3];
                                            aVar.f188c = i14;
                                            int i15 = i10 + 5;
                                            int i16 = iArr2[i10 + 4];
                                            aVar.f189d = i16;
                                            i10 += 6;
                                            int i17 = iArr2[i15];
                                            aVar.f190e = i17;
                                            bVar.f193c = i13;
                                            bVar.f194d = i14;
                                            bVar.f195e = i16;
                                            bVar.f196f = i17;
                                            bVar.f192b.add(aVar);
                                            aVar.f187b = bVar.f193c;
                                            aVar.f188c = bVar.f194d;
                                            aVar.f189d = bVar.f195e;
                                            aVar.f190e = bVar.f196f;
                                        }
                                    }
                                    bVar.f197g = backStackState.f146b;
                                    bVar.f198h = backStackState.f147c;
                                    bVar.f200j = backStackState.f148d;
                                    bVar.f201k = backStackState.f149e;
                                    bVar.f199i = true;
                                    bVar.f202l = backStackState.f150f;
                                    bVar.f203m = backStackState.f151g;
                                    bVar.f204n = backStackState.f152h;
                                    bVar.f205o = backStackState.f153i;
                                    bVar.f206p = backStackState.f156l;
                                    bVar.a();
                                    lVar2.f220e.add(bVar);
                                    int i18 = bVar.f201k;
                                    if (i18 >= 0) {
                                        synchronized (lVar2) {
                                            try {
                                                if (lVar2.f221f == null) {
                                                    lVar2.f221f = new ArrayList();
                                                }
                                                int size = lVar2.f221f.size();
                                                if (i18 < size) {
                                                    lVar2.f221f.set(i18, bVar);
                                                } else {
                                                    while (size < i18) {
                                                        lVar2.f221f.add(null);
                                                        if (lVar2.f222g == null) {
                                                            lVar2.f222g = new ArrayList();
                                                        }
                                                        lVar2.f222g.add(Integer.valueOf(size));
                                                        size++;
                                                    }
                                                    lVar2.f221f.add(bVar);
                                                }
                                            } catch (Throwable th) {
                                                throw th;
                                            }
                                        }
                                    }
                                    i9++;
                                    i7 = 0;
                                }
                            } else {
                                lVar2.f220e = null;
                            }
                            int i19 = fragmentManagerState.f169d;
                            if (i19 < 0 || lVar2.f219d.get(i19) == null) {
                                break;
                                break;
                            }
                            throw new ClassCastException();
                        }
                        FragmentState fragmentState = fragmentStateArr[i8];
                        if (fragmentState != null) {
                            i iVar3 = lVar2.f224i;
                            i iVar4 = lVar2.f225j;
                            FragmentActivity fragmentActivity = (FragmentActivity) iVar3.f210a;
                            Bundle bundle2 = fragmentState.f179i;
                            if (bundle2 != null) {
                                bundle2.setClassLoader(fragmentActivity.getClassLoader());
                            }
                            String str = fragmentState.f171a;
                            if (iVar4 != null) {
                                g.b(fragmentActivity, str, bundle2);
                            } else {
                                g.b(fragmentActivity, str, bundle2);
                            }
                            fragmentState.f181k.getClass();
                            fragmentState.f181k.setClassLoader(fragmentActivity.getClassLoader());
                            throw null;
                        }
                        i8++;
                    }
                }
            }
            if (bundle.containsKey("android:support:next_request_index")) {
                this.f164h = bundle.getInt("android:support:next_request_index");
                int[] intArray = bundle.getIntArray("android:support:request_indicies");
                String[] stringArray = bundle.getStringArray("android:support:request_fragment_who");
                if (intArray != null && stringArray != null && intArray.length == stringArray.length) {
                    this.f165i = new d.h(intArray.length);
                    for (int i20 = 0; i20 < intArray.length; i20++) {
                        d.h hVar = this.f165i;
                        int i21 = intArray[i20];
                        String str2 = stringArray[i20];
                        int iA = d.b.a(hVar.f404b, hVar.f406d, i21);
                        if (iA >= 0) {
                            hVar.f405c[iA] = str2;
                        } else {
                            int i22 = ~iA;
                            int i23 = hVar.f406d;
                            if (i22 < i23) {
                                Object[] objArr = hVar.f405c;
                                if (objArr[i22] == d.h.f402e) {
                                    hVar.f404b[i22] = i21;
                                    objArr[i22] = str2;
                                } else {
                                    if (hVar.f403a && i23 >= hVar.f404b.length) {
                                        hVar.a();
                                        i22 = ~d.b.a(hVar.f404b, hVar.f406d, i21);
                                    }
                                    i2 = hVar.f406d;
                                    if (i2 >= hVar.f404b.length) {
                                        i4 = (i2 + 1) * 4;
                                        for (i5 = 4; i5 < 32; i5++) {
                                            i6 = (1 << i5) - 12;
                                            if (i4 <= i6) {
                                                i4 = i6;
                                                break;
                                            }
                                        }
                                        int i24 = i4 / 4;
                                        int[] iArr3 = new int[i24];
                                        Object[] objArr2 = new Object[i24];
                                        int[] iArr4 = hVar.f404b;
                                        System.arraycopy(iArr4, 0, iArr3, 0, iArr4.length);
                                        Object[] objArr3 = hVar.f405c;
                                        System.arraycopy(objArr3, 0, objArr2, 0, objArr3.length);
                                        hVar.f404b = iArr3;
                                        hVar.f405c = objArr2;
                                    }
                                    i3 = hVar.f406d - i22;
                                    if (i3 != 0) {
                                        int[] iArr5 = hVar.f404b;
                                        int i25 = i22 + 1;
                                        System.arraycopy(iArr5, i22, iArr5, i25, i3);
                                        Object[] objArr4 = hVar.f405c;
                                        System.arraycopy(objArr4, i22, objArr4, i25, hVar.f406d - i22);
                                    }
                                    hVar.f404b[i22] = i21;
                                    hVar.f405c[i22] = str2;
                                    hVar.f406d++;
                                }
                            } else {
                                if (hVar.f403a) {
                                    hVar.a();
                                    i22 = ~d.b.a(hVar.f404b, hVar.f406d, i21);
                                }
                                i2 = hVar.f406d;
                                if (i2 >= hVar.f404b.length) {
                                    i4 = (i2 + 1) * 4;
                                    while (i5 < 32) {
                                        i6 = (1 << i5) - 12;
                                        if (i4 <= i6) {
                                            i4 = i6;
                                            break;
                                        }
                                    }
                                    int i26 = i4 / 4;
                                    int[] iArr6 = new int[i26];
                                    Object[] objArr5 = new Object[i26];
                                    int[] iArr7 = hVar.f404b;
                                    System.arraycopy(iArr7, 0, iArr6, 0, iArr7.length);
                                    Object[] objArr6 = hVar.f405c;
                                    System.arraycopy(objArr6, 0, objArr5, 0, objArr6.length);
                                    hVar.f404b = iArr6;
                                    hVar.f405c = objArr5;
                                }
                                i3 = hVar.f406d - i22;
                                if (i3 != 0) {
                                    int[] iArr8 = hVar.f404b;
                                    int i27 = i22 + 1;
                                    System.arraycopy(iArr8, i22, iArr8, i27, i3);
                                    Object[] objArr7 = hVar.f405c;
                                    System.arraycopy(objArr7, i22, objArr7, i27, hVar.f406d - i22);
                                }
                                hVar.f404b[i22] = i21;
                                hVar.f405c[i22] = str2;
                                hVar.f406d++;
                            }
                        }
                    }
                }
            }
        }
        if (this.f165i == null) {
            this.f165i = new d.h();
            z2 = false;
            this.f164h = 0;
        } else {
            z2 = false;
        }
        l lVar3 = (l) ((i) fVar2.f110a).f213d;
        lVar3.f226k = z2;
        lVar3.f227l = z2;
        lVar3.c(1);
    }

    @Override // android.app.Activity, android.view.Window.Callback
    public final boolean onCreatePanelMenu(int i2, Menu menu) {
        if (i2 != 0) {
            return super.onCreatePanelMenu(i2, menu);
        }
        boolean zOnCreatePanelMenu = super.onCreatePanelMenu(i2, menu);
        getMenuInflater();
        l lVar = (l) ((i) this.f159c.f110a).f213d;
        if (lVar.f223h >= 1) {
            int i3 = 0;
            while (true) {
                ArrayList arrayList = lVar.f218c;
                if (i3 >= arrayList.size()) {
                    break;
                }
                if (arrayList.get(i3) != null) {
                    throw new ClassCastException();
                }
                i3++;
            }
        }
        return zOnCreatePanelMenu;
    }

    @Override // android.app.Activity, android.view.LayoutInflater.Factory2
    public final View onCreateView(View view, String str, Context context, AttributeSet attributeSet) {
        ((l) ((i) this.f159c.f110a).f213d).onCreateView(view, str, context, attributeSet);
        return super.onCreateView(view, str, context, attributeSet);
    }

    @Override // android.app.Activity
    public final void onDestroy() {
        super.onDestroy();
        if (this.f160d != null && !isChangingConfigurations()) {
            androidx.core.widget.f fVar = this.f160d;
            for (u.b bVar : ((LinkedHashMap) fVar.f110a).values()) {
                HashMap map = bVar.f685a;
                if (map != null) {
                    synchronized (map) {
                        try {
                            for (Object obj : bVar.f685a.values()) {
                                if (obj instanceof Closeable) {
                                    try {
                                        ((Closeable) obj).close();
                                    } catch (IOException e2) {
                                        throw new RuntimeException(e2);
                                    }
                                }
                            }
                        } catch (Throwable th) {
                            throw th;
                        }
                    }
                }
                LinkedHashSet linkedHashSet = bVar.f686b;
                if (linkedHashSet != null) {
                    synchronized (linkedHashSet) {
                        try {
                            for (Closeable closeable : bVar.f686b) {
                                if (closeable instanceof Closeable) {
                                    try {
                                        closeable.close();
                                    } catch (IOException e3) {
                                        throw new RuntimeException(e3);
                                    }
                                }
                            }
                        } catch (Throwable th2) {
                            throw th2;
                        }
                    }
                }
                bVar.a();
            }
            ((LinkedHashMap) fVar.f110a).clear();
        }
        l lVar = (l) ((i) this.f159c.f110a).f213d;
        lVar.f228m = true;
        lVar.f();
        lVar.c(0);
        lVar.f224i = null;
        lVar.f225j = null;
    }

    @Override // android.app.Activity, android.content.ComponentCallbacks
    public final void onLowMemory() {
        super.onLowMemory();
        i iVar = (i) this.f159c.f110a;
        int i2 = 0;
        while (true) {
            ArrayList arrayList = ((l) iVar.f213d).f218c;
            if (i2 >= arrayList.size()) {
                return;
            }
            if (arrayList.get(i2) != null) {
                throw new ClassCastException();
            }
            i2++;
        }
    }

    @Override // android.app.Activity, android.view.Window.Callback
    public final boolean onMenuItemSelected(int i2, MenuItem menuItem) {
        if (super.onMenuItemSelected(i2, menuItem)) {
            return true;
        }
        androidx.core.widget.f fVar = this.f159c;
        if (i2 == 0) {
            l lVar = (l) ((i) fVar.f110a).f213d;
            if (lVar.f223h >= 1) {
                int i3 = 0;
                while (true) {
                    ArrayList arrayList = lVar.f218c;
                    if (i3 >= arrayList.size()) {
                        break;
                    }
                    if (arrayList.get(i3) != null) {
                        throw new ClassCastException();
                    }
                    i3++;
                }
            }
            return false;
        }
        if (i2 != 6) {
            return false;
        }
        l lVar2 = (l) ((i) fVar.f110a).f213d;
        if (lVar2.f223h >= 1) {
            int i4 = 0;
            while (true) {
                ArrayList arrayList2 = lVar2.f218c;
                if (i4 < arrayList2.size()) {
                    if (arrayList2.get(i4) != null) {
                        throw new ClassCastException();
                    }
                    i4++;
                }
            }
        }
        return false;
    }

    @Override // android.app.Activity
    public final void onMultiWindowModeChanged(boolean z2) {
        ArrayList arrayList = ((l) ((i) this.f159c.f110a).f213d).f218c;
        for (int size = arrayList.size() - 1; size >= 0; size--) {
            if (arrayList.get(size) != null) {
                throw new ClassCastException();
            }
        }
    }

    @Override // android.app.Activity
    public final void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        this.f159c.d();
    }

    @Override // android.app.Activity, android.view.Window.Callback
    public final void onPanelClosed(int i2, Menu menu) {
        if (i2 == 0) {
            l lVar = (l) ((i) this.f159c.f110a).f213d;
            if (lVar.f223h >= 1) {
                int i3 = 0;
                while (true) {
                    ArrayList arrayList = lVar.f218c;
                    if (i3 >= arrayList.size()) {
                        break;
                    } else {
                        if (arrayList.get(i3) != null) {
                            throw new ClassCastException();
                        }
                        i3++;
                    }
                }
            }
        }
        super.onPanelClosed(i2, menu);
    }

    @Override // android.app.Activity
    public final void onPause() {
        super.onPause();
        this.f162f = false;
        h hVar = this.f158b;
        boolean zHasMessages = hVar.hasMessages(2);
        androidx.core.widget.f fVar = this.f159c;
        if (zHasMessages) {
            hVar.removeMessages(2);
            l lVar = (l) ((i) fVar.f110a).f213d;
            lVar.f226k = false;
            lVar.f227l = false;
            lVar.c(4);
        }
        ((l) ((i) fVar.f110a).f213d).c(3);
    }

    @Override // android.app.Activity
    public final void onPictureInPictureModeChanged(boolean z2) {
        ArrayList arrayList = ((l) ((i) this.f159c.f110a).f213d).f218c;
        for (int size = arrayList.size() - 1; size >= 0; size--) {
            if (arrayList.get(size) != null) {
                throw new ClassCastException();
            }
        }
    }

    @Override // android.app.Activity
    public final void onPostResume() {
        super.onPostResume();
        this.f158b.removeMessages(2);
        androidx.core.widget.f fVar = this.f159c;
        l lVar = (l) ((i) fVar.f110a).f213d;
        lVar.f226k = false;
        lVar.f227l = false;
        lVar.c(4);
        ((l) ((i) fVar.f110a).f213d).f();
    }

    @Override // android.app.Activity, android.view.Window.Callback
    public final boolean onPreparePanel(int i2, View view, Menu menu) {
        if (i2 != 0 || menu == null) {
            return super.onPreparePanel(i2, view, menu);
        }
        int i3 = 0;
        boolean zOnPreparePanel = super.onPreparePanel(0, view, menu);
        l lVar = (l) ((i) this.f159c.f110a).f213d;
        if (lVar.f223h >= 1) {
            while (true) {
                ArrayList arrayList = lVar.f218c;
                if (i3 >= arrayList.size()) {
                    break;
                }
                if (arrayList.get(i3) != null) {
                    throw new ClassCastException();
                }
                i3++;
            }
        }
        return zOnPreparePanel;
    }

    @Override // android.app.Activity
    public final void onRequestPermissionsResult(int i2, String[] strArr, int[] iArr) {
        Object obj;
        androidx.core.widget.f fVar = this.f159c;
        fVar.d();
        int i3 = (i2 >> 16) & 65535;
        if (i3 != 0) {
            int i4 = i3 - 1;
            d.h hVar = this.f165i;
            int iA = d.b.a(hVar.f404b, hVar.f406d, i4);
            Object obj2 = d.h.f402e;
            if (iA < 0 || (obj = hVar.f405c[iA]) == obj2) {
                obj = null;
            }
            String str = (String) obj;
            d.h hVar2 = this.f165i;
            int iA2 = d.b.a(hVar2.f404b, hVar2.f406d, i4);
            if (iA2 >= 0) {
                Object[] objArr = hVar2.f405c;
                if (objArr[iA2] != obj2) {
                    objArr[iA2] = obj2;
                    hVar2.f403a = true;
                }
            }
            if (str == null) {
                return;
            }
            fVar.c(str);
        }
    }

    @Override // android.app.Activity
    public final void onResume() {
        super.onResume();
        this.f158b.sendEmptyMessage(2);
        this.f162f = true;
        ((l) ((i) this.f159c.f110a).f213d).f();
    }

    @Override // android.app.Activity
    public final Object onRetainNonConfigurationInstance() {
        ((l) ((i) this.f159c.f110a).f213d).getClass();
        int i2 = l.f216q;
        androidx.core.widget.f fVar = this.f160d;
        if (fVar == null) {
            return null;
        }
        j jVar = new j();
        jVar.f214a = fVar;
        return jVar;
    }

    @Override // androidx.core.app.ComponentActivity, android.app.Activity
    public final void onSaveInstanceState(Bundle bundle) {
        List listEmptyList;
        super.onSaveInstanceState(bundle);
        l lVar = (l) ((i) this.f159c.f110a).f213d;
        if (lVar.f218c.isEmpty()) {
            listEmptyList = Collections.emptyList();
        } else {
            synchronized (lVar.f218c) {
                listEmptyList = (List) lVar.f218c.clone();
            }
        }
        Iterator it = listEmptyList.iterator();
        while (it.hasNext()) {
            if (it.next() != null) {
                throw new ClassCastException();
            }
        }
        l lVar2 = (l) ((i) this.f159c.f110a).f213d;
        SparseArray sparseArray = lVar2.f219d;
        int size = sparseArray == null ? 0 : sparseArray.size();
        for (int i2 = 0; i2 < size; i2++) {
            if (lVar2.f219d.valueAt(i2) != null) {
                throw new ClassCastException();
            }
        }
        lVar2.f();
        lVar2.f226k = true;
        SparseArray sparseArray2 = lVar2.f219d;
        if (sparseArray2 != null && sparseArray2.size() > 0) {
            int size2 = lVar2.f219d.size();
            FragmentState[] fragmentStateArr = new FragmentState[size2];
            for (int i3 = 0; i3 < size2; i3++) {
                if (lVar2.f219d.valueAt(i3) != null) {
                    throw new ClassCastException();
                }
            }
        }
        if (this.f165i.b() > 0) {
            bundle.putInt("android:support:next_request_index", this.f164h);
            int[] iArr = new int[this.f165i.b()];
            String[] strArr = new String[this.f165i.b()];
            for (int i4 = 0; i4 < this.f165i.b(); i4++) {
                d.h hVar = this.f165i;
                if (hVar.f403a) {
                    hVar.a();
                }
                iArr[i4] = hVar.f404b[i4];
                strArr[i4] = (String) this.f165i.c(i4);
            }
            bundle.putIntArray("android:support:request_indicies", iArr);
            bundle.putStringArray("android:support:request_fragment_who", strArr);
        }
    }

    @Override // android.app.Activity
    public final void onStart() {
        super.onStart();
        this.f163g = false;
        boolean z2 = this.f161e;
        androidx.core.widget.f fVar = this.f159c;
        if (!z2) {
            this.f161e = true;
            l lVar = (l) ((i) fVar.f110a).f213d;
            lVar.f226k = false;
            lVar.f227l = false;
            lVar.c(2);
        }
        fVar.d();
        i iVar = (i) fVar.f110a;
        ((l) iVar.f213d).f();
        l lVar2 = (l) iVar.f213d;
        lVar2.f226k = false;
        lVar2.f227l = false;
        lVar2.c(3);
    }

    @Override // android.app.Activity
    public final void onStateNotSaved() {
        this.f159c.d();
    }

    @Override // android.app.Activity
    public final void onStop() {
        List listEmptyList;
        super.onStop();
        this.f163g = true;
        l lVar = (l) ((i) this.f159c.f110a).f213d;
        if (lVar.f218c.isEmpty()) {
            listEmptyList = Collections.emptyList();
        } else {
            synchronized (lVar.f218c) {
                listEmptyList = (List) lVar.f218c.clone();
            }
        }
        Iterator it = listEmptyList.iterator();
        while (it.hasNext()) {
            if (it.next() != null) {
                throw new ClassCastException();
            }
        }
        l lVar2 = (l) ((i) this.f159c.f110a).f213d;
        lVar2.f227l = true;
        lVar2.c(2);
    }

    @Override // android.app.Activity
    public final void startActivityForResult(Intent intent, int i2) {
        if (i2 != -1) {
            b(i2);
        }
        super.startActivityForResult(intent, i2);
    }

    @Override // android.app.Activity
    public final void startIntentSenderForResult(IntentSender intentSender, int i2, Intent intent, int i3, int i4, int i5) throws IntentSender.SendIntentException {
        if (i2 != -1) {
            b(i2);
        }
        super.startIntentSenderForResult(intentSender, i2, intent, i3, i4, i5);
    }

    @Override // android.app.Activity
    public final void startActivityForResult(Intent intent, int i2, Bundle bundle) {
        if (i2 != -1) {
            b(i2);
        }
        super.startActivityForResult(intent, i2, bundle);
    }

    @Override // android.app.Activity
    public final void startIntentSenderForResult(IntentSender intentSender, int i2, Intent intent, int i3, int i4, int i5, Bundle bundle) throws IntentSender.SendIntentException {
        if (i2 != -1) {
            b(i2);
        }
        super.startIntentSenderForResult(intentSender, i2, intent, i3, i4, i5, bundle);
    }

    @Override // android.app.Activity, android.view.LayoutInflater.Factory
    public final View onCreateView(String str, Context context, AttributeSet attributeSet) {
        ((l) ((i) this.f159c.f110a).f213d).onCreateView(null, str, context, attributeSet);
        return super.onCreateView(str, context, attributeSet);
    }
}
