# OKTV 5.1.6 源码恢复第二阶段——子模块与顶层模块

- 日期：2026-12-08
- 基准：5.1.6 标准版 APK（`com.fongmi.android.tv`，5.1.6/516，SHA256 `76fdb7edfc46cab43a3d6ead66822f97be2e6b06cf15e5bf200395360d372d17`）
- 上游锚点：FongMi/TV 提交 `0848ae16a1f99bc1360d285c23df3bfdf63567fe`（2026-01-28），本地 checkout：`~/workspace/rea-apk/upstream-5.1.6/`
- 范围：只负责子模块与顶层模块的复制到位 + 清单；**不构建 APK、不 push GitHub、不生成 keystore、不动 `app/src/`、不改 `settings.gradle`、不改 `app/build.gradle`**

## 0. ✅ 执行状态：复制已完成（改用 GitHub 源码包，2026-12-08）

**本阶段的复制最初被阻断，后改用更稳妥的办法完成。** 原因：在核查带 `.git` 的上游 checkout（`~/workspace/rea-apk/upstream-5.1.6/`）时，运行环境触发了执行风险检查——该目录内的钩子/构建脚本在常规处理中可能执行代码；两次放行尝试均未执行复制。经用户再次放行，改用 GitHub 官方源码包完成复制，**未再碰那个带 `.git` 的 checkout**，未在其中运行 git / 包管理命令，未复制它的 `.git` 目录。

**复制来源（已改）：** `https://codeload.github.com/FongMi/TV/tar.gz/0848ae16a1f99bc1360d285c23df3bfdf63567fe`，26M，SHA256 `c0a56ba322a8f26caa838bbd099dacf08c6e1d0143fab36487ac2c25a284cfa7`，下载到 `/tmp/fongmi-tv-0848ae16.tar.gz`，解压到 `/tmp/fongmi-tv-0848ae16/TV-0848ae16a1f99bc1360d285c23df3bfdf63567fe/`。该源码包**没有 `.git`**（全树检索 0 个），未在其中运行任何构建/安装脚本。解压后先核对 `app/build.gradle` 确实是 versionCode **516**、versionName **"5.1.6"**、minSdk 24，再动手复制。

**已执行的步骤（按 §7）：**

1. `cp -a` 把 §1 表中的 10 个目录从源码包复制到 `~/workspace/oktv-5.1.6/` 下同名目录；
2. 对每个 Java 文件加 §7 的来源头注释（9 行，非 Java 文件原样，不加头）；
3. 逐模块统计并去掉头注释后与源码包逐字比对（结果见 §5）；
4. pyramid/youtube 按 §6 建两个仅含 `README.md` 的占位目录。

`~/workspace/oktv-5.1.6/` 下现已存在 `catvod/`、`chaquo/`、`quickjs/`、`forcetech/`、`jianpian/`、`thunder/`、`tvbus/`、`zlive/`、`hook/`、`other/`、`pyramid/`、`youtube/`；`app/build.gradle` 里 `project(':catvod')` 等引用不再悬空。模块接线已于 2026-12-08 按用户决定完成（project 依赖，模块 minSdk 降到 23），见 §9。

## 1. 模块清单（上游实测，未复制）

| 模块 | 上游文件数 | Java 文件数 | Java 行数 | 文本总行数* | 目标路径 | 状态 |
|---|---|---|---|---|---|---|
| catvod | 29 | 23 | 1803 | 1908 | `oktv-5.1.6/catvod/` | 待复制 |
| chaquo | 11 | 3 | 336 | 759 | `oktv-5.1.6/chaquo/` | 待复制 |
| quickjs | 22 | 12 | 986 | 7307 | `oktv-5.1.6/quickjs/` | 待复制 |
| forcetech | 15 | 8 | 210 | 257 | `oktv-5.1.6/forcetech/` | 待复制 |
| jianpian | 6 | 1 | 31 | 56 | `oktv-5.1.6/jianpian/` | 待复制 |
| thunder | 29 | 22 | 1087 | 1121 | `oktv-5.1.6/thunder/` | 待复制 |
| tvbus | 5 | 2 | 192 | 219 | `oktv-5.1.6/tvbus/` | 待复制 |
| zlive | 6 | 1 | 12 | 39 | `oktv-5.1.6/zlive/` | 待复制 |
| hook | 5 | 2 | 562 | 594 | `oktv-5.1.6/hook/` | 待复制 |
| other | 6 | 0 | 0 | 123 | `oktv-5.1.6/other/` | 待复制 |
| **合计** | **134** | **74** | **5219** | **12383** | — | — |

\* 文本总行数只计文本文件（二进制 `.so`、`.jar` 不计；若直接 `cat` 全文件计数会被二进制内容虚增，例如 forcetech 会虚增到 25332 行、jianpian 32618 行、thunder 53124 行、zlive 43504 行、other 52257 行——均不可信，以本表为准）。

各模块文件明细（上游相对路径，全量）：

