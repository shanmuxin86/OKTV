/*
 * Restored from upstream anchor FongMi/TV commit 0848ae16a1f99bc1360d285c23df3bfdf63567fe (2026-01-28, 5.1.6/516).
 * Upstream file: app/src/main/java/com/fongmi/android/tv/event/PlayerEvent.java
 * OKTV 5.1.6 standard branch: baseline is the 5.1.6 APK (com.fongmi.android.tv,
 * SHA256 76fdb7edfc46cab43a3d6ead66822f97be2e6b06cf15e5bf200395360d372d17).
 * This file is the upstream 5.1.6 source verbatim, except for this header.
 * Known APK-vs-upstream differences are listed in RESTORE-5.1.6.md, not
 * silently patched here. Do NOT merge FongMi/TV 5.9.3 features into it.
 */
package com.fongmi.android.tv.event;

import org.greenrobot.eventbus.EventBus;

public class PlayerEvent {

    public static final int PREPARE = 0;
    public static final int PLAYING = 10;
    public static final int TRACK = 11;
    public static final int SIZE = 12;

    private final String tag;
    private final int state;

    public static void prepare(String tag) {
        EventBus.getDefault().post(new PlayerEvent(tag, PREPARE));
    }

    public static void playing(String tag) {
        EventBus.getDefault().post(new PlayerEvent(tag, PLAYING));
    }

    public static void track(String tag) {
        EventBus.getDefault().post(new PlayerEvent(tag, TRACK));
    }

    public static void size(String tag) {
        EventBus.getDefault().post(new PlayerEvent(tag, SIZE));
    }

    public static void state(String tag, int state) {
        EventBus.getDefault().post(new PlayerEvent(tag, state));
    }

    private PlayerEvent(String tag, int state) {
        this.state = state;
        this.tag = tag;
    }

    public String getTag() {
        return tag;
    }

    public int getState() {
        return state;
    }
}
