/*
 * Restored from upstream anchor FongMi/TV commit 0848ae16a1f99bc1360d285c23df3bfdf63567fe (2026-01-28, 5.1.6/516).
 * Upstream file: app/src/mobile/java/com/fongmi/android/tv/ui/fragment/SettingFragment.java
 * OKTV 5.1.6 standard branch: baseline is the 5.1.6 APK (com.fongmi.android.tv,
 * SHA256 76fdb7edfc46cab43a3d6ead66822f97be2e6b06cf15e5bf200395360d372d17).
 * This file is the upstream 5.1.6 source, except for this header, the
 * OKTV onConfigEvent added 2026-12-11 (dex S3/u.java, see
 * JADX-FULL-DECOMPILE.md §13), the custom row added 2026-12-13
 * (dex S3/u case 3: change(3) to SettingCustomFragment, see §18;
 * the builtin-download toggle row temporarily placed here on
 * 2026-12-13 has moved back to that page) and the row-set alignment
 * to dex on 2026-12-14 (see §19): incognito/size rows removed (they
 * live on SettingCustomFragment in dex), backup/restore rows merged
 * into the backupRestore entry row (change(4) to BackupFragment,
 * dex case 9), about row added (dex case 4), transmit/pull header
 * icons added (dex cases 7/8), version row no longer clickable
 * (dex binding does not store the version row). Known
 * APK-vs-upstream differences are listed in RESTORE-5.1.6.md, not
 * silently patched here. Do NOT merge FongMi/TV 5.9.3 features into it.
 */
package com.fongmi.android.tv.ui.fragment;

import android.app.Activity;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.viewbinding.ViewBinding;

import com.fongmi.android.tv.BuildConfig;
import com.fongmi.android.tv.R;
import com.fongmi.android.tv.Setting;
import com.fongmi.android.tv.api.config.LiveConfig;
import com.fongmi.android.tv.api.config.VodConfig;
import com.fongmi.android.tv.api.config.WallConfig;
import com.fongmi.android.tv.bean.Config;
import com.fongmi.android.tv.bean.Live;
import com.fongmi.android.tv.bean.Site;
import com.fongmi.android.tv.databinding.FragmentSettingBinding;
import com.fongmi.android.tv.event.ConfigEvent;
import com.fongmi.android.tv.event.RefreshEvent;
import com.fongmi.android.tv.impl.Callback;
import com.fongmi.android.tv.impl.ConfigCallback;
import com.fongmi.android.tv.impl.LiveCallback;
import com.fongmi.android.tv.impl.SiteCallback;
import com.fongmi.android.tv.server.Server;
import com.fongmi.android.tv.ui.activity.HomeActivity;
import com.fongmi.android.tv.ui.base.BaseFragment;
import com.fongmi.android.tv.ui.dialog.ConfigDialog;
import com.fongmi.android.tv.ui.dialog.HistoryDialog;
import com.fongmi.android.tv.ui.dialog.LiveDialog;
import com.fongmi.android.tv.ui.dialog.SiteDialog;
import com.fongmi.android.tv.ui.dialog.SyncDialog;
import com.fongmi.android.tv.ui.dialog.TransmitActionDialog;
import com.fongmi.android.tv.utils.FileChooser;
import com.fongmi.android.tv.utils.FileUtil;
import com.fongmi.android.tv.utils.Notify;
import com.fongmi.android.tv.utils.PermissionUtil;
import com.github.catvod.bean.Doh;
import com.github.catvod.net.OkHttp;
import com.github.catvod.utils.Path;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import okhttp3.FormBody;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;

public class SettingFragment extends BaseFragment implements ConfigCallback, SiteCallback, LiveCallback {

    private FragmentSettingBinding mBinding;
    private int transmit = -1;
    private int type;

    public static SettingFragment newInstance() {
        return new SettingFragment();
    }

    private int getDohIndex() {
        return Math.max(0, VodConfig.get().getDoh().indexOf(Doh.objectFrom(Setting.getDoh())));
    }

    private String[] getDohList() {
        List<String> list = new ArrayList<>();
        for (Doh item : VodConfig.get().getDoh()) list.add(item.getName());
        return list.toArray(new String[0]);
    }

    private HomeActivity getRoot() {
        return (HomeActivity) requireActivity();
    }

    @Override
    protected ViewBinding getBinding(@NonNull LayoutInflater inflater, @Nullable ViewGroup container) {
        return mBinding = FragmentSettingBinding.inflate(inflater, container, false);
    }

