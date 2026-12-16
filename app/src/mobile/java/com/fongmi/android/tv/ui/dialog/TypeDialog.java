/*
 * TypeDialog（mobile 手机版）—— OKTV 5.1.6 稳定分支独有，上游锚点
 * 0848ae16 全树无此文件。2026-12-14 按 dex 恢复（见
 * JADX-FULL-DECOMPILE.md §20、RESTORE-5.1.6.md §9.24）。
 *
 * 来源：5.1.6 手机版 APK JADX 全量反编译 R3/Y.java（BottomSheet
 * 对话框，inflate dialog_type）。首页 expand 图标点击打开（dex
 * S3/G.java case 10）：传入 Result 与当前 activated 分类下标，
 * 对话框以网格列出全部分类，点选回 VodFragment.onItemClick
 * （pager 切页 + type 高亮 + 关框，dex T1/j case 1/2）。
 * 列数按分类名平均长度算（dex w0()）：平均 >=12 列 1、>=8 列 2、
 * >=4 列 3、>=2 列 4、其余 5。条目用 TypeAdapter grid 模式
 * （adapter_type_grid，dex TypeAdapter viewType 3）。
 * 布局用 main/res/layout/dialog_type.xml（apktool 解码原文，
 * recycler 与 dex 取 id 对应，无 mobile 覆盖版）。
 */
package com.fongmi.android.tv.ui.dialog;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.viewbinding.ViewBinding;

import com.fongmi.android.tv.bean.Class;
import com.fongmi.android.tv.bean.Result;
import com.fongmi.android.tv.databinding.DialogTypeBinding;
import com.fongmi.android.tv.ui.adapter.TypeAdapter;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

public class TypeDialog extends BaseDialog {

    private DialogTypeBinding binding;
    private TypeAdapter.OnClickListener listener;
    private Result result;
    private int position;

    public static TypeDialog create() {
        return new TypeDialog();
    }

    public TypeDialog result(Result result) {
        this.result = result;
        return this;
    }

    public TypeDialog position(int position) {
        this.position = position;
        return this;
    }

    public void show(Fragment fragment) {
        for (Fragment f : fragment.getChildFragmentManager().getFragments()) if (f instanceof BottomSheetDialogFragment) return;
        show(fragment.getChildFragmentManager(), null);
        this.listener = (TypeAdapter.OnClickListener) fragment;
    }

    @Override
    protected ViewBinding getBinding(@NonNull LayoutInflater inflater, @Nullable ViewGroup container) {
        return binding = DialogTypeBinding.inflate(inflater, container, false);
    }

    @Override
    protected void initView() {
        int length = 0;
        for (Class item : result.getTypes()) length += item.getTypeName().length();
        int ceil = (int) Math.ceil((double) length / (double) result.getTypes().size());
        int span = 5;
        if (ceil >= 12) span = 1;
        else if (ceil >= 8) span = 2;
        else if (ceil >= 4) span = 3;
        else if (ceil >= 2) span = 4;
        binding.recycler.setHasFixedSize(true);
        binding.recycler.setItemAnimator(null);
        binding.recycler.setLayoutManager(new GridLayoutManager(getContext(), span));
        TypeAdapter adapter = new TypeAdapter(listener, true);
        binding.recycler.setAdapter(adapter);
        adapter.addAll(result);
        adapter.setActivated(position);
        binding.recycler.scrollToPosition(position);
    }
}
