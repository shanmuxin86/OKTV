# Pro 专业版 5.2.1 多包核对

核对日期：2026-12-08。方法：py7zr 解压 → REA `inspect-android-package` / `inspect-apk-signature`（均 exit 0）→ apktool 3.0.3 解码 manifest/资源 → 与标准版 5.1.6（见 `APK-VARIANTS-5.1.6.md`）逐项对比 → 上游 FongMi/TV 按日期取提交、直接读当时 `app/build.gradle` 的 versionName。

> **先说最重要的发现**：pro 版 3 个不同的 APK（手机版、电视 64 位、电视 32 位）确实都是 **5.2.1 / versionCode 521**，比标准版 5.1.6 新；但它们**不是原作者签名的原包**——包名被改成 `com.layaboxhmhz.gamehmhz.okys`，签名换成另一张 **CN=sj** 的证书；手机版里还塞进了 6 家广告 SDK（穿山甲、快手、腾讯优量汇、百度、Sigmob、倍孜）和加固/防篡改文件，电视版则没有广告 SDK。也就是说 pro 版是一个**第三方渠道再包装（repack）**，内嵌的 OKTV 代码仍是 `com.fongmi.android.tv.*`，主界面仍是 HomeActivity。把它当起点可以，但要先想清楚怎么处理包名、签名和广告 SDK（见第 6 节）。

## 1. 收到的文件

| 上传文件 | 大小 | SHA256 | 解压后内容 |
|---|---|---|---|
| `Pro_5.2.1_7_sjgm.txt` | 86 字节 | `7dbdc62c…` | 更新日志（见 1.1） |
| `OK__Pro-___-5.2.1_8_c623.7z` | 68M | `7f5fe30c…` | `OK影视Pro-手机版-5.2.1.apk`（141M） |
| `OK__Pro-___-5.2.1_-_____10_zfgk.7z` | 68M | `d27f4b34…` | `OK影视Pro-手机版-5.2.1 - 模拟器.apk`（141M） |
| `OK__Pro-___-64_-5.2.1_11_n13t.7z` | 61M | `75d81c1e…` | `OK影视Pro-电视版-64位-5.2.1.apk`（136M） |
| `OK__Pro-___-32_-5.2.1_12_wrht.7z`（后补） | 63M | `f1358336…` | `OK影视Pro-电视版-32位-5.2.1.apk`（132M） |

- 文件名里的中文在上传中被替换成下划线，无法从文件名还原原始中文名；flavor 是从解压后的 APK 文件名和包内容判断的。
- 解压工具：本机原先没有 7z，用 `pip install --break-system-packages py7zr` 装好后解压。解压位置：`~/workspace/rea-apk/pro/` 下的 `pro-mobile/`、`pro-mobile-emulator/`、`pro-leanback-arm64/`、`pro-leanback-armeabi/`，原始 7z 未动，解压出的 APK 未覆盖标准版文件。
- apktool 解码时中文 APK 文件名会报 `was not found`，先复制成 ASCII 名（`pro-mobile.apk` / `pro-leanback.apk` / `pro-leanback32.apk`）再解码，内容不变。

### 1.1 更新日志 txt：与标准版 5.1.6 的 txt 是同一份

`Pro_5.2.1_7_sjgm.txt` 与标准版的 `___5.1.6_0_tv0j.txt` **SHA256 完全相同**（`7dbdc62c8d3503679b84f84317b82f658b876b6bb6e4e9b2d81245bab785249c`），内容都是：

> 本次更新日志：[Exo] 支持m2ts、ts支持bdmv；[App] BUG修复

结论：这份日志被复用了，**不能用来证明 pro 5.2.1 改了什么**。真正的 5.2.1 改动见上游 changelog（第 5 节）：支持 rmvb、优化 hls drm、优化 srt 解析。

## 2. 每个 pro 包的核对结果

### 2.1 手机版（pro-mobile）

