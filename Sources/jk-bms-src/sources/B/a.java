package B;

import android.os.Parcel;
import android.os.Parcelable;
import com.hjq.permissions.permission.dangerous.AccessBackgroundLocationPermission;
import com.hjq.permissions.permission.dangerous.AccessMediaLocationPermission;
import com.hjq.permissions.permission.dangerous.BluetoothAdvertisePermission;
import com.hjq.permissions.permission.dangerous.BluetoothConnectPermission;
import com.hjq.permissions.permission.dangerous.BluetoothScanPermission;
import com.hjq.permissions.permission.dangerous.BodySensorsBackgroundPermission;
import com.hjq.permissions.permission.dangerous.BodySensorsPermission;
import com.hjq.permissions.permission.dangerous.GetInstalledAppsPermission;
import com.hjq.permissions.permission.dangerous.NearbyWifiDevicesPermission;
import com.hjq.permissions.permission.dangerous.PostNotificationsPermission;
import com.hjq.permissions.permission.dangerous.ReadExternalStoragePermission;
import com.hjq.permissions.permission.dangerous.ReadHealthDataHistoryPermission;
import com.hjq.permissions.permission.dangerous.ReadHealthDataInBackgroundPermission;
import com.hjq.permissions.permission.dangerous.ReadHealthRatePermission;
import com.hjq.permissions.permission.dangerous.ReadMediaAudioPermission;
import com.hjq.permissions.permission.dangerous.ReadMediaImagesPermission;
import com.hjq.permissions.permission.dangerous.ReadMediaVideoPermission;
import com.hjq.permissions.permission.dangerous.ReadMediaVisualUserSelectedPermission;
import com.hjq.permissions.permission.dangerous.ReadPhoneNumbersPermission;
import com.hjq.permissions.permission.dangerous.StandardDangerousPermission;
import com.hjq.permissions.permission.dangerous.StandardFitnessAndWellnessDataPermission;
import com.hjq.permissions.permission.dangerous.StandardHealthRecordsPermission;
import com.hjq.permissions.permission.dangerous.WriteExternalStoragePermission;
import com.hjq.permissions.permission.special.AccessNotificationPolicyPermission;
import com.hjq.permissions.permission.special.BindAccessibilityServicePermission;
import com.hjq.permissions.permission.special.BindDeviceAdminPermission;
import com.hjq.permissions.permission.special.BindNotificationListenerServicePermission;
import com.hjq.permissions.permission.special.BindVpnServicePermission;
import com.hjq.permissions.permission.special.ManageExternalStoragePermission;
import com.hjq.permissions.permission.special.NotificationServicePermission;
import com.smartsoft.ble.util.RequestCode;

/* JADX INFO: loaded from: classes.dex */
public final class a implements Parcelable.Creator {

    /* JADX INFO: renamed from: a, reason: collision with root package name */
    public final /* synthetic */ int f17a;

    @Override // android.os.Parcelable.Creator
    public final Object createFromParcel(Parcel parcel) {
        switch (this.f17a) {
            case 0:
                return new AccessBackgroundLocationPermission();
            case RequestCode.LOCATION /* 1 */:
                return new AccessMediaLocationPermission();
            case 2:
                return new BluetoothAdvertisePermission();
            case 3:
                return new BluetoothConnectPermission();
            case 4:
                return new BluetoothScanPermission();
            case 5:
                return new BodySensorsBackgroundPermission();
            case 6:
                return new BodySensorsPermission();
            case 7:
                return new GetInstalledAppsPermission();
            case RequestCode.EXTERNAL /* 8 */:
                return new NearbyWifiDevicesPermission();
            case 9:
                return new PostNotificationsPermission();
            case 10:
                return new ReadExternalStoragePermission();
            case 11:
                return new ReadHealthDataHistoryPermission();
            case 12:
                return new ReadHealthDataInBackgroundPermission();
            case 13:
                return new ReadHealthRatePermission();
            case 14:
                return new ReadMediaAudioPermission();
            case 15:
                return new ReadMediaImagesPermission();
            case 16:
                return new ReadMediaVideoPermission();
            case 17:
                return new ReadMediaVisualUserSelectedPermission();
            case RequestCode.LOCATION_ACCESS /* 18 */:
                return new ReadPhoneNumbersPermission();
            case 19:
                return new StandardDangerousPermission(parcel);
            case RequestCode.BLUETOOTH /* 20 */:
                return new StandardFitnessAndWellnessDataPermission(parcel);
            case 21:
                return new StandardHealthRecordsPermission(parcel);
            case 22:
                return new WriteExternalStoragePermission();
            case 23:
                return new AccessNotificationPolicyPermission();
            case 24:
                return new BindAccessibilityServicePermission(parcel);
            case 25:
                return new BindDeviceAdminPermission(parcel);
            case 26:
                return new BindNotificationListenerServicePermission(parcel);
            case 27:
                return new BindVpnServicePermission();
            case 28:
                return new ManageExternalStoragePermission();
            default:
                return new NotificationServicePermission(parcel);
        }
    }

    @Override // android.os.Parcelable.Creator
    public final Object[] newArray(int i2) {
        switch (this.f17a) {
            case 0:
                return new AccessBackgroundLocationPermission[i2];
            case RequestCode.LOCATION /* 1 */:
                return new AccessMediaLocationPermission[i2];
            case 2:
                return new BluetoothAdvertisePermission[i2];
            case 3:
                return new BluetoothConnectPermission[i2];
            case 4:
                return new BluetoothScanPermission[i2];
            case 5:
                return new BodySensorsBackgroundPermission[i2];
            case 6:
                return new BodySensorsPermission[i2];
            case 7:
                return new GetInstalledAppsPermission[i2];
            case RequestCode.EXTERNAL /* 8 */:
                return new NearbyWifiDevicesPermission[i2];
            case 9:
                return new PostNotificationsPermission[i2];
            case 10:
                return new ReadExternalStoragePermission[i2];
            case 11:
                return new ReadHealthDataHistoryPermission[i2];
            case 12:
                return new ReadHealthDataInBackgroundPermission[i2];
            case 13:
                return new ReadHealthRatePermission[i2];
            case 14:
                return new ReadMediaAudioPermission[i2];
            case 15:
                return new ReadMediaImagesPermission[i2];
            case 16:
                return new ReadMediaVideoPermission[i2];
            case 17:
                return new ReadMediaVisualUserSelectedPermission[i2];
            case RequestCode.LOCATION_ACCESS /* 18 */:
                return new ReadPhoneNumbersPermission[i2];
            case 19:
                return new StandardDangerousPermission[i2];
            case RequestCode.BLUETOOTH /* 20 */:
                return new StandardFitnessAndWellnessDataPermission[i2];
            case 21:
                return new StandardHealthRecordsPermission[i2];
            case 22:
                return new WriteExternalStoragePermission[i2];
            case 23:
                return new AccessNotificationPolicyPermission[i2];
            case 24:
                return new BindAccessibilityServicePermission[i2];
            case 25:
                return new BindDeviceAdminPermission[i2];
            case 26:
                return new BindNotificationListenerServicePermission[i2];
            case 27:
                return new BindVpnServicePermission[i2];
            case 28:
                return new ManageExternalStoragePermission[i2];
            default:
                return new NotificationServicePermission[i2];
        }
    }
}
