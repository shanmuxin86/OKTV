/*
 * leanback HistoryAdapter —— OKTV 5.1.6 稳定分支独有，上游 5.1.6 全树无此文件
 * （上游 leanback 没有 HistoryActivity，自然也没有 leanback 版 HistoryAdapter）。
 *
 * 来源：
 *   1. 电视版 APK（SHA256 72f3c129…，leanback-arm64_v8a）JADX 全量反编译的
 *      合并 Adapter q：
 *      ~/workspace/rea-apk/jadx/leanback/sources/com/fongmi/android/tv/ui/adapter/q.java
 *      R8 把 leanback 的 HistoryAdapter 与 KeepAdapter 合并为同一类 q，
 *      构造 q(HistoryActivity)/q(KeepActivity) 以标志位区分；本文件只取
 *      flag 0（History）分支，混淆名 q 不留进项目代码。
 *   2. 手机版上游原文 HistoryAdapter（app/src/mobile/.../HistoryAdapter.java）：
 *      onBindViewHolder 的字段写法、clear() 的 History.delete(cid) 均与之同构。
 *   3. 电视版上游原文 KeepAdapter（app/src/leanback/.../KeepAdapter.java）：
 *      构造里自算 item 宽高（setLayoutSize）、ViewHolder 的获焦缩放动画。
 *
 * 方案选择——（a）按 dex 合并 Adapter 的行为写（点击处理在 Adapter 内部，
 * 构造里按屏幕宽/列数自算 item 宽高，不实现 OnClickListener），未选（b）：
 * dex 的 HistoryActivity 类声明只有 extends M3.b，无 implements，且点按/删除
 * 均在 Adapter 内部（Q3.a case 19）；（b）要给 HistoryActivity 补三个回调方法，
 * 与 dex 类声明矛盾。已恢复的 HistoryActivity 本就按（a）调用本类
 * （new HistoryAdapter(this)、setItems/isDelete/setDelete/clear/getItemCount），
 * 因此（a）不需要改它的既有调用点。
 *
 * 与 dex 的逐项对应（方法体按 dex 还原）：
 *   构造 q(HistoryActivity)：flag 0；宽 = (屏宽 - (dp2px(48) +
 *     dp2px(16 * (列数 - 1)))) / 列数，高 = (int)(宽 / 0.75f)；与 KeepAdapter
 *     setLayoutSize() 同式。dex L() 不调 setSize(Product.getSpec(this))，
 *     正因宽高已在构造里自算。
 *   onBindViewHolder（dex q case 0）：name、site（+ getSiteVisible()）、
 *     remark 文本、remark 可见性（仅删除模式 GONE）、delete 图标可见性
 *     （仅删除模式 VISIBLE）、progress max/progress、ImgUtil.load(name, pic, image)。
 *     与手机版原文的两处差异均按 dex，未按手机版：
 *       - remark 可见性手机版是 delete || vodName.equals(vodRemarks) 时 GONE，
 *         电视版 dex 只有删除模式才 GONE，无 same 判断；
 *       - 手机版有 animate 字段（progress 用 setProgress(pos, animate)，
 *         setDelete 置 animate=false），电视版 dex 无此字段，
 *         progress 用单参 setProgress((int) position)，本文件亦无 animate。
 *   长按（dex R3.C case 3）：setDelete(true) + notifyItemRangeChanged +
 *     return true。手机版 onLongClick 是取反切换（setDelete(!isDelete())），
 *     电视版 dex 只进不退，按 dex。
 *   点按非删除模式（dex Q3.a case 19）：VideoActivity.start(activity,
 *     siteKey, vodId, vodName, vodPic, null)（6 参，mark 传 null）；
 *     与手机版 onItemClick 的 5 参调用行为等价。
 *   点按删除模式（dex Q3.a case 19 + RunnableC0558j）：先让 toolbar 删除按钮
 *     失焦，再 item.delete() 后从列表移除；提交回调里列表为空则退出删除模式，
 *     100ms 后恢复删除按钮可获焦。实现上复用手机版 onItemDelete 的
 *     remove(item.delete(), 回调) 写法 + HistoryActivity.setDeleteFocusable()。
 *   clear()（dex P3.d case 1）：与手机版原文同构——super.clear() +
 *     setDelete(false) + History.delete(VodConfig.getCid())。
 *   ViewHolder 获焦动画（dex o.java case 0/1，两分支相同）：与 KeepAdapter
 *     的 setFocusListener 同款（放大 1.1 倍、150ms、translationZ 10f）。
 *
 * 无法判定的：
 *   - dex Q3.a case 19 删除分支构造 RunnableC0558j 时第二个 int 参数是
 *     `objArr == true ? 1 : 0`，该 boolean 的含义在反编译里无法确定；
 *     本文件按 case 0 分支实现（空列表则退出删除模式 + 100ms 后恢复获焦），
 *     该分支覆盖两种取值的最终状态。
 *   - dex ImgUtil 调用 S3.k.d(image, name, pic, true) 的参数顺序与上游
 *     ImgUtil.load(text, url, view, vod) 不一致（mobile dex 与上游一致），
 *     疑为 JADX 反编译产物；本文件按项目 ImgUtil 的 3 参写法调用，
 *     vod=true 是 3 参重载的默认值。
 *   - dex p/r 构造里 `if (App.a()) return;` 才设获焦监听，App.a() 的含义
 *     无法确定；本文件按上游 leanback KeepAdapter 的做法无条件设置。
 *
 * item 布局：adapter_vod.xml（leanback res）。上游 leanback 版无 progress
 * 视图，APK 的电视版比上游多一个 LinearProgressIndicator（在 image 下方，
 * 与手机版布局同款），dex 的 AdapterVodBinding（t1）要求 progress 存在；
 * 本文件引用的 binding.progress 即来自该处 OKTV 增补，见该布局文件注释。
 */
