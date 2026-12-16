# OKTV — 5.1.6 稳定分支重建

Android TV / 手机 / 平板影视应用。**以 5.1.6 APK 为基准重建，不是 FongMi/TV 5.9.3。**

- 包名：`com.fongmi.android.tv`
- 版本：`5.1.6` / versionCode `516`
- 应用名：`OKTV`
- minSdk 23，targetSdk 28，compileSdk 36
- 主 Activity：`com.fongmi.android.tv.ui.activity.HomeActivity`
- 许可证：GPL-3.0（见 `LICENSE.md`）

## 为什么是 5.1.6，不是 5.9.3

这个分支的定位和 FongMi/TV 主分支不同：

- **5.1.6 分支：重功能稳定，测试充足再更新。** 只做经过验证的改动，优先保证已有的播放、直播、搜索、收藏、下载这些功能稳定可用。
- **5.9.3 主分支：重实验性新功能，频繁追新。** 例如音频/字幕翻译服务、ChatGPT 设置、模块化爬虫运行时等新功能不断加入，SDK 也追到 37，改动更冒进。

两个团队对产品质量和功能方向的定位不同，所以这个分支以 5.1.6 APK 为基准继续维护，5.9.3 只作参考，不合并它的实验性新功能。详细差异见 `DIFF-5.1.6-vs-5.9.3.md`。

## 来源与版权

- 上游开源项目：FongMi/TV（GPL-3.0，影视TV）和 CatVodSpider（爬虫）。
- 本分支的基准是 5.1.6 APK（SHA256 见 `SOURCES.md`），由 apktool 3.0.3 解码、REA + JADX 0.8.0 抽查。
- **5.1.6 对应的上游提交锚点已找到**（2026-12-08 修正，之前“没找到”是错的）：FongMi/TV 提交 `0848ae16a1f99bc1360d285c23df3bfdf63567fe`（2026-01-28，`Update yt lib`，5.1.5→5.1.6/516）。早先搜不到是因为提交信息里不含版本号。源码恢复按这个锚点进行，详见 `RESTORE-5.1.6.md` 和 `SOURCES.md`。
- 保留 FongMi 的原始版权和 GPL-3.0 许可。改动部分按 GPL-3.0 同样开源。
- **签名已更换**：原 APK 签名者为 CN=FongMi，证书指纹见 `SOURCES.md`。本分支发布时必须用自己的密钥重新签名，证书 CN=Shmx，不要沿用原签名，不要复制原密钥。

## 分支、flavor 与自动打包

- **分支管代码线，不按架构分分支。** `standard` 分支是 5.1.6 稳定线；`pro` 分支以后从 5.2.1/5.2.8 锚点起（停更是哪个版本待确认）。手机 64/32、电视 64/32、海信这 5 个包代码几乎同一份，不值得各开一个分支——改一行代码要同步 5 次，迟早合不回来。
- **5 个包是 flavor，不用另建文件夹。** `app/build.gradle` 里 flavor 是三个维度：mode（mobile/leanback）× abi（arm64_v8a/armeabi_v7a）× brand（fongmi/hisense）。源码按 flavor 分目录：`app/src/main`（公共）、`app/src/mobile`、`app/src/leanback`；海信没有单独的源码目录，只改 `applicationId`。
- **5 个 variant：** mobileArm64_v8aFongmi、mobileArmeabi_v7aFongmi、leanbackArm64_v8aFongmi、leanbackArmeabi_v7aFongmi、leanbackArmeabi_v7aHisense（各有 Debug/Release）。海信只有 leanback + armeabi_v7a 这一个组合有效，其余 hisense 组合已被 `androidComponents.beforeVariants` 禁用（旧的 `variantFilter` 在 AGP 8.x 已废弃、AGP 9.0 移除，所以没用它）。
- **海信版说明：** 原海信 APK 的 applicationId 是 `com.hisen.android.tv`，本 flavor 只改 applicationId 就能达到共存安装的目的。原 APK 还把 DEX 里的类包名也改成了 `com.hisen.android.tv.*`，但 Gradle flavor 改不了代码包名（`namespace` 是按模块定的），所以本分支的海信包内部类名仍是 `com.fongmi.android.tv.*`——对用户不可见，Android 认的是 applicationId，不是类包名。用户可见的标识（自定义权限、provider authority、广播 action）都已跟随 `${applicationId}`。
- **自动打包：** `.github/workflows/build.yml`，push 到 `standard` 分支或打 tag `v*` 时触发，矩阵一次打 5 个 debug APK，artifact 名含 versionName 与 variant 名；打 tag 时再把 5 个 APK 挂到 GitHub Release 上。仓库里只放源码，不传 APK 二进制文件。
- **签名：** debug 包不签名。release 签名须用 CN=Shmx 的新 keystore（见 workflow 里的注释步骤与 `app/build.gradle` 的 TODO），不要用原 CN=FongMi 密钥。
- **已知限制：** armeabi-v7a 的 34 个 `.so` 已于 2026-12-12 从 mobile-armeabi_v7a 包提取补齐（`app/src/main/jniLibs/armeabi-v7a/`）；forcetech/tvbus/zlive 的 abiFilters 只有 armeabi-v7a；workflow 本身还没实测过，第一次跑通后按日志修正。详见 `RESTORE-5.1.6.md` §9.16。

