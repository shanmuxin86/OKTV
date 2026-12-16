/*
 * TransmitActionDialog（mobile 手机版）—— OKTV 5.1.6 稳定分支独有，
 * 上游锚点 0848ae16 全树无此文件。2026-12-14 按 dex 恢复（见
 * JADX-FULL-DECOMPILE.md §19、RESTORE-5.1.6.md §9.23）。
 *
 * 来源：5.1.6 手机版 APK JADX 全量反编译 A/h.java 合并类中
 * h(Fragment) 构造（inflate dialog_transmit_action，dim 0，show 由
 * SettingFragment transmit 行权限回调 F3.c case 2 触发）。4 个按钮
 * 监听是同一匿名类 R3/U，绑定捕获值对 case 号核对（绑定类 A2.a 构造
 * 参数顺序 root/apk/pushRestore/vodConfig/wallConfig 对回布局 id）：
 *   case 0    apk 按钮        → 静态模式位 N6.h.f4766o=0，文件选择
 *                               （任意类型），关框；选择结果回
 *                               SettingFragment launcher，模式 0 走
 *                               SyncDialog type="apk" multipart 推送
 *   case 1    vodConfig 按钮  → SyncDialog type="vod_config"，表单
 *                               url=VodConfig 当前配置 url（非空才加），
 *                               关框
 *   case 2    wallConfig 按钮 → 静态模式位=1，文件选择，关框；结果
 *                               模式 1 走 SyncDialog type="wall_config"
 *   default   pushRestore 按钮→ 后台执行备份（AppDatabase.backup），
 *                               成功回调带备份文件路径
 *                               （dex O3.o case 3），SyncDialog
 *                               type="push_restore" multipart 推送
 *                               该文件；关框（不等备份完成）
 * 布局用 main/res/layout/dialog_transmit_action.xml（apktool 解码
 * 原文，title/apk/vodConfig/wallConfig/pushRestore 与 dex 取 id 一一
 * 对应，无 mobile 覆盖版）。
 *
 * 与 dex 的已知差异：静态模式位 N6.h.f4766o 改为 SettingFragment
 * 实例字段，经 mode(Consumer) 回调写入，避免静态状态；文件选择
 * dex 是 N6.h(launcher).O(任意类型)，项目等价物
 * FileChooser.from(launcher).show()。
 */
package com.fongmi.android.tv.ui.dialog;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.fongmi.android.tv.api.config.VodConfig;
import com.fongmi.android.tv.databinding.DialogTransmitActionBinding;
import com.fongmi.android.tv.db.AppDatabase;
import com.fongmi.android.tv.impl.Callback;
import com.fongmi.android.tv.utils.FileChooser;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.io.File;
import java.util.function.Consumer;

import okhttp3.FormBody;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;

public class TransmitActionDialog {

    private final Fragment fragment;
    private final DialogTransmitActionBinding binding;
    private ActivityResultLauncher<Intent> launcher;
    private Consumer<Integer> mode;
    private AlertDialog dialog;

    public static TransmitActionDialog create(Fragment fragment) {
        return new TransmitActionDialog(fragment);
    }

    public TransmitActionDialog(Fragment fragment) {
        this.fragment = fragment;
        this.binding = DialogTransmitActionBinding.inflate(LayoutInflater.from(fragment.getContext()));
    }

    public TransmitActionDialog launcher(ActivityResultLauncher<Intent> launcher) {
        this.launcher = launcher;
        return this;
    }

    public TransmitActionDialog mode(Consumer<Integer> mode) {
        this.mode = mode;
        return this;
    }

    public void show() {
        dialog = new MaterialAlertDialogBuilder(binding.getRoot().getContext()).setView(binding.getRoot()).create();
        dialog.getWindow().setDimAmount(0);
        dialog.show();
        binding.apk.setOnClickListener(this::onApk);
        binding.vodConfig.setOnClickListener(this::onVodConfig);
        binding.wallConfig.setOnClickListener(this::onWallConfig);
        binding.pushRestore.setOnClickListener(this::onPushRestore);
    }

    // dex R3/U case 0：模式 0 + 文件选择。
    private void onApk(View view) {
        if (mode != null) mode.accept(0);
        FileChooser.from(launcher).show();
        dialog.dismiss();
    }

    // dex R3/U case 1：推送点播配置 url 到局域网设备。
    private void onVodConfig(View view) {
        FormBody.Builder builder = new FormBody.Builder();
        if (VodConfig.getUrl() != null) builder.add("url", VodConfig.getUrl());
        SyncDialog.create().transmit("vod_config", builder.build()).show(fragment.requireActivity());
        dialog.dismiss();
    }

    // dex R3/U case 2：模式 1 + 文件选择。
    private void onWallConfig(View view) {
        if (mode != null) mode.accept(1);
        FileChooser.from(launcher).show();
        dialog.dismiss();
    }

    // dex R3/U default：先备份，成功后把备份文件推送到局域网设备恢复。
    private void onPushRestore(View view) {
        AppDatabase.backup(new Callback() {
            @Override
            public void success(String result) {
                File file = new File(result);
                MultipartBody.Builder builder = new MultipartBody.Builder();
                builder.setType(MultipartBody.FORM);
                builder.addFormDataPart("name", file.getName());
                builder.addFormDataPart("files-0", file.getName(), RequestBody.create(file, MediaType.parse("multipart/form-data")));
                SyncDialog.create().transmit("push_restore", builder.build()).show(fragment.requireActivity());
            }
        });
        dialog.dismiss();
    }
}