| 项 | 值 |
|---|---|
| 7z / APK 文件 | `OK__Pro-___-5.2.1_8_c623.7z` → `OK影视Pro-手机版-5.2.1.apk` |
| 大小 / SHA256 | 147,828,985 字节 / `43bb688c90515d79c321366c200976c3727a4290fab9be0c930e1b4e5bd2b406` |
| 包名 | **`com.layaboxhmhz.gamehmhz.okys`**（不是 `com.fongmi.android.tv`） |
| 版本 | **5.2.1 / 521**，minSdk 23，targetSdk 28，compileSdk 36 |
| 应用名 | OKTV |
| 主 Activity | `com.fongmi.android.tv.ui.activity.HomeActivity`（MAIN + LAUNCHER） |
| 类数 / 资源数 | **23,086** / 3,297（含 9 个 dex，总计 65,031,540 字节） |
| 组件 | **194**：Activity 140 / Service 30 / Provider 17 / Receiver 6 / activity-alias 1 |
| 权限 | **30**（见 2.4） |
| lib | 仅 arm64-v8a，**41 个 .so** |
| strings / values 目录 | 946 条 / 126 个 |
| 签名 | **CN=sj**，指纹 `8f587eaae706b2bb9d812009573c72a8ab07be06c17df164d72cdea1bd82f7f0`，序列号 `594D0000000000D255B1`，2024-06-27 至 2049-06-28，RSA，v1+v2 present 且 v2 digest 匹配，v3 absent |
| 证据 | `~/workspace/rea-apk/pro/pro-mobile/`（package.json、signature.json、resources.json、manifest.xml、apktool-decoded/） |

### 2.2 手机版-模拟器（pro-mobile-emulator）：与手机版是同一个文件

- 7z：`OK__Pro-___-5.2.1_-_____10_zfgk.7z` → `OK影视Pro-手机版-5.2.1 - 模拟器.apk`
- 解压出的 APK 与 2.1 的手机版 **SHA256 完全相同**（`43bb688c…`），大小、ZIP 条目一致。
- 结论：**“模拟器版”只是换了个文件名，没有单独的模拟器构建**，不要当成第 4 个不同版本。两个 7z 文件本身的哈希不同，只是 7z 封装元数据的差异。

### 2.3 电视 64 位版（pro-leanback-arm64）

| 项 | 值 |
|---|---|
| 7z / APK 文件 | `OK__Pro-___-64_-5.2.1_11_n13t.7z` → `OK影视Pro-电视版-64位-5.2.1.apk` |
| 大小 / SHA256 | 141,965,899 字节 / `d112004a21cc01b5ca758b795385ddf46c8ece94ae09773c60026409f2e0e3de` |
| 包名 | **`com.layaboxhmhz.gamehmhz.okys`** |
| 版本 | **5.2.1 / 521**，minSdk 23，targetSdk 28，compileSdk 36 |
| 应用名 | OKTV |
| 主 Activity | `com.fongmi.android.tv.ui.activity.HomeActivity`（MAIN + LAUNCHER + **LEANBACK_LAUNCHER**） |
| 类数 / 资源数 | **9,150** / 1,779（含 6 个 dex，总计 26,498,464 字节） |
| 组件 | **38**：Activity 18 / Service 12 / Provider 4 / Receiver 4 |
| 权限 | **16**（与标准 leanback 相同） |
| lib | 仅 arm64-v8a，**28 个 .so** |
| strings / values 目录 | 527 条 / 118 个 |
| 签名 | **CN=sj**，与手机版同一张证书（指纹 `8f587eaa…`），v1+v2 present，v3 absent |
| 证据 | `~/workspace/rea-apk/pro/pro-leanback-arm64/` |

### 2.4 电视 32 位版（pro-leanback-armeabi，后补）

