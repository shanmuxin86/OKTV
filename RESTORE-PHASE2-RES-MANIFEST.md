# mobile/res 与 flavor manifest 恢复 — OKTV 5.1.6

日期：2026-12-08。基准：5.1.6/516，上游锚点 FongMi/TV `0848ae16a1f99bc1360d285c23df3bfdf63567fe`（2026-01-28）。
来源：GitHub 官方源码包 `https://codeload.github.com/FongMi/TV/tar.gz/0848ae16a1f99bc1360d285c23df3bfdf63567fe`
（26M，SHA256 `c0a56ba322a8f26caa838bbd099dacf08c6e1d0143fab36487ac2c25a284cfa7`，无 `.git`），
已解压在 `/tmp/fongmi-tv-0848ae16/TV-0848ae16a1f99bc1360d285c23df3bfdf63567fe/`。
带 `.git` 的本地 checkout（`~/workspace/rea-apk/upstream-5.1.6/`）全程未碰。
没有构建 APK，没有 push 到 GitHub，没有生成签名 keystore。

对照的 APK 证据：

- 手机版 apktool 解码 manifest：`~/workspace/rea-apk/apk-manifest.xml`（即 `app/src/main/AndroidManifest.xml`，逐字节一致）
- 电视版 apktool 解码 manifest：`~/workspace/rea-apk/variants/leanback-arm64_v8a/manifest.xml`

## 0. 结果一览

| 项目 | 结果 |
|---|---|
| `app/src/mobile/res/` | 上游 171 个文件全部复制，`diff -r` 逐字节一致 |
| `app/src/leanback/res/` | 未重做，核对仍是 172 个文件（第二阶段已复制） |
| `app/src/mobile/AndroidManifest.xml` | 上游原文 + OKTV 补项（见 §3）：Activity 11、Service 3、Receiver 1、权限 2、feature 1 |
| `app/src/leanback/AndroidManifest.xml` | 上游原文 + OKTV 补项（见 §3）：Activity 16、Service 1、Receiver 1、权限 2、feature 3 |
| `app/proguard-rules.pro` | 上游原文复制，仅文件头加了来源注释 |
| `app/schemas/` | 上游 `AppDatabase/35.json` 复制（Room 版本 35，与 `AppDatabase.VERSION = 35` 一致） |
| `app/libs/.gitignore` | 上游原文复制（内容只有 `*.aar`；目录本身是空的，上游也没有 `.aar`） |
| `app/src/main/AndroidManifest.xml` | **已拆分**（2026-12-08，见 §5/§7）：上游 main（106 行）+ 共有 OKTV 项，共 183 行；旧 apktool 合并版已备份 |
| `app/build.gradle` | `room.schemaLocation` 的 `javaCompileOptions` 已补（2026-12-08，见 §7.4） |

## 1. mobile/res：171 个文件，逐字节一致

从源码包 `app/src/mobile/res/` 原样复制到 `app/src/mobile/res/`，`diff -r` 0 处差异。
按目录：color 3、color-night 1、drawable 70、drawable-nodpi 4、layout 79、layout-sw600dp 1、menu 5、
values 4、values-night 1、values-v27 1、values-zh-rCN 1、values-zh-rTW 1。

### 1.1 与 main/res（apktool 解码，1738 个文件）的关系

- 同路径 159 个文件：仅 4 个逐字节相同（`drawable-nodpi/wallpaper_1~4.webp`）；其余 155 个字节不同。
- mobile 独有（main/res 里任何限定符下都不存在）12 个文件，见 §1.3。
- **main/res 一个文件没动**，mobile/res 复制没有覆盖 main/res。

### 1.2 同路径文件的差异：大部分是 apktool 重序列化，少部分是真实改动

155 个字节不同的文件，先做了值归一化（`24.0dp`→`24dp`、`#FFFFFF`→`#ffffff`、`@+id/`→`@id/`）再比对：

- 18 个文件归一化后完全相同——差异纯属 apktool 重序列化（数值写法、十六进制大小写、`@+id` 写法）。
- 其余 137 个文件仍有元素级差异，其中绝大部分呈现一个系统性规律：APK 构建产物里大量使用普通控件，
  上游源码里对应位置是 compat/material 控件——`LinearLayoutCompat`→`LinearLayout`（87 处）、
  `MaterialTextView`→`TextView`（118 处）、`AppCompatImageView`→`ImageView`（26 处）。
  这有两种可能解释，**目前无法区分，不下结论**：(a) OKTV 分支的布局源码确实把这些控件换成了普通控件；
  (b) apktool 解码时的改写。无论哪种，实际影响有限：Gradle 资源合并时 flavor 资源优先于 main，
  手机版构建会用 mobile/res（上游原文）而不是 main/res 里的 apktool 版；main/res 里的同名布局只起 fallback 作用。
