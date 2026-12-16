/*
 * Restored from upstream anchor FongMi/TV commit 0848ae16a1f99bc1360d285c23df3bfdf63567fe (2026-01-28, 5.1.6/516).
 * Upstream file: app/src/main/java/com/fongmi/android/tv/player/danmaku/Loader.java
 * OKTV 5.1.6 standard branch: baseline is the 5.1.6 APK (com.fongmi.android.tv,
 * SHA256 76fdb7edfc46cab43a3d6ead66822f97be2e6b06cf15e5bf200395360d372d17).
 * This file is the upstream 5.1.6 source verbatim, except for this header.
 * Known APK-vs-upstream differences are listed in RESTORE-5.1.6.md, not
 * silently patched here. Do NOT merge FongMi/TV 5.9.3 features into it.
 */
package com.fongmi.android.tv.player.danmaku;

import com.fongmi.android.tv.bean.Danmaku;
import com.github.catvod.net.OkHttp;

import java.io.InputStream;

import master.flame.danmaku.danmaku.loader.ILoader;
import master.flame.danmaku.danmaku.parser.android.AndroidFileSource;

public class Loader implements ILoader {

    private AndroidFileSource source;

    public Loader load(Danmaku item) {
        load(item.getRealUrl());
        return this;
    }

    @Override
    public void load(String url) {
        try {
            load(OkHttp.newCall(url, "danmaku").execute().body().byteStream());
        } catch (Throwable ignored) {
        }
    }

    @Override
    public void load(InputStream stream) {
        source = new AndroidFileSource(stream);
    }

    @Override
    public AndroidFileSource getDataSource() {
        return source;
    }
}