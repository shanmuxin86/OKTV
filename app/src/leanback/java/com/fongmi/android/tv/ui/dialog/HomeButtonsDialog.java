/*
 * HomeButtonsDialog（leanback 电视版首页按钮列表框）。
 * 上游 5.1.6 无此文件（上游电视版没有首页按钮设置）；手机版 dex 里也没有。
 *
 * 来源：5.1.6 电视版 APK 经 JADX 全量反编译，dex 里由 R8 合并类
 *   P5.c(activity, 8) 走默认分支创建 dialog_buttons，配 HomeButtonsAdapter
 *   （dex C0570d），内容为 Button.sortedAll()，单列 GridLayoutManager(1)，
 *   SpaceItemDecoration(1, 16)，框宽 0.4 倍屏宽，dim 0，仅列表非空时 show，
 *   打开后滚动到第 0 项（dex B.a case 22）。
 * 结构照项目 DohDialog（setRecyclerView + setDialog），
 * 布局 dialog_buttons.xml 与适配器 HomeButtonsAdapter 按 dex 恢复。
 */
package com.fongmi.android.tv.ui.dialog;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.WindowManager;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.GridLayoutManager;

import com.fongmi.android.tv.databinding.DialogButtonsBinding;
import com.fongmi.android.tv.ui.adapter.HomeButtonsAdapter;
import com.fongmi.android.tv.ui.custom.SpaceItemDecoration;
import com.fongmi.android.tv.utils.ResUtil;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class HomeButtonsDialog {

    private final DialogButtonsBinding binding;
    private final AlertDialog dialog;
    private final HomeButtonsAdapter adapter;

    public static HomeButtonsDialog create(Activity activity) {
        return new HomeButtonsDialog(activity);
    }

    public HomeButtonsDialog(Activity activity) {
        binding = DialogButtonsBinding.inflate(LayoutInflater.from(activity));
        dialog = new MaterialAlertDialogBuilder(activity).setView(binding.getRoot()).create();
        adapter = new HomeButtonsAdapter();
    }

    public void show() {
        setRecyclerView();
        setDialog();
    }

    private void setRecyclerView() {
        binding.recycler.setAdapter(adapter);
        binding.recycler.setItemAnimator(null);
        binding.recycler.setHasFixedSize(false);
        binding.recycler.setLayoutManager(new GridLayoutManager(binding.recycler.getContext(), 1));
        binding.recycler.addItemDecoration(new SpaceItemDecoration(1, 16));
    }

    private void setDialog() {
        if (adapter.getItemCount() == 0) return;
        WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
        params.width = (int) (ResUtil.getScreenWidth() * 0.4f);
        dialog.getWindow().setAttributes(params);
        dialog.getWindow().setDimAmount(0);
        dialog.show();
        binding.recycler.post(() -> binding.recycler.scrollToPosition(0));
    }
}