- 真正能指认的 OKTV 新增内容只在 3 个布局文件里（APK 有、上游 mobile/res 没有）：
  - `layout/activity_video.xml`、`layout-sw600dp/activity_video.xml`：多了
    `tv.danmaku.ijk.media.player.ui.IjkVideoView`（弹幕播放器 Ijk 视图）和
    `com.okjack.ktvlrc.LrcView`（歌词视图，包名里出现 okjack）。
    另：apktool 版 `activity_video.xml` 还多了 `master.flame.danmaku` 的 DanmakuView 和
    `view_widget_display` 的 include（上游 mobile/res 的同名文件里没有这两个元素）。
  - `layout/activity_live.xml`：多了 `IjkVideoView`。
  - `layout/fragment_setting.xml`、`layout/fragment_setting_player.xml`：APK 版多了
    `CoordinatorLayout` + `AppBarLayout` 包裹（上游用 `LinearLayoutCompat` + `MaterialToolbar` 直铺）。
- `values/colors.xml`：上游 mobile 只有 4 个 key，值与 apktool 版完全相同（apktool 版共 535 个 key，多的是各库的）。
  `values-night/colors.xml` 同理（上游 4 个，值相同）。

### 1.3 mobile 独有、APK 里不存在的 12 个文件

以下 12 个文件在上游 mobile/res 里有，在 apktool 解码的 main/res 里**任何限定符下都不存在**
（与 RESTORE-5.1.6.md §9.4 的记录一致；解释仍是 R8/shrinkResources 裁剪，或 APK 构建时未打包）：

`color/live.xml`、`drawable/ic_action_audio.xml`、`drawable/ic_action_more.xml`、
`drawable/ic_action_reverse.xml`、`drawable/ic_control_danmaku_off.xml`、
`drawable/ic_control_danmaku_on.xml`、`drawable/shape_live.xml`、`layout/adapter_search.xml`、
`layout/adapter_search_record.xml`、`layout/adapter_search_word.xml`、`layout/adapter_type.xml`、
`layout/dialog_speed.xml`

注意：`adapter_search*.xml`、`adapter_type.xml` 缺失与 SearchActivity 的搜索建议 UI 有关，编译时若有引用会报错，
留待编译验证时核对（不要现在凭空补）。

### 1.4 strings：mobile flavor 不定义 app_name，没有 TV/OKTV 待定项

上游 mobile/res 的 `values/strings.xml` 只有 34 个 key（`app_keep`、`nav_vod`、`detail_flag` 等 flavor 专属文案），
**不含 `app_name`**（`app_name` 在上游 main/res 里：`TV` / `影视`；骨架 main/res 里已是 `OKTV` / `OK影视`，见 §1.5）。
与 apktool 版 main/res 的 `values/strings.xml`（524 个 key）比对：共享 33 个 key，值差异 **0**；
上游独有的 1 个是 `select_background` 数组（apktool 把 string-array 拆到 `values/arrays.xml` 里了，不是真的缺失）。
`values-zh-rCN/strings.xml`、`values-zh-rTW/strings.xml` 各只有 1 处值差异：`shortcut` 一句首尾空格被 apktool 修掉，
属于解码 artifact，不是内容改动。

**结论：mobile/res 这一步没有产生需要用户定的字符串差异。** 真正的 `app_name` TV→OKTV 决定早已在骨架 main/res 里做了，
不需要、也没有在 mobile/res 里改。

### 1.5 上游 main/res（44 个文件）没有复制的原因

上游 `app/src/main/res/` 只有 44 个文件，骨架 main/res（apktool 解码，1738 个文件）是它的超集
（含各依赖库的资源 + OKTV 改动）。`app_name` TV→OKTV 这一已证实的 OKTV 改动在骨架 main/res 里；
**纠正：`ic_logo.png` 并非换图**（见 §7.5：PIL 像素哈希证实与上游逐像素相同，只是 AAPT 重新编码）。
复制上游 main/res 会把 OKTV 的文案改动覆盖掉，所以**没有复制上游 main/res**。长远看 main/res 应该用上游 main/res（44 个文件）+
依赖库自带资源来重建、删掉 apktool 转储，但那是一次大改动，见 §5 的拆分方案，需用户另定；关系清单见 §7.5。

## 2. 两个 flavor manifest：来源与对照

### 2.1 数量对照

| 清单 | Activity | Service | Receiver | Provider | 权限 | uses-feature |
|---|---|---|---|---|---|---|
| 上游 main | 1（Crash） | 1（Playback） | 2 | 2 | 9 | 0 |
| 上游 mobile | 9 | 1（DLNACast） | 1（Shortcut） | 0 | 2（CAMERA、WAKE_LOCK） | 1（camera） |
| 上游 leanback | 12 | 1（DLNARenderer） | 1（Boot） | 0 | 2（RECORD_AUDIO、RECEIVE_BOOT_COMPLETED） | 3（touchscreen、leanback、microphone） |
| APK 手机版（apktool 合并） | 14 | 14 | 4 | 3 | 17 | 6 |
| APK 电视版（apktool 合并） | 18 | 12 | 4 | 4 | 16 | 3 |
| **项目 mobile flavor（补后）** | **11** | **3** | **1** | **0** | **2** | **1** |
| **项目 leanback flavor（补后）** | **16** | **1** | **1** | **0** | **2** | **3** |

上游 main + mobile 合计 Activity 10、Service 2；上游 main + leanback 合计 Activity 13、Service 2。
APK 合并 manifest 里多出来的部分分三类，见 §2.2。

### 2.2 APK 合并 manifest 里多出来的组件：三类来源

**（a）依赖库的 manifest 自带，构建时由依赖引入，不要手动补：**

