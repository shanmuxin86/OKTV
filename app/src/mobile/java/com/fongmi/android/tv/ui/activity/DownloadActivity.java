/*
 * DownloadActivity — OKTV 5.1.6 稳定分支，手机版独有（leanback APK 的 dex 里没有此类）。
 * 上游 5.1.6 全树无此文件。
 *
 * 来源：5.1.6 手机版 APK（SHA256 76fdb7edfc46cab43a3d6ead66822f97be2e6b06cf15e5bf200395360d372d17）
 *   经 JADX 0.8.0 全量反编译：
 *   ~/workspace/rea-apk/jadx/mobile/sources/com/fongmi/android/tv/ui/activity/DownloadActivity.java
 *   10 个方法的方法体完整还原，无 JADX 错误（mobile.log 里无本类报错）。
 *   布局：app/src/main/res/layout/activity_download.xml（LinearLayout，toolbar + recycler）；
 *   菜单：app/src/main/res/menu/menu_download.xml（仅 delete 一项）。
 *
 * 方法名映射（已纠正 2026-12-08 桩里的两处错误，均以 dex 的 @Override 标注为准）：
 *   M() = getBinding() —— override BaseActivity（dex P3.b 声明 abstract M(): q2.a，
 *     q2.a 即 androidx.viewbinding.ViewBinding）。此处按仓库惯例写成
 *     ActivityDownloadBinding.inflate(getLayoutInflater())（上游 HistoryActivity 同款写法；
 *     dex 原文是手写 inflate + 逐个 findViewById 的绑定构造，等价）。
 *   O(Bundle) = initView(Bundle) —— override BaseActivity。
 *   N() = initEvent() —— 桩里曾标“用途未知”，错。dex 里 N() 带 @Override P3.b，
 *     BaseActivity（dex P3.b）只有 N() 这一个无参模板方法，onCreate() 末尾调它；
 *     方法体是延迟 1 秒注册下载监听，符合 initEvent 的位置。
 *   q() = onBackPressed()，但仓库的 BaseActivity（上游锚点 0848ae16 原文）把返回键
 *     改走 OnBackPressedDispatcher → onBackInvoked()，dex 的 BaseActivity 没有这套
 *     分发（dex 里直接调 onBackPressed），所以此处按仓库惯例写成 onBackInvoked()，
 *     逻辑与 dex 的 q() 逐行相同（删除模式下先退出删除模式，否则 finish）。
 *     桩里曾把 q() 标成 initEvent()，错，已纠正。
 *   J(Toolbar) = setSupportActionBar(Toolbar) 的 override（HistoryActivity / KeepActivity 同款）。
 *   S(Y4.c) —— 原名未知，保留混淆名。下载状态回调入口：DownloadListener 的各回调
 *     都经它把新状态 post 到主线程，刷新 Adapter 里对应的 VideoTaskItem。
 *   onCreateOptionsMenu / onOptionsItemSelected / onDestroy —— 未混淆，原名即是。
 *
 * 字段（混淆名原样保留）：
 *   f12506Q —— public static final int = 0，dex 各回调里有对它的无意义读取（R8 残留），无实际用途。
 *   f12507M —— ActivityDownloadBinding（dex 类型 g6.c，即该布局的绑定类）。
 *   f12508N —— DownloadAdapter（dex 类型 adapter.n，见 ui/adapter/DownloadAdapter.java）。
 *   f12509O —— long，上次上报下载进度通知的时间戳（节流用，间隔 > 1000ms 才上报一次）。
 *   f12510P —— DownloadListener（dex 类型 O3.c，继承下载库的监听基类 U4.f；
 *     O3.* 是 R8 生成的合成类，此处按源码还原成匿名 DownloadListener 实现）。
 *
 * 下载引擎：第三方库 JeffMony VideoDownloader（com.github.JeffMony:VideoDownloader，
 *   5.8.0，JitPack）。已接入：gradle/libs.versions.toml（videodownloader = "5.8.0"）
 *   + app/build.gradle（mobileImplementation libs.videodownloader，手机版独有；
 *   leanback dex 里根本没有该库）。类名 VideoDownloadManager / VideoTaskItem /
 *   DownloadListener / VideoTaskState 已由 dex 逐项核对：toString "VideoTaskItem"、
 *   日志 tag "video_downloader"、状态常量 -1/0/1/2/3/5/6/7 与 5.8.0 的
 *   VideoTaskState 完全一致。包名已按 5.8.0 修正：
 *   VideoTaskItem / VideoTaskState 在 com.jeffmony.downloader.model，
 *   DownloadListener / IDownloadInfosCallback 在 com.jeffmony.downloader.listener。
 *   版本选择证据与完整 API 核对表见 JADX-FULL-DECOMPILE.md §9：
 *   dex 与 5.6–5.8 的公开 API 一致（isPendingTask 覆盖 PENDING||PREPARE 证明
 *   >= 5.6.0）；但 dex 的库是改过/内联过的版本——VideoTaskItem 字段公开、无 getter、
 *   3 参构造器、dispatchDownloadInfos 直接调本类 S()——没有任何 tag 的原版源码
 *   是这样，属 R8 内联 + 本地改动，不能当作选版依据；恢复时一律按 5.8.0 公开 API 写。
 *
 * 仍缺什么（TODO）：
 *   1. （已解决 2026-12-08）依赖已接入，见上。
 *   2. （已解决 2026-12-08）VideoTaskItem 构造器：dex 的 3 参
 *      new VideoTaskItem(url, vodName, "default") 是 R8 把 coverUrl 内联成 ""
 *      后删参的结果；5.8.0 公开构造器是 4 参 (url, coverUrl, title, groupName)，
 *      initView() 已按此写：coverUrl=""，title=vodName，groupName="default"
 *      （下载分组名）。
 *   3. （已解决 2026-12-08）initEvent() 的 UI 监听表注册 + Handler 消息 100：
 *      公开 API 等价写法是 fetchDownloadItems(this)（initEvent）+
 *      removeDownloadInfosCallback(this)（onDestroy），并实现
 *      IDownloadInfosCallback.onDownloadInfos()；dex 改过版的 dispatch 是直接
 *      调本类 S()，公开版走回调接口，行为已逐项对齐。
 *   4. （已解决 2026-12-08）“删除全部”：公开 API 等价写法是
 *      VideoDownloadManager.getInstance().deleteAllVideoFiles()，与 dex 的
 *      清缓存目录 + 清两张表 + Handler 101 逐项相同。
 *   5. 启动入口未知：全 dex 检索没有任何类显式 startActivity 到本类
 *      （只有本类与 DownloadAdapter 引用它）。详情页的 detail_download 入口
 *      （R.string.detail_download="Download"）在 dex 里没有引用点，
 *      可能是通过字符串/反射启动，或入口代码在未反编译的 44 个错误类里。
 *   6. dex 的 DownloadActivity 还实现了一个空标记接口 W4.a（无任何方法），原名未知，
 *      此处略去，无行为影响。
 *   7. dex initView() 里有一句对 DownloadService.f12499i 的无意义读取（死代码），已略去。
 *
 * 反编译可信度：方法体完整还原（10/10）。其中 6 个方法不依赖下载库、
 *   可直接采用；4 处依赖库内部行为的调用（上列已解决的 4 项）已按 5.8.0 公开 API
 *   写出；Adapter 里的暂停/开始/删文件亦已按公开 API 写出（见 DownloadAdapter.java）。
 */
