/*
 * Restored from upstream anchor FongMi/TV commit 0848ae16a1f99bc1360d285c23df3bfdf63567fe (2026-01-28, 5.1.6/516).
 * Upstream file: app/src/main/java/com/fongmi/android/tv/event/ServerEvent.java
 * OKTV 5.1.6 standard branch: baseline is the 5.1.6 APK (com.fongmi.android.tv,
 * SHA256 76fdb7edfc46cab43a3d6ead66822f97be2e6b06cf15e5bf200395360d372d17).
 * This file is the upstream 5.1.6 source verbatim, except for this header.
 * Known APK-vs-upstream differences are listed in RESTORE-5.1.6.md, not
 * silently patched here. Do NOT merge FongMi/TV 5.9.3 features into it.
 */
package com.fongmi.android.tv.event;

import org.greenrobot.eventbus.EventBus;

public class ServerEvent {

    private final Type type;
    private final String text;
    private final String name;

    public static void search(String text) {
        EventBus.getDefault().post(new ServerEvent(Type.SEARCH, text));
    }

    public static void push(String text) {
        EventBus.getDefault().post(new ServerEvent(Type.PUSH, text));
    }

    public static void setting(String text) {
        EventBus.getDefault().post(new ServerEvent(Type.SETTING, text));
    }

    public static void setting(String text, String name) {
        EventBus.getDefault().post(new ServerEvent(Type.SETTING, text, name));
    }

    private ServerEvent(Type type, String text) {
        this(type, text, "");
    }

    private ServerEvent(Type type, String text, String name) {
        this.type = type;
        this.text = text;
        this.name = name;
    }

    public Type getType() {
        return type;
    }

    public String getText() {
        return text;
    }

    public String getName() {
        return name;
    }

    public enum Type {
        SEARCH, PUSH, SETTING
    }
}