- **catvod（29）**：`.gitignore`、`build.gradle`、`src/main/AndroidManifest.xml`、`src/main/res/values(-zh-rCN/-zh-rTW)/strings.xml`；Java：`com/github/catvod/Init.java`、`Proxy.java`，`bean/Doh.java`、`bean/Header.java`、`bean/Proxy.java`，`crawler/Spider.java`、`crawler/SpiderDebug.java`、`crawler/SpiderNull.java`，`net/OkAuthenticator.java`、`net/OkDns.java`、`net/OkHttp.java`、`net/OkProxySelector.java`、`net/interceptor/AuthInterceptor.java`、`net/interceptor/RequestInterceptor.java`、`net/interceptor/ResponseInterceptor.java`，`utils/Asset.java`、`utils/Json.java`、`utils/Path.java`、`utils/Prefers.java`、`utils/Shell.java`、`utils/Trans.java`、`utils/UriUtil.java`、`utils/Util.java`。
- **chaquo（11）**：`.gitignore`、`build.gradle`、`requirements.txt`、`src/main/AndroidManifest.xml`；Java：`com/fongmi/chaquo/Loader.java`、`Platform.java`、`Spider.java`；Python：`src/main/python/app.py`、`base/spider.py`、`runner.py`、`trigger.py`。
- **quickjs（22）**：`.gitignore`、`build.gradle`、`src/main/AndroidManifest.xml`；Java：`bean/Req.java`、`bean/Res.java`，`crawler/Loader.java`、`crawler/Spider.java`，`method/Console.java`、`method/Global.java`、`method/Local.java`，`utils/Async.java`、`utils/Connect.java`、`utils/Crypto.java`、`utils/JSUtil.java`、`utils/Module.java`；JS：`src/main/assets/js/lib/` 下 `cat.js`、`cheerio.min.js`、`crypto-js.js`、`gbk.js`、`http.js`、`similarity.js`、`spider.js`。
- **forcetech（15）**：`.gitignore`、`build.gradle`、`src/main/AndroidManifest.xml`、`src/main/assets/libmitv.so`；Java：`com/anymediacloud/iptv/standard/ForceTV.java`，`com/forcetech/Util.java`、`com/forcetech/android/ForceTV.java`、`com/forcetech/service/P2PService.java`、`P3PService.java`、`PxPService.java`，`com/gsoft/mitv/LocalBinder.java`、`com/gsoft/mitv/MainActivity.java`；`.so`：`src/main/jniLibs/armeabi-v7a/` 下 `libmitv.so`、`libp2p.so`、`libp3p.so`。
- **jianpian（6）**：`.gitignore`、`build.gradle`、`src/main/AndroidManifest.xml`；Java：`com/p2p/P2PClass.java`（31 行）；`.so`：`src/main/jniLibs/arm64-v8a/libjpa.so`、`armeabi-v7a/libjpa.so`。
- **thunder（29）**：`.gitignore`、`build.gradle`、`src/main/AndroidManifest.xml`；Java：`com/xunlei/downloadlib/` 下 `Util.java`、`XLDownloadManager.java`、`XLLoader.java`、`XLTaskHelper.java`、`android/XLUtil.java`，`parameter/` 下 `BtIndexSet`、`BtSubTaskDetail`、`BtTaskParam`、`EmuleTaskParam`、`ErrorCode`、`GetDownloadLibVersion`、`GetFileName`、`GetTaskId`、`InitParam`、`MagnetTaskParam`、`P2spTaskParam`、`ThunderUrlInfo`、`TorrentFileInfo`、`TorrentInfo`、`XLConstant`、`XLTaskInfo`、`XLTaskLocalUrl`（17 个）；`.so`：`arm64-v8a` / `armeabi-v7a` 各 `libxl_stat.so`、`libxl_thunder_sdk.so`。
- **tvbus（5）**：`.gitignore`、`build.gradle`、`src/main/AndroidManifest.xml`；Java：`com/tvbus/engine/Listener.java`、`TVCore.java`。
- **zlive（6）**：`.gitignore`、`build.gradle`、`src/main/AndroidManifest.xml`；Java：`com/east/android/zlive/ZLive.java`（12 行）；`.so`：`src/main/jniLibs/armeabi-v7a/libcore.so`、`libjnidispatch.so`。
- **hook（5）**：`.gitignore`、`build.gradle`、`src/main/AndroidManifest.xml`；Java：`com/fongmi/hook/Chromium.java`、`Hook.java`。
- **other（6，无 Java，不是 Gradle 模块）**：`image/logo-1.png`、`logo-1.svg`、`logo-2.svg`，`sample/config.json`，`tools/bfg.jar`、`tools/cleaner.bat`。

## 2. 这些模块在上游是怎样被引用的（实测结论）

### 2.1 只有三个子模块进了上游构建

上游 `settings.gradle`（全文核查）：

```gradle
include ':app'
include ':catvod'
include ':chaquo'
include ':quickjs'
rootProject.name = "TV"
```

上游 `app/build.gradle` 的 dependencies（`fileTree` + 三个 project 引用，其余全是 Maven 坐标）：

```gradle
implementation fileTree(dir: "libs", include: ["*.aar"])
implementation project(':catvod')
implementation project(':chaquo')
implementation project(':quickjs')
```

### 2.2 forcetech / jianpian / thunder / tvbus / zlive / hook：上游有源码、有 `build.gradle`，但没有接进构建

- 全树 grep：`*.gradle`、`gradle.properties`、`app/*.pro`、`app/build.gradle` 里**没有任何**对 `forcetech`、`jianpian`、`thunder`、`tvbus`、`zlive`、`hook`、`pyramid`、`youtube` 的 `include` 或 `project(...)` 引用。
- 唯一相关的引用是 `app/proguard-rules.pro` 里的两条 keep 规则：`-keep class com.tvbus.engine.**` 和 NewPipe youtube protos（`-keep class org.schabi.newpipe.extractor.services.youtube.protos.**`）。
- 但上游 `:app` 的 Java 代码确实 import 它们：
  - `player/extractor/Force.java` → `com.forcetech.Util`
  - `player/extractor/JianPian.java` → `com.p2p.P2PClass`
  - `player/extractor/TVBus.java` → `com.tvbus.engine.Listener`、`TVCore`
  - `player/extractor/Thunder.java` → `com.xunlei.downloadlib.*`
  - `App.java`、`bean/Core.java` → `com.fongmi.hook.Hook`