- `cat.ereza.customactivityoncrash.activity.DefaultErrorActivity`、`CaocInitProvider`（CustomActivityOnCrash 库）
- `androidx.room.MultiInstanceInvalidationService`（Room 库）
- `androidx.profileinstaller.ProfileInstallReceiver`（ProfileInstaller 库）
- `com.journeyapps.barcodescanner.CaptureActivity`（zxing 库，**仅手机版**）
- `me.jessyan.autosize.InitProvider`（Autosize 库，**仅电视版**；对应 `leanbackImplementation libs.autosize`）
- InitializationProvider 下的 emoji2 / lifecycle / okhttp PlatformInitializer / profileinstaller 等 meta-data
- 权限里的 `CHANGE_WIFI_MULTICAST_STATE`（DLNA/cling 相关库带入的可能性大）、
  `com.fongmi.android.tv.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` 这一自定义 signature 权限的声明
  （两个 APK 都有；上游三个源码 manifest 里都没有，OKTV 加的或库带入的，待编译时核对）
- uses-feature 里的 `camera.front/autofocus/flash`、`screen.landscape`、`wifi`（手机版 APK 有，上游 mobile 只有 `camera` 一项；
  多半是相机/zxing 等库带入的）

**（b）OKTV 分支独有的应用组件，已按 APK 证据补进 flavor manifest（§3）：**

手机版：DownloadActivity、MangaActivity、DownloadService、DLNARendererService（存疑，见 §3.1）。
电视版：HistoryActivity、SettingDanmuActivity、SettingCustomActivity、SettingBackupActivity。

**（c）两个 flavor 共有的 OKTV 服务，已在 main manifest 里（apktool 合并版），不要在 flavor 里重复：**

- forcetech `P2PService`～`P9PService`（8 个，各自独立进程 `:p2p`～`:p9p`）
- `com.gsoft.mitv.MainActivity`（声明为 service，进程 `:mitv`，加载 libmitv.so）

这两个 APK 都有，上游三个源码 manifest 里都没有。它们现在只存在于项目 main manifest（apktool 版）里；
§5 的拆分方案里它们应挪进一个重写的上游式 main manifest。

### 2.3 权限差异（只记录，不补）

- 手机版 APK 比上游 main+mobile 多 6 个权限：`ACCESS_COARSE_LOCATION`、`ACCESS_FINE_LOCATION`、
  `CHANGE_WIFI_MULTICAST_STATE`、`USE_BIOMETRIC`、`USE_FINGERPRINT`、自定义 `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`。
- 电视版 APK 比上游 main+leanback 多 5 个权限：`ACCESS_COARSE_LOCATION`、`ACCESS_FINE_LOCATION`、
  `CHANGE_WIFI_MULTICAST_STATE`、`WAKE_LOCK`、自定义 `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`。
  注意电视版 APK 有 `WAKE_LOCK`、没有 biometric/fingerprint；手机版 APK 有 biometric/fingerprint。
  这些权限没有写进 flavor manifest：其中一部分很可能由依赖库 manifest 带入（如 biometric 库是 `mobileImplementation`），
  另一部分是 OKTV 加的。**不要凭猜测往 flavor manifest 里加权限**，等第一次 Gradle 构建后看合并 manifest 缺什么再补。

### 2.4 其他属性差异（只记录，不改上游原文）

- HomeActivity 的 VIEW intent-filter：两个 APK 的最后一段都比上游多一个 `ftp` scheme（见 §3.3，已补）。
- `configChanges`：上游 mobile 的 Activity 都含 `uiMode`，APK 合并 manifest 里系统性地没有 `uiMode`；
  上游 leanback 的 Activity 大多不含 `keyboard|keyboardHidden|navigation`，APK 里系统性地都有。
  是 OKTV 改的还是 apktool/AAPT 的处理，目前无法区分；上游 flavor manifest 保持原文不动。
- ActionReceiver：上游 main 有 6 个 action（含 `audio`），APK 里只有 5 个（缺 `audio`）。
- leanback HomeActivity：上游有 `android:theme="@style/Theme.Splash"`，APK 里没有 theme 属性。
- Application 属性：上游 main 有 `enableOnBackInvokedCallback="true"`、`pageSizeCompat="enabled"`，
  APK 里没有；APK 里多了 `appComponentFactory`、`extractNativeLibs="false"`（构建工具链生成/库带入）。
  以上都不改，等构建后核对。

## 3. 补进 flavor manifest 的 OKTV 组件（属性逐字取自 APK manifest）

### 3.1 mobile：新增 DownloadActivity、MangaActivity、DownloadService、DLNARendererService

补在 VideoActivity 之后、ShortcutReceiver 之前，文件内有 OKTV 注释标明来源：

| 组件 | APK 里的声明（已照搬） | Java 源码状态 |
|---|---|---|
| `DownloadActivity` | Activity，`configChanges="screenLayout\|screenSize\|smallestScreenSize"`，`screenOrientation="fullUser"` | 有桩，在 `app/src/mobile/java`（10 方法/5 字段，方法体 TODO） |
| `MangaActivity` | 同上 | 有空壳，在 `app/src/mobile/java`（仅 `<init>` 与 `M()`） |
| `DownloadService` | Service，`exported="false"` | **无 Java 源码**（上游、项目里都没有；只有 manifest 声明） |
| `DLNARendererService` | Service，`exported="false"`，`foregroundServiceType="remoteMessaging"` | 库里的类（`com.android.cast.dlna.dmr`），无需 app 源码 |

