/*
 * SettingCustomActivity（leanback 电视版）—— OKTV 5.1.6 稳定分支独有，
 * 上游 5.1.6 全树无此文件（上游电视版只有 SettingActivity / SettingPlayerActivity）。
 * leanback manifest 已声明 .ui.activity.SettingCustomActivity。
 *
 * 来源：5.1.6 电视版 APK（leanback-arm64_v8a）经 JADX 0.8.0 全量反编译（2026-12-08），证据：
 *   ~/workspace/rea-apk/jadx/leanback/sources/com/fongmi/android/tv/ui/activity/SettingCustomActivity.java
 *   （4751 行；J()/K()/L()/R()/S()；K() 的 19 个点按监听在 dex 里是同一个匿名类 G，
 *   JADX 把它内联复制了 19 份，另有 2 个长按监听是同一类 G 的 onLongClick 分支，
 *   本文件去重为一个 onRowClick(int) 与一个 onRowLongClick(int) 方法）
 *   布局（apktool 解码原文，2026-12-09 已恢复进项目 leanback res）：
 *   ~/workspace/rea-apk/variants/leanback-arm64_v8a/apktool-decoded/res/layout/activity_setting_custom.xml
 *   19 行（size/cacheDir/episode/reset/display/playSpeed/pressSpeed/fullscreenMenuKey/
 *   homeSiteLock/smallWindowBackKey/incognito/homeMenuKey/aggregatedSearch/homeUI/
 *   homeButtons/homeHistory/searchUI/removeAd/setLanguage），与 dex J() 的取 id 顺序一致。
 *
 * 行→动作映射（dex K() 的 switch，case 号即行号；行名由绑定字段→布局 id 确定，
 * 绑定类 p133t3/d 的构造参数顺序与 J() 的 inflate 顺序一一对应）：
 *   0 size 行 → 循环 size（默认 2），选项 select_size，改后 post RefreshEvent.size()
 *   1 cacheDir 行 → 先请求写存储权限，授权后弹缓存目录选择框（已补，见 onRowClick case 1）
 *   2 episode 行 → 循环 episode（默认 1），选项 select_episode
 *   3 reset 行 → 恢复出厂确认框 dialog_reset_app（已补：确认动作，见 onRowClick case 3）
 *   4 display 行 → 播放显示项列表框（已补，见 onRowClick case 4）
 *   5 playSpeed 行 → 播放速度滑块框（已补，见 onRowClick case 5）；长按恢复 1.0
 *   6 pressSpeed 行 → 长按速度滑块框（已补，见 onRowClick case 6）；长按恢复 3.0
 *   7 fullscreenMenuKey 行 → 循环 fullscreen_menu_key（默认 0），选项 select_fullscreen_menu_key
 *   8 homeSiteLock 行 → 开关 home_site_lock（默认 false）
 *   9 smallWindowBackKey 行 → 循环 small_window_back_key（默认 0），选项同名数组
 *   10 incognito 行 → 开关 incognito（默认 false）
 *   11 homeMenuKey 行 → 首页菜单键列表框（已补，见 onRowClick case 11）
 *   12 aggregatedSearch 行 → 开关 aggregated_search（默认 false）
 *   13 homeUI 行 → 循环 home_ui（默认 1），选项 select_home_ui
 *   14 homeButtons 行 → 首页按钮列表框（已补，见 onRowClick case 14）
 *   15 homeHistory 行 → 开关 home_history（默认 true）
 *   16 searchUI 行 → 循环 search_ui（默认 1），选项 select_search_ui
 *   17 removeAd 行 → 开关 remove_advert（默认 true）
 *   18 setLanguage 行 → 语言列表框（已补，见 onRowClick case 18）
 *
 * 配置键与取值（dex 证据；上游 Setting.java 没有 home_ui/search_ui/home_history/
 * home_site_lock/fullscreen_menu_key/home_menu_key/press_speed 这些 getter，
 * dex 取值函数在 R8 合并类 com.bumptech.glide.f 中，原属类不可考，
 * 故本文件直接用 Prefers + 同款钳制/默认值还原）：
 *   size / episode / small_window_back_key：Prefers.getInt(key, 2/1/0)
 *   play_speed：Prefers.getFloat("play_speed", 1.0f)；press_speed：getFloat(..., 3.0f)，钳制 2~5
 *   home_ui：getInt("home_ui", 1)；search_ui：getInt("search_ui", 1)
 *   fullscreen_menu_key：getInt("fullscreen_menu_key", 0)；home_menu_key：getInt("home_menu_key", 0)
 *   home_history：getBoolean("home_history", true)；home_site_lock：getBoolean("home_site_lock", false)
 *   incognito / aggregated_search：getBoolean(key, false)；remove_advert：getBoolean("remove_advert", true)
 *   thunder_cache_dir：Prefers.getString("thunder_cache_dir", "")；language：getInt("language", 按系统语言默认)
 *
 * 方法/字段清单（dex 证据）：
 *   J() —— 高置信：getBinding()，inflate R.layout.activity_setting_custom，
 *     取 19 行 + 16 个 *Text（ActivitySettingCustomBinding；language 行只有 languageText）。
 *   K() —— 高置信：initEvent()，19 行点按 + 2 行长按，共用分发（见上表）。
 *   L() —— 高置信：initView()，setLanguage 行先获焦，各 *Text 按上表初值填写。
 *   R(float) —— 高置信：静态方法，String.format(Locale, "%.2f", f)，供速度类 *Text 用。
 *     本文件改名 formatSpeed（dex 里方法名 R 与 String[] 字段 R 同名，易混淆）。
 *   S(boolean) —— 高置信：getString(on/off)，供开关类 *Text 用。
 *   f11738N: ActivitySettingCustomBinding —— 高置信。
 *   f11739O~f11742R、T: String[] —— 高置信：依次为 select_size / select_episode /
 *     select_fullscreen_menu_key / select_small_window_back_key / select_home_ui /
 *     select_search_ui，本文件改名为 sizeOptions 等。
 *   f11737U: static final int = 0 —— 合成常量，无意义，已略。
 *   implements p171z3.l / p171z3.j / p171z3.b / p171z3.r —— dex 证据但无法还原：
 *     四个空标记接口，是各列表框/滑块框工厂对 Activity 的宿主类型断言
 *     （l=首页菜单键列表框 D0.M case 9、j=语言列表框 D0.M case 6、r=播放/长按
 *     速度滑块框、b 未定位到断言点，见分报告 §1.3），原名不可恢复、类型不
 *     存在于项目中，故本文件不写 implements，见“仍缺什么”。
 *
 * 仍缺什么：
 *   1. ~~布局 activity_setting_custom.xml 尚未恢复进项目 leanback res，~~已恢复（2026-12-09，见 JADX-FULL-DECOMPILE.md §10）；
 *      ActivitySettingCustomBinding 编译时才能生成，本文件目前不可编译（另缺 29 个 id 定义中的 19 个，见 §10.4）。
 *   2. ~~7 个框（TODO，见各 case）~~已补（2026-12-10）：
 *      缓存目录选择框（新建通用 SelectDialog，dialog_cache_dir，宽 0.7）、
 *      恢复出厂确认动作（后台线程 Runtime.exec("pm clear " + 包名)，dex
 *      P3.d → C3.c(9) → t7.a.r）、播放显示项列表框（新建 DisplayDialog +
 *      DisplayAdapter，dialog_display，宽 0.4）、播放速度滑块框与长按速度
 *      滑块框（新建通用 SliderDialog，dialog_play_speed / dialog_press_speed）、
 *      首页菜单键列表框（SelectDialog，3 列，宽 0.8）、首页按钮列表框
 *      （新建 HomeButtonsDialog + HomeButtonsAdapter + bean/Button，
 *      dialog_buttons，宽 0.4）、语言列表框（SelectDialog，1 列，宽 0.4；
 *      Lingver 未引入，语言应用改用 AppCompatDelegate，见 App.java）。
 *      框体布局 9 个 + 行布局 5 个 + ic_action_up/down 已恢复进 leanback res；
 *      home_history_short 串已补进 leanback strings.xml 三语文件。
 *      订正：早期报告称 O3.e 按键监听是“按 BACK 关闭”，2026-12-10 核对
 *      media3 b.L(KeyEvent) 后确认是 ENTER，见 SliderDialog 头注。
 *      四个空标记接口 p171z3.l/j/r/b（dex 工厂对 Activity 的宿主类型断言）
 *      仍未补：原名不可恢复、类型不存在于项目中；新建的 Dialog 不做该强转，
 *      功能上不需要，留待以后如有需要再议。
 *   3. 上游 Setting.java 无 home_ui 等 getter，是否补 typed getter 待定（不影响本文件）。
 */
