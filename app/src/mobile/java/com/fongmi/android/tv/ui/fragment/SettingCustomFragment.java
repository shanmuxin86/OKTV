/*
 * SettingCustomFragment（mobile 手机版）—— OKTV 5.1.6 稳定分支独有，
 * 上游锚点 0848ae16 全树无此文件（上游手机版只有 SettingFragment /
 * SettingPlayerFragment）。2026-12-13 按 dex 恢复（见
 * JADX-FULL-DECOMPILE.md §18、RESTORE-5.1.6.md §9.22）。
 *
 * 来源：5.1.6 手机版 APK（mobile-arm64_v8a，SHA256 76fdb7ed…）JADX 全量
 * 反编译 ~/workspace/rea-apk/jadx/mobile/sources/S3/p.java（4163 行；
 * extends P3.d 即 BaseFragment，q0() inflate fragment_setting_custom，
 * r0() 是 initEvent、t0() 是 initView、v0(boolean) 是开关文案、
 * u0(float) 是速度格式化）。12 个点击监听在 dex 里是同一个匿名类
 * S3/l，JADX 把 switch 内联复制了 12 份；绑定捕获值对 case 号逐项核对
 * （绑定字段经 p160w3/n 构造参数顺序对回布局 id）：
 *   case 0  size 行            → select_size 单选框，改后 RefreshEvent.size()
 *   case 9  playSpeed 行       → dialog_play_speed 滑块框（步长 0.25）
 *   case 10 pressSpeed 行      → dialog_press_speed 滑块框（步长 0.5）
 *   case 11 incognito 行       → 开关 incognito（默认 false）
 *   case 1  aggregatedSearch 行→ 开关 aggregated_search（默认 false）
 *   case 2  homeDisplayName 行 → 开关 home_display_name（默认 true），发 ConfigEvent VOD
 *   case 3  siteSearch 行      → 开关 site_search（默认 true）
 *   case 4  removeAd 行        → 开关 remove_advert（默认 true）
 *   case 5  download 行        → 开关 builtin_download（默认 false），发 ConfigEvent VOD
 *   case 6  debug 行           → 开关 debug（默认 false）；开时打开本地 log.html，
 *                                两种走向都延迟 1000ms 重启
 *   case 7  language 行        → select_language 单选框，应用语言后延迟 1000ms 重启
 *   case 8  reset 行           → 恢复出厂确认框，确认后后台线程 pm clear
 * 布局用 main/res/layout/fragment_setting_custom.xml（apktool 解码原文，
 * 12 行与 dex q0() 取 id 一一对应，无 mobile 覆盖版）。
 *
 * 入口：首页分页 position 3（dex p041f5/d.I()：0=VodFragment、
 * 1=SettingFragment、2=SettingPlayerFragment、3=本页、4=BackupFragment，
 * 2026-12-14 已恢复）。SettingFragment 的
 * custom 行点击 change(3)（dex S3/u case 3）；返回键在 position 3 时
 * change(1) 回设置页（dex HomeActivity.q()）。
 *
 * 与 dex 的已知差异（沿用 leanback SettingCustomActivity 先例）：
 *   - 上游 Setting.java 没有 aggregated_search / home_display_name /
 *     site_search / remove_advert / debug / language / play_speed /
 *     press_speed 的 getter（dex 取值在 R8 合并类 H6.l / R6.g 中），
 *     本文件直接用 Prefers + 同款默认值/钳制还原；size / incognito /
 *     builtin_download 用 Setting 现有读写侧。
 *   - 语言应用 dex 用 Lingver，项目未引入该依赖，改用
 *     AppCompatDelegate（见 App.localeForLanguage）。
 *   - 重启 dex 是 U3.y.h(activity)，项目等价物 App.restart()。
 */
package com.fongmi.android.tv.ui.fragment;

import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;
import androidx.viewbinding.ViewBinding;

import com.fongmi.android.tv.App;
import com.fongmi.android.tv.R;
import com.fongmi.android.tv.Setting;
import com.fongmi.android.tv.databinding.DialogPlaySpeedBinding;
import com.fongmi.android.tv.databinding.DialogPressSpeedBinding;
import com.fongmi.android.tv.databinding.FragmentSettingCustomBinding;
import com.fongmi.android.tv.event.ConfigEvent;
import com.fongmi.android.tv.event.RefreshEvent;
import com.fongmi.android.tv.ui.base.BaseFragment;
import com.fongmi.android.tv.utils.ResUtil;
import com.github.catvod.Proxy;
import com.github.catvod.utils.Prefers;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.Locale;

public class SettingCustomFragment extends BaseFragment {

    private FragmentSettingCustomBinding mBinding;
    private String[] size;
    private String[] language;

    public static SettingCustomFragment newInstance() {
        return new SettingCustomFragment();
    }

    private static String formatSpeed(float value) {
        return String.format(Locale.getDefault(), "%.2f", value);
    }

    private String getSwitch(boolean value) {
        return getString(value ? R.string.setting_on : R.string.setting_off);
    }

