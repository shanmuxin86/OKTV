# OKTV 5.1.6 标准版安装包变体核对

> 核对日期：2026-12-08
> 范围：原作者分享的标准版 5.1.6 安装包（手机版 / 电视版 / 海信版）+ 1 份更新日志。
> **结论未定：最终基准要等 pro 专业版到齐后再定。** 本文件只记录标准版的核对结果，不下最终基准结论。
> 未动源码恢复，未构建 APK，未 push 到 GitHub。

## 0. 作者发布结构（用户说明，2026-12-08）

- 分 **标准版** 和 **pro 专业版** 两种；pro 版尚未上传。
- 标准版又分 **手机版（mobile）** 64 位和 32 位，**电视版（leanback）** 64 位和 32 位。
- 针对国产海信电视的特殊性，另有 **海信电视厂家版**。
- 文件名前缀即 flavor：`mobile-` = 手机版，`leanback-` = 电视版。

## 1. 更新日志

文件：`~/workspace/user/files/___5.1.6_0_tv0j.txt`（86 字节，SHA256 `7dbdc62c8d3503679b84f84317b82f658b876b6bb6e4e9b2d81245bab785249c`）

原文全文：

```
本次更新日志：

* [Exo]
* 支持m2ts
* ts支持bdmv

* [App]
* BUG修复
```

与上游 FongMi/Release 的 5.1.6 changelog 对照：

- FongMi/Release 提交 `8d92486ed77e`（2026-01-28T08:56:46Z，`Update to 5.1.6`，仅改 `RELEASE.md`）：
  - 电视版 5.1.6：更新 yt 组件
  - 手机版 5.1.6：更新 yt 组件
- **两者不一致。** 本次 txt 只写 Exo（m2ts / ts 支持 bdmv）和 BUG 修复，完全没提 yt 组件更新。
- 判断：这份日志**不是**上游 FongMi/Release 的 5.1.6 日志，疑似 OKTV 分支自己的发布日志；或者它对应的是 OKTV 分支在 5.1.6 基础上的某次自有改动。仅凭日志无法断定它对应哪个 flavor（txt 未注明 mobile / leanback / 海信），**留待 pro 版到齐后与各包内容再对照**。不要把这份日志当成上游 5.1.6 的官方 changelog。

## 2. 各包核对表

共同点（除海信版包名外，全部 5 个 APK 均相同）：

- 版本：**5.1.6 / versionCode 516**；minSdk **23**、targetSdk **28**、compileSdk **36**
  （compileSdk 36 见解码 manifest 的 `android:compileSdkVersion="36"`；mobile-armeabi 的 apktool.yml 未记录该字段，但其 manifest 与 mobile-arm64 的 manifest 逐字节相同。）
- 应用名：**OKTV**
- 签名证书：**同一张**，CN=FongMi（自签名，issuer 亦 CN=FongMi），序列号 `0EB611B6`，RSA，
  证书 SHA256 指纹 `7223de1aae9e09110a3007c980af081b1609a3fec5bbbdfa7d9cedb3525110a1`，
  有效期 2022-07-31T02:30:50Z ～ 2047-07-25T02:30:50Z；v1 present、v2 present 且 digest 与各自 APK 匹配。
  （REA 声明：仅结构检查，未做密码学校验。v2 digest 是各 APK 自身内容的摘要，各包 digest 值不同是正常的，不能拿 digest 值跨包比较。）
- 主 Activity 均为 `HomeActivity`（包名前缀不同而已，见下）。

### 2.1 最初 APK（基准参照物）—— mobile arm64-v8a

| 项 | 值 |
|---|---|
| 文件 | `OK__-___v5.16-arm64_v8a_0_697w.apk` |
| 大小 / ZIP 条目 | 81,414,523 字节 / 1678 |
| SHA256 | `76fdb7edfc46cab43a3d6ead66822f97be2e6b06cf15e5bf200395360d372d17` |
| 包名 | `com.fongmi.android.tv` |
| 版本 / SDK | 5.1.6 / 516；minSdk 23、targetSdk 28、compileSdk 36 |
| 类数 | 8636 |
| 组件 | 35（Activity 14 / Service 14 / Receiver 4 / Provider 3） |
| 权限 | 17（含 CAMERA、USE_BIOMETRIC、USE_FINGERPRINT；无 RECORD_AUDIO、RECEIVE_BOOT_COMPLETED） |
| 主 Activity | `com.fongmi.android.tv.ui.activity.HomeActivity`（MAIN + LAUNCHER，无 LEANBACK_LAUNCHER） |
| DEX | classes.dex 9,514,388 / classes2.dex 689,240 / classes3.dex 1,210,212（合计 11,413,840） |
| lib | 仅 arm64-v8a，23 个 .so |
| strings 主表 | 524 条 |
| 证据 | `~/workspace/rea-apk/apk-package.json`、`apk-signature.json`、`apk-resources.json`、`apk-manifest.xml` |

