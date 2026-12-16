/*
 * SettingBackupActivity（leanback 电视版）—— OKTV 5.1.6 稳定分支独有，
 * 上游 5.1.6 全树无此文件（上游电视版只有 SettingActivity / SettingPlayerActivity）。
 * leanback manifest 已声明 .ui.activity.SettingBackupActivity。
 *
 * 来源：5.1.6 电视版 APK（leanback-arm64_v8a）经 JADX 0.8.0 全量反编译（2026-12-08），证据：
 *   ~/workspace/rea-apk/jadx/leanback/sources/com/fongmi/android/tv/ui/activity/SettingBackupActivity.java
 *   （451 行；J()/K()/L()；K() 的 3 个点按监听在 dex 里是同一个匿名类 E，
 *   JADX 把它内联复制了 3 份，本文件去重为一个 onRowClick(int) 方法；
 *   权限回调 Consumer F 也被复制多份，本文件去重为 onPermissionResult(boolean, int)）
 *   布局（apktool 解码原文，2026-12-09 已恢复进项目 leanback res）：
 *   ~/workspace/rea-apk/variants/leanback-arm64_v8a/apktool-decoded/res/layout/activity_setting_backup.xml
 *   3 行：backup / mode / restore，mode 带 modeText，与 dex J() 一致。
 *
 * 行→动作映射（dex K() 的 switch，case 号即行号；行名由绑定字段→布局 id 确定，
 * 绑定类 B2.e 的构造参数顺序与 J() 的 inflate 顺序一一对应）：
 *   0 mode 行 → 循环 backup_mode（int，默认 1，选项 select_backup=[Auto, Manual]），更新 modeText
 *   1 restore 行 → 先请求写存储权限（dex：com.bumptech.glide.c.g0，即
 *     PermissionUtil.requestFile，本文件已按项目等价物还原），授权后弹恢复列表框
 *     （已补，见 onRowClick case 1）
 *   2 backup 行 → 先请求写存储权限，授权后执行备份（已补，见 onRowClick case 2）
 * 注意 dex 里 backup 行与 restore 行的 Consumer 共用同一个 switch：
 *   权限回调带一个 int（restore 行传 1、backup 行传 0），0→执行备份，默认→弹恢复框。
 *
 * 方法/字段清单（dex 证据）：
 *   J() —— 高置信：getBinding()，inflate R.layout.activity_setting_backup，
 *     取 backup/mode/modeText/restore（ActivitySettingBackupBinding）。
 *   K() —— 高置信：initEvent()，3 行各设点按监听，共用一个分发（见上表）。
 *   L() —— 高置信：initView()，modeText = select_backup[Prefers.getInt("backup_mode", 1)]。
 *   f11735N: ActivitySettingBackupBinding —— 高置信。
 *   f11736O: String[] —— 高置信：select_backup，本文件改名 backupMode。
 *   f11734P: static final int = 0 —— 合成常量，无意义，已略。
 *   无 implements（dex 类声明只有 extends M3.b）。
 *
 * 仍缺什么：
 *   1. ~~布局 activity_setting_backup.xml 尚未恢复进项目 leanback res，~~已恢复（2026-12-09，见 JADX-FULL-DECOMPILE.md §10）；
 *      ActivitySettingBackupBinding 编译时才能生成，本文件目前不可编译（本布局所用 4 个 id 均已定义，无 id 缺口）。
 *   2. ~~恢复列表框（TODO）~~已补（2026-12-10）：复用 leanback RestoreDialog
 *      （上游原文，OKTV 加 width(float) 参数；本处宽 0.6f，show 后
 *      recycler.requestFocus()），回调 success → restore_success +
 *      进度框（view_progress，dex S3.n.I）+ 3000ms 后重启（App.restart，
 *      dex S3.t.f），error → restore_fail。dex D0.M(activity, 10) 的
 *      文件列表 Adapter F 即项目 RestoreAdapter（tv-*.bk.gz 列表），
 *      选择回调 v(activity, 1) 的恢复流程即 AppDatabase.restore()，
 *      均已在 RestoreDialog / AppDatabase 中，无需另写。
 *   3. ~~执行备份（TODO）~~已补（2026-12-10）：核查确认 dex
 *      S3.r.a(new S3.d(new L3.d(4), 3)) 就是项目现有的
 *      AppDatabase.backup(Callback)——App.execute() 后台执行，写
 *      tv-YYYY-MM-DD.bk.gz 到 Path.tv()，空配置调 error()、成功调
 *      success()；回调按 L3.d(4) 报 backup_success / backup_fail。
 *      原始 Backup 工具类即项目 bean/Backup.java（上游原文），已定位。
 */
package com.fongmi.android.tv.ui.activity;

import android.view.LayoutInflater;
import android.view.View;

import androidx.appcompat.app.AlertDialog;
import androidx.viewbinding.ViewBinding;