    private static float getPressSpeed() {
        return Math.min(Math.max(Prefers.getFloat("press_speed", 3.0f), 2.0f), 5.0f);
    }

    private static int getLanguageIndex() {
        int def;
        if (Locale.getDefault().getLanguage().equals("zh")) {
            def = Locale.getDefault().getCountry().equals("CN") ? 1 : 2;
        } else {
            def = 0;
        }
        return Prefers.getInt("language", def);
    }

    @Override
    protected ViewBinding getBinding(@NonNull LayoutInflater inflater, @Nullable ViewGroup container) {
        return mBinding = FragmentSettingCustomBinding.inflate(inflater, container, false);
    }

    // dex S3/p.t0()：赋值顺序与 dex 一致（debug 在 language 之前）。
    @Override
    protected void initView() {
        mBinding.sizeText.setText((size = ResUtil.getStringArray(R.array.select_size))[Setting.getSize()]);
        mBinding.playSpeedText.setText(formatSpeed(Prefers.getFloat("play_speed", 1.0f)));
        mBinding.pressSpeedText.setText(formatSpeed(getPressSpeed()));
        mBinding.incognitoText.setText(getSwitch(Setting.isIncognito()));
        mBinding.aggregatedSearchText.setText(getSwitch(Prefers.getBoolean("aggregated_search", false)));
        mBinding.homeDisplayNameText.setText(getSwitch(Prefers.getBoolean("home_display_name", true)));
        mBinding.siteSearchText.setText(getSwitch(Prefers.getBoolean("site_search", true)));
        mBinding.removeAdText.setText(getSwitch(Prefers.getBoolean("remove_advert", true)));
        mBinding.downloadText.setText(getSwitch(Setting.isBuiltinDownload()));
        mBinding.debugText.setText(getSwitch(Prefers.getBoolean("debug", false)));
        mBinding.languageText.setText((language = ResUtil.getStringArray(R.array.select_language))[getLanguageIndex()]);
    }

    // dex S3/p.r0()：12 行绑定顺序与 dex 一致。
    @Override
    protected void initEvent() {
        mBinding.size.setOnClickListener(this::setSize);
        mBinding.playSpeed.setOnClickListener(this::setPlaySpeed);
        mBinding.pressSpeed.setOnClickListener(this::setPressSpeed);
        mBinding.incognito.setOnClickListener(this::setIncognito);
        mBinding.aggregatedSearch.setOnClickListener(this::setAggregatedSearch);
        mBinding.homeDisplayName.setOnClickListener(this::setHomeDisplayName);
        mBinding.siteSearch.setOnClickListener(this::setSiteSearch);
        mBinding.removeAd.setOnClickListener(this::setRemoveAd);
        mBinding.download.setOnClickListener(this::setDownload);
        mBinding.debug.setOnClickListener(this::setDebug);
        mBinding.language.setOnClickListener(this::setLanguage);
        mBinding.reset.setOnClickListener(this::onReset);
    }

    // dex case 0：单选框选图片尺寸，改后发 RefreshEvent.size()。
    private void setSize(View view) {
        new MaterialAlertDialogBuilder(requireActivity()).setTitle(R.string.setting_size).setNegativeButton(R.string.dialog_negative, null).setSingleChoiceItems(size, Setting.getSize(), (dialog, which) -> {
            mBinding.sizeText.setText(size[which]);
            Setting.putSize(which);
            RefreshEvent.size();
            dialog.dismiss();
        }).show();
    }

    // dex case 9：播放速度滑块框。确定写滑块值；取消写打开时的初值
    // （dex 负按钮监听的 default 分支写 R3.B.f6306b，即初值本身）。
    // 框 dim 为 0，show 后才给滑块赋初值，均照 dex。
    private void setPlaySpeed(View view) {
        DialogPlaySpeedBinding binding = DialogPlaySpeedBinding.inflate(getLayoutInflater());
        float value = Math.max(((int) (Prefers.getFloat("play_speed", 1.0f) / 0.25f)) * 0.25f, 0.5f);
        AlertDialog dialog = new MaterialAlertDialogBuilder(requireActivity()).setTitle(R.string.setting_play_speed).setView(binding.getRoot()).setPositiveButton(R.string.dialog_positive, (d, which) -> {
            float speed = binding.slider.getValue();
            mBinding.playSpeedText.setText(formatSpeed(speed));
            Prefers.put("play_speed", speed);
            d.dismiss();
        }).setNegativeButton(R.string.dialog_negative, (d, which) -> {
            mBinding.playSpeedText.setText(formatSpeed(value));
            Prefers.put("play_speed", value);
            d.dismiss();
        }).create();
        dialog.getWindow().setDimAmount(0.0f);
        dialog.show();
        binding.slider.setValue(value);
    }

