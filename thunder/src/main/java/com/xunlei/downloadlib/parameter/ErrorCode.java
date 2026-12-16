/*
 * Restored from upstream anchor FongMi/TV commit 0848ae16a1f99bc1360d285c23df3bfdf63567fe (2026-01-28, 5.1.6/516).
 * Upstream file: thunder/src/main/java/com/xunlei/downloadlib/parameter/ErrorCode.java
 * OKTV 5.1.6 standard branch: baseline is the 5.1.6 APK (com.fongmi.android.tv,
 * SHA256 76fdb7edfc46cab43a3d6ead66822f97be2e6b06cf15e5bf200395360d372d17).
 * This file is the upstream 5.1.6 source verbatim, except for this header.
 * Known APK-vs-upstream differences are listed in RESTORE-5.1.6.md, not
 * silently patched here. Do NOT merge FongMi/TV 5.9.3 features into it.
 */
package com.xunlei.downloadlib.parameter;

public class ErrorCode {

    public static String get(int code) {
        switch (code) {
            case 9125:
            case 111120:
                return "檔案名稱太長";
            case 9301:
            case 111085:
                return "儲存空間不足";
            case 9304:
            case 114001:
            case 114004:
            case 114005:
            case 114006:
            case 114007:
            case 114011:
            case 111154:
                return "版權限制";
            case 114101:
                return "已失效";
            default:
                return "ErrorCode=" + code;
        }
    }
}
