# 差异清单：OKTV 5.1.6（基准） vs FongMi/TV 5.9.3（参考，不合并）

> 口径说明：5.1.6 一栏来自 APK 解码后的**合并 manifest**（apktool 3.0.3，
> `docs/apk-manifest-5.1.6.xml`），是完整的。5.9.3 一栏来自
> `/tmp/fongmi-tv`（depth 1，提交 `cdc311120b03`，2026-12-06）的
> `app/src/main/AndroidManifest.xml` + `app/src/leanback/AndroidManifest.xml` +
> `app/src/mobile/AndroidManifest.xml` 三个文件直接相加；5.9.3 的 Activity /
> Service 在 main、leanback、mobile 三个 manifest 里分开声明，**只看
> main manifest 会严重低估 5.9.3**，本表已按三个文件合计。库 manifest
> 合并进来的组件未计入 5.9.3 一栏。

## 版本与 SDK

| 项目 | 5.1.6（基准） | 5.9.3（参考） |
|---|---|---|
| versionName / versionCode | 5.1.6 / 516 | 5.9.3 / 593 |
| 应用名 | OKTV | TV |
| 包名 | com.fongmi.android.tv | com.fongmi.android.tv（相同） |
| minSdk | 23 | 24 |
| targetSdk | 28 | 37 |
| compileSdk | 36（manifest `compileSdkVersion`） | 37 |
| AGP | 8.8.2（APK `app-metadata.properties`） | 9.5.3 |
| 签名 | CN=FongMi，2022-07-31 至 2047-07-25 | 上游仓库不含签名（发布用自己的密钥） |

## 权限

5.1.6 共 17 个权限（含 1 个自定义 signature 权限）。

5.1.6 有、5.9.3 三个 manifest 里**都没有**的：

- `ACCESS_COARSE_LOCATION`、`ACCESS_FINE_LOCATION`（定位）
- `USE_BIOMETRIC`、`USE_FINGERPRINT`（生物识别）
- `WAKE_LOCK`
- `com.fongmi.android.tv.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`

**更正**：之前一份报告把 `CAMERA` 列为 APK 独有，是错的。
`CAMERA` 在 5.9.3 的 `app/src/mobile/AndroidManifest.xml` 里有。
DLNA 的 `DLNACastService`（mobile）和 `DLNARendererService`
（leanback）在 5.9.3 里也有，只是按 flavor 分开声明。

5.9.3 有、5.1.6 没有的：

- `ACCESS_LOCAL_NETWORK`
- `FOREGROUND_SERVICE_DATA_SYNC`
- `MANAGE_EXTERNAL_STORAGE`
- `REQUEST_DELETE_PACKAGES`

两者共有的：INTERNET、ACCESS_WIFI_STATE、ACCESS_NETWORK_STATE、
READ_EXTERNAL_STORAGE、WRITE_EXTERNAL_STORAGE、REQUEST_INSTALL_PACKAGES、
CHANGE_WIFI_MULTICAST_STATE、FOREGROUND_SERVICE、
FOREGROUND_SERVICE_MEDIA_PLAYBACK、POST_NOTIFICATIONS。

## 组件

5.1.6：35 个（14 activity、14 service、4 receiver、3 provider）。
5.9.3（三个 manifest 直接合计）：36 个 activity、9 个 service，
另有 receiver / provider 未在此合计（main manifest 只有 1 receiver、
2 provider，flavor manifest 未展开）。

5.1.6 有、5.9.3 三个 manifest 里**都没有**的（真正分支独有）：

- `com.forcetech.service.P2PService` … `P9PService`（共 8 个，
  各自独立进程 `:p2p` … `:p9p`）
- `com.gsoft.mitv.MainActivity`（以 service 形式声明，进程 `:mitv`）
- `com.fongmi.android.tv.ui.activity.MangaActivity`
- `com.fongmi.android.tv.ui.activity.ScanActivity`
  （5.9.3 有扫码依赖，但 manifest 里无此 Activity）
- `com.fongmi.android.tv.ui.activity.DownloadActivity`
  （5.9.3 的下载在别的 Activity / 模块里）
