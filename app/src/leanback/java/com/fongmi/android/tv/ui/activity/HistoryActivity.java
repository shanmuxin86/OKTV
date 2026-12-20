/*
 * HistoryActivity（leanback 电视版）—— OKTV 5.1.6 稳定分支独有，上游 5.1.6 全树无此文件。
 * 上游 leanback 没有 HistoryActivity（只有 mobile 版）；leanback manifest 已声明
 * .ui.activity.HistoryActivity，见 app/src/leanback/AndroidManifest.xml:158-163。
 *
 * 来源：5.1.6 电视版 APK（SHA256 72f3c129…，leanback-arm64_v8a）经 JADX 0.8.0
 *   全量反编译（2026-12-08），证据：
 *   ~/workspace/rea-apk/jadx/leanback/sources/com/fongmi/android/tv/ui/activity/HistoryActivity.java
 *   （125 行；J()/K()/L()/R()/onDestroy()/onRefreshEvent()/s()，无 start()，无菜单方法）
 *   布局（apktool 解码原文，2026-12-09 已恢复进项目 leanback res）：
 *   ~/workspace/rea-apk/variants/leanback-arm64_v8a/apktool-decoded/res/layout/activity_history.xml
 *   含 toolbar / delete / progressLayout / recycler 四个 id，与 dex J() 一致。
 *
 * 与手机版上游原文（app/src/mobile/java/.../HistoryActivity.java）的逐项核对：
 *   相同：列表用 HistoryAdapter + GridLayoutManager + History.get() 加载；
 *     删除按钮逻辑（见 onDelete，与手机版 onDelete() 同构：已删模式弹确认框
 *     dialog_delete_record/dialog_delete_history，确认后 mAdapter.clear()；
 *     否则进删除模式）；返回键先退删除模式再退出（见 onBackInvoked）。
 *   不同：
 *     1. 无 static start(Activity)（dex 无此方法；启动方未核查，可能由调用方
 *        直接 new Intent，待查）。
 *     2. 无 onCreateOptionsMenu/onOptionsItemSelected、无 onSync()（电视版布局
 *        没有菜单与同步按钮；dex 无对应方法）。
 *     3. 不实现 HistoryAdapter.OnClickListener（dex 类声明只有 extends M3.b，
 *        无 implements）。点击/删除处理在 Adapter 内部：dex 合并 Adapter q
 *        （R8 把 leanback 的 HistoryAdapter 与 KeepAdapter 合并为同一类，
 *        构造 q(HistoryActivity)/q(KeepActivity) 以标志位区分）+ Q3.a case 19：
 *        非删除模式点按 → VideoActivity.start(siteKey, vodId, vodName, vodPic)，
 *        删除模式点按 → item.delete()；与手机版 onItemClick/onItemDelete 行为等价。
 *        因此本文件不写 onItemClick/onItemDelete/onLongClick；将来若 leanback
 *        HistoryAdapter 改按 KeepAdapter 的 OnClickListener 模式实现，需从手机版
 *        原文补这三个方法（行为见上）。
 *     4. onRefreshEvent 除 HISTORY 外还响应 SIZE（dex：p122s.e.e(h.a)==2 或 ==4
 *        即 h.a==3 或 5 → R()；RefreshEvent int 映射见分报告 §3.2：3=HISTORY，
 *        5=SIZE；手机版只响应 HISTORY）。SIZE 时重载与列数变化后刷新一致。
 *     5. onDestroy() 多出 RefreshEvent.history()（dex：super.onDestroy() 后
 *        调 w3.h.a()，即 post h(3)=HISTORY；手机版 dex 与上游原文均无此方法）。
 *        语义：离开历史页后刷新首页历史行。
 *     6. getHistory() 开头先 mBinding.delete.setFocusable(false)（dex R() 首行，
 *        手机版无）；onDelete() 在列表为空且不在删除模式时把删除按钮置 GONE
 *        （dex N3.q case 10，手机版无此分支）。
 *     7. initView 不调 mAdapter.setSize(Product.getSpec(this))（dex L() 无此调用；
 *        APK 的合并 Adapter 在构造里按屏幕宽/列数自算 item 宽高）。
 *   无法判定的：delete 按钮确认框的 positive 回调 P3.d(activity, 1) 经核对即
 *     History.delete(cid) + 清空列表（= 手机版 mAdapter.clear()），已采用；
 *     start() 的缺失是否意味着调用方直接 new Intent，未核查，见“仍缺什么”。
 *
 * 方法/字段清单（dex 证据）：
 *   J() —— 高置信：getBinding()，inflate R.layout.activity_history，取
 *     delete/progressLayout/recycler/toolbar（ActivityHistoryBinding）。
 *   K() —— 高置信：initEvent()，仅 delete 按钮点按 → onDelete()
 *     （dex：new N3.q(this, 10)）。
 *   L() —— 高置信：initView()，recycler 设 hasFixedSize/itemAnimator(null)/
 *     GridLayoutManager(Product.getColumn())/Adapter/SpaceItemDecoration(列数,16)，
 *     后调 R()。
 *   R() —— 高置信：getHistory()，见方法体（以 mAdapter.setItems() 还原，
 *     与手机版 getHistory() 同构；dex 原文是手动 DiffUtil 提交，见分报告）。
 *   onDestroy() —— 高置信：见上条第 5 点。
 *   onRefreshEvent(RefreshEvent) —— 高置信：HISTORY/SIZE → getHistory()。
 *   s() —— 高置信：onBackInvoked()，见方法体。
 *   f11659N: ActivityHistoryBinding —— 高置信；f11660O: HistoryAdapter —— 高置信
 *     （dex 类型 com.fongmi.android.tv.ui.adapter.q，即合并后的 Adapter）。
 *   f11658P: static final int = 0 —— 合成常量，无意义，已略。
 *
 * 仍缺什么：
 *   1. ~~布局 activity_history.xml 尚未恢复进项目 leanback res（只在 apktool 解码目录），~~已恢复（2026-12-09，见 JADX-FULL-DECOMPILE.md §10）；
 *      ActivityHistoryBinding 编译时才能生成；selector_image 已补进 leanback res（2026-12-09）。
 *   2. ~~leanback 版 HistoryAdapter 不存在（只有 mobile 版，构造取 OnClickListener，
 *      与 dex 的 q(HistoryActivity) 构造不一致）。需新建 leanback HistoryAdapter，
 *      构造取 Activity、内部处理点击/删除（dex q + Q3.a case 19），或改按
 *      KeepAdapter 模式并给本文件补三个回调方法（二选一，待定）。~~已新建
 *      （2026-12-10，见 JADX-FULL-DECOMPILE.md §12）：选方案（a），构造取
 *      Activity、内部处理点击/删除；本文件只为此新增 setDeleteFocusable()
 *      一个包内方法，既有调用点未改。
 *   3. start(Activity) 的启动方未核查。
 */
