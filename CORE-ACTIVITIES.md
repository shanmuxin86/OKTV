# 核心 Activity — OKTV 5.1.6

基线：5.1.6 APK（`com.fongmi.android.tv`，516，OKTV）。FongMi/TV 5.9.3 只作结构参考，
不合并它的实验性新功能。搜索时间：2026-12-08。

> 本文件里的 12 个 Activity 都是**骨架/桩**，不是完整源码。
> 方法/字段以 REA + JADX 0.8.0 的 `inspect-android-class` 类清单为准，
> 证据在 `~/workspace/rea-apk/classes/class-com_fongmi_android_tv_ui_activity_<名>-evidence.json`。
> R8 混淆，无 mapping.txt；混淆名原样保留，用途未知的不猜测。
> 方法体除 6 个反编译抽查外一律是 TODO 桩。Java 文件在
> `app/src/main/java/com/fongmi/android/tv/ui/activity/`。

## 通用模板（12 个 Activity 共有）

JADX 类清单和 6 个方法反编译共同确认了一个模板：

- `M(): q2.a` —— **推测**是 `getBinding()`（上游 BaseActivity 的抽象方法，返回
  ViewBinding；`q2.a` 为混淆后的绑定类名）。12 个 Activity 全都有。
- `O(Bundle)` —— **推测**是 `initView(Bundle)`（上游 BaseActivity 的模板方法）。
  反编译证实：Home 的 O() 读 orientation、建 fragment 适配器、加载
  `Config.vod()/live()/wall()`；Search 的 O() 在 bundle==null 时把 fragment
 （混淆类 `k`）加到 `R.id.container`，并传 `keyword`；Video 的 O() 是长初始化，
  绑定、SwipeRefresh、多个 RecyclerView 适配器、时钟、incognito 开关。
  O() 的 `@Override // P3.b` 说明它覆写自混淆基类 `P3.b`（应为 BaseActivity）。
- `q(): void` —— **推测**是 `initEvent()`（上游 BaseActivity 的模板方法，无参）。
  除 MangaActivity 外 11 个 Activity 都有。
- `onCreate(Bundle)` —— 只在 Home、Live、Scan、Crash 的类清单里出现；
  Video、Search、File、Folder、History、Download、Keep、Manga 没有，
  它们的 onCreate 应在父类（上游 BaseActivity）里。已反编译的 3 个 onCreate
  都只有 `super.onCreate(bundle); y.g(this);`（`y.g` 为混淆辅助，用途未知）。
- `N(): void` —— Home、Live、Video、Crash、Download 有，用途未知，不猜测。
- `J(Toolbar)` —— File、Folder、History、Download、Keep 有；**推测**与 Toolbar
  设置有关（上游 mobile 版这些 Activity 调 `setSupportActionBar`），待确认。
- `S(...)` —— 各 Activity 签名不同（File 取 `File`，Folder 取
  `Activity/String/Result`，Search 取 `AppCompatActivity j/String`，
  History/Download 取无参或 `Y4.c`），用途未知，不猜测。
- JADX 类清单**不报告父类和接口**，也不报告访问修饰符。骨架文件里的父类
  （BaseActivity / PlaybackActivity）和 `public` 修饰符是按 5.9.3 结构参考暂定的，
  待按 5.1.6 时代上游源码确认；BaseActivity / PlaybackActivity 本身尚未恢复，
  骨架目前无法编译。
- flavor 问题：5.9.3 把 Home/Video/Live/Search 等拆成 leanback 和 mobile 两个
  flavor；5.1.6 APK 里每个 Activity 只有一个类，无法仅从 JADX 判断它对应哪个
  flavor，骨架暂放 `app/src/main/java/`，`app/src/leanback/`、`app/src/mobile/`
  的空目录结构保持原样，待确认后再分。

## 逐个 Activity

### HomeActivity — 主界面，LAUNCHER

- 文件：`app/src/main/java/com/fongmi/android/tv/ui/activity/HomeActivity.java`
- 类清单：14 方法，5 字段，0 内部类。证据：
  `class-com_fongmi_android_tv_ui_activity_HomeActivity-evidence.json`