DLNARendererService 存疑，特意说明：它在上游 leanback manifest 里有、在手机版 APK 里有，但上游 mobile manifest 里没有。
可能是 OKTV 给手机版补的，也可能是某个 DLNA 库的 manifest 带入的（但电视版 APK 里没有 DLNACastService，
说明库 manifest 并非两个服务都带入）。已按 APK 证据补进 mobile manifest，编译时再核对是否重复声明。

### 3.2 leanback：新增 HistoryActivity、SettingDanmuActivity、SettingCustomActivity、SettingBackupActivity

补在 FileActivity / SettingPlayerActivity 之后，文件内有 OKTV 注释标明来源：

| 组件 | APK 里的声明（已照搬） | Java 源码状态 |
|---|---|---|
| `HistoryActivity` | Activity，`configChanges="orientation\|screenLayout\|screenSize\|smallestScreenSize"`，`screenOrientation="sensorLandscape"` | **只有手机版源码**（上游 mobile/java 有，leanback/java 没有）。manifest 已声明，leanback 构建产物运行时调它会崩溃，直到源码补上（TODO：从 mobile 复制并用 JADX 对照 leanback dex 核对） |
| `SettingDanmuActivity` | Activity，`configChanges="keyboard\|keyboardHidden\|navigation\|orientation\|screenLayout\|screenSize\|smallestScreenSize"`，`screenOrientation="sensorLandscape"` | **无 Java 源码**（上游、项目里都没有） |
| `SettingCustomActivity` | 同上 | **无 Java 源码** |
| `SettingBackupActivity` | 同上 | **无 Java 源码** |

电视版 APK 把设置拆成 5 个 Activity（Setting、SettingPlayer + 上述 3 个），上游 leanback 只有前 2 个。
这 3 个 Activity 的源码恢复靠 JADX 全量反编译电视版 APK（见 §6 待办），本次只补了 manifest 声明，没有编造 Java。

### 3.3 两个 flavor 的 HomeActivity：补了 ftp scheme

上游两个 flavor 的 HomeActivity 最后一段 VIEW intent-filter 只有 ed2k/magnet/thunder/jianpian，
两个 APK 里都在最前面多一个 `<data android:scheme="ftp" />`。已在两个 flavor manifest 里补上，并加了注释。
其余 intent-filter（MAIN/LAUNCHER、SEND、content/file、smb/rtmp/rtsp/http/https）与上游一致，未动。

### 3.4 没有补进 flavor manifest 的东西（及原因）

- P2PService～P9PService、mitv MainActivity：两个 flavor 共有，已在 main manifest 里，不重复。
- 库组件（DefaultErrorActivity、CaocInitProvider、MultiInstanceInvalidationService、ProfileInstallReceiver、
  CaptureActivity、Autosize InitProvider）：由依赖的 manifest 带入，不手动声明。
- 权限（location、biometric/fingerprint、WAKE_LOCK、CHANGE_WIFI_MULTICAST_STATE 等）：来源不确定（OKTV 或库），
  不凭猜测加，等构建后看合并 manifest 再补。
- DownloadService / 3 个 Setting*Activity 的 Java 源码：没有反编译证据，不编造（见 §6）。

## 4. 其他文件（proguard、schemas、libs）

- `app/proguard-rules.pro`：上游原文复制，仅文件头加了来源注释。内容覆盖 quickjs 方法、bean、Gson、SimpleXML、
  OkHttp、CatVod、Cling、Exo、Jianpian、Nano、NewPipeExtractor、Sardine、Smbj、TVBus、XunLei、Zxing。
  注意：`app/build.gradle` 的 release 仍是 `minifyEnabled=false`，这些规则要等源码恢复完、重新开启 R8 时才生效。
- `app/schemas/com.fongmi.android.tv.db.AppDatabase/35.json`：上游原文复制。
  Room 数据库版本与 `AppDatabase.VERSION = 35` 一致。`app/build.gradle` 的
  `javaCompileOptions`（`room.schemaLocation` + `eventBusIndex`）已于 2026-12-08 按上游原文补上（见 §7.4），
  schemas 目录在 Room 编译时真正生效。
- `app/libs/.gitignore`：上游原文复制（只有一行 `*.aar`）。上游 `app/libs/` 本身就是空目录，
  项目里之前没有 `app/libs/`，现已建空目录 + 该文件。`settings.gradle` 的 flatDir 与
  `app/build.gradle` 的 `fileTree(dir: "libs", include: ["*.aar"])` 现在指向一个真实存在的空目录。

上游 `app/src/mobile/` 与 `app/src/leanback/` 下除 java/res/manifest 外**没有其他文件**，
本次没有遗漏。`app/src/main/assets/` 与上游 main/assets 的差异已在第二阶段 CONFIG 文档里记过，本次未动。

## 5. main manifest 拆分 — 已完成（2026-12-08，用户批准本节方案后执行）

拆分前 `app/src/main/AndroidManifest.xml` 是骨架的 apktool 解码版（合并后的手机版 manifest，165 行），
不是上游 main manifest（106 行）。拆分时发现的问题（当时只记录、不擅自删改 main）：

