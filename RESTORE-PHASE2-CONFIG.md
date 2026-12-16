# OKTV 5.1.6 源码恢复第二阶段——leanback 资源 / settings-flavor 配置 / OKTV 独有逻辑

- 日期：2026-12-08
- 基准：5.1.6 标准版 APK（com.fongmi.android.tv，5.1.6/516，SHA256 `76fdb7ed…d372d17`）
- 上游锚点：FongMi/TV 提交 `0848ae16a1f99bc1360d285c23df3bfdf63567fe`（2026-01-28），源码在 `~/workspace/rea-apk/upstream-5.1.6/`
- 骨架：`~/workspace/oktv-5.1.6/`
- 范围：leanback 资源、settings/flavor 配置统一、HomeActivity.onConfigEvent、DownloadActivity。
  未构建 APK，未 push GitHub，未生成 keystore。未动 `app/src/main/java`、`mobile/java`、
  `leanback/java` 下其他人正在恢复的 Java 文件（除 §3 的两个 HomeActivity 与 §4 的
  DownloadActivity 外），未动 catvod/chaquo/quickjs/forcetech 等模块目录。
  未从 FongMi/TV 5.9.3 抄任何东西。

---

## 1. leanback 资源

### 1.1 做了什么

上游 `app/src/leanback/res/`（172 个文件）**原样复制**到骨架
`app/src/leanback/res/`，复制后 `diff -r` 校验：172 文件，与上游逐字节一致。
骨架 `app/src/main/res/`（apktool 解码的 mobile APK 资源）**未动**。

复制时遇到的小插曲：第一次 `cp -a` 因保属主失败（Operation not permitted）中途退出，
第二次 `cp -r` 把 `res` 拷进了已存在的 `res/` 下形成 `res/res`（344 文件）；
已删除嵌套的 `res/res`，重新校验为 172 文件、与上游一致。

### 1.2 leanback/res 与骨架 main/res 的差异表

| 对比项 | 数量 | 说明 |
|---|---|---|
| 上游 leanback/res 文件总数 | 172 | 见 1.3、1.4 |
| 与骨架 main/res 同路径 | 78 | 全部 78 个内容都不同（0 个相同），见下 |
| 仅 leanback 有的路径 | 94 | 骨架 main/res 里没有，见 1.4 |
| 骨架 main/res 文件总数 | 1738 | 含各依赖库的合并资源（见 1.5） |

**78 个同名资源全部内容不同——原因分两类（抽查确认，非逐文件断言）：**

1. **apktool 解码重序列化（大多数 XML）**：骨架 main/res 来自 apktool 解码，
   XML 被重排版、属性改写。例 `drawable/ic_action_choose.xml`：上游
   `android:tint="@color/grey_600"`（leanback）/`"?attr/colorControlNormal"`（mobile），
   解码版统一变成 `android:tint="?colorControlNormal"`，`24dp` 变 `24.0dp`，
   并补了 `<?xml version="1.0" encoding="utf-8"?>` 头。内容语义大体相同，字节不同。
   这类差异**不构成覆盖骨架 main/res 的理由**，也无需处理——flavor 资源在构建时
   本来就会覆盖同名 main 资源。
2. **真实的 flavor 差异（至少以下几类已证实）：**
   - 4 张壁纸 `drawable-nodpi/wallpaper_*.webp`：leanback 与 mobile 内容不同
     （如 wallpaper_1：leanback 9580 字节 / mobile 25120 字节），且与各自 APK
     解码版逐字节一致（leanback APK 的 wallpaper_1 SHA256 与上游 leanback 相同，
     mobile APK 的与上游 mobile 相同）——即壁纸是 flavor 固有差异，**不是** OKTV 改动，
     也不是解码失真。
   - 图标 tint：同上，leanback `ic_action_choose.xml` 用 `@color/grey_600`，
     mobile 用 `?attr/colorControlNormal`。
   - 45 个同名 layout（`layout/activity_home.xml`、`activity_live.xml`、
     `activity_video.xml`、`adapter_*.xml`、`dialog_*.xml`、`view_control_*.xml` 等）：
     TV 与手机布局不同，内容差异为真。
   - values：`values/strings.xml`（leanback 13 条，见下）、`values/colors.xml`、
     `values/styles.xml`、`values-v27/styles.xml`、`values-zh-rCN/strings.xml`、
     `values-zh-rTW/strings.xml` 均不同。