- **结论：上游 5.1.6 checkout 原样无法编译 `:app`**——import 的类没有对应的 Gradle 依赖。两种可能的解释（均为推断，需后续验证）：
  1. FongMi 本地构建时用另一份 `settings.gradle` / 依赖写法把这些目录接进来；
  2. 这些模块在官方构建里是预编译成 `.aar` 后放进 `app/libs/`，由 `fileTree(dir: "libs", include: ["*.aar"])` 消费——而 checkout 里的 `app/libs/` 是空目录。
- 各顶层模块自身的 `build.gradle`（已逐个读过）：
  - 全部是 `com.android.library`，`compileSdk` 为 release 36（minorApiLevel 1），`minSdk 24`、`targetSdk 36`。
  - `forcetech`（namespace `com.forcetech`，ndk abiFilters 仅 `armeabi-v7a`）、`jianpian`（namespace `com.p2p`）、`thunder`（namespace `com.ghost.thunder`，开 desugaring）、`tvbus`（namespace `com.tvbus.engine`，ndk 仅 `armeabi-v7a`）都 `implementation project(':catvod')`。
  - `zlive`（namespace `com.east.android.zlive`，ndk 仅 `armeabi-v7a`）依赖 `api 'net.java.dev.jna:jna:5.2.0'`，不依赖 catvod。
  - `hook`（namespace `com.fongmi.hook`，开 desugaring）依赖 `androidx.annotation:annotation:1.9.1`，不依赖 catvod。
  - `other/` 没有 `build.gradle`，不是模块，只是图片/示例配置/工具（`bfg.jar`、`cleaner.bat`）的杂物目录，复制到位即可，不 include。
- **minSdk 冲突提醒**：全部上游模块 `build.gradle` 写的是 `minSdk 24`，而 APK 与 OKTV 骨架是 `minSdk 23`（上游 `:app` 也是 24，APK 是 23，这是已知的 APK-vs-上游差异之一，见 `RESTORE-5.1.6.md`）。复制后若直接 include，`minSdk 24` 的库模块与 `minSdk 23` 的 app 会产生 manifest 合并冲突/构建告警，需要在后续构建接线时决定：把各模块 `minSdk` 降到 23，或接受 24。**本次不改任何 `build.gradle`，只记录问题。**

### 2.3 给 settings.gradle lane 的建议（只建议，不改文件）

按上游的模块形态，OKTV 侧建议这样接线（最终由负责 `settings.gradle` 的一路决定）：

```gradle
include ':app'
include ':catvod'
include ':chaquo'
include ':quickjs'
include ':forcetech'
include ':jianpian'
include ':thunder'
include ':tvbus'
include ':zlive'
include ':hook'
// other/ 不是模块，不 include
```

同时 `app/build.gradle` 需要补（本次不改，只建议）：

```gradle
implementation project(':forcetech')
implementation project(':jianpian')
implementation project(':thunder')
implementation project(':tvbus')
implementation project(':zlive')
implementation project(':hook')
```

替代方案（若想贴近上游官方构建的可能做法）：把这六个模块各自打成 `.aar` 放进 `app/libs/`，走已有的 `fileTree(dir: "libs", include: ["*.aar"])`。两种方案二选一，不要混用。另注意 `forcetech`/`tvbus`/`zlive` 的 ndk abiFilters 只含 `armeabi-v7a`，与 OKTV 的 arm64-v8a 分包策略有冲突，接线时需复核。

## 3. catvod 与 APK `assets/js` 的对应关系

### 3.1 catvod 模块是什么

`catvod` 是 CatVodSpider 爬虫的纯 Java 实现（对应上游 FongMi/CatVodSpider），与站点规则（JS/Python/jar）解耦：

| catvod 内的类/文件 | 作用 | 对应 APK assets 里的东西 |
|---|---|---|
| `crawler/Spider.java`（83 行） | 爬虫抽象基类，定义 `init/homeContent/categoryContent/detailContent/searchContent/playerContent/liveContent/proxy/action/destroy` 等全部站点接口 | 无直接对应文件；是 `quickjs` 与 `chaquo` 两个 Spider 的父类 |
| `crawler/SpiderNull.java`、`SpiderDebug.java` | 空实现 / 调试实现 | 无 |
| `net/OkHttp.java`、`OkDns.java`、`OkProxySelector.java`、`OkAuthenticator.java`、`net/interceptor/*` | 爬虫共用的 OkHttp 网络栈（DNS-over-HTTPS、代理选择、鉴权、请求/响应拦截） | 无；被 `quickjs/utils/Module.java`、`Connect.java` 等调用 |
| `utils/Asset.java`（24 行） | 读 APK assets（`Asset.read(name)`） | **直接读 `assets/js/lib/*.js`**（见 3.2） |
| `utils/Json.java`、`Trans.java`、`Util.java`、`Path.java`、`Prefers.java`、`Shell.java`、`UriUtil.java` | JSON、编码转换、工具、路径、偏好、Shell、URI | 无；被 app 大量 import（app 内 `com.github.catvod.*` 引用遍布 `api/`、`bean/`、`api/loader/` 等，见 3.3） |
| `bean/Doh.java`、`Header.java`、`Proxy.java` | DoH、请求头、代理配置 bean | 无 |
| `Init.java`、`Proxy.java`（顶层） | 初始化与代理入口 | 无 |
| `src/main/res/values*/strings.xml`（3 个） | catvod 模块自带字符串资源 | 无 |

**结论：catvod 模块里没有任何一个类/文件是 APK `assets/` 里某份 JS 的“Java 版”——它是纯 Java 爬虫实现（抽象接口 + 网络栈 + 工具），JS 规则是运行时数据，由 quickjs/chaquo 加载。**