    @Override
    protected void initView() {
        EventBus.getDefault().register(this);
        mBinding.vodUrl.setText(VodConfig.getDesc());
        mBinding.liveUrl.setText(LiveConfig.getDesc());
        mBinding.wallUrl.setText(WallConfig.getDesc());
        mBinding.dohText.setText(getDohList()[getDohIndex()]);
        // dex t0() 硬编码 versionText="5.1.6"、aboutText="mobile-arm64_v8a"；
        // 项目用 BuildConfig 同值生成（versionName 与 flavor 组合），
        // 32 位包 aboutText 自动为 mobile-armeabi_v7a。
        mBinding.versionText.setText(BuildConfig.VERSION_NAME);
        mBinding.aboutText.setText(BuildConfig.FLAVOR_mode + "-" + BuildConfig.FLAVOR_abi);
        setCacheText();
    }

    private void setCacheText() {
        FileUtil.getCacheSize(new Callback() {
            @Override
            public void success(String result) {
                mBinding.cacheText.setText(result);
            }
        });
    }

    @Override
    protected void initEvent() {
        // 绑定顺序照 dex r0()（case 0/2/5/6/7/8/9/11/10/12/13/14/15/16/1/3/4，
        // 长按 S3/r case 1/2/3/0/4）。
        mBinding.vod.setOnClickListener(this::onVod);
        mBinding.vod.setOnLongClickListener(this::onVodEdit);
        mBinding.live.setOnClickListener(this::onLive);
        mBinding.live.setOnLongClickListener(this::onLiveEdit);
        mBinding.wall.setOnClickListener(this::onWall);
        mBinding.wall.setOnLongClickListener(this::onWallEdit);
        mBinding.cache.setOnClickListener(this::onCache);
        mBinding.cache.setOnLongClickListener(this::onCacheLong);
        mBinding.transmit.setOnClickListener(this::onTransmit);
        mBinding.pull.setOnClickListener(this::onPull);
        mBinding.backupRestore.setOnClickListener(this::onBackupRestore);
        mBinding.player.setOnClickListener(this::onPlayer);
        mBinding.vodHome.setOnClickListener(this::onVodHome);
        mBinding.liveHome.setOnClickListener(this::onLiveHome);
        mBinding.vodHistory.setOnClickListener(this::onVodHistory);
        mBinding.liveHistory.setOnClickListener(this::onLiveHistory);
        mBinding.wallDefault.setOnClickListener(this::setWallDefault);
        mBinding.wallRefresh.setOnClickListener(this::setWallRefresh);
        mBinding.wallRefresh.setOnLongClickListener(this::onWallHistory);
        mBinding.doh.setOnClickListener(this::setDoh);
        mBinding.custom.setOnClickListener(this::onCustom);
        mBinding.about.setOnClickListener(this::onAbout);
    }

    @Override
    public void setConfig(Config config) {
        if (config.getUrl().startsWith("file")) {
            PermissionUtil.requestFile(this, allGranted -> load(config));
        } else {
            load(config);
        }
    }

    private void load(Config config) {
        switch (config.getType()) {
            case 0:
                VodConfig.load(config, getCallback(0));
                break;
            case 1:
                LiveConfig.load(config, getCallback(1));
                break;
            case 2:
                Setting.putWall(0);
                WallConfig.load(config, getCallback(2));
                break;
        }
    }

    private Callback getCallback(int type) {
        return new Callback() {
            @Override
            public void start() {
                Notify.progress(requireActivity());
            }

            @Override
            public void success(String result) {
                Notify.show(result);
            }

            @Override
            public void success() {
                setConfig(type);
            }

            @Override
            public void error(String msg) {
                Notify.show(msg);
                setConfig(type);
            }
        };
    }

    private void setConfig(int type) {
        setCacheText();
        Notify.dismiss();
        RefreshEvent.config();
        if (type == 0) RefreshEvent.video();
    }

    @Override
    public void setSite(Site item) {
        VodConfig.get().setHome(item);
        RefreshEvent.video();
    }

    @Override
    public void setLive(Live item) {
        LiveConfig.get().setHome(item);
    }

    private void onVod(View view) {
        ConfigDialog.create(this).launcher(launcher).type(type = 0).show();
    }

    private void onLive(View view) {
        ConfigDialog.create(this).launcher(launcher).type(type = 1).show();
    }

    private void onWall(View view) {
        ConfigDialog.create(this).launcher(launcher).type(type = 2).show();
    }