78 个同名路径按目录：`layout` 45、`drawable` 23、`drawable-nodpi` 4（壁纸）、
`values` 3、`values-zh-rTW` 1、`values-v27` 1、`values-zh-rCN` 1。

**leanback strings.xml 的 13 条**（TV 首页导航与投屏文案，main/res 的合并版里没有
或不同）：`home_vod`、`home_live`、`home_search`、`home_keep`、`home_push`、
`home_cast`、`home_setting`、`home_history`、`home_recommend`、`cast_waiting`、
`collect_result`、`push_clip`、`push_info`（另有 1 条重复的 `name` 键，原文如此）。

### 1.3 结论：无文件需要覆盖 main/res

78 个同名文件无一满足“骨架文件是 apktool 解码失真且上游原文更可信”的覆盖标准：
XML 差异是解码重排版（语义等价），其余是真实 flavor 差异（构建时 flavor 优先，
无需动 main）。因此 **main/res 一个文件都没覆盖**，符合任务要求。

### 1.4 94 个 leanback 独有路径（按目录分组）

| 目录 | 数量 | 内容举例 |
|---|---|---|
| `drawable/` | 46 | `ic_banner.png`、`ic_banner_foreground.xml`、键盘系列 `ic_keyboard*.xml`、详情/字幕/点播系列 `ic_detail_*.xml`、`ic_vod_filter_*.xml`、各 `selector_*.xml`、`shape_*_focused.xml` 等 |
| `layout/` | 24 | `activity_cast.xml`、`activity_collect.xml`、`activity_push.xml`、`activity_setting.xml`、`activity_setting_player.xml`、`activity_vod.xml`、`adapter_doh.xml`、`adapter_episode.xml`、`adapter_func.xml`、`adapter_keyboard_*.xml`、`adapter_parse.xml`、`adapter_search_record.xml`、`adapter_search_word.xml`、`adapter_type.xml`、`dialog_desc.xml`、`dialog_doh.xml`、`dialog_speed.xml`、`view_control_cast.xml`、`view_widget_cast.xml` 等 |
| `drawable-hdpi/` | 7 | `ic_home_cast/keep/live/push/search/setting/vod.png` |
| `drawable-xhdpi/` | 7 | 同上 |
| `drawable-xxhdpi/` | 7 | 同上 |
| `anim/` | 1 | `flicker.xml` |
| `color/` | 1 | `live.xml` |
| `mipmap-anydpi-v26/` | 1 | `ic_banner.xml`（TV 启动器横幅，leanback manifest 引用） |

### 1.5 附：mobile/res 与骨架 main/res 的差异（只记录，未覆盖）

上游 `app/src/mobile/res/` 171 个文件 vs 骨架 main/res：

- 同路径 159 个，其中 **155 个内容不同，4 个相同**。4 个相同的全是壁纸
  `drawable-nodpi/wallpaper_1~4.webp`（与 mobile APK 解码版逐字节一致——
  骨架 main/res 在这 4 个文件上是忠实的）。
- 155 个不同者与 §1.2 同理：主要是 apktool 重序列化；另有真实的 OKTV 改动，
  已证实的有：`values/strings.xml` 里 `app_name` 由上游的 `TV` 改为 `OKTV`；
  `drawable-nodpi/ic_logo.png` 由上游 50269 字节变为 APK 的 37712 字节
  （OKTV 换了 logo）。