### 3.2 quickjs 模块如何消费 `assets/js/lib/*`

- `quickjs/crawler/Spider.java`（`createCtx()`）直接加载两份 JS：`Asset.read("js/lib/http.js")`、`Asset.read("js/lib/spider.js")`（后者是模板，内容为 `import * as spider from '%s'`，`%s` 由站点规则 URL 替换，见 `createObj()`）。
- `quickjs/utils/Module.java`（`fetch(name)`）：`name` 以 `lib/` 开头时读 `Asset.read("js/" + name)`，即站点 JS 规则在 QuickJS 里 `import ... from 'lib/xxx.js'` 时解析到 `assets/js/lib/xxx.js`。这就是 `cat.js`、`cheerio.min.js`、`crypto-js.js`、`gbk.js`、`similarity.js` 的加载路径。
- **仓库内无静态引用**：全树 grep，Java 代码里没有任何 `cat.js` / `cheerio` / `crypto-js` / `gbk.js` / `similarity.js` 的文件名字符串；APK 解码后的 `assets/js/*.js`（`script.js`、`deep.parse.js`、`log.js`）里也没有 `lib/*.js` 字符串。它们只在运行时被远端/本地站点规则按需 import。
- `cat.js` 是一份大 bundle（内含 cheerio、jinja2、dayjs、Crypto、Uri、`_` 等导出，供规则使用），不是手写小文件；`spider.js` 是 10 行左右的包装模板。
- `quickjs/crawler/Loader.java` 只做 `QuickJSLoader.init()` 并创建 Spider；`method/Global.java`、`Local.java`、`Console.java` 提供 JS 全局对象；`utils/Crypto.java`、`Connect.java`、`Async.java`、`JSUtil.java` 是 JS 侧的辅助桥。

### 3.3 chaquo 模块与 catvod 的关系

- `chaquo/Spider.java` 同样 `extends com.github.catvod.crawler.Spider`，是 **Python 爬虫**：通过 Chaquopy 调 `src/main/python/` 下的 `app.py`、`base/spider.py`（149 行，基类）、`runner.py`、`trigger.py`；`init()` 时还会按 `getDependence` 下载依赖 `.py` 文件。
- `chaquo/Loader.java`、`Platform.java` 是加载/平台桥；`requirements.txt` 声明 pip 依赖（Python 3.10，`build.gradle` 里 `python { version "3.10" }`）。
- APK 内对应物：`assets/chaquopy/`（bootstrap、stdlib、requirements 的 `.imy` 文件）与 `lib/arm64-v8a/libpython3.8.so` 等——注意 APK 内 Python 是 3.8，而上游 `build.gradle` 写 3.10，又是一处 APK-vs-上游差异，记录在此，不改。

### 3.4 app 侧如何使用这三个子模块（上游证据）

- 上游 `:app` 大量 import `com.github.catvod.*`（`net/OkHttp`、`utils/Json`/`Trans`/`Util`/`Path`/`Prefers` 等），分布在 `api/`、`api/config/`、`api/loader/`（`JarLoader`、`JsLoader`、`PyLoader`）、`bean/` 等目录。
- `api/loader/JsLoader.java` → quickjs；`api/loader/PyLoader.java` → chaquo；`api/loader/JarLoader.java` → jar 爬虫（`DexClassLoader` 加载，`quickjs/Spider.createFun()` 里同样用 `DexClassLoader` 加载 `com.github.catvod.js.Function`）。
- **骨架 `app/src/main/assets/js/lib/` 与上游 `quickjs/src/main/assets/js/lib/` 的 md5 对比**（7 个同名文件）：

  | 文件 | 上游 quickjs | 骨架 app assets | 是否相同 |
  |---|---|---|---|
  | `cat.js` | `ce5c0ecf…` | `ce5c0ecf…` | ✅ 相同 |
  | `similarity.js` | `e5f3fe2b…` | `e5f3fe2b…` | ✅ 相同 |
  | `cheerio.min.js` | `f4f72962…` | `44122830…` | ❌ 不同 |
  | `crypto-js.js` | `0290d675…` | `c8742a97…` | ❌ 不同 |
  | `gbk.js` | `d5a05799…` | `38637052…` | ❌ 不同 |
  | `http.js` | `3912be62…` | `84310c69…` | ❌ 不同 |
  | `spider.js` | `36ac57a8…` | `9bbcec3d…` | ❌ 不同 |

  5 个文件不同，说明 OKTV 分支改过这些 JS 库/模板。**复制 `quickjs/` 模块时不要覆盖骨架 `app/src/main/assets/js/lib/`**——两者是不同位置（`quickjs/src/main/assets/` vs `app/src/main/assets/`），打包时同名 assets 会冲突/覆盖，留给后续构建接线时处理（以 APK 解码的 assets 为准，还是以 quickjs 模块的为准，需要决定）。

## 4. pyramid / youtube 清单（OKTV 独有，上游 5.1.6 没有）

### 4.1 上游 5.1.6 里的情况

- **pyramid**：全树 grep（Java、Gradle、XML、JSON）**零命中**。上游 5.1.6 没有 pyramid 模块、没有 pyramid 类、没有 pyramid 引用。
- **youtube**：没有顶层 `youtube/` 模块，但 YouTube 功能在 `:app` 内已存在：
  - `app/src/main/java/com/fongmi/android/tv/player/extractor/Youtube.java`——基于 NewPipeExtractor（`org.schabi.newpipe.extractor.services.youtube.*`），另有 `player/Source.java` 引用 YouTube 相关逻辑；
  - `app/proguard-rules.pro` 有 `-keep class org.schabi.newpipe.extractor.services.youtube.protos.**`。
  - 即：5.1.6 的 YouTube 播放能力 = app 内 extractor + `NewPipeExtractor v0.25.1` 依赖，不需要单独模块。

