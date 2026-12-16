/*
 * OKTV 5.1.6 standard branch addition (mobile only; Download exists only in
 * the mobile flavor). Restored from the 5.1.6 APK dex (com.fongmi.android.tv,
 * SHA256 76fdb7edfc46cab43a3d6ead66822f97be2e6b06cf15e5bf200395360d372d17):
 * this is the dex N6/m singleton (held in U3/f.java:46, implements C3.g),
 * the write end of the download parse chain. See
 * JADX-FULL-DECOMPILE.md §14.4/§17 for the full evidence chain.
 * Method mapping: onParseSuccess = N6/m.n(), onParseError = N6/m.h(),
 * download = N6/m.c() (the write point), handleResult = the O3/t.java
 * case 4 observer branch, start1DM = U3/f.b() (+ g()/f()), realUrl = U3/f.d().
 * C3.g is the project's impl/ParseCallback (parameter order differs).
 * Do NOT merge FongMi/TV 5.9.3 features into it.
 */
package com.fongmi.android.tv.download;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;

import com.fongmi.android.tv.App;
import com.fongmi.android.tv.R;
import com.fongmi.android.tv.Setting;
import com.fongmi.android.tv.bean.Download;
import com.fongmi.android.tv.bean.Result;
import com.fongmi.android.tv.impl.ParseCallback;
import com.fongmi.android.tv.player.ParseJob;
import com.fongmi.android.tv.utils.Notify;
import com.fongmi.android.tv.utils.ResUtil;
import com.fongmi.android.tv.utils.Sniffer;
import com.fongmi.android.tv.utils.UrlUtil;
import com.github.catvod.Proxy;
import com.github.catvod.utils.Prefers;
import com.jeffmony.downloader.VideoDownloadManager;
import com.jeffmony.downloader.model.VideoTaskItem;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;

public class DownloadCallback implements ParseCallback {

    // dex U3/f.java:46: public static volatile N6.m f7181a = new N6.m().
    // The activity reference below is held the same way dex holds it
    // (f4784p, set on every download result); not reworked into a
    // WeakReference, to stay faithful to the APK behavior.
    private static volatile DownloadCallback instance = new DownloadCallback();

    private Result result;
    private boolean useParse;
    private Activity activity;
    private ParseJob parseJob;
    private String vodName;
    private String vodPic;

    public static DownloadCallback get() {
        return instance;
    }

    // dex O3/t.java:282 (download episode click): vodName = title + "-" + episode.
    public void setVodName(String vodName) {
        this.vodName = vodName;
    }

    // dex O3/t.java:88 (detail loaded): vodPic = vod.getPic().
    public void setVodPic(String vodPic) {
        this.vodPic = vodPic;
    }

    // dex O3/t.java case 4 (:198-235): download parse result observer.
    // useParse is computed by the caller with the same expression the play
    // path uses (dex computes the equivalent z10 here and stores it in
    // mVar.f4781i).
    public void handleResult(Activity activity, Result result, boolean useParse) {
        this.result = result;
        this.useParse = useParse;
        this.activity = activity;
        if (result.hasMsg()) {
            Notify.show(result.getMsg());
        } else if (result.getParse() == 1 || result.getJx() == 1) {
            // dex: stop the previous parse job (B0.t.A()), then create a new
            // one holding this callback (B0.t is the ParseJob equivalent,
            // not a dialog; y(result, useParse) = ParseJob.start).
            if (parseJob != null) parseJob.stop();
            parseJob = ParseJob.create(this).start(result, useParse);
        } else {
            download(result.getRealUrl(), result.getHeader());
        }
    }

    // dex N6/m.n() (:106-112): parse line chosen / sniffed url back.
    // ParseJob already posts this to the main thread (dex B0.t.n() posts
    // via App.a), so no extra thread hop here.
    @Override
    public void onParseSuccess(Map<String, String> headers, String url, String from) {
        if (!TextUtils.isEmpty(from)) Notify.show(ResUtil.getString(R.string.parse_from, from));
        download(url, headers);
    }

    // dex N6/m.h(): dismiss progress, toast the literal "parse error".
    @Override
    public void onParseError() {
        Notify.dismiss();
        Notify.show("parse error");
    }