1. **重复声明（手机版）**：main 里已有的 Home/Search/File/Folder/History/Keep/Live/Scan/Video、
   ShortcutReceiver、DLNACastService、CrashActivity、ActionReceiver、MediaButtonReceiver、PlaybackService、
   FileProvider、InitializationProvider，在 mobile flavor manifest 里又声明了一遍。
   Manifest merger 对同名组件是合并而非报错，flavor 的属性优先；手机版大概率能合并，但 `configChanges` 里
   `uiMode` 的有无这类差异以 flavor 为准，会丢掉 main 里的版本——需构建后核对合并产物。
2. **手机版组件泄漏进电视版（较严重）**：main 里的 DownloadActivity、MangaActivity、FolderActivity、ScanActivity、
   CaptureActivity、DLNACastService、DownloadService 会原样进入 leanback 构建产物，而电视版 APK 里没有这些组件。
   特别是 DownloadActivity/MangaActivity 的 Java 只在 mobile 源码集里，leanback 构建会因找不到类而失败
   （或运行时崩溃）。这是 main manifest 必须拆分的直接原因。
3. **电视版 HomeActivity 的 LAUNCHER 冲突**：main 里的 HomeActivity 只有 `LAUNCHER`，leanback flavor 里是
   `LAUNCHER` + `LEANBACK_LAUNCHER`；合并后两者 intent-filter 会叠加，电视版图标行为需构建后核对。
4. **P2P/mitv 服务的位置**：现在只在 main（apktool 版）里，两个 flavor 共用是对的；拆分后它们应进重写的上游式 main manifest，
   而不是两个 flavor 各写一份。
5. **Application 属性**：main 里的 `appComponentFactory`、`extractNativeLibs="false"` 是构建产物里的值，
   上游 main 写的是 `enableOnBackInvokedCallback`、`pageSizeCompat` 等；拆分时以哪个为准需构建后核对。

**拆分执行结果（见 §7）：** 新 main manifest 共 183 行（上游 106 行逐字原文 + 共有 OKTV 项 + 来源头注释），
旧 apktool 版备份在 `app/src/main/AndroidManifest.xml.apktool.bak`（`docs/apk-manifest-5.1.6.xml` 早已有同一份备份，未覆盖）。
拆分时的逐项核对纠正了本节第 4 条的一个前提：P2PService、P3PService、mitv MainActivity 并非 OKTV 在 app manifest 里加的，
它们本来就声明在 forcetech 模块自己的 manifest 里，`:forcetech` 接线后由 merger 自动带入，新 main 里没有重复声明；
只有 P4PService～P9PService 是真正的 OKTV 新增（见 §7.1）。

## 6. 仍缺什么 / 待办

- [x] **main manifest 拆分**（§5/§7）：已按用户批准的方案完成。
- [ ] **JADX 全量反编译**：DownloadService 的 Java、SettingDanmu/Custom/Backup 三个 Activity 的 Java、
  leanback 版 HistoryActivity（对照 mobile 版核对）、pyramid/youtube 的 dex 实证。
- [ ] **权限补齐**：第一次 Gradle 构建后，对照合并 manifest，把 §2.3 里缺的权限按实际来源补进正确位置
  （新 main manifest 的 TODO 注释里已列出未加的 6 项，见 §7.3）。
- [x] **上游 main/res 与骨架 main/res 的关系**（§1.5/§7.5）：关系已理清并列出清单；
  编译前必须补的 6 个缺失 strings 已于 2026-12-08 补回（见 §7.6；另发现第 7 个缺失 `none`，只记录、未擅自扩大范围）；长远重建 main/res 另行决定。
- [x] `app/build.gradle` 补 `room.schemaLocation` 的 `javaCompileOptions`（§4/§7.4），已补。
- [ ] 12 个 mobile 独有、APK 里不存在的资源（§1.3），编译时核对引用（尤其 `adapter_search*.xml`、`adapter_type.xml`）。
- [ ] 仍不可编译的老原因不变：无 Android SDK/Gradle Wrapper，`armeabi-v7a` 无 `.so`，
  Hisense 包名分支未处理，`ConfigEvent` 桩、DownloadActivity 混淆类型、Manga 空壳。
  另：forcetech/tvbus/zlive 的 ndk `abiFilters` 仍只含 `armeabi-v7a`，与 arm64-v8a 分包策略冲突，构建时复核。

## 7. 拆分执行记录（2026-12-08）

### 7.1 新 main manifest 的构成（183 行）

底版：上游 `app/src/main/AndroidManifest.xml`（106 行），除文件头来源注释外逐字一致——
`diff` 对照只显示新增的 OKTV 项与头注释，无其他改动。Application 属性取上游原文
（`enableOnBackInvokedCallback="true"`、`pageSizeCompat="enabled"` 等）；
apktool 版的 `appComponentFactory`、`extractNativeLibs="false"` 是构建产物值，已丢弃。
ActionReceiver 保留上游的 6 个 action（含 APK 里缺的 `audio`）。

