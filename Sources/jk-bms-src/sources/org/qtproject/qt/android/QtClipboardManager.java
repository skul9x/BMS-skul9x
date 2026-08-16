package org.qtproject.qt.android;

import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import java.util.ArrayList;
import java.util.Objects;
import java.util.concurrent.Semaphore;

/* JADX INFO: loaded from: classes.dex */
class QtClipboardManager {
    private static final String TAG = "QtClipboardManager";
    private final long m_nativePointer;
    private ClipboardManager m_clipboardManager = null;
    private boolean m_usePrimaryClip = false;

    public QtClipboardManager(Context context, long j2) {
        this.m_nativePointer = j2;
        registerClipboardManager(context);
    }

    @UsedFromNativeCode
    private String[] getClipboardUris() {
        ClipData primaryClip;
        ArrayList arrayList = new ArrayList();
        try {
            ClipboardManager clipboardManager = this.m_clipboardManager;
            if (clipboardManager != null && clipboardManager.hasPrimaryClip() && (primaryClip = this.m_clipboardManager.getPrimaryClip()) != null) {
                for (int i2 = 0; i2 < primaryClip.getItemCount(); i2++) {
                    if (primaryClip.getItemAt(i2).getUri() != null) {
                        arrayList.add(primaryClip.getItemAt(i2).getUri().toString());
                    }
                }
            }
        } catch (Exception unused) {
        }
        return (String[]) arrayList.toArray(new String[arrayList.size()]);
    }

    private boolean hasClipboardMimeType(String str) {
        ClipDescription primaryClipDescription;
        ClipboardManager clipboardManager = this.m_clipboardManager;
        if (clipboardManager == null || (primaryClipDescription = clipboardManager.getPrimaryClipDescription()) == null) {
            return false;
        }
        for (int i2 = 0; i2 < primaryClipDescription.getMimeTypeCount(); i2++) {
            if (primaryClipDescription.getMimeType(i2).matches(str)) {
                return true;
            }
        }
        return false;
    }

    public static boolean hasClipboardText(Context context) {
        ClipDescription primaryClipDescription;
        ClipboardManager clipboardManager = (ClipboardManager) context.getSystemService("clipboard");
        if (clipboardManager == null || (primaryClipDescription = clipboardManager.getPrimaryClipDescription()) == null) {
            return false;
        }
        for (int i2 = 0; i2 < primaryClipDescription.getMimeTypeCount(); i2++) {
            if (primaryClipDescription.getMimeType(i2).matches("text/(.*)")) {
                return true;
            }
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$registerClipboardManager$0() {
        onClipboardDataChanged(this.m_nativePointer);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$registerClipboardManager$1(Context context, Semaphore semaphore) {
        ClipboardManager clipboardManager = (ClipboardManager) context.getSystemService("clipboard");
        this.m_clipboardManager = clipboardManager;
        if (clipboardManager != null) {
            clipboardManager.addPrimaryClipChangedListener(new ClipboardManager.OnPrimaryClipChangedListener() { // from class: org.qtproject.qt.android.t
                @Override // android.content.ClipboardManager.OnPrimaryClipChangedListener
                public final void onPrimaryClipChanged() {
                    this.f618a.lambda$registerClipboardManager$0();
                }
            });
        }
        semaphore.release();
    }

    public static native void onClipboardDataChanged(long j2);

    private void registerClipboardManager(Context context) {
        if (context != null) {
            Semaphore semaphore = new Semaphore(0);
            QtNative.runAction(new u(this, context, semaphore, 0));
            try {
                semaphore.acquire();
            } catch (Exception e2) {
                e2.printStackTrace();
            }
        }
    }

    private void updatePrimaryClip(ClipData clipData, Context context) {
        try {
            if (!this.m_usePrimaryClip) {
                this.m_clipboardManager.setPrimaryClip(clipData);
                this.m_usePrimaryClip = true;
                return;
            }
            ClipData primaryClip = this.m_clipboardManager.getPrimaryClip();
            if (Build.VERSION.SDK_INT >= 26) {
                Objects.requireNonNull(primaryClip);
                primaryClip.addItem(context.getContentResolver(), clipData.getItemAt(0));
            } else {
                Objects.requireNonNull(primaryClip);
                primaryClip.addItem(clipData.getItemAt(0));
            }
            this.m_clipboardManager.setPrimaryClip(primaryClip);
        } catch (Exception unused) {
        }
    }

    @UsedFromNativeCode
    public void clearClipData() {
        ClipboardManager clipboardManager = this.m_clipboardManager;
        if (clipboardManager != null) {
            if (Build.VERSION.SDK_INT >= 28) {
                clipboardManager.clearPrimaryClip();
            } else {
                this.m_clipboardManager.setPrimaryClip(new ClipData("", new String[]{"application/octet-stream"}, new ClipData.Item(new Intent())));
            }
        }
        this.m_usePrimaryClip = false;
    }

    @UsedFromNativeCode
    public String getClipboardHtml() {
        ClipData primaryClip;
        try {
            ClipboardManager clipboardManager = this.m_clipboardManager;
            if (clipboardManager == null || !clipboardManager.hasPrimaryClip() || (primaryClip = this.m_clipboardManager.getPrimaryClip()) == null) {
                return "";
            }
            for (int i2 = 0; i2 < primaryClip.getItemCount(); i2++) {
                if (primaryClip.getItemAt(i2).getHtmlText() != null) {
                    return primaryClip.getItemAt(i2).getHtmlText();
                }
            }
            return "";
        } catch (Exception unused) {
            return "";
        }
    }

    @UsedFromNativeCode
    public String getClipboardText() {
        ClipData primaryClip;
        try {
            ClipboardManager clipboardManager = this.m_clipboardManager;
            if (clipboardManager == null || !clipboardManager.hasPrimaryClip() || (primaryClip = this.m_clipboardManager.getPrimaryClip()) == null) {
                return "";
            }
            for (int i2 = 0; i2 < primaryClip.getItemCount(); i2++) {
                if (primaryClip.getItemAt(i2).getText() != null) {
                    return primaryClip.getItemAt(i2).getText().toString();
                }
            }
            return "";
        } catch (Exception unused) {
            return "";
        }
    }

    @UsedFromNativeCode
    public boolean hasClipboardHtml() {
        return hasClipboardMimeType("text/html");
    }

    @UsedFromNativeCode
    public boolean hasClipboardUri() {
        return hasClipboardMimeType("text/uri-list");
    }

    @UsedFromNativeCode
    public void setClipboardHtml(Context context, String str, String str2) {
        if (this.m_clipboardManager != null) {
            updatePrimaryClip(ClipData.newHtmlText("text/html", str, str2), context);
        }
    }

    @UsedFromNativeCode
    public void setClipboardText(Context context, String str) {
        if (this.m_clipboardManager != null) {
            updatePrimaryClip(ClipData.newPlainText("text/plain", str), context);
        }
    }

    @UsedFromNativeCode
    public void setClipboardUri(Context context, String str) {
        if (this.m_clipboardManager != null) {
            updatePrimaryClip(ClipData.newUri(context.getContentResolver(), "text/uri-list", Uri.parse(str)), context);
        }
    }

    @UsedFromNativeCode
    public boolean hasClipboardText() {
        return hasClipboardMimeType("text/(.*)");
    }
}
