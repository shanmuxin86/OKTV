/*
 * DownloadAdapter — OKTV 5.1.6 稳定分支，手机版独有（leanback APK 里没有此类）。
 * 上游 5.1.6 全树无此文件。
 *
 * 来源：5.1.6 手机版 APK（SHA256 76fdb7edfc46cab43a3d6ead66822f97be2e6b06cf15e5bf200395360d372d17）
 *   经 JADX 0.8.0 全量反编译：
 *   ~/workspace/rea-apk/jadx/mobile/sources/com/fongmi/android/tv/ui/adapter/C0571n.java
 *   （dex 类名 com.fongmi.android.tv.ui.adapter.n，即本文件；jadx 因大小写不敏感
 *   文件系统改名为 C0571n）与 C0570m.java（ViewHolder，dex 类名 adapter.m）。
 *   方法体完整还原，无 JADX 错误（mobile.log 里无本类报错）。
 *   列表项布局：app/src/main/res/layout/adapter_download.xml
 *   （80dp 行：image / name / progress / remark / size / delete 覆盖层）。
 *
 * 类名：DownloadAdapter 是按用途推断的还原名（dex 只有混淆名 n；DownloadActivity
 *   的字段注释与本类的用途一致，高置信），不是 dex 原名。
 * 方法名：a/i/j/n/d/f/g 是 RecyclerView.Adapter 的 override，
 *   原名由基类方法逐项证明（dex 的 J.java：d()=notifyDataSetChanged、
 *   f(int)=notifyItemRangeChanged(0, count)、g(int)=notifyItemRemoved(position)），
 *   故写回真名。o(boolean) 写回 setDelete(boolean)：同 HistoryAdapter.setDelete
 *   （同样先改标记再 notifyItemRangeChanged(0, getItemCount())），高置信。
 *   ViewHolder：dex 是独立类 adapter.m，此处按仓库惯例（HistoryAdapter）
 *   写成内部类；绑定类 dex 是混淆名 androidx.appcompat.widget.m1，
 *   此处用编译期生成的 AdapterDownloadBinding。
 *
 * 字段（混淆名原样保留）：
 *   f12669d —— 所属 DownloadActivity；f12670e —— Download 记录列表；
 *   f —— 与 f12670e 一一对应的 VideoTaskItem 任务列表；
 *   f12671g —— 是否处于删除模式（长按切换，删除模式下整项盖删除按钮）。
 *
 * 状态常量用 JeffMony VideoDownloader 的 VideoTaskState（5.8.0 已核对，
 *   与 dex 的整数分支完全一致：-1 PENDING、0 DEFAULT、1 PREPARE、2 START、
 *   3 DOWNLOADING、5 SUCCESS、6 ERROR、7 PAUSE）。包名已按 5.8.0 修正：
 *   VideoTaskItem / VideoTaskState 在 com.jeffmony.downloader.model。
 *   getter 名已逐项核对 5.8.0：getUrl/getTitle/getPercent/getSpeed/getTaskState/
 *   getDownloadSize/getTotalSize/getCurTs/getTotalTs 均存在；dex 的 getLocalFile()
 *   在 5.8.0 里叫 getFilePath()，已改。完整核对表见 JADX-FULL-DECOMPILE.md §9。
 *
 * 仍缺什么（TODO）：
 *   1. （已解决 2026-12-08）依赖已接入（5.8.0，mobileImplementation），
 *      包名与 getter 已按 5.8.0 逐项核对，见上。
 *   2. onBindViewHolder() 末尾 dex 有一句：
 *      if (任务是 PENDING/PREPARE 且不在下载队列里) manager.d(任务);
 *      manager.d() 的 dex 体是把任务置为 PAUSE 并取消在跑的任务，
 *      在“绑定列表项”时暂停一个未入队的待下载任务，意图不明（可能是防野任务自启），
 *      且涉及库内部的 DownloadQueue。5.8.0 的 VideoDownloadQueue.contains() 虽
 *      是 public，但队列实例是 manager 的私有字段、无 getter，外部拿不到，
 *      故这句仍无法按公开 API 写出，只记在这里，未写成代码。
 *      （pause 本身有公开写法，见点击分支；缺的是“是否在队列里”这个判断。）
 *   3. （已解决 2026-12-08）点击已下载完成（SUCCESS）的任务：dex 调
 *      VideoActivity.c1(activity, "push_agent", localFile, vodName, vodPic,
 *      null, false, true) 播放本地文件。c1 已恢复为 VideoActivity.start(...)
 *      的 8 参重载（..., boolean collect, boolean download），第 8 参是
 *      download 布尔（putExtra("download", true)，见 JADX-FULL-DECOMPILE.md §8）。
 *      本行已按 5.8.0 把 getLocalFile() 改成 getFilePath()。
 *   4. （已解决 2026-12-08，带 1 处差别）点击未开始（DEFAULT）/暂停（PAUSE）/
 *      失败（ERROR）的任务：dex 的 manager.h(任务, 请求头 Map) = 5.8.0 的
 *      startDownload(item, headers)，请求头由 parseHeaders() 从
 *      Download.getHeader() 的 JSON 解析（dex 的 I7.g 解析就是 Gson）。
 *      差别：dex 的 h() 先做入队 + 置 PENDING + 发 MSG_DOWNLOAD_PENDING（=1）
 *      再走解析；5.8.0 里这段前奏只在 1 参 startDownload(item) 里，2 参重载
 *      直接走解析，故无 onDownloadPending 回调、任务不进队列并发计数。
 *   5. （已解决 2026-12-08，带 1 处差别）点击正在下载（START/DOWNLOADING）
 *      或待定（PENDING/PREPARE）的任务：dex 的 manager.d(任务) = 5.8.0 的
 *      pauseDownloadTask(item) + PENDING/PREPARE 时本地先置 PAUSE 并刷新本行。
 *      差别：5.8.0 的 pauseDownloadTask 只做队列移除 + 暂停在跑任务（在跑任务的
 *      onTaskPaused 会置 PAUSE 并发消息 5）；PENDING/PREPARE 且未在跑时它不置
 *      状态也不发回调，故按 dex 在应用层先置状态，界面结果与 dex 一致。
 *   6. （已解决 2026-12-08）删除模式下点某项删记录：dex 的删磁盘文件 + 清
 *      manager 内部表 + Handler 消息 0 = 5.8.0 的 deleteVideoTask(item, true)，
 *      逐项对齐（删文件路径、清表、发 MSG_DOWNLOAD_DEFAULT=0）。
 *
 * 反编译可信度：列表渲染（onBindViewHolder 的全部状态分支）完整还原；
 *   点击/长按的分支结构完整还原，其中库调用除 TODO 2（队列成员判断无公开 API）
 *   外，均已按 5.8.0 公开 API 写出；TODO 3 已解决（2026-12-08）：c1 已恢复为
 *   VideoActivity.start(..., collect, download) 8 参重载，本文件已通过静态核对。
 */