### 2.2 mobile-arm64_v8a-5.1.6 —— 与最初 APK 同文件（重复上传）

| 项 | 值 |
|---|---|
| 文件 | `mobile-arm64_v8a-5.1.6_1_2waj.apk`（上传列表里出现两次，是同一文件，不是两个版本） |
| 大小 / ZIP 条目 | 81,414,523 字节 / 1678 |
| SHA256 | `76fdb7edfc46cab43a3d6ead66822f97be2e6b06cf15e5bf200395360d372d17` —— **与最初 APK 完全相同** |
| DEX | 9,514,388 / 689,240 / 1,210,212，与最初 APK 逐项相同 |
| 结论 | **同一文件重复上传，未重复全量分析**，分析结果沿用最初 APK 的证据 |
| 证据 | `~/workspace/rea-apk/variants/mobile-arm64_duplicate/NOTE.md` |

### 2.3 mobile-armeabi_v7a-5.1.6 —— 手机 32 位版（本次补齐，之前记录的缺失项）

| 项 | 值 |
|---|---|
| 文件 | `mobile-armeabi_v7a-5.1.6_6_1kva.apk` |
| 大小 / ZIP 条目 | 82,202,735 字节 / 1689 |
| SHA256 | `d54b917ecfff10fd8d4a1959a95df1cdcf8e43cae8d3e96cb546d3f84c9e1148` |
| 包名 | `com.fongmi.android.tv` |
| 版本 / SDK | 5.1.6 / 516；minSdk 23、targetSdk 28 |
| 类数 | **8636**（与 mobile-arm64 相同） |
| 组件 | **35**（Activity 14 / Service 14 / Receiver 4 / Provider 3，与 mobile-arm64 数量完全相同） |
| 权限 | **17**（与 mobile-arm64 完全相同，含 CAMERA、USE_BIOMETRIC、USE_FINGERPRINT） |
| 主 Activity | `com.fongmi.android.tv.ui.activity.HomeActivity`（MAIN + LAUNCHER，exported，`fullUser`；manifest 出现 0 次 LEANBACK_LAUNCHER，是手机版） |
| DEX | classes.dex 9,514,432 / classes2.dex 689,240 / classes3.dex 1,210,212 |
| lib | 仅 armeabi-v7a，**34 个 .so** |
| strings 主表 | 524 条 |
| 签名 | CN=FongMi，指纹同上；v1 + v2 present，v2 digest `3b03a7d3…fe6fba7` matches_apk=true；v3 / v3.1 absent |
| 证据 | `~/workspace/rea-apk/variants/mobile-armeabi_v7a/`（package.json、signature.json、manifest.xml、apktool-decoded/） |

**与 mobile-arm64 的对比结论：Java/Kotlin 代码层面是同一代码。**

- 包名、版本、SDK、类数、35 个组件（含名称）、17 个权限全部相同；AndroidManifest.xml 逐字节相同；
  三 DEX 的类描述符集合 11,905 个零差异；字符串集合除 APK 文件名与 R8 元数据外零差异；
  classes2.dex 逐字节相同；classes3.dex 仅差 R8 `pg-map-id`（`d6926d9` vs `7a8ac46`）与 DEX 头校验和；
  classes.dex 大小仅差 44 字节（9,514,432 vs 9,514,388），差异集中在后部，是同一源码经两次独立 R8 编译导致布局/索引不同，不是代码内容不同。
