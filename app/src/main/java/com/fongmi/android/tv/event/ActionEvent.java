/*
 * Restored from upstream anchor FongMi/TV commit 0848ae16a1f99bc1360d285c23df3bfdf63567fe (2026-01-28, 5.1.6/516).
 * Upstream file: app/src/main/java/com/fongmi/android/tv/event/ActionEvent.java
 * OKTV 5.1.6 standard branch: baseline is the 5.1.6 APK (com.fongmi.android.tv,
 * SHA256 76fdb7edfc46cab43a3d6ead66822f97be2e6b06cf15e5bf200395360d372d17).
 * This file is the upstream 5.1.6 source verbatim, except for this header.
 * Known APK-vs-upstream differences are listed in RESTORE-5.1.6.md, not
 * silently patched here. Do NOT merge FongMi/TV 5.9.3 features into it.
 */
package com.fongmi.android.tv.event;

import com.fongmi.android.tv.BuildConfig;

import org.greenrobot.eventbus.EventBus;

public class ActionEvent {

    public static String STOP = BuildConfig.APPLICATION_ID.concat(".stop");
    public static String PREV = BuildConfig.APPLICATION_ID.concat(".prev");
    public static String NEXT = BuildConfig.APPLICATION_ID.concat(".next");
    public static String LOOP = BuildConfig.APPLICATION_ID.concat(".loop");
    public static String PLAY = BuildConfig.APPLICATION_ID.concat(".play");
    public static String PAUSE = BuildConfig.APPLICATION_ID.concat(".pause");
    public static String AUDIO = BuildConfig.APPLICATION_ID.concat(".audio");
    public static String REPLAY = BuildConfig.APPLICATION_ID.concat(".replay");
    public static String UPDATE = BuildConfig.APPLICATION_ID.concat(".update");

    private final String action;

    public static void send(String action) {
        EventBus.getDefault().post(new ActionEvent(action));
    }

    public static void stop() {
        send(STOP);
    }

    public static void prev() {
        send(PREV);
    }

    public static void next() {
        send(NEXT);
    }

    public static void loop() {
        send(LOOP);
    }

    public static void play() {
        send(PLAY);
    }

    public static void pause() {
        send(PAUSE);
    }

    public static void replay() {
        send(REPLAY);
    }

    public static void update() {
        send(UPDATE);
    }

    public ActionEvent(String action) {
        this.action = action;
    }

    public String getAction() {
        return action;
    }

    public boolean isUpdate() {
        return UPDATE.equals(getAction());
    }
}
