/*
 * Restored from upstream anchor FongMi/TV commit 0848ae16a1f99bc1360d285c23df3bfdf63567fe (2026-01-28, 5.1.6/516).
 * Upstream file: app/src/main/java/com/fongmi/android/tv/impl/SessionCallback.java
 * OKTV 5.1.6 standard branch: baseline is the 5.1.6 APK (com.fongmi.android.tv,
 * SHA256 76fdb7edfc46cab43a3d6ead66822f97be2e6b06cf15e5bf200395360d372d17).
 * This file is the upstream 5.1.6 source verbatim, except for this header.
 * Known APK-vs-upstream differences are listed in RESTORE-5.1.6.md, not
 * silently patched here. Do NOT merge FongMi/TV 5.9.3 features into it.
 */
package com.fongmi.android.tv.impl;

import android.support.v4.media.session.MediaSessionCompat;

import com.fongmi.android.tv.event.ActionEvent;
import com.fongmi.android.tv.player.Players;

public class SessionCallback extends MediaSessionCompat.Callback {

    private final Players player;

    public static SessionCallback create(Players player) {
        return new SessionCallback(player);
    }

    private SessionCallback(Players player) {
        this.player = player;
    }

    @Override
    public void onSeekTo(long pos) {
        player.seekTo(pos);
    }

    @Override
    public void onPlay() {
        ActionEvent.play();
    }

    @Override
    public void onPause() {
        ActionEvent.pause();
    }

    @Override
    public void onSkipToPrevious() {
        ActionEvent.prev();
    }

    @Override
    public void onSkipToNext() {
        ActionEvent.next();
    }

    @Override
    public void onStop() {
        ActionEvent.stop();
    }
}