- **超出“只是换架构”的差异：32 位版 lib/ 多出 11 个 arm64 版 lib/ 完全没有的 .so**——
  `libcore.so`、`libjnidispatch.so`（JNA）、`libmitv.so`、`libp2p.so`～`libp9p.so`（forcetech P2P，8 个）。
  两包 manifest 都声明了 P2PService～P9PService 与 mitv MainActivity，但 arm64 包的 lib/ 里没有对应的 .so
  （`libmitv.so` 只存在于两包共有的 `assets/` 中）。即 32 位版在 native 层实际多带了 forcetech P2P 与 mitv/JNA 相关库，
  64 位版没有——这是除架构外的真实内容差异，基线决策时应知晓。ZIP 条目差 11 条，恰好等于多出的 11 个 .so。

### 2.4 leanback-arm64_v8a-5.1.6 —— 电视 64 位版

| 项 | 值 |
|---|---|
| 文件 | `leanback-arm64_v8a-5.1.6_2_5m6r.apk` |
| 大小 / ZIP 条目 | 85,666,249 字节 / 1713 |
| SHA256 | `72f3c12935852d35f4eeb28534e6a4e2d0bf29ac481c75f8383dd753b1d120e1` |
| 包名 | `com.fongmi.android.tv` |
| 版本 / SDK | 5.1.6 / 516；minSdk 23、targetSdk 28、compileSdk 36 |
| 类数 | **8682**（+46） |
| 组件 | **38**（Activity 18 / Service 12 / Receiver 4 / Provider 4） |
| 权限 | **16** |
| 主 Activity | `com.fongmi.android.tv.ui.activity.HomeActivity`（exported，`sensorLandscape`；intent-filter 同时含 MAIN + LAUNCHER + **LEANBACK_LAUNCHER**，另有 SEND / VIEW-BROWSABLE） |
| Leanback 特性 | `<uses-feature android.software.leanback required="false"/>`；touchscreen、microphone 均为 required=false；application 带 `android:banner="@mipmap/ic_banner"`；`appCategory="video"` |
| DEX | classes.dex 8,966,892 / classes2.dex 688,512 / classes3.dex 1,947,348（合计 11,602,752） |
| lib | 仅 arm64-v8a，**21 个 .so** |
| strings 主表 | 509 条；values-* 目录 117 个 |
| 签名 | CN=FongMi，指纹同上；v1 + v2 present，v2 digest `d77b7265…e1d5e712` matches_apk=true；v3 / v3.1 absent |
| 证据 | `~/workspace/rea-apk/variants/leanback-arm64_v8a/`（package.json、signature.json、manifest.xml、apktool-decoded/，解码 2020 个文件） |

**与最初 APK（mobile arm64）的关键差异：**

- Activity 14 → 18：新增 Cast、Vod、Push、Collect、Setting×5（Setting / SettingPlayer / SettingDanmu / SettingCustom / SettingBackup）；删去 Folder、Download、Scan、Manga、CaptureActivity（扫码）。即 **DownloadActivity、MangaActivity 在 leanback 版中不存在**。
- Service 14 → 12：删去 DLNACastService（`dlna.dmc`）和 DownloadService；DLNARendererService、PlaybackService、forcetech P2P–P9P、mitv MainActivity（仍以 service 形式声明）均保留。
- Receiver：ShortcutReceiver → BootReceiver（其余 3 个相同）。
- Provider 3 → 4：新增 Autosize `me.jessyan.autosize.InitProvider`。
- 权限 17 → 16：删去 CAMERA、USE_BIOMETRIC、USE_FINGERPRINT；新增 RECORD_AUDIO、RECEIVE_BOOT_COMPLETED。
- DEX 总量 +188,912：classes.dex −547,496，classes3.dex +737,136。
- .so 23 → 21：缺失 `libmedia_muxer.so`、`libmessage_queue.so`，其余 21 个同名。

### 2.5 leanback-armeabi_v7a-5.1.6 —— 电视 32 位版