### 4.2 APK 证据盘点（5.1.6 标准版 4 个变体 + 原始包）

| 证据点 | pyramid | youtube |
|---|---|---|
| 4 份解码 manifest（mobile arm64/arm32、leanback arm64/arm32、Hisense 疑似） | 0 命中 | 0 命中 |
| `apk-resources.json` / `apk-package.json` / `apk-manifest.xml` 字符串表 | 0 命中 | 0 命中 |
| `rea-apk/variants/` 全树 grep | 0 命中 | 仅 dex 二进制内字符串、`assets/PublicSuffixDatabase.list`、`libcronet`——无法证明存在 youtube 模块 |
| `rea-apk/classes/`（12 个 Activity + P2PService/mitv 的 JADX 证据） | 0 命中 | 0 命中 |
| 骨架 `app/src/` | 0 命中 | 命中 `player/Source.java` 与 `player/extractor/Youtube.java`（见下方补正） |
| APK `assets/js/`、`assets/js/lib/`、`assets/chaquopy/` | 无 pyramid 相关文件 | 无 youtube 相关文件 |
| APK `unzip -l` 文件清单 grep | 0 命中 | 0 命中 |

**补正（2026-12-08 21:56，后台 grep 完成返回）**：骨架 `app/src/` 内 youtube 实际**有命中**——`app/src/main/java/com/fongmi/android/tv/player/Source.java` 与 `app/src/main/java/com/fongmi/android/tv/player/extractor/Youtube.java` 已存在（另一路恢复 app 其余源码的工作成果；本次早期的 grep 因超时未返回结果，曾误记为 0 命中，现纠正）。这进一步确认：YouTube 播放能力已有 app 内 extractor 承载，不需要单独的顶层 `youtube/` 模块。另两处命中（`libcronet` 的 `.so`、`assets/PublicSuffixDatabase.list`）只是二进制/列表内的 `youtube` 字符串，与模块无关。4 份 manifest 的 pyramid/youtube  grep 也确认 0 命中（后台命令的 manifest 部分无输出）。

**关键限制**：APK 的 dex 经过 R8 混淆，类名已不是原始包名/类名，所以“APK 里有没有 pyramid/youtube 的类”**无法用类名 grep 回答**。以上 0 命中只能证明：manifest、字符串资源、assets 里没有任何字面 `pyramid`/`youtube` 痕迹；dex 内部是否藏有 pyramid/youtube 逻辑，需要反混淆后的类/方法比对（超出本次范围，列为 TODO，见 4.4）。

### 4.3 okcaptain/TV 2.5.8 只读参考（不抄代码）

- 已确认：okcaptain/TV（release 分支，`2362d68`，2024-10-01，2.5.8/258）根目录确有 `pyramid/` 与 `youtube/` 两个目录（另有上游 5.1.6 没有的 `ijkplayer/`），与 `SOURCES.md` 的记录一致。
- **未能枚举其内部文件结构**：只读网页抓取只返回仓库根目录列表，`pyramid/`、`youtube/` 目录的链接未暴露为可点击的 outlink，且按规则不得自行拼 URL 访问，故本次只确认到“目录存在”这一层。后续如需结构细节，可用能操作浏览器的 agent 打开 `https://github.com/okcaptain/TV/tree/release/pyramid` 与 `.../youtube`，或做浅克隆后只读列目录。
- 社区背景（公开资料，非 okcaptain 代码本身）：
  - TVBox 社区里的 **Pyramid（金字塔）是 Python 爬虫体系**：以 `py.json` 规则 + `PyramidStore`（UndCover）分发，社区以预编译的 `pyramid.aar` 传播（见 xmz-Ruby/TVbox-interface 仓库的 `Pyramid添加教程.md` 与 `pyramid.aar`）。即 pyramid 很可能是一个 Python 规则运行时/加载器，与 `chaquo`（Python 爬虫）同类不同实现。
  - `youtube/` 在 2.5.8 时期的具体内容未知；结合 5.1.6 上游已把 YouTube 做到 `:app` 内 extractor，OKTV 的 `youtube/` 模块可能是更早的独立封装，后来被 app 内 extractor 取代或并存——无证据，不下结论。
- **使用红线**：okcaptain/TV 定格在 2.5.8（2024-10-01），比 5.1.6 早约 15 个月、258 个 versionCode。只可作结构参考，**绝不直接抄 2.5.8 的代码当 5.1.6 用**。

### 4.4 pyramid / youtube 清单结论

| 项 | 能从上游拼出来吗 | APK 证据 | 处理建议 |
|---|---|---|---|
| pyramid 模块 Java 实现 | ❌ 上游完全没有 | 无字面痕迹；dex 混淆无法确认 | 全部留 TODO，先只建 `pyramid/README.md` 占位（§6），不写任何 Java |
| pyramid 的 Python 规则运行时 | ❌ 上游没有；`chaquo` 是另一套 Python 运行时，不能冒充 | `assets/chaquopy/` 无 pyramid 痕迹 | TODO：后续反混淆比对 dex，或等原作者后续版本 APK 再核对 |
| youtube 顶层模块 | ❌ 上游没有顶层模块 | 无字面痕迹 | 不建模块；先只建 `youtube/README.md` 占位（§6） |
| youtube 播放能力 | ✅ 上游 `:app` 内已有 `player/extractor/Youtube.java`（NewPipeExtractor），且骨架内已有该文件（另一路恢复成果，见 §4.2 补正） | 与上游 extractor 一致 | 不单独处理；已确认无需顶层模块 |
| okcaptain 2.5.8 的 pyramid/youtube 结构 | 仅作参考 | — | 后续用浏览器 agent 或浅克隆枚举目录结构，仍不直接抄代码 |