    // dex N6/m.c() (:82-97): the write point.
    public void download(String url, Map<String, String> headers) {
        Notify.dismiss();
        if (headers == null) headers = new HashMap<>();
        if (!Setting.isBuiltinDownload()) {
            if (start1DM(activity, realUrl(url), vodName, headers)) return;
            Notify.show("请先去 公众号-OK猫开发 下载1dm");
        } else {
            if (!headers.containsKey("Range")) headers.put("Range", "bytes=0-");
            // dex I7.g.H(map).toString() is Gson serializing the header map
            // to a JSON object string; DownloadAdapter.parseHeaders() parses
            // it back the same way.
            new Download(vodName, vodPic, url, App.gson().toJson(headers)).save();
            // dex U4.d.b().h(new Y4.c(url, vodName, "default"), map) is
            // JeffMony startDownload. Same known difference as in
            // DownloadAdapter: dex h() first enqueues + sets PENDING + sends
            // MSG_DOWNLOAD_PENDING (=1); in 5.8.0 that prelude only exists
            // in the 1-arg startDownload(item), the 2-arg overload goes
            // straight to parsing, so no onDownloadPending callback and the
            // task is not counted in queue concurrency.
            VideoDownloadManager.getInstance().startDownload(new VideoTaskItem(url, "", vodName, "default"), headers);
            Notify.show(R.string.download_join);
        }
    }

    // dex U3/f.b() (:103): hand the url to 1DM. The decompiled body is
    // duplicated by JADX with garbled boolean conditions; the semantics
    // below are the only consistent reading: headers present requires a
    // newer 1DM (versionCode >= 157, the constant JADX matched to
    // Token.DOTDOT), and extra_headers is only put when headers non-empty.
    // extra_referer/extra_useragent/extra_cookies are dead code in dex
    // (guarded by !TextUtils.isEmpty(null)), so they are not put here.
    private static boolean start1DM(Activity activity, String url, String fileName, Map<String, String> headers) {
        try {
            boolean empty = headers == null || headers.isEmpty();
            String pkg = find1DM(empty ? 0 : 157);
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setComponent(new ComponentName(pkg, "idm.internet.download.manager.Downloader"));
            if (Build.VERSION.SDK_INT >= 30) intent.addCategory(Intent.CATEGORY_BROWSABLE);
            intent.putExtra("secure_uri", false);
            intent.setData(Uri.parse(url));
            if (!TextUtils.isEmpty(fileName)) intent.putExtra("extra_filename", fileName);
            if (!empty) {
                Bundle bundle = new Bundle();
                for (Map.Entry<String, String> entry : headers.entrySet()) bundle.putString(entry.getKey(), entry.getValue());
                intent.putExtra("extra_headers", bundle);
            }
            activity.startActivity(intent);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // dex U3/f.g() + f(): plus -> normal -> adm.lite, with a minimum
    // versionCode when one is required.
    private static String find1DM(int minVersion) throws Exception {
        PackageManager pm = App.get().getPackageManager();
        String[] packages = {"idm.internet.download.manager.plus", "idm.internet.download.manager", "idm.internet.download.manager.adm.lite"};
        for (String pkg : packages) {
            int state = check1DM(pm, pkg, minVersion);
            if (state == 1) return pkg;
            if (state == 2) throw new Exception("To download content update 1DM");
        }
        throw new Exception("To download content install 1DM");
    }

    private static int check1DM(PackageManager pm, String pkg, int minVersion) {
        try {
            return (minVersion <= 0 || pm.getPackageInfo(pkg, 0).versionCode >= minVersion) ? 1 : 2;
        } catch (PackageManager.NameNotFoundException e) {
            return 3;
        }
    }

    // dex U3/f.d(): url handed to the external downloader. m3u8 urls go
    // through the local proxy for ad removal when remove_advert is on (or
    // a sniffer rule matches); other local-proxy urls are unwrapped back
    // to their original "url" parameter.
    private static String realUrl(String url) {
        if (TextUtils.isEmpty(url)) return "";
        Uri uri = UrlUtil.uri(url);
        if (url.contains(".m3u8") && (Prefers.getBoolean("remove_advert", true) || !Sniffer.getRule(uri).getRegex().isEmpty())) {
            uri = Uri.parse("http://127.0.0.1:" + Proxy.getPort() + "/m3u8.m3u8?url=" + encode(url));
        }
        if (!uri.toString().startsWith("http://127.0.0.1:") || uri.toString().startsWith("http://127.0.0.1:9978/m3u8")) {
            return uri.toString();
        }
        String param = uri.getQueryParameter("url");
        return TextUtils.isEmpty(param) ? uri.toString() : param;
    }

    private static String encode(String url) {
        try {
            return URLEncoder.encode(url, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            return url;
        }
    }
}
