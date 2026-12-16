/*
 * SelectDialog（leanback 电视版通用字符串列表框）。
 *
 * dex 里 3 个字符串列表框由 R8 合并的通用工厂按 int 分发创建（D0.M / O3.f），
 * 每个框一个 dialog_*.xml 布局、内含一个 CustomRecyclerView（@id/recycler）、
 * 一行一个 TextView 的适配器、GridLayoutManager、SpaceItemDecoration、
 * 框宽 ((列数-1)*0.2+0.4) 倍屏宽、dim 0，打开后滚动到当前选中项；
 * 项目里没有这种通用列表框，DohDialog 是专用框（布局与 DohAdapter、
 * DohCallback 写死）。本类复用 DohDialog 的模式
 * （setRecyclerView + setDialog：仅列表非空时 show，宽按屏宽比例，dim 0，
 * 打开后滚动到选中项），参数由调用方传入，点按逻辑留在调用 Activity 里
 * （dex 的 U1.k / Q3.a 回调），3 个 dex 列表框共用这一个实现：
 *   语言 dialog_language + adapter_language，1 列，宽 0.4（dex D0.M(activity, 6)）
 *   首页菜单键 dialog_language + adapter_menu，3 列，宽 0.8（dex D0.M(activity, 9)）
 *   缓存目录 dialog_cache_dir + adapter_cache_dir，1 列，宽 0.7（dex O3.f(activity, 0)）
 * dialog_language.xml 与 dialog_cache_dir.xml 内容相同（见 res），
 * 但 dex 里两者是不同的布局名，按 dex 各自传入。
 * markSelected 只用于缓存目录（dex F case 1 给当前目录那行设
 * selected/activated）；语言/菜单键不设（dex F case 3/4 原文如此）。
 * 差异记录：dex 缓存目录框（C3.b case 9）不检查列表非空直接 show，
 * 本类沿用 DohDialog 的“仅非空时 show”；缓存目录列表恒有 getCacheDir()
 * 一项，实际无差别。
 */
package com.fongmi.android.tv.ui.dialog;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;

import androidx.annotation.LayoutRes;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.GridLayoutManager;

import com.fongmi.android.tv.R;
import com.fongmi.android.tv.ui.adapter.SelectAdapter;
import com.fongmi.android.tv.ui.custom.CustomRecyclerView;
import com.fongmi.android.tv.ui.custom.SpaceItemDecoration;
import com.fongmi.android.tv.utils.ResUtil;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

public class SelectDialog {

    private final Activity activity;
    private final int itemLayoutRes;
    private final AlertDialog dialog;
    private final CustomRecyclerView recycler;
    private SelectAdapter adapter;
    private List<String> items;
    private SelectAdapter.OnItemClickListener listener;
    private int columns = 1;
    private float width = 0.4f;
    private int select;
    private boolean markSelected;

    public static SelectDialog create(Activity activity, @LayoutRes int layoutRes, @LayoutRes int itemLayoutRes) {
        return new SelectDialog(activity, layoutRes, itemLayoutRes);
    }

    public SelectDialog(Activity activity, @LayoutRes int layoutRes, @LayoutRes int itemLayoutRes) {
        this.activity = activity;
        this.itemLayoutRes = itemLayoutRes;
        View view = LayoutInflater.from(activity).inflate(layoutRes, null);
        dialog = new MaterialAlertDialogBuilder(activity).setView(view).create();
        recycler = view.findViewById(R.id.recycler);
    }

    public SelectDialog items(List<String> items) {
        this.items = items;
        return this;
    }

    public SelectDialog columns(int columns) {
        this.columns = columns;
        return this;
    }

    public SelectDialog width(float width) {
        this.width = width;
        return this;
    }

    public SelectDialog select(int select) {
        this.select = select;
        return this;
    }

    public SelectDialog markSelected(boolean markSelected) {
        this.markSelected = markSelected;
        return this;
    }

    public SelectDialog listener(SelectAdapter.OnItemClickListener listener) {
        this.listener = listener;
        return this;
    }

    public void show() {
        // 点按后先调调用方的 listener 再关闭框（DohDialog / RestoreDialog 同款顺序；
        // dex 语言/菜单键是先关闭再写偏好，缓存目录是写偏好后关闭，顺序对用户不可见）。
        adapter = new SelectAdapter(items, itemLayoutRes, markSelected, position -> {
            if (listener != null) listener.onItemClick(position);
            dialog.dismiss();
        });
        adapter.setSelect(select);
        setRecyclerView();
        setDialog();
    }

    private void setRecyclerView() {
        recycler.setAdapter(adapter);
        recycler.setHasFixedSize(true);
        recycler.setLayoutManager(new GridLayoutManager(activity, columns));
        recycler.addItemDecoration(new SpaceItemDecoration(columns, 16));
        recycler.post(() -> recycler.scrollToPosition(adapter.getSelect()));
    }

    private void setDialog() {
        if (adapter.getItemCount() == 0) return;
        WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
        params.width = (int) (ResUtil.getScreenWidth() * width);
        dialog.getWindow().setAttributes(params);
        dialog.getWindow().setDimAmount(0);
        dialog.show();
    }
}