- `com.fongmi.android.tv.ui.activity.FolderActivity`
- `com.fongmi.android.tv.ui.activity.HistoryActivity`
  （5.9.3 对应功能在 CollectActivity / VodActivity 等）
- `com.fongmi.android.tv.receiver.ShortcutReceiver`
- `cat.ereza.customactivityoncrash.provider.CaocInitProvider`
  及 `DefaultErrorActivity`（5.9.3 仍依赖 customactivityoncrash 库，
  但 manifest 声明方式不同）

5.9.3 有、5.1.6 没有的（实验性路线，**本分支不合并**）：

- `RestartActivity`、`WebActivity`、`ExternalActivity`、`CastActivity`、
  `VodActivity`、`CollectActivity`、`SettingActivity`、`ModuleActivity`、
  `SettingPlayerActivity`、`TranslationServicesActivity`、
  `SubtitleServicesActivity`、`SettingOutputActivity`、`SettingPreloadActivity`
- `NodeService`、`.api.node` 模块、`UpdateService`
- 音频/字幕翻译服务、ChatGPT 设置等相关组件与资源

两者共有的核心 Activity：HomeActivity、LiveActivity、VideoActivity、
KeepActivity、SearchActivity、FileActivity、CrashActivity、PlaybackService、
DownloadService（5.9.3 的 DownloadService 在 main manifest 之外，
以模块形式存在，此处按功能对应，不按 manifest 字面）。

## 字符串与资源

- 5.1.6：`res/values/strings.xml` 主表 524 条，89 个 locale，
  `res/` 共 161 个目录，`res/values*` 共 121 个目录。
  去掉 AppCompat / Media3 / Material 等库字符串后约 389 条 app 相关。
- 5.9.3：`app/src/main/res/values/strings.xml` 612 条（`grep -c '<string '`），
  另有 `audio_translation.xml`、`subtitle_service.xml`、`spider_test.xml`
  等 5.9.3 新增的资源文件。
- 共享键中有 22 条值不同，例如：
  - `app_name`：`OKTV` vs `TV`
  - `detail_title`：`%s : %s` vs 空
  - `error_empty`：`Not found` vs `Nothing here 👀`
  - `update_version`：`New version %s` vs `New version `
- 5.9.3 独有的字符串大多是新版本功能（音频效果、ChatGPT 等），属于
  5.1.6 → 5.9.3 的版本漂移，**本分支不追**。

## Assets

5.1.6 `assets/`（16M）与 5.9.3 `app/src/main/assets/` 的差异：

5.1.6 有、5.9.3 没有的：

- `assets/js/lib/cat.js`、`spider.js`、`cheerio.min.js`、`crypto-js.js`、
  `gbk.js`、`http.js`、`similarity.js`（CatVodSpider 的 JS 爬虫运行时）
- `assets/libmitv.so`
- `assets/test_assert_define.js`、`test_base_module1.mjs`、
  `test_base_module2.mjs`、`test_module_import_dynamic.js`、
  `test_polyfill_date.js`（QuickJS 测试）
- `assets/images/ic_*.svg`（ic_local、ic_push、ic_search、ic_setting）
- `assets/dexopt/baseline.prof` / `baseline.profm`

5.9.3 有、5.1.6 没有的：

- `assets/js/` 下的 `choices.js`、`device.js`、`download.js`、`i18n.js`、
  `navigation.js`、`ocr.js`、`remote.js`、`spider-editor.js`、
  `spider-format/` 等新版 JS
- `assets/mpv/`、`assets/ocr.html`、`remote.html`、`spider.html`、
  `logs.html`、`icons.svg`

两者共有的：`index.html`、`parse.html`、`log.html`、`css/`、
`chaquopy/`（Python 3.8）、`favicon.ico`、`js/jquery.min.js`、
`js/script.js`、`js/log.js`、`js/deep.parse.js`。

## Native 库

5.1.6 `lib/arm64-v8a/` 共 23 个 `.so`（54M），已原样放入
`app/src/main/jniLibs/arm64-v8a/`：

