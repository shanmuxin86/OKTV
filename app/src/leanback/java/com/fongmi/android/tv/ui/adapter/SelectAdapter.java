/*
 * SelectDialog 的字符串列表适配器（leanback 电视版）。
 *
 * 来源：5.1.6 电视版 APK 经 JADX 全量反编译，dex 里是 R8 合并类
 *   com.fongmi.android.tv.ui.adapter.F.java 的 case 1/3/4 分支（F 是多用途
 *   合并适配器，内含搜索记录、缓存目录、弹幕、语言、菜单键、恢复文件、线路
 *   等 7 种分支；本类只还原其中语言/菜单键/缓存目录 3 个字符串列表分支）：
 *   case 1 缓存目录：行 adapter_cache_dir，文字 = 目录路径；与当前目录
 *     （Prefers thunder_cache_dir）相同的那行 text.setSelected(true) 且
 *     setActivated(true)；点按 → dex Q3.a case 17；
 *   case 3 语言：行 adapter_language，文字 = 选项；点按 → dex U1.k case 2；
 *   case 4 首页菜单键：行 adapter_menu，文字 = 选项；点按 → dex U1.k case 3。
 * case 3/4 不设 selected/activated（dex 原文如此；高亮靠焦点 selector）。
 * markSelected 只用于缓存目录（dex F case 1）；语言/菜单键传 false。
 *
 * 结构照项目 DohAdapter（ViewHolder + OnClickListener + select 序号），
 * 但行布局由调用方传入（3 个布局结构相同、只有一个 @id/text），故不用
 * ViewBinding，改用 LayoutInflater + findViewById（与 dex F 相同做法）。
 */
package com.fongmi.android.tv.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.LayoutRes;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.fongmi.android.tv.R;

import java.util.List;

public class SelectAdapter extends RecyclerView.Adapter<SelectAdapter.ViewHolder> {

    private final List<String> mItems;
    private final int layoutRes;
    private final boolean markSelected;
    private final OnItemClickListener listener;
    private int select;

    public SelectAdapter(List<String> items, @LayoutRes int layoutRes, boolean markSelected, OnItemClickListener listener) {
        this.mItems = items;
        this.layoutRes = layoutRes;
        this.markSelected = markSelected;
        this.listener = listener;
    }

    public interface OnItemClickListener {

        void onItemClick(int position);
    }

    public void setSelect(int select) {
        this.select = select;
    }

    public int getSelect() {
        return select;
    }

    @Override
    public int getItemCount() {
        return mItems.size();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(layoutRes, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.text.setText(mItems.get(position));
        if (markSelected) {
            boolean selected = select == position;
            holder.text.setSelected(selected);
            holder.text.setActivated(selected);
        }
        holder.text.setOnClickListener(v -> listener.onItemClick(position));
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        private final TextView text;

        public ViewHolder(@NonNull View view) {
            super(view);
            this.text = view.findViewById(R.id.text);
        }
    }
}