| 项 | 值 |
|---|---|
| 文件 | `leanback-armeabi_v7a-5.1.6_3_3r0p.apk` |
| 大小 / ZIP 条目 | 86,782,075 字节 / 1724 |
| SHA256 | `f61b88eefa6dd34bb2ef13bab593af35e2af33d220c2f6b6deb9d08d285ee9ab` |
| 包名 | `com.fongmi.android.tv` |
| 版本 / SDK | 5.1.6 / 516；minSdk 23、targetSdk 28、compileSdk 36 |
| 类数 | **8682**（与 leanback-arm64 相同） |
| 组件 | **38**（Activity 18 / Service 12 / Receiver 4 / Provider 4，与 leanback-arm64 相同） |
| 权限 | **16**（与 leanback-arm64 相同：新增 RECORD_AUDIO、RECEIVE_BOOT_COMPLETED；无 CAMERA、USE_BIOMETRIC、USE_FINGERPRINT） |
| 主 Activity | `com.fongmi.android.tv.ui.activity.HomeActivity`（MAIN + LAUNCHER + LEANBACK_LAUNCHER） |
| DEX | classes.dex 8,966,936 / classes2.dex 688,512 / classes3.dex 1,947,348（合计 11,602,796） |
| lib | 仅 armeabi-v7a，**32 个 .so** |
| strings 主表 | 509 条 |
| 签名 | CN=FongMi，指纹同上；v1 + v2 present，v2 digest `3c087bc0…daceb` matches_apk=true；v3 / v3.1 absent |
| 证据 | `~/workspace/rea-apk/variants/leanback-armeabi_v7a/`（package.json、signature.json、manifest.xml、apktool-decoded/） |

**与 leanback-arm64 的对比：同一代码、不同架构。** 类数、组件、权限、应用名、主 Activity 全部相同；
DEX 几乎相同（classes.dex 仅差 44 字节，classes2/classes3 相同）；.so 清单的差异是架构所致，
32 位版多出 `libcore.so`、`libjnidispatch.so`、`libmitv.so`、`libp2p.so`～`libp9p.so`（与手机 32 位版相同的 11 个）。

### 2.6 海信版 —— `____-OK__-5.1.6_4_t5fn.apk`（文件名已确认，包名已确认）

| 项 | 值 |
|---|---|
| 文件 | `____-OK__-5.1.6_4_t5fn.apk` |
| 大小 / ZIP 条目 | 86,782,066 字节 / 1724 |
| SHA256 | `0d1845648a5971b8ff6fbf787f26485010df1e5ee964e2586a365063d739b133` |
| 包名 | **`com.hisen.android.tv`**（不是 `com.fongmi.android.tv`） |
| 版本 / SDK | 5.1.6 / 516；minSdk 23、targetSdk 28、compileSdk 36 |
| 类数 | **8682** |
| 组件 | **38**（Activity 18 / Service 12 / Receiver 4 / Provider 4，与 leanback 版相同） |
| 权限 | **16**（与 leanback 版相同，自定义权限改为 `com.hisen.android.tv.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`） |
| 主 Activity | `com.hisen.android.tv.ui.activity.HomeActivity`（MAIN + LAUNCHER + LEANBACK_LAUNCHER）——**是 leanback（TV）版** |
| DEX | classes.dex 8,971,516 / classes2.dex 688,512 / classes3.dex 1,938,652（合计 11,598,680） |
| lib | 仅 armeabi-v7a，**32 个 .so**（清单与 leanback-armeabi 完全一致） |
| strings 主表 | 509 条；values-* 目录 117 个 |
| 签名 | CN=FongMi，指纹同上；v1 + v2 + **v3 present**（其余各包 v3 均 absent），v2/v3 digest `e86fb07a…88ae2a` 均 matches_apk=true；v3.1 absent |
| 证据 | `~/workspace/rea-apk/variants/hisense-suspected/`（package.json、signature.json、manifest.xml、apktool-decoded/、ANALYSIS.md） |

**海信确认情况：**

- 文件名：磁盘上的实际文件名是纯 ASCII `____-OK__-5.1.6_4_t5fn.apk`，无任何中文字符字节；
  中文（推测为“海信-OKTV-5.1.6”）在上传过程中被替换成了下划线，**无法从文件名本身还原原文**，只能推测。
- **唯一的海信关联就是包名 `com.hisen.android.tv`**（"hisen" 为 Hisense/海信的缩写形式），出现在 manifest、全部组件名、provider authorities、自定义权限名和 DEX 类路径中。
- **除包名外，未找到任何其他海信专属特征**：在 apktool 解码树、classes.dex/classes2.dex/classes3.dex、resources.arsc 中全文检索
  `hisense`、`Hisense`、`vidaa`、`VIDAA`、`海信`（UTF-8 字节）**均为 0 命中**；
  `hisen` 在 classes.dex 出现 282 次、classes3.dex 13 次，抽查全部为 `Lcom/hisen/android/tv/...`、`Lcom/hisen/quickjs/...` 类路径，即包重命名本身。
  无品牌字符串、无 VIDAA API、无海信系统服务/权限/组件；应用名仍是 OKTV。
