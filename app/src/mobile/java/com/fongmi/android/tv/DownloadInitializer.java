/*
 * DownloadInitializer — OKTV 5.1.6 稳定分支，手机版独有（leanback APK 里没有下载功能）。
 * 上游 5.1.6 全树无此文件。
 *
 * 来源：5.1.6 手机版 APK 的 dex Startup.create() 末尾（见
 *   ~/workspace/rea-apk/jadx/mobile/sources/com/fongmi/android/tv/Startup.java
 *   约第 72–95 行）：建 getExternalFilesDir("Video")/Download 目录、配下载管理器
 *   的缓存根目录、建 video_download_info.db（version 4）、起
 *   "Video_download_state_thread" 线程与 Handler、设一个空的默认全局监听。
 *   dex 里这段是直接给 manager 字段赋值的库内部写法（R8 内联过的改版库）；
 *   此处按 5.8.0 公开 API 等价还原：Build.setCacheRoot(...).buildConfig()
 *   + initConfig()（内部同样建 DB helper、起同名线程、建 Handler）+
 *   setGlobalDownloadListener(new DownloadListener())（空实现，与 dex 的
 *   U4.f 空监听等价；避免在 DownloadActivity 注册自己的监听之前有下载事件
 *   到来时 mGlobalDownloadListener 为 null 导致 NPE）。
 *   5.8.0 的 Build 默认值（超时 60s、并发 3、不合并 M3U8）与 dex 未注明的值一致，
 *   未另设。
 *
 * 注册：app/src/mobile/AndroidManifest.xml 里向 androidx.startup 的
 *   InitializationProvider 追加本类的 meta-data（tools:node="merge"，与主
 *   manifest 里 Startup 的注册方式一致）；leanback 不含此类与该 meta-data。
 *   不能写进 app/src/main 的 Startup.java——依赖是 mobileImplementation，
 *   leanback 变体没有该库，main 里引用它会让电视版编译失败。
 */
package com.fongmi.android.tv;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.startup.Initializer;

import com.jeffmony.downloader.VideoDownloadManager;
import com.jeffmony.downloader.listener.DownloadListener;

import java.io.File;
import java.util.Collections;
import java.util.List;

public class DownloadInitializer implements Initializer<Void> {

    @NonNull
    @Override
    public Void create(@NonNull Context context) {
        File downloadDir = new File(context.getExternalFilesDir("Video"), "Download");
        if (!downloadDir.exists()) downloadDir.mkdirs();
        VideoDownloadManager.getInstance().initConfig(
                new VideoDownloadManager.Build(context)
                        .setCacheRoot(downloadDir.getAbsolutePath())
                        .buildConfig());
        VideoDownloadManager.getInstance().setGlobalDownloadListener(new DownloadListener());
        return null;
    }

    @NonNull
    @Override
    public List<Class<? extends Initializer<?>>> dependencies() {
        return Collections.emptyList();
    }
}