- **mobile 独有、骨架 main/res 里没有的 12 个文件**（即 APK 里不存在的上游 mobile 资源）：

  | 文件 | 上游引用情况 | 备注 |
  |---|---|---|
  | `color/live.xml` | `adapter_channel/epg_data/group.xml` 用 `@color/live` | APK 的解码版 layout 已无此引用 |
  | `drawable/ic_action_audio.xml` | mobile `PiP.java` 用 `R.drawable.ic_action_audio` | 唯一被 Java 引用的一个；APK 里无 |
  | `drawable/ic_action_more.xml`、`ic_action_reverse.xml` | `activity_video.xml`（含 sw600dp 版） | APK 解码版 layout 已无此引用 |
  | `drawable/ic_control_danmaku_off/on.xml` | mobile `VideoActivity.java`、`view_control_vod.xml` | APK 解码版已无此引用 |
  | `drawable/shape_live.xml` | leanback 的 `selector_live.xml` 等引用（mobile 侧无引用） | — |
  | `layout/adapter_search.xml`、`adapter_search_record.xml`、`adapter_search_word.xml` | `fragment_search.xml`、`fragment_collect.xml` | APK 解码版 `fragment_search.xml` 已无此引用（核查确认） |
  | `layout/adapter_type.xml` | `fragment_vod.xml` | APK 解码版已无此引用 |
  | `layout/dialog_speed.xml` | 上游全树无任何引用（死资源） | — |

  解释：APK 构建时开启了 R8（`minifyEnabled true` + `shrinkResources true`，
  见上游 `app/build.gradle`），未被引用（或引用代码本身被 OKTV 改掉/裁掉）
  的资源在打包时被剔除。骨架 main/res 如实反映了 APK 的现状；这 12 个文件
  只有在后续恢复 `mobile/res`（另一工作流范围）时才会从上游补回，
  **本次未补、未覆盖**。

### 1.6 附：上游 main/res 与骨架 main/res（44 个文件）

- 44 个全部存在于骨架 main/res；7 个逐字节相同：
  `drawable-nodpi/artwork.webp`、`mipmap-*/ic_launcher_round.webp`（5 个密度）、
  `raw/empty.json`。
- 其余 37 个不同：同 §1.2，以 apktool 重序列化为主；已证实的 OKTV 真实改动：
  `app_name` TV→OKTV、`ic_logo.png` 换图（见 §1.5）。**未覆盖任何一个。**

### 1.7 附：assets 差异（只记录，未覆盖）

上游 `app/src/main/assets/` 11 个文件 vs 骨架 `app/src/main/assets/` 50 个文件：

- 共同 11 个：6 个相同（`css/ui.css`、`favicon.ico`、4 个 `images/*.svg`）；
  5 个不同，均为 OKTV 分支改动（大小对比）：`css/style.css`（152849→158425）、
  `index.html`（15871→15087）、`js/jquery.min.js`（87533→87535）、
  `js/script.js`（8759→8779）、`parse.html`（692→717）。**未覆盖**（APK 原生优先）。
- 骨架独有的 39 个文件全部保留（APK 原生，勿删）：
  `PublicSuffixDatabase.list`、chaquopy 运行时（`bootstrap.imy`、`stdlib-*.imy`、
  `requirements-*.imy`、`app.imy`、`build.json`、`cacert.pem` 及 `bootstrap-native/
  arm64-v8a/*.so`）、`dexopt/baseline.prof(.m)`、`js/lib/*`（cat.js、cheerio、
  crypto-js、gbk、http、similarity、spider）、`js/deep.parse.js`、`js/log.js`、
  `libmitv.so`、`log.html`、5 个 quickjs 测试 js（`test_*.js/mjs`）。

---

## 2. settings / flavor 配置统一

目标：骨架由 device 单维度 + abi splits 改为上游的两维度（mode × abi）。
改了 3 个文件（均有逐项注释写在文件内），其余未动。

### 2.1 `settings.gradle`（按上游补齐，`rootProject.name` 保持 `OKTV`）

上游出处：`upstream-5.1.6/settings.gradle` 全文。

