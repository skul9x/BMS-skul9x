package com.smartsoft.ble.util;

import android.content.Context;
import android.hardware.Camera;
import android.location.LocationManager;
import android.media.AudioRecord;

/* JADX INFO: loaded from: classes.dex */
public class PermissionHelper {
    public static boolean isAudioEnable() {
        int minBufferSize = AudioRecord.getMinBufferSize(8000, 16, 2);
        short[] sArr = new short[minBufferSize];
        AudioRecord audioRecord = new AudioRecord(1, 8000, 16, 2, minBufferSize);
        try {
            audioRecord.startRecording();
            boolean z2 = -3 != audioRecord.read(sArr, 0, minBufferSize);
            try {
                audioRecord.stop();
                audioRecord.release();
            } catch (IllegalStateException e2) {
                e2.printStackTrace();
            }
            return z2;
        } catch (IllegalStateException e3) {
            e3.printStackTrace();
            return false;
        }
    }

    public static boolean isCameraEnable() {
        Camera cameraOpen;
        boolean z2;
        try {
            cameraOpen = Camera.open();
            try {
                cameraOpen.setParameters(cameraOpen.getParameters());
                z2 = true;
            } catch (Exception unused) {
                z2 = false;
            }
        } catch (Exception unused2) {
            cameraOpen = null;
        }
        if (cameraOpen != null) {
            try {
                cameraOpen.release();
            } catch (Exception e2) {
                e2.printStackTrace();
            }
        }
        return z2;
    }

    public static boolean isLocServiceEnable(Context context) {
        LocationManager locationManager = (LocationManager) context.getSystemService("location");
        return locationManager.isProviderEnabled("gps") || locationManager.isProviderEnabled("network");
    }
}
