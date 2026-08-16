package org.qtproject.qt.android;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.SurfaceTexture;
import android.view.Surface;
import android.view.TextureView;

/* JADX INFO: loaded from: classes.dex */
@SuppressLint({"ViewConstructor"})
class QtTextureView extends TextureView implements TextureView.SurfaceTextureListener {
    private boolean m_staysOnTop;
    private Surface m_surface;
    private final QtSurfaceInterface m_surfaceCallback;

    public QtTextureView(Context context, QtSurfaceInterface qtSurfaceInterface, boolean z2) {
        super(context);
        setFocusable(false);
        setFocusableInTouchMode(false);
        this.m_surfaceCallback = qtSurfaceInterface;
        setSurfaceTextureListener(this);
        setOpaque(z2);
        setSurfaceTexture(g.i.c());
    }

    @Override // android.view.TextureView.SurfaceTextureListener
    public void onSurfaceTextureAvailable(SurfaceTexture surfaceTexture, int i2, int i3) {
        Surface surface = new Surface(surfaceTexture);
        this.m_surface = surface;
        this.m_surfaceCallback.onSurfaceChanged(surface);
    }

    @Override // android.view.TextureView.SurfaceTextureListener
    public boolean onSurfaceTextureDestroyed(SurfaceTexture surfaceTexture) {
        this.m_surfaceCallback.onSurfaceChanged(null);
        return true;
    }

    @Override // android.view.TextureView.SurfaceTextureListener
    public void onSurfaceTextureSizeChanged(SurfaceTexture surfaceTexture, int i2, int i3) {
        Surface surface = new Surface(surfaceTexture);
        this.m_surface = surface;
        this.m_surfaceCallback.onSurfaceChanged(surface);
    }

    @Override // android.view.TextureView.SurfaceTextureListener
    public void onSurfaceTextureUpdated(SurfaceTexture surfaceTexture) {
    }
}
