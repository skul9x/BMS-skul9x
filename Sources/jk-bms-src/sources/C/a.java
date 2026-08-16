package C;

import android.os.Parcel;
import android.os.Parcelable;
import androidx.versionedparcelable.ParcelImpl;
import com.hjq.permissions.permission.special.PackageUsageStatsPermission;
import com.hjq.permissions.permission.special.PictureInPicturePermission;
import com.hjq.permissions.permission.special.RequestIgnoreBatteryOptimizationsPermission;
import com.hjq.permissions.permission.special.RequestInstallPackagesPermission;
import com.hjq.permissions.permission.special.ScheduleExactAlarmPermission;
import com.hjq.permissions.permission.special.SystemAlertWindowPermission;
import com.hjq.permissions.permission.special.UseFullScreenIntentPermission;
import com.hjq.permissions.permission.special.WriteSettingsPermission;
import com.smartsoft.ble.util.RequestCode;

/* JADX INFO: loaded from: classes.dex */
public final class a implements Parcelable.Creator {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ int f18a;

    @Override // android.os.Parcelable.Creator
    public final Object createFromParcel(Parcel parcel) {
        switch (this.f18a) {
            case 0:
                return new PackageUsageStatsPermission();
            case RequestCode.LOCATION /* 1 */:
                return new PictureInPicturePermission();
            case 2:
                return new RequestIgnoreBatteryOptimizationsPermission();
            case 3:
                return new RequestInstallPackagesPermission();
            case 4:
                return new ScheduleExactAlarmPermission();
            case 5:
                return new SystemAlertWindowPermission();
            case 6:
                return new UseFullScreenIntentPermission();
            case 7:
                return new WriteSettingsPermission();
            default:
                return new ParcelImpl(parcel);
        }
    }

    @Override // android.os.Parcelable.Creator
    public final Object[] newArray(int i2) {
        switch (this.f18a) {
            case 0:
                return new PackageUsageStatsPermission[i2];
            case RequestCode.LOCATION /* 1 */:
                return new PictureInPicturePermission[i2];
            case 2:
                return new RequestIgnoreBatteryOptimizationsPermission[i2];
            case 3:
                return new RequestInstallPackagesPermission[i2];
            case 4:
                return new ScheduleExactAlarmPermission[i2];
            case 5:
                return new SystemAlertWindowPermission[i2];
            case 6:
                return new UseFullScreenIntentPermission[i2];
            case 7:
                return new WriteSettingsPermission[i2];
            default:
                return new ParcelImpl[i2];
        }
    }
}