package com.fongmi.android.tv.ui.activity;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;

import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.fongmi.android.tv.App;
import com.fongmi.android.tv.R;
import com.fongmi.android.tv.bean.Download;
import com.fongmi.android.tv.databinding.ActivityDownloadBinding;
import com.fongmi.android.tv.service.DownloadService;
import com.fongmi.android.tv.ui.adapter.DownloadAdapter;
import com.fongmi.android.tv.ui.base.BaseActivity;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.appbar.MaterialToolbar;
import com.jeffmony.downloader.VideoDownloadManager;
import com.jeffmony.downloader.listener.DownloadListener;
import com.jeffmony.downloader.listener.IDownloadInfosCallback;
import com.jeffmony.downloader.model.VideoTaskItem;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class DownloadActivity extends BaseActivity implements IDownloadInfosCallback {

    // JADX 字段：f12506Q，public static final int = 0，无实际用途（见文件头）。
    public static final int f12506Q = 0;

    // JADX 字段：f12507M，类型 g6.c，即 ActivityDownloadBinding。
    private ActivityDownloadBinding f12507M;

    // JADX 字段：f12508N，类型 adapter.n，即 DownloadAdapter。
    private DownloadAdapter f12508N;

    // JADX 字段：f12509O，long，上次上报进度通知的时间戳（毫秒）。
    private long f12509O;

    // JADX 字段：f12510P，类型 O3.c，即 DownloadListener（见文件头）。
    private final DownloadListener f12510P = new DownloadListener() {

        @Override
        public void onDownloadDefault(VideoTaskItem item) {
            Log.d("DownloadActivity", "onDownloadDefault: " + item);
            S(item);
        }

        @Override
        public void onDownloadError(VideoTaskItem item) {
            Log.d("DownloadActivity", "onDownloadError: " + item.getUrl());
            S(item);
        }

        @Override
        public void onDownloadPause(VideoTaskItem item) {
            Log.d("DownloadActivity", "onDownloadPause: " + item.getUrl());
            S(item);
        }

        @Override
        public void onDownloadPending(VideoTaskItem item) {
            Log.d("DownloadActivity", "onDownloadPending: " + item);
            S(item);
        }

        @Override
        public void onDownloadPrepare(VideoTaskItem item) {
            Log.d("DownloadActivity", "onDownloadPrepare: " + item);
            S(item);
        }

        @Override
        public void onDownloadProgress(VideoTaskItem item) {
            long now = System.currentTimeMillis();
            if (now - f12509O > 1000) {
                Log.d("DownloadActivity", "onDownloadProgress: " + new DecimalFormat("###.00").format(item.getPercent()) + "%"
                        + ", curTs=" + item.getCurTs() + ", totalTs=" + item.getTotalTs());
                S(item);
                f12509O = now;
                DownloadService.b((int) item.getPercent(), item.getUrl(), item.getTitle());
            }
        }

        @Override
        public void onDownloadStart(VideoTaskItem item) {
            Log.d("DownloadActivity", "onDownloadStart: " + item);
            S(item);
        }

        @Override
        public void onDownloadSuccess(VideoTaskItem item) {
            Log.d("DownloadActivity", "onDownloadSuccess: " + item);
            S(item);
            DownloadService.b(100, item.getUrl(), item.getTitle());
        }
    };

    // JADX 方法：J(Toolbar) = setSupportActionBar(Toolbar) 的 override。
    @Override
    public void setSupportActionBar(@Nullable Toolbar toolbar) {
        super.setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
    }

    // JADX 方法：M() = getBinding()。
    @Override
    protected ActivityDownloadBinding getBinding() {
        return f12507M = ActivityDownloadBinding.inflate(getLayoutInflater());
    }

    // JADX 方法：N() = initEvent()。延迟 1 秒注册全局下载监听。
    // dex 除了 setGlobalDownloadListener(f12510P)，还把本 Activity 加进 manager
    // 内部的 UI 监听表 f7240s 并向 Handler 发 what=100（取数据库里的已有任务推给界面）。
    // 公开 API 的等价写法：fetchDownloadItems(this) —— 库把本 Activity 登记进
    // mDownloadInfoCallbacks 并发 MSG_FETCH_DOWNLOAD_INFO（= 100），随后
    // dispatchDownloadInfos() 从 video_download_info.db 读出任务并回调
    // onDownloadInfos()；行为与 dex 一致（见下 onDownloadInfos）。
    // 注意：dex 里的库是改过的版本，其 dispatch 直接把元素强转成 DownloadActivity
    // 调 S()（见 JADX-FULL-DECOMPILE.md §9），公开版 5.8.0 走 IDownloadInfosCallback
    // 接口，此处按公开 API 写。
    @Override
    protected void initEvent() {
        App.post(() -> {
            VideoDownloadManager.getInstance().setGlobalDownloadListener(f12510P);
            VideoDownloadManager.getInstance().fetchDownloadItems(this);
        }, 1000);
    }

    // JADX 方法：O(Bundle) = initView(Bundle)。
    @Override
    protected void initView(Bundle savedInstanceState) {
        setSupportActionBar((MaterialToolbar) f12507M.toolbar);
        Intent intent = new Intent(App.get(), DownloadService.class);
        if (Build.VERSION.SDK_INT >= 26) {
            ContextCompat.startForegroundService(App.get(), intent);
        } else {
            App.get().startService(intent);
        }
        f12507M.recycler.setHasFixedSize(true);
        f12507M.recycler.setLayoutManager(new LinearLayoutManager(this));
        DownloadAdapter adapter = new DownloadAdapter(this);
        f12508N = adapter;
        f12507M.recycler.setAdapter(adapter);
        List<Download> list = Download.get();
        adapter.f12670e.clear();
        adapter.f12670e.addAll(list);
        ArrayList<VideoTaskItem> items = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            // VideoTaskItem 4 参构造器（5.8.0）：(url, coverUrl, title, groupName)。
            // dex 是 R8 处理过的 3 参形式 new VideoTaskItem(url, vodName, "default")，
            // coverUrl 被内联成 "" 后参数被删（见 JADX-FULL-DECOMPILE.md §9）；
            // 此处按 5.8.0 公开 API 补回 coverUrl=""。第三参在 dex 里是 vodName
            // （视频标题 = title），第四参 "default" 是 groupName（下载分组名）。
            items.add(new VideoTaskItem(list.get(i).getUrl(), "", list.get(i).getVodName(), "default"));
        }
        adapter.f.clear();
        adapter.f.addAll(items);
        adapter.notifyDataSetChanged();
    }

    // JADX 方法：S(Y4.c)，原名未知，保留混淆名。下载状态回调入口：把变化的任务
    // 同步回 Adapter 的任务列表并刷新（主线程）。
    public void S(VideoTaskItem item) {
        App.post(() -> {
            for (int i = 0; i < f12508N.f.size(); i++) {
                VideoTaskItem old = f12508N.f.get(i);
                if (old.equals(item)) {
                    f12508N.f.set(i, item);
                    f12508N.notifyDataSetChanged();
                }
            }
        });
    }

    // IDownloadInfosCallback：库取回数据库里的已有任务后回调（fetchDownloadItems
    // 触发，见 initEvent）。dex 里改过的库是直接调本类的 S(item) 再调
    // DownloadService.b(progress, url, title)；公开版 5.8.0 的 dispatch 是调
    // 本回调，行为逐项对齐：每个任务先 S(item) 同步到 Adapter，再上报进度通知。
    // 本回调跑在库的工作线程上：S() 内部 App.post 到主线程，
    // DownloadService.b() 是 synchronized 静态方法，线程安全。
    @Override
    public void onDownloadInfos(List<VideoTaskItem> taskItems) {
        if (taskItems == null) return;
        for (VideoTaskItem item : taskItems) {
            S(item);
            DownloadService.b((int) item.getPercent(), item.getUrl(), item.getTitle());
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_download, menu);
        return true;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        App.get().stopService(new Intent(App.get(), DownloadService.class));
        // 与 initEvent() 的 fetchDownloadItems(this) 配对：把本 Activity 从库的
        // mDownloadInfoCallbacks 登记表里移除；dex 原文是 f7240s.remove(this)。
        VideoDownloadManager.getInstance().removeDownloadInfosCallback(this);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackInvoked();
        } else if (item.getItemId() == R.id.delete) {
            if (f12508N.isDelete()) {
                new MaterialAlertDialogBuilder(this)
                        .setTitle(R.string.dialog_delete_record)
                        .setMessage(R.string.dialog_delete_download)
                        .setNegativeButton(R.string.dialog_negative, null)
                        .setPositiveButton(R.string.dialog_positive, (dialog, which) -> {
                            f12508N.f12670e.clear();
                            f12508N.f.clear();
                            Download.clear();
                            // dex O3.b case 0：清下载引擎缓存目录（getExternalFilesDir
                            // ("Video")/Download）+ manager 内部两张表 + Handler 发
                            // what=101（删数据库记录）。公开 API 等价写法就是
                            // deleteAllVideoFiles()，5.8.0 里它逐项做同样的事：
                            // clearVideoCacheDir()（同一目录）+ 两张 map clear()
                            // + 发 MSG_DELETE_ALL_FILES（= 101）清库。
                            VideoDownloadManager.getInstance().deleteAllVideoFiles();
                            f12508N.setDelete(false);
                            f12508N.notifyDataSetChanged();
                            Download.clear(); // dex 原文调了两次，第二次冗余，原样保留
                        }).show();
            } else if (f12508N.getItemCount() > 0) {
                f12508N.setDelete(true);
            }
        }
        return super.onOptionsItemSelected(item);
    }

    // JADX 方法：q() = onBackPressed()（dex 的 BaseActivity 没有返回分发器）。
    // 仓库的 BaseActivity 用 onBackInvoked()，逻辑与 dex 的 q() 逐行相同。
    @Override
    protected void onBackInvoked() {
        if (f12508N.isDelete()) f12508N.setDelete(false);
        else super.onBackInvoked();
    }
}
