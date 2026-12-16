# 来源与证据（Provenance）

## 基准 APK（5.1.6）

- 文件：`OK__-___v5.16-arm64_v8a_0_697w.apk`，81,414,523 字节，78M
- SHA256：`76fdb7edfc46cab43a3d6ead66822f97be2e6b06cf15e5bf200395360d372d17`
- 包名：`com.fongmi.android.tv`
- versionName `5.1.6`，versionCode `516`，minSdk 23，targetSdk 28，compileSdk 36
- 应用名：`OKTV`（`res/values/strings.xml` 中 `app_name`）
- 主 Activity：`com.fongmi.android.tv.ui.activity.HomeActivity`
- 类：8636 个；组件：35 个（14 activity、14 service、4 receiver、3 provider）；权限：17 个
- 签名：v1 + v2 均 present，签名者 CN=FongMi，证书 SHA256 指纹
  `7223de1aae9e09110a3007c980af081b1609a3fec5bbbdfa7d9cedb3525110a1`，
  有效期 2022-07-31 至 2047-07-25。**本分支不得沿用该签名。**

## 解码工具与证据

- Java：Temurin JDK 17.0.21.1（`~/workspace/tools/jdk-17.0.21.1+2`）
- JADX：jadx-headless-mcp 0.8.0，JAR SHA256
  `4b9a01c23845c123c217840182d2b5f2c26a7ca20dec3d08810b310fc80a2372`（已核对）
- apktool：3.0.3，`~/workspace/tools/apktool/apktool.jar`
- 环境文件：`~/workspace/rea-apk/env.sh`
  （`JAVA_HOME`、`REA_JADX_MCP_JAR`、`REA_APKTOOL_COMMAND`）
- 证据文件（`~/workspace/rea-apk/`）：
  - `apk-package.json`（inspect-android-package，退出码 0）
  - `apk-signature.json`（inspect-apk-signature，退出码 0）
  - `apk-resources.json` / `apk-resources-evidence.json`
    （decode-android-resources，退出码 0，约 11.5 秒，1989 个解码文件，
    主字符串表 524 条，89 个 locale）
  - `apk-manifest.xml`（解码后的 manifest，14K；本仓库 `docs/apk-manifest-5.1.6.xml` 是同一份副本）
  - `apktool-decoded/`（apktool 3.0.3 `--no-src` 解包，94M：res/、assets/、lib/、AndroidManifest.xml）
  - `classes/class-*.json`（JADX inspect-android-class 抽查，见下）
  - `doctor.json`（REA doctor，jadx configured/available 为 true）

## 上游参考（只作参考，不合并）

- FongMi/TV：https://github.com/FongMi/TV ，GPL-3.0，默认分支 `fongmi`，
  当前主分支 5.9.3 / versionCode 593，minSdk 24，targetSdk 37，compileSdk 37。
  无 tags，无 releases，只有一个分支 `fongmi`。
- CatVodSpider：https://github.com/FongMi/CatVodSpider ，
  TV 的 Java / Python / QuickJS 爬虫，`gradlew spiderJar` 打包为
  `jar/custom_spider.jar`（R8）。
- 本地只读参考克隆：`/tmp/fongmi-tv`（depth 1，5.9.3）、
  `~/workspace/rea-apk/reference/fongmi-tv-history`
  （`--filter=blob:none --no-checkout`，用于 git log -S 搜索）。

## 5.1.6 上游锚点：已找到（2026-12-08 修正记录）

> **更正：此前“未找到 5.1.6 上游提交哈希”的结论是错的。** 2026-12-08 在核查
> okcaptain/TV 时，改为按日期取 FongMi/TV 的提交并直接读当时 `app/build.gradle`
> 里的 versionName，找到了 5.1.6 的上游提交。早先的搜索失败是因为：
> 5.1.6 的版本提升提交信息是 `Update yt lib`（不含 5.1.6 字样），
> commit search 按关键词查不到；1200 个提交的分页扫描只看了“版本提升”类
> 提交信息，2026-08 之前版本提升用的是 `Update build.gradle` 这类信息；
> 本地 `git log -S` 搜索未跑完就被终止。下面是已核实的锚点。

- **锚点提交：`0848ae16a1f99bc1360d285c23df3bfdf63567fe`**（FongMi/TV，`fongmi` 分支）
  - 日期：2026-01-28T08:38:14Z；作者 FongMi（b8892778@gmail.com）；信息 `Update yt lib`
  - 父提交：`65b4f8074c14`（5.1.5 / 515）
  - 该提交只改 2 个文件、8 行：`app/build.gradle` 里 versionCode 515→516、
    versionName 5.1.5→**5.1.6**，NewPipeExtractor v0.25.0→v0.25.1；
    根 `build.gradle` 里 media3Version 1.9.0→1.9.1
  - 该提交的 `app/build.gradle`：compileSdk `release(36) { minorApiLevel = 1 }`、
    minSdk **24**、targetSdk 28、versionCode **516**、versionName **"5.1.6"**，
    flavor 有 leanback / mobile × arm64_v8a / armeabi_v7a，
    `minifyEnabled true`、`shrinkResources true`（与 APK 的 R8 混淆一致）