`libavif_android.so`、`libchaquopy_java.so`、`libcronet.98.0.4758.101.so`、
`libcrypto_chaquopy.so`、`libdav1dJNI.so`、`libiamf.so`、`libiamfJNI.so`、
`libijkffmpeg.so`、`libijkplayer.so`、`libijksdl.so`、`libjpa.so`、
`libmedia3ext.so`、`libmedia_muxer.so`、`libmessage_queue.so`、
`libmpeghJNI.so`、`libpl_droidsonroids_gif.so`、`libpython3.8.so`、
`libquickjs-android-wrapper.so`、`librtmp-jni.so`、`libsqlite3_chaquopy.so`、
`libssl_chaquopy.so`、`libxl_stat.so`、`libxl_thunder_sdk.so`

5.9.3 的 native 库结构与之对应（ijkffmpeg、Thunder、Chaquopy、QuickJS、
Media3、Cronet 等），但版本可能更新。**不要尝试反编译 `.so`**。

## 源码抽查（JADX 0.8.0，REA inspect-android-class，全部退出码 0）

抽查的 5 个类，证据在 `~/workspace/rea-apk/classes/class-*-evidence.json`：

| 类 | 方法数 | 字段数 | 备注 |
|---|---|---|---|
| `com.fongmi.android.tv.App` | 15 | 8 | 之前已抽查；可读方法只有 `onCreate`、`attachBaseContext` 等，其余为 `a(Runnable)`、`b(Runnable, long)` 等混淆名 |
| `com.fongmi.android.tv.ui.activity.HomeActivity` | 14 | 5 | 方法：`<init>`、`M`、`N`、`O`、`S`、`T`、`U`、`q`、`onCreate`、`onDestroy`、`onNewIntent`、`onConfigurationChanged`、`onConfigEvent`、`onServerEvent`；字段 `f12519Q` … `f12523P` |
| `com.fongmi.android.tv.ui.activity.LiveActivity` | 63 | 30 | 重度混淆，方法名多为 `A0`、`K`、`M`、`a0`、`b0` 等 |
| `com.fongmi.android.tv.ui.activity.VideoActivity` | 93 | 49 | 重度混淆，方法名多为 `A0` … `P0` 等 |
| `com.forcetech.service.P2PService` | 2 | 0 | 只有 `<init>` 和 `a`，是薄壳，真正逻辑在 native / 外部服务里 |
| `com.gsoft.mitv.MainActivity` | 5 | 2 | 方法：`<init>`、`loadLibrary`、`onBind`、`onCreate`、`onUnbind`；字段 `f14235i`、`f14236n`。虽然叫 MainActivity，manifest 里是 service，加载 `libmitv.so` |

结论：

- **R8 混淆程度很高**。没有 mapping.txt，单靠 DEX 反编译无法还原
  可读、可维护的源码。HomeActivity 只有生命周期和事件回调可读，
  业务方法全是单字母。
- P2PService / mitv 是薄壳 + native 库，源码恢复要从 native 库和
  上游对应模块入手，而不是反编译这两个类。
- 全 APK 8636 个类，**本次只抽查了 6 个类，没有全量反编译**。
  全量反编译不在本阶段做，也不在本分支的目标里。

## 本分支的取舍

保留（5.1.6 基准）：

- 应用名 OKTV、HomeActivity 为 LAUNCHER、35 个组件、17 个权限
- forcetech P2P 系列、mitv、DLNA、扫码 CaptureActivity
- `assets/js/lib/*` 爬虫运行时、Chaquopy、QuickJS、ijkplayer、Thunder
- minSdk 23、targetSdk 28、compileSdk 36

不合并（5.9.3 实验性路线）：

- 音频/字幕翻译服务、ChatGPT 设置、模块化爬虫运行时、NodeService、
  UpdateService、RestartActivity / WebActivity 等新组件
- SDK 37、minSdk 24、AGP 9.5.3 及新版依赖
- 5.9.3 新增的 500 多条字符串和新版 JS

## 还缺什么

1. Java/Kotlin 源码（最大缺口，见 README“还缺什么”）。
2. 依赖版本固定（`app/build.gradle` 还是 TODO）。
3. 签名配置（自己的 keystore）。
4. CatVodSpider 爬虫完整实现与 `assets/js/lib/*` 的对应关系。
5. 5.1.6 上游锚点（未找到，见 SOURCES.md）。
