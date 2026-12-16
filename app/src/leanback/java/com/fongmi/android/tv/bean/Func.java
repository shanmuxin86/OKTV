/*
 * Restored from upstream anchor FongMi/TV commit 0848ae16a1f99bc1360d285c23df3bfdf63567fe (2026-01-28, 5.1.6/516).
 * Upstream file: app/src/leanback/java/com/fongmi/android/tv/bean/Func.java
 * OKTV 5.1.6 standard branch: baseline is the 5.1.6 APK (com.fongmi.android.tv,
 * SHA256 76fdb7edfc46cab43a3d6ead66822f97be2e6b06cf15e5bf200395360d372d17).
 * Upstream source plus OKTV dex alignment (2026-12-14, JADX §21):
 * home_history_short drawable case and the id/nextFocusLeft/nextFocusRight
 * fields dex Func carries for the home menu focus wrap-around.
 * Do NOT merge FongMi/TV 5.9.3 features into it.
 */
package com.fongmi.android.tv.bean;

import android.annotation.SuppressLint;
import android.view.View;

import androidx.annotation.Nullable;

import com.fongmi.android.tv.R;
import com.fongmi.android.tv.impl.Diffable;
import com.fongmi.android.tv.utils.ResUtil;

public class Func implements Diffable<Func> {

    private final int resId;
    private final int id = View.generateViewId();
    private int drawable;
    private int nextFocusLeft;
    private int nextFocusRight;

    public static Func create(int resId) {
        return new Func(resId);
    }

    public Func(int resId) {
        this.resId = resId;
        this.setDrawable();
    }

    public int getResId() {
        return resId;
    }

    public int getDrawable() {
        return drawable;
    }

    public String getText() {
        return ResUtil.getString(resId);
    }

    public int getId() {
        return id;
    }

    public int getNextFocusLeft() {
        return nextFocusLeft;
    }

    public void setNextFocusLeft(int nextFocusLeft) {
        this.nextFocusLeft = nextFocusLeft;
    }

    public int getNextFocusRight() {
        return nextFocusRight;
    }

    public void setNextFocusRight(int nextFocusRight) {
        this.nextFocusRight = nextFocusRight;
    }

    @SuppressLint("NonConstantResourceId")
    public void setDrawable() {
        switch (resId) {
            case R.string.home_vod:
                this.drawable = R.drawable.ic_home_vod;
                break;
            case R.string.home_live:
                this.drawable = R.drawable.ic_home_live;
                break;
            case R.string.home_keep:
                this.drawable = R.drawable.ic_home_keep;
                break;
            case R.string.home_push:
                this.drawable = R.drawable.ic_home_push;
                break;
            case R.string.home_cast:
                this.drawable = R.drawable.ic_home_cast;
                break;
            case R.string.home_history_short:
                this.drawable = R.drawable.ic_home_history;
                break;
            case R.string.home_search:
                this.drawable = R.drawable.ic_home_search;
                break;
            case R.string.home_setting:
                this.drawable = R.drawable.ic_home_setting;
                break;
        }
    }

    @Override
    public boolean equals(@Nullable Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Func it)) return false;
        return getResId() == it.getResId();
    }

    @Override
    public boolean isSameItem(Func other) {
        return equals(other);
    }

    @Override
    public boolean isSameContent(Func other) {
        return equals(other);
    }
}