package com.fongmi.android.tv.ui.adapter;

import android.app.Activity;
import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.fongmi.android.tv.R;
import com.fongmi.android.tv.bean.Download;
import com.fongmi.android.tv.databinding.AdapterDownloadBinding;
import com.fongmi.android.tv.ui.activity.DownloadActivity;
import com.fongmi.android.tv.ui.activity.VideoActivity;
import com.fongmi.android.tv.utils.FileUtil;
import com.fongmi.android.tv.utils.ImgUtil;
import com.fongmi.android.tv.utils.ResUtil;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.jeffmony.downloader.VideoDownloadManager;
import com.jeffmony.downloader.model.VideoTaskItem;
import com.jeffmony.downloader.model.VideoTaskState;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class DownloadAdapter extends RecyclerView.Adapter<DownloadAdapter.ViewHolder> {

    // JADX 字段：f12669d，所属 DownloadActivity。
    private final DownloadActivity f12669d;

    // JADX 字段：f12670e，Download 记录列表（与 f 一一对应）。
    public final ArrayList<Download> f12670e = new ArrayList<>();

    // JADX 字段：f，VideoTaskItem 任务列表（与 f12670e 一一对应）。
    public final ArrayList<VideoTaskItem> f = new ArrayList<>();

    // JADX 字段：f12671g，是否处于删除模式。
    private boolean f12671g;

    public DownloadAdapter(DownloadActivity activity) {
        this.f12669d = activity;
    }

    public boolean isDelete() {
        return f12671g;
    }

    // JADX 方法：o(boolean) = setDelete(boolean)（见文件头）。
    public void setDelete(boolean delete) {
        this.f12671g = delete;
        notifyItemRangeChanged(0, getItemCount());
    }

    @Override
    public int getItemCount() {
        return f12670e.size();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        AdapterDownloadBinding binding = AdapterDownloadBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Download download = f12670e.get(position);
        VideoTaskItem item = f.get(position);
        long totalSize = item.getTotalSize();
        String totalText = totalSize > 0 ? FileUtil.byteCountToDisplaySize(totalSize) : "";
        long downloadSize = item.getDownloadSize();
        String downloadText = downloadSize > 0 ? FileUtil.byteCountToDisplaySize(downloadSize) : "";
        String sizeText = downloadText;
        if (!totalText.isEmpty()) sizeText = sizeText + "/" + totalText;
        holder.binding.name.setText(download.getVodName());
        holder.binding.delete.setVisibility(!f12671g ? View.GONE : View.VISIBLE);
        holder.binding.size.setText(sizeText);
        ImgUtil.load(download.getVodName(), download.getVodPic(), holder.binding.image, true);
        int state = item.getTaskState();
        if (state == VideoTaskState.PENDING || state == VideoTaskState.PREPARE) {
            holder.binding.remark.setText(ResUtil.getString(R.string.download_prepare));
            holder.binding.progress.setVisibility(View.INVISIBLE);
        } else if (state == VideoTaskState.START || state == VideoTaskState.DOWNLOADING) {
            holder.binding.progress.setProgress((int) item.getPercent());
            holder.binding.remark.setText(FileUtil.byteCountToDisplaySize((long) item.getSpeed()) + "/s");
            holder.binding.progress.setVisibility(View.VISIBLE);
        } else if (state == VideoTaskState.SUCCESS) {
            holder.binding.progress.setProgress(100);
            holder.binding.remark.setText(ResUtil.getString(R.string.download_downloaded));
            holder.binding.size.setText(FileUtil.byteCountToDisplaySize(item.getDownloadSize()));
            holder.binding.progress.setVisibility(View.INVISIBLE);
        } else if (state == VideoTaskState.ERROR) {
            holder.binding.progress.setProgress((int) item.getPercent());
            holder.binding.remark.setText(ResUtil.getString(R.string.download_error));
            holder.binding.progress.setVisibility(View.VISIBLE);
        } else if (state == VideoTaskState.PAUSE) {
            holder.binding.progress.setProgress((int) item.getPercent());
            holder.binding.remark.setText(ResUtil.getString(R.string.download_paused));
            holder.binding.progress.setVisibility(View.VISIBLE);
        } else {
            holder.binding.remark.setText(ResUtil.getString(R.string.download_not));
            holder.binding.progress.setVisibility(View.INVISIBLE);
        }
        // TODO 2：dex 在此处还有一句“任务是 PENDING/PREPARE 且不在下载队列里时调
        // manager.d(任务)”；5.8.0 的 VideoDownloadQueue.contains() 虽是 public，
        // 但队列实例是 manager 私有字段、无 getter，外部拿不到，故仍未写，见文件头。
        holder.binding.getRoot().setOnLongClickListener(view -> {
            setDelete(!f12671g);
            return true;
        });
        holder.binding.getRoot().setOnClickListener(view -> {
            if (!f12671g) {
                if (state == VideoTaskState.SUCCESS) {
                    // dex 调 VideoActivity.c1(activity, "push_agent", localFile,
                    // vodName, vodPic, null, false, true) 播放本地文件；c1 已恢复为
                    // VideoActivity.start(..., collect, download) 8 参重载
                    // （第 8 参 download=true，见 JADX-FULL-DECOMPILE.md §8）。
                    VideoActivity.start(f12669d, "push_agent", item.getFilePath(), download.getVodName(), download.getVodPic(), null, false, true);
                    return;
                }
                if (state == VideoTaskState.DEFAULT) {
                    // dex 调 manager.h(任务, 请求头 Map) 开始下载；5.8.0 公开 API
                    // 最接近的写法是 startDownload(item, headers)，请求头由
                    // parseHeaders() 从 Download.getHeader() 的 JSON 解析（dex 的
                    // I7.g.G(I7.g.w(header)) 就是 Gson 解析 JSON 对象成 Map）。
                    // 差别（已核对，如实记录）：dex 的 h() 先做入队 + 置 PENDING +
                    // 发 MSG_DOWNLOAD_PENDING（=1）再走解析流程；5.8.0 里这段前奏
                    // 只在 1 参 startDownload(item) 里，而 2 参重载直接走解析，
                    // 故此处没有 onDownloadPending 回调、任务也不进队列的并发计数；
                    // 解析/开始流程本身与 dex 一致（PREPARE/START/PROGRESS 回调照常）。
                    VideoDownloadManager.getInstance().startDownload(item, parseHeaders(download.getHeader()));
                    return;
                }
                if (state == VideoTaskState.DOWNLOADING || state == VideoTaskState.PENDING || state == VideoTaskState.PREPARE) {
                    // dex 的条件是 state == 3 || item.b()，其中 b() 即
                    // isPendingTask()（state == -1 || state == 1，5.8.0 同名方法）；
                    // dex 调 manager.d(任务)：队列移除 + 若 PENDING/PREPARE 则置
                    // PAUSE + 发 MSG_DOWNLOAD_PAUSE（=5）+ 暂停在跑任务。
                    // 5.8.0 的 pauseDownloadTask(item) 只做了队列移除 + 暂停在跑任务
                    // （在跑任务的 onTaskPaused 会置 PAUSE 并发消息 5）；PENDING/
                    // PREPARE 且未在跑时它不置状态也不发回调，故此处按 dex 把状态
                    // 先置为 PAUSE 并刷新本行，与 dex 发消息 5 后 onDownloadPause
                    // → S(item) 刷新的界面结果一致。START（2）不在此分支，与 dex 一致。
                    if (state == VideoTaskState.PENDING || state == VideoTaskState.PREPARE) {
                        item.setTaskState(VideoTaskState.PAUSE);
                        notifyItemChanged(position);
                    }
                    VideoDownloadManager.getInstance().pauseDownloadTask(item);
                    return;
                }
                if (state == VideoTaskState.PAUSE || state == VideoTaskState.ERROR) {
                    // 同 DEFAULT 分支，dex 调 manager.h(任务, 请求头 Map)。
                    VideoDownloadManager.getInstance().startDownload(item, parseHeaders(download.getHeader()));
                    return;
                }
                return;
            }
            Download deleted = download.delete();
            int index = f12670e.indexOf(deleted);
            if (index != -1) {
                Download.delete(deleted);
                f12670e.remove(index);
                // dex 调库内部方法删磁盘文件、清 manager 内部表、发 Handler 消息
                // （what=0）；5.8.0 公开 API 等价写法是 deleteVideoTask(item, true)：
                // 内部先 pause，再按配置目录 + 清理后文件名删文件（与 dex 的
                // K2.a 配置 + p006a5 文件工具同一路径），再清两张表并 reset()，
                // 最后发 MSG_DOWNLOAD_DEFAULT（= 0）。逐项对齐。
                VideoDownloadManager.getInstance().deleteVideoTask(item, true);
                f.remove(index);
                notifyItemRemoved(index);
            }
            if (f12670e.size() > 0) return;
            setDelete(false);
        });
    }

    // 还原 dex 的请求头解析：I7.g.G(I7.g.w(header)) = Gson 把 header JSON 字符串
    // 解析成 JsonObject 再转 HashMap<String, String>。header 为空/非法时返回 null，
    // startDownload(item, null) 与 5.8.0 内部“无请求头”的分支一致。
    // Gson 经 :catvod（api）已在 classpath 上。
    private static Map<String, String> parseHeaders(String header) {
        if (TextUtils.isEmpty(header)) return null;
        try {
            JsonObject object = JsonParser.parseString(header).getAsJsonObject();
            Map<String, String> headers = new HashMap<>();
            for (String key : object.keySet()) {
                headers.put(key, object.get(key).getAsString());
            }
            return headers;
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public void onViewRecycled(@NonNull ViewHolder holder) {
        Context context = holder.binding.image.getContext();
        if (context instanceof Activity) {
            Activity activity = (Activity) context;
            if (activity.isDestroyed() || activity.isFinishing()) return;
        }
        Glide.with(holder.binding.image).clear(holder.binding.image);
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        private final AdapterDownloadBinding binding;

        ViewHolder(@NonNull AdapterDownloadBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