| 类别 | 数量 | 内容 |
|---|---|---|
| Activity | 1 | CrashActivity（上游） |
| Service | 7 | PlaybackService（上游）+ P4PService～P9PService（OKTV，见下） |
| Receiver | 2 | ActionReceiver、MediaButtonReceiver（上游） |
| Provider | 2 | FileProvider、InitializationProvider（上游） |
| uses-permission | 10 | 上游 9 个 + 自定义权限 1 个（OKTV） |
| permission（声明） | 1 | 自定义 signature 权限（OKTV） |
| `<queries>` package | 4 | IDM 的 4 个包（OKTV） |

逐项来源（每项在新 manifest 文件内都有注释）：

- **自定义 signature 权限** `com.fongmi.android.tv.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`（声明 + 使用）：
  两个 APK manifest 都有，上游三个 manifest 与全部模块 manifest 里都没有；包名前缀是 app 自己的、
  `protectionLevel="signature"`，是 app 级声明而非库的。已加入。
- **IDM `<queries>` 的 4 个 `<package>`**：两个 APK manifest 都有，上游 `<queries>` 只有 3 个 intent。
  两个 flavor 共用，放 main，不按 flavor 各写一份。已加入。
- **forcetech P4PService～P9PService（6 个，各自独立进程 `:p4p`～`:p9p`，`exported="false"`）**：
  两个 APK manifest 都有，上游三个 manifest 与全部模块 manifest 里都没有——是真正的 OKTV 新增。已加入。
- **未重复声明（纠正 §2.2(c)/§5 第 4 条的前提）：** P2PService、P3PService、`com.gsoft.mitv.MainActivity`
  本来就声明在 forcetech 模块自己的 manifest 里（`forcetech/src/main/AndroidManifest.xml`，与源码包逐字一致），
  `:forcetech` 已接线为 project 依赖，manifest merger 会自动带入。新 main 里没有重复声明它们。
  若将来 `:forcetech` 被解绑，它们会随之消失——接线状态见 RESTORE-PHASE2-MODULES.md §9。
- **库 manifest 的项一律未手动声明**：CaocInitProvider、CaptureActivity（zxing）、Autosize InitProvider、
  MultiInstanceInvalidationService、ProfileInstallReceiver、emoji2/lifecycle/okhttp/profileinstaller 的
  Startup meta-data、GlideModule meta-data、`androidx.window` uses-library——由依赖的 manifest 带入。

### 7.2 合并核对（脚本解析三个 manifest，静态核对，未实际构建）

- main 与 mobile、main 与 leanback：**重复声明的组件均为 0**（activity/service/receiver/provider 四类逐一比对）。
- 手机版独有组件（Download/Manga/Folder/Scan/Capture/DLNACast/DownloadService）在 main 里 0 个、在 leanback 里 0 个，
  不再泄漏。注：CaptureActivity 是 zxing 库自带组件，由依赖带入，不在任何一个 flavor manifest 里声明，
  因此“mobile-only 全在 mobile flavor 里”这一项检查里它算缺失是正常的，不是遗漏。
- HomeActivity：main 里没有；mobile flavor 只有 `LAUNCHER`，leanback flavor 只有 `LAUNCHER` + `LEANBACK_LAUNCHER`；
  各 flavor 构建产物里恰好一个 HomeActivity 声明，无 intent-filter 叠加冲突。§5 第 3 条的冲突已随拆分消除。
- 两个 flavor manifest 头注释里“main 未改”的过期说明已更新为拆分已完成。
- 仍需构建后核对：`configChanges` 里 `uiMode` 的有无等属性差异以 flavor 为准（main 里已无这些 Activity，
  无冲突可言，但合并产物的最终属性值仍待构建验证）；Application 属性最终值以构建产物为准。

### 7.3 未加进 main 的权限（已在新 main manifest 的 TODO 注释里列出，等第一次构建后看合并 manifest 再补）

| 权限 | 出现位置 | 未加原因 |
|---|---|---|
| ACCESS_COARSE_LOCATION、ACCESS_FINE_LOCATION | 两个 APK 都有 | 来源不明（OKTV 或某库），不猜 |
| CHANGE_WIFI_MULTICAST_STATE | 两个 APK 都有 | 最可能由 cling/DLNA 库带入（SSDP 组播发现用），库 manifest 的项不手动补 |
| USE_BIOMETRIC、USE_FINGERPRINT | 仅手机版 APK | 最可能由 biometric 库带入（`mobileImplementation`），且只与手机版有关 |
| WAKE_LOCK（电视版一侧） | 电视版 APK 有 | 来源不明；手机版已有上游 mobile flavor 的声明 |

### 7.4 `app/build.gradle`：`room.schemaLocation` 已补

在 `defaultConfig` 里加入上游逐字一致的 `javaCompileOptions { annotationProcessorOptions {
arguments = ["room.schemaLocation": "$projectDir/schemas".toString(), "eventBusIndex":
"com.fongmi.android.tv.event.EventIndex"] } }`（上游 `app/build.gradle` 第 21–25 行）。
`EventIndex` 由 EventBus 注解处理器生成，`Startup.java`（上游与项目一致）引用它，
因此 `eventBusIndex` 参数随 `room.schemaLocation` 一并补上是正确的，不是多加。
补后 `app/schemas/` 在 Room 编译时真正生效。此前该目录只是参考文件。

### 7.5 上游 main/res（44 个文件）与骨架 main/res（1738 个文件）的关系清单