    private boolean onVodEdit(View view) {
        ConfigDialog.create(this).launcher(launcher).type(type = 0).edit().show();
        return true;
    }

    private boolean onLiveEdit(View view) {
        ConfigDialog.create(this).launcher(launcher).type(type = 1).edit().show();
        return true;
    }

    private boolean onWallEdit(View view) {
        ConfigDialog.create(this).launcher(launcher).type(type = 2).edit().show();
        return true;
    }

    private void onVodHome(View view) {
        SiteDialog.create(this).all().show();
    }

    private void onLiveHome(View view) {
        LiveDialog.create(this).action().show();
    }

    private void onVodHistory(View view) {
        HistoryDialog.create(this).type(type = 0).show();
    }

    private void onLiveHistory(View view) {
        HistoryDialog.create(this).type(type = 1).show();
    }

    private void onPlayer(View view) {
        getRoot().change(2);
    }

    // dex S3/u case 7：transmit 图标，请求写存储权限后弹推送动作框
    // （F3.c case 2，dim 0）。
    private void onTransmit(View view) {
        PermissionUtil.requestFile(this, granted -> {
            if (granted) TransmitActionDialog.create(this).launcher(launcher).mode(mode -> transmit = mode).show();
        });
    }

    // dex S3/u case 8：pull 图标，确认框（transmit_pull_restore /
    // transmit_pull_restore_desc），确认后 SyncDialog type="pull_restore"，
    // 表单 ip=本机地址（http://<ip>:<port>，即 Server.getAddress()）。
    private void onPull(View view) {
        new MaterialAlertDialogBuilder(requireActivity()).setTitle(R.string.transmit_pull_restore).setMessage(R.string.transmit_pull_restore_desc).setPositiveButton(R.string.dialog_positive, (dialog, which) -> {
            FormBody.Builder builder = new FormBody.Builder();
            builder.add("ip", Server.get().getAddress());
            SyncDialog.create().transmit("pull_restore", builder.build()).show(requireActivity());
            dialog.dismiss();
        }).show();
    }

    // dex S3/u case 9: backupRestore row opens BackupFragment
    // (home pager position 4).
    private void onBackupRestore(View view) {
        getRoot().change(4);
    }

    // dex S3/u case 4：about 行点击，aboutText 暂显公众号名，3000ms 后
    // 恢复 flavor 文案（R3.O case 5）。
    private void onAbout(View view) {
        if (!mBinding.aboutText.getText().toString().equals("公众号-OK猫开发")) {
            mBinding.aboutText.setText("公众号-OK猫开发");
        }
        mBinding.aboutText.postDelayed(() -> mBinding.aboutText.setText(BuildConfig.FLAVOR_mode + "-" + BuildConfig.FLAVOR_abi), 3000);
    }

    private void setWallDefault(View view) {
        Setting.putWall(Setting.getWall() == 4 ? 1 : Setting.getWall() + 1);
        RefreshEvent.wall();
    }

    private void setWallRefresh(View view) {
        Setting.putWall(0);
        WallConfig.get().load(getCallback(2));
    }

    private boolean onWallHistory(View view) {
        HistoryDialog.create(this).type(type = 2).show();
        return true;
    }

    // dex S3/u case 3: custom row opens SettingCustomFragment
    // (home pager position 3).
    private void onCustom(View view) {
        getRoot().change(3);
    }

    private void setDoh(View view) {
        new MaterialAlertDialogBuilder(requireActivity()).setTitle(R.string.setting_doh).setNegativeButton(R.string.dialog_negative, null).setSingleChoiceItems(getDohList(), getDohIndex(), (dialog, which) -> {
            setDoh(VodConfig.get().getDoh().get(which));
            dialog.dismiss();
        }).show();
    }

    private void setDoh(Doh doh) {
        OkHttp.dns().setDoh(doh);
        Setting.putDoh(doh.toString());
        mBinding.dohText.setText(doh.getName());
    }

    // dex S3/u case 6 + 回调 S3/t case 2：清缓存目录，清点播配置 json
    // 并保存，刷新 cacheText。
    private void onCache(View view) {
        FileUtil.clearCache(new Callback() {
            @Override
            public void success() {
                VodConfig.get().getConfig().json("").save();
                setCacheText();
            }
        });
    }

