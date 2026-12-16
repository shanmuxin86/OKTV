/*
 * Restored from upstream anchor FongMi/TV commit 0848ae16a1f99bc1360d285c23df3bfdf63567fe (2026-01-28, 5.1.6/516).
 * Upstream file: app/src/main/java/com/fongmi/android/tv/impl/PermissionCallback.java
 * OKTV 5.1.6 standard branch: baseline is the 5.1.6 APK (com.fongmi.android.tv,
 * SHA256 76fdb7edfc46cab43a3d6ead66822f97be2e6b06cf15e5bf200395360d372d17).
 * This file is the upstream 5.1.6 source verbatim, except for this header.
 * Known APK-vs-upstream differences are listed in RESTORE-5.1.6.md, not
 * silently patched here. Do NOT merge FongMi/TV 5.9.3 features into it.
 */
package com.fongmi.android.tv.impl;

import androidx.annotation.NonNull;

import com.permissionx.guolindev.callback.RequestCallback;
import com.permissionx.guolindev.request.ChainTask;
import com.permissionx.guolindev.request.ExplainScope;
import com.permissionx.guolindev.request.ForwardScope;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

public class PermissionCallback implements RequestCallback, ChainTask {

    private Consumer<Boolean> result;

    public PermissionCallback() {
    }

    public PermissionCallback(Consumer<Boolean> result) {
        this.result = Objects.requireNonNull(result);
    }

    @Override
    public void onResult(boolean allGranted, @NonNull List<String> grantedList, @NonNull List<String> deniedList) {
        if (result != null) result.accept(allGranted);
    }

    @Override
    public void finish() {
        if (result != null) result.accept(true);
    }

    @Override
    public ExplainScope getExplainScope() {
        return null;
    }

    @Override
    public ForwardScope getForwardScope() {
        return null;
    }

    @Override
    public void request() {
    }

    @Override
    public void requestAgain(List<String> permissions) {
    }
}