| 项 | 值 |
|---|---|
| 7z / APK 文件 | `OK__Pro-___-32_-5.2.1_12_wrht.7z` → `OK影视Pro-电视版-32位-5.2.1.apk` |
| 大小 / SHA256 | 137,940,406 字节 / `133cb1bce10e1343a6ec036eb08f28bf8d2c880dd80dda399fad136c6b50b105` |
| 包名 | **`com.layaboxhmhz.gamehmhz.okys`** |
| 版本 | **5.2.1 / 521**，minSdk 23，targetSdk 28，compileSdk 36 |
| 应用名 | OKTV |
| 主 Activity | `com.fongmi.android.tv.ui.activity.HomeActivity`（MAIN + LAUNCHER + LEANBACK_LAUNCHER） |
| 类数 / 资源数 | **9,150** / 1,790（含 6 个 dex，总计 26,483,084 字节） |
| 组件 | **38**：Activity 18 / Service 12 / Provider 4 / Receiver 4 |
| 权限 | **16**（与电视 64 位版完全相同） |
| lib | 仅 armeabi-v7a，**39 个 .so** |
| strings / values 目录 | 527 条 / 118 个 |
| 签名 | **CN=sj**，与手机版、电视 64 位版同一张证书，v1+v2 present，v3 absent |
| 证据 | `~/workspace/rea-apk/pro/pro-leanback-armeabi/` |

与电视 64 位版的对比：**同一代码、不同架构**。类数、组件、权限、应用名、主 Activity、strings 全部相同；manifest 只有一处不同——32 位版的投屏 action 是 `com.layaboxhmhz.gamehmhz.okys.cast`，64 位版是 `com.fongmi.android.tv.cast`（再包装时改包名改得不一致，见 3.3）；lib 方面 32 位版多 11 个 .so（libcore、libjnidispatch、libmitv、libp2p～libp9p），与标准版“32 位版 lib 更多”的规律一致。

## 3. pro 版的再包装特征（三个包都一样）

### 3.1 包名和签名都被换了

- 包名：`com.fongmi.android.tv` → **`com.layaboxhmhz.gamehmhz.okys`**（LayaBox 的包名前缀；但 dex 里**没有任何** `com/layabox` 的类，说明 layabox 只是 applicationId，没有 layabox 代码）。
- 签名：标准版是 **CN=FongMi**（指纹 `7223de1a…5110a1`，2022-07-31 至 2047-07-25）；pro 版三个包都是 **CN=sj**（指纹 `8f587eaa…82f7f0`，2024-06-27 至 2049-06-28），v1+v2，v2 digest 各自匹配。
- 内嵌的 OKTV 代码仍是 `com.fongmi.android.tv.*` 类名和组件名（见 3.2），只是外层包名被改了——这是典型的渠道/游戏壳再包装，不是原作者的原包。

### 3.2 手机版：塞进了 6 家广告 SDK + 加固

手机版 140 个 Activity 里只有 12 个是 fongmi 的（标准手机版的 12 个全在：Home、Search、File、Folder、History、Download、Keep、Live、Scan、Video、Manga、Crash），其余 128 个全是广告 SDK 的：

- **穿山甲/字节**（`com.bytedance.sdk.openadsdk`、Pangle、`com.byted.live.lite` 抖音直播 lite）：dex 里约 7,238 个不同描述符
- **快手**（`com.kwad.sdk`、`com.kwai.auth`）：约 8,148 个
- **腾讯优量汇**（`com.qq.e.ads`）：约 176 个
- **百度**（`com.baidu.mobads`）：约 370 个
- **Sigmob**：约 1,268 个；**倍孜**（`com.beizi.ad`）：约 889 个；**Windmill**：约 990 个
- 另有 `com.journeyapps.barcodescanner.CaptureActivity`（扫码，标准手机版也有）

服务 30 个（12 个 TV 相关 + 18 个广告下载服务），Provider 17 个（大多是各家广告 SDK 的 FileProvider），权限 30 个——在标准手机版 17 个的基础上多出 READ_PHONE_STATE、CHANGE_WIFI_STATE、CHANGE_NETWORK_STATE、QUERY_ALL_PACKAGES、REORDER_TASKS、VIBRATE、BLUETOOTH、SET_WALLPAPER、GET_TASKS，以及 `TT_PANGOLIN`、`KW_SDK_BROADCAST`、`SupplementaryDID.ACCESS` 等广告 SDK 权限。