建议的目录位置（待 §0 确认后执行）：

- `~/workspace/oktv-5.1.6/pyramid/README.md`——占位说明（内容见 §6），目录内不放其他文件；
- `~/workspace/oktv-5.1.6/youtube/README.md`——同上。

## 5. 比对结果（复制后实测，2026-12-08）

**复制已执行，比对全部通过。** 来源为 GitHub 源码包（见 §0），非带 `.git` 的 checkout。

- 10 个模块、**134 个文件、74 个 Java 文件**，数量与 §1 表一致。逐模块：catvod 29/23/1803 行、chaquo 11/3/336、quickjs 22/12/986、forcetech 15/8/210、jianpian 6/1/31、thunder 29/22/1087、tvbus 5/2/192、zlive 6/1/12、hook 5/2/562、other 6/0/0；Java 原文共 **5219 行**（`wc -l` 口径），含 9 行头注释后共 5885 行（5219 + 74×9）。
- 每个 Java 文件去掉头注释（首个 `/* ... */` 块）后与源码包对应文件逐字相同，**mismatch 0**；
- 非 Java 文件（`build.gradle`、`.so`、`.jar`、资源、Python、JS）`diff -r` 逐字节相同，10 个模块均为 **0 处差异**；
- 骨架 `app/src/main/assets/js/lib/` 的 7 个文件 md5 在复制前后未变（未被覆盖）。quickjs 的 JS 在它自己目录 `quickjs/src/main/assets/js/lib/` 下，与骨架 assets 是不同位置；5 个 md5 不同的文件（cheerio.min.js、crypto-js.js、gbk.js、http.js、spider.js）仍各保留一份，打包时同名 assets 取舍待定（见 §3.4）。
- pyramid/youtube 各仅含 `README.md`（内容按 §6），目录内无其他文件。

## 6. pyramid / youtube 占位 README 内容（待创建，内容如下）

### `pyramid/README.md`

```markdown
# pyramid (TODO)

OKTV-branch-only module. There is NO pyramid module, class, or reference
in the upstream FongMi/TV 5.1.6 anchor (commit 0848ae16, 2026-01-28):
a full-tree search returns zero hits.

Evidence in the 5.1.6 standard APKs: no literal "pyramid" in any decoded
manifest, string table, assets, or file listing. The dex files are R8
obfuscated, so the presence of pyramid logic inside the dex cannot be
confirmed by class-name search alone.

Reference only: okcaptain/TV 2.5.8 (frozen 2024-10-01) has a top-level
pyramid/ directory. In the TVBox community, Pyramid is a Python-spider
(py.json / PyramidStore) runtime, distributed as a prebuilt pyramid.aar.
That 2.5.8 code MUST NOT be copied as 5.1.6 source.

TODO: confirm from de-obfuscated dex evidence (or a later original-author
APK) what pyramid actually is in 5.1.6, then implement or vendor it.
Do NOT invent an implementation here.
```

### `youtube/README.md`

```markdown
# youtube (TODO)

OKTV-branch-only directory. There is NO top-level youtube/ module in the
upstream FongMi/TV 5.1.6 anchor (commit 0848ae16, 2026-01-28).

YouTube playback itself is NOT missing: upstream 5.1.6 already implements
it inside :app as `player/extractor/Youtube.java` (NewPipeExtractor
v0.25.1) plus `player/Source.java`. That extractor is already present in
the skeleton (`app/src/main/java/com/fongmi/android/tv/player/extractor/Youtube.java`,
restored by the parallel app-sources lane); it does not need a separate module.

Evidence in the 5.1.6 standard APKs: no literal "youtube" in any decoded
manifest or string table; the only hits are opaque strings inside the
obfuscated dex, PublicSuffixDatabase.list, and libcronet.

Reference only: okcaptain/TV 2.5.8 (frozen 2024-10-01) has a top-level
youtube/ directory whose 2.5.8 contents were not enumerated here.
That 2.5.8 code MUST NOT be copied as 5.1.6 source.

TODO: confirm from de-obfuscated dex evidence whether 5.1.6 still has a
separate youtube module, or whether the in-app extractor is all there is.
Do NOT invent an implementation here.
```

## 7. 待确认后执行的复制与验证步骤

> 以下命令仅在用户确认放行后由父 agent 执行。本次未执行。

```bash
UP=~/workspace/rea-apk/upstream-5.1.6
DST=~/workspace/oktv-5.1.6

# 1. 复制 10 个目录（原样，含 build.gradle、.so、资源、Python、JS）
for m in catvod chaquo quickjs forcetech jianpian thunder tvbus zlive hook other; do
  cp -a "$UP/$m" "$DST/$m"
done

# 2. 给每个 Java 文件加来源头注释（<相对路径> = 上游相对路径，如 catvod/src/main/java/...）
#    头注释全文：
#    /*
#     * Restored from upstream anchor FongMi/TV commit 0848ae16a1f99bc1360d285c23df3bfdf63567fe (2026-01-28, 5.1.6/516).
#     * Upstream file: <相对路径>
#     * OKTV 5.1.6 standard branch: baseline is the 5.1.6 APK (com.fongmi.android.tv,
#     * SHA256 76fdb7edfc46cab43a3d6ead66822f97be2e6b06cf15e5bf200395360d372d17).
#     * This file is the upstream 5.1.6 source verbatim, except for this header.
#     * Known APK-vs-upstream differences are listed in RESTORE-5.1.6.md, not
#     * silently patched here. Do NOT merge FongMi/TV 5.9.3 features into it.
#     */
#    （对已有 package 声明的文件，把头插在文件最前面；不要改动其他任何字节。
#     注意：不要用 git 命令在上游 checkout 内操作；只做纯文件复制 + 文本插入。）

# 3. 建 pyramid / youtube 占位目录（只放 §6 的 README.md，不放 Java）
mkdir -p "$DST/pyramid" "$DST/youtube"
# 把 §6 的两份 README 内容分别写入 pyramid/README.md、youtube/README.md

# 4. 验证：数量 + 去掉头注释后逐字比对（全部为空才算通过）
for m in catvod chaquo quickjs forcetech jianpian thunder tvbus zlive hook other; do
  echo "== $m =="
  diff -r "$UP/$m" "$DST/$m" --exclude='*.java' && echo "non-java identical"
  find "$DST/$m" -name '*.java' | while read f; do
    rel=${f#"$DST"/}
    tail -n +10 "$f" | diff - "$UP/$rel" > /dev/null || echo "MISMATCH: $rel"
  done
done
# 注意：头注释为 10 行（含 /* 与 */ 行），tail -n +10 需按实际写入行数核对；
# 更稳妥的做法是比对时用 sed 去掉首个 /* ... */ 块。
```