- **与 leanback-armeabi_v7a 的实测对比：manifest 在包名归一化（hisen↔fongmi）后完全相同**；
  res 文件数相同（1765），strings.xml 完全相同，10 个 layout 差异仅为包名前缀；
  style.css 仅 CRLF/LF 换行差异；其余 JS/chaquopy 文件只有重建级差异（build.json 仅哈希不同）。
  与 leanback-armeabi 相比，81 个条目内容不同（含 classes.dex、classes3.dex、AndroidManifest.xml、resources.arsc 及多个 .so 的哈希，
  多数 .so 大小相同但哈希不同），属于重新打包/重建级差异。
- **结论：此 APK 就是 leanback-armeabi_v7a-5.1.6 的 32 位版本，仅把包名由 `com.fongmi.android.tv` 改为 `com.hisen.android.tv`，没有其他海信定制。**
  海信电视很可能只是因为系统对包名/签名有特殊要求才需要这个改名版，而不是功能定制版。

## 3. 总对比表

| 包 | 文件大小 | SHA256（前 8 位） | 包名 | 版本 | 类数 | 组件 A/S/R/P | 权限 | DEX 合计 | lib 架构 / .so 数 | 主 Activity |
|---|---|---|---|---|---|---|---|---|---|---|
| 最初 APK / mobile-arm64（重复） | 81,414,523 | 76fdb7ed… | com.fongmi.android.tv | 5.1.6/516 | 8636 | 14/14/4/3 = 35 | 17 | 11,413,840 | arm64-v8a / 23 | HomeActivity（手机） |
| mobile-armeabi_v7a | 82,202,735 | d54b917e… | com.fongmi.android.tv | 5.1.6/516 | 8636 | 14/14/4/3 = 35 | 17 | 11,413,884 | armeabi-v7a / 34 | HomeActivity（手机） |
| leanback-arm64_v8a | 85,666,249 | 72f3c129… | com.fongmi.android.tv | 5.1.6/516 | 8682 | 18/12/4/4 = 38 | 16 | 11,602,752 | arm64-v8a / 21 | HomeActivity（TV） |
| leanback-armeabi_v7a | 86,782,075 | f61b88ee… | com.fongmi.android.tv | 5.1.6/516 | 8682 | 18/12/4/4 = 38 | 16 | 11,602,796 | armeabi-v7a / 32 | HomeActivity（TV） |
| 海信版 | 86,782,066 | 0d184564… | **com.hisen.android.tv** | 5.1.6/516 | 8682 | 18/12/4/4 = 38 | 16 | 11,598,680 | armeabi-v7a / 32 | HomeActivity（TV） |

全部 5 个包：minSdk 23、targetSdk 28、compileSdk 36、应用名 OKTV、签名证书同一张（CN=FongMi，指纹 `7223de1a…5110a1`）。

## 4. mobile 与 leanback：同一代码的不同 flavor，还是不同代码？

**是同一版本（5.1.6/516）、同一签名、同一上游锚点的两个 flavor，不是两个不同版本。**

- 相同：包名（海信版除外）、版本、SDK、签名证书、应用名、forcetech P2P–P9P 服务、mitv MainActivity（service 声明）、DLNARendererService、PlaybackService、核心 DEX 结构。
- 不同（flavor 差异，有意为之）：
  - **mobile 版**：14 Activity / 14 Service / 3 Provider，17 权限（含 CAMERA、生物识别），有 Download、Folder、Manga、Scan、CaptureActivity（扫码）、DownloadService、DLNACastService、ShortcutReceiver；无 leanback 入口。
  - **leanback 版**：18 Activity / 12 Service / 4 Provider，16 权限（无 CAMERA、生物识别；有 RECORD_AUDIO、RECEIVE_BOOT_COMPLETED），设置拆成 5 个独立 Activity，新增 Cast、Vod、Push、Collect；砍掉下载/文件夹/漫画/扫码 Activity 与服务；有 LEANBACK_LAUNCHER、banner、BootReceiver、Autosize provider。
  - 类数差 +46（8682 vs 8636），DEX3 大约 +0.74 MB，与新增的设置/Vod/Cast 等 Activity 有关。
