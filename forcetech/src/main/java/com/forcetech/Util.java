/*
 * Restored from upstream anchor FongMi/TV commit 0848ae16a1f99bc1360d285c23df3bfdf63567fe (2026-01-28, 5.1.6/516).
 * Upstream file: forcetech/src/main/java/com/forcetech/Util.java
 * OKTV 5.1.6 standard branch: baseline is the 5.1.6 APK (com.fongmi.android.tv,
 * SHA256 76fdb7edfc46cab43a3d6ead66822f97be2e6b06cf15e5bf200395360d372d17).
 * This file is the upstream 5.1.6 source verbatim, except for this header.
 * Known APK-vs-upstream differences are listed in RESTORE-5.1.6.md, not
 * silently patched here. Do NOT merge FongMi/TV 5.9.3 features into it.
 */
package com.forcetech;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;

import com.forcetech.service.P2PService;
import com.forcetech.service.P3PService;
import com.gsoft.mitv.MainActivity;

public class Util {

    public static int MTV = 9002;
    public static int P2P = 9906;
    public static int P3P = 9907;

    public static String scheme(String url) {
        String scheme = Uri.parse(url).getScheme();
        if ("P2p".equals(scheme)) scheme = "mitv";
        return scheme.toLowerCase();
    }

    public static String trans(ComponentName o) {
        String name = o.getClassName();
        name = name.substring(name.lastIndexOf(".") + 1);
        name = name.replace("Service", "");
        name = name.replace("MainActivity", "mitv");
        return name.toLowerCase();
    }

    public static Intent intent(Context context, String scheme) {
        Intent intent = new Intent(context, clz(scheme));
        intent.putExtra("scheme", scheme);
        return intent;
    }

    private static Class<?> clz(String scheme) {
        switch (scheme) {
            case "p2p":
                return P2PService.class;
            case "p3p":
                return P3PService.class;
            default:
                return MainActivity.class;
        }
    }

    public static int port(String scheme) {
        switch (scheme) {
            case "p2p":
                return P2P;
            case "p3p":
                return P3P;
            default:
                return MTV;
        }
    }
}