## 这个骨架里有什么

- `app/src/main/AndroidManifest.xml`：apktool 解码出的 5.1.6 manifest，35 个组件、17 个权限，见 `docs/apk-manifest-5.1.6.xml`。
- `app/src/main/res/`：apktool 解码的资源，`res/values/strings.xml` 主表 524 条，89 个 locale（`res/values-*` 共 121 个 values 目录）。
- `app/src/main/assets/`：APK assets 原样，包括 `index.html`、`script.js`、`js/lib/cat.js`、`spider.js`、cheerio、crypto-js，以及 Chaquopy Python 运行时。第三方库保留其原有许可说明。
- `app/src/main/jniLibs/arm64-v8a/`：23 个预编译 `.so`，包括 ijkffmpeg、ijkplayer、Thunder、Chaquopy、QuickJS wrapper、Media3、Cronet 等。**不要尝试反编译它们**，以预编译库形式使用。
- `app/build.gradle` / `settings.gradle` / `gradle/libs.versions.toml`：Gradle 骨架，SDK 已按 5.1.6 固定，依赖版本尚未固定（见下）。
- Java 源码（2026-12-08 已按锚点 `0848ae16` 恢复一部分，见 `RESTORE-5.1.6.md`）：`app/src/mobile/java/` 和 `app/src/leanback/java/` 里各有 BaseActivity 和对应 flavor 的 Activity 原文（mobile 9 个 + leanback 12 个，含 leanback 独有的 Cast/Collect/Push/Setting/Vod），`app/src/main/java/` 里有 CrashActivity 原文；Download/Manga 是 OKTV 独有桩，仍在 mobile 目录。共 26 个 Java 文件，9288 行。但其余约 305 个 Java 文件和 `:catvod` / `:chaquo` / `:quickjs` 三个模块还没恢复，源码仍是最大的缺口，见“还缺什么”。

## 还缺什么（不要假装它能编译）

这个骨架**现在不能编译出可用 APK**，缺：

