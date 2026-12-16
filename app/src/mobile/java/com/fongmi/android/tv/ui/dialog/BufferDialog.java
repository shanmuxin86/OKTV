/*
 * Restored from upstream anchor FongMi/TV commit 0848ae16a1f99bc1360d285c23df3bfdf63567fe (2026-01-28, 5.1.6/516).
 * Upstream file: app/src/mobile/java/com/fongmi/android/tv/ui/dialog/BufferDialog.java
 * OKTV 5.1.6 standard branch: baseline is the 5.1.6 APK (com.fongmi.android.tv,
 * SHA256 76fdb7edfc46cab43a3d6ead66822f97be2e6b06cf15e5bf200395360d372d17).
 * This file is the upstream 5.1.6 source verbatim, except for this header.
 * Known APK-vs-upstream differences are listed in RESTORE-5.1.6.md, not
 * silently patched here. Do NOT merge FongMi/TV 5.9.3 features into it.
 */
package com.fongmi.android.tv.ui.dialog;

import android.content.DialogInterface;
import android.view.LayoutInflater;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.fongmi.android.tv.R;
import com.fongmi.android.tv.Setting;
import com.fongmi.android.tv.databinding.DialogBufferBinding;
import com.fongmi.android.tv.impl.BufferCallback;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class BufferDialog {

    private final DialogBufferBinding binding;
    private final BufferCallback callback;
    private int value;

    public static BufferDialog create(Fragment fragment) {
        return new BufferDialog(fragment);
    }

    public BufferDialog(Fragment fragment) {
        this.callback = (BufferCallback) fragment;
        this.binding = DialogBufferBinding.inflate(LayoutInflater.from(fragment.getContext()));
    }

    public void show() {
        initDialog();
        initView();
    }

    private void initDialog() {
        AlertDialog dialog = new MaterialAlertDialogBuilder(binding.getRoot().getContext()).setTitle(R.string.player_buffer).setView(binding.getRoot()).setPositiveButton(R.string.dialog_positive, this::onPositive).setNegativeButton(R.string.dialog_negative, this::onNegative).create();
        dialog.getWindow().setDimAmount(0);
        dialog.show();
    }

    private void initView() {
        binding.slider.setValue(value = Setting.getBuffer());
    }

    private void onPositive(DialogInterface dialog, int which) {
        callback.setBuffer((int) binding.slider.getValue());
        dialog.dismiss();
    }

    private void onNegative(DialogInterface dialog, int which) {
        callback.setBuffer(value);
        dialog.dismiss();
    }
}
