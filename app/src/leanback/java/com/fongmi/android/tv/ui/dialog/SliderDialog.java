/*
 * SliderDialog（leanback 电视版通用滑块框）。
 *
 * dex 里 5 个滑块框由 R8 合并的通用工厂按 int 分发创建（o / P5.c），
 * 每个框一个 dialog_*_*.xml 布局、内含一个 Slider（@id/slider）、透明背景、
 * 按 ENTER 关闭；项目里没有这种通用滑块框，SpeedDialog / BufferDialog
 * 是专用框（布局与回调写死、且把 Activity 强转为回调接口）。
 * 本类复用 SpeedDialog 的模式（MaterialAlertDialogBuilder + 透明背景 +
 * ENTER 关闭），但布局由调用方传入、变化回调用 Slider.OnChangeListener，
 * 偏好/文字的读写留在调用 Activity 里（dex 的 h.a() 回调逻辑），
 * 5 个 dex 滑块框共用这一个实现：
 *   弹幕字号 dialog_danmu_size（dex o(activity, 9)，h.a() case 3）
 *   弹幕行数 dialog_danmu_line（dex P5.c(activity, 9) 默认分支，h.a() case 2）
 *   弹幕透明度 dialog_danmu_alpha（dex o(activity, 8)，h.a() case 1）
 *   播放速度 dialog_play_speed（dex o(activity, 10)，h.a() case 4）
 *   长按速度 dialog_press_speed（dex P5.c(activity, 11)，h.a() 默认分支）
 *
 * 订正：早期报告称 dex 按键监听 O3.e 是“按 BACK 关闭”，核对 media3
 *   androidx.media3.session.legacy.b.L(KeyEvent) 后确认是 ENTER
 *   （keyCode 23/66/62/160 = DPAD_CENTER/ENTER/SPACE/NUMPAD_ENTER），
 *   与项目 KeyUtil.isEnterKey 完全一致；本类与 SpeedDialog 一样用 ENTER 关闭。
 *   dex 工厂对 Activity 还有空标记接口断言（p171z3.e/f/g/l/j/r/b），
 *   原名不可恢复、类型不存在于项目中，本类不做该强转（见各 Activity 文件头）。
 */
package com.fongmi.android.tv.ui.dialog;

import android.app.Activity;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.LayoutRes;
import androidx.appcompat.app.AlertDialog;

import com.fongmi.android.tv.R;
import com.fongmi.android.tv.utils.KeyUtil;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.slider.Slider;

public class SliderDialog {

    private final AlertDialog dialog;
    private final Slider slider;

    public static SliderDialog create(Activity activity, @LayoutRes int layoutRes) {
        return new SliderDialog(activity, layoutRes);
    }

    public SliderDialog(Activity activity, @LayoutRes int layoutRes) {
        View view = LayoutInflater.from(activity).inflate(layoutRes, null);
        dialog = new MaterialAlertDialogBuilder(activity).setView(view).create();
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        slider = view.findViewById(R.id.slider);
    }

    public SliderDialog value(float value) {
        slider.setValue(value);
        return this;
    }

    public SliderDialog listener(Slider.OnChangeListener listener) {
        slider.addOnChangeListener(listener);
        return this;
    }

    public void show() {
        dialog.setOnKeyListener((dialogInterface, keyCode, event) -> {
            if (event.getAction() == KeyEvent.ACTION_DOWN && KeyUtil.isEnterKey(event)) {
                dialog.dismiss();
                return true;
            }
            return false;
        });
        dialog.show();
    }
}