- **5.1.6 版本窗口**：从 `0848ae16a1f9`（2026-01-28）到 `883dccd0a474`
  （2026-02-01，`Fix bug`，仍为 5.1.6）；2026-02-02 的 `86b9ab7c116e`
  （`Update build.gradle`）升到 5.1.7/517，2026-02-08 的 `a2589b497e4a`
  升到 5.1.8/518
- **与 Release 仓库 changelog 的对应**：FongMi/Release 提交 `8d92486ed77e`
  （2026-01-28T08:56:46Z，`Update to 5.1.6`，仅改 RELEASE.md）比 TV 的
  版本提升提交晚 18 分钟，内容“電視版 5.1.6 / 手機版 5.1.6：更新 yt 組件”，
  与 `Update yt lib`（NewPipeExtractor + media3 升级）一致
- **该提交的源码树**（1115 个文件）：`HomeActivity` 在 leanback 与 mobile
  两个 flavor 下都有；`DownloadActivity`、`MangaActivity`、
  `activity_download.xml`、`activity_manga.xml` **均不在上游 5.1.6 树里**——
  证实这两个 Activity 是 OKTV 分支自己加的，不是 5.1.6 时代的上游功能
- **APK 与上游 5.1.6 的已确认差异**：
  - 应用名：APK 是 `OKTV`，上游 5.1.6 是 `TV`
  - minSdk：APK 是 23，上游 5.1.6 是 24（分支把 minSdk 降回了 23）
  - 上游 5.1.6 的 `forcetech` 模块已含 `com.gsoft.mitv.MainActivity` 与
    `libmitv.so`；`forcetech`、`jianpian`、`zlive` 目录在上游 5.1.6 树里
    已存在（`pyramid`、`youtube` 目录在上游 5.1.6 树里没有，是 okcaptain
    分支或 OKTV 分支自己的东西）
  - 上游 5.1.6 的 main manifest 里没有 CAMERA、DLNA、P2PService
    （待查 flavor manifest；APK 里有，来源待确认）
- **下一步**：以 `0848ae16a1f9` 为基准，把 FongMi/TV 该提交的源码作为
  5.1.6 时代上游源码恢复的起点，再把 APK 独有的改动（OKTV 应用名、
  minSdk 23、DownloadActivity、MangaActivity 等）接回来。不要再从 5.9.3
  倒推 5.1.6。

### 早期搜索记录（已失效的“未找到”结论，保留备查）

- GitHub API：`/repos/FongMi/TV/tags` 0 个；`/releases` 0 个；分支只有 `fongmi`。
- GitHub commit search：`repo:FongMi/TV 5.1.6` 返回 3 条，均为误命中
  （5.6.1、1.6.5、1.5.6）；`Bump app version to 5.1.6`、`516`、
  `versionCode 516`、`Update to 5.1.6` 均返回 0 条。
- GitHub API 分页扫描改动 `app/build.gradle` 的提交：第 1–12 页，
  共 1200 个提交，回溯到 2023-05-23，未发现 `Bump app version to 5.1.6`。
  在该扫描里找到的“版本提升”提交只有 18 条，最早是 5.5.9
  （`403c67730145`，2026-08-05），其后是 5.6.1（`11654b066e19`，2026-08-09），
  再往前没有“版本提升”提交信息——说明 2026-08 之前版本号不是用这种
  提交信息维护的，或定义在别处。
- 本地 full-history `git log -S '5.1.6'` / `-S '516'` 搜索：
  在 `--filter=blob:none` 克隆上运行超过 3 分钟无输出，已终止，
  未得出结论。**不要把这次未完成的搜索当作“已证明不存在”。**

### FongMi 名下其他仓库的 5.1.6 搜索（2026-12-08）

- API `GET /users/FongMi/repos?per_page=100`：共 26 个公开仓库
  （AutoClick、bdj-runtime、BeiDou-ijl15、Box、Brita、Calculator、
  CatVodSpider、chicory、Cosmic、FFmpeg、FongMi、Launcher、libplacebo、
  media、mpv、mpv-android、nodejs-mobile、Painter、PainterObject、
  python-android、quickjs、quickjs-wrapper、Release、Scan、TV、Xiaomi-Tools），
  无归档仓库。
- 有 tag 的仓库只有 8 个：chicory（32）、Cosmic（64）、FFmpeg（100+）、
  nodejs-mobile（100+）、python-android（2）、quickjs（1）、
  quickjs-wrapper（1）、Release（42）。**没有任何一个仓库有名为 `5.1.6` 的 tag。**
  FFmpeg 的 `n5.1.x` 是 FFmpeg 5.1 的发布 tag，与 TV 5.1.6 无关。