    // dex S3/r case 0 + 回调 S3/t case 3：清缓存目录，刷新 cacheText，
    // 清点播配置 json 并保存，非空则重新加载该配置。
    private boolean onCacheLong(View view) {
        FileUtil.clearCache(new Callback() {
            @Override
            public void success() {
                setCacheText();
                Config config = VodConfig.get().getConfig().json("").save();
                if (!config.isEmpty()) setConfig(config);
            }
        });
        return true;
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onRefreshEvent(RefreshEvent event) {
        if (event.getType() != RefreshEvent.Type.CONFIG) return;
        mBinding.vodUrl.setText(VodConfig.getDesc());
        mBinding.liveUrl.setText(LiveConfig.getDesc());
        mBinding.wallUrl.setText(WallConfig.getDesc());
    }

    // OKTV-only EventBus entry — no upstream equivalent. Restored 2026-12-11 from
    // JADX full decompile. 手机版 dex 里没有 SettingFragment.java 文件——R8 已把
    // 它合并进 S3/u.java（extends P3.d 即 BaseFragment，inflate R.layout.fragment_setting，
    // 见 rea-apk/jadx/mobile/sources/S3/u.java:q0()）；EventBus 索引
    // rea-apk/jadx/mobile/sources/p180z3/f.java:39 登记 u.class 的 onConfigEvent，
    // dex 体在 u.java:92-100。
    // dex 体：类型不是 COMMON（z3.c.f20375i，枚举名与顺序见 p180z3/c.java）直接
    //   返回；然后 w0() + 三行 setText。w0()（u.java:3809）=
    //   U3.u.a(new O(new t(this, 0), 13))，其中 U3.u.a 是后台线程池执行
    //   （== App.execute），R3.O case 13 在后台算缓存目录大小并格式化
    //   （U3.f.h(K7.a.c()) == FileUtil.getDirectorySize(Path.cache())），
    //   App.a 回主线程（== App.post，u.java 用 App.a，leanback 用 App.b，
    //   只是 R8 改名不同）调 R0.S case 7 → t.Z(str)，t.Z 的 case 0 分支写
    //   cacheText（== Callback.success(String)），与 FileUtil.getCacheSize +
    //   setCacheText() 逐项一致。13 只是 R8 合并 Runnable R3.O 的分发号，
    //   不是优先级/任务类型。
    //   三行 setText 与 initView/onRefreshEvent 同源同序：vodUrl←VodConfig
    //   desc（dex f19291G），liveUrl←LiveConfig desc（f19308y），
    //   wallUrl←WallConfig desc（f19295K），由 dex u.java:3764-3766 的三行
    //   同序赋值交叉验证。
    // 注意：与 leanback SettingActivity 不同，dex 里本方法没有 super 调用——
    //   P3.d（BaseFragment）没有 onConfigEvent（mobile dex 全树 grep 只有
    //   P3.b/BaseActivity、S3/G、S3/u、HomeActivity 四处有此方法），故此处
    //   不写 @Override、不调 super，只保留 dex 自带的 @Subscribe。
    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onConfigEvent(ConfigEvent event) {
        if (event.getType() != ConfigEvent.Type.COMMON) return;
        setCacheText();
        mBinding.vodUrl.setText(VodConfig.getDesc());
        mBinding.liveUrl.setText(LiveConfig.getDesc());
        mBinding.wallUrl.setText(WallConfig.getDesc());
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        if (hidden) return;
        setCacheText();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        EventBus.getDefault().unregister(this);
    }

    private final ActivityResultLauncher<Intent> launcher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
        if (result.getResultCode() != Activity.RESULT_OK || result.getData() == null || result.getData().getData() == null) return;
        String path = FileChooser.getPathFromUri(result.getData().getData());
        // dex A0/C0036u default：transmit 模式位 0=推送 apk、1=推送壁纸
        // 文件（multipart），其余为配置选文件。模式位 dex 是静态
        // N6.h.f4766o，项目用实例字段 transmit（默认 -1）。
        if (transmit == 0 || transmit == 1) {
            File file = new File(path);
            MultipartBody.Builder builder = new MultipartBody.Builder();
            builder.setType(MultipartBody.FORM);
            builder.addFormDataPart("name", file.getName());
            builder.addFormDataPart("files-0", file.getName(), RequestBody.create(file, MediaType.parse("multipart/form-data")));
            SyncDialog.create().transmit(transmit == 0 ? "apk" : "wall_config", builder.build()).show(requireActivity());
            transmit = -1;
        } else {
            setConfig(Config.find("file:/" + path.replace(Path.rootPath(), ""), type));
        }
    });
}