| 改动 | 为什么 / 出处 |
|---|---|
| `pluginManagement` 仓库顺序改为 `gradlePluginPortal() / mavenCentral() / google()` | 与上游一致（骨架原为 google / mavenCentral / gradlePluginPortal） |
| `dependencyResolutionManagement` 增加 `flatDir { dirs "$rootDir/app/libs" }` | 上游原文；供 `app/build.gradle` 的 `fileTree(dir: "libs", include: ["*.aar"])` 用 |
| 增加 `maven { url "https://jitpack.io" }` | 上游原文；glide 等 `com.github.*` 依赖来自 jitpack |
| 增加 `maven { url "http://4thline.org/m2"; allowInsecureProtocol = true }` | 上游原文；cling（DLNA）来自 4thline |
| 增加 `include ':catvod' ':chaquo' ':quickjs'` | 上游原文；`app/build.gradle` 已依赖这三个工程。**注意：这三个模块在骨架里尚不存在（另一工作流恢复中），改完后 Gradle sync 在模块到位前会失败——这是预期的中间态** |
| `rootProject.name = "OKTV"` 不变 | 任务要求；上游为 `"TV"` |

### 2.2 根 `build.gradle`（补插件声明与 `project.ext` 版本号）

上游出处：`upstream-5.1.6/build.gradle` 全文。已与 `gradle/libs.versions.toml`
逐项核对一致：gson 2.13.2、glide 5.0.5、media3 1.9.1、okhttp 5.3.2（toml 里
同名版本完全相同，无冲突）。

| 改动 | 为什么 / 出处 |
|---|---|
| 增加 `id 'com.android.library' version '8.13.2' apply false` | 上游原文；`:catvod` / `:chaquo` / `:quickjs` 是 library 模块，需要该插件 |
| 增加 `id 'com.chaquo.python' version '17.0.0' apply false` | 上游原文；`:chaquo` 模块需要 |
| 增加 `project.ext { gsonVersion = '2.13.2'; glideVersion = '5.0.5'; media3Version = '1.9.1'; okhttpVersion = '5.3.2' }` | 上游原文；`app/build.gradle` 的上游版用这些变量，骨架版虽已改用版本目录，保留 `project.ext` 与上游对齐、供模块复用 |

### 2.3 `app/build.gradle`（flavor 两维度化；dependencies 段未动）

上游出处：`upstream-5.1.6/app/build.gradle` 的 `flavorDimensions` / `productFlavors` 段。

| 改动 | 为什么 / 出处 |
|---|---|
| `flavorDimensions = ["device"]` → `["mode", "abi"]` | 上游原文 |
| `productFlavors` 改为 `leanback { dimension "mode" }`、`mobile { dimension "mode" }`、`arm64_v8a { dimension "abi"; ndk { abiFilters "arm64-v8a" } }`、`armeabi_v7a { dimension "abi"; ndk { abiFilters "armeabi-v7a" } }` | 上游原文 verbatim；变体名变为 `leanbackArm64_v8aDebug` / `mobileArmeabi_v7aRelease` 等形式 |
| 删除 `splits { abi { ... } }` 整段 | 上游 5.1.6 不用 APK splits，改用 abi flavor；每个 mode×abi 组合自成一个变体/APK |
| `minSdk` 保持 23 | 任务要求；上游锚点是 24，OKTV 分支降为 23，不改 |
| `versionCode 516` / `versionName "5.1.6"` 不动 | 任务要求 |
| `buildTypes.release` 的 `minifyEnabled = false` / `shrinkResources = false` 保持关闭，并保留原有注释 | 任务要求；不照抄上游的开启（上游 release 为 `minifyEnabled true` + `shrinkResources true` + proguard 规则）。原因：源码尚未恢复完，R8 会把未恢复/桩代码当无用代码裁掉，且 `proguard-rules.pro` 尚未恢复到骨架（见 §5） |
| `dependencies` 段未动 | 任务要求；其中 `leanbackImplementation` / `mobileImplementation` 配置在 mode 维度下继续有效 |

**本次刻意没改、留待后续的几处上游差异**（记录在案，不属于本次任务范围）：
- `compileSdk`：骨架为 `compileSdk 36`，上游为 `release(36) { it.minorApiLevel = 1 }`（即 36.1）。
- `defaultConfig` 缺 `javaCompileOptions.annotationProcessorOptions`
  （`room.schemaLocation` 与 `eventBusIndex`），与之配套的 `app/schemas/` 也缺失（见 §5）。