只理清关系、列出清单；**骨架 main/res 一个文件没动、没删**。上游 44 个文件在骨架里全都有对应路径：

| 分类 | 文件数 | 文件 |
|---|---|---|
| 逐字节相同 | 7 | `raw/empty.json`、`mipmap-*-ic_launcher_round.webp`（5 个密度）、`drawable-nodpi/artwork.webp` |
| 内容不同（见下） | 37 | 其余全部 |

37 个不同文件的细分（逐文件核对）：

- **values/strings.xml（3 个 locale）：骨架是合并超集。** 上游 130 个 key → 骨架 524 个（另 122→420），
  多出来的是各依赖库的 strings。共享 key 的真实文本差异只有约 6 个（已排除 apktool 转义/引号 artifact，
  如 `crash_info`、`error_play_next/prev` 的 `\\n`/引号写法，运行时文本相同）：
  `app_name` TV→OKTV（影视→OK影视）、`error_empty`（`Nothing here 👀`→`Not found` / 这里什麽都没有→找不到数据）、
  `detail_content`（`Summary: %s`→`Summary`，`%s` 占位符丢了）、`dialog_config_hint`（配置→接口）、
  `setting_on/off`（开/关→开启/关闭）、`setting_restore`（還原→恢復）、`play_change`（換源→换源）、
  `play_timer`（定時→定时）。其余共享 key 文本一致。
- **values/colors.xml：上游 26 个 key 的值在骨架里全部相同、无一缺失**；差异只是骨架合并了各库的几百个颜色。
- **values/styles.xml：上游 8 个 style 里 7 个在骨架里，缺 `Vod.List`**（上游定义只有两个 cornerSize item；
  全树无引用，是死样式，可忽略）；骨架多 1114 个库 style。
- **values/attrs.xml：上游的 attr 在骨架里全有**，除 `android:minHeight`/`android:minWidth` 两个命名空间 attr
  （apktool 丢弃的写法 artifact，非真实缺失）。
- **xml/file_paths.xml：仅差一个末尾换行符，内容相同。**
- **color/text.xml、anim/forward.xml、矢量 drawable、shape、layout、mipmap-anydpi-v26 xml：内容等价，**
  仅 apktool 重序列化（属性顺序、`24dp`→`24.0dp`、十六进制大小写、compat 控件→普通控件，与 §1.2 同一规律）。
- **PNG：`ic_launcher.png`（5 个密度）、`drawable-nodpi/ic_logo.png`、`ic_notification.png`（4 个密度）——
  纠正 §1.5 的“ic_logo.png 换图”：PIL 解码后 RGBA 像素哈希逐个证实与上游完全相同，只是 AAPT 重新编码导致文件字节不同。**
  `ic_launcher_round.webp` 5 个本来就是逐字节相同的。图标没有换过。

**编译前必须补的 6 个缺失 strings（上游有、骨架 main/res 里完全没有）：**

| key | 上游英文值 | 引用方 | 后果 |
|---|---|---|---|
| `error_config_parse` | `Configuration parse failed` | Java：`LiveConfig.java:196`、`VodConfig.java:171` | aapt 报资源缺失，构建失败 |
| `play_now` | `Playing: <xliff:g name="name">%s</xliff:g>` | Java：`EpgData.java:99`、两个 `VideoActivity` | 同上 |
| `player_buffer` | `Buffer time` | Java：`BufferDialog.java:45`；布局：`activity_setting_player.xml:116`（leanback）、`fragment_setting_player.xml:125`（mobile） | 同上 |
| `player_tunnel` | `Tunnel mode` | 布局：`activity_setting_player.xml:192`（leanback）、`fragment_setting_player.xml:197`（mobile） | 同上 |
| `player_danmaku_load` | `Danmaku load` | 布局：同上 `:308` / `:305` | 同上 |
| `player_adblock` | `Remove ads` | 布局：同上 `:337` / `:332` | 同上 |

另 2 个上游 key（`player_libass`、`setting_proxy`）全树无引用，可不补（本次复核：两个 key 在项目全树 Java/XML 里 0 命中）。
8 个 `select_*` key 是 string-array，在骨架 `values/arrays.xml` 里（本次复核：`R.array.select_*` 引用共 8 个——background、caption、decode、render、reset、scale、size、track，arrays.xml 里各有 1 条定义；§7.5 原文写的“7 个”是笔误），不缺失。
上述 6 个缺失是 R8/shrinkResources 裁剪未打包进 APK 的结果（APK 里无用字符串被 strip），不是 OKTV 删的。

**重建 main/res 的建议（待用户定，本次只建议、不动手）：**
从上游 main/res 取回上述 6 个缺失 strings（三个 locale 的值都在上游 `values*/strings.xml` 里），
其余 37 个不同文件保持骨架现状不动——骨架的合并超集在构建时无害（库资源本就会由依赖带入，
重复的同名资源以 flavor/main 的合并规则为准），且 `detail_content` 等 OKTV 文案改动要保留。
长远重建（删掉 apktool 转储的库资源、只留上游 44 个 + 依赖自带）是一次大改动，涉及 1694 个文件的删除，
需用户另行决定，不要在这次拆分里顺手做。

### 7.6 6 个缺失 strings 已补回（2026-12-08）