- **架构差异（同一 flavor 内）：** 同一 flavor 的 arm64 与 armeabi-v7a 是同一代码、不同 native 库；
  但 32 位版 lib/ 额外多出 11 个 .so（libcore、libjnidispatch、libmitv、libp2p～libp9p），arm64 版 lib/ 里没有，
  这是除架构外的真实内容差异（见 2.3、2.5）。

## 5. 缺失项与待办（等 pro 版到齐后再定最终基准）

- [x] **手机 32 位版已补齐**：`mobile-armeabi_v7a-5.1.6_6_1kva.apk`（d54b917e…），2026-12-08 晚间补传，核对见 2.3。
  标准版至此齐全：mobile 64/32 位、leanback 64/32 位、海信版（leanback 32 位改包名）——共 5 个文件，其中 mobile-arm64 是重复上传，实际不同文件 4 个。
- [ ] **pro 专业版尚未上传**：用户说 pro 版稍后再传，文件超 100 MB 需压缩/分卷或网盘链接。**最终基准结论必须等 pro 版到齐、核对后再定**，
  尤其要确认：pro 版的版本/SDK/签名是否与标准版一致，pro 版相对标准版多了什么（功能/组件/权限），以及起点到底选标准版还是 pro 版。
- [ ] 更新日志 txt 与上游 5.1.6 changelog 不一致（见第 1 节），待 pro 版到齐后与各包内容再对照，确认它到底对应哪个版本/flavor。
- [ ] 海信版仅包名不同、无其他定制——若以海信版为基准，包名 `com.hisen.android.tv` 与开源项目现有的 `com.fongmi.android.tv` 不一致，
  需用户决定是否沿用；目前骨架仍以最初 APK（`com.fongmi.android.tv`）为准，未改动。
- [ ] 本次核对未动 `~/workspace/oktv-5.1.6/` 的骨架与 12 个 Activity 文件；骨架仍基于最初 APK（mobile-arm64），
  leanback 版多出的 Activity（Cast、Vod、Push、Collect、Setting×5）尚未补骨架，待基准定后再决定是否补。

## 6. 证据索引

| 包 | 证据目录 |
|---|---|
| 最初 APK / mobile-arm64 | `~/workspace/rea-apk/apk-package.json`、`apk-signature.json`、`apk-resources.json`、`apk-manifest.xml` |
| mobile-arm64（重复） | `~/workspace/rea-apk/variants/mobile-arm64_duplicate/NOTE.md` |
| mobile-armeabi_v7a | `~/workspace/rea-apk/variants/mobile-armeabi_v7a/`（package.json、signature.json、manifest.xml、apktool-decoded/） |
| leanback-arm64_v8a | `~/workspace/rea-apk/variants/leanback-arm64_v8a/`（package.json、signature.json、manifest.xml、apktool-decoded/） |
| leanback-armeabi_v7a | `~/workspace/rea-apk/variants/leanback-armeabi_v7a/`（package.json、signature.json、manifest.xml、apktool-decoded/） |
| 海信版 | `~/workspace/rea-apk/variants/hisense-suspected/`（package.json、signature.json、manifest.xml、apktool-decoded/、ANALYSIS.md） |
| 更新日志 | `~/workspace/user/files/___5.1.6_0_tv0j.txt` |
| 上游对照 | FongMi/TV 提交 `0848ae16a1f9`（2026-01-28，5.1.5→5.1.6）；FongMi/Release 提交 `8d92486ed77e`（2026-01-28，`Update to 5.1.6`） |

方法说明：每个包均用 REA CLI `inspect-android-package` 与 `inspect-apk-signature`（source `~/workspace/rea-apk/env.sh` 后运行，
Java Temurin JDK 17 + JADX 0.8.0，命令均 exit 0）核对版本/组件/权限/签名，再用 Apktool 3.0.3 解码 manifest 与资源核对应用名/主 Activity/leanback 特性，
另用 zipfile 直接比对 DEX 大小、lib 架构/.so 清单与条目哈希。静态分析不证明运行时行为；REA 签名检查仅结构检查，未做密码学校验。