- 缺上游的 `packagingOptions.resources.exclude`（META-INF 两项）、
  `applicationVariants` 的 APK 改名规则（`${mode}-${abi}.apk`）、
  `configurations.resolutionStrategy.force okhttp`、`lint.disable 'UnsafeOptInUsageError'`、
  `compileOptions.coreLibraryDesugaringEnabled true`（骨架用 `coreLibraryDesugaring` 依赖配置代替，
  效果相近但不等价）。

---

## 3. HomeActivity.onConfigEvent

### 3.1 APK 证据（已核对）

- **mobile APK**（基准 APK，SHA256 `76fdb7ed…`）：REA/JADX 类清单
  `rea-apk/classes/class-com_fongmi_android_tv_ui_activity_HomeActivity-evidence.json`：
  `onConfigEvent(z3.d): void`，dex 描述符 `(Lz3/d;)V`。同类另有
  `onServerEvent(z3.k): void`——上游 mobile HomeActivity 的
  `onServerEvent(ServerEvent event)` 与之对应，故 `z3` 是 R8 混淆后的
  `com.fongmi.android.tv.event` 包，`z3.k == ServerEvent`，`z3.d` 是同一包里的
  另一个事件类。
- **上游 5.1.6 全树 grep `onConfigEvent`：0 命中**；上游 event 包只有 8 个类
  （ActionEvent、CastEvent、ErrorEvent、PlayerEvent、RefreshEvent、ScanEvent、
  ServerEvent、StateEvent），无 ConfigEvent。确认是 OKTV 分支新增。
- **无方法体反编译证据**：phase 1 只反编译了 HomeActivity 的 `onCreate` 与 `O()`，
  onConfigEvent 无反编译体；行为线索为零。

### 3.2 leanback 版也有 onConfigEvent（已证实，dex 方法表级证据）

任务原定“APK 证据是 mobile 包，如无证据不要给 leanback 加”。本次用 Python 直读
dex 方法表核查，证据已找到，故 **leanback 也补了桩**：

| APK（classes.dex） | HomeActivity.onConfigEvent 描述符 |
|---|---|
| mobile arm64（基准） | `(Lz3/d;)V` |
| mobile armeabi-v7a | `(Lz3/d;)V` |
| leanback arm64 | `(Lw3/d;)V` |
| leanback armeabi-v7a | `(Lw3/d;)V` |
| Hisense（leanback armeabi 改包名） | `(Lo4/d;)V`（类名改为 `com.hisen.android.tv.ui.activity.HomeActivity`） |

即 5 个标准版 APK 的 HomeActivity 都有此方法，签名形状一致（void，1 个事件参数），
仅 R8 映射前缀随 flavor 构建而异（z3 / w3 / o4）。附带发现：leanback APK 的
**SettingActivity 也有 `onConfigEvent(Lw3/d;)V`**，mobile APK 里另有 3 个混淆类
（`P3/b`、`S3/G`、`S3/u`）订阅同一事件类型——SettingActivity 的桩不属于本次范围，
未动，留待后续工作流处理。

### 3.3 补桩方式

- 位置与形式：仿照上游同文件里既有的 `@Subscribe(threadMode = ThreadMode.MAIN)`
  事件入口（mobile：`onRefreshEvent` / `onServerEvent`；leanback：
  `onRefreshEvent` / `onServerEvent` / `onCastEvent`），插在 `onServerEvent`
  之后（leanback 在 `onCastEvent` 之后），同样加 `@Subscribe(threadMode = ThreadMode.MAIN)`。
- 签名：`public void onConfigEvent(ConfigEvent event)`。其中 `ConfigEvent` 是
  **推测的去混淆名**（由方法名推断），`com.fongmi.android.tv.event.ConfigEvent`
  这个类在骨架与上游里都不存在；无 mapping.txt，`z3.d` / `w3.d` 的原名无法从
  现有证据还原。方法体只留 TODO，未编造任何逻辑。
