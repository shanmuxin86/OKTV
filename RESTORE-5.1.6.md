# 源码恢复 — OKTV 5.1.6（上游锚点 0848ae16）

恢复时间：2026-12-08。基准：5.1.6 标准版 APK（`com.fongmi.android.tv`，
5.1.6/516，SHA256 `76fdb7edfc46cab43a3d6ead66822f97be2e6b06cf15e5bf200395360d372d17`）。
5.9.3 只作参考，没有合并它的实验性新功能。pro 5.2.1 是第三方再包装，
没有当基准，没有带广告 SDK / 加固进来。

## 1. 上游锚点（已核实）

- 仓库：FongMi/TV（GPL-3.0），本地只读副本在
  `~/workspace/rea-apk/upstream-5.1.6/`（由
  `~/workspace/rea-apk/reference/fongmi-tv-history` 用
  `git worktree add 0848ae16a1f99bc1360d285c23df3bfdf63567fe` 取出，
  detached HEAD，883 个文件）。
- 提交：`0848ae16a1f99bc1360d285c23df3bfdf63567fe`，2026-01-28T08:38:14Z，
  `Update yt lib`，父提交 `65b4f8074c14`（5.1.5/515）。
- 核对：checkout 后的 `app/build.gradle` 确实是 versionCode **516**、
  versionName **"5.1.6"**、minSdk **24**、targetSdk **28**、
  compileSdk `release(36)`。5.1.6 窗口 2026-01-28 至 2026-02-01。
- 没有运行仓库里的任何构建/安装脚本，没有运行 gradle build。

## 2. BaseActivity / PlaybackActivity — 确认结果（重要更正）

- **5.1.6 时代上游根本没有 PlaybackActivity。** 全树 grep 无此文件；
  之前骨架里按 5.9.3 暂定 VideoActivity 继承 PlaybackActivity 是错的，
  已纠正：5.1.6 的全部 Activity 都直接继承 BaseActivity。
- BaseActivity 有两个 flavor 版本，都已恢复：
  - mobile：`app/src/mobile/java/.../ui/base/BaseActivity.java`（138 行，
    含头注释；上游 129 行）。`onCreate` 里调 `getBinding()`（抽象）、
    `initView(Bundle)`、`initEvent()`。这与 APK 反编译模板完全吻合：
    HomeActivity 的 `O(Bundle)` 就是 `initView(Bundle)`，`M()` 就是
    `getBinding()`，`q()` 就是 `initEvent()`，Home 的 `onCreate` 只有
    `super.onCreate(bundle); y.g(this);`（其余工作在父类 onCreate 里）。
  - leanback：`app/src/leanback/java/.../ui/base/BaseActivity.java`（143 行，
    上游 134 行）。与 mobile 版不同：`initView()` 无参、用
    `Util.hideSystemUI` + AutoSize（`hackResources` / `getResources`），
    没有 EdgeToEdge。leanback 版没有用 APK 证据逐项核对过（APK 证据
    来自 mobile 包），只按上游原样恢复。
- 两个 BaseActivity 都是上游原文，仅加了来源头注释。

## 3. 恢复的文件（26 个，9288 行）

除注明外，全部是上游锚点文件原文，仅加了来源头注释（提交、文件路径、
APK SHA256），没有改过一行上游代码。行数含头注释（约 9 行）。

| 文件 | 行数 | 来源 |
|---|---|---|
| `app/src/mobile/java/.../ui/base/BaseActivity.java` | 138 | 上游 mobile |
| `app/src/leanback/java/.../ui/base/BaseActivity.java` | 143 | 上游 leanback |
| `app/src/mobile/java/.../ui/activity/HomeActivity.java` | 245 | 上游 mobile（236 行） |
| `app/src/mobile/java/.../ui/activity/VideoActivity.java` | 1702 | 上游 mobile（1693 行） |
| `app/src/mobile/java/.../ui/activity/LiveActivity.java` | 1179 | 上游 mobile（1170 行） |
| `app/src/mobile/java/.../ui/activity/SearchActivity.java` | 59 | 上游 mobile（50 行） |
| `app/src/mobile/java/.../ui/activity/FileActivity.java` | 99 | 上游 mobile（90 行） |
| `app/src/mobile/java/.../ui/activity/FolderActivity.java` | 83 | 上游 mobile（74 行） |
| `app/src/mobile/java/.../ui/activity/HistoryActivity.java` | 132 | 上游 mobile（123 行） |
| `app/src/mobile/java/.../ui/activity/KeepActivity.java` | 152 | 上游 mobile（143 行） |
| `app/src/mobile/java/.../ui/activity/ScanActivity.java` | 101 | 上游 mobile（92 行） |
| `app/src/mobile/java/.../ui/activity/DownloadActivity.java` | 128 | **OKTV 独有桩**，见 §5 |
| `app/src/mobile/java/.../ui/activity/MangaActivity.java` | 54 | **OKTV 独有桩**，见 §5 |
| `app/src/leanback/java/.../ui/activity/HomeActivity.java` | 506 | 上游 leanback（498 行） |
| `app/src/leanback/java/.../ui/activity/VideoActivity.java` | 1465 | 上游 leanback（1456 行） |
| `app/src/leanback/java/.../ui/activity/LiveActivity.java` | 1077 | 上游 leanback（1068 行） |
| `app/src/leanback/java/.../ui/activity/SearchActivity.java` | 180 | 上游 leanback（171 行） |
| `app/src/leanback/java/.../ui/activity/FileActivity.java` | 83 | 上游 leanback（74 行） |
| `app/src/leanback/java/.../ui/activity/KeepActivity.java` | 113 | 上游 leanback（104 行） |
| `app/src/leanback/java/.../ui/activity/CastActivity.java` | 562 | 上游 leanback（553 行），leanback 独有 |
| `app/src/leanback/java/.../ui/activity/CollectActivity.java` | 202 | 上游 leanback（193 行），leanback 独有 |
| `app/src/leanback/java/.../ui/activity/PushActivity.java` | 74 | 上游 leanback（65 行），leanback 独有 |
| `app/src/leanback/java/.../ui/activity/SettingActivity.java` | 355 | 上游 leanback（346 行），leanback 独有 |
| `app/src/leanback/java/.../ui/activity/SettingPlayerActivity.java` | 185 | 上游 leanback（176 行），leanback 独有 |
| `app/src/leanback/java/.../ui/activity/VodActivity.java` | 198 | 上游 leanback（189 行），leanback 独有 |
| `app/src/main/java/.../ui/activity/CrashActivity.java` | 73 | 上游 main（64 行） |

原先放在 `app/src/main/java/.../ui/activity/` 的 12 个桩文件已处理：
9 个 mobile 桩（File/Folder/History/Home/Keep/Live/Scan/Search/Video）
已删除，改由 flavor 目录里的上游原文代替；CrashActivity 已在原位置
替换为上游原文；Download/Manga 两个 OKTV 独有桩已移到 mobile 目录。
`app/src/main/java/` 不再有重复的 Activity 类。已用脚本核对：24 个
复制文件与上游逐字一致（仅头注释不同），无重复类。

## 4. APK 与上游不一致的地方（没有悄悄改，都记在这里）

### 4.1 方法数 / 字段数：APK 普遍比上游少一半左右

APK 类清单（REA + JADX，证据在 `~/workspace/rea-apk/classes/`）
与上游 mobile 源码的方法数对比（上游方法数是源码声明的大致统计，
含 private 方法；APK 是 JADX 类清单计数）：

| Activity | APK 方法 / 字段 | 上游 mobile 方法 / 字段（约） |
|---|---|---|
| HomeActivity | 14 / 5 | 27 / 3 |
| VideoActivity | 93 / 49 | 213 / 32 |
| LiveActivity | 63 / 30 | 145 / 23 |
| SearchActivity | 5 / 0 | 6 / 0 |
| FileActivity | 7 / 4 | 10 / 3 |
| FolderActivity | 7 / 1 | 9 / 1 |
| HistoryActivity | 9 / 3 | 15 / 2 |
| KeepActivity | 8 / 3 | 18 / 2 |
| ScanActivity | 12 / 3 | 11 / 2 |
| CrashActivity | 5 / 3 | 6 / 1 |

解释（诚实记录，不是结论）：最可能的原因是上游 `app/build.gradle`
里 release 构建开了 `minifyEnabled true` + `shrinkResources true`，
R8 会内联/删掉大量 private 小方法，所以 DEX 里的类比源码薄；字段
反而多，可能是 R8 合成字段。不能排除 OKTV 分支本身也改过逻辑。
**本次恢复没有按 APK 方法数去删上游方法**——没有 mapping.txt，
无法逐个对应哪个上游方法被内联、哪个被分支删掉，硬删会编造。
恢复的文件就是上游 5.1.6 原文；如果以后要逐方法对齐，需要拿
JADX 全量反编译 APK 的 Video/LiveActivity 逐个方法比对，那是下一步。

### 4.2 APK 有、上游没有的方法

- `HomeActivity.onConfigEvent`：APK 类清单里有，全树 grep 上游 5.1.6
  无此方法（只有 `onServerEvent`，mobile/leanback Home 都有）。
  这是 OKTV 分支自己加的事件入口，恢复的上游 HomeActivity 里没有它，
  需要以后按 APK 证据单独补（不要凭空写实现）。
- 其余 APK 可读方法（`onPlayerEvent`、`onCastEvent`、`onRefreshEvent`、
  `onErrorEvent`、`onActionEvent` 等）经核对都在上游 mobile 对应文件里。

### 4.3 OKTV 分支独有改动（已接 / 待接）

- 应用名 **OKTV**：已在骨架里，`res/values/strings.xml` 的 `app_name`
  就是 OKTV（apktool 解码所得），恢复时没有动。
- **minSdk 23**：`app/build.gradle` 保持 23，没有改成上游的 24。
  versionCode 516 / versionName 5.1.6 没有动。
- forcetech / jianpian / zlive：上游 5.1.6 树里已有（`forcetech/`、
  `jianpian/`、`zlive/` 目录），不是 OKTV 独有；本次没有恢复这些模块，
  见 §7。
- **pyramid / youtube**：上游 5.1.6 树里没有这两个顶层模块，是 OKTV
  分支加的（此前 variant 核对的结论）。本次没有恢复，待以后按 APK
  证据处理，不要从 5.9.3 抄。
- DLNA / P2P / mitv / 扫码：APK manifest 里有，属 OKTV 分支特性；
  本次只恢复了 Activity 和 BaseActivity，这些服务/组件的源码未恢复。

## 5. DownloadActivity / MangaActivity（OKTV 独有，上游没有）

- 两者在上游 5.1.6 树里没有任何文件和引用，已再次 grep 确认。
- DownloadActivity：仍为 JADX 桩（mobile 目录，128 行），10 方法 /
  5 字段，布局 `res/layout/activity_download.xml` 和
  `adapter_download.xml` 已在骨架里。恢复线索：上游有
  `utils/Download.java`（OkHttp 下载工具类）和 Thunder 下载
  （`player/extractor/Thunder.java`），但上游没有 DownloadAdapter，
  所以 DownloadActivity 的完整逻辑无法从上游拼出来，需要以后拿
  JADX 反编译 APK 的 DownloadActivity 逐方法恢复。
- MangaActivity：仍为空壳占位（mobile 目录，54 行），APK 里只有
  `<init>` 和 `M()`，res 里没有对应的 activity 布局。保持空壳，
  不要编造漫画功能。

## 6. 依赖版本（已按锚点固定）

`gradle/libs.versions.toml` 和 `app/build.gradle` 的 dependencies 已按
锚点 `app/build.gradle` + 根 `build.gradle` 的 `project.ext` 逐字固定，
AGP 由骨架的 8.8.2 改为锚点的 **8.13.2**（根 `build.gradle` 同步改了）：

| 库 | 锚点版本 |
|---|---|
| AGP | 8.13.2 |
| media3 | 1.9.1 |
| gson | 2.13.2 |
| glide | 5.0.5 |
| okhttp | 5.3.2 |
| NewPipeExtractor | v0.25.1 |
| appcompat 1.7.1，core-splashscreen 1.2.0，media 1.7.1，palette 1.0.0，recyclerview 1.4.0，room 2.8.4，swiperefreshlayout 1.2.0，viewpager2 1.1.0，customactivityoncrash 2.4.0，lottie 6.7.1，materialdesigncolors 1.0.0，TextDrawable 1.0.3，LibRtmp v3.2.0.m2，material 1.13.0，permissionx 1.8.1，jetty 8.1.21.v20160908，cling 2.1.1，eventbus 3.3.1，nanohttpd 2.3.1，simple-xml 2.7.1，android-gif-drawable 1.2.30，leanback 1.2.0，AndroidAutoSize 1.2.1，biometric 1.1.0，flexbox 3.0.0，zxing 4.3.0，desugar_jdk_libs_nio 2.1.5 | 见 `gradle/libs.versions.toml` |

注意：上游 `app/build.gradle` 的 flavor 是 `mode`（leanback/mobile）×
`abi`（arm64_v8a/armeabi_v7a）两个维度；骨架 `app/build.gradle` 仍是
`device` 单维度 + abi splits。依赖已固定，但 flavor 结构差异留待
编译前统一（见 §7）。

## 7. 还缺什么 — 是否具备尝试编译的条件：否

**不要尝试编译。** 恢复的只是 26 个 Java 文件，上游锚点 `app/src`
里共有 331 个 Java 文件，骨架现在只有 26 个，缺约 305 个，另加模块：

1. **其余 Java 源码**（上游 `app/src/main/java` 156 个文件）：
   App、Constant、Setting、Startup、api/（config、loader）、bean/、
   db/、event/、impl/、player/、receiver/、service/、ui/（adapter、
   custom、dialog、fragment、presenter、view 等）、utils/ 等全部未恢复。
   恢复的 Activity 引用的 Fragment、Adapter、Config、Player、Dialog
   全在这些文件里，没有它们，Activity 单独无法编译。
2. **flavor 专属的其余 Java**：leanback/mobile 各有约 175 个文件，
   本次只恢复了 Activity + BaseActivity；BaseFragment、BaseVodHolder、
   ViewType、presenter、receiver 等未恢复。
3. **三个子模块**：`:catvod`、`:chaquo`、`:quickjs`（上游共 38 个 Java
   文件 + 各自的 build 配置），骨架 `settings.gradle` 里没有 include
   它们，`app/build.gradle` 里的 `project(':catvod')` 等引用目前是悬空的。
   另有 `forcetech`、`jianpian`、`thunder`、`tvbus`、`zlive`、`hook`、
   `other` 等上游顶层模块未恢复。
4. **leanback 资源**：骨架 `res/` 来自 mobile APK 的 apktool 解码；
   上游 leanback flavor 自己的 `res/layout/`（activity_cast、
   activity_collect、activity_push、activity_setting、activity_vod 等）
   和 leanback manifest 差异未恢复。
5. **Gradle 配置缺口**：`settings.gradle` 缺 jitpack、flatDir
   （`app/libs`）、4thline 仓库和三个子模块的 include；根
   `build.gradle` 缺 Chaquopy 插件（上游 17.0.0）；`app/build.gradle`
   的 flavor 维度与上游不一致（见 §6）。
6. **签名**：未生成 keystore。以后发布用 CN=Shmx，不要用原 CN=FongMi。
7. **CatVodSpider**：爬虫实现未恢复（`assets/js/lib/*` 已有，但
   Java/Python/QuickJS 爬虫要对照 CatVodSpider 补）。
8. **待逐方法对齐**：§4.1 的方法数差异、§4.2 的 `onConfigEvent`、
   §5 的 DownloadActivity 逻辑，需要 JADX 全量反编译比对。

## 8. 下一步建议

1. 按同样办法把上游锚点的其余源码整树恢复：先 `app/src/main/java`
   （156 个文件），再两个 flavor 的其余文件，再 `:catvod` / `:chaquo` /
   `:quickjs` 三个模块和 `forcetech` / `jianpian` / `thunder` /
   `tvbus` / `zlive`，同时补 leanback 资源和 settings/flavor 配置。
   这一步量大，建议分批做、每批核对。
2. 再用 JADX 全量反编译 APK 的 Video/Live/Home/DownloadActivity，
   逐方法核对 §4.1 / §4.2 / §5 的差异，补 `onConfigEvent` 和
   DownloadActivity 逻辑。
3. 补齐后先做 `./gradlew assembleDebug` 编译验证，再做设备/模拟器
   冒烟测试（播放、直播、搜索、下载），不要追 5.9.3 的新功能。
4. pro 分支（5.2.1 还是 5.2.8）等 5.1.6 完成后再定，不要现在动手。

---

# 第二阶段（2026-12-08）：整树恢复

分 4 路并行恢复。3 路完成并已核对；第 4 路（子模块与顶层模块）最初因带 `.git` 的本地 checkout 被执行风险检查阻断，后经用户放行改用 GitHub 源码包完成复制，见 §9.3。

## 9.1 app/src/main/java 其余 155 个文件 — 完成

