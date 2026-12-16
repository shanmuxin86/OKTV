/*
 * Restored from upstream anchor FongMi/TV commit 0848ae16a1f99bc1360d285c23df3bfdf63567fe (2026-01-28, 5.1.6/516).
 * Upstream file: app/src/mobile/java/com/fongmi/android/tv/ui/adapter/ParseAdapter.java
 * OKTV 5.1.6 standard branch: baseline is the 5.1.6 APK (com.fongmi.android.tv,
 * SHA256 76fdb7edfc46cab43a3d6ead66822f97be2e6b06cf15e5bf200395360d372d17).
 * This file is the upstream 5.1.6 source verbatim, except for this header.
 * Known APK-vs-upstream differences are listed in RESTORE-5.1.6.md, not
 * silently patched here. Do NOT merge FongMi/TV 5.9.3 features into it.
 */
package com.fongmi.android.tv.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.fongmi.android.tv.api.config.VodConfig;
import com.fongmi.android.tv.bean.Parse;
import com.fongmi.android.tv.databinding.AdapterParseDarkBinding;
import com.fongmi.android.tv.databinding.AdapterParseLightBinding;
import com.fongmi.android.tv.ui.base.ViewType;

import java.util.List;

public class ParseAdapter extends RecyclerView.Adapter<ParseAdapter.ViewHolder> {

    private final OnClickListener listener;
    private final List<Parse> mItems;
    private final int viewType;

    public ParseAdapter(OnClickListener listener, int viewType) {
        this.mItems = VodConfig.get().getParses();
        this.listener = listener;
        this.viewType = viewType;
    }

    public interface OnClickListener {

        void onItemClick(Parse item);
    }

    public int getPosition() {
        for (int i = 0; i < mItems.size(); i++) if (mItems.get(i).isActivated()) return i;
        return 0;
    }

    public Parse get(int position) {
        return mItems.get(position);
    }

    public Parse first() {
        return mItems.get(0);
    }

    public boolean isEmpty() {
        return getItemCount() == 0;
    }

    @Override
    public int getItemCount() {
        return mItems.size();
    }

    @Override
    public int getItemViewType(int position) {
        return viewType;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == ViewType.DARK) return new ViewHolder(AdapterParseDarkBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
        return new ViewHolder(AdapterParseLightBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Parse item = mItems.get(position);
        if (holder.darkBinding != null) holder.initView(holder.darkBinding.text, item);
        if (holder.lightBinding != null) holder.initView(holder.lightBinding.text, item);
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        private AdapterParseDarkBinding darkBinding;
        private AdapterParseLightBinding lightBinding;

        ViewHolder(@NonNull AdapterParseDarkBinding binding) {
            super(binding.getRoot());
            this.darkBinding = binding;
        }

        ViewHolder(@NonNull AdapterParseLightBinding binding) {
            super(binding.getRoot());
            this.lightBinding = binding;
        }

        void initView(TextView view, Parse item) {
            view.setText(item.getName());
            view.setActivated(item.isActivated());
            view.setOnClickListener(v -> listener.onItemClick(item));
        }
    }
}