- 改动的文件：
  - `app/src/mobile/java/com/fongmi/android/tv/ui/activity/HomeActivity.java`：
    加 import 与桩方法，文件头注明“除文件头外另加了 onConfigEvent 桩，不再是上游 verbatim”。
  - `app/src/leanback/java/com/fongmi/android/tv/ui/activity/HomeActivity.java`：同上
    （证据见 §3.2）。
- **注意：两个桩在 `ConfigEvent` 类创建出来之前都不能编译。** 这是故意的——
  桩的 TODO 注释里写明了这一点，以及“待 JADX 全量反编译补”的后续步骤。

---

## 4. DownloadActivity 逻辑

### 4.1 结论先行

**拼到的程度：证据拼图已拼满，逻辑代码一行没写——因为没有任何方法体反编译证据。**
文件已按线索重写注释（签名与字段仍严格按 APK 类清单），方法体仍为原桩的
TODO，未编造任何 API 调用。

### 4.2 证据拼图（本次新确认的线索）

- APK 类清单（10 方法 / 5 字段，0 内部类）：
  `<init>()`、`J(Toolbar)`、`M(): q2.a`、`N()`、`O(Bundle)`、`S(Y4.c)`、
  `onCreateOptionsMenu(Menu): boolean`、`onDestroy()`、
  `onOptionsItemSelected(MenuItem): boolean`、`q()`；
  字段 `f12506Q: int`、`f12507M: g6.c`、`f12508N: adapter.n`、`f12509O: long`、`f12510P: O3.c`。
- **mobile-only**：leanback APK 的 dex 类型表里没有此类（与 APK-VARIANTS-5.1.6.md 一致）。
- 布局 `activity_download.xml`（APK 解码原文）：MaterialToolbar `@id/toolbar`
  （`app:menu="@menu/menu_download"`，标题 `@string/app_download`）+
  RecyclerView `@id/recycler`。
- 菜单 `menu_download.xml`（APK 解码原文）：仅 1 项 `@id/delete`，图标
  `ic_action_delete`，标题 `@string/menu_delete`。
- 列表项 `adapter_download.xml`（APK 解码原文）：高 80dp；图片 `@id/image`、
  名称 `@id/name`、横向进度条 `@id/progress`（max=100）、`@id/remark`、
  `@id/size`（缺省文案 `"100M"`）、删除覆盖层 `@id/delete`（平时 `gone`，
  全项覆盖、半透明黑底、图标 `ic_action_delete`）。
- 相关 strings：`app_download`、`detail_download_list`、
  `dialog_delete_download`（"All download records will be removed."）、
  `download_downloaded` / `download_error` / `download_join`（"Joined download queue"）/
  `download_not` / `download_paused` / `download_prepare` / `download_progress`。
- 下载引擎：上游 `utils/Download.java`（已恢复到骨架 `app/src/main/java`，与上游共用）：
  `Download.create(url, file).start(Callback{progress/error/success})`。但上游调用方
  只有 EpgParser / WallConfig / JarLoader / TVBus / Thunder（以下载文件为目的），
  均与本 Activity 无关。
- 旁证：骨架 main manifest（APK 解码）里有对 IDM 下载管理器
  （`idm.internet.download.manager*` 4 个包）的 `<queries>` 声明——OKTV 分支的下载
  功能与外部下载器有交互可能；仅记录，不展开。

### 4.3 方法/字段映射（置信度标注，见文件头全文）

