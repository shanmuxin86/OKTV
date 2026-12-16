/*
 * DownloadService — OKTV 5.1.6 稳定分支，手机版独有（leanback APK 里没有此类）。
 * 上游 5.1.6 全树无此文件。
 *
 * 来源：5.1.6 手机版 APK（SHA256 76fdb7edfc46cab43a3d6ead66822f97be2e6b06cf15e5bf200395360d372d17）
 *   经 JADX 0.8.0 全量反编译：
 *   ~/workspace/rea-apk/jadx/mobile/sources/com/fongmi/android/tv/service/DownloadService.java
 *   方法体完整还原，无 JADX 错误（mobile.log 里无本类报错）。
 *   Manifest：app/src/mobile/AndroidManifest.xml 已声明
 *   com.fongmi.android.tv.service.DownloadService，exported=false。
 *
 * 反编译可信度：完整还原。6 个方法（a/b/onBind/onDestroy/onStartCommand/onTaskRemoved）
 *   与 2 个静态字段的方法体均已反编译，逻辑逐行对应；仅做以下等价翻译，均已注明：
 *   1. 通知构造：dex 用的是 R8 混淆后的 androidx.core.app.NotificationCompat
 *      （dex 类 C.j / C.r / C.d），此处直接用 NotificationCompat / NotificationManagerCompat /
 *      ContextCompat 的公开 API。字段映射已逐项核对：
 *      b(2,false)=setOngoing(false)、b(8,true)=setOnlyAlertOnce(true)、
 *      b(16,false)=setAutoCancel(false)、f976o/f977p=setColorized(true)、
 *      f980s=1=setVisibility(VISIBILITY_PRIVATE)、f974m=setGroup(...)、
 *      f975n=setGroupSummary(true)、f983v.icon=setSmallIcon(ic_logo)、
 *      f968e=setContentTitle(...)、f972k/f973l=setProgress(100, progress, false)。
 *      通知渠道是 "default"，由 App.onCreate() 经 Notify.createChannel() 创建
 *      （上游已有，见 utils/Notify.java），此处不再建渠道。
 *   2. 通知 id 表：dex 把 <md5(url), notificationId> 的 ConcurrentHashMap 放在
 *      共享 holder U3.p.f7206a.f9590n 里；全 dex 核查只有本类读写它，
 *      故改为本类的 private static 字段 notificationIds，行为等价。
 *   3. md5：dex 用混淆库方法 p027d4.c.g(String)（MessageDigest + BigInteger）；
 *      仓库里没有共用的 md5 工具，此处写了一个私有的 md5()，与 bean/Download.java
 *      里的同名方法各自独立（dex 两处用的也是同一个库方法）。十六进制格式
 *      （是否补前导零）未从 dex 完全确认，不影响本分支内自洽。
 *   4. 方法名 a/b 是混淆名，原名未知，原样保留（a=构造进度通知，b=上报/取消进度通知）。
 *   5. onDestroy() 的 dex 原文没有 super.onDestroy() 调用，原样保留，未补。
 *
 * 与下载队列的关系：
 *   本服务只负责“进度通知”这一件事，不跑下载本身。下载引擎是第三方库
 *   JeffMony VideoDownloader（com.github.JeffMony:VideoDownloader 5.8.0，
 *   JitPack，mobileImplementation；见 ~/workspace/rea-apk/jadx/report-download.md
 *   与 JADX-FULL-DECOMPILE.md §9），任务状态由
 *   DownloadActivity 里的 DownloadListener 回调进来，再调 b(progress, url, title)
 *   更新通知；前台通知 id 固定 666。DownloadActivity.onDestroy() 会 stopService
 *   停掉本服务；onTaskRemoved() 时 stopSelf()。
 *   本文件本身不直接引用该库（头注释的库名仅说明上下游关系），无需改代码。
 */
package com.fongmi.android.tv.service;

import android.Manifest;
import android.app.Service;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.IBinder;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.fongmi.android.tv.App;
import com.fongmi.android.tv.R;

import java.math.BigInteger;
import java.security.MessageDigest;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class DownloadService extends Service {

    // JADX 字段：f12499i，服务单例（DownloadActivity / 监听回调经它判断服务是否在跑）。
    public static DownloadService f12499i;

    // JADX 字段：f12500n，通知 id 分配器，从 666 开始自增（666 本身是前台通知的固定 id）。
    public static AtomicInteger f12500n;

    // dex 原位置：共享 holder U3.p.f7206a.f9590n（见文件头说明 2），仅本类读写。
    // key = md5(url)，value = 该任务的通知 id；进度到 100 时删除该条目。
    private static final ConcurrentHashMap<String, Integer> notificationIds = new ConcurrentHashMap<>();

    // JADX 方法：a(String): NotificationCompat.Builder —— 构造一条下载进度通知。
    // text 超过 5120 字符时截断（dex 原文如此）；f974m 是通知 group，不是渠道。
    public static NotificationCompat.Builder a(String text) {
        CharSequence title = text;
        if (text != null && text.length() > 5120) title = text.subSequence(0, 5120);
        return new NotificationCompat.Builder(f12499i, "default")
                .setContentTitle(title)
                .setSmallIcon(R.drawable.ic_logo)
                .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
                .setGroup("com.fongmi.android.tv.DOWNLOAD")
                .setOngoing(false)
                .setOnlyAlertOnce(true)
                .setAutoCancel(false)
                .setColorized(true);
    }

    // JADX 方法：b(int, String, String): void —— 上报进度 / 完成时取消通知。
    // progress < 100：按 md5(url) 取通知 id（没有则分配一个），发/更新进度通知；
    // progress >= 100：删掉 id 映射并取消该通知。调用方是 DownloadActivity 里的
    // DownloadListener 回调（onDownloadProgress 节流后、onDownloadSuccess）。
    public static synchronized void b(int progress, String url, String title) {
        String key = md5(url);
        Integer existing = notificationIds.get(key);
        int id = existing != null ? existing : f12500n.addAndGet(1);
        if (progress >= 100) {
            notificationIds.remove(key);
        } else {
            notificationIds.put(key, id);
        }
        if (progress < 100) {
            NotificationCompat.Builder builder = a(title);
            builder.setProgress(100, progress, false);
            if (ContextCompat.checkSelfPermission(App.get(), Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
                NotificationManagerCompat.from(App.get()).notify(id, builder.build());
            }
        } else {
            NotificationManagerCompat.from(f12499i).cancel(null, id);
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        for (String key : notificationIds.keySet()) {
            NotificationManagerCompat.from(f12499i).cancel(null, notificationIds.get(key));
        }
        NotificationManagerCompat.from(f12499i).cancel(null, 666);
        notificationIds.clear();
        stopForeground(true);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        f12499i = this;
        f12500n = new AtomicInteger(666);
        NotificationCompat.Builder builder = a(getString(R.string.download_progress));
        builder.setGroupSummary(true);
        startForeground(666, builder.build());
        return START_STICKY;
    }

    @Override
    public void onTaskRemoved(Intent intent) {
        stopSelf();
    }

    // 还原 dex 的 p027d4.c.g(String)：MD5 十六进制。见文件头说明 3。
    private static String md5(String text) {
        try {
            return new BigInteger(1, MessageDigest.getInstance("MD5").digest(text.getBytes("UTF-8"))).toString(16);
        } catch (Exception e) {
            return text;
        }
    }
}