1. **Java/Kotlin 源码**：APK 有 8636 个类，全部经过 R8 混淆。抽查的 HomeActivity（14 个方法）、LiveActivity（63 个）、VideoActivity（93 个）方法名大多是 `M`、`N`、`O`、`A0`、`B0` 这种单字母，字段是 `f12519Q` 这类名字。没有 mapping.txt，无法直接还原可读源码。
   - **核心 Activity 已按上游锚点恢复原文**（2026-12-08，见 `RESTORE-5.1.6.md`）：BaseActivity（mobile/leanback 两个版本）和 12 个核心 Activity 已用锚点 `0848ae16` 的原文替换掉桩文件，另加 6 个 leanback 独有 Activity（Cast/Collect/Push/Setting/SettingPlayer/Vod）。**重要更正：5.1.6 时代上游没有 PlaybackActivity**，所有 Activity 都直接继承 BaseActivity，之前按 5.9.3 暂定的父类是错的，已纠正。Download/Manga 是 OKTV 独有，仍为桩。
   - **但源码仍缺约 305 个 Java 文件和 3 个子模块**：上游锚点 `app/src` 共有 331 个 Java 文件，骨架现在只有 26 个；`App`、bean、db、api、player、adapter、fragment、utils 等全部未恢复，`:catvod` / `:chaquo` / `:quickjs` 也未恢复。所以 Activity 单独无法编译。
   - **APK 与上游的方法数对不上**：APK 类清单的方法数普遍只有上游源码的一半左右（Video 93 对 213，Live 63 对 145），最可能是 release 构建的 R8 内联/删减，也不能排除分支改动。恢复时没有按 APK 方法数删上游方法，逐方法对齐需要以后拿 JADX 全量反编译比对。APK 有、上游没有的 `HomeActivity.onConfigEvent` 也记在 `RESTORE-5.1.6.md` 里，待补。
   - okcaptain/TV（2.5.8，2024-10-01 定格）只能当早期结构参考，不能当 5.1.6 源码用，详见 `SOURCES.md`。
2. **依赖版本固定**：已按锚点固定（2026-12-08）：`gradle/libs.versions.toml` 和 `app/build.gradle` 的 dependencies 已按锚点逐字固定，AGP 8.13.2、media3 1.9.1、gson 2.13.2、glide 5.0.5、okhttp 5.3.2、NewPipeExtractor v0.25.1 等。未固定的是 Gradle 配置缺口：`settings.gradle` 缺 jitpack/flatDir 仓库和三个子模块的 include，根 `build.gradle` 缺 Chaquopy 插件；`app/build.gradle` 的 flavor 维度现在是 mode×abi×brand（上游是 mode×abi 两维度，brand 是本分支为海信版加的，见“分支、flavor 与自动打包”一节），见 `RESTORE-5.1.6.md` §7。
3. **签名配置**：`local.properties` 里配自己的 keystore，不要提交密钥。签名证书用 CN=Shmx，不要用原 CN=FongMi。
4. **CatVodSpider 爬虫**：`assets/js/lib/*` 已保留，但 Java/Python/QuickJS 爬虫的完整实现要对照 CatVodSpider 仓库补齐，见 `SOURCES.md`。

## 下一步建议

1. 把上游锚点的其余源码整树恢复：先 `app/src/main/java`（156 个文件），再两个 flavor 的其余文件，再 `:catvod` / `:chaquo` / `:quickjs` 三个模块和 `forcetech` / `jianpian` / `thunder` / `tvbus` / `zlive`，同时补 leanback 资源和 settings/flavor 配置。详见 `RESTORE-5.1.6.md` §8。
2. 用 JADX 全量反编译 APK 的 Video/Live/Home/DownloadActivity，逐方法核对方法数差异，补 `onConfigEvent` 和 DownloadActivity 逻辑。
3. 再补爬虫 CatVodSpider：`assets/js/lib/*` + `jar/custom_spider.jar` 的对应关系。
4. 再做一次有设备/模拟器的冒烟测试，确认播放、直播、搜索、下载主流程，再发版。不要追 5.9.3 的新功能。pro 分支等 5.1.6 完成后再定（停更是 5.2.1 还是 5.2.8 待确认）。

## 构建（暂不可用）

```bash
# 1. 配好 local.properties（keystore、storeFile、keyAlias、storePassword）
# 2. 固定 app/build.gradle 里的依赖版本
# 3. 补齐 app/src/main/java/ 源码
./gradlew assembleDebug
```

在上述三项完成之前，不要尝试构建，不要发布。

注意：仓库里目前没有 Gradle wrapper（无 `gradlew`），本地构建需自行装 Gradle 8.13 或生成 wrapper；CI 用 `gradle/actions/setup-gradle` 装 Gradle 8.13 后直接跑 `gradle` 命令，见 `.github/workflows/build.yml`。