    // dex case 10：长按速度滑块框，同 setPlaySpeed 的结构与取消语义。
    private void setPressSpeed(View view) {
        DialogPressSpeedBinding binding = DialogPressSpeedBinding.inflate(getLayoutInflater());
        float value = Math.max(((int) (getPressSpeed() / 0.5f)) * 0.5f, 0.5f);
        AlertDialog dialog = new MaterialAlertDialogBuilder(requireActivity()).setTitle(R.string.player_speed).setView(binding.getRoot()).setPositiveButton(R.string.dialog_positive, (d, which) -> {
            float speed = binding.slider.getValue();
            mBinding.pressSpeedText.setText(formatSpeed(speed));
            Prefers.put("press_speed", speed);
            d.dismiss();
        }).setNegativeButton(R.string.dialog_negative, (d, which) -> {
            mBinding.pressSpeedText.setText(formatSpeed(value));
            Prefers.put("press_speed", value);
            d.dismiss();
        }).create();
        dialog.getWindow().setDimAmount(0.0f);
        dialog.show();
        binding.slider.setValue(value);
    }

    // dex case 11（default 分支）。
    private void setIncognito(View view) {
        Setting.putIncognito(!Setting.isIncognito());
        mBinding.incognitoText.setText(getSwitch(Setting.isIncognito()));
    }

    // dex case 1。
    private void setAggregatedSearch(View view) {
        Prefers.put("aggregated_search", !Prefers.getBoolean("aggregated_search", false));
        mBinding.aggregatedSearchText.setText(getSwitch(Prefers.getBoolean("aggregated_search", false)));
    }

    // dex case 2：切换后发 ConfigEvent VOD（dex p180z3.d.D()）。
    private void setHomeDisplayName(View view) {
        Prefers.put("home_display_name", !Prefers.getBoolean("home_display_name", true));
        mBinding.homeDisplayNameText.setText(getSwitch(Prefers.getBoolean("home_display_name", true)));
        ConfigEvent.vod();
    }

    // dex case 3。
    private void setSiteSearch(View view) {
        Prefers.put("site_search", !Prefers.getBoolean("site_search", true));
        mBinding.siteSearchText.setText(getSwitch(Prefers.getBoolean("site_search", true)));
    }

    // dex case 4。
    private void setRemoveAd(View view) {
        Prefers.put("remove_advert", !Prefers.getBoolean("remove_advert", true));
        mBinding.removeAdText.setText(getSwitch(Prefers.getBoolean("remove_advert", true)));
    }

    // dex case 5：builtin_download 开关（2026-12-13 第 ③ 步暂放
    // SettingFragment，本次挪回原位）。切换后发 ConfigEvent VOD，
    // 首页下载图标可见性靠 VodFragment 的 onConfigEvent VOD 分支刷新。
    private void setDownload(View view) {
        Setting.putBuiltinDownload(!Setting.isBuiltinDownload());
        mBinding.downloadText.setText(getSwitch(Setting.isBuiltinDownload()));
        ConfigEvent.vod();
    }

    // dex case 6：开时先打开本地日志页；开/关都延迟 1000ms 重启
    // （dex App.b(new S3.n(this, 0), 1000) → U3.y.h(activity)）。
    private void setDebug(View view) {
        Prefers.put("debug", !Prefers.getBoolean("debug", false));
        mBinding.debugText.setText(getSwitch(Prefers.getBoolean("debug", false)));
        if (Prefers.getBoolean("debug", false)) {
            String url = "http://127.0.0.1:" + Proxy.getPort() + "/log.html";
            requireActivity().startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        }
        App.post(App::restart, 1000);
    }

    // dex case 7：单选框选语言，写偏好、应用语言、延迟 1000ms 重启。
    // dex 用 Lingver 应用语言，项目未引入，改用 AppCompatDelegate。
    private void setLanguage(View view) {
        new MaterialAlertDialogBuilder(requireActivity()).setTitle(R.string.setting_language).setNegativeButton(R.string.dialog_negative, null).setSingleChoiceItems(language, getLanguageIndex(), (dialog, which) -> {
            mBinding.languageText.setText(language[which]);
            Prefers.put("language", which);
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.create(App.localeForLanguage(which)));
            dialog.dismiss();
            App.post(App::restart, 1000);
        }).show();
    }

    // dex case 8：恢复出厂确认框；确认后后台线程 pm clear
    // （dex new Thread(new F3.d(8)) → b.R("pm clear " + 包名)）。
    private void onReset(View view) {
        new MaterialAlertDialogBuilder(requireActivity()).setTitle(R.string.dialog_reset_app).setMessage(R.string.dialog_reset_app_data).setNegativeButton(R.string.dialog_negative, null).setPositiveButton(R.string.dialog_positive, (dialog, which) -> {
            new Thread(() -> execShell("pm clear " + requireActivity().getPackageName())).start();
        }).show();
    }

    // 与 leanback SettingCustomActivity 同式：执行 shell 命令并等其结束
    // （dex 还读 stdout、记退出码；此处只保留执行本身）。
    private static void execShell(String command) {
        try {
            Process process = Runtime.getRuntime().exec(command);
            process.waitFor();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
