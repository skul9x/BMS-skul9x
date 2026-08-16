package org.qtproject.qt.android.networkinformation;

import android.annotation.SuppressLint;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.os.Build;

/* JADX INFO: loaded from: classes.dex */
class QtAndroidNetworkInformation {
    private static final String LOG_TAG = "QtAndroidNetworkInformation";
    private static QtNetworkInformationCallback m_callback;
    private static final Object m_lock = new Object();

    public enum AndroidConnectivity {
        Connected,
        Unknown,
        Disconnected
    }

    public static class QtNetworkInformationCallback extends ConnectivityManager.NetworkCallback {
        AndroidConnectivity previousState = null;
        Transport previousTransport = null;

        private Transport getTransport(NetworkCapabilities networkCapabilities) {
            if (networkCapabilities.hasTransport(1)) {
                return Transport.WiFi;
            }
            if (networkCapabilities.hasTransport(0)) {
                return Transport.Cellular;
            }
            if (networkCapabilities.hasTransport(2)) {
                return Transport.Bluetooth;
            }
            if (networkCapabilities.hasTransport(3)) {
                return Transport.Ethernet;
            }
            if (networkCapabilities.hasTransport(5)) {
                return Transport.WiFiAware;
            }
            return networkCapabilities.hasTransport(6) ? Transport.LoWPAN : Transport.Unknown;
        }

        private void setState(AndroidConnectivity androidConnectivity) {
            if (this.previousState != androidConnectivity) {
                this.previousState = androidConnectivity;
                QtAndroidNetworkInformation.networkConnectivityChanged(androidConnectivity.ordinal());
            }
        }

        private void setTransportMedium(Transport transport) {
            if (this.previousTransport != transport) {
                this.previousTransport = transport;
                QtAndroidNetworkInformation.transportMediumChanged(transport.ordinal());
            }
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onCapabilitiesChanged(Network network, NetworkCapabilities networkCapabilities) {
            AndroidConnectivity androidConnectivity;
            if (networkCapabilities.hasCapability(12)) {
                androidConnectivity = networkCapabilities.hasCapability(16) ? AndroidConnectivity.Connected : AndroidConnectivity.Unknown;
            } else {
                androidConnectivity = AndroidConnectivity.Disconnected;
            }
            Transport transport = getTransport(networkCapabilities);
            if (transport == Transport.Unknown) {
                androidConnectivity = AndroidConnectivity.Unknown;
            }
            setState(androidConnectivity);
            setTransportMedium(transport);
            QtAndroidNetworkInformation.genericInfoChanged(networkCapabilities.hasCapability(17), !networkCapabilities.hasCapability(11));
        }

        @Override // android.net.ConnectivityManager.NetworkCallback
        public void onLost(Network network) {
            setState(AndroidConnectivity.Disconnected);
        }
    }

    public enum Transport {
        Unknown,
        Bluetooth,
        Cellular,
        Ethernet,
        LoWPAN,
        Usb,
        WiFi,
        WiFiAware
    }

    private QtAndroidNetworkInformation() {
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static native void genericInfoChanged(boolean z2, boolean z3);

    public static ConnectivityManager getConnectivityManager(Context context) {
        return (ConnectivityManager) context.getSystemService("connectivity");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static native void networkConnectivityChanged(int i2);

    @SuppressLint({"MissingPermission"})
    public static void registerReceiver(Context context) {
        synchronized (m_lock) {
            try {
                if (m_callback == null) {
                    ConnectivityManager connectivityManager = getConnectivityManager(context);
                    m_callback = new QtNetworkInformationCallback();
                    NetworkRequest.Builder builder = new NetworkRequest.Builder();
                    int i2 = Build.VERSION.SDK_INT;
                    if (i2 >= 30) {
                        builder = builder.clearCapabilities();
                    }
                    NetworkRequest.Builder builderAddCapability = builder.addCapability(12);
                    if (i2 >= 28) {
                        builderAddCapability = builderAddCapability.addCapability(21).addCapability(19);
                    }
                    connectivityManager.registerNetworkCallback(builderAddCapability.build(), m_callback);
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }

    public static AndroidConnectivity state() {
        AndroidConnectivity androidConnectivity;
        QtNetworkInformationCallback qtNetworkInformationCallback = m_callback;
        return (qtNetworkInformationCallback == null || (androidConnectivity = qtNetworkInformationCallback.previousState) == null) ? AndroidConnectivity.Unknown : androidConnectivity;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static native void transportMediumChanged(int i2);

    public static void unregisterReceiver(Context context) {
        synchronized (m_lock) {
            try {
                if (m_callback != null) {
                    getConnectivityManager(context).unregisterNetworkCallback(m_callback);
                    m_callback = null;
                }
            } catch (Throwable th) {
                throw th;
            }
        }
    }
}
