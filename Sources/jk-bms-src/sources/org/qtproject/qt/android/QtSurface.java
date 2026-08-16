package org.qtproject.qt.android;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

/* JADX INFO: loaded from: classes.dex */
@SuppressLint({"ViewConstructor"})
class QtSurface extends SurfaceView implements SurfaceHolder.Callback {
    private final QtSurfaceInterface m_surfaceCallback;

    public QtSurface(Context context, QtSurfaceInterface qtSurfaceInterface, boolean z2, int i2) {
        super(context);
        setFocusable(false);
        setFocusableInTouchMode(false);
        setZOrderMediaOverlay(z2);
        this.m_surfaceCallback = qtSurfaceInterface;
        SurfaceHolder holder = getHolder();
        holder.setFormat(i2 == 16 ? 4 : 1);
        holder.addCallback(this);
    }

    @Override // android.view.SurfaceHolder.Callback
    public void surfaceChanged(SurfaceHolder surfaceHolder, int i2, int i3, int i4) {
        QtSurfaceInterface qtSurfaceInterface = this.m_surfaceCallback;
        if (qtSurfaceInterface != null) {
            qtSurfaceInterface.onSurfaceChanged(surfaceHolder.getSurface());
        }
    }

    @Override // android.view.SurfaceHolder.Callback
    public void surfaceCreated(SurfaceHolder surfaceHolder) {
        QtSurfaceInterface qtSurfaceInterface = this.m_surfaceCallback;
        if (qtSurfaceInterface != null) {
            qtSurfaceInterface.onSurfaceChanged(surfaceHolder.getSurface());
        }
    }

    @Override // android.view.SurfaceHolder.Callback
    public void surfaceDestroyed(SurfaceHolder surfaceHolder) {
        QtSurfaceInterface qtSurfaceInterface = this.m_surfaceCallback;
        if (qtSurfaceInterface != null) {
            qtSurfaceInterface.onSurfaceChanged(null);
        }
    }
}
