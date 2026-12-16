/*
 * SettingDanmuActivity（leanback 电视版）—— OKTV 5.1.6 稳定分支独有，
 * 上游 5.1.6 全树无此文件（上游电视版只有 SettingActivity / SettingPlayerActivity）。
 * leanback manifest 已声明 .ui.activity.SettingDanmuActivity。
 *
 * 来源：5.1.6 电视版 APK（leanback-arm64_v8a）经 JADX 0.8.0 全量反编译（2026-12-08），证据：
 *   ~/workspace/rea-apk/jadx/leanback/sources/com/fongmi/android/tv/ui/activity/SettingDanmuActivity.java
 *   （615 行；J()/K()/L()；K() 的 6 个点按监听在 dex 里是同一个匿名类 J，
 *   JADX 把它内联复制了 6 份，本文件去重为一个 onRowClick(int) 方法）
 *   布局（apktool 解码原文，2026-12-09 已恢复进项目 leanback res）：
 *   ~/workspace/rea-apk/variants/leanback-arm64_v8a/apktool-decoded/res/layout/activity_setting_danmu.xml
 *   6 行：danmuLoad / danmuSpeed / danmuSize / danmuLine / danmuAlpha / danmuControl，
 *   每行一个 LinearLayout + 一个 *Text，与 dex J() 的取 id 顺序一致。
 *
 * 行→动作映射（dex K() 的 switch，case 号即行号；行名由绑定字段→布局 id 确定，
 * 绑定类 p133t3/e 的构造参数顺序与 J() 的 inflate 顺序一一对应）：
 *   0 danmuSize 行 → 弹幕字号滑块框（已补，见 onRowClick case 0）
 *   1 danmuLine 行 → 弹幕行数滑块框（已补，见 onRowClick case 1）
 *   2 danmuLoad 行 → 开关 danmu_load（Prefers 布尔，默认 true），文字 on/off
 *   3 danmuAlpha 行 → 弹幕透明度滑块框（已补，见 onRowClick case 3）
 *   4 danmuSpeed 行 → 循环 danmu_speed（int，默认 2，钳制 0~3），选项 select_danmu_speed
 *   5 danmuControl 行 → 循环 danmu_control（int，默认 1，钳制 0~1），选项 select_danmu_control
 *
 * 配置键与取值（dex 证据；注意上游 Setting.java 没有这些弹幕 getter，
 * dex 里的取值函数在 R8 合并类 com.bumptech.glide.f 中，原属类不可考，
 * 故本文件直接用 Prefers + 同款钳制还原；将来可酌情收进 Setting.java 做 typed getter）：
 *   danmu_size：Prefers.getFloat("danmu_size", 1.0f)，钳制 0.6~2.0（dex f.s()）
 *   danmu_line：Prefers.getInt("danmu_line", 4)，钳制 1~15（dex f.r()）
 *   danmu_alpha：Prefers.getInt("danmu_alpha", 90)，钳制 10~100（dex f.p()）
 *   danmu_control：Prefers.getInt("danmu_control", 1)，钳制 0~1（dex f.q()）
 *   danmu_load：Prefers.getBoolean("danmu_load", true)（dex f.S()）
 *   danmu_speed：Prefers.getInt("danmu_speed", 2)，钳制 0~3（dex 直接读）
 *
 * 方法/字段清单（dex 证据）：
 *   J() —— 高置信：getBinding()，inflate R.layout.activity_setting_danmu，
 *     取 6 行 + 6 个 *Text（ActivitySettingDanmuBinding）。
 *   K() —— 高置信：initEvent()，6 行各设点按监听，共用一个分发（见上表）。
 *   L() —— 高置信：initView()，danmuLoad 行先获焦，各 *Text 按上表初值填写。
 *   f11745N: ActivitySettingDanmuBinding —— 高置信。
 *   f11746O: String[] —— 高置信：select_danmu_speed，本文件改名 danmuSpeed。
 *   f11747P: String[] —— 高置信：select_danmu_control，本文件改名 danmuControl。
 *   f11744Q: static final int = 0 —— 合成常量，无意义，已略。
 *   implements p171z3.f / p171z3.g / p171z3.e —— dex 证据但无法还原：三个空标记接口，
 *     是滑块框工厂对 Activity 的宿主类型断言（dialog_danmu_line 断言 f，
 *     dialog_danmu_size 断言 g，dialog_danmu_alpha 断言 e；见分报告 §1.3），
 *     原名不可恢复、类型不存在于项目中，故本文件不写 implements，见“仍缺什么”。
 *
 * 仍缺什么：
 *   1. ~~布局 activity_setting_danmu.xml 尚未恢复进项目 leanback res，~~已恢复（2026-12-09，见 JADX-FULL-DECOMPILE.md §10）；
 *      ActivitySettingDanmuBinding 编译时才能生成，本文件目前不可编译（另缺 selector_image 1 个 drawable 与 29 个 id 定义中的 10 个，见 §10.4）。
 *   2. ~~三个滑块框（dialog_danmu_size / dialog_danmu_line / dialog_danmu_alpha，
 *      各含一个 Slider，见 res/layout/dialog_danmu_*.xml 解码原文）~~已补（2026-12-10）：
 *      新建通用 SliderDialog（leanback ui/dialog/，复用 SpeedDialog 模式：
 *      MaterialAlertDialogBuilder + 透明背景 + ENTER 关闭），3 个 case 按 dex
 *      参数填入（布局名、初值、h.a() 回调）；三个布局已恢复进 leanback res。
 *      订正：早期报告称 O3.e 按键监听是“按 BACK 关闭”，2026-12-10 核对
 *      media3 androidx.media3.session.legacy.b.L(KeyEvent) 后确认是 ENTER
 *      （keyCode 23/66/62/160 = DPAD_CENTER/ENTER/SPACE/NUMPAD_ENTER），
 *      与项目 KeyUtil.isEnterKey 完全一致，见 SliderDialog 头注。
 *      三个空标记接口 p171z3.e/f/g（dex 工厂对 Activity 的宿主类型断言）
 *      仍未补：原名不可恢复、类型不存在于项目中；SliderDialog 不做该强转，
 *      功能上不需要，留待以后如有需要再议。
 *   3. 上游 Setting.java 无弹幕 getter，是否补 typed getter 待定（不影响本文件）。
 */