- 恢复 155 个文件，上游源码行数 16,480 行（含头注释 17,875 行）。上游 main 共 156 个 Java 文件，减去第一阶段已恢复的 CrashActivity，全部恢复，无遗漏。
- 逐字比对 155/155 通过（去掉 9 行头注释后与上游逐字一致）。详见 [RESTORE-PHASE2-MAIN.md](sandbox://workspace/oktv-5.1.6/RESTORE-PHASE2-MAIN.md)（317 行，按 25 个子目录分组）。
- 异常（无真正异常）：同名类在不同包（`Parse` 在 bean 与 server/process、`DanmakuAdapter` 在 gson 与 ui/adapter，上游原样）；12 个文件含嵌套 public 枚举/接口；`DanmakuDialog.java` 上游首行为空行，头注释加在其前。

## 9.2 flavor 剩余 Java 文件 — 完成

- 恢复 152 个文件（mobile 76 + leanback 76），总行数 12,953 行（mobile 7,156 / leanback 5,797；`wc -l` 口径因 37 个上游文件无末尾换行而少计 37 行）。
- 逐字比对 152/152 通过（去掉头注释后字节级一致，独立复核脚本二次验证）。第一阶段 25 个 flavor 文件复核也与上游一致。
- 现状：mobile 88 个文件（86 上游 + Download/Manga 两个 OKTV 独有桩），leanback 89 个，与上游总数完全对齐。mobile 与 leanback 有 38 个同路径但内容不同的文件，属 flavor 隔离，分别保留，未合并。详见 [RESTORE-PHASE2-FLAVOR.md](sandbox://workspace/oktv-5.1.6/RESTORE-PHASE2-FLAVOR.md)（386 行）。
- app/src Java 文件总数现为 **333 个**（main 156 + mobile 88 + leanback 89），共约 41,539 行（含头注释）；上游 app/src 共 331 个，多出的 2 个是 OKTV 独有的 Download/Manga 桩。

## 9.3 子模块与顶层模块 — ✅ 已完成（改用 GitHub 源码包复制）

- **状态：复制已完成。** 最初从带 `.git` 的本地 checkout（`~/workspace/rea-apk/upstream-5.1.6/`）复制被执行风险检查两次阻断，未执行任何复制。经用户放行，改用 GitHub 官方源码包 `https://codeload.github.com/FongMi/TV/tar.gz/0848ae16a1f99bc1360d285c23df3bfdf63567fe`（26M，SHA256 `c0a56ba322a8f26caa838bbd099dacf08c6e1d0143fab36487ac2c25a284cfa7`），下载到 `/tmp/fongmi-tv-0848ae16.tar.gz` 并解压到 `/tmp/fongmi-tv-0848ae16/TV-0848ae16a1f99bc1360d285c23df3bfdf63567fe/`。该源码包**没有 `.git`**（全树检索 0 个），未在其中运行 git / 包管理 / 构建命令，未运行其中任何脚本。解压后先核对 `app/build.gradle` 确实是 versionCode **516**、versionName **"5.1.6"**、minSdk 24，再动手复制。带 `.git` 的 checkout 自始至终未再被用于复制。
- **复制结果：** 10 个目录全部复制到位，共 **134 个文件、74 个 Java 文件**：catvod 29/23/1803 行、chaquo 11/3/336、quickjs 22/12/986、forcetech 15/8/210、jianpian 6/1/31、thunder 29/22/1087、tvbus 5/2/192、zlive 6/1/12、hook 5/2/562、other 6/0/0（`wc -l` 口径 Java 原文共 5219 行，与 RESTORE-PHASE2-MODULES.md §1 清单逐模块一致）。74 个 Java 文件均已加 9 行来源头注释（含锚点提交与上游相对路径），含头注释后 Java 共 5885 行。
- **比对结果：** 去掉头注释后 74 个 Java 文件与源码包逐字一致（mismatch 0）；非 Java 文件 `diff -r` 逐字节一致（10 个模块均为 0 处差异）。骨架 `app/src/main/assets/js/lib/` 的 7 个文件 md5 在复制前后未变（未被覆盖）；quickjs 的 JS 在它自己目录 `quickjs/src/main/assets/js/lib/` 下，与骨架 assets 是不同位置，5 个 md5 不同的文件仍各保留一份，打包时同名 assets 取舍待定（见下）。
- **pyramid / youtube：** 各建仅含 `README.md` 的占位目录（内容按 RESTORE-PHASE2-MODULES.md §6），未编造代码，未从 5.9.3 抄。
- **模块接线 — ✅ 已完成（用户决定：project 依赖，模块 minSdk 降到 23，2026-12-08）。** 详见 [RESTORE-PHASE2-MODULES.md](sandbox://workspace/oktv-5.1.6/RESTORE-PHASE2-MODULES.md) §9。`settings.gradle` 现 include `:app`、`:catvod`、`:chaquo`、`:quickjs`、`:forcetech`、`:jianpian`、`:thunder`、`:tvbus`、`:hook`（共 9 个）；`app/build.gradle` 的 dependencies 里对应加了 8 条 `implementation project(':...')`（forcetech、jianpian、thunder、tvbus、hook 为新增，catvod/chaquo/quickjs 原有）。接线依据是 `:app` Java 代码的实际 import：catvod 91 文件/138 条、chaquo 1 文件（PyLoader）、quickjs 1 文件（JsLoader，`com.fongmi.quickjs.*`）、forcetech 1 文件（Force.java）、jianpian 1 文件（JianPian.java）、thunder 1 文件（Thunder.java，4 条）、tvbus 1 文件（TVBus.java，2 条）、hook 2 文件（App.java、bean/Core.java）。**`:zlive` 未接线**：`app/src` 的 Java 与 XML 里对 `com.east.android.zlive` / `ZLive` 的引用为 0（只在文档里提到），按“只给实际被 import 的模块接线”不猜，先不接；`other/` 无 `build.gradle` 不是模块，`pyramid/`、`youtube/` 只有 README 占位，均不接。9 个有 `build.gradle` 的模块（catvod、chaquo、quickjs、forcetech、jianpian、thunder、tvbus、zlive、hook，含未接线的 zlive）的 `minSdk` 已全部由 24 改为 23（各在 `defaultConfig` 里，单行改动，其他版本/依赖未动），与 app 的 minSdk 23 一致；`settings.gradle` 与 `app/build.gradle` 里“模块还不存在”的过期注释已更新。模块间依赖无需补：chaquo、quickjs、forcetech、jianpian、thunder、tvbus 的 `build.gradle` 里原有 `implementation project(':catvod')`，与它们 Java 代码里对 `com.github.catvod.*` 的 import 一一对应；catvod、hook、zlive 无 project 依赖；Java 层面也没有除 catvod 之外的跨模块 import。未实际构建（本机无 Android SDK/Gradle Wrapper），只做了静态核对。另注意：forcetech、tvbus、zlive 的 ndk `abiFilters` 仍只含 `armeabi-v7a`，与 OKTV 的 arm64-v8a 分包策略有冲突，构建时需复核，未改。
- **已完成的部分（只读核查，全部记录在 [RESTORE-PHASE2-MODULES.md](sandbox://workspace/oktv-5.1.6/RESTORE-PHASE2-MODULES.md)（344 行））：**
  - 模块清单（上游实测）：catvod 29 文件/23 Java/1803 行、chaquo 11/3/336、quickjs 22/12/986、forcetech 15/8/210、jianpian 6/1/31、thunder 29/22/1087、tvbus 5/2/192、zlive 6/1/12、hook 5/2/562、other 6/0/0，合计 134 个文件、74 个 Java 文件、5219 行。
  - 引用方式：只有 `:catvod`、`:chaquo`、`:quickjs` 进了上游 settings/build；forcetech/jianpian/thunder/tvbus/zlive/hook 上游有源码和 `build.gradle` 但**没有任何 Gradle 引用**，而 `:app` 的 Java 代码确实 import 它们（Force/JianPian/TVBus/Thunder/Hook）——**上游 5.1.6 checkout 原样无法编译 `:app`**，可能解释是 FongMi 本地另有接线，或这些模块预编译成 `.aar` 进 `app/libs/`（checkout 里 `app/libs/` 是空目录）。接线方案二选一（project 依赖，或打 `.aar` 进 `app/libs/`），不要混用。
  - minSdk 冲突：全部上游模块 `build.gradle` 写 `minSdk 24`，OKTV app 是 23，接线时需决定降模块到 23 或接受 24。
  - catvod 与 assets/js 的对应关系：catvod 是纯 Java 爬虫实现（抽象接口 + 网络栈 + 工具），不是某份 JS 的 Java 版；quickjs 的 Spider 加载 `assets/js/lib/http.js`、`spider.js`，Module.fetch 按 `lib/xxx.js` 解析到 `assets/js/lib/xxx.js`；chaquo 是 Python 爬虫（Chaquopy，`src/main/python/`）。骨架 `app/src/main/assets/js/lib/` 与上游 `quickjs/src/main/assets/js/lib/` 的 7 个同名文件 md5 对比：cat.js、similarity.js 相同，cheerio.min.js、crypto-js.js、gbk.js、http.js、spider.js 不同——OKTV 分支改过这些 JS，复制 quickjs 时不要覆盖骨架 assets，打包时同名 assets 取舍待定。另：上游 chaquo 写 Python 3.10，APK 内为 3.8，又一处 APK-vs-上游差异。
  - pyramid/youtube 清单：上游全树 pyramid 0 命中；youtube 无顶层模块，但 app 内已有 `player/extractor/Youtube.java`（NewPipeExtractor）+ `player/Source.java`，已在骨架内恢复，无需顶层模块。APK manifest、字符串表、assets 里 pyramid/youtube 均 0 字面命中；dex 经 R8 混淆，无法用类名确认 dex 内是否藏有 pyramid 逻辑，留 TODO。okcaptain/TV 2.5.8 根目录确有 `pyramid/` 与 `youtube/`，仅作结构参考，绝不直接抄 2.5.8 代码。
- **接线已定（见上条）：** project 依赖，不用 `.aar`；模块 minSdk 已全部降到 23。`app/libs/` 里不要再放这些模块的 `.aar` 副本，不要混用两种接法。

## 9.4 leanback 资源与 settings/flavor 配置 — 完成

详见 [RESTORE-PHASE2-CONFIG.md](sandbox://workspace/oktv-5.1.6/RESTORE-PHASE2-CONFIG.md)（360 行）。

- leanback 资源：上游 `leanback/res` **172 个文件**原样复制到 `app/src/leanback/res/`，`diff -r` 逐字节一致；骨架 `main/res` 一个文件没动。172 个中 78 个与 main/res 同路径（全部内容不同：多为 apktool 重序列化，另有真实 flavor 差异——4 张壁纸 TV/手机版不同、图标 tint、45 个 TV 布局、strings 仅 13 条），94 个 leanback 独有（Cast/Push/Collect/Setting/Vod 等 24 个 layout、46 个 drawable、3 档密度首页图标、banner 等）。另记录：mobile/res 171 文件中有 12 个在 APK 里不存在（R8 裁剪）；上游 main/res 44 文件中 7 个与骨架相同，证实的 OKTV 真改动是 `app_name` TV→OKTV 与 `ic_logo.png` 换图；assets 5 个文件不同（OKTV 改动，未覆盖），39 个 APK 独有文件保留。
- settings/flavor 统一：`settings.gradle` 按上游补齐 jitpack、flatDir（`$rootDir/app/libs`）、4thline.org/m2 仓库与 include `:catvod`、`:chaquo`、`:quickjs`，`rootProject.name` 保持 `OKTV`。根 `build.gradle` 补 `com.android.library 8.13.2`、`com.chaquo.python 17.0.0` 插件声明与 `project.ext`（gson 2.13.2 / glide 5.0.5 / media3 1.9.1 / okhttp 5.3.2），与 `libs.versions.toml` 核对一致。`app/build.gradle` 的 `flavorDimensions` 改为 `["mode","abi"]`，productFlavors 按上游写 leanback/mobile/arm64_v8a/armeabi_v7a（含 ndk abiFilters），删除 device 维度 + abi splits；minSdk 保持 23，versionCode 516 / versionName 5.1.6 不动；release 的 minify/shrink 保持关闭并注明原因；dependencies 段未动。5 处刻意没改的上游差异（compileSdk 36.1、`annotationProcessorOptions`、`packagingOptions` 等）已在该文档 §2 列出。

## 9.5 OKTV 独有逻辑

- **HomeActivity.onConfigEvent — ✅ 已按 JADX 全量反编译填实（2026-12-08，详见 JADX-FULL-DECOMPILE.md §1.7）。**
  参数类型确为 ConfigEvent（dex `z3/d` / `w3/d`，单字段 + Type 枚举 COMMON/VOD/LIVE/WALL/BOOT），不是已存在类的改名/别名；
  新建 `app/src/main/java/com/fongmi/android/tv/event/ConfigEvent.java`（96 行，字段 1 个、方法 6 个，内嵌 Type 枚举 5 值），
  两版 BaseActivity 各 +1 个 `onConfigEvent`（WALL 分支改为桥接 `RefreshEvent.wall()`，见该文档 §1.7；`Q()` 窗口背景路径原文已记录，是否另行恢复由集成阶段决定），
  两版 HomeActivity 的桩已填入 dex 方法体（VOD/COMMON/BOOT 分发），`@Subscribe` 改为 `@Override`。
  类名 "ConfigEvent" 仍是按方法名推测的去混淆名（无 mapping.txt，不可恢复）。~~未加入：leanback SettingActivity 的 onConfigEvent（`S()` 未能映射），手机版 SettingFragment 的同名方法同理，待 `S()` 映射清楚后补。~~ **已补（2026-12-11，见 §9.17）**：`S()` 查清是 `setCacheText()`，两个方法均已写入。
- **DownloadActivity — ✅ 已按 JADX 全量反编译改写为完整还原（2026-12-08，详见 JADX-FULL-DECOMPILE.md §1.2–1.4）。**
  10/10 方法体已填（292 行），并纠正了桩的两处映射错误：`N()` = `initEvent()`（桩标未知），`q()` = `onBackPressed()`（桩标成 `initEvent()`，错），按仓库 BaseActivity 落笔为 `onBackInvoked()`。
  新建 DownloadService（152 行，完整还原，只做进度通知）、DownloadAdapter（237 行，列表渲染完整还原）、
  bean/Download（188 行，字段与方法完整还原，`id = md5(url)`）、DownloadDao（38 行，SQL 是 dex 原文）。
  **MangaActivity 核实为空壳**：dex 里就是空壳（仅 `getBinding()` 返回 `null`、0 字段、无引用、无布局），启动它在 APK 里同样会空指针，没有编逻辑。
  关键发现：下载引擎是第三方库 JeffMony VideoDownloader（`com.github.JeffMony:VideoDownloader`，文档写 5.8.0），
  队列在库内部（`VideoDownloadManager` 单例），库类没有抄进仓库。仍缺：接入该依赖并核对 API（最大缺口）、
  恢复 `VideoActivity.c1` 8 参重载、核对 4 处库内部调用的公开 API 等价写法、`AppDatabase` 接线与版本/迁移决定、~~找到启动入口与 `Download` 写入入口（全 dex 无显式启动）~~**已查实（2026-12-11，见 §9.18）**。
  另：骨架 main manifest（APK 解码）里有对 IDM 下载管理器 4 个包的 `<queries>` 声明，与下载功能可能相关，已记入 CONFIG 文档 §4.2。

## 9.6 编译条件 — 仍不具备（未实际编译，只判断）

- **阻塞项：** ① 模块接线已定（§9.3：project 依赖，模块 minSdk 已降到 23；`:zlive` 未接线）；② 本机无 Android SDK、无 Gradle Wrapper、无 `local.properties`；③ mobile/res 与两个 flavor 的 `AndroidManifest.xml` 已恢复，main manifest 拆分已完成（§9.8；合并核对：与两个 flavor 均无重复声明，手机版独有组件不再泄漏进电视版；6 个缺失 strings 已补回，见 §9.8；第 7 个缺失 `none` 也已补回，见 §9.8）；④ `armeabi-v7a` 无 `.so`（仅 arm64-v8a 23 个）；⑤ Hisense 包名分支未处理；⑥ 仍不可编译的新缺口（JADX 补源码后，详见 §9.9）：~~JeffMony VideoDownloader 依赖未接入（DownloadActivity/DownloadAdapter 缺库类）~~已接入 5.8.0（§9.10）、~~4 个布局未恢复（3 个 Setting* + leanback History，`*Binding` 待生成）~~已恢复（§9.13，`*Binding` 待编译时生成；`selector_image` 与 29 个 id 定义已于 2026-12-09 补齐）、~~13 处对话框 TODO~~已补（§9.14）、~~leanback HistoryAdapter 不存在~~已新建（§9.15）、~~`AppDatabase` 未接 Download 实体~~已接线（§9.12，版本 35→36）；Manga 空壳已核实（dex 里就是空壳，不是缺源码）；⑦ 无签名配置（按要求未生成）。
- **非阻塞缺失：** `proguard-rules.pro`、`app/schemas/`、`app/libs/` 目录（上游也只有 `.gitignore`、无 `.aar`）、`app/build.gradle` 其余 5 处上游差异。`room.schemaLocation` 的 `annotationProcessorOptions` 已补（§9.8）。
- **建议顺序（CONFIG 文档 §5.4）：** 模块已落地 → 定接线 → 补 mobile/res、flavor manifest、proguard、schemas → 装 SDK/Wrapper → JADX 全量反编译补 ConfigEvent 与下载逻辑 → 先试 `mobileArm64_v8aDebug`。

## 9.7 第二阶段后仍缺什么

1. ~~§9.3 的模块接线（project 依赖 vs `.aar`，二选一）与 minSdk 24 vs 23 的决定。~~ ✅ 已完成（project 依赖，模块 minSdk 降到 23；`:zlive` 未接线，见 §9.3）。
2. ~~mobile/res（171 文件）与两个 flavor 的 AndroidManifest.xml、proguard-rules.pro、app/schemas/。~~ ✅ 已完成（§9.8；main manifest 拆分也已完成，见 §9.8 §5/该文档 §7）。
3. ~~JADX 全量反编译：ConfigEvent 类、DownloadActivity 10 个方法体、pyramid/youtube 的 dex 实证、§4.1 方法数差异的逐方法对齐；新增：DownloadService、SettingDanmu/Custom/Backup 三个 Activity、leanback 版 HistoryActivity 的源码。~~ ✅ 已完成（§9.9；详见 JADX-FULL-DECOMPILE.md）。剩余缺口：~~JeffMony 依赖接入、4 处库调用核对~~已完成（§9.10）、`VideoActivity.c1` 8 参重载、~~`AppDatabase` 接线~~已接线（§9.12）、~~13 处对话框 TODO~~已补（§9.14）、~~4 个布局恢复~~已恢复（§9.13）、~~leanback HistoryAdapter 新建~~已新建（§9.15）、~~SettingActivity/Fragment 的 onConfigEvent 待 `S()` 映射~~已补（§9.17）。
4. 编译验证与设备/模拟器冒烟测试（播放、直播、搜索、下载）。
5. pro 分支（5.2.1 还是 5.2.8）等 5.1.6 完成后再定。

## 9.8 mobile/res 与 flavor manifest — 完成（2026-12-08）

详见 [RESTORE-PHASE2-RES-MANIFEST.md](sandbox://workspace/oktv-5.1.6/RESTORE-PHASE2-RES-MANIFEST.md)。

- **mobile/res：上游 171 个文件全部复制，`diff -r` 逐字节一致；main/res 一个文件没动。**
  与 main/res（apktool 解码，1738 个文件）同路径 159 个，仅 4 张壁纸 webp 逐字节相同；155 个字节不同，
  归一化（`24.0dp`→`24dp`、十六进制大小写、`@+id`）后 18 个相同，其余 137 个仍有元素级差异，
  主因是系统性规律（APK 里普通控件 vs 上游 compat/material 控件：LinearLayoutCompat→LinearLayout 87 处、
  MaterialTextView→TextView 118 处、AppCompatImageView→ImageView 26 处），是 OKTV 改动还是 apktool 改写无法区分，
  已记录、不下结论；实测影响有限（flavor 资源优先于 main）。
  能指认的 OKTV 新增布局内容只在 3 个文件：`activity_video.xml`（手机+sw600dp）与 `activity_live.xml` 多了
  `IjkVideoView`，前者还多了 `com.okjack.ktvlrc.LrcView`。
  mobile 独有、APK 里不存在的 12 个文件已列出（R8 裁剪，含 `adapter_search*.xml`、`adapter_type.xml`，编译时核对引用）。
  mobile flavor 的 strings 只有 34 个 key、**不含 `app_name`**，与 apktool 版共享 key 的值差异为 0——
  没有产生需要用户定的字符串差异；`app_name` TV→OKTV 早已在骨架 main/res 里。
  上游 main/res（44 个文件）没有复制（会覆盖骨架 main/res 里的 OKTV 改动），长远重建方案见该文档 §1.5/§5。
- **flavor manifest：两个都已复制（上游原文）并按 APK 证据补了 OKTV 项；main manifest 已按 §5 方案拆分（见下）。**
  mobile：Activity 11、Service 3、Receiver 1、权限 2（CAMERA、WAKE_LOCK）、feature 1；
  leanback：Activity 16、Service 1、Receiver 1、权限 2（RECORD_AUDIO、RECEIVE_BOOT_COMPLETED）、feature 3。
  补的项：mobile 加 DownloadActivity、MangaActivity（有 Java 桩）、DownloadService（**无 Java 源码**，TODO 待 JADX）、
  DLNARendererService（来源存疑：上游电视版有、手机版无，APK 手机版有；已补，编译时核对是否重复）；
  leanback 加 HistoryActivity（源码只有手机版，TODO）、SettingDanmu/Custom/Backup（**无 Java 源码**，TODO 待 JADX；
  电视版 APK 把设置拆成 5 个 Activity，上游只有 2 个）；两个 flavor 的 HomeActivity 都补了 APK 里有的 `ftp` scheme。
  没补的：P2PService～P9PService、mitv MainActivity（两个 flavor 共有，见 main 拆分）、
  各库自带的组件（DefaultErrorActivity、CaocInitProvider、Room/ProfileInstaller、CaptureActivity、Autosize InitProvider）、
  权限（location、biometric/fingerprint、WAKE_LOCK、CHANGE_WIFI_MULTICAST_STATE 等来源不确定，等构建后看合并 manifest 再补）。
  另记录的属性差异：`configChanges` 里 `uiMode` 的有无、ActionReceiver 缺 `audio` action、leanback HomeActivity 缺 theme、
  Application 的 `enableOnBackInvokedCallback`/`pageSizeCompat` 与 APK 的差异——都只记录，未改上游原文。
- **main manifest 拆分 — 完成（2026-12-08，用户批准 §5 方案）。**
  旧的 apktool 合并手机版（165 行）已备份到 `app/src/main/AndroidManifest.xml.apktool.bak`
  （`docs/apk-manifest-5.1.6.xml` 早已有同一份备份，未覆盖）。
  新 main manifest 共 183 行：上游 main（106 行）逐字原文 + 共有 OKTV 项——
  自定义 signature 权限 `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` 的声明与使用（两个 APK 都有，上游/模块都没有）、
  IDM 的 4 个 `<queries>` 包（两个 APK 都有）、forcetech P4PService～P9PService（6 个，两个 APK 都有，
  上游与模块 manifest 里都没有，是真正的 OKTV 新增）。
  **纠正：** P2PService、P3PService、mitv MainActivity 并非 OKTV 在 app manifest 里加的——
  它们本来就声明在 forcetech 模块自己的 manifest 里（`forcetech/src/main/AndroidManifest.xml`，上游原文），
  `:forcetech` 已接线为 project 依赖，manifest merger 会自动带入，故新 main 里没有重复声明。
  未加进 main 的权限（来源不确定，等第一次 Gradle 构建后看合并 manifest 再补）：
  ACCESS_COARSE/FINE_LOCATION、CHANGE_WIFI_MULTICAST_STATE（多半是 cling/DLNA 库带入）、
  USE_BIOMETRIC/USE_FINGERPRINT（多半是 biometric 库带入）、WAKE_LOCK（电视版一侧；手机版已有 flavor 声明）——
  已在新 main manifest 的 TODO 注释里列出。
  合并核对（脚本解析三个 manifest）：main 与 mobile、main 与 leanback 均**无重复声明的组件**；
  手机版独有组件（Download/Manga/Folder/Scan/Capture/DLNACast/DownloadService）在 main 里是 0 个、
  在 leanback 里也是 0 个，不再泄漏（CaptureActivity 是 zxing 库自带组件，由依赖带入，不在任何 flavor manifest 里声明）；
  main 里没有 HomeActivity，手机版 HomeActivity 只有 LAUNCHER、电视版只有 LAUNCHER+LEANBACK_LAUNCHER，
  各 flavor 构建产物里恰好一个 HomeActivity 声明，无叠加冲突。
  `app/build.gradle` 已补上游的 `javaCompileOptions/annotationProcessorOptions`
 （`room.schemaLocation` + `eventBusIndex`，与上游逐字一致；EventIndex 由 EventBus 注解处理器生成，Startup.java 引用它）。
- **main/res 关系已理清（该文档 §7，只列清单、未动文件）。**
  上游 main/res 44 个文件在骨架 main/res 里全都有对应路径：7 个逐字节相同、37 个不同。
  37 个不同里：values/strings.xml 等 values 文件是骨架合并了各库资源后的超集（上游 130→骨架 524 个 key），
  真正的 OKTV 文案改动只有约 6 个 key（`app_name` TV→OKTV、`error_empty`、`detail_content` 丢了 `%s` 占位符等，
  另 `dialog_config_hint` 配置→接口、`setting_on/off` 开/关→开启/关闭等小改动）；
  布局/矢量图/shape/anim/color 文件是内容等价、仅 apktool 重序列化（属性顺序、`24dp`→`24.0dp`、十六进制大小写、
  compat 控件→普通控件，与 §1.2 同一规律）；`xml/file_paths.xml` 只差一个换行符。
  **纠正 §1.5：** `ic_logo.png`、`ic_launcher.png`（5 个密度）、`ic_notification.png` 并非 OKTV 换图——
  PIL 像素哈希证实与上游逐像素相同，只是 AAPT 重新编码导致文件字节不同。
  **编译前必须补：** 上游 strings 里有 8 个 key 在骨架 main/res 里完全没有，其中 6 个有引用——
  Java 引用的 `error_config_parse`、`play_now`、`player_buffer`（3 个），
  flavor 布局引用的 `player_tunnel`、`player_danmaku_load`、`player_adblock`（3 个），
  否则 aapt 会报资源缺失；另 2 个（`player_libass`、`setting_proxy`）全树无引用。
  上游 `Vod.List` 样式在骨架里也没有，但全树无引用，是死样式，可忽略。
  **6 个缺失 strings 已补回（2026-12-08，详见该文档 §7.6）：** 值逐字取自上游三个 locale 的 strings.xml 原文，
  插在 `values/strings.xml`（524→530 条）、`values-zh-rCN/strings.xml` 与 `values-zh-rTW/strings.xml`（420→426 条）
  里上游前驱之后的位置，各插入点前有来源注释；三个文件 XML 均 well-formed，已有条目一个字没动。
  注意 `play_now` 上游原文含 `<xliff:g name="name">%s</xliff:g>`，为此三个文件的 `<resources>` 标签补了上游同款
  `xmlns:xliff` 声明（仅根标签属性）。**全树复核新发现第 7 个缺失 `none`**（`FileUtil.java:137` 引用，
  上游值 `None` / `无` / `無`）——用户已定一并补回：已插在 `all` 之后，`values` 530→531 条，`values-zh-rCN` / `values-zh-rTW` 426→427 条，XML well-formed，已有条目未动。
  另 `CronetProviderClassName`（`tools:keep` 引用）由 Cronet 库 AAR 提供，上游源码里也没有定义，是假阳性，不用补。
  建议（待用户定）：其余 37 个不同文件保持骨架现状不动；长远重建 main/res（删 apktool 转储的库资源、只留上游 44 个 + 依赖自带）
  是一次大改动，另行决定。
- **其他文件一并处理：** `app/proguard-rules.pro`（上游原文，文件头加来源注释；release 仍是 minify off，规则待重开 R8 时生效）、
  `app/schemas/com.fongmi.android.tv.db.AppDatabase/35.json`（与 `AppDatabase.VERSION = 35` 一致；
  `room.schemaLocation` 已补，见上）、
  `app/libs/.gitignore`（上游原文 `*.aar`，空目录新建；上游 `app/libs/` 本来就是空的）。
  上游 mobile/leanback 下除 java/res/manifest 外没有其他文件，无遗漏。

## 9.9 JADX 全量反编译补源码 — 完成（2026-12-08）

详见 [JADX-FULL-DECOMPILE.md](sandbox://workspace/oktv-5.1.6/JADX-FULL-DECOMPILE.md)。
分报告：`~/workspace/rea-apk/jadx/report-download.md`、`report-leanback-configevent.md`、`report-evidence.md`。

- **反编译**：JADX CLI 1.5.6（新装 `~/workspace/tools/jadx-cli/`；原有 jadx jar 只是 MCP server，不能出文件树）。
  手机版 `~/workspace/rea-apk/jadx/mobile/sources/` 8635 个 .java（APK 8636 类），电视版 `leanback/sources/` 8681 个（8682 类），
  两边 exit 3 = 完成但各有 44 个错误（唯一 ERROR 行是 JNA 的 `libjnidispatch.jnilib`，非 Java 类）。
- **补了 9 个新建文件 + 4 个修改**：DownloadService（152 行，完整还原）、DownloadActivity（292 行，10/10 方法体；
  纠正桩的两处映射错误：`N()`=initEvent、`q()`=onBackPressed）、DownloadAdapter（237 行）、bean/Download（188 行）、DownloadDao（38 行）、
  leanback SettingDanmu（168 行）/SettingCustom（323 行）/SettingBackup（126 行）/HistoryActivity（161 行）、
  ConfigEvent（96 行，字段 1 个、方法 6 个、Type 枚举 5 值 COMMON/VOD/LIVE/WALL/BOOT）；两版 BaseActivity 各 +1 个 `onConfigEvent`，
  两版 HomeActivity 的桩已填入 dex 方法体。MangaActivity 核实为空壳（dex 里就是空壳，仅 `getBinding()` 返回 `null`，启动它在 APK 里同样会空指针，没有编逻辑）。
- **关键发现**：下载引擎是第三方库 JeffMony VideoDownloader（文档写 5.8.0），队列在库内部，库类没有抄进仓库。
  ConfigEvent 不是已存在类的改名/别名，是 APK 独有的新事件类；类名本身仍是按方法名推测的去混淆名。
- **pyramid / youtube 实证**：pyramid 在 5.1.6 APK 里不存在（两棵反编译树全树 0 命中，可信度高）；
  youtube 没有独立模块，能力由应用内 extractor + NewPipeExtractor 提供（R8 合并类 `J3/c` / `G3/c` case 3 与上游 `Youtube.java` 逐段一致），无需另建模块；两个占位 README 已按实证更新。
- **方法数差异核对**：Video/Live/Home 六类逐类核对，差额主因是 R8 改名+内联+外联，功能在；已确认的分支真实差异 5 项：
  手机版 `VideoActivity.start()` 多 `download` 布尔 extra、手机版 HomeActivity 删 `onRefreshEvent`、
  电视版 HomeActivity 删 `onCreate` 里的 `SplashScreen.installSplashScreen`、`onConfigEvent` 为 OKTV 自有方法、
  BaseActivity 被 R8 合并进 `P3/b` / `M3/b`。无法判定的清单见该文档 §5（私有方法 1:1 映射等 8 项）。
- **仍缺（JADX 补源码后的新缺口）**：~~JeffMony 依赖未接入（最大缺口）~~已接入，见 §9.10；
  ~~`VideoActivity.c1` 8 参重载未恢复~~已恢复，见 §9.11（消费侧 `setDetail(Vod)` 里 download=true 清空 name/pic 已补）、~~4 处库内部调用只记注释~~已按 5.8.0 公开 API 写出（除 `onBindViewHolder` 末尾的队列成员判断）、
  ~~`AppDatabase` 未接 Download 实体（版本/迁移未定）~~已接线，见 §9.12（版本 35→36，MIGRATION_35_36）、~~启动入口未知~~**已查实（2026-12-11，见 §9.18）**、~~13 处对话框 TODO~~已补，见 §9.14、~~4 个布局未恢复~~已恢复，见 §9.13、~~leanback HistoryAdapter 不存在~~已新建，见 §9.15、
  ~~leanback SettingActivity 与手机版 SettingFragment 的 onConfigEvent 待 `S()` 映射清楚后补。~~ **已补（2026-12-11，见 §9.17）**。

## 9.10 JeffMony VideoDownloader 依赖接入 — 完成（2026-12-08）

详见 [JADX-FULL-DECOMPILE.md §7](sandbox://workspace/oktv-5.1.6/JADX-FULL-DECOMPILE.md)。

- **选定版本：5.8.0**，JitPack `com.github.JeffMony:VideoDownloader:5.8.0`。证据：dex 与 5.6–5.8 公开 API 一致
  （`isPendingTask()` 覆盖 PENDING||PREPARE 证明 ≥ 5.6.0；5.6.0 与 5.7.0 库源码逐字节相同；5.7.0→5.8.0 只改内部逻辑，
  公开 API 相同；6.x 重构目录结构，与 dex 不符）；5.8.0 是 5.x 最后一个 tag 且是 README 文档版本。
  **限定**：dex 的库不是原版 AAR，而是改过/内联过的版本（字段公开、无 getter、3 参构造器、dispatch 直接调应用类 `S()`），
  不能拿这些形态反推版本号；恢复一律按 5.8.0 公开 API 写。
- **接线**：`gradle/libs.versions.toml` 加 `videodownloader = "5.8.0"`；`app/build.gradle` 加
  `mobileImplementation libs.videodownloader`（不是 `implementation`：Download 只在手机版，leanback dex 里根本没有该库）。
- **API 核对**：包名已修正（`VideoTaskItem`/`VideoTaskState` 在 `model`，`DownloadListener`/`IDownloadInfosCallback` 在 `listener`）；
  3 参构造器改为 4 参 `(url, "", vodName, "default")`（coverUrl=""、title=vodName、groupName="default" 下载分组名）；
  `getLocalFile()` 改成 `getFilePath()`；其余 getter 与 8 个监听方法、状态常量逐项一致。
- **4 处库内部调用已按公开 API 写出**：UI 监听表 + 消息 100 → `fetchDownloadItems(this)`/`removeDownloadInfosCallback(this)` +
  `IDownloadInfosCallback.onDownloadInfos()`；“删除全部”→ `deleteAllVideoFiles()`；开始/暂停/删文件 →
  `startDownload(item, headers)` / `pauseDownloadTask(item)` / `deleteVideoTask(item, true)`。
  两处差别如实记录：2 参 `startDownload` 跳过入队 + PENDING + 消息 1 的前奏（无 `onDownloadPending` 回调）；
  PENDING/PREPARE 暂停时 5.8.0 不置状态，故应用层先置 PAUSE 并刷新本行。
- **初始化**：新建手机版独有的 `DownloadInitializer`（androidx.startup），还原 dex 手机版 Startup 里的建目录 + 配缓存根目录 +
  建库 + 起 `Video_download_state_thread` 线程 + 设空默认监听；注册在 `app/src/mobile/AndroidManifest.xml`
  （`tools:node="merge"`）。不能写进 `app/src/main` 的 `Startup.java`（leanback 没有该库）。
- **静态核对**：全部 JeffMony 符号已逐项核对 5.8.0 源码，均存在；DownloadActivity 已能通过静态核对；
  DownloadAdapter 的 `VideoActivity.c1` 一处已解决（见 §9.11）；`onBindViewHolder` 末尾的队列成员判断仍未写出
  （队列实例无公开 getter）。未实际编译（无 Android SDK）。

## 9.11 VideoActivity.c1 8 参重载恢复 — 完成（2026-12-08）

详见 [JADX-FULL-DECOMPILE.md §8](sandbox://workspace/oktv-5.1.6/JADX-FULL-DECOMPILE.md)。

- **dex c1 的 8 个参数**（手机版 `VideoActivity.java:311-323`）：`activity, key, id, name, pic, mark, collect, download`。
  前 7 个与上游 7 参 `start()` 一一对应；第 8 参 `download` 布尔是 OKTV 新增，方法体与上游 7 参的唯一差异就是多一行
  `putExtra("download", z9)`（`Name.MARK` = `"id"`，与上游字面量 `"id"` 一致）。`b1` 内部委托与项目 3–6 参 `start()` 的链式委托对应，缺省均为 collect=false、download=false。
- **全部调用点**（两 flavor 反编译树）：手机版 `b1` 内部 `(false, false)`；`C0571n.java:113`（DownloadAdapter 原型）
  `("push_agent", 本地文件路径, vodName, vodPic, null, false, true)`；`S3/C0278e.java:103` 收藏入口 `(…, true, false)`；
  电视版 `b1` 内部、电视 `HomeActivity:360`、电视 `P3/a.java:131`——电视版第 8 参是 `cast` 不是 `download`。
- **改动**：手机版 `VideoActivity.java` 新增 `start(..., boolean collect, boolean download)` 8 参重载（第 216 行，方法体按 dex c1 还原，
  混淆名 `c1` 未留进项目代码；上游已有的 7 个重载未改，文件头已注明这一处 OKTV 增补）；`DownloadAdapter.java` SUCCESS 分支改调新重载，
  文件头 TODO 3 与可信度段标记已解决。静态核对：全项目对 `VideoActivity.c1` 的代码引用为 0，两个改动文件括号平衡，
  DownloadAdapter 除 TODO 2（队列成员判断）外再无不可编译的引用。未实际编译（无 Android SDK）。
- **电视版不需要加**：上游电视版早已有 `start(..., collect, cast)` 8 参重载，与 dex c1 逐项一致；
  电视 `HomeActivity:360` 对应项目 `VideoActivity.cast(history)`，`P3/a.java:131` 对应 `VideoActivity.collect(...)`。leanback 未改。
- **消费侧已补（2026-12-08）**：dex `O3/t.java:79,82` 在 Vod 详情回调里 download=true 时先把
  `vod.setName("")` / `vod.setPic("")`，再用 intent extra 回填；项目手机版 `VideoActivity.setDetail(Vod)` 开头（现第 511 行起）
  已按 dex 顺序补上这两行（两个独立 `if`、先 name 后 pic），新增 `isDownload()` helper（与 `isFromCollect()` 同款写法），
  然后才是原有的 `item.checkPic(getPic()); item.checkName(getName());`。download=true 不再是 no-op。
  电视版不需要加：leanback dex 全树 `"download"` 只出现在 chaquo `Spider.java`（无关），电视版 `VideoActivity` 与详情回调里均无 download 消费；leanback 未改。

## 9.12 AppDatabase 接 Download 实体 — 完成（2026-12-09）

详见 [JADX-FULL-DECOMPILE.md §9](sandbox://workspace/oktv-5.1.6/JADX-FULL-DECOMPILE.md)。

- **Download 表（表名与列）**：表名 `Download`（`@Entity` 无表名参数，默认类名）。列按 `bean/Download.java` 字段声明顺序（与 dex 两 flavor 的 `bean/Download.java` 字段顺序一致）：
  `createTime` INTEGER NOT NULL（long）、`header` TEXT（String，可空）、`id` TEXT NOT NULL（String，`@NonNull @PrimaryKey`）、
  `url` TEXT、`vodName` TEXT、`vodPic` TEXT。无索引（dex 无 Download 索引证据；`findAll` 按 `createTime` 排序、`deleteById` 按主键 `id`，均不需要索引）。
- **dex 证据**：手机版 `AppDatabase_Impl.java`（247 行）表清单第 8 位是 `Download`（`Keep/Site/Live/Track/Config/Device/History/Download`），
  8 个 DAO getter（混淆名 `o()`–`v()`）之一 `q()` 返回 `p173y3.k`（DownloadDao 实现类，import `bean.Download`）；电视版 Impl 表清单相同。
  DAO 的 3 条 SQL 已在 dex 原文核对：`SELECT * FROM Download ORDER BY createTime DESC`（`O5/C0149q.java:153`）、
  `DELETE FROM Download`（`O5/C0149q.java:178`）、`DELETE FROM Download WHERE id = ?`（`M5/j.java:55`）。
  **dex 里没有 CREATE TABLE 原文**：Impl 的 `createAllTables`/`execSQL` 在 JADX 输出里全部缺失（db/ 与 p173y3/ 全树无 `execSQL`），
  迁移 SQL 是按 bean 字段 + Room 规则推导的，不是 dex 照抄（见下）。
- **版本号决策：35→36**。APK 自己的数据库版本号 dex 看不出（反编译的 `AppDatabase.java` 里无 VERSION 字面量、无 migration 列表，
  只有 Room 库内部代码）；上游 `35.json`（version 35，7 张表，identityHash `8191bb22…`）没有 Download 表。
  本分支是重建开源分支、不是原 APK 的升级包——老用户从原 APK 升级时若沿用 35，Room 会因实体多一张表而报 schema 不一致；
  升到 36 并给迁移，新老安装都自洽，故 VERSION 35→36。`fallbackToDestructiveMigration(true)` 已有，未动（它是兜底，不是迁移本身）。
- **迁移 MIGRATION_35_36**（`Migrations.java` 新增，按既有 `new Migration(35, 36)` 风格）：
  `CREATE TABLE IF NOT EXISTS \`Download\` (\`createTime\` INTEGER NOT NULL, \`header\` TEXT, \`id\` TEXT NOT NULL, \`url\` TEXT, \`vodName\` TEXT, \`vodPic\` TEXT, PRIMARY KEY(\`id\`))`。
  列顺序与类型按 Room 生成规则：列顺序 = 实体字段声明顺序（已用 35.json 验证：History 的 createSql 列顺序与 `History.java` 字段顺序一致），
  long→INTEGER NOT NULL、可空 String→TEXT、`@NonNull @PrimaryKey` 的 id→TEXT NOT NULL 且 `PRIMARY KEY(\`id\`)` 置尾（与 History 的 `PRIMARY KEY(\`key\`)` 同款）；
  `IF NOT EXISTS` 用的是 Room 生成 createSql 的标准写法（既有迁移用的是不带 `IF NOT EXISTS` 的 `CREATE TABLE Track`，此处等价，因 35 版不可能已有 Download 表）。
  已在 `AppDatabase.create()` 里注册 `.addMigrations(Migrations.MIGRATION_35_36)`。
- **接线改动**：`AppDatabase.java`（125→139 行）：entities 末尾加 `Download.class`，VERSION 35→36，新增 `public abstract DownloadDao getDownloadDao()`（方法名按仓库 `getXxxDao()` 惯例），
  import `bean.Download` 与 `dao.DownloadDao`；`Migrations.java`（61→85 行）：新增 MIGRATION_35_36；两个文件头已注明 OKTV 增补。
  `bean/Download.java` 与 `DownloadDao.java` 文件头的“接线未做”TODO 已标记解决。
- **调用点已对上**：全项目 `getDownloadDao()` 的 6 处代码调用全在 `bean/Download.java`（`findAll`/`deleteAll`/`deleteById`/`insertOrUpdate`，后者来自 `BaseDao`），
  DownloadActivity 用 `Download.get()`/`Download.clear()`、DownloadAdapter 用 `Download.delete(deleted)` 间接调用；DAO 方法名与调用点一一对应。
  注意 `utils/Download.java` 是上游的下载工具类，与 `bean/Download.java` 无关，未混淆。
- **Backup 未纳入 Download（待定）**：`bean/Backup.java` 的 create()/restore() 只含 site/live/keep/config/history 5 张表，
  Track 与 Device 同样不在备份里；上游与 dex 均无 Download 进备份的证据，故本次不加，只记待定——以后若确认原 APK 备份含下载记录再补。
- **36.json 待生成**：`app/schemas/` 仍只有 `35.json`；Room 的 `room.schemaLocation` 已在 `app/build.gradle` 开启，
  36.json 只能由 Room 在首次编译时生成，**没有手写假的 36.json**；首次编译后须核对生成的 36.json 里 Download 的 createSql 与 MIGRATION_35_36 是否一致（identityHash 也会变）。
- **静态核对**（未实际编译，无 Android SDK）：4 个改动文件括号均为 0 差；`getDownloadDao` 定义 1 处、调用 6 处均对上；全项目无残留 `VERSION = 35`；
  entities 与 getDownloadDao 的引用一致。
- **补记（2026-12-10，dex 核实）**：APK 数据库版本其实是 v32，不是上游的 35——dex `x3/b.java:33` 为 `super(32, "36fbea57…", …)`，迁移只有 29→30（Config 加 logo）、30→31（建 Download 表）、31→32（Live 加 keep）三个（`x3/d.java`）。已落地的方案 A（上游 v35 底座 + Download 升 v36）不变；v32 与 Track/History 的 dex 形态差异记为已知分歧，若日后评估方案 B（改回 APK 的 v32 数据库）再展开。另订正：dex 里确有 CREATE TABLE 原文（`x3/b.java` 的 `b()` 方法），此前“dex 里没有 CREATE TABLE 原文”仅指 `AppDatabase_Impl.java`；dex 的 Download 建表列顺序为 id 在先，已落地的 MIGRATION_35_36 按 bean 字段顺序为 createTime 在先，属写法差异，无功能影响。

## 9.13 4 个 leanback 布局恢复 — 完成（2026-12-09）

详见 [JADX-FULL-DECOMPILE.md §10](sandbox://workspace/oktv-5.1.6/JADX-FULL-DECOMPILE.md)。

- **来源**：4 个布局（`activity_history.xml`、`activity_setting_danmu.xml`、`activity_setting_custom.xml`、`activity_setting_backup.xml`）
  均取自 leanback-arm64_v8a APK（SHA256 `72f3c129…`）的 apktool 3.0.3 解码树，逐字复制进 `app/src/leanback/res/layout/`，
  只在 XML 声明后加了来源注释（“来自 leanback 5.1.6 APK apktool 解码，非上游源码”）。上游 tarball（锚点 0848ae16）的 leanback res
  只有 `activity_setting.xml`、`activity_setting_player.xml`、`dialog_history.xml`，没有这 4 个——上游电视版只有 2 个 Setting Activity，
  这 4 个是 OKTV 分支电视版独有（电视版把设置拆成 5 个 Activity），故只能从 APK 解码恢复，不能从上游取。
- **三棵解码树一致性**：danmu/custom/backup 三棵树（arm64/armeabi/Hisense）md5 完全一致；`activity_history.xml` 在 arm64 与 armeabi
  完全一致，Hisense 版仅有 2 行差异——自定义 view 类名前缀由 `com.fongmi…ProgressLayout` 改为 `com.hisen…ProgressLayout`
  （包名改名所致，与 Hisense 版“只改包名”的结论一致），故以 arm64 为准。`layout-land` / `layout-sw600dp` / `layout-v26` / `layout-watch`
  四个限定符目录里均无这 4 个文件的变体，只有默认 `layout/` 版。
- **手机版对照（未复制）**：手机版 `activity_history.xml` 与电视版不同（手机版是 `LinearLayoutCompat` + `MaterialToolbar` + `@menu/menu_history`，
  电视版是 `LinearLayout` + 自绘 toolbar + 删除按钮）；手机版设置是 `fragment_setting_custom.xml`（CoordinatorLayout + AppBarLayout），
  与电视版 `activity_setting_custom.xml`（NestedScrollView + 双列行）结构不同——两边不能互抄。
- **id 对照（程序化核对，逐项对上）**：Danmu 12/12、Custom 35/35（19 行 + 16 个 *Text）、Backup 4/4、History Java 用 3 个、布局有 4 个
  （多出的 `toolbar` 是 Java 未用的标题栏容器，无害），Java 引用的 id **0 缺失**。Custom 的 19 行与 16 个 *Text 清单见 JADX 文档 §10.2；
  display 与 homeButtons 两行在 Java 与布局里都没有对应的 *Text，一致。
- **引用的外部资源**：`@string/` 30 个全部存在，`@color/white` 存在；`@drawable/` 3 个里 `ic_action_delete`（main/res）与
  `selector_item`（leanback/res）存在，~~`selector_image` 缺失~~**已补**（2026-12-09）：从 leanback apktool 解码树
  `res/drawable/selector_image.xml` 逐字复制进 `app/src/leanback/res/drawable/selector_image.xml`（20 行，正文逐字节一致，
  只加来源注释；三棵解码树 md5 完全一致），它引用的 `@color/white`、`@color/black_20`、`@color/transparent` 均在
  `main/res/values/colors.xml` 里存在。自定义 view `com.fongmi.android.tv.ui.custom.ProgressLayout` 在项目 main/java 里存在。
  无 `@style/`、无 `@layout/` include。
- **29 个 id 已补**（2026-12-09，清单以脚本重核为准）：apktool 解码布局用 `@id/xxx` 引用 id，id 本身由 `res/values/ids.xml` 定义。
  项目 `main/res/values/ids.xml`（899 个，来自手机版 APK 解码）只覆盖一部分；其余 29 个在项目全树（main/leanback/mobile res）里
  没有任何 `@+id/` 定义，也不在 `main/res/values/ids.xml` 里，aapt 链接时会报 `resource id/xxx not found`。
  本次从 4 个已恢复布局抽全部 `@id/` 引用、与项目全树逐项比对，确认缺失清单确实是这 29 个、不多不少，与上一步报告一致、无出入。
  补法：新建 `app/src/leanback/res/values/ids.xml`（47 行，leanback flavor 专属，不污染 main），只含这 29 个
  `<id name="..." />`，按 leanback apktool `ids.xml` 原顺序排列；未采用“改布局 `@id/` 为 `@+id/`”方案（不改动已逐字节核对过的布局正文）。
  与 main ids.xml **0 重名**，无合并覆盖问题；其余 227 个 leanback apktool ids.xml 有、main 无的无关 id 未抄进来。
  分组清单见 JADX 文档 §10.4（danmu 10 个、custom 19 个、backup/history 0 个）。全项目 res 再搜一遍，未定义的 `@id/` 引用为 **0**。
- **静态核对**（未实际编译，无 Android SDK）：4 个文件 XML well-formed（Python `xml.etree` 解析通过），正文与 apktool 解码原文
  逐字节一致（diff 核对过，只差来源注释）；id 对照表由脚本程序化生成，Java 引用的 id 0 缺失。

## 9.14 13 处对话框 TODO 补齐 — 完成（2026-12-10）

详见 [JADX-FULL-DECOMPILE.md §11](sandbox://workspace/oktv-5.1.6/JADX-FULL-DECOMPILE.md)。

- **范围**：leanback 3 个 Setting Activity 里的 13 处 `throw new UnsupportedOperationException("TODO: restore ...")`
  全部填实，残留 0。Danmu 3 个滑块框、Custom 7 个（缓存目录、恢复出厂确认动作、播放显示项、播放/长按速度滑块、
  首页菜单键、首页按钮、语言）、Backup 2 个（恢复列表、执行备份）。
- **做法**：不抄 dex 的 R8 合并工厂类（`o` / `P5.c` / `D0.M`）。复用项目现有模式与入口——`SpeedDialog` /
  `DohDialog` 的框模式、`RestoreDialog`（上游原文 + OKTV `width(float)` 参数，备份恢复框用 0.6f）、
  `AppDatabase.backup(Callback)`（核查确认即 dex 的 `S3.r.a(new S3.d(new L3.d(4), 3))`，`App.execute()` 后台执行，
  写 `tv-YYYY-MM-DD.bk.gz`）、`RestoreAdapter` / `AppDatabase.restore`（与 dex `p140u3/a.java` 逐项相同）；
  新建通用 `SliderDialog`（5 个滑块框共用）与 `SelectDialog`（语言/菜单键/缓存目录共用），
  新建专用 `DisplayDialog` + `DisplayAdapter`（dex `P5.c(10)` + `C0578l`）、`HomeButtonsDialog` +
  `HomeButtonsAdapter` + `bean/Button`（dex leanback-only，`Button.sortedAll()` / `getButtonsMap()` /
  `save()` / `saveSorted()`，`home_history_short` 串已补三语）；`App` 新增 `localeForLanguage()` /
  `applyLanguage()` / `restart()`（dex `S3.t.f`），`App.onCreate` 应用已选语言。
  框体参数（布局名、select 数组、初值、回调、框宽、列数）均按 dex，未编造。
- **资源**：恢复 14 个布局 + 2 个 drawable（`ic_action_up/down`）进 leanback res（apktool 解码原文逐字节一致，
  只加来源注释）；leanback `ids.xml` +2 个（`check`、`select`，31 个）；`home_history_short` 补进 leanback
  strings.xml 三语文件（History / 历史 / 歷史）。
- **本次订正**：dex 滑块框按键监听 O3.e 是 **ENTER**（media3 `b.L`：keyCode 23/66/62/160），不是早期报告写的 BACK，
  3 个 Activity 文件头与 SliderDialog 头注已订正；Lingver 未引入项目（dex 看不出版本），语言应用改用
  AppCompatDelegate；恢复出厂确认动作已定位为后台线程 `Runtime.exec("pm clear " + 包名)`（dex `C3.c(9)` →
  `t7.a.r`），项目此前无任何 Runtime.exec 调用。
- **静态核对**（未实际编译）：13 个改动/新建 Java 文件括号平衡；14 布局 + 2 drawable + 35 字符串 + 3 数组 + 7 id
  引用全部存在，新方法调用点与定义签名逐项核对一致；20 个新增/改动 XML well-formed；16 个恢复资源正文逐字节一致。
  `DialogDisplayBinding` / `DialogButtonsBinding` / `AdapterDisplayBinding` / `AdapterButtonsBinding` 待编译时生成。
- **仍缺（与本次相关）**：~~`@color/text` 既有缺口~~**已纠正（2026-12-12）**：`@color/text` 一直有定义，
  就在 `app/src/main/res/color/text.xml`（selector：activated/selected/checked 时 `@color/yellow_500`，
  默认 `@color/white`），与上游锚点同名文件、APK 解码树 `res/color/text.xml` 三方一致。此前只查了
  `values/colors.xml`，漏了 `res/color/` 选择器目录，误判为未定义——这一项不是编译阻塞。dex 工厂的空标记接口断言（`p171z3.e/f/g/l/j/r/b`）
  原名不可恢复，新建 Dialog 不做强转，未补。两处与 dex 的微小差异已记在 JADX §11.7
  （缓存目录框的非空检查；`getExternalCacheDirs()` null 项跳过防护）。
- 其余仍缺见 §9.6 / JADX §6：~~onConfigEvent 的 `S()` 映射~~已补（§9.17）、~~Download 启动/写入入口~~**已查实（2026-12-11，见 §9.18）**。

## 9.15 leanback HistoryAdapter 新建 — 完成（2026-12-10）

**选了方案（a），未选（b）。** 方案（a）：按 dex 合并 Adapter 的行为写——构造取 `HistoryActivity`，点击/删除处理在 Adapter 内部，构造里按屏幕宽/列数自算 item 宽高，不实现 `OnClickListener`。方案（b）（按 KeepAdapter 的 `OnClickListener` 模式并给 HistoryActivity 补三个回调方法）未选：dex 的 HistoryActivity 类声明无 `implements`，且点按/删除均在 Adapter 内部（`Q3.a` case 19）；（b）要补三个 dex 里不存在的方法，与 dex 类声明矛盾。已恢复的 HistoryActivity 本就按（a）调用，因此（a）不需要改它的既有调用点。

**dex 证据（合并 Adapter `q`，只取 flag 0 即 History 分支）：** 构造 `q(HistoryActivity)` 自算宽高（与 KeepAdapter `setLayoutSize()` 同式）；点按非删除模式 → `VideoActivity.start(siteKey, vodId, vodName, vodPic, null)`（6 参）；删除模式 → 先让 toolbar 删除按钮失焦，再 `item.delete()` 后移除，回调空列表则退出删除模式、100ms 后恢复获焦；长按 → 只进删除模式（手机版是取反切换）；删除确认（`P3.d` case 1）→ `History.delete(VodConfig.getCid())` + 清空列表；ViewHolder 获焦缩放动画与 KeepAdapter 同款。列表机制用项目 `BaseDiffAdapter`（同样基于 `AsyncListDiffer`），与 dex 的 differ 自持方式同构。

**与手机版原文的差异（均按 dex）：** remark 可见性仅删除模式 GONE（手机版还有 vodName 等于 vodRemarks 时 GONE）；无 `animate` 字段，progress 用单参 `setProgress`；长按只进不退；点按启动用 6 参（mark 传 null，行为与手机版 5 参等价）。

**改了哪些文件：**
- 新建 `app/src/leanback/java/.../ui/adapter/HistoryAdapter.java`（201 行，见 JADX §12.5）。
- 改 `app/src/leanback/res/layout/adapter_vod.xml`：只按 APK 增补 progress 视图 1 个（上游 leanback 版无 progress，APK 电视版有；dex 的 `AdapterVodBinding` 要求 progress 存在；其余部分仍是上游原文，`year` 保留；属性与 APK 解码原文逐项一致，仅 `@id/` 按本文件惯例写成 `@+id/`）。
- 改 `app/src/leanback/java/.../ui/activity/HistoryActivity.java`（161→171 行）：仅新增包内方法 `setDeleteFocusable(boolean)` 一个（供 Adapter 删除分支的失焦/恢复获焦用）；既有调用点未改；文件头“仍缺”第 1、2 项划掉改已完成。

**静态核对通过（未实际编译，无 Android SDK）：** 新文件与改动文件括号均为 0 差；`adapter_vod.xml` well-formed；新 Adapter 的全部 import 在项目里存在；HistoryActivity 对 Adapter 的 6 处调用与新签名逐项对上；leanback 全树 grep `HistoryAdapter` 已无“不存在”缺口。**无法判定的 3 点**（已写入新文件头）：`RunnableC0558j` 构造的 boolean 参数含义；dex `S3.k.d(image, name, pic, true)` 与上游 `ImgUtil.load` 的参数顺序不一致（疑为 JADX 产物，按项目 3 参写法调用）；dex `App.a()` 的含义（获焦监听按上游 KeepAdapter 无条件设置）。详见 JADX-FULL-DECOMPILE.md §12。

## 9.16 海信 flavor（brand 维度）与 GitHub Actions 打包 — 完成（2026-12-10）

**分支结构决策（2026-12-10，用户定）：** 一个 `standard` 分支打全部 5 个包，不按架构分分支。分支管代码线（standard 5.1.6 稳定线 vs 以后的 pro 5.2.1/5.2.8 线），flavor 管同一份代码的不同打包形态。5 个包代码几乎同一份（手机 64/32 同码、电视 64/32 同码、海信只改包名），按架构分分支会要同步 5 次。

**flavorDimensions：** `["mode", "abi", "brand"]`（brand 追加在最后）。新增 `fongmi`（dimension "brand"，不改 applicationId）与 `hisense`（dimension "brand"，`applicationId "com.hisen.android.tv"`）。`namespace` 保持 `com.fongmi.android.tv` 不变（代码/R 类的包名，applicationId 可以不同）。variant 名 = flavor 名按维度顺序拼接（首个小写、其余首字母大写）+ 构建类型，5 个有效 Debug variant：
- `mobileArm64_v8aFongmiDebug`、`mobileArmeabi_v7aFongmiDebug`
- `leanbackArm64_v8aFongmiDebug`、`leanbackArmeabi_v7aFongmiDebug`
- `leanbackArmeabi_v7aHisenseDebug`（各有 Release 版）
- 旧的 4 个 variant 名因此各多了一个 `Fongmi` 后缀（如 `leanbackArm64_v8aDebug` → `leanbackArm64_v8aFongmiDebug`），这是加维度后的必然结果，CI 矩阵按新名写。

**variantFilter（禁用无效组合）：** 未用旧的 `variantFilter {}`——它在 AGP 8.x 已废弃、AGP 9.0 移除；改用 `androidComponents.beforeVariants(selector()...)`（AGP 7.x 起可用）。两个 selector：hisense+mobile（任何 abi）与 hisense+arm64_v8a（任何 mode）均 `enable = false`，剩下唯一有效的 hisense variant 就是 `leanbackArmeabi_v7aHisense{Debug,Release}`。

**海信版与原 APK 的差异（诚实记录）：** 原海信 APK 的包重命名覆盖了 DEX 类路径（APK-VARIANTS-5.1.6.md：`hisen` 在 classes.dex 出现 282 次、classes3.dex 13 次，全部为 `Lcom/hisen/android/tv/...`、`Lcom/hisen/quickjs/...` 类路径；dex 里 0 处 `com/fongmi/android/tv`——本次用 `strings` 在三份 dex 上逐项复核过，文件 SHA256 `0d184564…` 与之前分析的是同一份）。Gradle flavor 改不了代码包名（`namespace` 按模块定），所以本分支的海信 flavor 只改 applicationId：APK 以 `com.hisen.android.tv` 安装、与 fongmi 版共存，内部类名仍是 `com.fongmi.android.tv.*`。对用户不可见，Android 认的是 applicationId，不是类包名；不要为此复制整个 app 模块。

**applicationId 占位符改动清单（全项目 grep 核对）：**
- 改了：`app/src/main/AndroidManifest.xml` 自定义权限两处（声明 + uses-permission）由硬编码 `com.fongmi.android.tv.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` 改为 `${applicationId}.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`——原海信 APK 声明的正是 `com.hisen.android.tv.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`。其余标识早已是占位符，无需改：provider authorities（`${applicationId}.provider` / `.androidx-startup`）、播放控制 action（`${applicationId}.stop/prev/next/play/pause/audio`）、电视投屏 action（`${applicationId}.cast`）。
- 核对后未改（真实类名，namespace 不变就必须不动）：`com.fongmi.android.tv.Startup`（androidx-startup meta-data，指向真实 Initializer 类；原海信 APK 写 `com.hisen.android.tv.Startup` 只因它的类本身也被重命名了）、`com.fongmi.android.tv.service.DownloadService` 与 `com.fongmi.android.tv.DownloadInitializer`（mobile manifest）、`CustomFabBehavior` / `ProgressLayout`（布局里的类引用）。`ActionReceiver` 用 `context.getPackageName()`、`Util` 用变量包名，均已是动态的。`<queries>` 里的 4 个 IDM 包名是第三方应用包名，不动。`DownloadService` 的通知 group `"com.fongmi.android.tv.DOWNLOAD"` 未改：只是应用内分组键，且 DownloadService 只在 mobile flavor，海信是 leanback，无冲突。

**workflow（新建 `.github/workflows/build.yml`）：** 触发为 push 到 `standard` 分支与 tag `v*`（本地项目目前还不是 git 仓库，分支名以建仓库时为准，改一处 branches 即可，文件头注释已说明）。矩阵 5 个 Debug variant；步骤为 checkout → setup-java（Temurin 17）→ setup-android（SDK 36 + build-tools 36.0.0）→ setup-gradle（`gradle-version: '8.13'`，项目无 gradlew，用它安装 Gradle 后直接跑 `gradle` 命令）→ `assemble<Variant>` → 重命名 APK 为 `oktv-5.1.6-<variant-kebab>-debug.apk`（如 `oktv-5.1.6-mobile-arm64_v8a-fongmi-debug.apk`）→ upload-artifact（名含 versionName 与 variant 名）。tag 触发时另有 release job（`contents: write`）用 `softprops/action-gh-release@v2` 把 5 个 APK 挂到 Release 上（push 不跑）。签名：debug 不签；release 签名写成注释块 + 启用说明（待创建 CN=Shmx keystore 后存为 GitHub Secrets `ANDROID_KEYSTORE_BASE64` / `ANDROID_KEY_ALIAS` / `ANDROID_KEYSTORE_PASSWORD` / `ANDROID_KEY_PASSWORD`，取消注释并把矩阵改成 Release；`app/build.gradle` 的 signing TODO 旁已同步说明）。

**静态核对通过（未实际编译，无 Android SDK、无 CI 实测）：** 改后 `app/build.gradle` 括号/引号平衡；workflow YAML 经 Python `yaml` 解析验证；5 个矩阵 variant 名与 flavor 维度组合逐项核对（不多不少）；全项目再 grep 硬编码包名，应改的 2 处已改、不应改的均未动。**仍缺：** ~~32 位 variant 缺 armeabi-v7a `.so`~~已补（2026-12-12：从 mobile-armeabi_v7a 解码树提取 34 个 `.so` 到 `app/src/main/jniLibs/armeabi-v7a/`，sha256 与源逐个一致，ELF 32-bit ARM；含 arm64 包只声明未带库的 libcore/libmitv/libp2p–p9p/libjnidispatch，及 mobile 独有的 libmedia_muxer/libmessage_queue，与 arm64 集合同口径）；forcetech/tvbus/zlive 的 abiFilters 只有 armeabi-v7a；CN=Shmx keystore 未创建；workflow 首次跑通以 CI 日志为准。

## 9.17 SettingActivity / SettingFragment 的 onConfigEvent 与 S() 映射 — 完成（2026-12-11）

**结论纠正**：JADX 文档 §1.7 / §6 留下的“`S()`（异步配置重载）未能映射”是错的——`S()` 查清是**刷新缓存大小文字，即项目里已有的 `setCacheText()`**，与配置重载无关。两个 `onConfigEvent` 已按 dex 写入项目，详见 JADX-FULL-DECOMPILE.md §13。

**S() 映射（两版逐项平行）：**
- 电视版：`S()` = `S3.r.a(new O3.p(new D(this, 0), 11))`——`S3.r.a` 是后台线程池执行（== `App.execute`）；`O3.p` case 11 在后台算缓存目录大小并格式化（`A6.g.t(p113q6.i.e())` == `FileUtil.getDirectorySize(Path.cache())`）；`App.b` 回主线程（== `App.post`）调 `B0.A` case 25 → `D.e(str)`，其 case 0 分支写 cacheText（== `Callback.success(String)`）。11 只是 R8 合并 Runnable 的分发号，不是优先级/任务类型。
- 手机版：dex 里没有 `SettingFragment.java` 文件，R8 已把它合并进 `S3/u.java`（`extends P3.d` 即 BaseFragment，inflate `R.layout.fragment_setting`；索引 `p180z3/f.java:39` 登记 `u.class` 的 `onConfigEvent`）。`w0()` = `U3.u.a(new O(new t(this, 0), 13))`，链路与电视版逐项相同（`R3.O` case 13 算大小，`App.a` 回主线程 == `App.post`，`R0.S` case 7 → `t.Z(str)` 写 cacheText；13 同样只是分发号）。
- 三行 setText 同源同序：vodUrl←VodConfig desc、liveUrl←LiveConfig desc、wallUrl←WallConfig desc；类型判断即 `Type.COMMON`（枚举首位，见 dex `p152w3/c.java` / `p180z3/c.java`）。

**改了哪些文件：**
- `app/src/leanback/java/.../ui/activity/SettingActivity.java`（355→391 行）：`onConfigEvent` 在 378 行，`@Override` + `@Subscribe`，`super` 先行 → 非 COMMON 返回 → `setCacheText()` → 三行 setText。注解与 HomeActivity 不同是有意的：dex 本方法自带 `@Subscribe`，索引 `p152w3/f.java:31` 同时登记 `M3.b` 与 `SettingActivity`。
- `app/src/mobile/java/.../ui/fragment/SettingFragment.java`（355→412 行）：`onConfigEvent` 在 388 行，只写 `@Subscribe`，不写 `@Override`、不调 super——dex 体同样没有 super 调用，`P3.d`（BaseFragment）没有 `onConfigEvent`，无 super 可调。另注意 `S3/G.java:140` 是另一个订阅方（VOD → `x0()` + `z0()`），不是 SettingFragment，本次未动。
- 各加 `import com.fongmi.android.tv.event.ConfigEvent;` 一行；方法头注释写明 dex 证据行号与 S() 映射链。

**静态核对通过（未实际编译，无 Android SDK）：** 两文件括号/圆括号均为 0 差；`onConfigEvent` 各定义 1 次；`ConfigEvent` import 各 1 个；`setCacheText()` 各定义 1 次且在新方法内调用；`getDesc()` 与 binding 字段均为两文件既有引用；无 `TODO: restore` / `UnsupportedOperationException` 残留。**仍缺：** ~~Download 启动入口与 `Download` 写入入口（未动，留待用户另行指定）~~**已查实（2026-12-11，见 §9.18）；项目代码缺失段待用户定是否补**。

## 9.18 Download 启动入口与写入入口调查 — 已查实（2026-12-11）

本次只调查，未改任何项目源码。详见 [JADX-FULL-DECOMPILE.md](sandbox://workspace/oktv-5.1.6/JADX-FULL-DECOMPILE.md) §14（旧说法“全 dex 无显式启动”已划掉纠正）。

- **启动入口 1（详情页）**：手机版 `VideoActivity` 详情页 `R.id.download` 按钮（dex `VideoActivity.java:3472-3473`，捕获值 25，体 `:3798-3810`）→ 以下载模式打开 `EpisodeGridDialog`（`f6422C0=true`）→ 对话框下载按钮（`D4/b.java:91`）显式 `startActivity(DownloadActivity)`。**启动入口 2（首页）**：`VodFragment` 工具栏下载图标 `R.id.download`（dex `S3/G.java:1682-1683`，捕获值 9，体 `:327-328`）显式 `startActivity(DownloadActivity)`（带 `FLAG_ACTIVITY_NEW_TASK`）。
- **写入入口**：选集点击 → 解析任务 → 结果回 `O3/t.java` case 4（`:198-235`）→ 解析对话框 `B0/t.n()`（`:497`）→ 主线程 `A0/k0.java:48` → 单例 `N6/m.n()`（`U3/f.java:46`）→ `N6/m.c()`（`N6/m.java:82-97`）：内置下载开 → `new Download(vodName, vodPic, url, headerJson).save()`（`:94`）+ `VideoDownloadManager.startDownload`（`U4/d.java:254` 的 `h()`）；关 → 1DM 外跳（`U3/f.java:103` 的 `b()`，显式 Intent 到 `idm.internet.download.manager.Downloader`）或提示下载 1DM。
- **leanback HistoryActivity 启动方**：TV 端首页菜单“历史”项（`R.string.home_history_short`），三条路径：`P3/e.java:261`（`e0(Func)` 按 resId 分发）、`U1/ViewOnClickListenerC0313k.java:130`（列表点击，case 3）、leanback `HomeActivity.java:309`（`dispatchKeyEvent` 菜单索引 4）。
- **项目缺口（均已逐项 grep 核对）**：~~① mobile `activity_video.xml`（上游版）无 `R.id.download`（main/res 的 apktool 版有，但被 flavor 布局覆盖），`VideoActivity` 无下载按钮接线；② `EpisodeGridDialog` 无下载模式（无 download 标志/按钮），`EpisodeFragment.newInstance` 不收 `"download"` 参数~~ **①②已补（2026-12-13，见 §9.19）**；~~③ mobile `fragment_vod.xml`（上游版）无 `R.id.download` 等 9 个视图（main/res 的 apktool 版全有，同样被覆盖），`menu_vod.xml` 只有 search/keep/history，`VodFragment.onMenuItemClick` 无 download 分支~~ **③已补（2026-12-13，见 §9.20；只补 download 图标，其余 8 个视图未动）**；~~④ **写入链整段缺失**：项目全树 `new Download(` 只有 `utils/Download.java:35`（另一类），无 `builtin_download` 偏好读取（Java 层 0 命中），无 `N6/m` 等价回调~~ **④已补（2026-12-13 第 ③ 步，见 §9.21；读侧随第 ② 步、写侧开关与回调链随第 ③ 步）**；⑤ TV 端 `HomeActivity.setFunc()` 无 history 项、`onItemClick(Func)` 无 history 分支、`dispatchKeyEvent` 是上游原样。
- **建议下一步（只建议）**：分三步补（只动 flavor 代码）：① `EpisodeGridDialog` 下载模式 + `VideoActivity` 下载按钮——**已于 2026-12-13 按用户选择完成，见 §9.19**；② `VodFragment` 下载图标——**已于 2026-12-13 按用户选择完成，见 §9.20**；③ 下载回调链（新建回调类 + 接解析结果，含 `builtin_download` 偏好读取与 1DM 外跳）——**已于 2026-12-13 按用户指示完成，见 §9.21**。
- **静态核对**（未实际编译，无 Android SDK）：引用链里的类名/方法名在 dex 树里真实存在；`DownloadActivity` 全树引用文件 9 个已逐个定性（启动 2 处，其余 6 处为持有/回调/删除全部/日志，`O3/b` case 0 是删除全部确认）；`new Download(` 全树 2 处已逐个定性（`N6/m.java:94` 写入、`O5/C0149q.java:164` 读库）；leanback 全树 `DownloadActivity` 引用 0 个；44 个 JADX 错误类全是 JNA `libjnidispatch.jnilib`，无 Java 类反编译失败，与本次无关；两文档无残留未划掉的“启动入口/写入入口未找到”旧说法。

## 9.19 第 ① 步：选集对话框下载模式 + 详情页下载按钮 — 完成（2026-12-13）

用户选定 §9.18 三步中的第 ① 步。只做这一步：② 首页下载图标、③ 下载回调链未动。详见 [JADX-FULL-DECOMPILE.md](sandbox://workspace/oktv-5.1.6/JADX-FULL-DECOMPILE.md) §15。未构建（无 Android SDK），静态核对。

- **EpisodeGridDialog 下载模式**（137 → 163 行）：新增 `download(boolean)` 链式方法（dex `C0267t.f6422C0`）；`initView()` 按模式切标题（`detail_download`/`detail_episode`，dex `C0267t.java:69`）并控制下载列表按钮可见性（VISIBLE/**INVISIBLE**，dex `:70`）；按钮点击 `onDownload()` 显式 `startActivity(DownloadActivity)` + `FLAG_ACTIVITY_NEW_TASK`、不 dismiss（dex `D4/b.java:88-91` case 3）；分页把 `"download"` 传给每页 `EpisodeFragment`（dex `C0266s.java:154`）。
- **对话框布局**（mobile `dialog_episode_grid.xml`，33 → 61 行）：上游版标题无 id、无下载按钮，已按 APK 版重构标题行：`episode` 标题 + `download` 按钮（文字 `detail_download_list`、`ic_download_more`，布局默认可见、非下载模式代码置 INVISIBLE）。类名用上游写法（LinearLayoutCompat / MaterialTextView）。
- **详情页下载按钮**（mobile `activity_video.xml` 319 → 342 行、`layout-sw600dp` 320 → 343 行；`VideoActivity.java` 1734 → 1743 行）：flag 标题改成行结构，右侧加文字按钮 `@id/download`（`detail_download` + `ic_detail_more`，常显，dex 无可见性切换）；`initEvent()` 绑 `onDownload()`，与 `onMore()` 同式多 `.download(true)`（dex case 25，`VideoActivity.java:3798-3810`）。普通选集入口未改。纠正 §14.7 一处误记：详情页按钮不是 `ic_action_download` 图标 + `gone`，那是首页 `fragment_vod.xml` 的图标（入口 2）。
- **EpisodeFragment 参数通路**（76 → 95 行）：`newInstance(boolean download, int spanCount, List<Episode> items)`，arguments 先放 `"download"`（dex 顺序）；`onItemClick` 按 `getDownload()` 分流，下载模式暂 return 并留 TODO 指向第 ③ 步（dex `S3/C0279f.java:26-32` 是发到 ViewModel 下载通道 `E3.r.f`，观察者 `O3/t.java` default 分支置 vodName + 发起解析、不 dismiss；项目走 FragmentResult，无双通道）。下载模式选集点击暂无可见行为，不误触发播放。
- **静态核对**（未实际编译）：3 个 Java 文件括号/圆括号平衡；3 个布局 XML well-formed、无重复 id；`detail_download`/`detail_download_list`/`detail_episode`、`ic_download_more`/`ic_detail_more`、`DownloadActivity` 均存在；dialog 布局 id（episode/download/tabs/pager）与 dex binding 一一对应；`newInstance`/`create` 调用方全项目无遗漏；leanback 无相关引用、未受影响。
- **仍缺**：~~第 ② 步首页下载图标（APK `fragment_vod.xml` 里默认 `gone`，补时核对 dex 置可见时机）~~ **已补（2026-12-13，见 §9.20）**；~~第 ③ 步下载回调链（接点为 `EpisodeFragment.onItemClick` 的 TODO 分支）~~ **已补（2026-12-13，见 §9.21）**；遗留小项不变（leanback 首页 history 菜单项、quickjs JS 打包选择、CN=Shmx keystore、首次 CI 编译验证）；详情页标题 bold / more 文字按钮 / reverse 图标三处 APK 外观差异未顺带改，见 JADX §15.2。

## 9.20 第 ② 步：首页 VodFragment 下载图标 — 完成（2026-12-13）

用户选定 §9.18 三步中的第 ② 步。只做这一步：第 ③ 步下载回调链未动。详见 [JADX-FULL-DECOMPILE.md](sandbox://workspace/oktv-5.1.6/JADX-FULL-DECOMPILE.md) §16。未构建（无 Android SDK），静态核对。

- **可见性时机（先查 dex）**：APK `fragment_vod.xml` 里图标默认 `gone`，dex 置可见代码是实的——`S3/G.java:2137`（`x0()` 最后一行）`setVisibility(builtin_download ? VISIBLE : GONE)`，**跟内置下载偏好绑定**；`x0()` 调用点两处：initView（`t0()`，`:1952`）与 `onConfigEvent` VOD 分支（`:140-145`，连带刷 logo）。`x0()` 前三行是首页 UI 模式（searchInput/title/searchIcon 互斥显隐），对应视图在 mobile 布局里不存在，未还原。
- **布局**（mobile `fragment_vod.xml`，111 → 128 行）：只补 download 图标、不重构整行——`AppCompatImageView` 作 Toolbar 的 `layout_gravity="end"` 子视图紧挨菜单图标组，24dp、`marginEnd` 12dp、`ic_action_download`、默认 `gone`，按 APK 还原。顺序差异：APK 是 keep/download/history，项目是 download + 菜单组 search/keep/history；整行重构与其余 8 个视图（expand/history/hot/keep/retry/search/searchIcon/searchInput）未顺带做。
- **VodFragment**（356 → 386 行）：`initEvent()` 绑 `mBinding.download` → `onDownload()` 显式 `startActivity(DownloadActivity)` + `FLAG_ACTIVITY_NEW_TASK`（dex case 9，`S3/G.java:327-328`）；`setDownloadVisible()` 还原 `x0()` 下载行，`initView()`（`setRecyclerView()` 后）与新增 `onConfigEvent`（VOD → 刷可见性 + logo）两处调用，与 dex 对应。`onMenuItemClick` 未改，菜单未加 download 项。
- **Setting**（main，305 → 314 行）：新增 `isBuiltinDownload()` 读侧（`Prefers.getBoolean("builtin_download")`，等价 dex `R6.g.r("builtin_download", false)`）。写侧开关等第 ③ 步；项目里尚无 `setting_builtin_download` 开关行。
- **静态核对**（未实际编译）：`VodFragment.java` 括号 57/57、圆括号 280/280；`Setting.java` 括号 73/73、圆括号 171/171；布局 XML well-formed、无重复 id，binding 字段 `download` 对应；`ic_action_download`、`DownloadActivity`、`ConfigEvent.Type.VOD`/`getType()`、`Prefers.getBoolean(String)` 均存在；leanback 无相关引用、未受影响。
- **仍缺**：~~第 ③ 步下载回调链（接点为 `EpisodeFragment.onItemClick` 的 TODO 分支；含 `builtin_download` 写侧开关、1DM 外跳、`Download.save()` + `startDownload`）~~ **已补（2026-12-13，见 §9.21）**；~~首页工具栏整行差异与其余 8 个视图~~**已对齐（2026-12-14，见 §9.24）**；遗留小项不变（leanback 首页 history 菜单项、quickjs JS 打包选择、CN=Shmx keystore、首次 CI 编译验证）。

### 9.21 下载链第 ③ 步：下载回调链（2026-12-13）

用户指示“继续开工”，做 §9.18 三步中的第 ③ 步（最大的一步）。详见 [JADX-FULL-DECOMPILE.md](sandbox://workspace/oktv-5.1.6/JADX-FULL-DECOMPILE.md) §17。未构建（无 Android SDK），静态核对。下载链三步至此补齐。

- **新查实**：dex `q.x()` 是关进度框（项目 `Notify.dismiss()`）；`B0.t` 不是解析对话框而是 ParseJob 等价物（更正 §9.18/JADX §14.4 措辞），`C3.g` 接口即项目 `impl/ParseCallback`；`U3.f.b()` 1DM 外跳 extras 逐项核对（`extra_filename`/`extra_headers`/`secure_uri`，referer/UA/cookies 是 `!TextUtils.isEmpty(null)` 守卫的死代码；带 headers 要求 1DM versionCode ≥ 157，JADX 重复输出有一处条件歧义，代码注释写明）；`U3.f.d(str)` 是 m3u8 本地代理去广告 URL 变换（`remove_advert` 偏好或嗅探规则命中时改写，其它本地代理 URL 还原 `url` 参数）；`builtin_download` 开关 dex 里只在 mobile 的 SettingCustomFragment（`S3/p.java` case 5，绑 `R.id.download` 行，切换后发 ConfigEvent VOD），leanback 无此行；SettingCustomFragment 整页在项目里不存在（OKTV 新增页，上游锚点也没有）。
- **新建** `app/src/mobile/java/com/fongmi/android/tv/download/DownloadCallback.java`（211 行）：dex `N6/m` 单例等价物，implements `ParseCallback`；`handleResult` = `O3/t` case 4 分支（hasMsg 只 toast、parse/jx 建 ParseJob 持回调、否则直接写）；`onParseSuccess/onParseError` = `N6/m.n()/h()`；`download(url, headers)` = `N6/m.c()` 写入点两分支（关 → 1DM 外跳、失败 toast 原文“请先去 公众号-OK猫开发 下载1dm”；开 → 补 Range 头、`new Download(vodName, vodPic, url, Gson JSON).save()`、JeffMony `startDownload` 同 DownloadAdapter 式、toast `download_join`）；`start1DM/find1DM/realUrl` = `U3/f.b()/g()/d()`。activity 引用持有方式与 dex 一致，未改架构。
- **接线**：`SiteViewModel.java`（main，328 行）加下载双通道 `download`/`downloadEpisode` + `downloadContent()`（dex `E3/r` 7 通道只加下载两个，播放选集通道不需要；`playerContent` 体抽 `fetchPlayer` 共用；单 future 取消 vs dex 按类型取消的差异注释写明）；`EpisodeFragment.java`（94 行）TODO 分支改发 ViewModel 下载通道、不 dismiss，播放路径不变；`VideoActivity.java`（1773 行）加两个观察者（`onDownloadEpisode` = dex default 分支：进度框 + vodName“标题-集名” + `downloadContent`；`onDownloadResult` = dex case 4 入口，useParse 表达式与 `setPlayer` 相同），`setDetail(Vod)` checkName 后置 vodPic（dex :88）；`Sniffer.getRule` 改 public（dex 本就 public）；`Setting.java`（317 行）加 `putBuiltinDownload` 写侧。
- **开关行位置偏差（明说）**：dex 开关在 SettingCustomFragment，该页未恢复；先放 mobile `SettingFragment`（427 行）+ `fragment_setting.xml`（420 行）incognito 行之后（id download/downloadText，标题 `setting_builtin_download`），切换 = 翻转偏好 + 文案 + `ConfigEvent.vod()`（首页图标可见性刷新路径第 ② 步已通）；布局与代码注释写明恢复自定义设置页时挪回。leanback 不加（dex 无证据）。
- **静态核对**：7 个改动 Java 文件括号/圆括号平衡；引用符号逐项存在（Download、VideoDownloadManager/VideoTaskItem 5.8.0 签名、`R.string.download_join/parse_from/setting_builtin_download`、Setting 读写侧、Prefers、ConfigEvent.vod、Sniffer.getRule、Proxy.getPort、ParseJob、Notify）；布局 XML 合法、27 个 id 无重复；EpisodeFragment TODO 已移除；两文档旧缺口说法已划掉；leanback grep 下载符号 0 命中、无行为变化。
- **仍缺**：~~SettingCustomFragment 整页恢复（mobile，含开关行挪回、首页 ViewPager 第 3 页）~~已恢复（2026-12-13，见 §9.22）；~~首页工具栏整行差异与其余 8 个视图~~**已对齐（2026-12-14，见 §9.24）**；遗留小项不变（leanback 首页 history 菜单项、quickjs JS 打包选择、CN=Shmx keystore、首次 CI 编译验证）；详情页三处外观差异（标题 bold、more 文字按钮、reverse 图标）未顺带改。

### 9.22 SettingCustomFragment 整页恢复（2026-12-13）

用户指示“继续”，做遗留小项最大的一件。详见 [JADX-FULL-DECOMPILE.md](sandbox://workspace/oktv-5.1.6/JADX-FULL-DECOMPILE.md) §18。未构建（无 Android SDK），静态核对。

- **整页**：新建 mobile `SettingCustomFragment.java`（279 行），按 dex `S3/p.java` 12 个 case 逐项恢复（绑定捕获值对 case 号、绑定字段对布局 id 全部核实）：size 单选框、playSpeed/pressSpeed 滑块框（取消写初值、dim 0、show 后赋初值照 dex）、incognito/aggregated_search/site_search/remove_advert 开关、home_display_name 与 builtin_download 开关发 ConfigEvent.vod()、language 单选框（Lingver 未引入，改 AppCompatDelegate，延迟 1000ms 重启）、debug 开关（开时打开本地 log.html，开/关都延迟重启）、reset 确认框后台 pm clear。布局用 main/res `fragment_setting_custom.xml` 原文（12 行 id 齐全）。上游 Setting 无对应 getter 的键沿用 leanback 先例直接用 Prefers，未新增 Setting 方法。
- **分页与入口**：dex 首页 5 页（0 Vod/1 Setting/2 SettingPlayer/3 本页/4 BackupFragment），本页 index 3；`HomeActivity.java`（281 行）getItem 加 position 3、返回键 isVisible(3)→change(1)；入口是 SettingFragment custom 行（dex `S3/u` case 3），`SettingFragment.java`（424 行）加 custom 绑定 + onCustom，布局 player 行后加 custom 行。底部导航 dex 与项目一致，未动。
- **开关挪回**：SettingFragment 删 download 行三处与布局行、暂放注释清零（grep 无残留）；开关在新页按 dex case 5 接好（翻转 + 文案 + ConfigEvent.vod()），`Setting.isBuiltinDownload()/putBuiltinDownload()` 未动。leanback 未动。
- **静态核对**：3 个 Java 文件括号平衡；引用符号、字符串、数组、id 逐项存在；两布局 XML 合法、id 无重复。
- **仍缺**：~~BackupFragment 整页（position 4，含 backupRestore 入口）；SettingFragment 整页 dex 版行集对齐（about/pull/transmit 行、size/incognito 移出——目前两页各有一份）~~已完成（2026-12-14，§9.23）；其余遗留小项不变（leanback 首页 history 菜单项、quickjs JS 打包选择、CN=Shmx keystore、首次 CI 编译验证）。

### 9.23 BackupFragment 整页恢复 + SettingFragment 行集对齐（2026-12-14）

用户指示“继续”，做 §9.22 记下的两项缺口。详见 [JADX-FULL-DECOMPILE.md](sandbox://workspace/oktv-5.1.6/JADX-FULL-DECOMPILE.md) §19。未构建（无 Android SDK），静态核对。

- **BackupFragment 整页**：新建 mobile `BackupFragment.java`（144 行），按 dex `S3/C0276c.java` 3 行恢复：mode 循环 `backup_mode`（默认 1，select_backup=[Auto, Manual]）；restore 请求写存储权限后弹 RestoreDialog，成功 restore_success + 进度框 + 3000ms 重启、失败 restore_fail；backup 请求权限后 AppDatabase.backup，成功/失败 toast。布局用 main/res `fragment_backup.xml` 原文。`HomeActivity.java`（282 行）getItem 加 position 4、返回键 position 4/3 都 change(1)，首页 5 页至此齐全。备份范围未扩展（本页 dex 无 Download 逻辑，Backup 是否含 Download 仍未定）。
- **AppDatabase.backup 对齐 dex**：文件名 `tv-yyyyMMddHHmm.bk.gz`（上游 `tv-yyyy-MM-dd`），清理保留 5 份（上游 7 份），成功回调新增 success(String 路径)（push_restore 推送要用；旧调用方不受影响）。
- **SettingFragment 行集对齐**（`SettingFragment.java` 443 行，布局 `fragment_setting.xml` 399 行，行序/id 集与 dex 一致）：删 incognito/size 两行（只在自定义页，重复消除）；backup/restore 合并为 backupRestore 入口行（custom 后，点击 change(4)，原备份/恢复方法删除）；加 about 行（aboutText 为 flavor 文案如 mobile-arm64_v8a，点击暂显公众号名 3000ms 恢复；version 行 dex 不可点，上游更新入口移除）；加顶部 transmit/pull 图标。cache 点击补清点播配置 json、长按新增（dex 回调 S3/t case 2/3）。
- **transmit/pull 流程**：transmit 请求权限后弹新建 `TransmitActionDialog.java`（133 行，dialog_transmit_action 原文布局）：推送 APK/壁纸文件（文件选择后 SyncDialog multipart）、一键配置 TV（vod_config 表单 url）、一键恢复 TV（先备份再 push_restore 推送备份文件）；pull 确认框后 SyncDialog type=pull_restore 表单 ip=本机地址。`SyncDialog.java`（256 行）新增 transmit 分支（do=transmit&type=…，长按同点按，无 mode 图标），上游 history/keep 同步不变。模式位 dex 静态字段改实例字段。
- **静态核对**：6 个 Java 文件括号平衡；引用符号、字符串、数组、drawable、binding 字段逐项存在；三布局 XML 合法、id 无重复；无旧行/旧注释残留；leanback 未动。
- **仍缺**：leanback 首页 history 菜单项；quickjs JS 打包选择；chaquo Python 版本；~~首页工具栏整行 + 8 视图~~已对齐（2026-12-14，§9.24）；详情页三处外观差异；DownloadAdapter TODO 2；BaseActivity Q()；空标记接口；Backup 是否含 Download 未定；main/res 重建；pyramid/youtube 实证；首次 CI 编译验证；CN=Shmx keystore；建仓库前问 GitHub 账号。

### 9.24 首页工具栏整行对齐 dex（2026-12-14）

用户指示“继续”，做 §9.23 记下的工具栏缺口。详见 [JADX-FULL-DECOMPILE.md](sandbox://workspace/oktv-5.1.6/JADX-FULL-DECOMPILE.md) §20。未构建（无 Android SDK），静态核对。

- **布局**（mobile `fragment_vod.xml` 128→214 行）：删 MaterialToolbar + menu_vod 菜单与 appBar id，照 dex 自定义图标行逐行改（保持 mobile 格式）：logo 32dp、title（gone）、searchInput 假输入框（hot 热词 + search 图标，visible）、searchIcon（gone）、keep、download（gone，§16 已还原）、history；type 行加 expand（gone，分类 >8 才显）；pager 后加 retry（gone，分类为空才显，56dp 居中）。id 集 17 个与 dex 一致，drawable 全部已在 main/res。mobile `menu/menu_vod.xml` 成孤儿文件，按不乱删惯例保留并记录，待首次编译确认。
- **VodFragment**（386→537 行）：删 onMenuItemClick 与 AppBar offset 监听（dex 无，type paddingTop 固定 12dp）；8 视图接线照 dex 捕获值对 case 号——hot 点开空关键词搜索、search 图标搜当前热词、searchIcon 空关键词、keep/history 进收藏/历史页、retry 重载首页（dex v0，不刷 title）、expand 开分类网格框；`setDownloadVisible()` 改名 `setToolbar()` 完整还原 `x0()`：`home_display_name`（默认开）开显 title+searchIcon 隐 searchInput、关则反之，download 绑 builtin_download，调用点 initView + onConfigEvent VOD 不变。
- **logo 行为对齐 dex**：点击在 title 模式开配置历史框（type 0，不设 readOnly，上游是 readOnly）、searchInput 模式开站点切换框；长按清缓存目录 + 清点播配置 json + 重载配置并 toast config_refreshed。
- **hot 热词**：360kan 排行接口（与 SearchFragment 同源），缓存 "hot" 偏好，searchInput 内每 10 秒随机轮换（列表 >=10 才换；dex nextInt(11) 恰好 10 个时可越界，项目钳制并注释）；onDestroyView 移除回调。
- **TypeDialog 新建**（85 行，dialog_type main/res 原文）：expand 打开，网格列数按分类名平均长度算（1–5 列），TypeAdapter 加 grid 模式（adapter_type_grid）；点选切页 + 高亮 + 关框。
- **静态核对**：3 个 Java 文件括号平衡；布局 XML 合法、17 id 无重复、binding 字段一一对应；引用符号逐项存在；无 toolbar/菜单代码残留；leanback 未动。dex 事件流（onRefreshEvent/setSite/setConfig 成功不发 RefreshEvent）与 LinkDialog launcher 差异在范围外，记录未改。
- **仍缺**：leanback 首页 history 菜单项；quickjs JS 打包选择；chaquo Python 版本；详情页三处外观差异；DownloadAdapter TODO 2；BaseActivity Q()；空标记接口；Backup 是否含 Download 未定；main/res 重建；pyramid/youtube 实证；孤儿 menu_vod.xml 待首次编译确认；首次 CI 编译验证；CN=Shmx keystore；建仓库前问 GitHub 账号。

### 9.25 leanback 首页 history 菜单项（2026-12-14）

承 §9.24 遗留清单第一项。动手前复核 dex 发现旧说法「两行小活」不准：dex 首页菜单不是硬编码列表，而是按可配置的 home buttons 生成（`P3/e.java` a0() 遍历 `Button.getButtons()`），history 只是其中 id 6 的一项；项目 `setFunc()` 还是上游硬编码 7 项（含 cast、无 history），且 `Func` 缺 history 图标 case 与焦点环绕字段，`ic_home_history` 图标项目里也没有。详见 JADX §21。未构建，静态核对。

- **HomeActivity.java**（535→543 行）：`setFunc()` 改为遍历 `Button.getButtons()` 生成 Func（live 无 url 时跳过，与 dex 一致；首尾两项 nextFocusLeft/Right 环绕）；`onItemClick(Func)` 加 `home_history_short` 分支，照 dex 直接 `startActivity(HistoryActivity)`（该页无 `start()` 静态方法）。注意行为变化与 dex 一致：默认按钮集（simple `0,1,2,3,4,6,7` / tvbox `1,2,3,4,6,7`）含 history、不含 cast，cast 需在首页按钮设置里启用。
- **Func.java**（89→117 行）：加 `home_history_short → ic_home_history` drawable case；加 dex 同款 `id`（generateViewId）/nextFocusLeft/nextFocusRight 字段与存取。
- **FuncPresenter.java**（60→65 行）：bind 时把 Func 的 id/nextFocusLeft/nextFocusRight 写到根视图（dex `R3/x` 同式）。dex 在 home_ui==1 时改用 `adapter_func_horizontal` 布局，该布局尚未恢复，记录为新遗留（见下），本次未顺带做。
- **图标**：`ic_home_history.png` 从 leanback-arm64 解码树复制 hdpi/xhdpi/xxhdpi 三档（与项目其它 ic_home_* 档位一致），md5 与解码树逐档一致；三棵 leanback 解码树（arm64/armeabi/海信）该图标 md5 相同。APK 另有 mdpi 档，项目 leanback 无 drawable-mdpi 目录，未建。
- **静态核对**：3 个 Java 文件括号/圆括号平衡；`Button.getButtons()`、`home_history_short` 三语串、`HistoryActivity` 类与 leanback manifest 注册（:163）均存在；图标三档 md5 对上解码树。mobile 未动。
- **仍缺**：adapter_func_horizontal 布局 + FuncPresenter 按 home_ui 切换（本次新记）；quickjs JS 打包选择；chaquo Python 版本；详情页三处外观差异；DownloadAdapter TODO 2；BaseActivity Q()；空标记接口；Backup 是否含 Download 未定；main/res 重建；pyramid/youtube 实证；孤儿 menu_vod.xml 待首次编译确认；首次 CI 编译验证；CN=Shmx keystore；建仓库前问 GitHub 账号。

### 9.26 adapter_func_horizontal 布局恢复（2026-12-14）

承 §9.25 新记遗留。dex `R3/x` onCreate 按 `home_ui`（默认 1）分流：==1 用 `adapter_func_horizontal`，否则 `adapter_func`。详见 JADX §22。未构建，静态核对。

- 新建 leanback `res/layout/adapter_func_horizontal.xml`（29 行）：112×58dp 横向，icon 26dp，text 16sp、marginLeft 8dp，余同解码树原文（三棵 leanback 树 md5 一致）。
- `FuncPresenter.java`（65→85 行）：onCreate 按 `Prefers.getInt("home_ui", 1) == 1` 选 binding，ViewHolder 统一 root/icon/text，bind 逻辑不变。
- 静态核对：XML 合法、id 集与竖版一致；括号/圆括号平衡；引用符号均存在。mobile 未动。
- **仍缺**：~~quickjs JS 打包选择~~已定案（2026-12-14，§9.27）；chaquo Python 版本待用户定（§9.27）；详情页三处外观差异；DownloadAdapter TODO 2；BaseActivity Q()；空标记接口；Backup 是否含 Download 未定；main/res 重建；pyramid/youtube 实证；孤儿 menu_vod.xml 待首次编译确认；首次 CI 编译验证；CN=Shmx keystore；建仓库前问 GitHub 账号。

### 9.27 quickjs JS 打包定案 + chaquo Python 版本待定（2026-12-14）

承 §9.26 遗留第一项。quickjs JS 已按 APK 基准定案并执行；chaquo 查清为插件、Python、minSdk 三者不可兼得的真取舍，未擅自改配置，留待用户定。详见 JADX §23。未构建，静态核对。

- **quickjs JS 处置**：复核 `app/src/main/assets/js/lib/`（APK 骨架）与 `quickjs/src/main/assets/js/lib/`（上游锚点复制）7 文件 md5，并与上游 tarball `quickjs/.../js/lib/` 逐个对照，确认后者就是上游原文；上游 app 本无 `js/lib`，quickjs 模块是上游结构里的唯一所有者。代码引用方只有 quickjs：`Spider.java:171/201` 读 `js/lib/http.js`、`js/lib/spider.js`，`Module.java:40` 把 `lib/xxx.js` 解析为 `js/lib/xxx.js`；app 与其它模块无 `js/lib` 代码引用。处置：把 quickjs 模块内 5 个与 APK 不同的文件替换为 APK 版，cat.js、similarity.js 本就相同不动；app 骨架副本保留。执行后两处 7 文件 md5 全部一致、`diff -qr` 无差异，打包同名 assets 不再有内容冲突；JS 内容本身未改。代价是两处副本今后改 JS 必须同步，记录在此。
  | 文件 | APK/app 版 md5（现两处一致） | 上游原 md5 | 处置 |
  |---|---|---|---|
  | cat.js | ce5c0ecf92f7507c3b65c1ecbc167f95 | 同左 | 不动 |
  | cheerio.min.js | 44122830a8652e53a31c25cd87a22991 | f4f72962fb5d6e15d4e32b39c02056f0 | quickjs 换 APK 版 |
  | crypto-js.js | c8742a97061fd21200b82fcade8fb12c | 0290d675a485e70ff76879e17ecec46a | quickjs 换 APK 版 |
  | gbk.js | 3863705205d9967d29c373c3124a5df2 | d5a05799eeeceb81cadd77e80f2807c8 | quickjs 换 APK 版 |
  | http.js | 84310c6946d1602fd6ac618ff950bb6a | 3912be6252576ac6eb0ee66199d9d353 | quickjs 换 APK 版 |
  | similarity.js | e5f3fe2ba5423aa0598508e2f6968dd4 | 同左 | 不动 |
  | spider.js | 9bbcec3d5482bb2778a0262f3b09c2ed | 36ac57a8f42dea81bb3428b850e3d2da | quickjs 换 APK 版 |
- **chaquo 证据**：APK 内 Python 3.8 有两处实证——骨架 `app/src/main/assets/chaquopy/build.json:24` 写 `"python_version": "3.8"`，且 arm64/armeabi 两套 jniLibs 均有 `libpython3.8.so`。项目现状与上游锚点一致：根 `build.gradle:7` 插件 `com.chaquo.python` 17.0.0，`chaquo/build.gradle:19` 写 `version "3.10"`，pip 装 `requirements.txt`（lxml/ujson/pyquery/requests/cachetools/pycryptodome/beautifulsoup4，未锁版本）；app 与 chaquo 模块 minSdk 均为 23（APK 亦 23，上游锚点 24）。
- **插件支持范围（官方文档核实）**：Chaquopy 17.0 只支持 Python 3.10–3.14，3.8/3.9 已移除支持（官方 changelog 17.0.0）；且自 16.0 起 `minSdk` 必须至少 API 24。16.1 支持 Python 3.8–3.13、AGP 7.0–8.13，但 minSdk 同样至少 24。15.0 支持 Python 3.8–3.12、minSdk 21，但 AGP 只到 8.5。来源：https://chaquo.com/chaquopy/doc/current/versions.html 与 https://chaquo.com/chaquopy/doc/current/changelog.html（2026-12-14 查）。结论：没有一个 Chaquopy 版本能同时满足 AGP 8.13.2 + Python 3.8 + minSdk 23；现配置（17.0.0 + 3.10 + minSdk 23）本身就是官方不支持的组合，首次 CI 很可能在此报错。
- **待用户定的选项**（本次未改任何 chaquo 配置）：
  1. **17.0.0 + Python 3.10 + minSdk 升 24**：与上游锚点完全一致、插件现行可维护；代价是放弃 API 23 设备，且 Python 爬虫运行时从 APK 的 3.8 变 3.10，依赖 3.8 行为/旧包的外部 Python 爬虫有兼容风险，requirements 未锁版本需在 CI 实测。
  2. **降插件 16.1.0 + Python 3.8 + minSdk 升 24**（推荐）：Python 运行时与 APK 一致，AGP 8.13.2 在官方支持范围内；代价仍是放弃 API 23，且插件停在旧版、Python 3.8 已 EOL，后续维护要再迁移。5.1.6 稳定分支以复现 APK 行为优先时选这条。
  3. **降插件 15.0.1 + Python 3.8 + 保持 minSdk 23**：唯一保住 API 23 的路，但官方 AGP 只支持到 8.5，必须把 AGP 从 8.13.2 一并降级，与 compileSdk 36 等现行工具链冲突面大，不推荐。
  另注意：骨架里留有 APK 的 chaquopy 生成物（`app/src/main/assets/chaquopy/*`、jniLibs 的 libpython3.8 等），选定路线后首次 CI 前要处理生成物与插件输出的取舍，避免 3.8/3.10 混包——本次未动。
- **静态核对**：两处 js/lib md5 对照表如上、`diff -qr` 一致；grep `js/lib` 引用方仅 quickjs 两文件，与最终 assets 位置一致；chaquo/root build.gradle 未改（括号平衡复核通过）。
- **仍缺**：chaquo Python 版本待用户定（上三选项）；~~详情页三处外观差异~~已对齐（2026-12-14，§9.28）；DownloadAdapter TODO 2；BaseActivity Q()；空标记接口；Backup 是否含 Download 未定；main/res 重建；pyramid/youtube 实证；孤儿 menu_vod.xml 待首次编译确认；首次 CI 编译验证；CN=Shmx keystore；建仓库前问 GitHub 账号。

### 9.28 详情页三处外观差异对齐 APK（2026-12-14）

承 §9.27 遗留的详情页三处外观差异（源头 JADX §15.2）。纯布局，未改任何点击行为，未动 chaquo/build.gradle/minSdk。详见 JADX §24。未构建，静态核对。

- **APK 证据**（main/res apktool 解码 `layout/activity_video.xml` 与 `layout-sw600dp/activity_video.xml`，两份一致）：① flag 标题（`detail_flag`）与 episode 标题（`detail_episode`）均为 MaterialTextView、16sp、`textStyle="bold"`、白色、wrap_content，无 id；② episode 行 `more` 为 MaterialTextView 文字按钮：14sp、白色、gravity center、`@id/more`、visibility gone、wrap_content、文字 `@string/detail_more`、`app:drawableEndCompat="@drawable/ic_detail_more"`，无 background/padding；③ `reverse` 为 ImageView：20×20dp、marginStart 8dp、background `?selectableItemBackgroundBorderless`、visibility gone、`src="@drawable/ic_detail_reverse"`。
- **处置**：mobile `res/layout/activity_video.xml`（342→354 行）与 `res/layout-sw600dp/activity_video.xml`（343→355 行）两份同步：flag/episode 标题各加 `android:textStyle="bold"`；`more` 由 AppCompatImageView（`ic_action_more` 图标 + selectable 背景）改为 MaterialTextView 文字按钮，属性照 APK（另保留项目既有的 `tools:visibility="visible"` 预览属性）；`reverse` 的 src 由 `ic_action_reverse` 换为 `ic_detail_reverse`，其余属性本就与 APK 一致未动。两处标题行各加/改注释注明 APK 对齐来源。
- **资源**：`ic_detail_more` / `ic_detail_reverse` drawable 与 `detail_more` 字符串（values、values-zh-rCN、values-zh-rTW）均已在 main/res（APK 解码资源）中存在，与 §9.19 下载按钮引用 `ic_detail_more` / `detail_download` 同一先例，未复制到 mobile、未自创图标。mobile 的 `ic_action_more.xml` / `ic_action_reverse.xml` 现已无布局引用（全项目 grep 仅剩注释与历史文档），本次保留未删，待 main/res 重建时一并清理。
- **Java 影响**：无。`more` 的 ViewBinding 生成类型由 AppCompatImageView 变为 MaterialTextView（两份布局一致），但 mobile `VideoActivity.java` 对 `mBinding.more` 只有 `setOnClickListener`（:353，→ `onMore()` 不变）与 `setVisibility`（:702）两处 View 通用方法，兼容，未改 Java。`reverse` 类型未变。
- **dialog 核对**：APK 版 `dialog_episode_grid.xml`（main/res 解码）的 episode 标题为 TextView、16sp、`?android:textColorPrimary`、gravity left、weight 1，**无 textStyle**，与项目 mobile 版一致，未改。
- **leanback**：`leanback/res/layout/activity_video.xml` 无 `more`/`reverse` id、无 `ic_action_more`/`ic_action_reverse`/`detail_more` 引用（flag/episode 为 RecyclerView，无标题行），未动。
- **核对时另见并已一并对齐**：APK 两份布局里 `name`（20sp）、`quality_text`（16sp）、`detail_content` 标题（16sp）亦为 bold，项目 mobile 两份原均无 textStyle，已同步加 `android:textStyle="bold"`（每份布局现共 5 处 bold，与 APK 一致）。
- **静态核对**：两份改后布局与 dialog 布局 XML well-formed、无重复 id（各 26 个 id）；引用资源（`detail_more`、`ic_detail_more`、`ic_detail_reverse`、`@color/white`）均存在；`ic_action_*` 在 mobile 布局中仅剩注释提及。
- **仍缺**：~~chaquo Python 版本待用户定（§9.27 上三选项）~~已定并执行（2026-12-15 选③，§9.29）；DownloadAdapter TODO 2；BaseActivity Q()；空标记接口；Backup 是否含 Download 未定；main/res 重建；pyramid/youtube 实证；孤儿 menu_vod.xml 待首次编译确认；首次 CI 编译验证；CN=Shmx keystore；建仓库前问 GitHub 账号。

### 9.29 chaquo 路线定案并执行：选③ 15.0.1 + Python 3.8 + 保 minSdk 23（2026-12-15）

承 §9.27 三选项。用户 2026-12-15 明确选③「15.0 + Python 3.8 + 保 minSdk 23」，接受连带降 AGP；未改选①②。详见 JADX §25。未构建、未装 SDK、未 push、未建 keystore，只改配置并删生成物，静态核对。

- **兼容链证据（2026-12-15 官方文档核实）**：

  | 环节 | 证据 | 结论 |
  |---|---|---|
  | Chaquopy 15.0.x | 官方版本表：15.0 支持 Python 3.8–3.12、AGP 7.0–8.5、minSdk ≥21（https://chaquo.com/chaquopy/doc/15.0/versions.html ）；changelog：15.0.1（2023-12-24）为 15.0 线最新补丁，支持 AGP 8.1–8.5，Python 3.8 运行时为 3.8.18（https://chaquo.com/chaquopy/doc/current/changelog.html ） | 插件定 **15.0.1**，AGP 上限 8.5 |
  | AGP 8.5.x | 官方 8.5 发布说明：最高支持 API **34**，Gradle 最低/默认 **8.7**，Build Tools 最低/默认 **34.0.0**，JDK **17**；8.5.2 为该线最新补丁（https://developer.android.com/build/releases/agp-8-5-0-release-notes ） | AGP 定 **8.5.2**，compileSdk 必须降到 **34**（降到 35 仍超限），CI Gradle **8.7**，JDK 17 不变 |
  | 代码 API 面 | grep 全项目 Java：无 `VANILLA_ICE_CREAM`/`BAKLAVA`/`CINNAMON_BUN`，无 `SDK_INT >=/>/== 35/36`，无 `@RequiresApi(35/36)`/`@TargetApi(35/36)`；manifest 属性均为 API ≤34 时代（enableOnBackInvokedCallback、foregroundServiceType 等）。仅 `app/src/main/res/values-v35/colors.xml` 一处 v35 资源限定符（4 个 Material 系统色），保留未删，aapt2 在 compileSdk 34 下是否接受待首次 CI | 自有代码无 API 35/36 硬依赖，compileSdk 34 影响面主要在依赖 AAR metadata |
  | 构建机 Python | Chaquopy pip 装 requirements 与字节码编译需构建机 Python，src/pip 字节码须与运行时同 minor 版（3.8）；插件在 Linux 先找 `python3.8` 再退 `python3`。GitHub `ubuntu-latest` 现为 Ubuntu 26.04，setup-python 无 Python 3.8 构建；`ubuntu-24.04` 仍有 | CI build job 固定 `ubuntu-24.04` + setup-python 3.8（见下） |

- **逐项配置变更**（旧值均为上游锚点 0848ae16 原文，除注明外）：

  | 文件 | 旧 → 新 | 理由 |
  |---|---|---|
  | `build.gradle` | AGP application/library 8.13.2 → **8.5.2**；Chaquopy 17.0.0 → **15.0.1**；加注释写明用户 2026-12-15 选③及原因 | Chaquopy 15.0.1 的 AGP 上限 8.5；8.5.2 为该线最新补丁 |
  | `gradle/libs.versions.toml` | `agp` 8.13.2 → 8.5.2；`compileSdk` 36 → 34；`buildTools` 36.0.0 → 34.0.0；头注释同步 | 与根插件/AGP 8.5 上限一致；minSdk 23、targetSdk 28 不动 |
  | `app/build.gradle` | `compileSdk 36` → **34**（加注释）；jniLibs 注释计数 23/34 → 18/29 | AGP 8.5 最高 API 34；计数因删 Chaquopy 生成物（见下）；**minSdk 23、targetSdk 28 未动** |
  | 9 个库模块 `catvod/chaquo/quickjs/forcetech/jianpian/thunder/tvbus/zlive/hook` 的 `build.gradle` | `compileSdk { version = release(36) { minorApiLevel = 1 } }` → **`compileSdk 34`**；`targetSdk 36` → **34**（各加注释） | minorApiLevel DSL 在 AGP 8.5 不存在；库 targetSdk 与 compileSdk 对齐（app targetSdk 28 不受影响）；含未接线的 zlive，保持全项目一致；各模块 minSdk 23 未动 |
  | `chaquo/build.gradle` | python `version "3.10"` → **`"3.8"`**（加注释） | 对齐 APK 运行时（build.json 3.8、libpython3.8.so）；pip requirements 未锁版本未动 |
  | `.github/workflows/build.yml` | Gradle 8.13 → **8.7**；SDK 包 `android-36`/`build-tools;36.0.0` → **`android-34`/`build-tools;34.0.0`**；build job `runs-on: ubuntu-latest` → **`ubuntu-24.04`** 并新增 `actions/setup-python@v5` + Python **3.8** 步骤；头注释/已知限制同步 | AGP 8.5.2 的 Gradle/Build Tools 配套版本；Chaquopy 构建机需 Python 3.8 且 26.04 无 3.8 构建；JDK 17、5 variant 矩阵、release job 未动 |

  未顺手改无关配置：依赖版本、flavor、签名注释、gradle.properties（useAndroidX/nonTransitiveRClass，AGP 8.5 均支持）、`androidComponents.beforeVariants`（AGP 7.x 起可用）均未动。

- **chaquopy 生成物处置（删）**：插件只应在一个模块使用（本项目在 `:chaquo` 库模块，含 arm64/armeabi 两 ABI flavor），构建时由 `generate*Python*Assets`/`generate*PythonJniLibs` 生成 assets 与 JNI 库再 merge 进 app；同路径预置文件会重复/混包（Chaquopy issue #939 即 `bootstrap.imy is a duplicate` 类错误）。骨架里 APK 生成物只有 arm64 一套 assets，留着还会污染 armeabi-v7a 包。故删除：① `app/src/main/assets/chaquopy/` 整树 **20 个文件**（app.imy、bootstrap.imy、bootstrap-native/arm64-v8a/ 下 12 个 .so、build.json、cacert.pem、requirements-arm64-v8a/common.imy、stdlib-arm64-v8a/common.imy）；② 两 ABI jniLibs 里 Chaquopy/Python 运行时 **10 个 .so**（每 ABI：libchaquopy_java、libcrypto_chaquopy、libpython3.8、libsqlite3_chaquopy、libssl_chaquopy）。删除后 arm64 jniLibs 23→**18**、armeabi 34→**29**，非 chaquopy 的 .so 一个未动。运行时 `Platform.java:185` 按名加载的 5 个库改由插件按 ABI 生成。Python 源码（`chaquo/src/main/python/`）与 requirements 未动，插件将据此重新生成 app/requirements/stdlib assets。注意：§9.27 引用的 `build.json:24` 证据文件已随生成物删除，证据结论保留在本节与 §9.27 记录中。

- **硬阻塞 / 高风险（未擅自改路线、未降依赖版本，待用户/首次 CI 定）**：
  1. **Material 1.13.0 高度可能硬阻塞**：官方发布说明为以 compileSdk **35**、AGP **8.7.3**、Gradle 8.9 构建；其 AAR metadata（minCompileSdk/minAgpVersion）确切值未读到原文，不能断言，但若如 AndroidX 惯例声明 minCompileSdk 35 / minAgp 8.7.3，`check* AAR metadata` 在 compileSdk 34 + AGP 8.5.2 下必失败。其它锚点期 AndroidX（recyclerview 1.4.0、core-splashscreen 1.2.0、media 1.7.1、leanback 1.2.0 等）及传递依赖（如 androidx.core 1.15.0 已知要求 compileSdk 35 / AGP 8.6.0）同类风险，首次 CI 以报错清单为准。
  2. **Media3 依赖声明缺失（既有缺口，本次新确认）**：26 个 Java 文件 import `androidx.media3`，版本已 pin 1.9.1（root ext + catalog），但全项目无任何 media3 依赖声明、`app/libs/` 只有 .gitignore 无 AAR。即便补声明，Media3 1.9 线为 compileSdk 35 线，同样可能撞 AAR metadata。补声明与否、补哪个版本属路线外决策，未动。
  3. 其余主要依赖未查到更高 compileSdk/AGP 要求的证据：gson 2.13.2、okhttp 5.3.2、NewPipeExtractor v0.25.1（Java 库，minSdk <33 需 desugar，项目已配 desugar 依赖）、glide 5.0.5、Room 2.8.4（minSdk 23 与项目一致；项目用 annotationProcessor 而非 Room Gradle Plugin，其 AGP ≥8.4 要求不适用；runtime metadata 未核实）、JeffMony VideoDownloader 5.8.0（JitPack AAR metadata 未核实）。均待首次 CI 证实，不作兼容断言。
  4. `values-v35/colors.xml` 保留；requirements 未锁版本在 Python 3.8 下的解析结果（lxml/pycryptodome 等原生包 cp38 wheel 可用性）待 CI。

- **静态核对（未编译）**：11 个改动 build.gradle 大括号/圆括号/方括号差均为 0；workflow YAML 经 Python yaml 解析通过（build job runs-on ubuntu-24.04，步骤含 Set up Python 3.8 / Gradle 8.7）；grep 构建文件与 workflow，17.0.0/8.13.2/3.10/compileSdk 36/minorApiLevel/targetSdk 36/android-36/Gradle 8.13 仅剩「was/原为」历史注释，无现行过期说法；全项目 minSdk 仍为 23（app + 9 模块 + catalog），app targetSdk 仍 28，compileSdk 全项目 34；assets/chaquopy 已不存在，jniLibs 无 chaquopy/python .so 残留，计数 18/29 与注释一致。

- **仍缺**：~~chaquo 待定~~已执行（本节）；首次 CI 编译验证（重点：AAR metadata 清单、Media3 声明缺失、values-v35、Chaquopy pip/生成物、Room 36.json、menu_vod.xml、@color/text、abiFilters 冲突）；DownloadAdapter TODO 2；BaseActivity Q()；空标记接口；Backup 是否含 Download 未定；main/res 重建；pyramid/youtube 实证；孤儿 menu_vod.xml；CN=Shmx keystore；建仓库前问 GitHub 账号。

### 9.30 依赖选 A 执行：降 4 个依赖 + Media3 补声明 1.4.1（2026-12-16）

用户 2026-12-16 拍板选 A（降依赖到 compileSdk 34 兼容版），证据基础为审计报告 `~/workspace/proactivity/oktv-deps-audit-2026-12-15.md`（104 个 AAR metadata 实测）。工具链未动（AGP 8.5.2 / compileSdk 34 / minSdk 23 / targetSdk 28 / Chaquopy 15.0.1 + Python 3.8）。未构建，静态核对。

- **版本变更**（均在 `gradle/libs.versions.toml` [versions]，注释写明原锚点版本与选 A 日期）：core-splashscreen 1.2.0→**1.0.1**（metadata 31/1.0.0；1.2.0 为 35/8.6.0）；recyclerview 1.4.0→**1.3.2**（33/1.0.0；1.4.0 为 35）；swiperefreshlayout 1.2.0→**1.1.0**（无 metadata，检查不拦；1.2.0 为 35/8.6.0）；leanback 1.2.0→**1.2.0-alpha04**（34/1.0.0，连带 leanback-grid 1.0.0-alpha03 为 34、recyclerview 1.3.2，与降级组合自洽）。leanback 二选一理由：稳定版 1.0.0 是 2018 年构件、无 metadata、POM 依赖 core/fragment/recyclerview 1.0.0，与 APK 里 1.2.0 的焦点/滚动行为差距最大；alpha04 是 APK 所用 1.2.0 同线的预发布版，类数相同（739），API/行为最接近。alpha 进稳定分支与定位有冲突，已记录、可逆，TV 真机回归焦点导航后如有问题再议。
- **API 用法核对**（grep 现行代码，与审计粗查一致）：splashscreen 仅两处 `SplashScreen.installSplashScreen(this)`（mobile/leanback HomeActivity），1.0.1 有此 API；recyclerview import 仅 RecyclerView/GridLayoutManager/LinearLayoutManager/DiffUtil/AsyncListDiffer，1.3.2 齐全；swiperefreshlayout 仅 SwipeRefreshLayout，1.1.0 齐全；leanback import 12 个类（Presenter/ArrayObjectAdapter/DiffCallback/FocusHighlight/HorizontalGridView/ItemBridgeAdapter/ListRow/ListRowPresenter/OnChildViewHolderSelectedListener/PresenterSelector/RowPresenter/VerticalGridView），alpha04+grid alpha03 齐全。方法级全量比对未做，首次 CI 编译为准。无需改代码。
- **Media3 补声明 1.4.1**：pin 1.9.1→**1.4.1**（最后一条 compileSdk 34 线，1.5.0 起全线 35）。26 个 import 文件的模块统计：common 43、exoplayer 16、ui 10、datasource 8（含 datasource.okhttp.OkHttpDataSource）、extractor 3、database 1。`app/build.gradle` 新增 7 条声明：media3-exoplayer、media3-ui、media3-datasource-okhttp（直接 import），加 media3-exoplayer-hls/-dash/-rtsp/-smoothstreaming（代码未直接 import，但 APK dex 含 Hls/Dash/Rtsp/Ss MediaSource$Factory，正是 DefaultMediaSourceFactory 反射加载的类；不声明则对应协议运行时失败）。common/container/database/datasource/decoder/extractor 由 media3-exoplayer 传递引入（审计 .module 实测）。smoothstreaming 的 1.4.1 metadata 审计未逐个实测（同发布线推断 34），CI 验证。
- **nextlib 查清，未处置（待用户定）**：`ExoUtil.java:43/68` import `NextRenderersFactory` 并链式调用 `setAudioPrefer/setVideoPrefer`。上游锚点无坐标声明：根 build.gradle 只有 `media3Version='1.9.1'` ext 且无任何 media3/nextlib 依赖声明，`app/libs/.gitignore` 为 `*.aar`、根 .gitignore 有 `lib-*.aar`——上游把 media3+nextlib 的 vendored AAR 放 app/libs 且不进 git，锚点树与本项目 app/libs 均为空。APK dex 含 nextlib ffdecoder 类（R8 混淆名）与 libmedia3ext.so。公开 nextlib 无配 Media3 1.4.x 的版本（最早 1.7.1-0.9.0，声明会把 Media3 顶回 35 线），且公开版无 setAudioPrefer/setVideoPrefer（审计 javap 实测）。可选处置：① 改用 ExoUtil 注释里现成的 DefaultRenderersFactory（丢 FFmpeg 软解扩展与 audio/video prefer 逻辑，行为变化）；② 从 APK dex 提取 nextlib 类打包本地 AAR（类名已被 R8 混淆、且按 media3 1.9.1 编译，与 1.4.1 二进制兼容性存疑）；③ 按公开 nextlib 源码在项目内重建 ffdecoder 源码模块并补 prefer 方法（工作量最大，行为最接近）。本次未改代码、未编造 AAR；首次 CI 编译会在 ExoUtil 处因 nextlib 缺失失败，需先定处置。
- **静态核对（未编译）**：app/build.gradle 括号平衡；旧版本号 1.2.0/1.4.0/1.9.1 在声明处无残留（仅历史注释）；media3 声明覆盖全部 import 模块；minSdk 23 / compileSdk 34 / targetSdk 28 未动。
- **仍缺**：nextlib 处置待用户定（上三选项）；首次 CI 编译验证（重点：values-v35、Chaquopy pip cp38、Room 36.json、menu_vod.xml、@color/text、abiFilters、smoothstreaming metadata、降级依赖方法级 API）；DownloadAdapter TODO 2；BaseActivity Q()；空标记接口；Backup 是否含 Download 未定；main/res 重建；pyramid/youtube 实证；孤儿 menu_vod.xml；CN=Shmx keystore；建仓库前问 GitHub 账号。

### 9.31 nextlib + Media3 魔改 API 垫片（2026-12-16）

用户 2026-12-16 拍板选①+垫片（DefaultRenderersFactory + 注释 setAdblock/setDecode + 字幕改公开 API，先跑通 CI）。前提纠正：Media3 本体也是上游魔改 vendored 版，公开 1.4.1 方法表实测缺 MediaItem.Builder.setAdblock/setDecode 与 SubtitleView 七个方法（addPosition/subPosition/getPosition/addTextSize/subTextSize/getTextSize/setBottomPosition），共 11 处调用点；证据见 `~/workspace/proactivity/oktv-media3-modified-api-2026-12-16.md` 与依赖审计 `~/workspace/proactivity/oktv-deps-audit-2026-12-15.md`。工具链与依赖版本未动。未构建，静态核对。

- **nextlib → DefaultRenderersFactory**（`ExoUtil.java` 125→152 行）：删 nextlib import，`buildRenderersFactory` 改用 `androidx.media3.exoplayer.DefaultRenderersFactory(App.get()).setEnableDecoderFallback(true).setExtensionRendererMode(renderMode)`（与原注释行一致；Players.java 已 import 其 EXTENSION_RENDERER_MODE 常量，构造/链式方法均为公开 1.4.1 API）。原 NextRenderersFactory 行注释保留标 TODO。**暂时失效**：FFmpeg 软解扩展、setAudioPrefer/setVideoPrefer 的 audio/video prefer 逻辑（Setting 读侧保留）。
- **setAdblock/setDecode 注释保留**（ExoUtil.getMediaItem）：两行注释标 TODO，builder 链其余完整；`decode` 参数保留（调用方不变），除注释行外无其他用途。**暂时失效**：广告拦截开关与解码偏好不进播放器（Setting.isAdblock() 等读侧保留）。
- **字幕位置/字号改公开 API**（`SubtitleDialog.java` 113→137 行 + ExoUtil.setSubtitleView）：dex 证据——魔改 SubtitleView 构造默认值 bottomPaddingFraction=0.08、fractionalTextSize=0.0533、bottomPosition=0.0（独立字段，与 padding 分开传给绘制端）；对话框步进 position ±0.005、textSize ±0.002、无钳制、随后持久化 subtitle_position/subtitle_text_size（dex R3/I.java 字段直加）。垫片：Setting 作状态源，位置应用为 `setBottomPaddingFraction(0.08f + position)`（ExoUtil 常量 SUBTITLE_DEFAULT_BOTTOM_PADDING），字号应用为 `setFractionalTextSize(绝对值)`，首次调节基准 0.0533（SUBTITLE_DEFAULT_TEXT_SIZE）；reset 恢复 0.08 + setUserDefaultTextSize。步进与持久化键不变。已知差异：魔改版初始字号可含系统 caption font scale，垫片首次调节基准不含该缩放。
- **全仓复查**：grep nextlib/setAudioPrefer/setVideoPrefer/setAdblock/builder.setDecode/addPosition/subPosition/addTextSize/subTextSize/setBottomPosition/subtitleView.getPosition/getTextSize，活跃调用零残留（仅注释 TODO 与文件头说明）；其余 media3 引用文件粗扫结论同魔改 API 报告（27 文件未再发现非公开方法，启发式扫描、非编译器保证）。app/build.gradle 中 nextlib 注释同步更新。
- **静态核对（未编译）**：两改动文件括号/圆括号平衡；import 增删正确（ExoUtil 加 DefaultRenderersFactory、删 nextlib；SubtitleDialog 加 ExoUtil）；引用符号存在（Setting 字幕读写、setBottomPaddingFraction/setFractionalTextSize/setUserDefaultTextSize 为公开 API，魔改 API 报告方法表证据）。
- **暂时失效功能清单与补回路径**：FFmpeg 软解、audio/video prefer、广告拦截、解码偏好——后续按③扩大版（项目内 fork Media3 1.4.1 common/ui/hls + 重建 ffdecoder）补回，TODO 注释即接点。
- **仍缺**：首次 CI 编译验证（重点：values-v35、Chaquopy pip cp38、Room 36.json、menu_vod.xml、@color/text、abiFilters、smoothstreaming metadata、降级依赖方法级 API、其余 media3 方法级魔改）；DownloadAdapter TODO 2；BaseActivity Q()；空标记接口；Backup 是否含 Download 未定；main/res 重建；pyramid/youtube 实证；孤儿 menu_vod.xml；CN=Shmx keystore；建仓库前问 GitHub 账号。