package com.fongmi.android.tv.ui.activity;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;
import androidx.viewbinding.ViewBinding;

import com.fongmi.android.tv.App;
import com.fongmi.android.tv.R;
import com.fongmi.android.tv.databinding.ActivitySettingCustomBinding;
import com.fongmi.android.tv.event.RefreshEvent;
import com.fongmi.android.tv.ui.base.BaseActivity;
import com.fongmi.android.tv.ui.dialog.DisplayDialog;
import com.fongmi.android.tv.ui.dialog.HomeButtonsDialog;
import com.fongmi.android.tv.ui.dialog.SelectDialog;
import com.fongmi.android.tv.ui.dialog.SliderDialog;
import com.fongmi.android.tv.utils.PermissionUtil;
import com.fongmi.android.tv.utils.ResUtil;
import com.github.catvod.utils.Prefers;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class SettingCustomActivity extends BaseActivity {

    private ActivitySettingCustomBinding mBinding;
    private String[] sizeOptions;
    private String[] episodeOptions;
    private String[] fullscreenMenuKeyOptions;
    private String[] smallWindowBackKeyOptions;
    private String[] homeUIOptions;
    private String[] searchUIOptions;

    public static String formatSpeed(float value) {
        return String.format(Locale.getDefault(), "%.2f", value);
    }

    @Override
    protected ViewBinding getBinding() {
        return mBinding = ActivitySettingCustomBinding.inflate(getLayoutInflater());
    }

    @Override
    protected void initView() {
        mBinding.setLanguage.requestFocus();
        sizeOptions = ResUtil.getStringArray(R.array.select_size);
        mBinding.sizeText.setText(sizeOptions[Prefers.getInt("size", 2)]);
        episodeOptions = ResUtil.getStringArray(R.array.select_episode);
        mBinding.episodeText.setText(episodeOptions[Prefers.getInt("episode", 1)]);
        mBinding.playSpeedText.setText(formatSpeed(Prefers.getFloat("play_speed", 1.0f)));
        mBinding.pressSpeedText.setText(formatSpeed(getPressSpeed()));
        fullscreenMenuKeyOptions = ResUtil.getStringArray(R.array.select_fullscreen_menu_key);
        mBinding.fullscreenMenuKeyText.setText(fullscreenMenuKeyOptions[Prefers.getInt("fullscreen_menu_key", 0)]);
        mBinding.homeSiteLockText.setText(getSwitch(Prefers.getBoolean("home_site_lock", false)));
        mBinding.incognitoText.setText(getSwitch(Prefers.getBoolean("incognito", false)));
        smallWindowBackKeyOptions = ResUtil.getStringArray(R.array.select_small_window_back_key);
        mBinding.smallWindowBackKeyText.setText(smallWindowBackKeyOptions[Prefers.getInt("small_window_back_key", 0)]);
        mBinding.homeMenuKeyText.setText(ResUtil.getStringArray(R.array.select_home_menu_key)[Prefers.getInt("home_menu_key", 0)]);
        mBinding.aggregatedSearchText.setText(getSwitch(Prefers.getBoolean("aggregated_search", false)));
        homeUIOptions = ResUtil.getStringArray(R.array.select_home_ui);
        mBinding.homeUIText.setText(homeUIOptions[Prefers.getInt("home_ui", 1)]);
        searchUIOptions = ResUtil.getStringArray(R.array.select_search_ui);
        mBinding.searchUIText.setText(searchUIOptions[Prefers.getInt("search_ui", 1)]);
        mBinding.homeHistoryText.setText(getSwitch(Prefers.getBoolean("home_history", true)));
        mBinding.cacheDirText.setText(Prefers.getString("thunder_cache_dir", ""));
        mBinding.removeAdText.setText(getSwitch(Prefers.getBoolean("remove_advert", true)));
        mBinding.languageText.setText(ResUtil.getStringArray(R.array.select_language)[getLanguageIndex()]);
    }

    @Override
    protected void initEvent() {
        mBinding.size.setOnClickListener(v -> onRowClick(0));
        mBinding.cacheDir.setOnClickListener(v -> onRowClick(1));
        mBinding.episode.setOnClickListener(v -> onRowClick(2));
        mBinding.reset.setOnClickListener(v -> onRowClick(3));
        mBinding.display.setOnClickListener(v -> onRowClick(4));
        mBinding.playSpeed.setOnClickListener(v -> onRowClick(5));
        mBinding.pressSpeed.setOnClickListener(v -> onRowClick(6));
        mBinding.fullscreenMenuKey.setOnClickListener(v -> onRowClick(7));
        mBinding.homeSiteLock.setOnClickListener(v -> onRowClick(8));
        mBinding.smallWindowBackKey.setOnClickListener(v -> onRowClick(9));
        mBinding.incognito.setOnClickListener(v -> onRowClick(10));
        mBinding.homeMenuKey.setOnClickListener(v -> onRowClick(11));
        mBinding.aggregatedSearch.setOnClickListener(v -> onRowClick(12));
        mBinding.homeUI.setOnClickListener(v -> onRowClick(13));
        mBinding.homeButtons.setOnClickListener(v -> onRowClick(14));
        mBinding.homeHistory.setOnClickListener(v -> onRowClick(15));
        mBinding.searchUI.setOnClickListener(v -> onRowClick(16));
        mBinding.removeAd.setOnClickListener(v -> onRowClick(17));
        mBinding.setLanguage.setOnClickListener(v -> onRowClick(18));
        mBinding.playSpeed.setOnLongClickListener(v -> onRowLongClick(0));
        mBinding.pressSpeed.setOnLongClickListener(v -> onRowLongClick(1));
    }

    private void onRowClick(int index) {
        switch (index) {
            case 0: {
                int size = Prefers.getInt("size", 2);
                size = size != sizeOptions.length - 1 ? size + 1 : 0;
                Prefers.put("size", size);
                mBinding.sizeText.setText(sizeOptions[size]);
                RefreshEvent.size();
                break;
            }
            case 1:
                // OKTV 2026-12-10：缓存目录选择框。dex：先 PermissionUtil.requestFile
                //   （即 dex 的 com.bumptech.glide.c.g0）请求写存储权限，授权后走
                //   C3.b(activity, 9)：弹 O3.f(activity, 0) 单列列表框
                //   （dialog_cache_dir，适配器 F case 1，框宽 0.7 屏宽），供选择
                //   thunder_cache_dir。O3.f / C3.b 均是 R8 合并类，实现用新建的
                //   通用 SelectDialog，见 showCacheDirDialog()。
                PermissionUtil.requestFile(this, granted -> {
                    if (granted) showCacheDirDialog();
                });
                break;
            case 2: {
                int episode = Prefers.getInt("episode", 1);
                episode = episode != episodeOptions.length - 1 ? episode + 1 : 0;
                Prefers.put("episode", episode);
                mBinding.episodeText.setText(episodeOptions[episode]);
                break;
            }
            case 3:
                // 恢复出厂确认框的框体按 dex 还原；确认动作 OKTV 2026-12-10 已补：
                //   dex P3.d(activity, 2) → new Thread(new C3.c(9)).start()，
                //   C3.c(9) 走 default 分支执行 pm clear（t7.a.r：
                //   Runtime.getRuntime().exec("pm clear " + 包名)，读 stdout、记退出码）。
                //   项目里没有 shell 执行工具类，照 dex 在后台线程里直接 exec，见 execShell()。
                new MaterialAlertDialogBuilder(this).setTitle(R.string.dialog_reset_app).setMessage(R.string.dialog_reset_app_data).setNegativeButton(R.string.dialog_negative, null).setPositiveButton(R.string.dialog_positive, (dialog, which) -> {
                    new Thread(() -> execShell("pm clear " + getPackageName())).start();
                }).show();
                break;
            case 4:
                // OKTV 2026-12-10：播放显示项列表框。dex：new P5.c(activity, 10) 创建 dialog_display，
                //   适配器 C0578l（5 项：play_time / play_netspeed / play_duration /
                //   play_video_title / play_mini_progress），单列、框宽 0.4 屏宽，
                //   仅列表非空时 show。实现用新建的 DisplayDialog + DisplayAdapter。
                DisplayDialog.create(this).show();
                break;
            case 5:
                // OKTV 2026-12-10：播放速度滑块框。dex：new o(activity, 10) 创建滑块框，Slider 初值
                //   Math.max(((int) (Prefers.getFloat("play_speed", 1.0f) / 0.25f)) * 0.25f, 0.5f)，
                //   变化回调 O3.d(o, 4) → h.a() case 4：写 play_speed 并更新 playSpeedText；
                //   按键监听 O3.e(o, 4) 按 ENTER 关闭（见 SliderDialog 头注的订正）。
                //   实现用新建的通用 SliderDialog。
                SliderDialog.create(this, R.layout.dialog_play_speed).value(Math.max(((int) (Prefers.getFloat("play_speed", 1.0f) / 0.25f)) * 0.25f, 0.5f)).listener((slider, value, fromUser) -> {
                    Prefers.put("play_speed", value);
                    mBinding.playSpeedText.setText(formatSpeed(value));
                }).show();
                break;
            case 6:
                // OKTV 2026-12-10：长按速度滑块框。dex：new P5.c(activity, 11) 创建 dialog_press_speed，
                //   Slider 初值 Math.max(((int) (getPressSpeed() / 0.5f)) * 0.5f, 0.5f)，
                //   变化回调 O3.d(c, 5) → h.a() 默认分支：写 press_speed 并更新 pressSpeedText；
                //   按键监听 O3.e(c, 5) 按 ENTER 关闭。实现用新建的通用 SliderDialog。
                SliderDialog.create(this, R.layout.dialog_press_speed).value(Math.max(((int) (getPressSpeed() / 0.5f)) * 0.5f, 0.5f)).listener((slider, value, fromUser) -> {
                    Prefers.put("press_speed", value);
                    mBinding.pressSpeedText.setText(formatSpeed(value));
                }).show();
                break;
            case 7: {
                int key = Prefers.getInt("fullscreen_menu_key", 0);
                key = key != fullscreenMenuKeyOptions.length - 1 ? key + 1 : 0;
                Prefers.put("fullscreen_menu_key", key);
                mBinding.fullscreenMenuKeyText.setText(fullscreenMenuKeyOptions[key]);
                break;
            }
            case 8:
                Prefers.put("home_site_lock", !Prefers.getBoolean("home_site_lock", false));
                mBinding.homeSiteLockText.setText(getSwitch(Prefers.getBoolean("home_site_lock", false)));
                break;
            case 9: {
                int key = Prefers.getInt("small_window_back_key", 0);
                key = key != smallWindowBackKeyOptions.length - 1 ? key + 1 : 0;
                Prefers.put("small_window_back_key", key);
                mBinding.smallWindowBackKeyText.setText(smallWindowBackKeyOptions[key]);
                break;
            }
            case 10:
                Prefers.put("incognito", !Prefers.getBoolean("incognito", false));
                mBinding.incognitoText.setText(getSwitch(Prefers.getBoolean("incognito", false)));
                break;
            case 11:
                // OKTV 2026-12-10：首页菜单键列表框。dex：new D0.M(activity, 9)，select_home_menu_key，
                //   适配器 F case 4，3 列 GridLayoutManager，item 间距 16，框宽 0.8 屏宽，
                //   dim 0；点按走 U1.k case 3 默认分支：写 home_menu_key、更新
                //   homeMenuKeyText。实现用新建的通用 SelectDialog。
                SelectDialog.create(this, R.layout.dialog_language, R.layout.adapter_menu).items(Arrays.asList(ResUtil.getStringArray(R.array.select_home_menu_key))).columns(3).width(0.8f).select(Prefers.getInt("home_menu_key", 0)).listener(position -> {
                    Prefers.put("home_menu_key", position);
                    mBinding.homeMenuKeyText.setText(ResUtil.getStringArray(R.array.select_home_menu_key)[Prefers.getInt("home_menu_key", 0)]);
                }).show();
                break;
            case 12:
                Prefers.put("aggregated_search", !Prefers.getBoolean("aggregated_search", false));
                mBinding.aggregatedSearchText.setText(getSwitch(Prefers.getBoolean("aggregated_search", false)));
                break;
            case 13: {
                int ui = Prefers.getInt("home_ui", 1);
                ui = ui != homeUIOptions.length - 1 ? ui + 1 : 0;
                Prefers.put("home_ui", ui);
                mBinding.homeUIText.setText(homeUIOptions[ui]);
                break;
            }
            case 14:
                // OKTV 2026-12-10：首页按钮列表框。dex：new P5.c(activity, 8) 走默认分支创建
                //   dialog_buttons，适配器 C0570d，内容为 Button.sortedAll()，
                //   单列、框宽 0.4 屏宽，仅列表非空时 show。
                //   实现用新建的 HomeButtonsDialog + HomeButtonsAdapter + bean/Button。
                HomeButtonsDialog.create(this).show();
                break;
            case 15:
                Prefers.put("home_history", !Prefers.getBoolean("home_history", true));
                mBinding.homeHistoryText.setText(getSwitch(Prefers.getBoolean("home_history", true)));
                break;
            case 16: {
                int ui = Prefers.getInt("search_ui", 1);
                ui = ui != searchUIOptions.length - 1 ? ui + 1 : 0;
                Prefers.put("search_ui", ui);
                mBinding.searchUIText.setText(searchUIOptions[ui]);
                break;
            }
            case 17:
                Prefers.put("remove_advert", !Prefers.getBoolean("remove_advert", true));
                mBinding.removeAdText.setText(getSwitch(Prefers.getBoolean("remove_advert", true)));
                break;
            default:
                // OKTV 2026-12-10：语言列表框。dex：new D0.M(activity, 6)，dialog_language，
                //   select_language，适配器 F case 3，单列、框宽 0.4 屏宽，dim 0；
                //   点按走 U1.k case 2：写 language 偏好、用 Lingver 应用语言、
                //   更新 languageText、1000ms 后重启。Lingver 未引入项目（dex 看不出
                //   其版本），语言应用改用 AppCompatDelegate（见 App.localeForLanguage /
                //   App.applyLanguage），其余照 dex。实现用新建的通用 SelectDialog。
                SelectDialog.create(this, R.layout.dialog_language, R.layout.adapter_language).items(Arrays.asList(ResUtil.getStringArray(R.array.select_language))).columns(1).width(0.4f).select(getLanguageIndex()).listener(position -> {
                    Prefers.put("language", position);
                    AppCompatDelegate.setApplicationLocales(LocaleListCompat.create(App.localeForLanguage(position)));
                    mBinding.languageText.setText(ResUtil.getStringArray(R.array.select_language)[Prefers.getInt("language", getLanguageIndex())]);
                    App.post(App::restart, 1000);
                }).show();
                break;
        }
    }

    private boolean onRowLongClick(int index) {
        // dex：playSpeed 行长按 → play_speed 恢复 1.0；pressSpeed 行长按 → press_speed 恢复 3.0。
        if (index == 0) {
            Prefers.put("play_speed", 1.0f);
            mBinding.playSpeedText.setText(formatSpeed(1.0f));
        } else {
            Prefers.put("press_speed", 3.0f);
            mBinding.pressSpeedText.setText(formatSpeed(3.0f));
        }
        return true;
    }

    // OKTV 2026-12-10：缓存目录选择框。dex O3.f(activity, 0)：
    //   列表 = getCacheDir() + 全部 getExternalCacheDirs() 的绝对路径；
    //   选中序号默认 0，若当前 thunder_cache_dir 在列表里则为其下标；
    //   行布局 adapter_cache_dir（F case 1：当前目录那行设 selected/activated）；
    //   单列、框宽 0.7 屏宽、dim 0。点按 → dex Q3.a case 17：
    //   写 thunder_cache_dir、更新 cacheDirText、1000ms 后重启（App.restart）、关闭框。
    private void showCacheDirDialog() {
        List<String> items = new ArrayList<>();
        items.add(getCacheDir().getAbsolutePath());
        for (File file : getExternalCacheDirs()) {
            // dex 原文无 null 判断；外置存储未挂载时 getExternalCacheDirs() 可能含 null，
            // 此处跳过空项（行为上无差别：null 本无路径可显示）。
            if (file != null) items.add(file.getAbsolutePath());
        }
        int select = items.indexOf(Prefers.getString("thunder_cache_dir", ""));
        if (select < 0) select = 0;
        SelectDialog.create(this, R.layout.dialog_cache_dir, R.layout.adapter_cache_dir).items(items).columns(1).width(0.7f).select(select).markSelected(true).listener(position -> {
            String dir = items.get(position);
            Prefers.put("thunder_cache_dir", dir);
            mBinding.cacheDirText.setText(dir);
            App.post(App::restart, 1000);
        }).show();
    }

    // OKTV 2026-12-10：dex t7.a.r(String) 的等价物：执行 shell 命令并等其结束
    // （dex 还读 stdout、记退出码；此处只保留执行本身）。恢复出厂用：
    // pm clear <包名>。项目里此前没有任何 Runtime.exec 调用。
    private static void execShell(String command) {
        try {
            Process process = Runtime.getRuntime().exec(command);
            process.waitFor();
        } catch (Exception e) {
            e.printStackTrace();
        }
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
}