加固/防篡改痕迹（三个 pro 包都有）：`assets/protected_by_np/`（ApkControlFlowConfusion、ApkVmProtect 配置）、`libnpprotect.so`、`libnpvmp.so`，以及 **`libokpro.so`**（“okpro”应是 pro 版自带库）。

### 3.3 电视版：没有广告 SDK，但仍是再包装

- 电视 64/32 位的 18 个 Activity 与标准 leanback **完全相同、顺序都一样**（Home、Cast、Vod、Live、Video、History、Keep、Push、Search、Collect、File、Setting×5、Crash、DefaultErrorActivity）；组件、权限也与标准 leanback 完全相同。
- dex 里广告 SDK 描述符为 **0**（bytedance/kwad/baidu/qq/sigmob/beizi/windmill 全部为 0），没有广告 Activity/Service/Provider。
- 但包名和签名同样被换成 layabox/CN=sj，也有 `libokpro.so`、`libnpprotect.so`、`libnpvmp.so` 和 `protected_by_np` 文件。
- 一个再包装不一致的小证据：电视 32 位版 manifest 里的投屏 action 是 `com.layaboxhmhz.gamehmhz.okys.cast`，电视 64 位版却是 `com.fongmi.android.tv.cast`——改包名时漏改/多改了一处。

## 4. 总对比表

| 包 | 大小 | SHA256 前 8 位 | 包名 | 版本 | 类数 | 组件 A/S/R/P | 权限 | DEX 合计 | lib |
|---|---|---|---|---|---|---|---|---|---|
| pro 手机版（+模拟器，同文件） | 147,828,985 | `43bb688c…` | `com.layaboxhmhz.gamehmhz.okys` | 5.2.1/521 | 23,086 | 140/30/6/17 = 194 | 30 | 65,031,540 | arm64-v8a / 41 |
| pro 电视 64 位 | 141,965,899 | `d112004a…` | `com.layaboxhmhz.gamehmhz.okys` | 5.2.1/521 | 9,150 | 18/12/4/4 = 38 | 16 | 26,498,464 | arm64-v8a / 28 |
| pro 电视 32 位 | 137,940,406 | `133cb1bc…` | `com.layaboxhmhz.gamehmhz.okys` | 5.2.1/521 | 9,150 | 18/12/4/4 = 38 | 16 | 26,483,084 | armeabi-v7a / 39 |
| 标准手机 64 位 | 81,414,523 | `76fdb7ed…` | `com.fongmi.android.tv` | 5.1.6/516 | 8,636 | 14/14/4/3 = 35 | 17 | 11,413,840 | arm64-v8a / 23 |
| 标准手机 32 位 | 82,202,735 | `d54b917e…` | `com.fongmi.android.tv` | 5.1.6/516 | 8,636 | 14/14/4/3 = 35 | 17 | 11,413,884 | armeabi-v7a / 34 |
| 标准电视 64 位 | 85,666,249 | `72f3c129…` | `com.fongmi.android.tv` | 5.1.6/516 | 8,682 | 18/12/4/4 = 38 | 16 | 11,602,752 | arm64-v8a / 21 |
| 标准电视 32 位 | 86,782,075 | `f61b88ee…` | `com.fongmi.android.tv` | 5.1.6/516 | 8,682 | 18/12/4/4 = 38 | 16 | 11,602,796 | armeabi-v7a / 32 |
| 标准海信版 | 86,782,066 | `0d184564…` | `com.hisen.android.tv` | 5.1.6/516 | 8,682 | 18/12/4/4 = 38 | 16 | 11,598,680 | armeabi-v7a / 32 |

全部：minSdk 23、targetSdk 28、compileSdk 36、应用名 OKTV。

## 5. pro 与标准版的差异（除去再包装）

### 5.1 strings：pro 是标准版的严格超集

