/*
 * Restored from upstream anchor FongMi/TV commit 0848ae16a1f99bc1360d285c23df3bfdf63567fe (2026-01-28, 5.1.6/516).
 * Upstream file: app/src/main/java/com/fongmi/android/tv/ui/dialog/SubtitleDialog.java
 * OKTV 5.1.6 standard branch: baseline is the 5.1.6 APK (com.fongmi.android.tv,
 * SHA256 76fdb7edfc46cab43a3d6ead66822f97be2e6b06cf15e5bf200395360d372d17).
 * Upstream 5.1.6 source, except this header and the 2026-12-16
 * option-1-plus-shims subtitle adjustment rewrite (user decision): the
 * modified vendored SubtitleView's addPosition/subPosition/getPosition/
 * addTextSize/subTextSize/getTextSize/setBottomPosition do not exist in
 * public Media3 1.4.1, so position/text-size state now lives in Setting
 * and is applied via setBottomPaddingFraction/setFractionalTextSize.
 * Steps (0.005 / 0.002) and persistence keys are unchanged from dex.
 * See RESTORE-5.1.6.md. Do NOT merge FongMi/TV 5.9.3 features into it.
 */
package com.fongmi.android.tv.ui.dialog;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.media3.ui.SubtitleView;
import androidx.viewbinding.ViewBinding;

import com.fongmi.android.tv.Setting;
import com.fongmi.android.tv.databinding.DialogSubtitleBinding;
import com.fongmi.android.tv.player.exo.ExoUtil;
import com.fongmi.android.tv.utils.ResUtil;
import com.github.bassaer.library.MDColor;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

public final class SubtitleDialog extends BaseDialog {

    private DialogSubtitleBinding binding;
    private SubtitleView subtitleView;
    private boolean full;

    public static SubtitleDialog create() {
        return new SubtitleDialog();
    }

    public SubtitleDialog view(SubtitleView subtitleView) {
        this.subtitleView = subtitleView;
        return this;
    }

    public SubtitleDialog full(boolean full) {
        this.full = full;
        return this;
    }

    public void show(FragmentActivity activity) {
        for (Fragment f : activity.getSupportFragmentManager().getFragments()) if (f instanceof BottomSheetDialogFragment) return;
        show(activity.getSupportFragmentManager(), null);
    }

    @Override
    protected boolean transparent() {
        return full;
    }

    @Override
    protected ViewBinding getBinding(@NonNull LayoutInflater inflater, @Nullable ViewGroup container) {
        return binding = DialogSubtitleBinding.inflate(inflater, container, false);
    }

    @Override
    protected void initView() {
        int count = binding.getRoot().getChildCount();
        if (full) for (int i = 0; i < count; i++) ((ImageView) binding.getRoot().getChildAt(i)).getDrawable().setTint(MDColor.WHITE);
    }

    @Override
    protected void initEvent() {
        binding.up.setOnClickListener(this::onUp);
        binding.down.setOnClickListener(this::onDown);
        binding.large.setOnClickListener(this::onLarge);
        binding.small.setOnClickListener(this::onSmall);
        binding.reset.setOnClickListener(this::onReset);
    }

    // Shim (2026-12-16): the modified SubtitleView kept position and
    // text size in its own fields (dex: position += 0.005, textSize +=
    // 0.002, no clamping, then persisted). Public 1.4.1 has no such
    // accessors, so Setting is the state source and the values are
    // applied through the public setters. Position is an offset on top
    // of the default 0.08 bottom padding; text size is the absolute
    // fractional size, defaulting to 0.0533 before the first adjustment.
    // One known difference: the modified view's initial text size could
    // include the system caption font scale (setUserDefaultTextSize),
    // which this state source does not reproduce on first adjustment.
    private void onUp(View view) {
        float position = Setting.getSubtitlePosition() + 0.005f;
        Setting.putSubtitlePosition(position);
        subtitleView.setBottomPaddingFraction(ExoUtil.SUBTITLE_DEFAULT_BOTTOM_PADDING + position);
    }

    private void onDown(View view) {
        float position = Setting.getSubtitlePosition() - 0.005f;
        Setting.putSubtitlePosition(position);
        subtitleView.setBottomPaddingFraction(ExoUtil.SUBTITLE_DEFAULT_BOTTOM_PADDING + position);
    }

    private void onLarge(View view) {
        float textSize = getTextSize() + 0.002f;
        Setting.putSubtitleTextSize(textSize);
        subtitleView.setFractionalTextSize(textSize);
    }

    private void onSmall(View view) {
        float textSize = getTextSize() - 0.002f;
        Setting.putSubtitleTextSize(textSize);
        subtitleView.setFractionalTextSize(textSize);
    }

    private float getTextSize() {
        float textSize = Setting.getSubtitleTextSize();
        return textSize != 0 ? textSize : ExoUtil.SUBTITLE_DEFAULT_TEXT_SIZE;
    }

    private void onReset(View view) {
        Setting.putSubtitleTextSize(0.0f);
        Setting.putSubtitlePosition(0.0f);
        subtitleView.setBottomPaddingFraction(ExoUtil.SUBTITLE_DEFAULT_BOTTOM_PADDING);
        subtitleView.setUserDefaultTextSize();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (full) setDimAmount(0.5f);
        getDialog().getWindow().setLayout(ResUtil.dp2px(full ? 232 : 216), -1);
    }
}