package com.fongmi.android.tv.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.fongmi.android.tv.App;
import com.fongmi.android.tv.Product;
import com.fongmi.android.tv.api.config.VodConfig;
import com.fongmi.android.tv.bean.History;
import com.fongmi.android.tv.databinding.AdapterVodBinding;
import com.fongmi.android.tv.ui.activity.HistoryActivity;
import com.fongmi.android.tv.ui.activity.VideoActivity;
import com.fongmi.android.tv.utils.ImgUtil;
import com.fongmi.android.tv.utils.ResUtil;

public class HistoryAdapter extends BaseDiffAdapter<History, HistoryAdapter.ViewHolder> {

    private final HistoryActivity activity;
    private int width, height;
    private boolean delete;

    public HistoryAdapter(HistoryActivity activity) {
        this.activity = activity;
        setLayoutSize();
    }

    // OKTV: dex q(HistoryActivity) 构造 + KeepAdapter.setLayoutSize() 同式——
    // 宽 = (屏宽 - (dp2px(48) + dp2px(16 * (列数 - 1)))) / 列数，高 = (int)(宽 / 0.75f)。
    private void setLayoutSize() {
        int space = ResUtil.dp2px(48) + ResUtil.dp2px(16 * (Product.getColumn() - 1));
        int base = ResUtil.getScreenWidth() - space;
        width = base / Product.getColumn();
        height = (int) (width / 0.75f);
    }

    public boolean isDelete() {
        return delete;
    }

    public void setDelete(boolean delete) {
        this.delete = delete;
        notifyItemRangeChanged(0, getItemCount());
    }

    @Override
    public void clear() {
        super.clear();
        setDelete(false);
        History.delete(VodConfig.getCid());
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ViewHolder holder = new ViewHolder(AdapterVodBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
        holder.binding.getRoot().getLayoutParams().width = width;
        holder.binding.image.getLayoutParams().height = height;
        return holder;
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        History item = getItem(position);
        holder.binding.name.setText(item.getVodName());
        holder.binding.site.setText(item.getSiteName());
        holder.binding.site.setVisibility(item.getSiteVisible());
        holder.binding.remark.setText(item.getVodRemarks());
        // OKTV: dex q case 0——remark 仅删除模式 GONE（手机版还有 vodName.equals(vodRemarks) 时 GONE，电视版 dex 无此判断）。
        holder.binding.remark.setVisibility(delete ? View.GONE : View.VISIBLE);
        holder.binding.delete.setVisibility(delete ? View.VISIBLE : View.GONE);
        holder.binding.progress.setMax((int) item.getDuration());
        // OKTV: dex 用单参 setProgress；手机版的 animate 字段电视版 dex 没有，本文件亦无。
        holder.binding.progress.setProgress((int) item.getPosition());
        ImgUtil.load(item.getVodName(), item.getVodPic(), holder.binding.image);
        setClickListener(holder.binding.getRoot(), item);
    }

    private void setClickListener(View root, History item) {
        // OKTV: dex R3.C case 3——长按只进删除模式（不像手机版取反切换）。
        root.setOnLongClickListener(view -> {
            setDelete(true);
            return true;
        });
        root.setOnClickListener(view -> {
            if (isDelete()) onItemDelete(item);
            // OKTV: dex Q3.a case 19——VideoActivity.b1(activity, siteKey, vodId, vodName, vodPic, null)，6 参，mark 传 null。
            else VideoActivity.start(activity, item.getSiteKey(), item.getVodId(), item.getVodName(), item.getVodPic(), null);
        });
    }

    // OKTV: dex Q3.a case 19 删除分支 + RunnableC0558j——先让 toolbar 删除按钮失焦，
    // 再 item.delete() 后移除；提交回调里列表为空则退出删除模式，100ms 后恢复可获焦。
    // 移除写法复用手机版 onItemDelete 的 remove(item.delete(), 回调)。
    private void onItemDelete(History item) {
        activity.setDeleteFocusable(false);
        remove(item.delete(), () -> {
            if (getItemCount() == 0) setDelete(false);
            App.post(() -> activity.setDeleteFocusable(true), 100);
        });
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        private final AdapterVodBinding binding;

        ViewHolder(@NonNull AdapterVodBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            setFocusListener();
        }

        // OKTV: dex o.java + 上游 leanback KeepAdapter 同款获焦缩放动画。
        private void setFocusListener() {
            itemView.setOnFocusChangeListener((v, hasFocus) -> {
                if (hasFocus) {
                    v.animate().scaleX(1.1f).scaleY(1.1f).setDuration(150).start();
                    v.setTranslationZ(10f);
                    v.setSelected(true);
                } else {
                    v.animate().scaleX(1f).scaleY(1f).setDuration(150).start();
                    v.setTranslationZ(0f);
                    v.setSelected(false);
                }
            });
        }
    }
}