## 8. 遗留问题（不属于本次范围，记录供后续）

1. **复制已完成**（§0）：最初因带 `.git` 的上游 checkout 触发执行风险检查而被阻断，后经用户放行改用 GitHub 源码包（无 `.git`）完成复制，比对全部通过。带 `.git` 的 checkout 未再用于复制。
2. **接线已完成**（§9，2026-12-08，用户决定）：project 依赖，不用 `.aar`。`:app` 实际 import 的 8 个模块（catvod、chaquo、quickjs、forcetech、jianpian、thunder、tvbus、hook）已全部接线；`:zlive` 在 `:app` 里 0 引用，未接线。不要混用两种接法，不要往 `app/libs/` 里放这些模块的 `.aar` 副本。
3. **minSdk 已统一为 23**（§9）：9 个有 `build.gradle` 的模块（catvod、chaquo、quickjs、forcetech、jianpian、thunder、tvbus、zlive、hook，含未接线的 zlive）的 `minSdk` 已全部由 24 改为 23，与 app 的 minSdk 23 一致。
4. **`assets/js/lib/` 两份来源冲突**：骨架 `app/src/main/assets/js/lib/`（APK 解码，5 个文件与上游不同）vs `quickjs/src/main/assets/js/lib/`（上游），打包时同名 assets 的取舍待定。
5. **pyramid/youtube 的 dex 实证**：需反混淆比对才能确认 5.1.6 dex 内是否真有 pyramid/youtube 逻辑；okcaptain 2.5.8 的 `pyramid/`、`youtube/` 目录结构也待浏览器 agent 或浅克隆枚举。
6. **chaquo Python 版本**：上游写 3.10，APK 内为 3.8，差异待确认。
7. **不要从 5.9.3 抄任何东西**：本次全程未引用 5.9.3；后续恢复 app 其余源码时同样以锚点 `0848ae16` 为准。

## 9. 模块接线 — ✅ 已完成（用户决定：project 依赖，模块 minSdk 降到 23，2026-12-08）

未构建 APK，未 push GitHub，未生成 keystore，未实际编译（本机无 Android SDK/Gradle Wrapper），只做了静态核对。

### 9.1 `:app` 实际 import 的模块（grep 实测，`app/src` 全树）

| 模块 | 被 import 的包 | `:app` 引用文件 | import 条数 |
|---|---|---|---|
| catvod | `com.github.catvod.*` | 91 个文件 | 138 |
| chaquo | `com.fongmi.chaquo.*` | `api/loader/PyLoader.java` | 1 |
| quickjs | `com.fongmi.quickjs.*` | `api/loader/JsLoader.java`（`crawler/Loader`、`utils/Module`） | 2 |
| forcetech | `com.forcetech.Util` | `player/extractor/Force.java` | 1 |
| jianpian | `com.p2p.P2PClass` | `player/extractor/JianPian.java` | 1 |
| thunder | `com.xunlei.downloadlib.*` | `player/extractor/Thunder.java` | 4 |
| tvbus | `com.tvbus.engine.Listener`、`TVCore` | `player/extractor/TVBus.java` | 2 |
| hook | `com.fongmi.hook.Hook` | `App.java`、`bean/Core.java` | 2 |
| **zlive** | `com.east.android.zlive.*` | **无**（Java 与 XML 全树 0 命中） | **0** |

注：forcetech 的 manifest 引用（`com.forcetech.service.P2PService`–`P9PService`、`com.gsoft.mitv.MainActivity`，见 `app/src/main/AndroidManifest.xml`）与上述 Java import 一致，进一步确认 forcetech 必须接线。zlive 唯一的类 `ZLive.java` 是 JNA 接口（`Native.load("core", …)`），在 `:app` 与各模块里均无调用方，属“有源码、无调用”，按任务要求先不接线，不猜测其调用方式。

### 9.2 改了哪些文件

**`settings.gradle`**（原有 `:app`、`:catvod`、`:chaquo`、`:quickjs` 保留，新增 5 行）：

```gradle
include ':app'
include ':catvod'
include ':chaquo'
include ':quickjs'
include ':forcetech'
include ':jianpian'
include ':thunder'
include ':tvbus'
include ':hook'
```

文件头“那三个模块还不存在”的过期注释已更新，改为说明接线决定、`:zlive` 未接线的原因、`other/` 不是模块、`pyramid/`/`youtube/` 只是 README 占位。

**`app/build.gradle`**（`dependencies` 段，catvod/chaquo/quickjs 三行保留，新增 5 行）：

