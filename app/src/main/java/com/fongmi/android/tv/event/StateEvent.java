/*
 * Restored from upstream anchor FongMi/TV commit 0848ae16a1f99bc1360d285c23df3bfdf63567fe (2026-01-28, 5.1.6/516).
 * Upstream file: app/src/main/java/com/fongmi/android/tv/event/StateEvent.java
 * OKTV 5.1.6 standard branch: baseline is the 5.1.6 APK (com.fongmi.android.tv,
 * SHA256 76fdb7edfc46cab43a3d6ead66822f97be2e6b06cf15e5bf200395360d372d17).
 * This file is the upstream 5.1.6 source verbatim, except for this header.
 * Known APK-vs-upstream differences are listed in RESTORE-5.1.6.md, not
 * silently patched here. Do NOT merge FongMi/TV 5.9.3 features into it.
 */
package com.fongmi.android.tv.event;

import org.greenrobot.eventbus.EventBus;

public class StateEvent {

    private final Type type;

    public static void empty() {
        EventBus.getDefault().post(new StateEvent(Type.EMPTY));
    }

    public static void progress() {
        EventBus.getDefault().post(new StateEvent(Type.PROGRESS));
    }

    public static void content() {
        EventBus.getDefault().post(new StateEvent(Type.CONTENT));
    }

    private StateEvent(Type type) {
        this.type = type;
    }

    public Type getType() {
        return type;
    }

    public enum Type {
        EMPTY, PROGRESS, CONTENT
    }
}