- 手机版：pro 946 条，标准版 524 条——**标准版的 524 个 key 全在，pro 多 422 个**（基本是广告 SDK 的字符串），一个都没少。
- 电视版：pro 527 条，标准版 509 条——**标准版的 509 个 key 全在，pro 多 18 个**，其中值得注意的是 VLC 相关（`player_vlc_audio_digital_output`、`build_libvlc_revision`）、WebDAV 备份（`dialog_backup_webdav_*`、`setting_backup_webdav`）、弹幕搜索（`play_danmu_search`）、MPV 配置（`player_mpv_conf`）——这些是 5.1.6 → 5.2.1 期间上游加的功能，不是广告。

### 5.2 播放器与原生库

- 电视版 pro 新增 **`libvlc.so` / `libvlcjni.so`**（VLC 播放器），标准电视版没有；同时新增 `libc++_shared.so`、`libgojni.so`。
- 手机版 pro 新增 **`libmpvplayer.so`**（MPV 播放器），标准手机版没有；另有广告 SDK 的原生库（`libpangleflipped.so`、`libPglbizssdk_ml.so`、`libttmplayer_lite.so`、`libsgcore.so` 等）和迅雷库 `libxl_thunder_sdk.so`（标准版两个 flavor 都有）。
- 三个 pro 包都新增 `libokpro.so`、`libnpprotect.so`、`libnpvmp.so`（加固/防篡改，见 3.2）。

### 5.3 assets：pro 只增不减

- 手机版 pro 的 assets 包含标准手机版的全部内容，新增 Anime4K 的 glsl、广告 SDK 的 jar（`bdxadsdk.jar`、`gdt_plugin/gdtadv2.jar`）、`saio_res/` 图片、`protected_by_np/` 加固文件等。
- 电视版 pro 的 assets 包含标准电视版的全部内容，新增 VLC 的 lua 脚本（`assets/lua/` 全套）、`hrtfs/`、加固文件等。

### 5.4 上游 5.2.1 锚点（已核实）

- **提交：`415a96c1bb61889146d2841d3eda2dc99f91bc34`**（FongMi/TV，`fongmi` 分支），2026-02-26T05:44:42Z，提交信息 `Update build.gradle`（和 5.1.6 一样，信息里不含版本号）。
- 改动：只改 `app/build.gradle`，versionCode 520→**521**、versionName 5.2.0→**5.2.1**；minSdk 24、targetSdk 28。父提交 `d3f5fc8`（5.2.0）。
- **5.2.1 版本窗口：2026-02-26 至 2026-02-27**——2026-02-27T10:07:47Z 的 `9294755` 已是 5.2.2，同日 11:23 的 `8edefa8` 是 5.2.3。
- 依赖版本（与 5.1.6 锚点对比）：AGP 8.13.2、chaquopy 17.0.0、gson 2.13.2、glide 5.0.5、okhttp 5.3.2 均相同；**media3 1.9.1 → 1.9.2** 是唯一变化。
- 上游 Release changelog：`a980c18`《Update to 5.2.1》，2026-02-26T05:51:04Z（比 TV 的版本提升提交晚约 6 分钟），电视版/手机版内容相同：**支持 rmvb、优化 hls drm、优化 srt 解析**。上一版 5.2.0 是“优化 drm 解密、修正直播 $ 处理”。
- 从 5.1.6 到 5.2.1 上游走过的版本：5.1.7（2026-02-02）→ 5.1.8（2026-02-16）→ 5.1.9（2026-02-16）→ 5.2.0（2026-02-22）→ **5.2.1（2026-02-26）**。

## 6. 起点判断：证据与建议（结论由用户定）

### 6.1 两个候选起点的对比

