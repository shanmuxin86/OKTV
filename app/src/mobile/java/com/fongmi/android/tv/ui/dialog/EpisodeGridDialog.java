/*
 * Restored from upstream anchor FongMi/TV commit 0848ae16a1f99bc1360d285c23df3bfdf63567fe (2026-01-28, 5.1.6/516).
 * Upstream file: app/src/mobile/java/com/fongmi/android/tv/ui/dialog/EpisodeGridDialog.java
 * OKTV 5.1.6 standard branch: baseline is the 5.1.6 APK (com.fongmi.android.tv,
 * SHA256 76fdb7edfc46cab43a3d6ead66822f97be2e6b06cf15e5bf200395360d372d17).
 * This file is the upstream 5.1.6 source, except for this header and the
 * OKTV download mode added 2026-12-13 (dex R3/C0267t f6422C0, see
 * JADX-FULL-DECOMPILE.md §14.2/§15): download(boolean) chain method, title
 * switch, download-list button, "download" argument passed to each
 * EpisodeFragment page. Known APK-vs-upstream differences are listed in
 * RESTORE-5.1.6.md, not silently patched here. Do NOT merge FongMi/TV 5.9.3
 * features into it.
 */
package com.fongmi.android.tv.ui.dialog;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewbinding.ViewBinding;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.fongmi.android.tv.R;
import com.fongmi.android.tv.bean.Episode;
import com.fongmi.android.tv.databinding.DialogEpisodeGridBinding;
import com.fongmi.android.tv.ui.activity.DownloadActivity;
import com.fongmi.android.tv.ui.adapter.EpisodeAdapter;
import com.fongmi.android.tv.ui.fragment.EpisodeFragment;
import com.fongmi.android.tv.utils.ResUtil;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.ArrayList;
import java.util.List;

public class EpisodeGridDialog extends BaseDialog {

    private final List<String> titles;
    private EpisodeAdapter.OnClickListener listener;
    private DialogEpisodeGridBinding binding;
    private List<Episode> episodes;
    private boolean reverse;
    private boolean download;
    private int spanCount;
    private int itemCount;

    public static EpisodeGridDialog create() {
        return new EpisodeGridDialog();
    }

    public EpisodeGridDialog() {
        this.titles = new ArrayList<>();
        this.spanCount = 5;
    }

    public EpisodeGridDialog reverse(boolean reverse) {
        this.reverse = reverse;
        return this;
    }

    public EpisodeGridDialog episodes(List<Episode> episodes) {
        this.episodes = episodes;
        return this;
    }

    // OKTV download mode (dex C0267t.f6422C0, set true by VideoActivity's
    // detail-page download button, dex VideoActivity case 25).
    public EpisodeGridDialog download(boolean download) {
        this.download = download;
        return this;
    }

    public void show(FragmentActivity activity) {
        for (Fragment f : activity.getSupportFragmentManager().getFragments()) if (f instanceof BottomSheetDialogFragment) return;
        this.listener = (EpisodeAdapter.OnClickListener) activity;
        show(activity.getSupportFragmentManager(), null);
    }

    @Override
    protected ViewBinding getBinding(@NonNull LayoutInflater inflater, @Nullable ViewGroup container) {
        return binding = DialogEpisodeGridBinding.inflate(inflater, container, false);
    }

    @Override
    protected void initView() {
        // dex C0267t.w0(): title and download-list button follow download mode;
        // the button is INVISIBLE (not GONE) outside download mode.
        binding.episode.setText(download ? R.string.detail_download : R.string.detail_episode);
        binding.download.setVisibility(download ? View.VISIBLE : View.INVISIBLE);
        setSpanCount();
        setTitles();
        setPager();
    }

    @Override
    protected void initEvent() {
        binding.download.setOnClickListener(view -> onDownload());
        getChildFragmentManager().setFragmentResultListener("result", this, (requestKey, bundle) -> {
            listener.onItemClick(bundle.getParcelable("episode"));
            dismiss();
        });
    }

    // dex D4/b case 3: explicit start, FLAG_ACTIVITY_NEW_TASK, dialog not dismissed.
    private void onDownload() {
        requireActivity().startActivity(new Intent(requireActivity(), DownloadActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    }

    private void setSpanCount() {
        int total = 0;
        int row = ResUtil.isLand(requireActivity()) ? 5 : 10;
        for (Episode item : episodes) total += item.getName().length();
        int offset = (int) Math.ceil((double) total / episodes.size());
        if (offset >= 12) spanCount = 1;
        else if (offset >= 8) spanCount = 2;
        else if (offset >= 4) spanCount = 3;
        else if (offset >= 2) spanCount = 4;
        itemCount = spanCount * row;
    }

    private void setTitles() {
        if (reverse) for (int i = episodes.size(); i > 0; i -= itemCount) titles.add(i + " - " + Math.max(i - itemCount - 1, 1));
        else for (int i = 0; i < episodes.size(); i += itemCount) titles.add((i + 1) + " - " + Math.min(i + itemCount, episodes.size()));
    }

    private void setPager() {
        binding.pager.setAdapter(new PageAdapter(this));
        new TabLayoutMediator(binding.tabs, binding.pager, (tab, position) -> tab.setText(titles.get(position))).attach();
        setCurrentPage();
    }

    private void setCurrentPage() {
        for (int i = 0; i < episodes.size(); i++) {
            if (episodes.get(i).isActivated()) {
                binding.pager.setCurrentItem(i / itemCount);
                break;
            }
        }
    }

    class PageAdapter extends FragmentStateAdapter {

        public PageAdapter(@NonNull Fragment fragment) {
            super(fragment);
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            return EpisodeFragment.newInstance(download, spanCount, episodes.subList(position * itemCount, Math.min(position * itemCount + itemCount, episodes.size())));
        }

        @Override
        public int getItemCount() {
            return titles.size();
        }
    }
}