import com.fongmi.android.tv.App;
import com.fongmi.android.tv.R;
import com.fongmi.android.tv.databinding.ActivitySettingBackupBinding;
import com.fongmi.android.tv.db.AppDatabase;
import com.fongmi.android.tv.impl.Callback;
import com.fongmi.android.tv.ui.base.BaseActivity;
import com.fongmi.android.tv.ui.dialog.RestoreDialog;
import com.fongmi.android.tv.utils.Notify;
import com.fongmi.android.tv.utils.PermissionUtil;
import com.fongmi.android.tv.utils.ResUtil;
import com.github.catvod.utils.Prefers;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class SettingBackupActivity extends BaseActivity {

    private ActivitySettingBackupBinding mBinding;
    private String[] backupMode;

    @Override
    protected ViewBinding getBinding() {
        return mBinding = ActivitySettingBackupBinding.inflate(getLayoutInflater());
    }

    @Override
    protected void initView() {
        backupMode = ResUtil.getStringArray(R.array.select_backup);
        mBinding.modeText.setText(backupMode[Prefers.getInt("backup_mode", 1)]);
    }

    @Override
    protected void initEvent() {
        mBinding.mode.setOnClickListener(v -> onRowClick(0));
        mBinding.restore.setOnClickListener(v -> onRowClick(1));
        mBinding.backup.setOnClickListener(v -> onRowClick(2));
    }

    private void onRowClick(int index) {
        switch (index) {
            case 0: {
                int mode = Prefers.getInt("backup_mode", 1);
                mode = mode != backupMode.length - 1 ? mode + 1 : 0;
                Prefers.put("backup_mode", mode);
                mBinding.modeText.setText(backupMode[mode]);
                break;
            }
            case 1:
                // dex：请求写存储权限，授权后走权限回调 F(1) → 默认分支 → 弹恢复列表框。
                PermissionUtil.requestFile(this, granted -> onPermissionResult(granted, 1));
                break;
            default:
                // dex：请求写存储权限，授权后走权限回调 F(0) → case 0 → 执行备份。
                PermissionUtil.requestFile(this, granted -> onPermissionResult(granted, 0));
                break;
        }
    }

    private void onPermissionResult(boolean granted, int action) {
        if (!granted) return;
        if (action == 0) executeBackup();
        else showRestoreDialog();
    }

    private void executeBackup() {
        // OKTV 2026-12-10：执行备份。dex：S3.r.a(new S3.d(new L3.d(4), 3))，
        //   即把回调 L3.d(4) 交给 S3 任务执行器（类型 3，后台执行）；回调 a() 报
        //   R.string.backup_fail、e(String) 报 R.string.backup_success（Notify）。
        //   核查确认：这就是项目现有的 AppDatabase.backup(Callback)——内部
        //   App.execute() 后台执行，写 tv-YYYY-MM-DD.bk.gz 到 Path.tv()，配置为空
        //   时调 callback.error()，成功调 callback.success()（均 post 回主线程），
        //   与 dex 的执行体/回调一一对应；原始 Backup 工具类即 bean/Backup.java。
        //   直接调现有入口，不另写备份逻辑。
        AppDatabase.backup(new Callback() {
            @Override
            public void success() {
                Notify.show(R.string.backup_success);
            }

            @Override
            public void error() {
                Notify.show(R.string.backup_fail);
            }
        });
    }

    private void showRestoreDialog() {
        // OKTV 2026-12-10：恢复列表框。dex：new D0.M(activity, 10) 创建 dialog_restore，
        //   单列 CustomRecyclerView（binding p133t3.n）+ 文件列表 Adapter F，
        //   框宽 0.6 倍屏宽，仅列表非空时 show，show 后 recycler.requestFocus()，
        //   选择回调为 activity 内 v(activity, 1)。实现复用 leanback
        //   RestoreDialog（上游原文，OKTV 加了 width(float) 参数，默认 0.4）：
        //   宽改 0.6f；v(1) 的成功分支是报 restore_success、弹进度框、
        //   3000ms 后重启（App.restart），失败报 restore_fail。
        RestoreDialog.create(this).width(0.6f).show(new Callback() {
            @Override
            public void success() {
                Notify.show(R.string.restore_success);
                showProgressDialog();
                App.post(App::restart, 3000);
            }

            @Override
            public void error() {
                Notify.show(R.string.restore_fail);
            }
        });
    }

    // OKTV 2026-12-10：dex S3.n.I(context)：view_progress 布局的透明背景
    // AlertDialog，恢复成功后显示；3000ms 后 App.restart() 退出进程，
    // 框无需手动关闭（dex 同样只 show 不 dismiss）。
    private void showProgressDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.view_progress, null);
        AlertDialog dialog = new MaterialAlertDialogBuilder(this).setView(view).create();
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        dialog.show();
    }
}
