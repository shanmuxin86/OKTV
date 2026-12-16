/*
 * Restored from upstream anchor FongMi/TV commit 0848ae16a1f99bc1360d285c23df3bfdf63567fe (2026-01-28, 5.1.6/516).
 * Upstream file: app/src/leanback/java/com/fongmi/android/tv/ui/presenter/FuncPresenter.java
 * OKTV 5.1.6 standard branch: baseline is the 5.1.6 APK (com.fongmi.android.tv,
 * SHA256 76fdb7edfc46cab43a3d6ead66822f97be2e6b06cf15e5bf200395360d372d17).
 * Upstream source plus OKTV dex alignment (2026-12-14, JADX §21): bind
 * applies Func id/nextFocusLeft/nextFocusRight to the root view, as dex
 * R3/x does; onCreate switches to adapter_func_horizontal when
 * home_ui == 1 (the default), also as dex R3/x does (JADX §21-§22).
 * Do NOT merge FongMi/TV 5.9.3 features into it.
 */
package com.fongmi.android.tv.ui.presenter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.leanback.widget.Presenter;

import com.fongmi.android.tv.bean.Func;
import com.fongmi.android.tv.databinding.AdapterFuncBinding;
import com.fongmi.android.tv.databinding.AdapterFuncHorizontalBinding;
import com.github.catvod.utils.Prefers;

public class FuncPresenter extends Presenter {

    private final OnClickListener listener;

    public FuncPresenter(OnClickListener listener) {
        this.listener = listener;
    }

    public interface OnClickListener {
        void onItemClick(Func item);
    }

    @NonNull
    @Override
    public Presenter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (Prefers.getInt("home_ui", 1) == 1) {
            return new ViewHolder(AdapterFuncHorizontalBinding.inflate(inflater, parent, false));
        }
        return new ViewHolder(AdapterFuncBinding.inflate(inflater, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Presenter.ViewHolder viewHolder, Object object) {
        Func item = (Func) object;
        ViewHolder holder = (ViewHolder) viewHolder;
        if (item.getId() > 0) holder.root.setId(item.getId());
        holder.text.setText(item.getText());
        holder.icon.setImageResource(item.getDrawable());
        if (item.getNextFocusLeft() > 0) holder.root.setNextFocusLeftId(item.getNextFocusLeft());
        if (item.getNextFocusRight() > 0) holder.root.setNextFocusRightId(item.getNextFocusRight());
        setOnClickListener(holder, view -> listener.onItemClick(item));
    }

    @Override
    public void onUnbindViewHolder(@NonNull Presenter.ViewHolder viewHolder) {
    }

    public static class ViewHolder extends Presenter.ViewHolder {

        private final View root;
        private final ImageView icon;
        private final TextView text;

        public ViewHolder(@NonNull AdapterFuncBinding binding) {
            super(binding.getRoot());
            this.root = binding.getRoot();
            this.icon = binding.icon;
            this.text = binding.text;
        }

        public ViewHolder(@NonNull AdapterFuncHorizontalBinding binding) {
            super(binding.getRoot());
            this.root = binding.getRoot();
            this.icon = binding.icon;
            this.text = binding.text;
        }
    }
}