```gradle
implementation project(':catvod')
implementation project(':chaquo')
implementation project(':quickjs')
implementation project(':forcetech')
implementation project(':jianpian')
implementation project(':thunder')
implementation project(':tvbus')
implementation project(':hook')
```

“模块不存在”的过期注释已更新，改为说明接线决定与“不要混用 `.aar`”。

### 9.3 minSdk 改动（9 个模块，全部 24 → 23）

| 模块 | 文件 | 改前 | 改后 | 位置 |
|---|---|---|---|---|
| catvod | `catvod/build.gradle` | `minSdk 24` | `minSdk 23` | `defaultConfig`，第 15 行 |
| chaquo | `chaquo/build.gradle` | `minSdk 24` | `minSdk 23` | `defaultConfig`，第 16 行 |
| quickjs | `quickjs/build.gradle` | `minSdk 24` | `minSdk 23` | `defaultConfig`，第 15 行 |
| forcetech | `forcetech/build.gradle` | `minSdk 24` | `minSdk 23` | `defaultConfig`，第 15 行 |
| jianpian | `jianpian/build.gradle` | `minSdk 24` | `minSdk 23` | `defaultConfig`，第 15 行 |
| thunder | `thunder/build.gradle` | `minSdk 24` | `minSdk 23` | `defaultConfig`，第 15 行 |
| tvbus | `tvbus/build.gradle` | `minSdk 24` | `minSdk 23` | `defaultConfig`，第 15 行 |
| zlive | `zlive/build.gradle` | `minSdk 24` | `minSdk 23` | `defaultConfig`，第 15 行 |
| hook | `hook/build.gradle` | `minSdk 24` | `minSdk 23` | `defaultConfig`，第 15 行 |

改动方式：每文件仅把 `defaultConfig` 里的 `minSdk 24` 改为 `minSdk 23`（单行），未改其他版本/依赖；minSdk 均直接写在各模块自己的 `build.gradle` 里，未用变量。改后全树 grep `minSdk 24` 为 0 处（模块与 `:app` 均为 23）。`other/` 没有 `build.gradle`，无 minSdk 可改，记录在此，不硬造。

### 9.4 `:app` 没用到的模块

- **zlive**：有 `build.gradle` 与 1 个 Java 文件（`ZLive.java`，12 行），但 `:app` 的 Java 与 XML 里 0 引用，各模块 Java 里也 0 引用。**未 include、未加 `implementation project(':zlive')`**，只把它的 minSdk 降到 23 以备将来接线。后续若反混淆比对证实 dex 里有调用，再补接线。
- **other**：不是 Gradle 模块（无 `build.gradle`，只有图片/示例配置/`bfg.jar`/`cleaner.bat`），不 include、不接线。
- **pyramid / youtube**：只有 README 占位目录，不接线（见 §4/§6）。

### 9.5 模块间依赖：无需补，已一一对应

各模块 `build.gradle` 里的 project 依赖（改动前已存在，本次未改）与它们 Java 代码的跨模块 import 完全对应：

| 模块 | `build.gradle` 里的 project 依赖 | Java 跨模块 import |
|---|---|---|
| chaquo | `implementation project(':catvod')` | `com.github.catvod.*` |
| quickjs | `implementation project(':catvod')` | `com.github.catvod.*` |
| forcetech | `implementation project(':catvod')` | `com.github.catvod.utils.*` |
| jianpian | `implementation project(':catvod')` | `com.github.catvod.utils.*` |
| thunder | `implementation project(':catvod')` | `com.github.catvod.*` |
| tvbus | `implementation project(':catvod')` | `com.github.catvod.*` |
| catvod | 无 | 无跨模块 import |
| hook | 无 | 无跨模块 import（仅 android/androidx） |
| zlive | 无 | 无跨模块 import（仅 JNA） |

**结论：模块间无新增依赖要补。** 除 catvod 外没有任何跨模块 import，`implementation project(':catvod')` 的 6 处已全部就位。

### 9.6 静态核对结果

- `settings.gradle` 的 include 清单：`:app`、`:catvod`、`:chaquo`、`:quickjs`、`:forcetech`、`:jianpian`、`:thunder`、`:tvbus`、`:hook`（9 个）。
- `app/build.gradle` 的 project 依赖清单：上述除 `:app` 外的 8 个，与 §9.1 的 import 表一一对应（每个被接线的模块在 `:app` 里至少有 1 条 import；每个有 import 的模块都被接线，唯独 zlive 0 import 未接）。
- 每个模块改后的 minSdk：9 个模块均为 23，`:app` 也是 23；`minSdk 24` 残留 0 处。
- “模块还不存在”的过期注释已从 `settings.gradle` 与 `app/build.gradle` 清除（grep 0 命中）。

### 9.7 仍不可编译的原因（接线后不变）

- 无 Android SDK、Gradle Wrapper、`local.properties`，未实际编译。
- mobile/res 与两个 flavor 的 `AndroidManifest.xml` 未恢复。
- `armeabi-v7a` 无 `.so`（仅 arm64-v8a 23 个）；另注意 forcetech、tvbus、zlive 的 ndk `abiFilters` 仍只含 `armeabi-v7a`，与 OKTV 的 arm64-v8a 分包策略有冲突，构建时需复核，本次未改。
- Hisense 包名分支（`com.hisen.android.tv`）未处理。
- 桩本身不可编译：`ConfigEvent` 类不存在（HomeActivity.onConfigEvent 桩）、DownloadActivity 的混淆类型、Manga 空壳。
- 无签名配置（按要求未生成）。
- `assets/js/lib/` 两份来源冲突（§3.4）与 chaquo Python 3.10 vs APK 内 3.8 的差异仍待定。
