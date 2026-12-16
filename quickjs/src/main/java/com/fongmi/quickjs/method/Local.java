/*
 * Restored from upstream anchor FongMi/TV commit 0848ae16a1f99bc1360d285c23df3bfdf63567fe (2026-01-28, 5.1.6/516).
 * Upstream file: quickjs/src/main/java/com/fongmi/quickjs/method/Local.java
 * OKTV 5.1.6 standard branch: baseline is the 5.1.6 APK (com.fongmi.android.tv,
 * SHA256 76fdb7edfc46cab43a3d6ead66822f97be2e6b06cf15e5bf200395360d372d17).
 * This file is the upstream 5.1.6 source verbatim, except for this header.
 * Known APK-vs-upstream differences are listed in RESTORE-5.1.6.md, not
 * silently patched here. Do NOT merge FongMi/TV 5.9.3 features into it.
 */
package com.fongmi.quickjs.method;

import android.text.TextUtils;

import androidx.annotation.Keep;

import com.github.catvod.utils.Prefers;
import com.whl.quickjs.wrapper.JSMethod;

public class Local {

    private String getKey(String rule, String key) {
        return "cache_" + (TextUtils.isEmpty(rule) ? "" : rule + "_") + key;
    }

    @Keep
    @JSMethod
    public String get(String rule, String key) {
        return Prefers.getString(getKey(rule, key));
    }

    @Keep
    @JSMethod
    public void set(String rule, String key, String value) {
        Prefers.put(getKey(rule, key), value);
    }

    @Keep
    @JSMethod
    public void delete(String rule, String key) {
        Prefers.remove(getKey(rule, key));
    }
}