| 维度 | 5.1.6 标准版（手机版） | 5.2.1 pro 版（手机版 / 电视版） |
|---|---|---|
| 版本新旧 | 较旧（2026-01-28 上游锚点） | 较新（2026-02-26 上游锚点），多一个月的上游改动 |
| 是否原作者签名 | 是，CN=FongMi，与上游身份一致 | **否**，CN=sj 第三方证书；包名也被改成 layabox |
| 包名 | `com.fongmi.android.tv`（与骨架一致） | `com.layaboxhmhz.gamehmhz.okys`（需改回才能当开源起点） |
| 代码干净程度 | 干净，无广告 SDK | 手机版混入 6 家广告 SDK（约 1.9 万个广告类描述符）、加固文件；电视版干净（无广告 SDK） |
| 功能 | 5.1.6 的功能 | 多 VLC/MPV 播放器、WebDAV 备份、rmvb 支持、hls drm/srt 优化 |
| flavor 齐全度 | 手机 64/32、电视 64/32、海信版，5 个文件 | 手机 64 位（模拟器版同文件）、电视 64/32，3 个不同文件；**缺手机 32 位、缺海信版** |
| 与现有骨架的关系 | 骨架就是按它建的（manifest 逐字节一致） | 骨架要升级：版本、依赖（media3 1.9.2）、新增 Activity 之外的内容 |

### 6.2 建议（仅供用户定）

1. **如果“作者停更的最后版本”是判断标准，5.2.1 pro 更可能是终点**：它比标准版 5.1.6 新一个月，上游锚点和 changelog 都对得上；但目前没有任何文件能证明 5.2.1 就是 OKTV 分支停更的最后一个版本（上游 FongMi/TV 在 2026-03-14 已走到 5.2.8，OKTV 分支是否在 5.2.1 之后还有更新，需要用户向原作者/发布渠道确认）。
2. **不要直接拿 pro 版的 APK 当开源起点**：包名、签名、广告 SDK、加固文件都是再包装加进去的，开源重建应该以**上游 5.2.1 锚点提交 `415a96c` 的源码**为底，再叠加 OKTV 分支自己的改动（OKTV 应用名、minSdk 23、Download/Manga Activity 等），而不是把广告 SDK 也带进开源项目。
3. **电视版 pro 是相对干净的参考**：无广告 SDK、组件与标准电视版完全一致，适合用来对照 5.1.6 → 5.2.1 期间电视 flavor 的变化；手机版 pro 则需要先剥离广告 SDK 才能用。
4. **现有的 5.1.6 骨架不用推倒**：升级到 5.2.1 主要是版本、media3 依赖、新增的 VLC/MPV/WebDAV 相关内容，12 个 Activity 骨架的框架仍可用。

### 6.3 用户新定的项目方向（只记录，不实施）

- 我们自己的重建项目也要分成 **standard 标准版和 pro 专业版两个分支**。
- 签名中也要加入分支标注区分，保证稍后通过 GitHub Actions 自动打包生成的安装包可以在同一个设备上共存安装。
- **重要技术说明：仅靠签名标注本身不能让两个 APK 共存。** Android 判断“同一个应用”的依据是 applicationId（包名），不是签名；两个相同包名的 APK 无论签名是否相同、证书里写了什么备注，都不能同时安装（系统会认为是同一个应用的升级/覆盖，签名不同时还会直接报安装失败）。要实现共存，**必须让两个分支用不同的 applicationId**，例如标准版 `com.fongmi.android.tv`、pro 版 `com.fongmi.android.tv.pro`（后缀只是建议，具体由用户定）。签名方面的分支标注可以在此基础上再做，例如：同一张 CN=Shmx 证书下用不同的 key alias（`standard` / `pro`），或在证书的 OU 字段加分支备注——这只是便于区分和管理，不决定能否共存。包名、签名细节**不要擅自定死**，等用户确认后再写进构建配置。
- 最终基准结论（5.1.6 标准版还是 5.2.1 pro 版）仍由用户定。

## 7. 还缺什么

- pro 版**缺手机 32 位版和海信版**（标准版有，pro 版未上传），如果 pro 是最终起点，这两个 flavor 的 5.2.1 代码只能从手机 64 位 / 电视 32 位推断，不能直接核对。
- pro 版手机 32 位缺失，意味着无法确认 5.2.1 时代 32 位 mobile 的 lib 清单（标准版 32 位比 64 位多 11 个 .so 的规律是否延续）。
- 未做：没有全量反编译、没有构建 APK、没有改动 `~/workspace/oktv-5.1.6/` 的骨架和 Activity 文件、没有 push 到 GitHub。
