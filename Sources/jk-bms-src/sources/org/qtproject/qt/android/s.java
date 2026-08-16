package org.qtproject.qt.android;

import java.util.function.Function;

/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class s implements Function {
    @Override // java.util.function.Function
    public final Object apply(Object obj) {
        return ((QtApkFileEngine.JFileInfo) obj).relativePath;
    }
}