package com.fongmi.android.tv.ui.activity;

import android.view.View;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.viewbinding.ViewBinding;

import com.fongmi.android.tv.Product;
import com.fongmi.android.tv.R;
import com.fongmi.android.tv.bean.History;
import com.fongmi.android.tv.databinding.ActivityHistoryBinding;
import com.fongmi.android.tv.event.RefreshEvent;
import com.fongmi.android.tv.ui.adapter.HistoryAdapter;
import com.fongmi.android.tv.ui.base.BaseActivity;
import com.fongmi.android.tv.ui.custom.SpaceItemDecoration;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

public class HistoryActivity extends BaseActivity {

    private ActivityHistoryBinding mBinding;
    private HistoryAdapter mAdapter;

    @Override
    protected ViewBinding getBinding() {
        return mBinding = ActivityHistoryBinding.inflate(getLayoutInflater());
    }

    @Override
    protected void initView() {
        setRecyclerView();
        getHistory();
    }

    @Override
    protected void initEvent() {
        mBinding.delete.setOnClickListener(v -> onDelete());
    }

    // OKTV: dex Q3.a case 19 删除分支 + RunnableC0558j——点按删除时先让 toolbar
    // 删除按钮失焦，删除提交完成 100ms 后再恢复可获焦；仅供 HistoryAdapter 调用。
    public void setDeleteFocusable(boolean focusable) {
        mBinding.delete.setFocusable(focusable);
    }

    private void setRecyclerView() {
        mBinding.recycler.setHasFixedSize(true);
        mBinding.recycler.setItemAnimator(null);
        mBinding.recycler.setLayoutManager(new GridLayoutManager(this, Product.getColumn()));
        mBinding.recycler.setAdapter(mAdapter = new HistoryAdapter(this));
        mBinding.recycler.addItemDecoration(new SpaceItemDecoration(Product.getColumn(), 16));
    }

    private void getHistory() {
        // dex R() 首行：刷新时先让删除按钮失焦（手机版无此行）。
        mBinding.delete.setFocusable(false);
        mAdapter.setItems(History.get(), (hasChange) -> {
            mBinding.progressLayout.showContent(true, mAdapter.getItemCount());
            if (hasChange) mBinding.recycler.scrollToPosition(0);
        });
    }

    private void onDelete() {
        if (mAdapter.isDelete()) {
            new MaterialAlertDialogBuilder(this).setTitle(R.string.dialog_delete_record).setMessage(R.string.dialog_delete_history).setNegativeButton(R.string.dialog_negative, null).setPositiveButton(R.string.dialog_positive, (dialog, which) -> mAdapter.clear()).show();
        } else if (mAdapter.getItemCount() <= 0) {
            // dex N3.q case 10：列表为空且不在删除模式时隐藏删除按钮（手机版无此分支）。
            mBinding.delete.setVisibility(View.GONE);
        } else {
            mAdapter.setDelete(true);
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onRefreshEvent(RefreshEvent event) {
        // dex：HISTORY 与 SIZE 均重载（手机版只响应 HISTORY），见文件头第 4 点。
        if (event.getType() == RefreshEvent.Type.HISTORY || event.getType() == RefreshEvent.Type.SIZE) getHistory();
    }

    @Override
    protected void onBackInvoked() {
        if (mAdapter.isDelete()) mAdapter.setDelete(false);
        else super.onBackInvoked();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // dex 独有（手机版无）：离开历史页后刷新首页历史行。
        RefreshEvent.history();
    }
}