- Manifest：exported=true，theme `@style/Theme.Splash`，
  configChanges=orientation|screenLayout|screenSize|smallestScreenSize；
  intent-filter 有 MAIN/LAUNCHER，另有 SEND（text/plain）和 VIEW
  （content/file/smb/rtmp/rtsp/http/https/ftp/ed2k/magnet/thunder/jianpian，
  video/*、audio/*）。
- 布局：`res/layout/activity_home.xml`（已确认存在）。
- 已确认的方法：`<init>`、`M()`、`N()`、`O(Bundle)`、`S(int)`、`T(Intent)`、
  `U()`、`q()`、`onConfigEvent(z3.d)`、`onConfigurationChanged(Configuration)`、
  `onCreate(Bundle)`、`onDestroy()`、`onNewIntent(Intent)`、`onServerEvent(z3.k)`。
- 反编译抽查：onCreate（见通用模板）、O()（见通用模板）。
- 字段：`f12519Q int`、`f12520M f5.d`、`f12521N android.support.v4.media.session.q`、
  `f12522O int`、`f12523P boolean`。
- 与 5.9.3 的差异：5.9.3 的 HomeActivity 分 leanback（558 行，约 58 方法）
  和 mobile（342 行，约 39 方法）两个版本，有 `initConfig`、`loadLive`、
  `getHistory`、`setAdapter`、`checkAction` 等可读方法；5.1.6 只有 14 个方法，
  逻辑大量在 fragment 适配器（O() 里建的 `d`）和 Config 里，不在 Activity 本身。
  `onConfigEvent` / `onServerEvent` 是 5.1.6 保留的事件入口（z3 事件总线）。
- 还缺：fragment 适配器 `d`、Config.vod/live/wall 的加载逻辑、
  `f12520M/f12521N` 等字段的真实类型与用途。

### VideoActivity — 点播播放

- 文件：`VideoActivity.java`
- 类清单：93 方法，49 字段，0 内部类。证据同名 `-evidence.json`。
- Manifest：launchMode=singleTop，
  configChanges=orientation|screenLayout|screenSize|smallestScreenSize。
- 布局：`res/layout/activity_video.xml`（已确认存在）。
- 已确认的方法：`<init>`、A0–Z0、a0–z0、b1/c1/d1 等混淆方法 70 余个；
  可读的：`onActionEvent(z3.a)`、`onActivityResult(int,int,Intent)`、
  `onCastEvent(z3.b)`、`onConfigurationChanged`、`onDestroy`、
  `onErrorEvent(z3.e)`、`onNewIntent`、`onPause`、
  `onPictureInPictureModeChanged(boolean,Configuration)`、
  `onPlayerEvent(z3.g)`、`onRefreshEvent(z3.h)`、`onResume`、`onStart`、
  `onStop`、`onUserLeaveHint`、`onWindowFocusChanged(boolean)`。
  注意：**没有 onCreate**（应在父类 PlaybackActivity 里）。
  有业务线索的方法：`W0(Vod)`、`f0(Vod)`、`d(Episode)`、`g0(): Flag`、
  `m0(): Site`、`P0(Parse)`、`l(Parse)`、`w0(Flag,boolean,boolean)`、
  `b1/c1(Activity,String×5[,boolean,boolean])`（疑似播放启动入口，待确认）、
  `h0/i0/j0/k0(): String`、`l0(): int`、`r0/s0(): boolean`。
- 反编译抽查：O()（见通用模板；另含 `R6.g.r("incognito", false)`、
  `DateTimeFormatter.ofPattern("HH:mm:ss")`、4 个 `O3.u` 播放辅助）。
- 字段：49 个，多为混淆名；可读类型有 `History`、`Flag`、`Site`、
  `ArrayList`、`String`、`int`、`boolean`，其余为 `O3.*`、`Q3.*`、`R3.*`、
  `F3.f`、`F2.c`、`w3.b`（绑定）、`A.h` 等混淆类型。
- 与 5.9.3 的差异：5.9.3 的 VideoActivity 分 leanback（1759 行，约 225 方法）
  和 mobile（1996 行，约 289 方法），继承 PlaybackActivity，实现
  VodPlaybackHost、ParseDialog.Listener、Flag/Episode/Quality/QuickAdapter
  等接口；5.1.6 只有 93 个方法，事件入口（onPlayerEvent、onCastEvent、
  onRefreshEvent）与 5.9.3 一致，说明播放事件结构在 5.1.6 时代已定型。
  5.9.3 新增的实验性内容（翻译服务、ChatGPT 设置等）不抄。
- 还缺：PlaybackActivity 父类、播放器（`O3.u`、`Q3.d` 等）的真实类型与逻辑、
  `b1/c1` 启动入口的确认、字幕/选集/清晰度适配器的恢复。

### LiveActivity — 直播

- 文件：`LiveActivity.java`
- 类清单：63 方法，30 字段，0 内部类。
- Manifest：exported=true，launchMode=singleTop，
  configChanges=orientation|screenLayout|screenSize|smallestScreenSize。
- 布局：`res/layout/activity_live.xml`（已确认存在）。
- 已确认的方法：`<init>`、A0–z0 等混淆方法 40 余个；可读的：
  `K(): boolean`、`X(): Live`、`W(EpgData)`、`j0(EpgData)`、`b(Live)`、
  `i0(Channel)`、`k0(Group)`、`g(Config)`、`c(long)`、`n(String)`、
  `p(CharSequence)`、`onActionEvent(z3.a)`、`onConfigurationChanged`、
  `onCreate(Bundle)`、`onDestroy`、`onErrorEvent(z3.e)`、`onPause`、
  `onPictureInPictureModeChanged`、`onPlayerEvent(z3.g)`、
  `onRefreshEvent(z3.h)`、`onResume`、`onStart`、`onStop`、`onUserLeaveHint`、
  `onWindowFocusChanged(boolean)`。
- 反编译抽查：onCreate（仅 super + `y.g(this)`）。
- 字段：30 个；可读类型有 `Group`（字段 `X`）、`Channel`、`Live` 相关
  （`EpgData`、`ArrayList`、`String`），其余为 `O3.*`、`C4.o`、`Q3.d`、
  `E3.h`、`F3.f`、`F2.c`、`A.h` 等混淆类型；另有 4 个 boolean、3 个 int。
- 与 5.9.3 的差异：5.9.3 的 LiveActivity 分 leanback（1176 行，约 151 方法）
  和 mobile（1244 行，约 158 方法），继承 PlaybackActivity，实现
  Group/Channel/EpgDataAdapter、LiveInput、LivePlaybackHost 等；
  5.1.6 只有 63 个方法，但分组（Group）、频道（Channel）、节目单（EpgData）、
  直播源（Live）四类业务对象已齐全，结构与 5.9.3 一致。
  注意：5.9.3 mobile 版有 `Biometric.Callback`（生物识别解锁直播），
  5.1.6 的 LiveActivity 类清单里没有生物识别相关方法，权限层面的生物识别
  在 APK 里存在，但未证实与 LiveActivity 直接相关，不下结论。
- 还缺：PlaybackActivity 父类、分组/频道/EPG 的加载逻辑、直播播放控制逻辑。

### SearchActivity — 搜索

- 文件：`SearchActivity.java`
- 类清单：5 方法，0 字段，0 内部类。是核心 Activity 里最薄的一个。
- Manifest：configChanges=screenLayout|screenSize|smallestScreenSize。
- 布局：`res/layout/activity_search.xml`（已确认存在）。
- 已确认的方法：`<init>`、`M(): q2.a`、`O(Bundle)`、`S(AppCompatActivity j, String)`、`q()`。
  **没有 onCreate、没有字段。**
- 反编译抽查：O()（见通用模板；bundle==null 时把混淆 fragment `k`
  加到 `R.id.container`，传 `keyword`）。
- 与 5.9.3 的差异：5.9.3 mobile 版 SearchActivity 只有 50 行、6 个方法
  （`start`、`getKeyword`、`getBinding`、`initView`、`onBackInvoked`），
  leanback 版 320 行、23 个方法（热词、联想、键盘等）；5.1.6 的 5 个方法与
  mobile 薄版规模接近，搜索逻辑主要在 fragment `k` 里，不在 Activity 本身。
- 还缺：fragment `k`（疑似搜索 fragment）的真实类名与逻辑、
  `S(AppCompatActivity,String)` 的用途确认（推测为启动入口，待确认）。

### FileActivity — 本地文件

- 文件：`FileActivity.java`
- 类清单：7 方法，4 字段。
- Manifest：configChanges=screenLayout|screenSize|smallestScreenSize。
- 布局：`res/layout/activity_file.xml`（已确认存在）。
- 已确认的方法：`<init>`、`J(Toolbar)`、`M()`、`O(Bundle)`、`S(File)`、
  `onOptionsItemSelected(MenuItem)`、`q()`。没有 onCreate。
- 字段：`f12511P int`、`f12512M A2.a`、`f12513N ui.adapter.J`、`f12514O java.io.File`。
- 与 5.9.3 的差异：5.9.3 leanback 版 73 行、8 方法，mobile 版 90 行、10 方法，
  都有 `isRoot`、`getBinding`、`initView`、`setRecyclerView`、`checkPermission`、
  `update`、`onItemClick`；5.1.6 的 7 个方法与之规模接近，结构应基本相同。
- 还缺：文件列表适配器 `ui.adapter.J`、根目录判断、权限检查逻辑。

### FolderActivity — 文件夹

- 文件：`FolderActivity.java`
- 类清单：7 方法，1 字段。
- Manifest：configChanges=screenLayout|screenSize|smallestScreenSize。
- 布局：`res/layout/activity_folder.xml`（已确认存在）。
- 已确认的方法：`<init>`、`J(Toolbar)`、`M()`、`O(Bundle)`、
  `S(Activity,String,Result)`、`onOptionsItemSelected(MenuItem)`、`q()`。
  没有 onCreate。字段只有 `f12515M v3.a`。
- 与 5.9.3 的差异：5.9.3 只有 mobile 版（79 行、9 方法），有 `start`、`getKey`、
  `getResult`、`getFragment`；5.1.6 的 `S(Activity,String,Result)` 与之对应
  （推测为启动/回传入口，待确认）。5.9.3 另有 `fragment_folder.xml`，
  5.1.6 的 res 里也有 `fragment_folder.xml`，结构应基本相同。
- 还缺：`v3.a` 的真实类型、文件夹 fragment 的恢复。

### HistoryActivity — 播放记录

- 文件：`HistoryActivity.java`
- 类清单：9 方法，3 字段。
- Manifest：configChanges=screenLayout|screenSize|smallestScreenSize。
- 布局：`res/layout/activity_history.xml`（已确认存在）。
- 已确认的方法：`<init>`、`J(Toolbar)`、`M()`、`O(Bundle)`、`S()`、
  `onCreateOptionsMenu(Menu)`、`onOptionsItemSelected(MenuItem)`、
  `onRefreshEvent(z3.h)`、`q()`。没有 onCreate。
- 字段：`f12516O int`、`f12517M w3.a`、`f12518N ui.adapter.x`。
- 与 5.9.3 的差异：5.9.3 只有 mobile 版（123 行、15 方法），有 `getHistory`、
  `onSync`、`onDelete`、`onItemClick`、`onItemDelete`、`onLongClick`；
  5.1.6 只有 9 个方法，`onRefreshEvent` 保留，删除/同步逻辑待恢复。
- 还缺：历史记录的加载、删除、同步逻辑。

### DownloadActivity — 下载（5.1.6 独有，5.9.3 无此 Activity）

- 文件：`DownloadActivity.java`
- 类清单：10 方法，5 字段。
- Manifest：configChanges=screenLayout|screenSize|smallestScreenSize。
- 布局：`res/layout/activity_download.xml`（已确认存在）。
- 已确认的方法：`<init>`、`J(Toolbar)`、`M()`、`N()`、`O(Bundle)`、
  `S(Y4.c)`、`onCreateOptionsMenu(Menu)`、`onDestroy()`、
  `onOptionsItemSelected(MenuItem)`、`q()`。没有 onCreate。
- 字段：`f12506Q int`、`f12507M g6.c`、`f12508N ui.adapter.n`、
  `f12509O long`、`f12510P O3.c`。
- 与上游的差异：**上游 5.1.6（提交 `0848ae16a1f9`，2026-01-28）的源码树里
  没有 DownloadActivity，也没有 `activity_download.xml`**；5.9.3 里也没有。
  证实 DownloadActivity 是 OKTV 分支自己加的功能，不是上游功能。
  不要从 5.9.3 抄，只能按 5.1.6 的 JADX 清单和 `adapter_download.xml` 恢复。
- 还缺：下载任务（`g6.c`、`O3.c`）的真实类型与逻辑、下载列表适配器 `ui.adapter.n`。

### KeepActivity — 收藏

- 文件：`KeepActivity.java`
- 类清单：8 方法，3 字段。
- Manifest：configChanges=screenLayout|screenSize|smallestScreenSize。
- 布局：`res/layout/activity_keep.xml`（已确认存在）。
- 已确认的方法：`<init>`、`J(Toolbar)`、`M()`、`O(Bundle)`、
  `onCreateOptionsMenu(Menu)`、`onOptionsItemSelected(MenuItem)`、
  `onRefreshEvent(z3.h)`、`q()`。没有 onCreate。
- 字段：`f12524O int`、`f12525M w3.a`、`f12526N ui.adapter.x`（与 HistoryActivity
  同型字段，推测为同类列表适配器，待确认）。
- 与 5.9.3 的差异：5.9.3 leanback/mobile 版 141 行、18 方法，有 `getKeep`、
  `onSync`、`onDelete`、`loadConfig`；5.1.6 只有 8 个方法，`onRefreshEvent` 保留。
- 还缺：收藏的加载、删除、同步逻辑。

### ScanActivity — 扫码

- 文件：`ScanActivity.java`
- 类清单：12 方法，3 字段。
- Manifest：configChanges=screenLayout|screenSize|smallestScreenSize。
- 布局：`res/layout/activity_scan.xml`（已确认存在），另有 ZXing 的
  `zxing_barcode_scanner.xml`、`view_scanner.xml`。
- 已确认的方法：`<init>`、`M()`、`O(Bundle)`、`a(c5.b)`、`h(List)`、
  `onConfigurationChanged`、`onCreate(Bundle)`、`onDestroy()`、`onPause()`、
  `onRequestPermissionsResult(int,String[],int[])`、`onResume()`、
  `onWindowFocusChanged(boolean)`。是次要 Activity 里生命周期最完整的一个。
- 反编译抽查：onCreate（仅 super + `y.g(this)`）。
- 字段：`f12555O int`、`f12556M v3.a`、`f12557N c5.n`。
- 与 5.9.3 的差异：5.9.3 只有 mobile 版（91 行、11 方法），有 `start`、
  `getBinding`、`onCreate`、`initView`、`barcodeResult`、
  `onRequestPermissionsResult`；5.1.6 的 12 个方法与之规模最接近，
  `a(c5.b)` / `h(List)` 推测与扫码回调有关，待确认。5.1.6 有 CAMERA 权限，
  与扫码功能对应。
- 还缺：ZXing 扫码回调的真实逻辑、权限申请流程。

### MangaActivity — 漫画（5.1.6 独有桩，5.9.3 无此 Activity）

- 文件：`MangaActivity.java`
- 类清单：**2 方法，0 字段**：只有 `<init>` 和 `M(): q2.a`。
  没有 onCreate、没有 O()、没有 q()、没有字段。
- Manifest：configChanges=screenLayout|screenSize|smallestScreenSize。
- 布局：**res/layout 里没有 `activity_manga.xml`**，布局引用未知。
- DEX 全文检索：三个 classes.dex 里含 `Manga` / `manga` 的字符串只有
  `Lcom/fongmi/android/tv/ui/activity/MangaActivity;` 这一条——
  没有 MangaFragment、没有 manga bean、没有其他漫画相关类。
  结论：5.1.6 APK 里的 MangaActivity 是一个**空壳/占位 Activity**，
  除继承 BaseActivity 模板外没有自己的逻辑。
- 与上游的差异：**上游 5.1.6（提交 `0848ae16a1f9`，2026-01-28）的源码树里
  没有 MangaActivity，也没有 `activity_manga.xml`**；5.9.3 里也没有。
  证实 MangaActivity 是 OKTV 分支自己加的占位 Activity，不是上游功能。
  不要从 5.9.3 抄，也不要凭空编一个漫画功能；恢复时先确认 5.1.6 时代
  它是否只是个占位入口。
- 还缺：确认它在 5.1.6 时代是否有入口（Home 的 fragment 里是否跳转到它），
  如确认是占位，保持空壳即可。

### CrashActivity — 崩溃页

- 文件：`CrashActivity.java`
- 类清单：5 方法，3 字段。
- Manifest：theme `@style/Theme.Crash`。
- 布局：`res/layout/activity_crash.xml`（已确认存在）。
- 已确认的方法：`<init>`、`M()`、`N()`、`S()`、`onCreate(Bundle)`。
  没有 O()、没有 q()。
- 字段：`f12503O int`、`f12504M android.support.v4.media.session.q`、
  `f12505N androidx.appcompat.app.g`。
- 与 5.9.3 的差异：5.9.3 的 CrashActivity（64 行，main 目录）用
  `ActivityCrashBinding` + `CustomActivityOnCrash`，有 `setCrash`、
  `showError`、`initEvent`（重启按钮）；5.1.6 的 5 个方法与之规模接近，
  但字段类型不同（`app.g` 对话框、`media.session.q`），细节待恢复。
- 还缺：崩溃日志展示、重启逻辑。

## 5.1.6 上游源码搜索结果（2026-12-08，含更正）

> **更正：本节此前写的“在 FongMi 名下仓库里未找到 5.1.6 上游源码”是错的。**
> 在核查 okcaptain/TV 时改用“按日期取提交、直接读当时 versionName”的办法，
> 找到了 5.1.6 的上游提交。早先失败是因为版本提升提交的信息是
> `Update yt lib`（不含 5.1.6 字样），关键词搜索查不到。

### 锚点（已核实）

- **FongMi/TV 提交 `0848ae16a1f99bc1360d285c23df3bfdf63567fe`**，
  2026-01-28T08:38:14Z，`Update yt lib`，父提交 `65b4f8074c14`（5.1.5/515）。
  该提交只改 2 个文件、8 行：versionCode 515→**516**、versionName 5.1.5→
  **5.1.6**，NewPipeExtractor v0.25.0→v0.25.1，media3Version 1.9.0→1.9.1。
  该提交的 `app/build.gradle`：compileSdk `release(36) { minorApiLevel = 1 }`、
  minSdk 24、targetSdk 28、versionCode 516、versionName "5.1.6"，
  flavor 为 leanback / mobile × arm64_v8a / armeabi_v7a，
  `minifyEnabled true`、`shrinkResources true`（与 APK 的 R8 混淆一致）。
- **5.1.6 版本窗口**：`0848ae16a1f9`（2026-01-28）至 `883dccd0a474`
  （2026-02-01，`Fix bug`，仍为 5.1.6）；2026-02-02 的 `86b9ab7c116e`
  升到 5.1.7/517，2026-02-08 的 `a2589b497e4a` 升到 5.1.8/518。
- **Release 仓库 changelog 对应**：FongMi/Release 提交 `8d92486ed77e`
  （2026-01-28T08:56:46Z，`Update to 5.1.6`，仅改 RELEASE.md）比 TV 的
  版本提升提交晚 18 分钟，内容“電視版 5.1.6 / 手機版 5.1.6：更新 yt 組件”，
  与 `Update yt lib` 一致。
- **该提交的源码树**（1115 个文件）：`HomeActivity` 在 leanback 与 mobile
  两个 flavor 下都有；`DownloadActivity`、`MangaActivity`、
  `activity_download.xml`、`activity_manga.xml` **均不在上游 5.1.6 树里**——
  证实这两个 Activity 是 OKTV 分支自己加的，不是 5.1.6 时代的上游功能。
- **APK 与上游 5.1.6 的已确认差异**：应用名 APK 是 `OKTV`、上游是 `TV`；
  minSdk APK 是 23、上游是 24；上游 5.1.6 的 `forcetech` 模块已含
  `com.gsoft.mitv.MainActivity` 与 `libmitv.so`，`forcetech`、`jianpian`、
  `zlive` 目录在上游 5.1.6 树里已存在（`pyramid`、`youtube` 目录没有）；
  上游 5.1.6 的 main manifest 里没有 CAMERA、DLNA、P2PService
  （待查 flavor manifest）。
- **下一步**：以 `0848ae16a1f9` 为基准，把 FongMi/TV 该提交的源码作为
  5.1.6 时代上游源码恢复的起点，再把 APK 独有的改动接回来。
  详见 `SOURCES.md`“5.1.6 上游锚点：已找到”。

### 搜索范围 1：FongMi 名下 26 个公开仓库（2026-12-08）

API `GET /users/FongMi/repos?per_page=100` 共 26 个：
AutoClick、bdj-runtime、BeiDou-ijl15、Box、Brita、Calculator、CatVodSpider、
chicory、Cosmic、FFmpeg、FongMi、Launcher、libplacebo、media、mpv、mpv-android、
nodejs-mobile、Painter、PainterObject、python-android、quickjs、quickjs-wrapper、
Release、Scan、TV、Xiaomi-Tools。无归档仓库。
有 tag 的仓库只有 8 个（chicory 32、Cosmic 64、FFmpeg 100+、nodejs-mobile 100+、
python-android 2、quickjs 1、quickjs-wrapper 1、Release 42），**没有任何一个仓库
有名为 `5.1.6` 的 tag**（FFmpeg 的 `n5.1.x` 是 FFmpeg 5.1 的发布 tag，与 TV
5.1.6 无关）。有 release 的只有 Release 仓库 4 个（5.9.3、5.9.2、5.9.1、module）。

### 搜索范围 2：commit search

- `5.1.6 user:FongMi`：共 5 条，唯一有关的是 FongMi/Release 的
  `8d92486ed77e`（2026-01-28，见上文锚点）；其余为 5.6.1、1.6.5、1.5.6 误命中。
- `Bump app version to 5.1.6`（repo:FongMi/TV）：0 条——因为 5.1.6 的提交信息
  是 `Update yt lib`，不是 Bump 格式。
- Release 仓库的 tag 从 5.6.5 开始（42 个），没有 5.1.6 的 tag；release 只到 5.9.1。

## okjack 5.1.6 分支 fork 搜索结果（2026-12-08，本次补充搜索）

结论先说：**未找到从 okjack 的 5.1.6 分支 fork 过去的仓库。**

### 搜索范围 1：OKJack 用户本人

- API `GET /users/OKJack`：login OKJack，id 52304969，2019-06-28 创建，
  public_repos 0，public_gists 0，followers 0。
- API `GET /users/OKJack/repos`：返回空列表。直接按 okjack 这个用户名找仓库
  目前是空的，可能是用户名拼写不同、仓库已删，或作者名不是 GitHub 登录名。

### 搜索范围 2：FongMi/TV 的 forks（按 stars 排序，前 200 个）

FongMi/TV 共有 3165 个 fork，本次只查了按 stars 排序的前 2 页（200 个），
其余约 2965 个未扫描——如后续要扩大范围，需分页继续查。
名字/描述含 ok 的 fork 如下：

| fork | stars | 默认分支 | 最后更新 | 版本（app/build.gradle） | 结论 |
|---|---|---|---|---|---|
| okcaptain/TV | 87 | release | 2026-12-02（仓库）；最后 push 2024-10-01 | 2.5.8 / 258（release、dev 分支同）；kitkat 分支 2.5.0 / 250 | **不是 5.1.6**，定格在 2.5.8（详见下节）。不要把 okcaptain 当作 okjack，两者无证据证明是同一人。 |
| mokudong/FongMiTV | 2 | release | 2026-05-20 | release 分支 5.4.1 / 541；fongmi 分支 5.1.8 / 518；okjack 分支 2.5.8 / 258 | 有一个字面叫 `okjack` 的分支，但其版本是 2.5.8（最后提交 e5cfcaeb994a，2024-10-01，Merge PR #580 from okcaptain/dev），不是 5.1.6。其 fongmi 分支 5.1.8 是本次查到的**最接近 5.1.6 的 fork 版本**（仅高两个小版本），但 commit search 在该仓库里对 5.1.6 为 0 条，未找到 5.1.6 提交。 |
| WoKee/TV | 1 | release | 2024-09-11 | 未查版本 | 仅名字含 ok，无 5.1.6 证据，未深入查。 |
| slasjh/FongMI-TV | 1 | release | 2025-05-12 | 2.5.8 / 258 | 描述“影视 ok影视 4.4”，版本 2.5.8，不是 5.1.6。 |
| littleXant/TV | 1 | release | 2025-01-13 | 2.7.4 / 274 | 描述“OK影视版本”，版本 2.7.4，不是 5.1.6。 |
| haihai1992/OKTV | 0 | fongmi | 2026-10-28 | 5.8.3 / 583 | 名为 OKTV，但版本是 5.8.3，不是 5.1.6。 |
| Ls-hue1994/OKTV | 0 | release | 2024-12-11 | 2.5.8 / 258 | 名为 OKTV，版本 2.5.8，不是 5.1.6。 |

### 搜索范围 3：GitHub search

- `OKTV`（repositories）：83 条；`OKTV fork:true`：158 条。
  前 20 条多为无关仓库（卡拉 OK、OKTVbot、oktv.ga 等）。与 FongMi/TV 有关的：
  `ff6locke/CinePlanetEX`（“Streaming Media Player OKTV Fongmi like”，
  不是 fork，2026-11-29 创建）、`sxf0372/OKTV-`（TVBox 配置接口，
  fork 自 tushen6/Tomorrow，不是 TV 源码）、`maroubao/oktv`（OK影视配置，
  不是源码）。
- `OKTV TV`：9 条，其中 `SYLONG7708/TV`（“Recovered OKTV source and
  self-healing publication pipeline”，不是 fork，2026-09-04 创建，
  无 app/build.gradle，分支多为 feature 分支）、`catvods/fmapp-replica`
  （“Clean-room reimplementation of the fmapp / OKTV TV player app”，
  不是 fork，2026-11-17 创建，GPL-3.0，无 app/build.gradle）。
  这两个都不是从 okjack fork 过去的 5.1.6 源码，未验证其与 APK 的对应关系，
  不采用。
- `okjack`（repositories）：2 条：`okcaptain/okjack-ffmpeg`（不是 fork，
  无描述，应为 FFmpeg 相关，与 TV 无关）、`okjacky1/okjacky`（无关）。
- GitHub search `OKTV+5.1.6`、`okjack+TV fork`：均为 0 条（用户初步核查结果，
  本次未重复跑全文搜索，以上 forks + 用户 + commit search 已覆盖主要路径）。

### okcaptain/TV 核查：定格在 2.5.8 的早期 OKTV 分支（2026-12-08 已核对）

- okcaptain/TV：FongMi/TV 的 fork，创建 2024-01-12，默认分支 release，
  5042 个提交，87 stars，21 个 fork，GPL-3.0，无 tags、无 releases。
- release 分支：提交 `2362d6845f4b`，2024-10-01T07:54:13Z，
  `Merge pull request #581 from okcaptain/release`；版本 **2.5.8 / 258**，
  minSdk 21，targetSdk 28，compileSdk 35；app_name **OKTV**；
  根目录有 forcetech、jianpian、pyramid、youtube、zlive。
- dev 分支：提交 `e5cfcaeb994a`，2024-10-01T07:51:45Z，
  `Merge pull request #580 from okcaptain/dev`；版本同样 **2.5.8 / 258**，
  同样有 forcetech、jianpian、pyramid、youtube、zlive。
- kitkat 分支：提交 `f4a5204f49bc`，2024-08-29，更早，版本 2.5.0 / 250，
  minSdk 16，compileSdk 34；根目录有 forcetech、jianpian、pyramid、zlive
  （无 youtube）。
- 最后一次 push：2024-10-01T07:54:30Z，之后再无更新。
- **上游在同一时期的版本**：FongMi/TV 在 2024-10-01 已是 2.6.4/264
  （提交 `e9d5b414698c`，2024-09-25，`Update build.gradle`），
  okcaptain 冻结时已落后上游约 6 个 versionCode；2024-08-29 时上游是
  2.5.7/257（`e2d01673f882`），okcaptain 的 2.5.8 应源自 2024-09 前后的
  上游状态。
- **上游从 2.6.4 到 5.1.6 的版本路径**（按日期取提交读 versionName）：
  2024-12-31 为 2.7.2/272；2025-03-31 为 3.4.4；2025-06-15 为 4.0.4；
  2025-09-30 为 4.3.5；2025-11-30 为 4.9.6；2026-01-12 为 5.1.3；
  2026-01-25 为 5.1.4；2026-01-28 为 **5.1.6/516**（锚点提交）。
  这些更新**都没有同步到 okcaptain/TV**。
- **结论：okcaptain/TV 很可能是 OKTV 分支的原作者仓库**（app_name OKTV、
  forcetech/jianpian/pyramid/youtube/zlive 与 APK 的 fork 特性对得上），
  **但版本定格在 2.5.8（2024-10-01），不能直接当 5.1.6 的源码用，
  只能当早期结构参考**。APK 是 5.1.6/516（minSdk 23，compileSdk 36），
  比 2.5.8 新约 15 个月、258 个 versionCode。
  okcaptain 与 OKJack 是否为同一人：**无证据**，不要把两者等同。
- 用户 2026-12-08 已批准：保持 5.1.6 APK 基线，把 okcaptain/TV 2.5.8
  只当早期定格参考，继续补核心与其他 Activity。

### 结论

- **没有找到从 okjack 5.1.6 分支 fork 过去的仓库。**
- okcaptain/TV 不是 okjack 的 5.1.6 fork（版本 2.5.8，定格于 2024-10-01）；
  mokudong/FongMiTV 的 `okjack` 分支也不是（版本 2.5.8）；OKJack 本人账号下
  没有公开仓库。
- **但 5.1.6 的上游源码锚点已经找到**：FongMi/TV 提交 `0848ae16a1f9`
  （2026-01-28），见本节开头与 `SOURCES.md`。okjack 的 fork 不再是必需路径。
- 如用户能提供 okjack 的准确 GitHub 用户名拼写、仓库地址或 fork 链接，
  可按该地址直接核查；否则按 APK 基线 + 上游 5.1.6 锚点推进。

## 还缺什么

1. **BaseActivity / PlaybackActivity**：12 个 Activity 的父类尚未恢复。
   5.9.3 里 BaseActivity（抽象，AppCompatActivity，抽象 `getBinding()`、
   `onCreate` 调 `setContentView(getBinding().getRoot())`、
   `initView(Bundle)`、`initEvent()`）和 PlaybackActivity（抽象，继承
   BaseActivity，实现 MediaController.Listener、Player.Listener、
   ServiceConnection）是恢复 Activity 逻辑的前提。5.1.6 的父类是否与之一致，
   待 5.1.6 时代上游源码确认。
2. **方法体逻辑**：除 6 个反编译抽查（Home onCreate/O、Search O、Video O、
   Live onCreate、Scan onCreate）外，其余 200 余个方法只有签名，逻辑待恢复。
   优先恢复：Video 的播放控制（`b1/c1` 启动入口、`w0(Flag,boolean,boolean)`、
   `P0/l(Parse)`）、Live 的分组/频道/EPG 加载、Home 的 fragment 适配器。
3. **MangaActivity 的入口确认**：如确认是占位，保持空壳即可；如 Home 有跳转，
   需补跳转逻辑。
4. **DownloadActivity 的下载逻辑**：5.9.3 无对应物，只能按 5.1.6 的 JADX 清单
   和 `adapter_download.xml` 恢复。
5. **依赖版本固定**与**签名配置（CN=Shmx）**：见 README，尚未做。
6. **CatVodSpider 爬虫**：下一步，未在本轮做。
