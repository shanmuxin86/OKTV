/*
 * Restored from upstream anchor FongMi/TV commit 0848ae16a1f99bc1360d285c23df3bfdf63567fe (2026-01-28, 5.1.6/516).
 * Upstream file: app/src/main/java/com/fongmi/android/tv/bean/Core.java
 * OKTV 5.1.6 standard branch: baseline is the 5.1.6 APK (com.fongmi.android.tv,
 * SHA256 76fdb7edfc46cab43a3d6ead66822f97be2e6b06cf15e5bf200395360d372d17).
 * This file is the upstream 5.1.6 source verbatim, except for this header.
 * Known APK-vs-upstream differences are listed in RESTORE-5.1.6.md, not
 * silently patched here. Do NOT merge FongMi/TV 5.9.3 features into it.
 */
package com.fongmi.android.tv.bean;

import android.text.TextUtils;

import androidx.annotation.Nullable;

import com.fongmi.android.tv.server.Server;
import com.fongmi.android.tv.utils.UrlUtil;
import com.fongmi.hook.Hook;
import com.github.catvod.net.OkHttp;
import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;

import java.util.Collections;
import java.util.List;

public class Core {

    @SerializedName("auth")
    private String auth;
    @SerializedName("name")
    private String name;
    @SerializedName("pass")
    private String pass;
    @SerializedName("broker")
    private String broker;
    @SerializedName("domain")
    private String domain;
    @SerializedName("resp")
    private String resp;
    @SerializedName("sign")
    private String sign;
    @SerializedName("pkg")
    private String pkg;
    @SerializedName("so")
    private String so;
    @SerializedName("key")
    private String key;
    @SerializedName("option")
    private List<Option> option;

    public static Core objectFrom(String str) {
        return new Gson().fromJson(str, Core.class);
    }

    public String getAuth() {
        return !getResp().isEmpty() ? Server.get().getAddress("/tvbus") : TextUtils.isEmpty(auth) ? "" : UrlUtil.convert(auth);
    }

    public String getName() {
        return TextUtils.isEmpty(name) ? "" : getString(name);
    }

    public String getPass() {
        return TextUtils.isEmpty(pass) ? "" : getString(pass);
    }

    public String getBroker() {
        return TextUtils.isEmpty(broker) ? "" : UrlUtil.convert(broker);
    }

    public String getDomain() {
        return TextUtils.isEmpty(domain) ? "" : getString(domain);
    }

    public String getResp() {
        return TextUtils.isEmpty(resp) ? "" : getString(resp);
    }

    public String getSign() {
        return TextUtils.isEmpty(sign) ? "" : getString(sign);
    }

    public String getPkg() {
        return TextUtils.isEmpty(pkg) ? "" : getString(pkg);
    }

    public String getSo() {
        return TextUtils.isEmpty(so) ? "" : UrlUtil.convert(so);
    }

    public List<Option> getOption() {
        return option == null ? Collections.emptyList() : option;
    }

    public Hook getHook() {
        return !getPkg().isEmpty() && !getSign().isEmpty() ? new Hook(getSign(), getPkg()) : null;
    }

    public static String getString(String value) {
        return (value = UrlUtil.convert(value)).startsWith("http") ? OkHttp.string(value) : value;
    }

    public static class Option {

        @SerializedName("key")
        private String key;
        @SerializedName("values")
        private List<String> values;

        public String getKey() {
            return TextUtils.isEmpty(key) ? "" : key;
        }

        public List<String> getValues() {
            return values == null ? Collections.emptyList() : values;
        }
    }

    @Override
    public boolean equals(@Nullable Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Core it)) return false;
        return getSign().equals(it.getSign());
    }
}