| 成员 | 推断 | 置信度 | 依据 |
|---|---|---|---|
| `M(): q2.a` | `getBinding()`（`q2.a` = 混淆后的 ActivityDownloadBinding） | 高 | BaseActivity 抽象方法；全部已恢复 Activity 均如此 |
| `O(Bundle)` | `initView(Bundle)` | 高 | BaseActivity 模板方法；同类 HistoryActivity 在此设 Toolbar、建 RecyclerView、加载列表 |
| `q()` | `initEvent()` | 高 | BaseActivity 模板方法，无参 |
| `J(Toolbar)` | `setSupportActionBar(Toolbar)` 的 override | 较高 | HistoryActivity 与 KeepActivity（上游原文）都如此 override；本类唯一接收 Toolbar 的方法；无方法体证据，保留混淆名 |
| `onCreateOptionsMenu` / `onOptionsItemSelected` | inflate `menu_download.xml` 并分发 `android.R.id.home` 与 `R.id.delete` | 中（写法类比，内容无证据） | 同类 Activity 的写法；`dialog_delete_download` 提示删除前有确认框；**未写入代码** |
| `f12508N: adapter.n` | 下载列表 Adapter，推测原名 DownloadAdapter，绑定 adapter_download.xml | 高 | 类型是 `ui.adapter.*`；布局有 RecyclerView |
| `N()` | 未知（可能是加载/刷新列表的私有方法） | — | 无证据，不猜测 |
| `S(Y4.c)` | 未知（可能是 Adapter 回调接口方法） | — | 形参 `Y4.c` 原名未知；类比 HistoryActivity 实现 `HistoryAdapter.OnClickListener`，无证据 |
| `f12506Q: int`、`f12509O: long`、`f12507M: g6.c`、`f12510P: O3.c` | 未知 | — | 原样保留 |
| 类清单无 `static start(Activity)` | 启动入口未知 | — | 调用方可能直接 `new Intent`，待 dex 引用核查 |

### 4.4 仍缺什么（文件头已逐项列出）

1. 全部 10 个方法的方法体——无 JADX 方法反编译证据，待全量反编译。
2. DownloadAdapter（`adapter.n` 的原名与实现）——上游无此文件，骨架无此文件。
3. 下载队列 / 下载项模型（任务从哪来、状态如何流转、progress 回调接哪）——
   仅知 `utils/Download.java` 的单文件下载 Callback，不知本 Activity 如何组织多任务队列。
4. `f12507M(g6.c)`、`f12510P(O3.c)`、`f12506Q(int)`、`f12509O(long)` 的含义。
5. `N()` 与 `S(Y4.c)` 的用途；`Y4.c` 的原名。
6. 启动入口（谁 startActivity 到本类）。

---

## 5. 编译条件判断（未实际编译，只判断）

### 5.1 结论：不具备尝试编译的条件

即使只编一个 flavor（如 `mobileArm64_v8aDebug`），当前树也无法完成 Gradle 配置，
更谈不上编译。缺失按阻塞程度分列如下。

### 5.2 阻塞项（缺一不可）

| # | 缺失 | 现状 |
|---|---|---|
| 1 | `:catvod` / `:chaquo` / `:quickjs` 模块 | 骨架里不存在；§2.1 已把它们 include 进 settings.gradle，Gradle sync 会直接失败。另一工作流恢复中 |
| 2 | `forcetech` / `jianpian` / `thunder` / `tvbus` / `zlive` / `pyramid` / `youtube` 等模块与 hook | 骨架里不存在；上游 checkout 里有这些目录 |
| 3 | Android SDK 与 Gradle Wrapper | 本机无 Android SDK（`~/Android`、`/opt/android-sdk` 等均无，`ANDROID_HOME` / `ANDROID_SDK_ROOT` 未设）；骨架无 `gradlew` 与 `gradle/wrapper/`；无 `local.properties`。JDK 17 已有（Temurin 17.0.21.1） |
| 4 | Java 源码仍大量缺失 | 骨架现有 333 个 Java 文件（main 156 / mobile 88 / leanback 89，2026-12-08 晚统计，并行工作流仍在恢复中），上游 app/src 共 331 个——数量接近但**内容未必对齐**：phase 1 报告称 ~305/331 缺失时的基数是另一时点的统计；以本次改动为准，`main/java` 恢复进度需由并行工作流确认。本阶段未逐文件核对 |
| 5 | `app/src/main/res` 之外的 flavor 资源缺失 | `mobile/res` 尚未恢复到骨架（§1.5 的 12 个文件缺失只是其中一部分；mobile flavor 的 171 个资源文件整体未建 `app/src/mobile/res/`）。leanback/res 已补（§1） |
| 6 | flavor 的 AndroidManifest 缺失 | 骨架只有 `app/src/main/AndroidManifest.xml`（apktool 解码的 mobile 合并版）；上游的 `leanback/AndroidManifest.xml`（`android:banner="@mipmap/ic_banner"` + `LEANBACK_LAUNCHER`）与 `mobile/AndroidManifest.xml`（CAMERA / WAKE_LOCK、全部 mobile Activity 声明与 intent-filter）均未恢复。没有它们，leanback 变体拿不到 TV 启动器入口 |
| 7 | 本阶段引入的不可编译桩 | 两个 HomeActivity 的 `onConfigEvent` 引用不存在的 `ConfigEvent` 类（§3.3）；DownloadActivity 引用不存在的混淆类型 `q2.a` / `g6.c` / `Y4.c` / `O3.c` / `adapter.n`；MangaActivity 仍为空壳。需后续反编译补齐后才能编译 |
| 8 | 签名配置缺失 | 无 keystore、无 signingConfig（按任务要求，本阶段不生成）。debug 变体可用默认 debug 签名，release 变体需 CN=Shmx 新证书，待用户决策 |