package com.fongmi.android.tv.ui.activity;

import androidx.viewbinding.ViewBinding;

import com.fongmi.android.tv.R;
import com.fongmi.android.tv.databinding.ActivitySettingDanmuBinding;
import com.fongmi.android.tv.ui.base.BaseActivity;
import com.fongmi.android.tv.ui.dialog.SliderDialog;
import com.fongmi.android.tv.utils.ResUtil;
import com.github.catvod.utils.Prefers;

public class SettingDanmuActivity extends BaseActivity {

    private ActivitySettingDanmuBinding mBinding;
    private String[] danmuSpeed;
    private String[] danmuControl;

    @Override
    protected ViewBinding getBinding() {
        return mBinding = ActivitySettingDanmuBinding.inflate(getLayoutInflater());
    }

    @Override
    protected void initView() {
        mBinding.danmuLoad.requestFocus();
        mBinding.danmuLoadText.setText(getSwitch(isDanmuLoad()));
        mBinding.danmuSizeText.setText(String.valueOf(getDanmuSize()));
        mBinding.danmuLineText.setText(String.valueOf(getDanmuLine()));
        mBinding.danmuAlphaText.setText(String.valueOf(getDanmuAlpha()));
        danmuSpeed = ResUtil.getStringArray(R.array.select_danmu_speed);
        mBinding.danmuSpeedText.setText(danmuSpeed[Math.min(Math.max(Prefers.getInt("danmu_speed", 2), 0), 3)]);
        danmuControl = ResUtil.getStringArray(R.array.select_danmu_control);
        mBinding.danmuControlText.setText(danmuControl[getDanmuControl()]);
    }

    @Override
    protected void initEvent() {
        mBinding.danmuSize.setOnClickListener(v -> onRowClick(0));
        mBinding.danmuLine.setOnClickListener(v -> onRowClick(1));
        mBinding.danmuLoad.setOnClickListener(v -> onRowClick(2));
        mBinding.danmuAlpha.setOnClickListener(v -> onRowClick(3));
        mBinding.danmuSpeed.setOnClickListener(v -> onRowClick(4));
        mBinding.danmuControl.setOnClickListener(v -> onRowClick(5));
    }

