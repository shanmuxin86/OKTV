/*
 * BackupFragment（mobile 手机版）—— OKTV 5.1.6 稳定分支独有，
 * 上游锚点 0848ae16 全树无此文件（上游手机版设置页只有 backup/restore
 * 两行）。2026-12-14 按 dex 恢复（见 JADX-FULL-DECOMPILE.md §19、
 * RESTORE-5.1.6.md §9.23）。
 *
 * 来源：5.1.6 手机版 APK（mobile-arm64_v8a，SHA256 76fdb7ed…）JADX 全量
 * 反编译 ~/workspace/rea-apk/jadx/mobile/sources/S3/C0276c.java（377 行；
 * extends P3.d 即 BaseFragment，q0() inflate fragment_backup，r0() 是
 * initEvent、t0() 是 initView）。3 个点击监听是同一匿名类 S3/a，JADX 把
 * switch 内联复制 3 份；绑定捕获值对 case 号逐项核对（绑定类 A2.a 构造
 * 参数顺序 root/backup/mode/modeText/restore 对回布局 id）：
 *   case 0   mode 行    → 循环 backup_mode（int，默认 1，
 *                         select_backup=[Auto, Manual]），更新 modeText
 *   case 1   restore 行 → 请求写存储权限（U3.f.w ==
 *                         PermissionUtil.requestFile(fragment, consumer)），
 *                         授权后弹恢复列表框（R3.G 即 RestoreDialog，
 *                         dialog_restore + RestoreAdapter）；回调 O3.o
 *                         case 5：成功 restore_success + 进度框
 *                         （q.I(activity) == Notify.progress）+ 3000ms
 *                         后重启（App.post + App.restart），失败
 *                         restore_fail
 *   default  backup 行  → 请求写存储权限，授权后执行备份
 *                         （U3.u.a(new U3.g(new N3.d(4), 3)) 即
 *                         AppDatabase.backup(Callback)；回调 N3.d(4)：
 *                         成功 backup_success、失败 backup_fail）
 * 布局用 main/res/layout/fragment_backup.xml（apktool 解码原文，21 行，
 * title/mode/modeText/restore/backup 与 dex q0() 取 id 一一对应，无
 * mobile 覆盖版）。与 leanback SettingBackupActivity 同构（同一套 dex
 * 逻辑的电视版），本文件按手机版 dex 证据写。
 *
 * 入口：首页分页 position 4（dex p041f5/d.I()：0=VodFragment、
 * 1=SettingFragment、2=SettingPlayerFragment、3=SettingCustomFragment、
 * 4=本页）。SettingFragment 的 backupRestore 行点击 change(4)
 * （dex S3/u case 9）；返回键在 position 4 时 change(1) 回设置页
 * （dex HomeActivity.q()）。
 *
 * 备份范围：bean/Backup.java 覆盖 site/live/keep/config/history +
 * prefers，本页 dex 无 Download 相关行/逻辑，未扩展 Backup 覆盖范围
 * （Backup 是否含 Download 仍未定，见 RESTORE-5.1.6.md）。
 */
package com.fongmi.android.tv.ui.fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.viewbinding.ViewBinding;

import com.fongmi.android.tv.App;
import com.fongmi.android.tv.R;
import com.fongmi.android.tv.databinding.FragmentBackupBinding;
import com.fongmi.android.tv.db.AppDatabase;
import com.fongmi.android.tv.impl.Callback;
import com.fongmi.android.tv.ui.base.BaseFragment;
import com.fongmi.android.tv.ui.dialog.RestoreDialog;
import com.fongmi.android.tv.utils.Notify;
import com.fongmi.android.tv.utils.PermissionUtil;
import com.fongmi.android.tv.utils.ResUtil;
import com.github.catvod.utils.Prefers;

public class BackupFragment extends BaseFragment {

    private FragmentBackupBinding mBinding;
    private String[] backupMode;

    public static BackupFragment newInstance() {
        return new BackupFragment();
    }

    @Override
    protected ViewBinding getBinding(@NonNull LayoutInflater inflater, @Nullable ViewGroup container) {
        return mBinding = FragmentBackupBinding.inflate(inflater, container, false);
    }

    @Override
    protected void initView() {
        backupMode = ResUtil.getStringArray(R.array.select_backup);
        mBinding.modeText.setText(backupMode[Prefers.getInt("backup_mode", 1)]);
    }

    @Override
    protected void initEvent() {
        mBinding.mode.setOnClickListener(this::onMode);
        mBinding.restore.setOnClickListener(this::onRestore);
        mBinding.backup.setOnClickListener(this::onBackup);
    }

    // dex S3/a case 0：循环 backup_mode 并更新 modeText。
    private void onMode(View view) {
        int mode = Prefers.getInt("backup_mode", 1);
        mode = mode == backupMode.length - 1 ? 0 : mode + 1;
        Prefers.put("backup_mode", mode);
        mBinding.modeText.setText(backupMode[mode]);
    }

    // dex S3/a case 1：请求写存储权限，授权后弹恢复列表框。
    private void onRestore(View view) {
        PermissionUtil.requestFile(this, granted -> {
            if (granted) showRestoreDialog();
        });
    }

    // dex S3/a default：请求写存储权限，授权后执行备份。
    private void onBackup(View view) {
        PermissionUtil.requestFile(this, granted -> {
            if (granted) executeBackup();
        });
    }

    private void executeBackup() {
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
        // dex 回调 O3.o case 5：成功报 restore_success、弹进度框、
        // 3000ms 后重启；失败报 restore_fail。
        RestoreDialog.create().show(requireActivity(), new Callback() {
            @Override
            public void success() {
                Notify.show(R.string.restore_success);
                Notify.progress(requireActivity());
                App.post(App::restart, 3000);
            }

            @Override
            public void error() {
                Notify.show(R.string.restore_fail);
            }
        });
    }
}