注：`/tmp` 里的旧解压目录已被系统清掉，本次重新下载了同一 URL 的 tarball 到
`~/workspace/rea-apk/fongmi-tv-0848ae16.tar.gz`、解压到 `~/workspace/rea-apk/tarball-0848ae16/`，
SHA256 `c0a56ba322a8f26caa838bbd099dacf08c6e1d0143fab36487ac2c25a284cfa7` 与之前记录一致；
核对 `app/build.gradle` 仍是 versionCode 516 后再取的值。带 `.git` 的 checkout 全程未碰。

**引用核对（项目全树 grep，与 §7.5 对照）：** 6 个 key 的引用位置全部属实，另补正一处——
`player_buffer` 除了 `BufferDialog.java:45`，还在两个 flavor 的播放器设置布局里被引用
（leanback `activity_setting_player.xml:116`、mobile `fragment_setting_player.xml:125`）。
`player_libass`、`setting_proxy` 在项目全树 Java/XML 里 0 命中，确认不补。

**补回的值（逐字取自上游 `app/src/main/res/values*/strings.xml` 原文，一字未改）：**

| key | 英文（values） | 简体中文（values-zh-rCN） | 繁体中文（values-zh-rTW） |
|---|---|---|---|
| `error_config_parse` | `Configuration parse failed` | `配置解析失败` | `配置解析失敗` |
| `play_now` | `Playing: <xliff:g name="name">%s</xliff:g>` | `正在播放：<xliff:g name="name">%s</xliff:g>` | `正在播放：<xliff:g name="name">%s</xliff:g>` |
| `player_buffer` | `Buffer time` | `缓冲时间` | `緩衝時間` |
| `player_tunnel` | `Tunnel mode` | `隧道模式` | `隧道模式` |
| `player_danmaku_load` | `Danmaku load` | `弹幕加载` | `彈幕載入` |
| `player_adblock` | `Remove ads` | `智能去广` | `智慧去廣` |

**插入位置（三个文件相同，都是紧跟上游前驱、不插进文件末尾的库 strings 区域）：**
`error_config_parse` 紧跟 `error_config_get` 之后；`play_now` 紧跟 `play_backward_hint` 之后；
`player_danmaku_load`、`player_adblock`、`player_tunnel`、`player_buffer` 按上游顺序成块紧跟
`player_aac_track` 之后。每个插入点前都有一行 XML 注释，标明来源锚点 0848ae16 与 R8 裁剪后补回。
三个文件均为 `values/strings.xml`（524→530 条）、`values-zh-rCN/strings.xml` 与
`values-zh-rTW/strings.xml`（420→426 条）；上游三个 locale 里 6 个 key 都有对应值，无一缺失、无需编造翻译。
三个文件里已有的条目一个字没动（`app_name` OKTV / OK影视、`error_empty`、`detail_content` 等 OKTV 改动原样保留，
diff 对照只显示新增行）。

**xliff 命名空间说明（唯一一处“6 条之外”的改动）：** 上游 `play_now` 的原文含
`<xliff:g name="name">%s</xliff:g>`（文档 §7.5 表里简写成 `Playing: %s` 是不准确的），
而骨架三个文件经 apktool 解码后 `<resources>` 标签都没有 `xmlns:xliff` 声明、文件里其余 `%s` 也都是
plain 形式（如 `play_ready`）。为保证原文一字不改且 XML 合法，三个文件的 `<resources>` 标签都补上了
上游同款声明 `xmlns:xliff="http://schemas.android.com/apk/res-auto"`（仅根标签属性，未改任何已有条目）。
运行时文本与 plain `%s` 形式相同（xliff:g 只是占位符标注）。

**验证：** 三个文件 Python XML 解析均为 well-formed；全树 grep 确认 6 个 key 现在都有定义且有引用；
补后三个文件的 `<string>` 计数分别为 530 / 426 / 426。

**全树复核发现的第 7 个缺失 string（只记录，未擅自扩大补的范围）：**

| key | 上游值（en / zh-rCN / zh-rTW） | 引用位置 |
|---|---|---|
| `none` | `None` / `无` / `無`（上游 `values/strings.xml:158`，`<!-- UNIT -->` 组，紧跟 `all`） | Java：`FileUtil.java:137`（`size <= 0` 时返回 `ResUtil.getString(R.string.none)`） |

`none` 在项目全树任何 `strings.xml` 里都没有定义（§7.5 漏列了它），是真实的第 7 个缺失，
同样会导致 aapt 报资源缺失。按任务要求只记录、不补，待用户定是否一并补回。

**2026-12-08 晚：用户已定一并补回 `none`。** 已按上游原文补进三个 locale 的 strings.xml（`values` 530→531 条，`values-zh-rCN` / `values-zh-rTW` 426→427 条），
插在 `all` 之后，附来源注释，三个文件 Python XML 解析均为 well-formed，已有条目未动。

**复核的另一项“疑似缺失”是假阳性，不用补：** `CronetProviderClassName`（`app/src/main/res/raw/keep_cronet_api.xml:3`
的 `tools:keep="@string/CronetProviderClassName"`）——该 string 由 Cronet 库（org.chromium.net）自带的
AAR 资源提供，上游 app 源码里同样没有定义它，不是项目缺失。