### 5.3 非阻塞但缺失（编 debug 可暂缓，release / 完整功能前必须补）

| # | 缺失 | 说明 |
|---|---|---|
| 9 | `app/proguard-rules.pro` | 上游有；骨架无。因 release 的 minify/shrink 已保持关闭（§2.3），debug 编译不依赖它；开启 R8 前必须恢复 |
| 10 | `app/schemas/com.fongmi.android.tv.db.AppDatabase/35.json` 与 `app/build.gradle` 的 `annotationProcessorOptions`（`room.schemaLocation`、`eventBusIndex`） | 上游有；骨架无。缺 schema 文件时 Room 编译期导出 schema 会失败（取决于 annotationProcessorOptions 是否配置；当前骨架未配置该项，故不阻塞，但与上游不一致） |
| 11 | `app/libs/` 目录 | 上游也只有 `.gitignore`（内容 `*.aar`），无任何 `.aar`——即上游的 `fileTree(dir: "libs")` 本就是空的。骨架连目录都没有；Gradle 解析不存在的 fileTree 目录存在失败风险，补一个空 `app/libs/.gitignore` 即可与上游对齐（本次未做，属 §2 范围外的一行改动） |
| 12 | `app/build.gradle` 与上游的其余差异 | §2.3 末列出的 5 项（compileSdk 36.1、`packagingOptions`、APK 改名、`resolutionStrategy force okhttp`、lint/desugaring 细节） |
| 13 | `armeabi-v7a` 的 `.so` | `src/main/jniLibs/` 只有 `arm64-v8a/`（23 个 `.so`）；`armeabi_v7a` flavor 变体没有 32 位 native 库（32 位 APK 的 lib 需从 mobile-armeabi_v7a APK 提取） |
| 14 | Hisense 包名分支 | Hisense 版是 leanback-armeabi 改包名 `com.hisen.android.tv`；骨架无任何 flavor / applicationId 后缀处理，Hisense 变体目前无法产出 |

### 5.4 建议的下一步顺序（供父 agent 决策）

1. 等并行工作流完成 `:catvod` / `:chaquo` / `:quickjs` 与 `main/java` 恢复；
   恢复 `mobile/res`、两个 flavor 的 `AndroidManifest.xml`、`proguard-rules.pro`、
   `app/schemas/`、`app/libs/.gitignore`（均可从上游锚点原文复制）。
2. 在本机安装 Android SDK（API 36）与 Gradle Wrapper，或改用有 SDK 的构建环境；
   配好 `local.properties`。
3. 对 `onConfigEvent` 与 DownloadActivity 做 JADX 全量反编译，补 `ConfigEvent`
   事件类、`DownloadAdapter`、下载队列与各方法体（含 leanback SettingActivity
   的 `onConfigEvent`）。
4. 上述齐备后，先试 `mobileArm64_v8aDebug`（minify 关闭）；成功后再处理
   `armeabi-v7a` 的 `.so`、release 签名（CN=Shmx）与 R8 开启。