    private void onRowClick(int index) {
        switch (index) {
            case 0:
                // OKTV 2026-12-10：弹幕字号滑块框。dex：new o(activity, 9) 创建 dialog_danmu_size，
                //   Slider 初值 getDanmuSize()，变化回调 O3.d(o, 3) → h.a() case 3：
                //   值四舍五入到 2 位小数后写 danmu_size，同时更新 danmuSizeText；
                //   按键监听 O3.e(o, 3) 按 ENTER 关闭（见 SliderDialog 头注的订正，
                //   早期报告误写为 BACK）。实现用新建的通用 SliderDialog。
                SliderDialog.create(this, R.layout.dialog_danmu_size).value(getDanmuSize()).listener((slider, value, fromUser) -> {
                    float size = Math.round(value * 100) / 100f;
                    Prefers.put("danmu_size", size);
                    mBinding.danmuSizeText.setText(String.valueOf(size));
                }).show();
                break;
            case 1:
                // OKTV 2026-12-10：弹幕行数滑块框。dex：new P5.c(activity, 9) 走默认分支创建 dialog_danmu_line，
                //   Slider 初值 getDanmuLine()，变化回调 O3.d(c, 2) → h.a() case 2：
                //   取整后写 danmu_line，同时更新 danmuLineText；按键监听 O3.e(c, 2) 按 ENTER 关闭。
                SliderDialog.create(this, R.layout.dialog_danmu_line).value(getDanmuLine()).listener((slider, value, fromUser) -> {
                    int line = (int) value;
                    Prefers.put("danmu_line", line);
                    mBinding.danmuLineText.setText(String.valueOf(line));
                }).show();
                break;
            case 2:
                Prefers.put("danmu_load", !isDanmuLoad());
                mBinding.danmuLoadText.setText(getSwitch(isDanmuLoad()));
                break;
            case 3:
                // OKTV 2026-12-10：弹幕透明度滑块框。dex：new o(activity, 8) 创建 dialog_danmu_alpha，
                //   Slider 初值 getDanmuAlpha()，变化回调 O3.d(o, 1) → h.a() case 1：
                //   取整后写 danmu_alpha，同时更新 danmuAlphaText；按键监听 O3.e(o, 1) 按 ENTER 关闭。
                SliderDialog.create(this, R.layout.dialog_danmu_alpha).value(getDanmuAlpha()).listener((slider, value, fromUser) -> {
                    int alpha = (int) value;
                    Prefers.put("danmu_alpha", alpha);
                    mBinding.danmuAlphaText.setText(String.valueOf(alpha));
                }).show();
                break;
            case 4: {
                int speed = Math.min(Math.max(Prefers.getInt("danmu_speed", 2), 0), 3);
                speed = speed != danmuSpeed.length - 1 ? speed + 1 : 0;
                Prefers.put("danmu_speed", speed);
                mBinding.danmuSpeedText.setText(danmuSpeed[speed]);
                break;
            }
            default: {
                int control = getDanmuControl();
                control = control != danmuControl.length - 1 ? control + 1 : 0;
                Prefers.put("danmu_control", control);
                mBinding.danmuControlText.setText(danmuControl[control]);
                break;
            }
        }
    }

    private String getSwitch(boolean value) {
        return getString(value ? R.string.setting_on : R.string.setting_off);
    }

    private static float getDanmuSize() {
        return Math.min(Math.max(Prefers.getFloat("danmu_size", 1.0f), 0.6f), 2.0f);
    }

    private static int getDanmuLine() {
        return Math.min(Math.max(Prefers.getInt("danmu_line", 4), 1), 15);
    }

    private static int getDanmuAlpha() {
        return Math.min(Math.max(Prefers.getInt("danmu_alpha", 90), 10), 100);
    }

    private static int getDanmuControl() {
        return Math.min(Math.max(Prefers.getInt("danmu_control", 1), 0), 1);
    }

    private static boolean isDanmuLoad() {
        return Prefers.getBoolean("danmu_load", true);
    }
}