- 有 release 的只有 Release 仓库 4 个（5.9.3、5.9.2、5.9.1、module）；
  TV、CatVodSpider、media、FongMi、Launcher、Scan 均为 0 个 release。
- 分支：TV 只有 `fongmi`；CatVodSpider 只有 `main`；Release 只有 `fongmi`；
  media 有 8 个（main、release 及 6 个 media3-mkv-* 分支，均为 Media3 MKV
  的 fork 分支，与 TV 源码无关）。
- commit search `5.1.6 user:FongMi`：共 5 条，唯一有关的是 FongMi/Release
  的 `8d92486ed77e`（2026-01-28，见上文锚点）；其余为 5.6.1、1.6.5、1.5.6
  误命中。Release 仓库的 tag 从 5.6.5 开始（42 个），没有 5.1.6 的 tag。

### okjack 5.1.6 分支 fork 搜索（2026-12-08）

- **结论：未找到从 okjack 的 5.1.6 分支 fork 过去的仓库。**
- OKJack 用户本人：login OKJack，id 52304969，2019-06-28 创建，
  public_repos 0，public_gists 0，followers 0；`/users/OKJack/repos` 为空。
- FongMi/TV 的 forks：共 3165 个，本次只查了按 stars 排序的前 200 个
  （其余约 2965 个未扫描）。名字/描述含 ok 的 fork：
  okcaptain/TV（87 stars，见下）、mokudong/FongMiTV（2 stars，
  有一个字面叫 `okjack` 的分支，但版本是 2.5.8，不是 5.1.6；
  其 fongmi 分支是 5.1.8/518，是本次查到的最接近 5.1.6 的 fork 版本，
  但该仓库对 5.1.6 的 commit search 为 0 条）、WoKee/TV、slasjh/FongMI-TV
  （2.5.8）、littleXant/TV（2.7.4）、haihai1992/OKTV（5.8.3/583）、
  Ls-hue1994/OKTV（2.5.8）。
- GitHub search `OKTV`（83 条仓库；`OKTV fork:true` 158 条）、`OKTV TV`
  （9 条）、`okjack`（2 条：okcaptain/okjack-ffmpeg、okjacky1/okjacky，
  均与 TV 无关）：没有从 okjack fork 过去的 5.1.6 源码仓库。
  `SYLONG7708/TV`（“Recovered OKTV source”，不是 fork，无 app/build.gradle）
  与 `catvods/fmapp-replica`（clean-room 重写，不是 fork）都不是
  okjack 的 fork，未验证其与 APK 的对应关系，不采用。
- okcaptain/TV 不是 okjack 的 5.1.6 fork（版本 2.5.8，见下）。

### okcaptain/TV 核查（2026-12-08）：定格在 2.5.8 的早期 OKTV 分支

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

## 骨架文件来源表

| 骨架里的文件 | 来源 |
|---|---|
| `app/src/main/AndroidManifest.xml` | apktool 解码的 5.1.6 manifest（`apktool-decoded/AndroidManifest.xml`） |
| `app/src/main/res/` | apktool 解码的 res/，161 个目录，主 strings.xml 524 条 |
| `app/src/main/assets/` | APK assets 原样（16M），含 Chaquopy、js/lib/*、libmitv.so |
| `app/src/main/jniLibs/arm64-v8a/*.so` | APK `lib/arm64-v8a/` 原样，23 个 `.so`，54M |
| `LICENSE.md` | FongMi/TV 的 GPL-3.0 LICENSE.md 原文复制 |
| `app/build.gradle`、`settings.gradle`、`gradle/libs.versions.toml` | 新写骨架，SDK 按 5.1.6 固定，依赖未固定 |
| `app/src/main/java/` | 12 个核心 Activity 骨架/桩文件（2026-12-08，JADX 类清单为准，方法体 TODO，见 `CORE-ACTIVITIES.md`）；其余源码待按锚点提交 `0848ae16a1f9` 恢复 |
| `DIFF-5.1.6-vs-5.9.3.md` | 本次抽查 + 只读对比生成 |

## 第三方库许可说明

`assets/` 和 `jniLibs/` 里的第三方内容保留其原有许可：

- ijkplayer / FFmpeg、Thunder SDK、Chaquopy、QuickJS、Media3、Cronet、
  Glide、OkHttp、jsoup、EventBus、customactivityoncrash、ZXing 等，
  各自的许可证以其上游为准，本仓库不改变它们的许可。
- `assets/js/lib/` 里的 cat.js、spider.js、cheerio、crypto-js、gbk.js、
  http.js、similarity.js 来自 CatVodSpider / CatVod 生态，按上游许可使用。
