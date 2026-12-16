# JADX 全量反编译补源码 — OKTV 5.1.6

日期：2026-12-08。基准：5.1.6 标准版 / 516，上游锚点 FongMi/TV `0848ae16a1f99bc1360d285c23df3bfdf63567fe`（2026-01-28）。
没有构建 APK，没有 push 到 GitHub，没有生成签名 keystore。

分报告（各路原始记录，以分报告为准）：

- 下载相关：[../rea-apk/jadx/report-download.md](sandbox://workspace/rea-apk/jadx/report-download.md)（102 行）
- 电视版 Setting* / History / ConfigEvent：[../rea-apk/jadx/report-leanback-configevent.md](sandbox://workspace/rea-apk/jadx/report-leanback-configevent.md)（195 行）
- pyramid / youtube 实证与方法数差异：[../rea-apk/jadx/report-evidence.md](sandbox://workspace/rea-apk/jadx/report-evidence.md)（193 行，含附录逐类缺名全表）

## 0. 反编译方法与可信度

- 工具：JADX CLI **1.5.6**，新装在 `~/workspace/tools/jadx-cli/`（`jadx-1.5.6.zip`，70M，来自 GitHub skylot/jadx releases）。
  注意：此前已有的 `~/workspace/tools/jadx-headless-mcp-0.8.0-all.jar` 只是 MCP server（`--help` 显示 `jadx-headless-mcp [--transport stdio|http]`），不能输出文件树，故另装 CLI。
  命令（JAVA_HOME 为 Temurin JDK 17，见 `~/workspace/rea-apk/env.sh`）：
  `jadx --no-res -j 4 -d ~/workspace/rea-apk/jadx/mobile ~/workspace/user/files/mobile-arm64_v8a-5.1.6_1_2waj.apk`
  `jadx --no-res -j 4 -d ~/workspace/rea-apk/jadx/leanback ~/workspace/user/files/leanback-arm64_v8a-5.1.6_2_5m6r.apk`
  日志：`~/workspace/rea-apk/jadx/mobile.log`、`leanback.log`。
- 输出（只放 `~/workspace/rea-apk/jadx/`，没有塞进项目仓库）：
  手机版 `mobile/sources/` **8635 个 .java**（APK 共 8636 类），电视版 `leanback/sources/` **8681 个 .java**（8682 类）。
  两边 jadx 退出码都是 3 = 完成但有错误；各 44 个错误，唯一一条 ERROR 行是 `Failed to load class data … libjnidispatch.jnilib`（JNA 原生库，非 Java 类）。
  本次涉及的类在日志里均无报错（download/manga/C0571/C0570、六个核对类均无反编译错误记录）。
- 原则（全程执行）：诚实反编译，不编造。R8 混淆名原样保留，读不懂的标 TODO/未知，不猜方法体；
  上游已有原文的文件没有用反编译版覆盖，只有 APK 独有的才按反编译写。
  可信度分级：**完整还原**（方法体逐行有 dex 证据）、**高置信**（调用点/逻辑/字符串证据支持的改名）、**TODO**（写不出来的部分，文件头与行内注释逐项列出）。
- 一个系统性前提：R8 除生命周期 / EventBus / 接口覆写方法外几乎全改名，jadx 输出的方法全部显示为 `public`
  （R8 放宽可见性 + jadx 还原所致），不能据此判断上游可见性；R8 还会把方法内联进调用点、外联到合成类、
  把多个类合并进一个类（如 4 个 extractor 合并为 `J3/c`、BaseActivity 合并进 `P3/b`/`M3/b`），
  因此“dex 类内方法数 < 上游”不等于“功能缺失”（详见 §6）。

## 1. 补了什么

### 1.1 DownloadService — 新建，完整还原

- 文件：`app/src/mobile/java/com/fongmi/android/tv/service/DownloadService.java`（152 行）
- dex 6 个方法（`a`/`b`/`onBind`/`onDestroy`/`onStartCommand`/`onTaskRemoved`）+ 1 个私有 md5 助手；
  字段 2 个 dex 静态字段（`f12499i` 服务单例、`f12500n` 通知 id 分配器，从 666 起）+ 1 个本地化通知 id 表。
  包名与 manifest 一致，dex 里的类就在该包下，无混淆。可信度：**完整还原**。
- 唯一翻译：dex 的通知类是 R8 混淆后的 `NotificationCompat`，直接用公开 API，字段映射逐项核对过
  （flag 2/8/16、group `com.fongmi.android.tv.DOWNLOAD`、渠道 `"default"` 由上游 `Notify` 创建）；
  通知 id 表从共享 holder `U3.p.f7206a.f9590n` 本地化（全 dex 核查只有本类读写，行为等价）。
  `onDestroy()` 的 dex 原文没有 `super.onDestroy()`，原样保留。
- 关系：本服务只做进度通知，不跑下载；前台通知 id 固定 666，`START_STICKY`；`onTaskRemoved()` 时 `stopSelf()`；
  `DownloadActivity.onDestroy()` 会 `stopService` 停掉它。

### 1.2 DownloadActivity — 桩改写为完整还原（10/10 方法体）

- 文件：`app/src/mobile/java/com/fongmi/android/tv/ui/activity/DownloadActivity.java`（292 行）
- 9 个 Activity 方法 + 监听字段里的 8 个 `DownloadListener` override；字段 5 个，混淆名保留。
  可信度：**方法体完整还原**，其中 6 个方法不依赖下载库、可直接采用；4 处依赖库内部行为的调用已按 dex 原文写进文件头 TODO 与行内注释。
- **纠正了桩的两处方法映射错误**（均以 dex 的 `@Override` 标注为准）：
  `N()` = `initEvent()`（桩标“用途未知”）；`q()` = `onBackPressed()`（桩标成 `initEvent()`，错），
  按仓库 BaseActivity 落笔为 `onBackInvoked()`；另补了桩缺失的 `ui.base.BaseActivity` import。
- 关系：`initView()` 启动 `DownloadService`（API 26+ 用 `startForegroundService`），建 `RecyclerView` + `DownloadAdapter`，
  从 Room（`Download.get()`）读记录、再为每条建一个 `VideoTaskItem(url, vodName, "default")`；
  `initEvent()` 延迟 1 秒注册全局下载监听；监听回调经 `S(item)` 把新状态 post 到主线程、替换 Adapter 里对应的任务并刷新；
  `onDownloadProgress` 按 1000ms 节流后调 `DownloadService.b()` 更新通知，`onDownloadSuccess` 调 `b(100, ...)` 取消通知；
  “删除”菜单：未在删除模式时进删除模式，已在删除模式时弹确认框（与上游 `HistoryActivity.onDelete()` 同款）。

### 1.3 DownloadAdapter + 下载队列/模型类 — 新建

- `app/src/mobile/java/com/fongmi/android/tv/ui/adapter/DownloadAdapter.java`（237 行）：
  来源 `adapter.n`（jadx `C0571n.java`），类名 DownloadAdapter 是按用途推断的还原名（dex 只有混淆名 `n`），高置信；
  7 个方法 + 4 个字段；`onBindViewHolder` 全部状态分支完整还原（PREPARE/PENDING、START/DOWNLOADING、SUCCESS、ERROR/PAUSE 等）。
  方法名还原依据：dex 的 `J.java` 逐项证明 `d()`=notifyDataSetChanged 等；`o()`→`setDelete` 与 `HistoryAdapter` 同款。
- `app/src/main/java/com/fongmi/android/tv/bean/Download.java`（188 行）：
  字段 6 个（`createTime` / `header` / `id` / `url` / `vodName` / `vodPic`），方法 22 个 dex 方法 + 1 个私有 md5 助手；
  `id = md5(url)`。放在 main（电视版 dex 里也有完全相同的类，属共享代码）。可信度：**字段与方法完整还原**。
  Room 注解与 DAO 接线按仓库惯例与 dex SQL 原文还原（`SELECT * FROM Download ORDER BY createTime DESC` 等）；
  dex 的 `Download.java` 上看不到 Room 注解，但 jadx 对本 APK 的 Room 注解均未显示（dex 的 `History.java` 同样看不到 `@Entity`，而它确是实体），故按惯例补了 `@Entity` / `@PrimaryKey`。
- `app/src/main/java/com/fongmi/android/tv/db/dao/DownloadDao.java`（38 行）：3 个方法，SQL 是 dex 原文。
- 队列本身在第三方库内（见 §2.1），未抄库类进仓库。

### 1.4 MangaActivity — 核实为空壳，如实记录

- 文件：`app/src/mobile/java/com/fongmi/android/tv/ui/activity/MangaActivity.java`（36 行，桩改写）
- 反编译结论：**dex 里就是空壳**——全类只有 1 个方法（`getBinding()`，dex 名 `M()`，直接返回 `null`）、0 个字段、0 个内部类、无显式构造器；
  没有 `initView` / `initEvent` / `setSupportActionBar` 等任何其他 override（桩文件头里推测的 `O(Bundle)` / `q()` 在 dex 里不存在，已删除）；
  全 dex 检索没有任何类引用它（只有它自己与 manifest 声明）；也没有对应的 `activity_manga.xml` 布局。
  注意：按 `BaseActivity.onCreate()` 的流程，`getBinding()` 返回 `null` 会在 `setContentView(getBinding().getRoot())` 处空指针——
  dex 的 `BaseActivity` 同样是 `setContentView(M().getRoot())`，所以启动本 Activity 在 APK 里同样会崩溃。这是一个占位 Activity，**没有编逻辑**。

### 1.5 电视版 3 个 Setting*Activity — 新建

| 文件 | 行数 | dex 方法/字段 → 本文件方法/字段 | 还原情况 |
|---|---|---|---|
| `app/src/leanback/java/.../ui/activity/SettingDanmuActivity.java` | 188 | 3/3 → 10/3 | 开关/循环类（danmu_load、danmu_speed、danmu_control）完整还原；~~3 个滑块框（字号/行数/透明度）因 dex 框工厂是 R8 合并类而留 TODO~~ **已补（2026-12-10，见 §11）**：新建通用 SliderDialog，初值/回调按 dex h.a() case 3/2/1 |
| `app/src/leanback/java/.../ui/activity/SettingCustomActivity.java` | 402 | 5/7 → 9/7 | 19 行点按 + 2 行长按全部定位（JADX 把同一匿名类复制了 19 份，本文件去重为单分发方法）；开关/循环类 12 行已还原，~~7 个框留 TODO~~ **已补（2026-12-10，见 §11）**：新建 SliderDialog / SelectDialog / DisplayDialog / HomeButtonsDialog + bean/Button；长按恢复速度（1.0/3.0）已还原 |
| `app/src/leanback/java/.../ui/activity/SettingBackupActivity.java` | 177 | 3/2 → 7/2 | mode 循环、权限请求已还原；~~恢复列表框与备份执行体留 TODO~~ **已补（2026-12-10，见 §11）**：复用 RestoreDialog（宽 0.6f）+ AppDatabase.backup(Callback) |

- 行名由绑定类构造参数顺序与 inflate 顺序一一对应核对；配置键与取值（danmu_size/danmu_line/danmu_alpha/danmu_control/danmu_load/danmu_speed 等）均有 dex 证据。
- dex 的空标记接口（Danmu 的 `p171z3.f/g/e`、Custom 的 `p171z3.l/j/b/r`）是滑块框工厂对 Activity 的宿主类型断言，原名不可恢复，本文件不写 `implements`，已在文件头记录。
- ~~仍缺：4 个布局未恢复（`activity_setting_danmu/custom/backup.xml` 只在 apktool 解码目录），故 4 个 `*Binding` 待生成，4 个文件目前不可编译。~~ **已恢复（2026-12-09，见 §10）**：4 个布局已从 leanback APK apktool 解码恢复进 leanback res，id 与 Java 引用逐项对上；4 个 `*Binding` 待编译时生成。

### 1.6 leanback 版 HistoryActivity — 新建

- 文件：`app/src/leanback/java/com/fongmi/android/tv/ui/activity/HistoryActivity.java`（161 行）
- dex 7 方法/2 字段 → 本文件 9 方法/2 字段（`setRecyclerView`/`onDelete` 从 dex 的 L()/K() 中拆出）。
- 与手机版上游原文逐项核对，差异已全部列出（文件头）：无 `static start(Activity)`、无菜单方法、无 `onSync()`、
  不实现 `HistoryAdapter.OnClickListener`（点击/删除处理在 dex 合并 Adapter `q` 内部，与手机版行为等价）、
  `onRefreshEvent` 除 HISTORY 外还响应 SIZE、`onDestroy()` 多出 `RefreshEvent.history()`、
  删除按钮失焦/GONE 分支、`initView` 不调 `mAdapter.setSize(...)` 等；无法判定的逐项列在文件头。
- ~~仍缺：布局 `activity_history.xml` 未恢复进项目 leanback res（`ActivityHistoryBinding` 待生成）；~~ **已恢复（2026-12-09，见 §10）**（`ActivityHistoryBinding` 待编译时生成）；
  ~~leanback 版 HistoryAdapter 不存在（只有 mobile 版，构造取 OnClickListener，与 dex 的 `q(HistoryActivity)` 构造不一致；需新建，二选一方案已写在文件头）。~~ **已新建（2026-12-10，见 §12，选方案（a））**。

### 1.7 ConfigEvent — 新建类，两个桩已填实

- 文件：`app/src/main/java/com/fongmi/android/tv/event/ConfigEvent.java`（96 行；字段 1 个，方法 6 个，内嵌 `Type` 枚举 5 值）
- **结论：不是已存在类的改名/别名，是 APK 独有的新事件类。**
  参数类型 `w3/d`（电视版）/ `z3/d`（手机版）只有 1 个 Type 字段，Type 只有 5 个值 COMMON/VOD/LIVE/WALL/BOOT（枚举常量名未被混淆）；
  项目 8 个已有事件类逐一比对均不匹配，上游 5.1.6 event 包也只有那 8 个文件。
  类名 "ConfigEvent" 仍是按方法名推测的去混淆名（无 mapping.txt，不可恢复），文件头已注明。
  `vod()` 静态方法有 dex 证据（手机版 `D()` + 10 余处调用）；其余 4 个值在 dex 里均为直接 `new`，故不补 helper。
  电视版 `w3/d` 无任何静态方法（两版不对称，已记录）。
- 两版 BaseActivity 各 +1 个 `onConfigEvent` 方法（文件头已注明不再是“上游原文”）；
  两版 HomeActivity 的桩已填入 dex 方法体，`@Subscribe` 改为 `@Override`（订阅登记在基类，见下），文件头旧注已清除。
  桩的签名**无需纠正**：参数类型确为 ConfigEvent，与 phase 2 的推测一致。
- 方法体（dex 证据）：VOD → post `RefreshEvent.config()`（手机版；电视版另发 `RefreshEvent.history()` + 重载 logo，调本类 `setLogo()`）、
  COMMON → `setNavigation()`（手机版）、BOOT → `LiveActivity.start(this)`（两版均调本类已有方法）。
  WALL 由 super（BaseActivity）处理。
- BaseActivity 的取舍：dex 里 WALL→`Q()` 是重载窗口背景（含 gif/视频壁纸），且 APK 两版均无 CustomWallView；
  但项目按上游恢复已用 CustomWallView 负责壁纸，为不冲突，本方法改为桥接 `RefreshEvent.wall()`（等价重载），
  `Q()` 原文已记录在分报告 §3.3，是否另行恢复由集成阶段决定。
- 附：RefreshEvent 的 dex int 映射表（R8 枚举→int）：CONFIG=1、VIDEO=2、HISTORY=3、KEEP=4、SIZE=5、LIVE=6、DETAIL=7、PLAYER=8、
  SUBTITLE=9、DANMAKU=10、VOD=11；**WALL 无对应值**——上游顺序去掉 WALL 后按 ordinal+1 自洽，APK 里壁纸刷新不走 `RefreshEvent.wall()`，而走 `ConfigEvent(WALL)`。
- ~~未加入：leanback SettingActivity 的 onConfigEvent（dex 体已核对：super + COMMON→`S()` + 刷新 3 个描述文字），
  但 `S()`（异步配置重载）未能映射，强行加入会丢行为；手机版 SettingFragment 的同名方法同理。待 `S()` 映射清楚后补。~~
  **已补（2026-12-11，见 §13）**：`S()` 查清是 `setCacheText()`（后台算缓存大小 + 回主线程写 cacheText），
  不是配置重载；两个 `onConfigEvent` 已按 dex 写入项目（leanback SettingActivity + 手机版 SettingFragment）。

## 2. 关键发现：下载引擎是第三方库

- 下载引擎是 **JeffMony VideoDownloader**（`com.github.JeffMony:VideoDownloader`，文档写 5.8.0；APK 实际用的版本从 dex 看不出）：
  证据：`Y4.c` 的 `toString()` 自称 `VideoTaskItem[Url=...]`；日志 tag 全是 `video_downloader`；
  `U4.d` 是单例下载管理器；`U4.f` 是监听基类，`O3.c` 的 8 个 override 逐字对应
  `onDownloadDefault / onDownloadError / onDownloadPause / onDownloadPending / onDownloadPrepare / onDownloadProgress / onDownloadStart / onDownloadSuccess`；
  状态整数 -1/0/1/2/3/5/6/7 与官方文档的 `VideoTaskState` 表完全一致。
- 影响：`U4.*` / `Y4.*` 等都是该库的内部类（已混淆），**没有抄进仓库**；涉及它们调用的地方一律按 dex 原文写进注释、列 TODO，不编造替代实现。
  包名 `com.jeffmony.downloader` 是按该库常规布局写的，接入依赖时须核对；`VideoTaskItem` 的 getter 名与 3 参构造器也须对照接入版本核对。
- 下载任务队列在库内部（`U4.d` = `VideoDownloadManager` 单例、`U4.e` = `DownloadQueue`、`Y4.c` = `VideoTaskItem`）。
  应用侧只持有两份平行列表：Room 里的 `Download` 记录与库的 `VideoTaskItem`，由 `DownloadActivity.S()` / 回调保持同步。
- **依赖已接入（2026-12-08，见 §7）**：5.8.0，JitPack，`mobileImplementation`；包名已按 5.8.0 修正
  （`VideoTaskItem`/`VideoTaskState` 在 `model`，`DownloadListener`/`IDownloadInfosCallback` 在 `listener`）。

## 3. 没补出来的部分及原因

1. **JeffMony VideoDownloader 依赖已接入（2026-12-08，见 §7）**。此前最大缺口已解决：
   5.8.0 + JitPack + `mobileImplementation`；`VideoTaskItem` 4 参构造器、`getFilePath()` 等已按 5.8.0 写实。
   仍不可编译的唯一下载相关原因是 `VideoActivity.c1`（见下条）。
2. **4 处库内部调用已按 5.8.0 公开 API 写出（2026-12-08，见 §7）**：UI 监听表注册/移除 + Handler 消息 100
   → `fetchDownloadItems(this)` / `removeDownloadInfosCallback(this)` + `IDownloadInfosCallback.onDownloadInfos()`；
   “删除全部”→ `deleteAllVideoFiles()`；Adapter 点击开始/暂停/删文件 → `startDownload(item, headers)` /
   `pauseDownloadTask(item)` / `deleteVideoTask(item, true)`。仍未写出的只有 `onBindViewHolder` 末尾
   “未入队待下载任务调 `d()`”一句（队列实例无公开 getter，见 §7）。
3. ~~**`VideoActivity.c1` 8 参重载未恢复**（上游只有到 7 参的 `start()`，第 8 参含义未知；调用以原文留在 Adapter 里标 TODO）。~~
   **已恢复（2026-12-08，见 §8）**：第 8 参是 `download` 布尔（`putExtra("download", z9)`），
   手机版 `VideoActivity` 已新增 `start(..., boolean collect, boolean download)` 8 参重载，
   DownloadAdapter 的 SUCCESS 分支已改调新重载并通过静态核对。`O3/t.java:79,82` 的消费侧
   （download=true 时清空 Vod 名称/图片）已补进项目手机版 `setDetail(Vod)`，见 §8.4。
4. ~~**`AppDatabase` 接线未做**~~ **已接线（2026-12-09，见 §9）**：`Download` 实体已加进 `AppDatabase` entities，
   `getDownloadDao()` 已加；版本 35→36，MIGRATION_35_36 建 Download 表（上游 35.json 无此表，APK 的 `AppDatabase_Impl` 表清单里有；
   dex 看不到 APK 的数据库版本号，本分支是重建开源分支、不是原 APK 的升级包，故升到 36）。36.json 待首次编译时由 Room 生成。
5. ~~**启动入口未知**：全 dex 无任何类显式启动 `DownloadActivity`，`Download` 记录的写入入口也找不到
   （可能在 44 个未反编译的错误类里，或经字符串/反射启动）。~~
   **已查实（2026-12-11，见 §14）**：旧结论错了——不是“找不到”，是当时只按类名搜、没追 R8 合并的通用分发类。启动入口有 2 处：① 手机版 `VideoActivity` 详情页 `R.id.download` 按钮（dex `VideoActivity.java:3472-3473`，捕获值 25 的 `O3.q` 监听，体在 `:3798-3810`）→ 以下载模式打开 `EpisodeGridDialog`（`C0267t`，`f6422C0=true`，`R3/C0267t.java:71`）→ 对话框的下载按钮（`D4/b.java:91`，case 3）显式 `startActivity(DownloadActivity)`；② 首页 `VodFragment` 工具栏下载图标 `R.id.download`（dex `S3/G.java:1682-1683`，捕获值 9 的 `S3.C` 监听，体在 `:327-328`）显式 `startActivity(DownloadActivity)`（带 `FLAG_ACTIVITY_NEW_TASK`）。`Download` 写入入口是解析回调链：选集点击 → `O3/t.java` default 分支置 `vodName`（`:282`）→ 解析任务 → 结果回 `O3/t.java` case 4（`:198-235`）→ 解析对话框 `B0/t.n()`（`:497`）→ 主线程 `A0/k0.java:48` → 单例 `N6/m.n()`（`U3/f.java:46`）→ `N6/m.c()`（`N6/m.java:82-97`）：内置下载开 → `new Download(vodName, vodPic, url, headerJson).save()`（`:94`）+ `VideoDownloadManager.startDownload`（`U4/d.java:254` 的 `h()`）；内置下载关 → 1DM 外跳（`U3/f.java:103` 的 `b()`）或提示下载 1DM。44 个 JADX 错误类与此无关（见 §14.6：44 个错误全是 JNA `libjnidispatch.jnilib`，无 Java 类反编译失败）。
6. ~~**13 处对话框 TODO**（5 个滑块框、6 个列表框、恢复出厂确认动作、备份执行体）：dex 框由 R8 合并的通用工厂类
   （`o`/`P5.c`/`D0.M`，按 int 分发）创建，项目无等价物；框体参数已全部定位并写在各文件 TODO 里，待新建 Dialog 后补。~~
   **已补（2026-12-10，见 §11）**：13 处全部填实——新建通用 SliderDialog / SelectDialog、DisplayDialog /
   HomeButtonsDialog + 3 个适配器 + bean/Button，复用 DohDialog / RestoreDialog 模式与
   AppDatabase.backup(Callback)；框体参数（布局名、select 数组、初值、回调、框宽）均按 dex。
7. ~~**4 个布局未恢复**（`activity_setting_danmu/custom/backup.xml`、`activity_history.xml` 只在 apktool 解码目录），
   故 4 个 `*Binding` 待生成，4 个新文件目前不可编译。~~ **已恢复（2026-12-09，见 §10）**：4 个布局已从 leanback APK apktool 解码恢复进 leanback res，id 与 Java 引用逐项对上；4 个 `*Binding` 待编译时生成。
8. ~~**leanback HistoryAdapter 不存在**（只有 mobile 版，构造不一致），需新建，二选一方案已写在文件头。~~ **已新建（2026-12-10，见 §12，选方案（a））**。
9. ~~**leanback SettingActivity 的 onConfigEvent 未加入**（`S()` 未能映射，见 §1.7）；手机版 SettingFragment 的同名方法同理。~~ **已补（2026-12-11，见 §13）**：`S()` 是 `setCacheText()`，两个方法均已写入。
10. **md5 十六进制格式**：`DownloadService` 与 `bean/Download` 各写了一个私有 `md5()`，前导零是否补齐未从 dex 完全确认；本分支内自洽即可。

## 4. pyramid / youtube 的 dex 实证

- **pyramid：不存在（可信度高）。** 手机 + 电视两棵反编译树（sources + resources）全树 grep，
  `pyramid` / `Pyramid` / `PYRAMID` / `PyramidStore` / `py.json` 均为 **0 命中**，也无 `*pyramid*` 文件名。
  字符串常量不受 R8 混淆影响，若有独立模块/aar 应留痕。okcaptain/TV 2.5.8 有 pyramid 目录是更早版本的事，不能作 5.1.6 证据。
  两个占位 README 已按实证更新：`pyramid/README.md` 写明“5.1.6 APK 中不存在”。
- **youtube：没有独立模块；播放能力存在，形态是“应用内 extractor + NewPipeExtractor 库”（可信度高）。**
  `youtube` 不区分大小写每 flavor 命中 14 个文件，全部是：(a) NewPipe 自身的
  `org.schabi.newpipe.extractor.services.youtube.*` 及混淆后的同包类、`ServiceList` 注册 `"YouTube"`；
  (b) 一个 R8 合并类——手机版 `J3/c.java`、电视版 `G3/c.java`，以 int 字段区分 Proxy/Push/Strm/**Youtube** 四个 extractor，
  case 3 的 `match()`（`youtube.com`/`youtu.be`）与 MPD 拼装模板与上游 `player/extractor/Youtube.java` 逐段一致。
  项目已恢复的上游 `Youtube.java` 与 dex 逻辑一致，**无需另建模块**。
  `youtube/README.md` 已按实证更新。

## 5. 方法数差异核对

口径：只计顶层类直接成员，不计匿名内部类、lambda 体、内部类方法；R8 除生命周期/EventBus/接口方法外几乎全改名，
故按名比对只认得出保留原名的方法，其余靠签名轮廓 + 调用点/逻辑证据抽查。

| 类 | 上游方法数 | dex 方法数 | 同名 | 结论 |
|---|---|---|---|---|
| 手机 VideoActivity | 210 | 91 | 16 | R8 改名+内联+外联；功能在 |
| 手机 LiveActivity | 138 | 61 | 14 | 同上；`getHome()`→静态 `X()`、`start()`→`z0()` 有调用点证据 |
| 手机 HomeActivity | 23 | 13 | 6 | 大部分可映射；**onRefreshEvent 真缺失** |
| 电视 VideoActivity | 180 | 87 | 12 | 同手机；`file()`→`D0`、`start`→`b1/c1` |
| 电视 LiveActivity | 125 | 58 | 10 | 同手机；`getHome()`→`W()`、`start()`→`C0()` |
| 电视 HomeActivity | 48 | 24 | 9 | 大部分可映射；**无 onCreate、无 SplashScreen 调用** |

关键证据：9 个静态入口（push/file/cast/collect/start×5）坍缩为 `b1/c1`（另手机 `C0`=push、`d0`=file），
调用点直接调 `b1/c1` 并补齐缺省参数（如 `R3/F.java:80` 调 `b1(…, null)`）；`onNavigationItemSelected` 被外联到合成类
`androidx/core/widget/g.k(MenuItem)`；`setTraffic` 的 `setSpeed` 在 dex 内出现 6 处（已内联）；`onConfigEvent` 两 flavor 均有真实方法体。

**本次发现的已确认分支差异（相对锚点 0848ae16）：**
① 手机版 `VideoActivity.start()` 多一个 `download` 布尔 extra（已恢复为 8 参重载，见 §8）；
② 手机版 HomeActivity 删 `onRefreshEvent`（EventBus 编译期索引 `p180z3/f.java` 亦无登记，R8 删不掉索引登记的方法，故为源码级差异；功能由 `onConfigEvent(COMMON)` 替代；电视版保留）；
③ 电视版 HomeActivity 删 `onCreate` 里的 `SplashScreen.installSplashScreen`（电视全树 0 命中，无反编译错误）；
④ `onConfigEvent` 为 OKTV 自有方法；
⑤ BaseActivity 被 R8 合并进手机版 `P3/b.java` / 电视版 `M3/b.java`（模板钩子 `M/N/O` 与 `K/L`）。

**无法判定的清单**（分报告 §4，全 8 项；附录有逐类缺名全表）：
VideoActivity 私有方法 1:1 映射（手机 ~147、电视 ~138 个中的绝大多数）；LiveActivity 同理（手机 85、电视 84 个）；
手机 HomeActivity 的 `getCallback`、`loadLive`、`openLive`、`checkOrientation` 精确映射；
电视 HomeActivity 的 30 余个方法精确映射；外联版 `onNavigationItemSelected` 同项重复点击返回 `true` vs 上游 `false` 的返回值差异；
`ConfigEvent` 类与枚举的原始全限定名；`RefreshEvent` int 映射个别值；口径外差异（外联到他类的逻辑与并入类内的 lambda 体未逐一清点，
dex 方法数差额不得直接解读为删除数）。

## 6. 仍缺什么（汇总）

- JeffMony 依赖已接入并核对（见 §7）→ `VideoActivity.c1` 已恢复（见 §8）→ ~~`AppDatabase` 接线与版本/迁移决定~~已接线（见 §9，版本 35→36）→ ~~找到启动入口与 `Download` 写入入口~~**已查实（2026-12-11，见 §14）**。
- 13 处对话框 TODO ~~待新建 Dialog 后补~~ **已补（2026-12-10，见 §11）**；~~4 个布局恢复进 leanback res~~已恢复（2026-12-09，见 §10）；leanback HistoryAdapter ~~新建（二选一待定）~~**已新建（2026-12-10，见 §12，选方案（a））**；
  leanback SettingActivity 与手机版 SettingFragment 的 onConfigEvent ~~待 `S()` 映射清楚后补~~ **已补（2026-12-11，见 §13）**。
- 仍不可编译的老原因不变：无 Android SDK/Gradle Wrapper，`armeabi-v7a` 无 `.so`，Hisense 包名分支未处理，
  `ConfigEvent` 桩已解决（本任务），DownloadActivity 混淆类型已解决（本任务，待 JeffMony 接入），Manga 空壳已核实（dex 里就是空壳）。
  另：forcetech/tvbus/zlive 的 ndk `abiFilters` 仍只含 `armeabi-v7a`，构建时复核。

## 7. JeffMony VideoDownloader 依赖接入（2026-12-08）

### 7.1 选定版本与证据

- **选定：5.8.0**，JitPack 坐标 `com.github.JeffMony:VideoDownloader:5.8.0`。
  源码取自 GitHub codeload tarball（`~/workspace/rea-apk/jeffmony/5.8.0/`，SHA256
  `3dd21b8186d2de9ed0a58cdd76da2217db8bec9aeab8d30fac3e924b46a96657`），只读核对，未 clone 进仓库。
- GitHub tags（API，2026-12-08）：1.0.0、2.0.0、3.0.0、4.0.0、4.1.0、4.2.0、5.0.0、5.1.0、5.2.0、5.3.0、
  5.4.0、5.5.0、5.6.0、5.7.0、**5.8.0**、6.0.0、6.1.0；无 GitHub releases。官方 README 写明的就是 5.8.0。
- **版本窄化证据（tarball 逐版 diff）**：
  - `isPendingTask()`：5.5.0 只认 PENDING，5.6.0+ 认 PENDING||PREPARE；dex 的 `b()` 是后者 ⇒ **≥ 5.6.0**。
  - 5.6.0 与 5.7.0 的库源码逐字节相同（`diff -rq` 无差异）；5.7.0→5.8.0 只改内部 manager/task 逻辑
    （成功回调 guard、`removeMessages(MSG_DOWNLOAD_PROCESSING)` 位置），公开 manager API 在 5.5.0–5.8.0 完全相同。
  - 6.0.0/6.1.0 重构（`downloader/` 目录改 `library/`），与 dex 包结构不符，排除。
  - Tag 日期：5.6.0 2021-06-18、5.7.0 2021-06-21、5.8.0 2021-06-28。
  - 结论：dex 与 **5.6–5.8 的公开 API 一致**，取 5.8.0（5.x 最后一个 tag，且是 README 文档版本）。
- **重要限定：dex 的库不是原版 5.8.0 的 AAR，而是改过/内联过的版本**——没有任何 tag 的原版源码是这样：
  `VideoTaskItem` 字段公开、无 getter、3 参构造器、配置类无参构造、`dispatchDownloadInfos()` 直接把回调
  元素强转成 `DownloadActivity` 调 `S()`。最合理解释是 R8 内联（getter 内联、字段去私有化、恒为 `""` 的
  coverUrl 参数被删）+ OKTV 分支本地改动（dispatch 改调应用类）。因此**不能拿 dex 的这些形态去反推版本号**，
  恢复时一律按 5.8.0 公开 API 写；两处行为差异已在应用层对齐（见 §7.3）。

### 7.2 API 核对表（dex 用的名 vs 5.8.0 源码里的名）

| dex 用法 | 5.8.0 源码 | 结论 |
|---|---|---|
| `VideoDownloadManager.getInstance()` | 同名，`com.jeffmony.downloader` | 一致 |
| `setGlobalDownloadListener(listener)` | 同名（`@NonNull DownloadListener`） | 一致 |
| `DownloadListener` 8 个 override（Default/Error/Pause/Pending/Prepare/Progress/Start/Success） | 同名 8 个 + 第 9 个 `onDownloadSpeed`（基类空实现，不 override 无影响） | 一致 |
| `VideoTaskState` 常量 -1/0/1/2/3/5/6/7 | PENDING -1、DEFAULT 0、PREPARE 1、START 2、DOWNLOADING 3、SUCCESS 5、ERROR 6、PAUSE 7（另有 PROXYREADY 4、ENOSPC 8，dex 未用） | 一致 |
| `VideoTaskItem` 包名 `com.jeffmony.downloader` | 在 `com.jeffmony.downloader.model` | **不一致，已修正 import** |
| `VideoTaskState` 包名 `com.jeffmony.downloader` | 在 `com.jeffmony.downloader.model` | **不一致，已修正 import** |
| `DownloadListener` 包名 `com.jeffmony.downloader` | 在 `com.jeffmony.downloader.listener` | **不一致，已修正 import** |
| `new VideoTaskItem(url, vodName, "default")` 3 参 | 只有 1 参 `(url)` 与 4 参 `(url, coverUrl, title, groupName)`；**没有任何 tag 有 3 参** | **不存在**。R8 把 coverUrl 内联成 `""` 后删参；已按 4 参写 `new VideoTaskItem(url, "", vodName, "default")`：coverUrl=""，title=vodName，groupName="default"（下载分组名） |
| `item.getUrl/getTitle/getPercent/getSpeed/getTaskState/getDownloadSize/getTotalSize/getCurTs/getTotalTs` | 全部存在（`getCurTs/getTotalTs` 返回 `int`，其余同 dex 用法） | 一致 |
| `item.getLocalFile()` | **不存在**，只有 `getFilePath()`（toString 里把 mFilePath 标为 "LocalFile"） | **不存在，已改成 `getFilePath()`** |
| dex `item.b()`（state -1 或 1） | `isPendingTask()`：5.6.0+ 为 PENDING\|\|PREPARE | 一致（≥ 5.6.0 的证据） |
| dex `item.c()`（reset） | `reset()` 同名 | 一致 |
| dex `item.clone()/equals()/toString()` | 同名；`equals` 比 url/title/groupName，`toString` 文本一致 | 一致 |

### 7.3 4 处库内部调用的公开 API 等价写法（已全部写出，除 1 项）

| dex 内部调用 | 5.8.0 公开等价写法 | 逐项对齐 |
|---|---|---|
| initEvent：`f7240s.add(activity)` + Handler 100；onDestroy：`f7240s.remove(this)` | `fetchDownloadItems(this)`（initEvent）+ `removeDownloadInfosCallback(this)`（onDestroy），Activity 实现 `IDownloadInfosCallback.onDownloadInfos()` | `fetchDownloadItems` 登记回调并发 MSG_FETCH_DOWNLOAD_INFO（=100）；`dispatchDownloadInfos()` 读库后调 `onDownloadInfos()`；本实现里每项 `S(item)` + `DownloadService.b(percent, url, title)`，与 dex 改版库的逐项行为相同（dex 是直接调 `S()`，公开版走回调接口） |
| “删除全部”：清缓存目录 + 清两张表 + Handler 101 | `deleteAllVideoFiles()` | 逐项相同：`clearVideoCacheDir()`（同一目录 `getExternalFilesDir("Video")/Download`）+ 两张 map clear() + 发 MSG_DELETE_ALL_FILES（=101）清库 |
| Adapter 点击开始：`manager.h(item, headers)` | `startDownload(item, headers)`（最接近的公开写法，非逐项等价） | 解析/开始流程相同；**差别**：dex 的 `h()` 先做入队 + 置 PENDING + 发 MSG_DOWNLOAD_PENDING（=1）再走解析，5.8.0 里这段前奏只在 1 参 `startDownload(item)` 里（但它丢请求头），2 参重载直接走解析。故此处无 `onDownloadPending` 回调、任务不进队列并发计数。请求头由 `parseHeaders()` 从 `Download.getHeader()` 的 JSON 解析（dex 的 `I7.g.G(I7.g.w(header))` 就是 Gson 解析 JSON 对象成 Map，属应用侧代码） |
| Adapter 点击暂停：`manager.d(item)` | `pauseDownloadTask(item)` + PENDING/PREPARE 时应用层先置 PAUSE 并刷新本行 | 在跑任务：等价（`pauseDownloadTask` 调任务的 `pauseDownload()` → `onTaskPaused` 置 PAUSE + 发消息 5）。PENDING/PREPARE 且未在跑：5.8.0 只做队列移除，不置状态不发回调；dex 是置 PAUSE + 发消息 5 → `onDownloadPause` → `S(item)` 刷新，故应用层按 dex 先置状态并 `notifyItemChanged(position)`，界面结果一致 |
| Adapter 删除：删磁盘文件 + 清两张表 + Handler 0 | `deleteVideoTask(item, true)` | 逐项相同：先 pause，按配置目录 + 清理后文件名删文件（与 dex 同一路径），清两张表，`reset()`，发 MSG_DOWNLOAD_DEFAULT（=0） |
| **未写出**：`onBindViewHolder` 末尾“PENDING/PREPARE 且不在队列里时调 `d()`” | 无等价写法 | `VideoDownloadQueue.contains()` 虽是 public，但队列实例是 manager 私有字段、无 getter，外部拿不到；缺的是“是否在队列里”这个判断，pause 本身有公开写法。意图不明（防野任务自启？），保留 TODO |

### 7.4 初始化（dex Startup 块，公开 API 还原）

- dex 手机版 `Startup.create()` 末尾直接给 manager 字段赋值：建 `Video/Download` 目录、配缓存根目录、建
  `video_download_info.db`（version 4）、起 `Video_download_state_thread` 线程与 Handler、设空默认监听。
  电视版 dex 的 Startup 里**没有**这段（电视版根本没有 JeffMony 库）。
- 还原：新建手机版独有的 `DownloadInitializer`（androidx.startup `Initializer`），`create()` 里
  mkdir + `initConfig(new VideoDownloadManager.Build(context).setCacheRoot(...).buildConfig())`
  + `setGlobalDownloadListener(new DownloadListener())`；5.8.0 的 `initConfig` 内部同样建 DB helper、
  起同名线程、建 Handler；`Build` 默认值（超时 60s、并发 3、不合并 M3U8）与 dex 未注明的值一致，未另设。
- 注册在 `app/src/mobile/AndroidManifest.xml`：向已有的 `InitializationProvider` 追加本类 meta-data
  （`tools:node="merge"`，与主 manifest 里 Startup 的注册方式一致）。
- **不能写进 `app/src/main` 的 `Startup.java`**：依赖是 `mobileImplementation`，leanback 变体没有该库，
  main 里引用它会让电视版编译失败。

### 7.5 改了哪些文件

- `gradle/libs.versions.toml`：加 `videodownloader = "5.8.0"` + `videodownloader = { module = "com.github.JeffMony:VideoDownloader", ... }`。
- `app/build.gradle`：加 `mobileImplementation libs.videodownloader`（**不是** `implementation`，理由：Download 只在手机版，
  leanback dex 无该库；见 §7.4。JitPack 仓库已在 `settings.gradle`）。
- `app/src/mobile/java/com/fongmi/android/tv/ui/activity/DownloadActivity.java`（332 行）：
  import 修正到 `model`/`listener` 包；实现 `IDownloadInfosCallback` + `onDownloadInfos()`；
  initView 3 参→4 参构造器；initEvent 加 `fetchDownloadItems(this)`；onDestroy 加 `removeDownloadInfosCallback(this)`；
  “删除全部”加 `deleteAllVideoFiles()`；文件头 TODO 1–4 标记已解决。
- `app/src/mobile/java/com/fongmi/android/tv/ui/adapter/DownloadAdapter.java`（295 行）：
  import 修正；`getLocalFile()`→`getFilePath()`；开始/暂停/删文件按 §7.3 写出；新增 `parseHeaders()`（Gson 解析请求头，
  Gson 经 `:catvod` 的 `api` 已在 classpath 上）；文件头 TODO 1/4/5/6 标记已解决，TODO 2/3 保留。
- `app/src/mobile/java/com/fongmi/android/tv/service/DownloadService.java`：只改文件头注释（依赖已接入；本文件不直接引用该库，无代码改动）。
- `app/src/mobile/java/com/fongmi/android/tv/DownloadInitializer.java`（新建，59 行）：见 §7.4。
- `app/src/mobile/AndroidManifest.xml`：加 `xmlns:tools` 与 `DownloadInitializer` 的 meta-data（`tools:node="merge"`）。
- 未动业务逻辑，未动其他依赖版本，未下载 `.aar`/`.jar` 进 `app/libs/`（走 JitPack 坐标）。

### 7.6 静态核对结果与仍缺什么

- **静态核对（未实际编译，无 Android SDK）**：仓库里全部 JeffMony 符号已用脚本逐项核对 5.8.0 源码，
  均存在（管理器 13 项、监听 9 项、VideoTaskItem 构造器/getter、VideoTaskState 常量，见 §7.2/§7.3）；
  旧包名 import 与 `getLocalFile()` 残留 0（仅注释里提及）；3 个改动文件括号平衡；mobile manifest XML 良构。
- **DownloadActivity 已能通过静态核对**（全部引用符号存在）；**DownloadAdapter 亦然**——
  SUCCESS 分支的 `VideoActivity.c1(...)` 调用已改调新恢复的 8 参 `start(..., collect, download)`
  （见 §8），全文件再无对 `c1` 的代码引用；两个改动文件括号平衡。
- 仍未写出：`onBindViewHolder` 末尾的队列成员判断（见 §7.3 末行）；
  ~~`AppDatabase` 接 Download 实体（版本/迁移未定）~~已接线（见 §9，版本 35→36）；~~启动入口与 `Download` 写入入口未知~~**已查实（2026-12-11，见 §14）**；~~13 处对话框 TODO~~已补（见 §11）；~~4 个布局未恢复~~已恢复（见 §10）。
- 运行时注意：`deleteAllVideoFiles()`/`startDownload()` 等都要求先 `initConfig`（否则 handler/DB 为 null 会 NPE），
  本任务已由 `DownloadInitializer` 在应用启动时完成；不要在别处重复 `initConfig`（会重建线程与 DB helper）。


## 8. VideoActivity.c1 8 参重载恢复（2026-12-08）

### 8.1 dex c1 方法体（手机版）

来源：`~/workspace/rea-apk/jadx/mobile/sources/com/fongmi/android/tv/ui/activity/VideoActivity.java:311-323`。

```java
public static void b1(Activity activity, String str, String str2, String str3, String str4, String str5) {
    c1(activity, str, str2, str3, str4, str5, false, false);
}

public static void c1(Activity activity, String str, String str2, String str3, String str4, String str5, boolean z8, boolean z9) {
    Intent intentAddFlags = new Intent(activity, (Class<?>) VideoActivity.class).addFlags(268435456);
    intentAddFlags.putExtra("download", z9);
    intentAddFlags.putExtra("collect", z8);
    intentAddFlags.putExtra("mark", str5);
    intentAddFlags.putExtra("name", str3);
    intentAddFlags.putExtra("pic", str4);
    intentAddFlags.putExtra("key", str);
    intentAddFlags.putExtra(Name.MARK, str2);
    activity.startActivity(intentAddFlags);
}
```

参数逐项（`Name.MARK` = `"id"`，`org.simpleframework.xml.strategy.Name.MARK`）：

| dex 参数 | 含义 | 对应上游 7 参 start() 的参数 |
|---|---|---|
| `activity` | 启动 Activity | `activity` |
| `str` | `key`（站点 key，如 `"push_agent"`） | `key` |
| `str2` | `id`（Vod id；下载启动时是本地文件路径） | `id` |
| `str3` | `name`（Vod 名称） | `name` |
| `str4` | `pic`（Vod 封面） | `pic` |
| `str5` | `mark`（备注/标记，可 null） | `mark` |
| `z8` | `collect` 布尔 | `collect` |
| `z9` | **`download` 布尔** | 上游无（第 8 参，OKTV 新增） |

### 8.2 与上游 7 参 start() 的方法体差异

上游手机版 `start(activity, key, id, name, pic, mark, boolean collect)`（项目
`app/src/mobile/java/.../VideoActivity.java:195-203`）：同一 Intent、
同一 `FLAG_ACTIVITY_NEW_TASK`（268435456），同样写 `collect` / `mark` / `name` /
`pic` / `key` / `id` 6 个 extra。**唯一差异就是多了一行 `putExtra("download", z9)`**；
extra 写入顺序不同（dex 先写 download/collect，项目先写 collect），不影响行为。
`b1`（dex 的 6 参静态入口坍缩版）与项目里 3–6 参 `start()` 的链式委托一一对应，
缺省值均为 `collect=false, download=false`。上游已有的 7 个重载一个字没改。

### 8.3 c1 的全部调用点（两 flavor 反编译树）

| 调用点 | 8 个参数值 | 含义 |
|---|---|---|
| 手机 `VideoActivity.b1` 内部（dex:313） | `(…, false, false)` | 内部委托，collect=false、download=false |
| 手机 `C0571n.java:113`（DownloadAdapter 的 dex 原型） | `("push_agent", 本地文件路径, vodName, vodPic, null, false, true)` | 下载完成点播放本地文件；collect=false、**download=true** |
| 手机 `S3/C0278e.java:103` | `(siteKey, vodId, vodName, vodPic, null, true, false)` | 收藏入口；collect=true、download=false（项目对应 `VideoActivity.collect()`） |
| 电视 `VideoActivity.b1` 内部（dex:284） | `(…, false, false)` | 内部委托 |
| 电视 `HomeActivity.java:360` | `(siteKey, vodId, vodName, vodPic, null, false, true)` | 注意：第 8 参在电视版是 **`cast`**，不是 download（见 §8.5） |
| 电视 `P3/a.java:131` | `(siteKey, vodId, vodName, vodPic, null, true, false)` | 收藏入口；collect=true、cast=false（项目对应 `VideoActivity.collect()`） |

### 8.4 "download" extra 的消费（手机版）

dex 里 `VideoActivity` 本体只写不读；读出位置是 R8 外联的详情 Observer
`~/workspace/rea-apk/jadx/mobile/sources/O3/t.java:79,82`（`e()` case 2，Vod 详情结果回调）：

```java
if (videoActivity.getIntent().getBooleanExtra("download", false)) {
    vod.setName("");
}
if (videoActivity.getIntent().getBooleanExtra("download", false)) {
    vod.setPic("");
}
vod.checkPic(Objects.toString(videoActivity.getIntent().getStringExtra("pic"), ""));
vod.checkName(videoActivity.k0());
```

作用：下载启动时 `key="push_agent"`、`id`=本地文件路径，网络详情结果的 name/pic 不可用；
download=true 时先把结果的 name/pic 清空，再由 `checkPic` / `checkName` 用 intent 里的
extra（即 Download 记录的 vodName/vodPic）回填。**消费侧已补进项目（2026-12-08）**：手机版
`VideoActivity.setDetail(Vod)` 开头（现第 511 行起）按 dex 顺序补了两行——先 `if (isDownload()) item.setName("");`
再 `if (isDownload()) item.setPic("");`，然后才是原有的 `item.checkPic(getPic()); item.checkName(getName());`。
dex 是两个独立的 `if`（各读一次 extra），项目如实保留了两个 `if`，没合并；条件读法复用了项目已有风格，
新增 `isDownload()` helper（与同文件 `isFromCollect()` 同款：`getIntent().getBooleanExtra("download", false)`）。
download=true 不再是 no-op。

### 8.5 电视版：不需要加，结论已核对

电视版 dex 的 `c1`（`leanback/.../VideoActivity.java:284-293`）8 个参数与手机版同名不同义：
第 7 参 `z6` = `collect`，第 8 参 `z7` = **`cast`**（`putExtra("cast", z7)`），没有 `"download"`。
上游电视版项目里早已有 `start(..., boolean collect, boolean cast)` 8 参重载
（`app/src/leanback/java/.../VideoActivity.java:181-191`），extra 与 dex c1 逐项一致；
电视版 `HomeActivity:360` 的调用对应项目 `VideoActivity.cast(history)`（`start(..., null, false, true)`），
`P3/a.java:131` 对应 `VideoActivity.collect(...)`。**leanback 一个文件没改。**

### 8.6 改了哪些文件

- `app/src/mobile/java/com/fongmi/android/tv/ui/activity/VideoActivity.java`：
  新增 `start(Activity, String, String, String, String, String, boolean collect, boolean download)` 8 参重载
  （第 216 行，方法体按 dex c1 还原，extra 顺序与 dex 一致；`c1` 这个混淆名没有留进项目代码）；
  文件头加注“除头注释外另有这一处 OKTV 增补”。上游已有的 7 个重载未改。
- `app/src/mobile/java/com/fongmi/android/tv/ui/adapter/DownloadAdapter.java`：
  SUCCESS 分支改调 `VideoActivity.start(f12669d, "push_agent", item.getFilePath(), download.getVodName(), download.getVodPic(), null, false, true)`；
  文件头 TODO 3 与文件尾“反编译可信度”段标记已解决。TODO 2（队列成员判断）仍在。
- `app/src/mobile/java/com/fongmi/android/tv/ui/activity/VideoActivity.java`（消费侧，2026-12-08）：
  `setDetail(Vod)` 开头按 dex `O3/t.java` case 2 的顺序补了两行——先 `if (isDownload()) item.setName("");`
  再 `if (isDownload()) item.setPic("");`，然后才是原有的 `checkPic` / `checkName`；新增 `isDownload()` helper
  （与同文件 `isFromCollect()` 同款写法），两个独立 `if` 如实保留、未合并。文件 1724→1734 行。
- 本文档 §3 第 3 条、§5 差异 ①、§6、§7.6 已同步更新。

### 8.7 静态核对与仍缺什么

- 静态核对（未实际编译，无 Android SDK）：全项目对 `VideoActivity.c1` 的代码引用为 0（只剩注释里提及）；
  两个改动文件括号平衡；DownloadAdapter 全文件除 TODO 2 外再无不可编译的引用。
  消费侧改动文件括号平衡，`isDownload()` / `setName` / `setPic` / `checkPic` / `checkName` 引用均存在；
  `setDetail(Result)` 的调用链（`setDetail(result.getVod())`）未动。
- **仍缺**：其余仍缺见 §6（~~启动入口~~**已查实见 §14**、~~13 处对话框 TODO~~已补见 §11、~~leanback HistoryAdapter~~已新建见 §12、
  ~~SettingActivity/Fragment 的 onConfigEvent~~已补见 §13；`AppDatabase` 接线已完成，见 §9；4 个布局已恢复，见 §10）。

## 9. AppDatabase 接 Download 实体（2026-12-09）

### 9.1 证据：三方一一对应

| 项目 | 证据 |
|---|---|
| 实体 `bean/Download.java` | `@Entity`（无表名参数 → 表名 `Download`）；字段声明顺序 createTime（long）、header（String）、id（String，`@NonNull @PrimaryKey`）、url、vodName、vodPic；与 dex 两 flavor 的 `bean/Download.java` 字段顺序一致 |
| DAO `db/dao/DownloadDao.java` | `findAll`：`SELECT * FROM Download ORDER BY createTime DESC`；`deleteById`：`DELETE FROM Download WHERE id = :id`；`deleteAll`：`DELETE FROM Download`；`insertOrUpdate` 来自 `BaseDao` |
| dex `AppDatabase_Impl.java`（手机版，247 行） | 表清单第 8 位是 `Download`（`Keep/Site/Live/Track/Config/Device/History/Download`）；8 个 DAO getter（混淆名 `o()`–`v()`）之一 `q()` 返回 `p173y3.k`（DownloadDao 实现类，import `bean.Download`）；电视版 Impl 表清单相同 |
| dex SQL 原文 | `SELECT * FROM Download ORDER BY createTime DESC`（`O5/C0149q.java:153`）、`DELETE FROM Download`（`O5/C0149q.java:178`）、`DELETE FROM Download WHERE id = ?`（`M5/j.java:55`）——与 DownloadDao 的 3 条 SQL 逐字一致 |

**dex 里没有 CREATE TABLE 原文**：Impl 的 `createAllTables`/`execSQL` 在 JADX 输出里全部缺失（db/ 与 p173y3/ 全树无 `execSQL`），
迁移 SQL 是按 bean 字段 + Room 规则推导的，不是 dex 照抄。推导规则已用 35.json 验证：History 的 createSql 列顺序与 `History.java` 字段顺序一致，
long→INTEGER NOT NULL、可空 String→TEXT、`@NonNull @PrimaryKey` 的 String 列→TEXT NOT NULL 且 `PRIMARY KEY(`列`)` 置尾（与 History 的 `PRIMARY KEY(`key`)` 同款）。

### 9.2 版本号决策：35→36

- 上游 `app/schemas/.../35.json`：version 35，7 张表（无 Download），identityHash `8191bb223b1cde184fbb43d20d39d851`。
- APK 自己的数据库版本号**dex 看不出**：反编译的 `AppDatabase.java` 里无 VERSION 字面量、无 migration 列表，只有 Room 库内部代码。
- 本分支是重建开源分支、不是原 APK 的升级包：若沿用 35，Room 会因实体多一张表而报 schema 不一致；升到 36 并给迁移，新老安装都自洽。
- `fallbackToDestructiveMigration(true)` 已有，未动（它是兜底，不是迁移本身）。

### 9.3 迁移 MIGRATION_35_36

`Migrations.java` 新增，按既有 `new Migration(35, 36)` 风格：

```sql
CREATE TABLE IF NOT EXISTS `Download` (`createTime` INTEGER NOT NULL, `header` TEXT, `id` TEXT NOT NULL, `url` TEXT, `vodName` TEXT, `vodPic` TEXT, PRIMARY KEY(`id`))
```

列顺序 = 实体字段声明顺序；无索引（dex 无 Download 索引证据；`findAll` 按 `createTime` 排序、`deleteById` 按主键 `id`，均不需要索引）。
`IF NOT EXISTS` 用的是 Room 生成 createSql 的标准写法（既有迁移用的是不带 `IF NOT EXISTS` 的 `CREATE TABLE Track`，此处等价，因 35 版不可能已有 Download 表）。
已在 `AppDatabase.create()` 里注册 `.addMigrations(Migrations.MIGRATION_35_36)`。

### 9.4 改了哪些文件

- `app/src/main/java/com/fongmi/android/tv/db/AppDatabase.java`（125→139 行）：entities 末尾加 `Download.class`，VERSION 35→36，
  新增 `public abstract DownloadDao getDownloadDao()`（方法名按仓库 `getXxxDao()` 惯例），import `bean.Download` 与 `dao.DownloadDao`；文件头已注明 OKTV 增补。
- `app/src/main/java/com/fongmi/android/tv/db/Migrations.java`（61→85 行）：新增 MIGRATION_35_36；文件头已注明 OKTV 增补。
- `bean/Download.java` 与 `db/dao/DownloadDao.java`：文件头的“接线未做”TODO 已标记解决。
- 注意 `utils/Download.java` 是上游的下载工具类，与 `bean/Download.java` 无关，未混淆。

### 9.5 调用点核对

全项目 `getDownloadDao()` 的 6 处代码调用全在 `bean/Download.java`（`findAll`/`deleteAll`/`deleteById`/`insertOrUpdate`），
DownloadActivity 用 `Download.get()`/`Download.clear()`、DownloadAdapter 用 `Download.delete(deleted)` 间接调用；DAO 方法名与调用点一一对应。

### 9.6 待定项

- **Backup 未纳入 Download**：`bean/Backup.java` 的 create()/restore() 只含 site/live/keep/config/history 5 张表，Track 与 Device 同样不在备份里；
  上游与 dex 均无 Download 进备份的证据，故本次不加，只记待定——以后若确认原 APK 备份含下载记录再补。
- **36.json 待生成**：`app/schemas/` 仍只有 `35.json`；Room 的 `room.schemaLocation` 已在 `app/build.gradle` 开启，
  36.json 只能由 Room 在首次编译时生成，**没有手写假的 36.json**；首次编译后须核对生成的 36.json 里 Download 的 createSql 与 MIGRATION_35_36 是否一致（identityHash 也会变）。

### 9.7 静态核对结果

通过（未实际编译，无 Android SDK）：4 个改动文件括号均为 0 差；`getDownloadDao` 定义 1 处、调用 6 处均对上；全项目无残留 `VERSION = 35`；
entities 与 getDownloadDao 的引用一致；~~`Download` 写入入口仍未知（见 §3 第 5 条）~~**已查实（2026-12-11，见 §14）**，不影响接线本身。

**补记（2026-12-10，dex 核实）**：APK 数据库版本其实是 v32，不是上游的 35——dex `x3/b.java:33` 为 `super(32, "36fbea57…", …)`，迁移只有 29→30（Config 加 logo）、30→31（建 Download 表）、31→32（Live 加 keep）三个（`x3/d.java`）。已落地的方案 A（上游 v35 底座 + Download 升 v36）不变；v32 与 Track/History 的 dex 形态差异记为已知分歧，若日后评估方案 B（改回 APK 的 v32 数据库）再展开。另订正：dex 里确有 CREATE TABLE 原文（`x3/b.java` 的 `b()` 方法），此前“dex 里没有 CREATE TABLE 原文”仅指 `AppDatabase_Impl.java`；dex 的 Download 建表列顺序为 id 在先，已落地的 MIGRATION_35_36 按 bean 字段顺序为 createTime 在先，属写法差异，无功能影响。

## 10. 4 个 leanback 布局恢复（2026-12-09）

### 10.1 来源与三棵解码树的一致性

- 4 个布局（`activity_history.xml`、`activity_setting_danmu.xml`、`activity_setting_custom.xml`、`activity_setting_backup.xml`）
  均取自 leanback-arm64_v8a APK（SHA256 `72f3c12935852d35f4eeb28534e6a4e2d0bf29ac481c75f8383dd753b1d120e1`）的 apktool 3.0.3 解码树
  `~/workspace/rea-apk/variants/leanback-arm64_v8a/apktool-decoded/res/layout/`，逐字复制，只在 XML 声明后加了来源注释；
  已用 diff 核对：除注释外正文与 apktool 解码原文逐字节一致。
- 上游 tarball（锚点 0848ae16）的 `app/src/leanback/res/layout/` 只有 `activity_setting.xml`、`activity_setting_player.xml`、`dialog_history.xml`，
  没有这 4 个——上游电视版只有 2 个 Setting Activity，这 4 个是 OKTV 分支电视版独有（电视版把设置拆成 5 个 Activity），故不能从上游取，只能从 APK 解码恢复。
- 三棵解码树核对（md5）：danmu/custom/backup 三棵树完全一致；`activity_history.xml` 在 arm64 与 armeabi 完全一致，
  Hisense 版仅有 2 行差异——自定义 view 的类名前缀由 `com.fongmi.android.tv.ui.custom.ProgressLayout` 改为
  `com.hisen.android.tv.ui.custom.ProgressLayout`（包名改名所致，与 Hisense 版“只改包名”的结论一致），故以 arm64 为准。
- 限定符版本：`layout-land` / `layout-sw600dp` / `layout-v26` / `layout-watch` 四个限定符目录里均无这 4 个文件的变体，只有默认 `layout/` 版。
- 手机版对照（只作对照，未复制）：手机版 `activity_history.xml` 与电视版不同（手机版是 `LinearLayoutCompat` + `MaterialToolbar` + `@menu/menu_history`，
  电视版是 `LinearLayout` + 自绘 toolbar + 删除按钮）；手机版设置是 `fragment_setting_custom.xml`（CoordinatorLayout + AppBarLayout），
  与电视版 `activity_setting_custom.xml`（NestedScrollView + 双列行）结构不同——两边不能互抄。

### 10.2 id 与 Java 引用的对照（程序化核对，逐项对上）

| Activity（Java） | 布局 | Java 引用的 id 数 | 布局里的 id 数 | 缺失 | 多余 |
|---|---|---|---|---|---|
| SettingDanmuActivity（168 行） | activity_setting_danmu.xml（33 行） | 12 | 12 | 0 | 0 |
| SettingCustomActivity（323 行） | activity_setting_custom.xml（99 行） | 35（19 行 + 16 个 *Text） | 35 | 0 | 0 |
| SettingBackupActivity（126 行） | activity_setting_backup.xml（16 行） | 4 | 4 | 0 | 0 |
| HistoryActivity（161 行） | activity_history.xml（11 行） | 3（delete、progressLayout、recycler） | 4 | 0 | toolbar（Java 未用，布局自带标题栏容器，无害） |

- Custom 的 19 行：setLanguage、size、episode、incognito、playSpeed、pressSpeed、homeUI、searchUI、display、homeHistory、
  fullscreenMenuKey、homeSiteLock、smallWindowBackKey、homeButtons、homeMenuKey、aggregatedSearch、cacheDir、removeAd、reset；
  16 个 *Text：languageText、sizeText、episodeText、incognitoText、playSpeedText、pressSpeedText、homeUIText、searchUIText、
  homeHistoryText、fullscreenMenuKeyText、homeSiteLockText、smallWindowBackKeyText、homeMenuKeyText、aggregatedSearchText、
  cacheDirText、removeAdText。display 与 homeButtons 两行在 Java 与布局里都没有对应的 *Text，一致。
- `mBinding.inflate` 是静态方法名，不是 id，已排除在对照之外。

### 10.3 引用的外部资源核查

- `@string/` 共 30 个：全部在 `main/res/values/strings.xml`（或 leanback `strings.xml`）里存在，0 缺失。
- `@color/white`：存在（`main/res/values/colors.xml`）。
- `@drawable/` 共 3 个：`ic_action_delete` 存在（`main/res/drawable/ic_action_delete.xml`）、`selector_item` 存在
  （`leanback/res/drawable/selector_item.xml`）、~~`selector_image` 缺失~~**已补**（2026-12-09）：从 leanback apktool 解码树
  `res/drawable/selector_image.xml` 逐字复制进 `app/src/leanback/res/drawable/selector_image.xml`（20 行，正文与解码原文逐字节一致，
  只加了来源注释；三棵解码树 md5 完全一致）。它引用的 `@color/white`、`@color/black_20`、`@color/transparent` 均在
  `main/res/values/colors.xml` 里存在。被 `activity_history.xml` 的删除按钮（`android:background="@drawable/selector_image"`）引用。
- 自定义 view：`com.fongmi.android.tv.ui.custom.ProgressLayout`（activity_history.xml 用到），项目 `main/java/.../ui/custom/ProgressLayout.java` 存在。
- 无 `@style/`、无 `@layout/` include、无 `tools:` 属性。

### 10.4 29 个 id 已补（2026-12-09，清单以脚本重核为准）

- apktool 解码的布局用 `@id/xxx` 形式引用 id，id 本身由 `res/values/ids.xml` 定义。项目 `main/res/values/ids.xml`
  （899 个，来自手机版 APK 解码）只覆盖了 4 个布局所用 id 的一部分；其余 29 个 id 在项目全树（main/leanback/mobile res）里
  没有任何 `@+id/` 定义，也不在 `main/res/values/ids.xml` 里，aapt 链接时会报 `resource id/xxx not found`。
  本次以脚本重核（从 4 个已恢复布局抽全部 `@id/` 引用，与项目全树 `@+id/` 定义 + `main/res/values/ids.xml` 逐项比对），
  确认缺失清单确实是这 29 个、不多不少，与上一步报告的文字清单逐项一致、无出入；这 29 个在 leanback apktool 解码树的
  `res/values/ids.xml`（1027 个）里全部有定义。
- **补法**：新建 `app/src/leanback/res/values/ids.xml`（47 行，leanback flavor 专属，不污染 main），只含这 29 个
  `<id name="..." />`，按 leanback apktool `ids.xml` 的原顺序排列（字母序）；未采用“改布局首次出现的 `@id/` 为 `@+id/`”方案，
  因为 `ids.xml` 集中定义更贴近 apktool 解码的原始结构，且不改动已逐字节核对过的布局正文。
  补入的 29 个（按布局分组）：danmu 10 个——danmuSpeed、danmuSpeedText、danmuSize、danmuSizeText、danmuLine、danmuLineText、
  danmuAlpha、danmuAlphaText、danmuControl、danmuControlText；custom 19 个——setLanguage、episodeText、homeUI、homeUIText、
  searchUI、searchUIText、homeHistory、homeHistoryText、fullscreenMenuKey、fullscreenMenuKeyText、homeSiteLock、homeSiteLockText、
  smallWindowBackKey、smallWindowBackKeyText、homeButtons、homeMenuKey、homeMenuKeyText、cacheDir、cacheDirText；
  backup 0 个、history 0 个。
- **重名核对**：新建的 29 个与 `main/res/values/ids.xml` 的 899 个**无重名**（脚本比对 0 交集），flavor 合并时不存在同名 id 的覆盖问题。
  其余 227 个 leanback apktool `ids.xml` 有、而 `main/res/values/ids.xml` 无的 id 未抄进来——多数是上游源码布局用 `@+id/` 自行定义的
  库/leanback 专属 id（如 browse_*、action_fragment_*），与本次 4 个布局无关；首次编译时以 aapt 的实际报错为准逐项清点。
- 其余 id 均已定义：如 toolbar、delete、progressLayout、recycler、mode、modeText、restore、backup、size、sizeText、
  episode、incognito、incognitoText、playSpeed、playSpeedText、pressSpeed、pressSpeedText、display、aggregatedSearch、
  aggregatedSearchText、removeAd、removeAdText、reset、languageText、danmuLoad、danmuLoadText。

### 10.5 改了哪些文件与静态核对

- `app/src/leanback/res/layout/activity_history.xml`（新建，11 行正文 + 来源注释）、
  `activity_setting_danmu.xml`（新建，33 行）、`activity_setting_custom.xml`（新建，99 行）、
  `activity_setting_backup.xml`（新建，16 行）：正文与 apktool 解码原文逐字节一致（diff 核对过），只加了来源注释。
- 静态核对（未实际编译，无 Android SDK）：4 个文件 XML well-formed（Python `xml.etree` 解析通过）；
  id 对照表由脚本程序化生成（见 §10.2），Java 引用的 id 0 缺失；30 个 `@string/`、1 个 `@color/`、3 个 `@drawable/`、
  1 个自定义 view 类均存在。2026-12-09 补项：新建 `app/src/leanback/res/values/ids.xml`（47 行，仅 29 个 id，
  与 main ids.xml 0 重名）与 `app/src/leanback/res/drawable/selector_image.xml`（20 行，正文逐字节一致）；
  两文件均 XML well-formed；全项目 res 再搜一遍，未定义的 `@id/` 引用为 **0**（见 §10.4）。
- 本文档 §1.5、§1.6、§3 第 7 条、§6、§8.7 的“4 个布局未恢复”旧说法已划掉改已恢复。

## 11. 13 处对话框 TODO 补齐（2026-12-10）

### 11.1 设计：复用现有模式 + 两个通用新框，不抄 R8 合并工厂

dex 里 13 个框由 R8 合并的通用工厂类（`o` / `P5.c` / `D0.M`，按 int 分发）创建，
项目里没有对应的工厂类，也不照抄混淆类名。实现分三类：

- **复用项目现有类（2 处）**：执行备份（`AppDatabase.backup(Callback)`，见 §11.3 第 3 点）、
  恢复列表框（leanback `RestoreDialog` 上游原文 + OKTV 的 `width(float)` 参数，见 §11.3 第 5 点）。
- **新建通用框（2 个）**：`SliderDialog`（5 个滑块框共用）、`SelectDialog`
  （语言 / 首页菜单键 / 缓存目录 3 个字符串列表框共用），均复用项目已有模式——
  `SpeedDialog`（MaterialAlertDialogBuilder + 透明背景 + ENTER 关闭）、
  `DohDialog`（setRecyclerView + setDialog：仅列表非空时 show，宽按屏宽比例，dim 0，
  打开后滚动到选中项）；参数（布局名、初值、回调、框宽、列数）按 dex 填入，
  偏好读写与 *Text 更新留在调用 Activity 里（即 dex 的 `h.a()` / `U1.k` / `Q3.a` 回调逻辑）。
- **新建专用框（2 个）+ 适配器（3 个）+ bean（1 个）**：`DisplayDialog` + `DisplayAdapter`
 （dex `P5.c(10)` + `C0578l`）、`HomeButtonsDialog` + `HomeButtonsAdapter`
  （dex `P5.c(8)` + `C0570d`）+ `bean/Button`（dex leanback-only `bean/Button.java`，
  上游 5.1.6 全树无此文件，手机版 dex 里也没有）。

### 11.2 逐项清单（13 处）

| # | 位置 | dex 工厂分支 | 实现 | 关键参数（来源） |
|---|---|---|---|---|
| 1 | Danmu case 0 弹幕字号 | `o(activity, 9)` → dialog_danmu_size | 新建 SliderDialog | 初值 getDanmuSize()（0.6–2.0）；`h.a()` case 3：四舍五入 2 位小数写 danmu_size + 更新 danmuSizeText；ENTER 关闭 |
| 2 | Danmu case 1 弹幕行数 | `P5.c(activity, 9)` 默认分支 → dialog_danmu_line | 新建 SliderDialog | 初值 getDanmuLine()（1–15）；`h.a()` case 2：取整写 danmu_line + 更新 danmuLineText |
| 3 | Danmu case 3 弹幕透明度 | `o(activity, 8)` → dialog_danmu_alpha | 新建 SliderDialog | 初值 getDanmuAlpha()（10–100）；`h.a()` case 1：取整写 danmu_alpha + 更新 danmuAlphaText |
| 4 | Custom case 1 缓存目录 | `C3.b(activity, 9)` → `O3.f(activity, 0)` | 新建 SelectDialog | dialog_cache_dir + adapter_cache_dir；1 列；宽 0.7；列表 = getCacheDir() + 全部 getExternalCacheDirs() 的绝对路径；选中 = 当前 thunder_cache_dir 下标（默认 0）；点按 `Q3.a` case 17：写 thunder_cache_dir + 更新 cacheDirText + 1000ms 后重启 + 关闭 |
| 5 | Custom case 3 恢复出厂确认 | `P3.d(activity, 2)` → `new Thread(new C3.c(9)).start()` | 框体已还原；确认动作新建 execShell | `C3.c(9)` 走 default 分支：`Runtime.exec("pm clear " + 包名)`（`t7.a.r`）；后台线程执行；项目此前无任何 Runtime.exec 调用 |
| 6 | Custom case 4 播放显示项 | `P5.c(activity, 10)` → dialog_display + `C0578l` | 新建 DisplayDialog + DisplayAdapter | 5 项 play_time / play_netspeed / play_duration / play_video_title / play_mini_progress；勾选态 display_*（Prefers 布尔，默认 false）；点按切单个（`U1.k` case 1），长按全切为 !当前行取值（`C0578l` 内联）；单列；宽 0.4；仅非空 show；打开后滚动到 0 |
| 7 | Custom case 5 播放速度 | `o(activity, 10)` → dialog_play_speed | 新建 SliderDialog | 初值 `max(((int)(play_speed/0.25))*0.25, 0.5)`；`h.a()` case 4：写 play_speed + formatSpeed 更新 playSpeedText；长按恢复 1.0（此前已还原） |
| 8 | Custom case 6 长按速度 | `P5.c(activity, 11)` → dialog_press_speed | 新建 SliderDialog | 初值 `max(((int)(press_speed/0.5))*0.5, 0.5)`；`h.a()` 默认分支：写 press_speed + 更新 pressSpeedText；长按恢复 3.0（此前已还原） |
| 9 | Custom case 11 首页菜单键 | `D0.M(activity, 9)` → dialog_language + F case 4 | 新建 SelectDialog | select_home_menu_key；3 列；宽 0.8；dim 0；点按 `U1.k` case 3 默认分支：写 home_menu_key + 更新 homeMenuKeyText（注：同 case 3 的 case 8 分支是 HomeActivity 自身的菜单键导航，与本处无关） |
| 10 | Custom case 14 首页按钮 | `P5.c(activity, 8)` 默认分支 → dialog_buttons + `C0570d` | 新建 HomeButtonsDialog + HomeButtonsAdapter + bean/Button | 内容 `Button.sortedAll()`；单列；宽 0.4；仅非空 show；点按切单个（`Q3.a` case 16），长按全切（`Q3.b` case 4），上下箭头移位 + 重存 home_button_sorted（`b` case 0/default），移位后箭头跟随获焦（`b`/`c` 字段，初始 -1）；行文字 dex 在 onBind 里强制 Gravity.START，覆盖布局的 center，照此还原 |
| 11 | Custom case 18 语言 | `D0.M(activity, 6)` → dialog_language + F case 3 | 新建 SelectDialog | select_language；1 列；宽 0.4；dim 0；点按 `U1.k` case 2：写 language + 应用语言 + 更新 languageText + 1000ms 后重启；Lingver → AppCompatDelegate（见 §11.3 第 2 点） |
| 12 | Backup case 1 恢复列表 | `D0.M(activity, 10)` → dialog_restore + F case 5 | 复用 RestoreDialog（+ width 参数） | 宽 0.6（上游默认 0.4，本处改 0.6f）；单列；仅非空 show；show 后 recycler.requestFocus()；成功回调 `v(1)`：restore_success + 进度框（`S3.n.I`，view_progress 透明背景框）+ 3000ms 后重启（`App.restart`，dex `S3.t.f`）；失败 restore_fail |
| 13 | Backup case 2 执行备份 | `S3.r.a(new S3.d(new L3.d(4), 3))` | 复用 AppDatabase.backup(Callback)（现有入口） | `App.execute()` 后台执行（即 dex S3 任务执行器类型 3）；写 tv-YYYY-MM-DD.bk.gz 到 Path.tv()；空配置 → error() → backup_fail，成功 → success() → backup_success；原始 Backup 工具类即项目 bean/Backup.java（上游原文），已定位 |

### 11.3 订正与核查发现（本次新确认的 6 点）

1. **O3.e 按键监听是 ENTER，不是 BACK**：早期报告（含 3 个 Activity 文件头）称 dex 滑块框“按 BACK 关闭”。
   2026-12-10 核对 `androidx.media3.session.legacy.b.L(KeyEvent)` 源码后确认：它返回 true 的 keyCode 是
   23/66/62/160（DPAD_CENTER / ENTER / SPACE / NUMPAD_ENTER），与项目 `KeyUtil.isEnterKey` 完全一致。
   `SliderDialog` 与 `SpeedDialog` 一样用 ENTER 关闭；3 个 Activity 文件头的旧说法已订正。
2. **Lingver 未引入项目，语言应用改用 AppCompatDelegate**：dex `App.onCreate` 初始化 Lingver（`S4.a`），
   语言点按（`U1.k` case 2）经 Lingver 应用语言（1→简体中文、2→繁体中文、其余→英语）后 1000ms 重启。
   Lingver 不在上游 5.1.6 `app/build.gradle`、不在项目 `libs.versions.toml`、dex 也看不出其版本，
   故不引依赖：`App` 新增 `localeForLanguage(int)`（同款 1/2/其余映射）与 `applyLanguage()`
   （`AppCompatDelegate.setApplicationLocales`，只在用户明确选过 language 时应用，没选过保持系统默认），
   `App.onCreate` 调 `applyLanguage()`；语言点按里同样用 AppCompatDelegate 应用 + `App.post(App::restart, 1000)`。
   重启方法 `App.restart()` 即 dex `S3.t.f`：`startActivity(Intent.makeRestartActivityTask(launch intent))` +
   `Runtime.getRuntime().exit(0)`，语言/缓存目录切换（1000ms）与恢复成功（3000ms）共用。
3. **备份执行体已定位：就是 `AppDatabase.backup(Callback)`**：dex `S3.r.a(new S3.d(new L3.d(4), 3))`
   是把回调 `L3.d(4)` 交给 S3 任务执行器（类型 3，后台执行）；项目 `AppDatabase.backup(Callback)` 内部正是
   `App.execute()` 后台执行，写 `tv-YYYY-MM-DD.bk.gz` 到 `Path.tv()`，配置为空调 `callback.error()`、
   成功调 `callback.success()`（均 post 回主线程），与 dex 的执行体/回调一一对应；`L3.d(4)` 的
   `a()`→backup_fail、`e(String)`→backup_success 即本处 `error()`/`success()` 的同款行为。
   原始 Backup 工具类即项目 `bean/Backup.java`（上游原文）。直接调现有入口，不另写备份逻辑。
   同理恢复流程：dex `p140u3/a.java`（gzip 解压 → `Path.cache("restore")` → `Backup.objectFrom` → 空则 error
   否则 restore + success）与项目 `AppDatabase.restore(File, Callback)` 逐项相同，`RestoreDialog` 已在用它。
4. **恢复出厂确认动作已定位：`pm clear`**：dex `P3.d(activity, 2)` → `new Thread(new C3.c(9)).start()`；
   `C3.c(9)` 走 default 分支执行 `t7.a.r("pm clear " + 包名)`（`Runtime.exec` + 读 stdout + 记退出码）。
   项目里此前没有任何 `Runtime.exec` 调用，故在 `SettingCustomActivity` 新建私有 `execShell(String)`
   （执行 + `waitFor()`，异常 `printStackTrace()`，与项目 utils 同款写法），后台线程里执行。
   注意：`pm clear` 会清掉应用全部数据并杀进程，是不可逆操作；框体文案（dialog_reset_app /
   dialog_reset_app_data）已在 dex 里还原，确认后才执行。
5. **恢复列表框 = `RestoreDialog`，宽 0.6 + requestFocus**：dex `SettingActivity` 的备份/恢复行只是
   `startActivity(SettingBackupActivity)`，电视版恢复框只在 `SettingBackupActivity` 里（`D0.M(10)`）；
   项目上游 `RestoreDialog`（宽 0.4、无 requestFocus）是同一个框的上游原文。为复用它而不另造一个
   近乎重复的类，OKTV 给 `RestoreDialog` 加了 `width(float)` 参数（默认 0.4，现有调用方行为不变）
   与 show 后的 `requestFocus()`（dex `D0.M(10)` 的做法；对上游 SettingActivity 的调用方只是多一次
   列表获焦，无害）。`SettingBackupActivity` 用 `.width(0.6f)`。
6. **缓存目录框用 dialog_cache_dir 布局**：`dialog_language.xml` 与 `dialog_cache_dir.xml`
   内容相同（diff 无差别），但 dex `O3.f` 明确 inflate 的是 `dialog_cache_dir`（绑定类与
   `D0.M` 的 `p133t3.m` 相同纯属 R8 合并巧合），故调用方按 dex 各自传入布局名，不混用。

### 11.4 复用 vs 新建（汇总）

- 复用项目现有类：执行备份（`AppDatabase.backup`）、恢复列表框（`RestoreDialog` + width 参数）、
  滑块框模式（`SpeedDialog` / `BufferDialog` 的 MaterialAlertDialogBuilder + 透明背景 + ENTER 关闭）、
  列表框模式（`DohDialog` 的 setRecyclerView + setDialog）、恢复适配器（`RestoreAdapter`）、
  备份/恢复回调（`impl/Callback` 的 `success()`/`error()`，与 leanback `SettingActivity.onBackup` /
  `onRestore` 同款写法）、权限请求（`PermissionUtil.requestFile`，与 dex `com.bumptech.glide.c.g0` 对应）。
- 新建：`SliderDialog`、`SelectDialog`、`DisplayDialog`、`HomeButtonsDialog`（leanback ui/dialog/）、
  `SelectAdapter`、`DisplayAdapter`、`HomeButtonsAdapter`（leanback ui/adapter/）、
  `bean/Button`（leanback-only）。新建类全部是 dex 工厂分支的去混淆还原，不含 R8 合并类名。
- 仍留 TODO：无。本次 13 处全部填实，3 个文件里 `TODO: restore` / `UnsupportedOperationException` 残留 0。
  未补的是 dex 工厂对 Activity 的空标记接口断言（Danmu 的 `p171z3.e/f/g`、Custom 的 `p171z3.l/j/r/b`）：
  原名不可恢复、类型不存在于项目中；新建的 Dialog 不做该强转，功能上不需要，留待以后如有需要再议。

### 11.5 改了哪些文件

- 新建 Java（8 个，leanback flavor）：`ui/dialog/SliderDialog.java`（76 行）、`ui/dialog/SelectDialog.java`（128 行）、
  `ui/dialog/DisplayDialog.java`（65 行）、`ui/dialog/HomeButtonsDialog.java`（66 行）、
  `ui/adapter/SelectAdapter.java`（95 行）、`ui/adapter/DisplayAdapter.java`（85 行）、
  `ui/adapter/HomeButtonsAdapter.java`（144 行）、`bean/Button.java`（168 行）。
- 改 Java（5 个）：`SettingDanmuActivity.java`（168→188 行，3 处）、`SettingCustomActivity.java`（323→402 行，7 处，
  另加私有方法 `showCacheDirDialog()` / `execShell()`）、`SettingBackupActivity.java`（126→177 行，2 处，
  另加私有方法 `showProgressDialog()`）、`ui/dialog/RestoreDialog.java`（上游原文 + OKTV `width(float)` +
  `requestFocus()`，文件头已注明）、`App.java`（上游原文 + OKTV `localeForLanguage()` / `applyLanguage()` /
  `restart()`，文件头已注明；`App.onCreate` 调 `applyLanguage()`）。
- 恢复资源（16 个，leanback res，取自 leanback-arm64_v8a APK apktool 3.0.3 解码树，正文逐字节一致，只加来源注释）：
  布局 14 个——`dialog_danmu_size/line/alpha.xml`、`dialog_play_speed.xml`、`dialog_press_speed.xml`、
  `dialog_display.xml`、`dialog_buttons.xml`、`dialog_language.xml`、`dialog_cache_dir.xml`、
  `adapter_display.xml`、`adapter_buttons.xml`、`adapter_language.xml`、`adapter_menu.xml`、`adapter_cache_dir.xml`；
  drawable 2 个——`ic_action_down.xml`、`ic_action_up.xml`（首页按钮框的上下箭头）。
  注意：`dialog_play_speed.xml` / `dialog_press_speed.xml` 在 main/res 里已有手机版（LinearLayout、tickVisible false），
  本次恢复的是电视版（FrameLayout 48dp padding、tickVisible true、thumb/track blue_500），放 leanback res，
  flavor 合并时 leanback 版胜出。
- 补 id 与字符串：leanback `res/values/ids.xml` +2 个（`check`、`select`，adapter_display/buttons 所用，
  在 leanback apktool `ids.xml` 里有定义，与 main ids.xml 0 重名；文件现有 29 个 → 31 个）；
  leanback `res/values/strings.xml` + `values-zh-rCN` / `values-zh-rTW` 各 +1 个（`home_history_short`，
  dex `bean/Button` 用；值取 APK 解码 strings.xml：History / 历史 / 歷史）。

### 11.6 静态核对结果

- 3 个 Activity 文件里 `TODO: restore` / `UnsupportedOperationException` 残留 0；全项目再 grep 一遍，`TODO: restore` 无残留。
- 13 个改动/新建 Java 文件括号平衡（脚本核对 `{}`/`()` 均等）。
- 引用核对：14 个布局、2 个 drawable、35 个 `@string/`、3 个 `select_*` 数组、7 个 `@id/`（slider/check/select/text/down/up/recycler）
  在项目里全部存在；新 Dialog/Adapter/Bean/App 方法逐项 grep 核对，调用点与定义签名一致
  （`SliderDialog.create/value/listener/show`、`SelectDialog.create/items/columns/width/select/markSelected/listener/show`、
  `DisplayDialog.create/show`、`HomeButtonsDialog.create/show`、`RestoreDialog.width`、`App.restart/localeForLanguage/applyLanguage`、
  `AppDatabase.backup(Callback)`、`Button.sortedAll/getButtonsMap/getMap/save/saveSorted/getName`、
  `KeyUtil.isEnterKey`、`SpaceItemDecoration(int, int)`、`Slider.addOnChangeListener`）。
- 20 个新增/改动 XML 文件 well-formed（Python `xml.etree` 解析通过）；16 个恢复的资源文件正文与 apktool 解码原文逐字节一致（只加来源注释）。
- 未实际编译（无 Android SDK/Gradle Wrapper）：`DialogDisplayBinding` / `DialogButtonsBinding` /
  `AdapterDisplayBinding` / `AdapterButtonsBinding` 四个绑定类待编译时生成；其余编译条件仍见 §6。

### 11.7 仍缺什么（与本次相关的）

- ~~**`@color/text` 既有缺口**~~**已纠正（2026-12-12）**：`@color/text` 有定义，在
  `app/src/main/res/color/text.xml`（selector：activated/selected/checked → `@color/yellow_500`，
  默认 → `@color/white`），与上游锚点、APK 解码树三方一致。此前只查 `values/colors.xml`、
  漏了 `res/color/` 选择器目录才误判未定义；它不是编译阻塞，不需要等 aapt 报错。
- **空标记接口未补**：见 §11.4（`p171z3.e/f/g/l/j/r/b`，原名不可恢复，新建 Dialog 不做强转）。
- **两处与 dex 的微小差异（已记录）**：① `SelectDialog` 对缓存目录框也沿用 DohDialog 的“仅列表非空时 show”，
  dex `C3.b` case 9 是不检查直接 show——缓存目录列表恒有 `getCacheDir()` 一项，实际无差别；
  ② 缓存目录列表构造时，项目对 `getExternalCacheDirs()` 的 null 项做了跳过，dex 原文无 null 判断
  （dex 在该场景下会 NPE；项目加防护不改变任何正常行为）。
- 与本次无关的仍缺见 §6：~~leanback SettingActivity 与手机版 SettingFragment 的 onConfigEvent（`S()` 未映射）~~已补见 §13、~~Download 启动入口与 `Download` 写入入口~~**已查实见 §14**。

## 12. leanback HistoryAdapter 新建（2026-12-10）

### 12.1 方案选择：选（a），未选（b）

- **（a）按 dex 合并 Adapter 的行为写**：构造取 `HistoryActivity`，点击/删除处理在 Adapter 内部，构造里按屏幕宽/列数自算 item 宽高，不实现 `OnClickListener`。**已选。**
- **（b）按 KeepAdapter 的 `OnClickListener` 模式，并给 HistoryActivity 补 `onItemClick` / `onItemDelete` / `onLongClick` 三个方法。未选**：dex 的 HistoryActivity 类声明只有 `extends M3.b`，无 `implements`，且点按/删除均在 Adapter 内部（`Q3.a` case 19）；（b）要给 HistoryActivity 补三个 dex 里不存在的方法，与 dex 类声明矛盾。已恢复的 HistoryActivity 本就按（a）调用（`new HistoryAdapter(this)`、`setItems` / `isDelete` / `setDelete` / `clear` / `getItemCount()`），因此（a）不需要改它的既有调用点。

### 12.2 dex 合并 Adapter q 的关键行为

来源：`~/workspace/rea-apk/jadx/leanback/sources/com/fongmi/android/tv/ui/adapter/q.java`（R8 把 leanback 的 HistoryAdapter 与 KeepAdapter 合并为同一类 `q`，构造 `q(HistoryActivity)` / `q(KeepActivity)` 以标志位区分；本文件只取 flag 0 即 History 分支）。

- **构造**：`q(HistoryActivity)` → flag 0；宽 = `(屏宽 - (dp2px(48) + dp2px(16 * (列数 - 1)))) / 列数`，高 = `(int)(宽 / 0.75f)`；与上游 leanback KeepAdapter `setLayoutSize()` 同式。dex `L()` 不调 `setSize(Product.getSpec(this))`，正因宽高已在构造里自算。
- **列表机制**：dex `q` 直接继承 `RecyclerView.Adapter`，自持 `AsyncListDiffer`（`C0503h`）；项目用 `BaseDiffAdapter<History, ViewHolder>`（main，同样基于 `AsyncListDiffer`），`setItems(list, Callback)` 的手动新旧对比与 dex `R()` 的手动 DiffUtil 提交同构。
- **点按（`Q3.a` case 19）**：非删除模式 → `VideoActivity.b1(activity, siteKey, vodId, vodName, vodPic, null)`（6 参，mark 传 null；项目对应 `VideoActivity.start(..., null)`）；删除模式 → 先让 toolbar 删除按钮失焦，再 `item.delete()` 后从 differ 列表拷贝中移除并提交，回调为 `RunnableC0558j`。
- **长按（`R3.C` case 3）**：`delete = true` + `notifyItemRangeChanged(0, count)` + `return true`；只进不退（手机版 `onLongClick` 是取反切换，见 §12.3）。
- **删除确认（`P3.d` case 1）**：`History.delete(VodConfig.getCid())` + 提交空列表；与手机版 `HistoryAdapter.clear()` 同构。
- **删除后回调（`RunnableC0558j`）**：case 0——列表为空则退出删除模式，100ms 后以 case 1 再跑；case 1——恢复 toolbar 删除按钮可获焦。
- **ViewHolder（dex `p` / `o.java`）**：获焦缩放动画（放大 1.1 倍、150ms、translationZ 10f），case 0/1 两分支相同；与上游 leanback KeepAdapter 的 `setFocusListener()` 同款。

### 12.3 与手机版原文的差异（均按 dex，未按手机版）

| 行为 | 手机版上游原文 | 电视版 dex / 本文件 |
|---|---|---|
| remark 可见性 | `delete \|\| vodName.equals(vodRemarks)` 时 GONE | 仅删除模式 GONE，无 same 判断 |
| 进度动画 | `animate` 字段；`setProgress(pos, animate)`，`setDelete` 置 `animate=false` | 无 `animate` 字段；单参 `setProgress((int) position)` |
| 长按 | `setDelete(!isDelete())`（取反切换） | `setDelete(true)`（只进不退） |
| 点按启动 | `VideoActivity.start(this, siteKey, vodId, vodName, vodPic)`（5 参） | `VideoActivity.start(activity, siteKey, vodId, vodName, vodPic, null)`（6 参，mark 传 null；行为等价） |
| 点击处理位置 | Activity 实现 `OnClickListener` 的三个回调 | Adapter 内部处理；Activity 无三个回调方法 |

### 12.4 item 布局：leanback adapter_vod.xml 增补 progress

- 上游 leanback `adapter_vod.xml` 无 progress 视图；APK 的电视版比上游多一个 `LinearProgressIndicator`（在 image 下方，与手机版布局同款）；dex 的 `AdapterVodBinding`（`t1`）要求 `delete / image / name / progress / remark / site / year` 全部存在。
- 做法：只在上游 leanback 版文件里按 APK 属性增补 progress 视图（`@+id/progress`，`indicatorColor=accent`、`trackColor=transparent`、`trackThickness=2.0dp`，`layout_below=image`；属性与 APK 解码原文逐项一致，仅 `@id/` 按本文件惯例写成 `@+id/`），其余部分（`year` 等）仍是上游原文；`name` 仍在 image 下方，与 APK 一致（不改成手机版的 below progress）。
- 影响核查：leanback 里用 `AdapterVodBinding` 的只有 KeepAdapter 与 HistoryPresenter，均不引用 `progress` / `year`；增补是加法，不影响二者。

### 12.5 改了哪些文件

- 新建 `app/src/leanback/java/com/fongmi/android/tv/ui/adapter/HistoryAdapter.java`（201 行）：构造取 `HistoryActivity` + 构造内自算宽高；`isDelete` / `setDelete` / `clear`（`super.clear()` + `setDelete(false)` + `History.delete(VodConfig.getCid())`）；`onCreateViewHolder`（根宽 = width，image 高 = height）；`onBindViewHolder` 按 dex `q` case 0（name、site + `getSiteVisible()`、remark 文本与可见性、delete 图标可见性、progress max/progress、`ImgUtil.load(name, pic, image)`）；点击/长按/删除均在 Adapter 内部；ViewHolder 获焦缩放动画同 KeepAdapter。
- 改 `app/src/leanback/res/layout/adapter_vod.xml`：增补 progress 视图 1 个（见 §12.4）。
- 改 `app/src/leanback/java/com/fongmi/android/tv/ui/activity/HistoryActivity.java`（161→171 行）：仅新增包内方法 `setDeleteFocusable(boolean)` 一个（供 Adapter 的删除分支用，见 §12.2）；既有调用点未改；文件头“仍缺”第 1、2 项划掉改已完成（`selector_image` 已于 2026-12-09 补进 leanback res 的旧说法一并订正）。

### 12.6 静态核对结果

通过（未实际编译，无 Android SDK）：新文件与改动文件括号均为 0 差；`adapter_vod.xml` well-formed；新 Adapter 的全部 import 在项目里存在（`Product` 取 leanback 版，`BaseDiffAdapter` / `VodConfig` / `History` / `ImgUtil` / `ResUtil` / `App` 取 main，`VideoActivity` / `HistoryActivity` 取 leanback）；HistoryActivity 对 Adapter 的调用（`new HistoryAdapter(this)`、`setItems(History.get(), Callback)`、`isDelete()`、`setDelete()`、`clear()`、`getItemCount()`）与新签名逐项对上；leanback 全树 grep `HistoryAdapter` 已无“不存在”缺口；progress 视图属性与 APK 解码原文逐项一致（仅 `@id/` → `@+id/`）。

### 12.7 仍缺什么（与本次相关）与无法判定的

- **无法判定的 3 点**（已写入新文件头）：① `RunnableC0558j` 构造的第二个 int 参数（`objArr == true ? 1 : 0`），该 boolean 含义无法确定；本文件按 case 0 分支实现（空列表则退出删除模式 + 100ms 后恢复获焦），覆盖两种取值的最终状态。② dex `S3.k.d(image, name, pic, true)` 的参数顺序与上游 `ImgUtil.load(text, url, view, vod)` 不一致（mobile dex 与上游一致），疑为 JADX 反编译产物；本文件按项目 ImgUtil 的 3 参写法调用。③ dex `p` / `r` 构造里 `if (App.a()) return;` 才设获焦监听，`App.a()` 含义无法确定；本文件按上游 leanback KeepAdapter 无条件设置。
- 与本次无关的仍缺见 §6：~~leanback SettingActivity 与手机版 SettingFragment 的 onConfigEvent（`S()` 未映射）~~已补见 §13、~~Download 启动入口与 `Download` 写入入口~~**已查实见 §14**；~~`HistoryActivity.start(Activity)` 的启动方未核查~~**已查实见 §14.5（TV 端是首页菜单“历史”项，三条路径）**。

## 13. SettingActivity / SettingFragment 的 onConfigEvent 与 S() 映射（2026-12-11）

### 13.1 结论先行：S() 不是配置重载，是 setCacheText()

§1.7 / §6 留下的说法是“`S()`（异步配置重载）未能映射”。本次逐项查清后纠正：**`S()` 是刷新缓存大小文字，即项目里已有的 `setCacheText()`**，与配置重载无关。证据链见 13.2，两个 `onConfigEvent` 已按 dex 写入项目，见 13.5。

### 13.2 S() 映射表（电视版 leanback）

dex 体：`SettingActivity.S()`（`rea-apk/jadx/leanback/sources/com/fongmi/android/tv/ui/activity/SettingActivity.java:3881`）= `S3.r.a(new O3.p(new D(this, 0), 11));`

| dex 组件 | 映射 | 证据 |
|---|---|---|
| `S3.r.a(Runnable)` | 后台线程池执行 == 项目 `App.execute(Runnable)` | `S3/r.java`：`((J) f6811a).execute(runnable)`，`f6811a` 是 6 线程固定池（Glide 包装）；项目 `App.execute` 同为 `executor.execute(runnable)`（`App.java:177-178`） |
| `O3.p(Object, int)` | R8 合并的通用 Runnable，按 int 分发；**11 只是分发号，不是优先级/任务类型** | `O3/p.java` 是全应用共用的合并 Runnable，case 0–28（滚动定位、播放器刷新、字体加载……）；case 11 只在 `S()` 调用 |
| `O3.p` case 11 | 后台算缓存目录大小并格式化 == `FileUtil.getCacheSize` 的后台一半 | `long jT = A6.g.t(p113q6.i.e())`：`p113q6.i.e()` 返回 `getCacheDir()`（`q6/i.java:1114`），`A6.g.t(File)` 是递归目录大小（`A6/g.java:739`，== 项目 `FileUtil.getDirectorySize`）；格式化 `#,##0.# + bytes/KB/MB/GB/TB` 与项目 `FileUtil.byteCountToDisplaySize` 同式；`jT <= 0` 时 `"0 KB"` |
| `App.b(Runnable)` | 回主线程 == 项目 `App.post(Runnable)` | leanback dex `App.java:141`：`f11575t.f11576i.post(runnable)`；`B0.A` case 25 调 `D.e(str)`（`B0/A.java:529-531`） |
| `D(this, 0)` | `impl/Callback` 的匿名实现（项目 `setCacheText()` 里的那个）；int 参数 0 只区分回调用途 | `D.java` 继承 `p169z1.f`（即 `impl/Callback` 的 R8 改名，5 个方法 `a/b(String)/c/d/e(String)`）；**已核实的只有 `e(String)` = `success(String)`**（case 0 写 cacheText，且项目 `setCacheText()` 的回调只 override `success(String)`）；其余 `b/c/d` 与 `error(String)/start()/success()` 的 1:1 对应未逐一追踪加载器调用点，不在此断言。`D(this, 0)` 只在 `S()` 出现；`D(this, 1/2/3)` 是配置加载回调（`R()` / `S3.d`），与本节无关 |
| `D.e(String)` case 0 | `Callback.success(String)` → 写 cacheText | `D.java:71`：`f11731N.f17974r.setText(str)`；`f17974r` 是 `ActivitySettingBinding` 的 cacheText（见 13.4）；项目 `setCacheText()` 的回调只 override `success(String)` 写 `mBinding.cacheText` |

调用点对应进一步佐证：dex `L()`（initView）末尾调 `S()`，项目 `initView()` 末尾调 `setCacheText()`；dex `D.d()` case 1（配置加载成功）也调 `S()`，项目 `getCallback().success()` → `setConfig(type)` 里也调 `setCacheText()`。

### 13.3 S() 映射表（手机版 mobile）

手机版 dex 里没有 `SettingFragment.java` 文件——R8 已把它合并进 **`S3/u.java`**（`extends P3.d` 即 BaseFragment，`q0()` 里 inflate `R.layout.fragment_setting`，binding 为 `p160w3.m f6631l0`）。EventBus 索引 `p180z3/f.java:39` 登记 `u.class` 的 `onConfigEvent`。

dex 体：`u.w0()`（`u.java:3809`）= `U3.u.a(new O(new t(this, 0), 13));`，与电视版逐项平行：

| dex 组件 | 映射 | 证据 |
|---|---|---|
| `U3.u.a(Runnable)` | 后台线程池执行 == `App.execute` | `U3/u.java:27-28`：`((I) f7214a).execute(runnable)` |
| `R3.O`（`import R3.O`）case 13 | 后台算缓存大小并格式化 | `R3/O.java:212-221`：`U3.f.h(K7.a.c())`（递归目录大小 × cacheDir）+ 同式格式化 + `"0 KB"`；**13 只是分发号** |
| `App.a(Runnable)` | 回主线程 == `App.post`（手机版 dex 里叫 `a`，电视版叫 `b`，只是 R8 改名不同） | mobile dex `App.java:96`：`f12464t.f12465i.post(runnable)`；`R0.S` case 7 调 `t.Z(str)`（`R0/S.java:138-140`） |
| `t(this, 0)` / `t.Z(String)` case 0 | `Callback.success(String)` → 写 cacheText | `S3/t.java` 继承 `U4.f`（手机版 `impl/Callback`）；`t.java:63`：`f6631l0.f19301r.setText(str)`；`f19301r` 是 `FragmentSettingBinding` 的 cacheText（见 13.4） |

### 13.4 三行 getDesc() 来源与 binding 字段对应

两版 `onConfigEvent` 的三行 setText 同源同序，来源分别是 VodConfig / LiveConfig / WallConfig 的当前配置描述（`getDesc()` 均为静态方法，项目里已存在）：

| dex 来源 | 配置类 | leanback binding 字段 → 项目字段 | mobile binding 字段 → 项目字段 |
|---|---|---|---|
| `p112q3.h.f17231a.d().getDesc()` / `p139t3.h.f18682a.d().getDesc()` | VodConfig | `f17965G` → `vodUrl` | `f19291G` → `vodUrl` |
| `p112q3.d.f17225a.d().getDesc()` / `p139t3.d.f18676a.d().getDesc()` | LiveConfig | `f17982z` → `liveUrl` | `f19308y` → `liveUrl` |
| `p112q3.j.f17240a.d().getDesc()` / `p139t3.j.f18691a.d().getDesc()` | WallConfig | `f17968K` → `wallUrl` | `f19295K` → `wallUrl` |

核对方法：`h/d/j` 三个配置单例的归属由 dex 内其他方法交叉验证——`l(Site)` 调 `h` 的 `setHome`（VodConfig）、`a(Live)` 调 `d`（LiveConfig）、type==2 分支调 `j`（WallConfig）；`p112q3.i.t(config, …)` 是 `VodConfig.load`，`p139t3.h` 同理。字段对应由 dex `L()`（initView）/ mobile `u.java:3764-3766` 的三行同序赋值与项目 `initView()` / `onRefreshEvent()` 的三行同序赋值交叉验证。类型判断：`dVar.f18838a != p152w3.c.f18832i`（电视版）/ `dVar.f20381a != p180z3.c.f20375i`（手机版）即 `Type.COMMON`——枚举常量名与顺序见 `p152w3/c.java` / `p180z3/c.java` 静态初始化块（COMMON=0 首位），与项目 `ConfigEvent.Type` 一致。

### 13.5 写入项目的方法

- **leanback** `app/src/leanback/java/com/fongmi/android/tv/ui/activity/SettingActivity.java:378`（文件 355→391 行）：`@Override` + `@Subscribe(threadMode = ThreadMode.MAIN)`，体为 `super.onConfigEvent(event)` 先行 → 非 COMMON 返回 → `setCacheText()` → 三行 setText。注解与 HomeActivity 不同是有意的：dex 里本方法自带 `@Subscribe`，索引 `p152w3/f.java:31` 同时登记 `M3.b`（BaseActivity）与 `SettingActivity`；EventBus 遇到子类 override 会跳过父类同签名方法，只跑本方法，super 调用仍由方法体第一行显式完成——与 APK 一致。
- **mobile** `app/src/mobile/java/com/fongmi/android/tv/ui/fragment/SettingFragment.java:388`（文件 355→412 行）：只写 `@Subscribe(threadMode = ThreadMode.MAIN)`，不写 `@Override`、不调 super。dex 体（`u.java:92-100`）同样没有 super 调用：`P3.d`（BaseFragment）没有 `onConfigEvent`（mobile dex 全树 grep 只有 `P3.b` / `S3/G` / `S3/u` / `HomeActivity` 四处有此方法），无 super 可调。另注意 `S3/G.java:140` 是另一个订阅方（`G extends P3.d`，VOD → `x0()` + `z0()`），不是 SettingFragment，本次未动。
- 两处均在方法头注释里写明了 dex 证据行号与 S() 映射链；各加 `import com.fongmi.android.tv.event.ConfigEvent;` 一行。

### 13.6 静态核对与仍缺

- 静态核对通过（未实际编译，无 Android SDK）：两文件括号/圆括号均为 0 差；`onConfigEvent` 各定义 1 次；`ConfigEvent` import 各 1 个；`setCacheText()` 各定义 1 次且在新方法内调用；`VodConfig/LiveConfig/WallConfig.getDesc()`、`mBinding.vodUrl/liveUrl/wallUrl/cacheText` 均为两文件既有引用；无 `TODO: restore` / `UnsupportedOperationException` 残留；本文档 §1.7、§3 item 9、§6、§8.7、§11.7、§12.7 的旧说法已划掉改已完成。
- 仍缺（与本次无关）：~~Download 启动入口与 `Download` 写入入口（全 dex 无显式启动，见 §3 item 5）~~**已查实（2026-12-11，见 §14）**；~~`HistoryActivity.start(Activity)` 的启动方未核查（见 §12.7）~~**已查实（2026-12-11，见 §14.5）**；`BaseActivity` 的 `Q()` 窗口背景路径仍按 §1.7 决定、集成阶段再定。

## 14. Download 启动入口与写入入口调查（2026-12-11）

### 14.1 结论先行：旧结论错了，入口一直都在

§3 item 5 的旧说法是“全 dex 无任何类显式启动 `DownloadActivity`，写入入口也找不到（可能在 44 个未反编译的错误类里，或经字符串/反射启动）”。本次沿主代理新 grep 的线索逐个追完后纠正：**两处启动入口都是显式 `startActivity(DownloadActivity.class)`，写入入口是解析回调链上的 `N6/m.c()`，没有字符串/反射，44 个错误类与此无关**。旧结论错的原因是当时只按类名搜 `DownloadActivity` 出现的类、没追 R8 合并的通用分发类（`D4/b`、`S3.C`、`O3.q` 的 switch 按 int 分发，启动代码藏在 case 分支里）。

### 14.2 启动入口 1：详情页“下载”按钮 → 选集对话框（下载模式）→ DownloadActivity

链路（mobile dex）：

| 步骤 | dex 证据 |
|---|---|
| 详情页 `R.id.download` 按钮 | `VideoActivity.java:3472-3473`：`final int i14 = 25;` 后 `this.f12567M.f19224u.setOnClickListener(...)`；`f19224u` = `ActivityVideoBinding` 的 `materialTextView18`，inflate 方法 `M()`（`:552-788`）里 `materialTextView18 -> R.id.download`。注意：同一 `O3.q` switch 在全文件被内联了约 30 次（每处监听一个捕获值），只有捕获值 25 的这处（体在 `:3798-3810`）是活的，其余处的 case 25 是死代码——不能只看 case 行号，要对捕获值 |
| 点按钮打开选集对话框（下载模式） | 体 `:3798-3810`（case 25）：`new C0267t()`，`f6420A0` = `mEpisodeAdapter` 的选集列表，`f6423D0` = 是否倒序，**`f6422C0 = true`**（下载模式），`y0(activity)` 显示 |
| 对话框（`R3/C0267t.java` = `EpisodeGridDialog`） | `w0()`（`:71` 前后）：标题按 `f6422C0` 显示 `detail_download` / `detail_episode`；`R.id.download` 按钮（`z0.f607o`）仅下载模式可见，`setOnClickListener(new D4.b(this, 3))`（`:71`）；分页 `C0266s.java:154` 按 `f6422C0` 把 `"download"` 布尔值放进每页 `EpisodeFragment` 的参数 |
| 对话框下载按钮 → DownloadActivity | `D4/b.java:91`（`D4.b` 是 R8 合并的通用 `OnClickListener`，case 3）：`((C0267t) obj).y()` 取 Activity 后 `startActivity(new Intent(activity, DownloadActivity.class).addFlags(268435456))`（`268435456` = `FLAG_ACTIVITY_NEW_TASK`） |

### 14.3 启动入口 2：首页 VodFragment 工具栏下载图标 → DownloadActivity

| 步骤 | dex 证据 |
|---|---|
| 工具栏 `R.id.download` 图标 | `S3/G.java`（= mobile `VodFragment`，`extends P3.d`）`q0()`（`:181-182`）：binding 第一个 `ImageView` 就是 `R.id.download`，`p160w3/p.java` 构造参数顺序确认 `f19370n` = 该 `ImageView` |
| 点图标 → DownloadActivity | `S3/G.java:1682-1683`：`final int i20 = 9;` 后 `this.f6578l0.f19370n.setOnClickListener(...)`（`S3.C` 合并监听）；体在 `:327-328`（case 9）：`startActivity(new Intent(activity, DownloadActivity.class).addFlags(268435456))`。同理：同一 switch 在 `r0()` 里被内联了 13 次（捕获值 0–12 各一处），只有捕获值 9 的这处是活的 |

其余 6 个引用 `DownloadActivity` 的 dex 文件均不是启动入口（逐个核对）：`ui/adapter/C0571n.java`（DownloadAdapter 原型，持有 `DownloadActivity` 引用）、`A0/A.java:229-230` 与 `A0/B.java:536`（取 `DownloadActivity` 字段/适配器）、`F0/HandlerC0078d.java:223-474`（下载库 Handler 遍历 Activity 找 `DownloadActivity` 发消息）、`O3/b.java`（对话框按钮监听，case 0 是“删除全部”确认：清适配器列表 + `Download.clear()` 两次 + 清 `Video/Download` 目录 + 发消息 101，见 §7）、`O3/c.java`（`DownloadListener` 实现，只记日志）。

### 14.4 写入入口：解析回调链（N6/m 单例）

`N6/m.java` 是 R8 合并的多用途类：`m(2)` 构造分支是 Glide/OkHttp 请求模型（`R6/g.java:640,668` 的 `P()/q()` 用它，与下载无关）；**默认构造的单例 `U3/f.java:46`（`public static volatile N6.m f7181a = new N6.m()`）才是下载回调**，实现 `C3.g`（`h()` / `n(String, String, Map)`，`C3/g.java`）。

完整调用链（mobile dex）：

| 步骤 | dex 证据 |
|---|---|
| 选集点击置 `vodName` | `O3/t.java:282`（VideoActivity 详情观察者，default 分支即 Episode 点击）：`U3.f.f7181a.f4785q = 标题栏文字 + "-" + episode.getName()`；随后 `E3.r.c(...)` 发起解析任务（`E3.k`，flag + url） |
| 详情加载置 `vodPic` | `O3/t.java:88`（case 2，`setDetail` 回调）：`U3.f.f7181a.f4786r = vod.getPic()` |
| 解析结果回 detail 观察者 | `O3/t.java:198-235`（case 4）：`mVar = U3.f.f7181a; mVar.f4782n = result; mVar.f4784p = videoActivity;` 有 msg 则 toast；`parse==1 \|\| jx==1` 则建解析对话框 `new B0.t(mVar)`（`B0.t` 持 `C3.g` 回调，构造在 `B0/t.java:796`）；否则直接 `mVar.c(result.getRealUrl(), result.getHeader())`（`:235`） |
| 解析对话框用户选线路 | `B0/t.java:497` 的 `n(url, parseFrom, headers)`：`App.a(new k0(this, map, str, str2, 2))` 切主线程；`A0/k0.java:48`（default 分支）：`((C3.g) tVar.f733r).n(str, str2, map)`，即调回 `N6/m.n()`；`Q3/p.java:164` 是解析 WebView 的回传点（`postMsg("addMedia", …)` → `gVar.n(m3u8-data-url, parseName, headers)`），`Q3/p.java:105` 的 `c(...)` 存回调 `f5709p`，`:145-162` 的 `d(true)` 调 `gVar.h()`（解析失败） |
| `N6/m.n()` → `c()` | `N6/m.java:106-112`：`str2` 非空则 toast `parse_from`，然后 `c(str, map)` |
| **写入点 `N6/m.c()`** | `N6/m.java:82-97`：`R6.g.r("builtin_download", false)`（即“内置下载”设置）为 false → `U3.f.b(activity, U3.f.d(str), vodName, map)`，见下；为 true → 无 `Range` 则补 `bytes=0-`，**`new Download((String) f4785q, (String) f4786r, str, I7.g.H(map).toString()).save()`（`:94`）**——4 参按项目 `bean/Download.java:82` 的构造 `(vodName, vodPic, url, header)`：`f4785q`=vodName、`f4786r`=vodPic、`str`=解析出的真实 url、末参是 headers 的 JSON；`save()` 即 `AppDatabase.getDownloadDao().insertOrUpdate(this)`（`bean/Download.java:142-143`，id=md5(url)），随后 `U4.d.b().h(new Y4.c(str, vodName, "default"), map)`（`U4/d.java:254` 的 `h()`）即 JeffMony `VideoDownloadManager.startDownload`（`U4/d.java:89` 的 `b()` 是单例，`Y4/c.java:4` 的 `c` 是 `VideoTaskItem`，`implements Cloneable` 与 5.8.0 源码一致，`h()` 内 `obtainMessage(1, item.clone())` + 入队与 5.8.0 的 `startDownload` 同构） |
| 内置下载关 → 1DM 外跳 | `U3/f.java:103` 的 `b(Activity, url, fileName, headers)`：显式 Intent 到 `idm.internet.download.manager.Downloader`（`setComponent`），带 `extra_filename` / `extra_headers` / referer / UA / cookies；返回 false（未装 1DM）则 `N6/m.c()` toast“请先去 公众号-OK猫开发 下载1dm” |

`O5/C0149q.java:164` 的 `new Download(...)` 只是 DAO 读库构造（`cVarP5.w/E` 取列值），不是写入，已排除；`O3/b.java` 的 `Download.clear()` 是删除全部，不是写入。

### 14.5 小项：leanback HistoryActivity 的启动方（已查实）

TV 端没有 `HistoryActivity.start(Activity)` 静态方法（dex 里无，项目里也无），启动全部走首页菜单“历史”项（`R.string.home_history_short`），三条路径同指一个菜单项：

| 路径 | dex 证据 |
|---|---|
| 首页菜单 Func 点击 | `P3/e.java:261`（`e0(Func)`，`P3/e extends M3.c`）：`switch (func.getResId())`，`case R.string.home_history_short` → `startActivity(HistoryActivity)` |
| 首页菜单弹窗点击 | `U1/ViewOnClickListenerC0313k.java:130`（合并点击监听，switch 在第三构造参 `f7148i`）：case 3 → `homeActivity.startActivity(HistoryActivity)`；调用点 `ui/adapter/F.java:97`（第三参 3，列表适配器） |
| 菜单键导航 | leanback `HomeActivity.java:309`（`dispatchKeyEvent`，首页当前页时按菜单索引分发）：索引 4 → `startActivity(HistoryActivity)`；同表还有 3→Live、5→Search、6→Push、7→Cast、8→Keep、9→Setting |

项目对照：TV 端 `HomeActivity.setFunc()`（`HomeActivity.java:280-289`）的菜单只有 vod/live/search/keep/push/cast/setting 7 项，**没有 `home_history_short` 项**；`onItemClick(Func)`（`:416-436`）同样无 history 分支；`dispatchKeyEvent`（`:493-497`）是上游原样（菜单键只弹站点对话框），无 dex 的索引分发。`bean/Button.java:65` 的 `Button(6, R.string.home_history_short)` 是手机版“首页按钮”设置对话框的条目，不是 TV 首页菜单。结论：**TV 端启动方在 dex 里是实的，项目里缺一段——需补 `setFunc()` 加 history 项 + `onItemClick` 加 history 分支**（dispatchKeyEvent 的索引分发是否补，见 §14.7）。

### 14.6 搜查范围（未找到的档位说明）

- 本次查实的入口全部来自已反编译的 mobile / leanback dex 树（mobile 8635 个 `.java`，leanback 8681 个），不是“疑似”。`DownloadActivity` 全树引用文件共 9 个（mobile），已逐个定性（§14.3 末）；`new Download(` 全树出现 2 处（`N6/m.java:94` 写入、`O5/C0149q.java:164` 读库），已逐个定性；leanback 全树 `DownloadActivity` 引用 0 个（Download 只在 mobile），与“Download 只在 mobile flavor”一致。
- 44 个 JADX 错误类：**与本次无关**。全量反编译时 exit 3 的 44 个 ERROR 全是 JNA `libjnidispatch.jnilib`（native 库文件，非 Java 类），没有 Java 类反编译失败；本次追的类（`D4/b`、`S3/G`、`O3/t`、`N6/m`、`B0/t`、`Q3/p`、`U4/d`、`Y4/c`、`U3/f`）全部正常反编译、无错误行。
- 仍有 2 处未完全追透（记为“疑似/未定”，不影响主链）：① `R6.g.r("builtin_download", false)` 的读取实现（`R6/g.java` 的 `r()` 是偏好读取封装，默认值 false 已确认，键名与 `setting_builtin_download` 串一致）；② leanback `HomeActivity.dispatchKeyEvent` 里菜单索引的取值源（dex 写 `com.bumptech.glide.f.y()`，疑为 R8 改名后的焦点序号工具，未追其定义——索引表本身（3=Live、4=History、5=Search…）与 `P3/e`、`U1/k` 两条路径互相印证）。

### 14.7 项目现有代码覆盖情况（缺哪一段）与补法建议（只建议，不动手）

现状核对（项目 grep）：

| dex 链路环节 | 项目现状 | 缺口 |
|---|---|---|
| 入口 1：详情页 `R.id.download` 按钮 | mobile `activity_video.xml`（上游版）**无** `R.id.download`；main/res 的 apktool 版有 `@id/download`（`@drawable/ic_action_download`，`gone`），但 mobile flavor 布局会覆盖 main 的同名布局 | ~~缺：mobile 布局加 download 视图 + `VideoActivity` 里 `onDownload()`（捕获值 25 的分支：以 `f6422C0=true` 打开 `EpisodeGridDialog`）~~ **已补（2026-12-13，见 §15；注：APK 版按钮实为 flag 标题行右侧的文字按钮 `detail_download` + `ic_detail_more`，常显，§14.7 原记的 `@drawable/ic_action_download`/`gone` 是误记，见 §15.2）** |
| 入口 1 后半：`EpisodeGridDialog` 下载模式 | 项目 `EpisodeGridDialog.java` 只有 `reverse()/episodes()`，**无下载模式**（无 download 标志、无下载按钮、无 `C0267t.f6422C0`）；`EpisodeFragment.newInstance(spanCount, items)` 也不收 `"download"` 参数 | ~~缺：dialog 加 `download(boolean)` + 下载按钮（点后 `startActivity(DownloadActivity)`）+ 每页 `EpisodeFragment` 收 `"download"` 参数（dex `C0266s.java:154` 的 bundle）；下载模式下选集点击走解析→下载链（§14.4），而非播放~~ **已补（2026-12-13，见 §15；选集点击的下载链本身是第 ③ 步，参数通路已通、点击暂为占位）** |
| 入口 2：首页 `R.id.download` 图标 | mobile `fragment_vod.xml`（上游版）**无** `R.id.download` 等 9 个视图（download/expand/history/hot/keep/retry/search/searchIcon/searchInput）；main/res 的 apktool 版全有，同样被 flavor 布局覆盖；`menu_vod.xml` 只有 search/keep/history 3 项；`VodFragment.onMenuItemClick`（`:201-203`）只有 keep/search/history | ~~缺：mobile 布局补 download 图标（或 `menu_vod.xml` 加 download 项）+ `VodFragment` 里 `DownloadActivity` 启动（dex 是工具栏图标点击，不是菜单项——建议按 dex 的图标点击补；若改走菜单项，需另行决定）~~ **已补（2026-12-13，见 §16；按 dex 图标点击补，未改走菜单。图标可见性跟 `builtin_download` 偏好绑定，见 §16.1）** |
| 写入链：解析回调 → `Download.save()` + `startDownload` | ~~**整段缺失**~~ **已补（2026-12-13 第 ③ 步，见 §17）**；当时现状：项目全树 `new Download(` 只有 `utils/Download.java:35`（另一类）；无 `builtin_download` 偏好读取（Java 层 0 命中，串 `setting_builtin_download` 只在布局/strings 里）；`VideoActivity` 有 `ParseAdapter` 但无 `N6/m` 等价回调、无 `C3.g` 等价接口 | 缺：新建下载回调（等价 `N6/m` 单例 + `C3.g` 接口，或直接复用项目 `impl/Callback` 风格）并接到解析结果回调上（`O3/t` case 4 的等价点在项目 `VideoActivity.setDetail(Result)` 附近，`mPlayers.start(result, isUseParse(), …)` 一带，见 `VideoActivity.java:605-608`），分支：内置下载开 → `new Download(...).save()` + `VideoDownloadManager.getInstance().startDownload(...)`；关 → 1DM 外跳（`U3/f.b()` 等价实现）或提示。注意 `O3/t` default 分支置 `vodName`（标题-集名）与 case 2 置 `vodPic` 两处也要一并接（项目 `setDetail` 里已有 download=true 清空 name/pic 的消费侧，见 §8.4） |
| leanback History 启动 | 见 §14.5：缺 `setFunc()` 的 history 项 + `onItemClick` 的 history 分支 | 缺：两处各加 1 行（`Func.create(R.string.home_history_short)` + `case R.string.home_history_short: HistoryActivity.start(...)`——TV 端 `HistoryActivity` 无 `start()` 静态方法，需新建一个，与 mobile `HistoryActivity.start(Activity)` 同式，或直接 `startActivity(new Intent(...))`，dex 用的是后者） |

**建议下一步**：按上表缺口分三步补（都只动 mobile/leanback flavor 代码，不动 main）：① `EpisodeGridDialog` 下载模式 + `VideoActivity` 下载按钮（入口 1）——**已于 2026-12-13 按用户选择完成，见 §15**；② `VodFragment` 下载图标（入口 2）——**已于 2026-12-13 按用户选择完成，见 §16**；③ 下载回调链（写入入口，含 `builtin_download` 偏好读取与 1DM 外跳）——**已于 2026-12-13 按用户指示完成，见 §17**。本次（§14）只调查，未改任何项目源码。

## 15. 第 ① 步：选集对话框下载模式 + 详情页下载按钮 — 完成（2026-12-13）

用户选定 §14.7 三步中的第 ① 步。只做这一步：② 首页下载图标、③ 下载回调链未动。未构建（无 Android SDK），静态核对。

### 15.1 EpisodeGridDialog 下载模式

dex 证据（`R3/C0267t.java`，`w0()` 即 initView，R8 内联了 span/titles/pager）：

| 行为 | dex 证据 | 项目实现 |
|---|---|---|
| 下载模式标志 | 字段 `f6422C0`（默认 false），`VideoActivity` case 25 置 true | `EpisodeGridDialog.download(boolean)` 链式方法 + `download` 字段 |
| 标题切换 | `C0267t.java:69`：`z0.f608p.setText(f6422C0 ? R.string.detail_download : R.string.detail_episode)`（`f608p` = binding 的 `episode` 标题，构造参数序：download、episode、pager、tabs） | `initView()` 里 `binding.episode.setText(download ? R.string.detail_download : R.string.detail_episode)` |
| 下载按钮可见性 | `C0267t.java:70`：`z0.f607o.setVisibility(f6422C0 ? 0 : 4)`，即 VISIBLE / **INVISIBLE**（不是 GONE） | `binding.download.setVisibility(download ? View.VISIBLE : View.INVISIBLE)` |
| 下载按钮点击 | `C0267t.java:71`：`setOnClickListener(new D4.b(this, 3))`；`D4/b.java:88-91` case 3：`((C0267t) obj).y()` 取 Activity 后 `startActivity(new Intent(activity, DownloadActivity.class).addFlags(268435456))`，**不 dismiss 对话框** | `initEvent()` 绑定 `onDownload()`：`requireActivity().startActivity(new Intent(requireActivity(), DownloadActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))`，不 dismiss |
| 分页传参 | `R3/C0266s.java:154`：每页 bundle 先 `putBoolean("download", f6422C0)`，再 spanCount、items | `PageAdapter.createFragment` 调 `EpisodeFragment.newInstance(download, spanCount, subList)` |

布局：项目 mobile `dialog_episode_grid.xml` 原是上游版（标题无 id、无下载按钮），与 APK 版不同。已按 APK 版（main/res apktool 解码）重构标题行：横向行内 `episode` 标题（weight 1、gravity left）+ `download` 按钮（weight 1、gravity right、文字 `detail_download_list`、`drawableEndCompat=@drawable/ic_download_more`，布局里无 visibility 属性、默认可见，非下载模式由代码置 INVISIBLE，与 dex 一致）。类名用上游写法（LinearLayoutCompat / MaterialTextView；APK 解码的 LinearLayout / TextView 是 apktool 改写形态）。

### 15.2 详情页下载按钮

dex 证据：按钮是 flag 标题行右侧的文字按钮，不是图标按钮。APK 布局（main/res apktool 解码 `activity_video.xml`，默认与 sw600dp 两份一致）：flag 标题行（center_vertical，marginStart 16dp、marginEnd 12dp；默认版另有 marginTop 16dp，sw600 版无）内依次为 `detail_flag` 标题、weight 0.1 的 spacer、`@id/download` MaterialTextView（14sp、白色、gravity center、文字 `detail_download`、`drawableEndCompat=@drawable/ic_detail_more`，无 visibility 属性、常显；dex 里除 `VideoActivity.java:3473` 绑监听外无任何可见性切换）。点击体 case 25（`:3798-3810`）：reverse = `mHistory.isRevSort()`，episodes = `mEpisodeAdapter` 列表（null 时空表），`f6422C0 = true`，显示对话框。

项目实现：mobile `activity_video.xml` 与 `layout-sw600dp/activity_video.xml` 两份的 flag 标题都改成上述行结构（类名用上游写法）；`VideoActivity.initEvent()` 绑 `mBinding.download` → 新增 `onDownload()`，与 `onMore()` 同式多 `.download(true)`。普通选集入口 `onMore()` 未改。

纠正 §14.7 一处误记：§14.7 入口 1 行写的“main/res apktool 版有 `@id/download`（`@drawable/ic_action_download`，`gone`）”是把首页 `fragment_vod.xml` 的下载图标（`ic_action_download`、24dp、`gone`，属入口 2）误记到了详情页；详情页按钮实为上述文字按钮、常显。已在 §14.7 该行注明。

本次未顺带改的 APK 布局差异（与第 ① 步无关，仍为项目现状）：flag/episode 标题在 APK 里是 bold；episode 行的 `more` 在 APK 里是文字按钮（`detail_more` + `ic_detail_more`），项目里仍是上游的图标（`ic_action_more`）；`reverse` 图标 APK 是 `ic_detail_reverse`，项目里是 `ic_action_reverse`。这些只影响外观、不影响行为，留待以后统一处理时再定。**已处理（2026-12-14，见 §24）：三处均已按 APK 布局对齐 mobile 两份 activity_video.xml。**

### 15.3 EpisodeFragment 参数通路与第 ③ 步接点

- `EpisodeFragment.newInstance(boolean download, int spanCount, List<Episode> items)`，arguments 按 dex 顺序先放 `"download"`；`getDownload()` 读出。全项目调用方只有 `EpisodeGridDialog.PageAdapter` 一处，已同步。
- dex 点击去向（`S3/C0279f.java:26-32` 的 `d(Episode)`）：`getBoolean("download")` 为真 → 发到 activity 级 ViewModel 的下载通道 `E3.r.f`（`MutableLiveData<Episode>`），为假 → 播放通道 `E3.r.f2294g`。下载通道的观察者是 `O3/t.java` default 分支（`:282` 起：置 `vodName` 为“标题-集名”、发起解析任务，**不 dismiss 对话框**）；播放通道观察者是 `O3/t.java` case 6（`videoActivity.d(episode)` + `p0()`）。
- 项目现状与接点：项目走 FragmentResult（`"result"` → 对话框 `listener.onItemClick` → dismiss），没有 ViewModel 双通道。本次 `EpisodeFragment.onItemClick` 先按 `getDownload()` 分流：下载模式直接 return 并留 TODO 注释指向第 ③ 步（**点击暂无可见行为**，不编造下载链、也不误触发播放）；非下载模式保持原 FragmentResult 不变。第 ③ 步要接的点就是这个 TODO 分支：建等价下载通道/回调，接 `O3/t` default 分支的等价逻辑（置 vodName、解析、结果回 `N6/m` 写记录，见 §14.4），并决定对话框去留（dex 是不 dismiss）。

### 15.4 改动文件与静态核对

- `app/src/mobile/java/com/fongmi/android/tv/ui/dialog/EpisodeGridDialog.java`：137 → 163 行。
- `app/src/mobile/java/com/fongmi/android/tv/ui/fragment/EpisodeFragment.java`：76 → 95 行。
- `app/src/mobile/java/com/fongmi/android/tv/ui/activity/VideoActivity.java`：1734 → 1743 行。
- `app/src/mobile/res/layout/dialog_episode_grid.xml`：33 → 61 行（标题行重构）。
- `app/src/mobile/res/layout/activity_video.xml`：319 → 342 行；`app/src/mobile/res/layout-sw600dp/activity_video.xml`：320 → 343 行（flag 标题行 + 下载按钮）。
- 静态核对（未编译）：3 个 Java 文件括号/圆括号均平衡（22/22、10/10、260/260）；3 个布局 XML well-formed、无重复 id；`R.string.detail_download` / `detail_download_list` / `detail_episode`、`ic_download_more` / `ic_detail_more`、`DownloadActivity` 类均存在；dialog 布局 id 为 episode/download/tabs/pager，与 dex binding 字段一一对应；`EpisodeFragment.newInstance` / `EpisodeGridDialog.create` 调用方全项目核对无遗漏；leanback 无 EpisodeGridDialog/EpisodeFragment 引用，未受影响。

### 15.5 仍缺

- ~~第 ② 步：首页 `VodFragment` 下载图标（入口 2；注意 APK `fragment_vod.xml` 里该图标布局默认 `gone`，补时要核对 dex `S3/G.java` 里置可见的时机）~~ **已补（2026-12-13，见 §16；可见性跟 `builtin_download` 偏好绑定）**。
- ~~第 ③ 步：下载回调链（§15.3 的 TODO 分支为接点；含 `builtin_download` 偏好读取、1DM 外跳、`Download.save()` + `startDownload`）~~ **已补（2026-12-13，见 §17）**。
- 遗留小项不变：leanback 首页 history 菜单项、quickjs JS 打包选择、CN=Shmx keystore、首次 CI 编译验证；§15.2 记的详情页标题 bold / more 文字按钮 / reverse 图标三处外观差异。

## 16. 第 ② 步：首页 VodFragment 下载图标 — 完成（2026-12-13）

用户选定 §14.7 三步中的第 ② 步。只做这一步：第 ③ 步下载回调链未动。未构建（无 Android SDK），静态核对。

### 16.1 可见性时机结论（先查 dex，再写代码）

APK `fragment_vod.xml` 里下载图标布局默认 `gone`。dex 里置可见的代码是实的，不是“一直 gone”：

| 事项 | dex 证据 |
|---|---|
| 唯一 `setVisibility` | `S3/G.java:2137`（`x0()` 内）：`f19370n.setVisibility(R6.g.r("builtin_download", false) ? 0 : 8)`——**可见性跟 `builtin_download`（内置下载）偏好绑定**，开才显示、关则 GONE。`f19370n` 全文件只有两处引用（`:1683` 绑监听、`:2137` 置可见），无捕获值纪律问题 |
| `x0()` 全体（`:2133-2138`） | 共 4 行：`searchInput`（`f19365A`，LinearLayout）与 `title`（`f19366B`）+ `searchIcon`（`f19382z`）按 `H6.l.n0()`（首页 UI 模式）互斥显隐，最后一行才是下载图标。字段归属由 `p160w3/p.java` 字段类型 + APK 布局默认可见性（title/searchIcon gone、searchInput visible）交叉确认 |
| 调用时机 1：initView | `S3/G.java:1952`，`t0()`（initView 等价）里 RecyclerView/pager 装配后调 `x0()` |
| 调用时机 2：配置事件 | `S3/G.java:140-145` `onConfigEvent`：`type == VOD`（`p180z3.c.f20376n`，枚举静态块确认 VOD=1）→ `x0()` + `z0()`（刷 logo） |

含义：内置下载关着时首页没有下载图标入口（与 §14.4 写入链的分支一致——关时走 1DM 外跳，下载列表页无从进入）；在设置里打开后，下次进首页或 VOD 配置事件到达时图标出现。

### 16.2 还原细节

- 布局（mobile `fragment_vod.xml`，111 → 128 行）：上游版是 `MaterialToolbar` + `menu_vod.xml` 菜单（search/keep/history），APK 版是自定义工具栏行（logo/title/searchInput/searchIcon/keep/**download**/history 图标行）。本次只补 download 一个图标、不重构整行：`AppCompatImageView`（与同布局 logo 同类名写法）放进 Toolbar 作 `layout_gravity="end"` 子视图，紧挨菜单图标组；尺寸/边距/图标按 APK 还原（24dp、`marginEnd` 12dp、`ic_action_download`、`selectableItemBackgroundBorderless` 背景、默认 `gone`）。与 APK 的顺序差异：APK 是 keep/download/history，项目是 download + 菜单组 search/keep/history——整行重构（连同 searchInput/hot/searchIcon/expand 等其余 8 个视图）是另一件事，未顺带做，见 §16.4。
- `VodFragment.java`（356 → 386 行）：`initEvent()` 绑 `mBinding.download` → `onDownload()` 显式 `startActivity(DownloadActivity)` + `FLAG_ACTIVITY_NEW_TASK`（dex case 9，`:327-328`）；`setDownloadVisible()` 只还原 `x0()` 的下载行（其余三行对应的 searchInput/searchIcon 视图在 mobile 布局里不存在，未还原，代码注释已写明）；调用点两处与 dex 对应——`initView()` 里 `setRecyclerView()` 之后（dex `t0()` 同位）、新增 `onConfigEvent` 订阅（VOD → `setDownloadVisible()` + `setLogo()`，dex `x0()+z0()`）。`onMenuItemClick` 未改，菜单未加 download 项（按 dex 图标点击，不改走菜单）。
- `Setting.java`（main，305 → 314 行）：新增 `isBuiltinDownload()` 读侧（`Prefers.getBoolean("builtin_download")`，等价 dex `R6.g.r("builtin_download", false)`；`Prefers.getBoolean(String)` 默认 false，与 dex 默认值一致）。写侧（设置页开关）不在本步，等第 ③ 步一并接；项目里目前也没有 `setting_builtin_download` 的开关行布局（串只在 strings 里）。

### 16.3 静态核对（未编译）

- `VodFragment.java` 括号 57/57、圆括号 280/280；`Setting.java` 括号 73/73、圆括号 171/171。
- `fragment_vod.xml` XML well-formed，id 无重复（appBar/toolbar/logo/title/**download**/type/pager/progress/filter/link/top），binding 字段 `download` 与布局 id 对应。
- 符号均存在：`R.id.download`（新布局）、`ic_action_download`（main/res/drawable）、`DownloadActivity`（mobile）、`ConfigEvent.Type.VOD` + `getType()`、`Prefers.getBoolean(String)`（catvod）。
- leanback 无 `fragment_vod.xml`、无相关引用，未受影响（`Setting.isBuiltinDownload()` 在 main，TV 端暂无调用方，无害）。
- 两文档无残留未划掉的“VodFragment 无下载图标”旧说法（§14.7 入口 2 行、§15.5 第 ② 步均已划掉改已完成）。

### 16.4 仍缺

- ~~第 ③ 步：下载回调链（§15.3 的 TODO 分支为接点；含 `builtin_download` 写侧开关、1DM 外跳、`Download.save()` + `startDownload`）~~ **已补（2026-12-13，见 §17）**。注意图标可见性已先行接好：开关打开前图标不显示，与 APK 一致。
- ~~首页工具栏整行差异（未顺带改）：APK 自定义行 vs 上游 Toolbar+菜单；searchInput/hot/searchIcon/expand 等其余视图与 `x0()` 的首页 UI 模式三行未还原~~ **已对齐（2026-12-14，见 §20）**。
- 遗留小项不变：leanback 首页 history 菜单项、quickjs JS 打包选择、CN=Shmx keystore、首次 CI 编译验证；§15.2 详情页三处外观差异。

## 17. 下载链第 ③ 步：下载回调链已补（2026-12-13）

用户指示“继续开工”，做 §14.7 三步中的第 ③ 步（最大的一步）：下载回调链，含 `builtin_download` 写侧开关、1DM 外跳、`Download.save()` + `startDownload`。只做这一步；未构建（无 Android SDK），静态核对。动手前把 §14.4 的 dex 证据逐项复核了一遍，并新查了四处：`q.x()` 的真身、`U3.f.b()/d()` 的 extras 与 URL 变换、`B0.t` 的真身、`builtin_download` 开关在 dex 里的位置。

### 17.1 新查实的 dex 证据（四处）

- **`q.x()` 是关进度框**：`q` 是 R8 合并类（`android/support/v4/media/session/q.java`），`x()`（:206）dismiss 单例进度对话框，`T(String)`（:154）是 toast（取消上一个、LENGTH_LONG），`S(int)` 是按 resId toast，`I(activity)` 是显示进度框。项目等价物是 `Notify.dismiss()` / `Notify.show(String)` / `Notify.show(int)` / `Notify.progress(Context)`，逐项对上。
- **`B0.t` 不是解析对话框，是 ParseJob 等价物**（更正 §14.4 “建解析对话框”措辞）：`B0/t.java` 是合并类，ParseJob 分支四件套齐全——`y(Result, boolean)`（:711）= `ParseJob.start`（setParse 逻辑与项目逐行同构）、`A()`（:260）= `stop()`（取消 future、关执行器、停/毁 WebView）、`n()`（:497）= onParseSuccess 切主线程、`h()`（:378）= onParseError 切主线程。项目 `ParseJob.create(callback).start(result, useParse)` 即等价物，且项目 ParseJob 回调前已 `App.post` 切主线程。`C3.g` 接口（`h()` / `n(String, String, Map)`）就是项目 `impl/ParseCallback`（`onParseError()` / `onParseSuccess(headers, url, from)`，参数顺序不同）。
- **`U3.f.b()`（1DM 外跳，`U3/f.java:103`）**：JADX 把方法体重复输出两遍、布尔条件被打乱，只能按语义重构：`empty = headers==null || headers.isEmpty()`；目标包 `g(empty ? 0 : 157)`——157 是 JADX 匹配的 `Token.DOTDOT` 常量值（`Token.java:56` 核实），语义是“带 headers 时要求 1DM versionCode ≥ 157”（第二份拷贝里 null 时也传 157，是 JADX 重复伪影，属重构歧义，已在代码注释写明）；Intent ACTION_VIEW、组件 `(pkg, "idm.internet.download.manager.Downloader")`、SDK≥30 加 CATEGORY_BROWSABLE、`putExtra("secure_uri", false)`、`setData(Uri.parse(url))`、`extra_filename`=vodName（非空才放）、`extra_headers`=headers 的 Bundle（非空才放）；`extra_referer/extra_useragent/extra_cookies` 在 dex 里被 `!TextUtils.isEmpty(null)` 守卫，是死代码，永不放入；`startActivity` 成功返回 true，任何异常返回 false。`g(minVersion)` 依次试 `idm.internet.download.manager.plus` → `idm.internet.download.manager` → `idm.internet.download.manager.adm.lite`，都没有抛 `Exception("To download content install 1DM")`，版本太旧抛 `Exception("To download content update 1DM")`；`f(pm, pkg, min)` 返回 1（可用）/2（太旧）/3（未装）。
- **`U3.f.d(str)`（外跳前 URL 变换，OKTV 新增，项目无等价物）**：空串返回空串；`uri = z(str)`（`z` = 项目 `UrlUtil.uri`，同文件 `s/x/a` 分别是 `UrlUtil.host/scheme/convert`）；若 `str.contains(".m3u8") && (Prefers.getBoolean("remove_advert", true) || Sniffer.getRule(uri).getRegex().size() > 0)`，改写为本地代理 `http://127.0.0.1:<Proxy.getPort()>/m3u8.m3u8?url=` + URLEncoder 编码的原串（去广告）；若结果不以 `http://127.0.0.1:` 开头、或以 `http://127.0.0.1:9978/m3u8` 开头，直接返回；否则（其它本地代理 URL）取 `url` 查询参数还原原地址（空则返回原样）。`t.a(uri)` 已核实是 `Sniffer.getRule`（`U3/t.java:28`，dex 里 public static；项目里是 private，本次改 public 并注释）。
- **`builtin_download` 开关在 dex 里的位置**：只在 mobile。`S3/p.java` 是 SettingCustomFragment（继承 BaseFragment、inflate `fragment_setting_custom`），12 个点击绑定捕获值 0–11，**case 5 = builtin_download 开关**，绑 `R.id.download` 行 / `downloadText`（绑定在 `S3/p.java:2826` 捕获 5）；行为：`Prefers.put("builtin_download", !getBoolean(..., false))`、开关文案 on/off（`v0(boolean)` :4160 = `setting_on/setting_off`）、然后 `p180z3.d.D()` = **发 ConfigEvent(Type.VOD)**（`p180z3/d.java` + `c.java` 枚举 COMMON0/VOD1/LIVE2/WALL3/BOOT4 核实），首页图标可见性靠第 ② 步接好的 onConfigEvent VOD 分支刷新；`initView`（`t0()` :4152）初始化 downloadText。布局行序：title/size/playSpeed/pressSpeed/incognito/aggregatedSearch/homeDisplayName/siteSearch/removeAd/**download**/language/debug/reset。导航入口是首页 ViewPager 第 3 页（`p041f5/d.java:252` `new p()`；页序 0=G、1=u SettingFragment、2=x、3=p、4=C0276c）。**leanback dex 无 `builtin_download` 代码引用**（只有 R.java 串），TV 端没有这个开关行，leanback SettingCustomActivity 不加。
- ~~**SettingCustomFragment 在项目里整页不存在**（无 Java 文件、无 mobile `fragment_setting_custom.xml`；上游锚点 tarball 也没有——是 OKTV 新增页；main/res/layout 的 apktool 版布局有，download 行在 :41-43）。整页恢复（连同首页 ViewPager）是独立大项，不在本步范围。~~已恢复（2026-12-13，见 §18）。

### 17.2 回调类设计与挂点对照

- **新建** `app/src/mobile/java/com/fongmi/android/tv/download/DownloadCallback.java`（211 行，mobile flavor，Download 只在 mobile）：dex `N6/m` 单例等价物（`U3/f.java:46` 静态实例，`volatile` 同 dex），implements 项目 `impl/ParseCallback`（= dex `C3.g`）。字段对应 dex：result/useParse/activity/parseJob/vodName/vodPic；activity 引用持有方式与 dex 一致（每次下载结果赋值），不改 WeakReference、不自作主张改架构，注释写明。方法映射：`handleResult(activity, result, useParse)` = `O3/t` case 4 分支（存字段；hasMsg 只 toast msg、**不关进度框**，与 dex 一致；parse==1||jx==1 先停旧 ParseJob 再 `ParseJob.create(this).start(result, useParse)`；否则直接 `download(result.getRealUrl(), result.getHeader())`）；`onParseSuccess(headers, url, from)` = `N6/m.n()`（from 非空 toast `parse_from` 后 `download(url, headers)`）；`onParseError()` = `N6/m.h()`（关进度框 + toast 字面量 `"parse error"`）；`download(url, headers)` = `N6/m.c()` 写入点；`start1DM/find1DM/check1DM` = `U3/f.b()/g()/f()`；`realUrl` = `U3/f.d()`。
- **`download()` 两分支照 dex `c()`（:82-97）**：先 `Notify.dismiss()`（= `q.x()`）；`Setting.isBuiltinDownload()` 关 → `start1DM(activity, realUrl(url), vodName, headers)`，返回 false toast 原文“请先去 公众号-OK猫开发 下载1dm”；开 → 无 Range 头补 `"Range"="bytes=0-"`、`new Download(vodName, vodPic, url, App.gson().toJson(headers)).save()`（dex `I7.g.H(map).toString()` 即 Gson 把 headers 序列化成 JSON 对象串，DownloadAdapter.parseHeaders 反向解析同式）、`VideoDownloadManager.getInstance().startDownload(new VideoTaskItem(url, "", vodName, "default"), headers)`（与 DownloadAdapter 同式；2 参重载无 enqueue/PENDING/MSG 1 前奏的已知差异注释写明）、toast `R.string.download_join`（串存在，main/res values :137）。一处小偏差：dex 假设 headers 非 null（`map.containsKey`），项目加了 null 守卫（`Result.getHeader()` 本就永不为 null，ParseJob 回调可能传空），注释写明。
- **SiteViewModel 下载通道**（main，`SiteViewModel.java` 328 行）：dex `E3/r.java` 是 OKTV 改过的 ViewModel，7 个 LiveData 通道（上游 4 个 result/player/search/action + 下载选集 f + 播放选集 g + 下载结果 h），任务类型 EnumMap `E3.q` {RESULT, PLAYER, ACTION} 按类型取消。项目只加两个下载通道 `download`（MutableLiveData<Result>）+ `downloadEpisode`（MutableLiveData<Episode>）和 `downloadContent(key, flag, id)`；播放选集通道不加（项目播放路径不经 ViewModel）；`playerContent` 的 lambda 体抽成 `fetchPlayer(key, flag, id)` 两通道共用，行为不变。已知差异：项目 `execute()` 单 future 取消 vs dex 按任务类型取消，注释写明。leanback 只多了两个无人观察的字段，无行为变化。
- **EpisodeFragment 接点**（94 行）：TODO 分支改为 `new ViewModelProvider(requireActivity()).get(SiteViewModel.class).downloadEpisode.setValue(item)`（dex `S3/C0279f.d()` 发 `E3.r.f` 通道同构），不 dismiss 对话框（dex 如此）；非下载模式 FragmentResult 播放路径不变。TODO 注释已移除。
- **VideoActivity 挂点**（1773 行）：新增两个观察者字段 `mObserveDownloadEpisode`/`mObserveDownload`，initView 赋值、setViewModel observeForever、onDestroy removeObserver，与现有三个观察者同式。`onDownloadEpisode(episode)` = dex `O3/t` default 分支（:276-289）：`Notify.progress(this)`（= `q.I(activity)`）、`setVodName(mBinding.name.getText() + "-" + episode.getName())`（dex 标题取 binding name TextView 文本，:282）、`mViewModel.downloadContent(getKey(), getFlag().getFlag(), episode.getUrl())`（dex `E3.r.c(PLAYER, h, E3.k(key, 0, flag, url))`，case 0 = playerContent 拉取）。`onDownloadResult(result)` = dex case 4 入口：useParse 用与播放路径 `setPlayer` 完全相同的表达式（dex 在观察者里算等价 z10 存 `mVar.f4781i`），再 `DownloadCallback.get().handleResult(this, result, useParse)`。`setDetail(Vod)` 在 checkName 后加 `DownloadCallback.get().setVodPic(item.getPic())`（dex case 2 :88，详情加载置 vodPic）。
- **开关写侧**：`Setting.java`（main，317 行）加 `putBuiltinDownload(boolean)`（`Prefers.put("builtin_download", ...)`，与 `putIncognito` 同式）。开关行放 mobile `SettingFragment`（427 行）+ `fragment_setting.xml`（420 行）：incognito 行之后复制同结构一行（id download/downloadText，标题 `@string/setting_builtin_download`，串在 main/res 三语已有）；`setOtherText` 初始化 downloadText、`initEvent` 绑定、`setDownload` = 翻转偏好 + 更新文案 + `ConfigEvent.vod()`（dex `p180z3.d.D()` 等价，项目已有静态方法）。**位置偏差（明说）**：dex 开关行在 SettingCustomFragment（首页 ViewPager 第 3 页），该页项目未恢复；先放 SettingFragment 让开关可达，布局与代码注释都写明，恢复自定义设置页时把行挪过去。leanback 不加（dex 无证据）。

### 17.3 静态核对（未编译）

- 改动 7 个 Java 文件括号/圆括号平衡（单遍词法扫描，跳过注释/字符串/字符字面量）：DownloadCallback 29/29、112/112；SiteViewModel 41/41、363/363；EpisodeFragment 10/10、44/44；VideoActivity 262/262、1783/1783；SettingFragment 66/66、317/317；Setting 74/74、166/166；Sniffer 5/5、67/67。
- 引用符号逐项存在：`bean/Download` 构造 `(vodName, vodPic, url, header)` + `save()`；JeffMony 5.8.0 `VideoTaskItem(url, coverUrl, title, groupName)`（:40）与 `VideoDownloadManager.startDownload(item, Map)`（:186）；`R.string.download_join`（values :137）、`parse_from`（:375）、`setting_builtin_download`；`Setting.isBuiltinDownload/putBuiltinDownload`；catvod `Prefers.put/getBoolean`；`ConfigEvent.vod()`；`Sniffer.getRule`（已改 public）；catvod `Proxy.getPort()`；`ParseJob.create/start/stop`；`Notify.progress/dismiss/show`；`App.gson()`；`ResUtil.getString(resId, args)`。
- `fragment_setting.xml` XML 合法（ElementTree 解析通过），27 个 id 无重复，download/downloadText 与 binding 字段对应。
- EpisodeFragment TODO 已移除；grep 无残留“下载回调链未补/写入链缺失”未划说法（§14.7/§15.5/§16.4 已划掉改已完成）。
- leanback 隔离：leanback 源码 grep `DownloadCallback|downloadEpisode|downloadContent` 0 命中；SiteViewModel 改动为纯增字段/方法，leanback 无行为变化。

### 17.4 仍缺什么

- 下载链三步（① 选集对话框下载模式+详情按钮、② 首页图标、③ 回调链）至此补齐。仍缺：~~SettingCustomFragment 整页恢复（mobile，含把 builtin_download 开关行挪回原位、首页 ViewPager 第 3 页）~~已恢复（2026-12-13，见 §18）；leanback 首页 history 菜单项；quickjs 5 个 JS 打包选择；chaquo Python 3.10 vs APK 3.8；~~首页工具栏整行差异与其余 8 个视图 + x0() 前三行 UI 模式~~已对齐（2026-12-14，§20）；详情页三处外观差异（标题 bold、more 文字按钮、reverse 图标）；DownloadAdapter TODO 2（队列实例 manager 私有无 getter，写不出）；BaseActivity Q() 窗口背景；空标记接口；Backup 是否含 Download 未定。
- 首次 CI 编译验证（Room 生成 36.json 并核对迁移、合并 manifest 权限、forcetech/tvbus/zlive abiFilters）；CN=Shmx keystore 与 release 签名；建 GitHub 仓库前先问用户用哪个账号。

## 18. SettingCustomFragment 整页恢复（2026-12-13）

用户指示“继续”，做遗留小项里最大的一件：恢复 mobile 的 SettingCustomFragment 整页，并把 `builtin_download` 开关行从 SettingFragment 挪回。只做这一件；未构建（无 Android SDK），静态核对。§17.1 的开关位置记录不变，本节补整页。

### 18.1 dex 证据

- **整页**：`S3/p.java`（4163 行，extends `P3.d` 即 BaseFragment）；`q0()` inflate `fragment_setting_custom`，`r0()` 是 initEvent，`t0()` 是 initView，`v0(boolean)` 是开关文案（`setting_on/setting_off`），`u0(float)` 是 `String.format(Locale, "%.2f", f)`。12 个点击监听是同一匿名类 `S3/l`，JADX 把 switch 内联复制 12 份；按“绑定捕获值对 case 号”逐项辨认，绑定字段经 `p160w3/n` 构造参数顺序对回布局 id，12 case 全部属于本页，无合并进来的别页逻辑。布局行序（main/res apktool 原文，58 行）：title/size/playSpeed/pressSpeed/incognito/aggregatedSearch/homeDisplayName/siteSearch/removeAd/download/language/debug/reset，id 与 dex `q0()` 取 id 一一对应，直接用，无 mobile 覆盖版。
- **分页**：首页共 5 页（`p041f5/d.java` `I(int)`）：0=`S3/G`（fragment_vod）、1=`S3/u`（fragment_setting）、2=`S3/x`（fragment_setting_player）、3=`S3/p`（本页）、4=`S3/C0276c`（fragment_backup）。即本页是 index 3（第 4 页），§17 说的“第 3 页”是 index 口径。入口只有 SettingFragment 的 custom 行（`S3/u` case 3 → `HomeActivity.S(3)`；main/res `fragment_setting.xml` 里 custom 行在 player 行之后、backupRestore 行之前）；无别处 start/跳转。返回键 `HomeActivity.q()`：position 4/3/2 时 `S(1)` 回设置页，position 1 时选回 vod 标签。底部导航只有 vod/live/setting 三项，本页无标签（与项目一致，未动导航）。
- **取值**：`R6.g` 是 Prefers（`Q`=put、`r`=getBoolean、`w`=getInt、`v`=getFloat）；`H6.l` 是 R8 合并的 Setting 等价物——`n0()`=`home_display_name` 默认 true、`j0()`=`debug` 默认 false、`a0()`=`language`（默认按系统语言：zh-CN→1、zh 其它→2、其它→0；键名经 `IJKM_KEY_LANGUAGE` 常量核实为 `"language"`）、`d0()`=`press_speed` 默认 3.0 钳制 2~5。重启 `U3.y.h(activity)` = makeRestartActivityTask + exit(0)，项目等价物 `App.restart()`；延迟 `App.b(runnable, 1000)` = `App.post(runnable, 1000)`。恢复出厂 `new Thread(new F3.d(8))` → `pm clear <包名>`。滑块框 `R3.B(0/1, fragment)` inflate `dialog_play_speed`（步长 0.25，0.5~5）/ `dialog_press_speed`（步长 0.5，2~5），main/res 布局原文已有；确定写滑块值，取消写打开时的初值（负按钮监听 default 分支写 `f6306b`），dim 0，show 后赋初值。语言应用 dex 用 Lingver，项目未引入，沿用 leanback 先例改 AppCompatDelegate。

### 18.2 行对照表（布局序）

| 行 | dex case | 偏好键 / 默认 | 行为 |
|---|---|---|---|
| size | 0 | `size` / 2 | select_size 单选框，改后 RefreshEvent.size() |
| playSpeed | 9 | `play_speed` / 1.0 | 滑块框，初值 max(int(v/0.25)*0.25, 0.5) |
| pressSpeed | 10 | `press_speed` / 3.0 钳 2~5 | 滑块框，初值 max(int(v/0.5)*0.5, 0.5) |
| incognito | 11 | `incognito` / false | 开关 |
| aggregatedSearch | 1 | `aggregated_search` / false | 开关 |
| homeDisplayName | 2 | `home_display_name` / true | 开关 + ConfigEvent.vod() |
| siteSearch | 3 | `site_search` / true | 开关 |
| removeAd | 4 | `remove_advert` / true | 开关 |
| download | 5 | `builtin_download` / false | 开关 + ConfigEvent.vod()（挪回原位） |
| language | 7 | `language` / 按系统 | 单选框，应用语言，延迟 1000ms 重启 |
| debug | 6 | `debug` / false | 开关；开时打开 `http://127.0.0.1:<port>/log.html`；开/关都延迟 1000ms 重启 |
| reset | 8 | — | 确认框（dialog_reset_app/data），后台线程 pm clear |

initView 赋值顺序照 dex `t0()`（debug 在 language 之前）；initEvent 绑定顺序照 dex `r0()`。上游 `Setting.java` 无 aggregated_search/home_display_name/site_search/remove_advert/debug/language/play_speed/press_speed 的 getter，沿用 leanback SettingCustomActivity 先例直接用 Prefers + 同款默认值/钳制；size/incognito/builtin_download 用 Setting 现有读写侧，未新增 Setting 方法。

### 18.3 改动文件

- **新建** `app/src/mobile/java/com/fongmi/android/tv/ui/fragment/SettingCustomFragment.java`（279 行）：整页 12 行，binding `FragmentSettingCustomBinding`（main/res 布局生成），滑块框 binding `DialogPlaySpeedBinding`/`DialogPressSpeedBinding`。
- `HomeActivity.java`（272→281 行）：getItem 加 position 3，onBackInvoked 加 isVisible(3)→change(1)。position 4（BackupFragment，dex `S3/C0276c`，fragment_backup）~~项目尚未恢复，暂缺~~已恢复（2026-12-14，§19）。
- `SettingFragment.java`（427→424 行）：删 download 行三处（setOtherText 初始化、initEvent 绑定、setDownload 方法），加 custom 行绑定 + `onCustom` → change(3)；头注更新。`Setting.isBuiltinDownload()/putBuiltinDownload()` 未动。
- `app/src/mobile/res/layout/fragment_setting.xml`（420→407 行）：删 download/downloadText 行与暂放注释，player 行后加 custom 行（id custom、文案 setting_custom，与 dex main/res 行序一致）。
- leanback 未动（grep SettingCustomFragment 0 命中）；SettingCustomActivity 不加 download 行（dex TV 无此行，§17 已核实）。

### 18.4 静态核对（未编译）

- 3 个 Java 文件括号/圆括号平衡（词法扫描跳过注释/字符串/字符字面量）：SettingCustomFragment 34/34、235/235；SettingFragment 66/66、310/310；HomeActivity 45/45、200/200。
- 引用符号逐项存在：`Setting.getSize/putSize/isIncognito/putIncognito/isBuiltinDownload/putBuiltinDownload`；catvod `Prefers.put/getBoolean/getFloat/getInt`、`Proxy.getPort()`；`ConfigEvent.vod()`、`RefreshEvent.size()`、`App.post/restart/localeForLanguage`、`ResUtil.getStringArray`；字符串 setting_custom/setting_size/setting_play_speed/player_speed/setting_on/setting_off/setting_language/dialog_reset_app/dialog_reset_app_data/dialog_positive/dialog_negative 与数组 select_size/select_language 均在 main/res；`R.id.slider`、`R.id.custom` 在 ids.xml 有定义。
- 两布局 XML 合法、id 无重复（fragment_setting 26 个、fragment_setting_custom 24 个）；SettingFragment 与布局 grep 无 downloadText/setDownload/暂放/挪回残留。
- 已知差异未顺带改：dex 的 SettingFragment 整页与上游不同（main/res 版有 custom/backupRestore/about/pull/transmit 行，无 size/incognito 行——已移入本页），项目仍用上游布局 + 本次加的 custom 行，故 size/incognito 在设置页与本页各有一份~~；BackupFragment（position 4）未恢复~~（2026-12-14 已对齐并恢复，§19）；底部导航与 dex 一致未动。

### 18.5 仍缺什么

- ~~BackupFragment 整页（mobile，首页 position 4，含 backupRestore 入口行）；SettingFragment 整页 dex 版行集对齐（about/pull/transmit/backupRestore 行、size/incognito 移出）~~已完成（2026-12-14，§19）；leanback 首页 history 菜单项；quickjs 5 个 JS 打包选择；chaquo Python 3.10 vs APK 3.8；~~首页工具栏整行差异与其余 8 个视图 + x0() 前三行 UI 模式~~已对齐（2026-12-14，§20）；详情页三处外观差异；DownloadAdapter TODO 2；BaseActivity Q() 窗口背景；空标记接口；Backup 是否含 Download 未定。
- 首次 CI 编译验证；CN=Shmx keystore 与 release 签名；建 GitHub 仓库前先问用户用哪个账号。

## 19. BackupFragment 整页恢复 + SettingFragment 行集对齐（2026-12-14）

用户指示“继续”：恢复 mobile BackupFragment 整页（首页 position 4），并把 SettingFragment 行集与 dex 版对齐。只做这两件；未构建（无 Android SDK），静态核对。§18.5 两项缺口至此划掉。

### 19.1 BackupFragment dex 证据

- **整页**：`S3/C0276c.java`（377 行，extends `P3.d` 即 BaseFragment）；`q0()` inflate `fragment_backup`，`r0()` 是 initEvent，`t0()` 是 initView。3 个点击监听同一匿名类 `S3/a` 内联复制 3 份；绑定类 `A2.a` 构造顺序 root/backup/mode/modeText/restore 对回布局 id，捕获值对 case 号：mode=0、restore=1、backup=default。布局 main/res 原文 21 行（title/mode/modeText/restore/backup），直接用，无 mobile 覆盖版。上游锚点无此文件（OKTV 新增页，与 leanback SettingBackupActivity 同构）。
- **行对照**：mode 行循环 `backup_mode`（int，默认 1，`select_backup`=[Auto, Manual]）并更新 modeText；restore 行先 `U3.f.w(fragment, consumer)`（WRITE_EXTERNAL_STORAGE，即 `PermissionUtil.requestFile(Fragment, Consumer)`），授权后弹 `R3.G`（dialog_restore + RestoreAdapter，即 mobile RestoreDialog），回调 `O3.o` case 5：成功 `restore_success` + 进度框 `q.I(activity)`（Notify.progress）+ `App.post(..., 3000)` 重启，失败 `restore_fail`；backup 行同样先请求权限，授权后 `U3.u.a(new U3.g(new N3.d(4), 3))` 执行备份，回调 `N3.d(4)` 成功 `backup_success`、失败 `backup_fail`。
- **备份任务**：`U3/g.java` case 3 是 OKTV 改过的 AppDatabase.backup：文件名 `tv-yyyyMMddHHmm.bk`（上游 `tv-yyyy-MM-dd.bk`），gzip 后成功回调 `Z(路径 + ".gz")`（`x3/a` case 0），清理按文件名升序删到只剩 5 份（上游按 lastModified 保留 7 份）。项目 `AppDatabase.backup` 已对齐 dex（文件名、保留 5 份、success() 与 success(String 路径) 双回调，旧调用方只覆写 success() 不受影响）。
- **备份范围**：bean/Backup 覆盖 site/live/keep/config/history + prefers；本页 dex 无 Download 相关行/逻辑，未扩展覆盖范围，Backup 是否含 Download 仍未定。

### 19.2 SettingFragment 行集对齐（dex `S3/u.java` 3812 行）

- **dex 行集**：绑定类 `p160w3/m` 构造顺序给出全部 id：about/aboutText、backupRestore、cache/cacheText、custom、doh/dohText、live/liveHistory/liveHome/liveUrl、player、pull、transmit、versionText（version 行只校验非空、不存字段、不可点）、vod/vodHistory/vodHome/vodUrl、wall/wallDefault/wallRefresh/wallUrl。无 incognito/size/backup/restore。17 个点击绑定捕获值对 case 号：vod=0、doh=1、live=2、custom=3、about=4、wall=5、cache=6、transmit=7、pull=8、backupRestore=9、vodHome=10、player=11、liveHome=12、vodHistory=13、liveHistory=14、wallDefault=15、wallRefresh=16；5 个长按绑定 `S3/r`：cache=0、vod=1、live=2、wall=3、wallRefresh=4（编辑/历史与上游一致，cache 长按项目此前缺，已补）。
- **四处差异处理**：① incognito/size 两行删除（Java 初始化/绑定/方法 + 布局行；Setting 读写侧不动，自定义页两行不受影响，重复消除）；② backup/restore 两行合并为 backupRestore 入口行（custom 之后，文案 setting_backup_restore，点击 change(4)；原 onBackup/onRestore/initConfig 方法删除——dex 备份/恢复动作只在 BackupFragment 页）；③ about 行新增（version 之后，文案 setting_about；aboutText dex 硬编码 `mobile-arm64_v8a`，项目用 `BuildConfig.FLAVOR_mode + "-" + FLAVOR_abi` 同值生成，32 位包自动 `mobile-armeabi_v7a`；点击暂显“公众号-OK猫开发”，3000ms 后恢复，`R3.O` case 5；versionText dex 硬编码 `5.1.6`，项目 BuildConfig.VERSION_NAME 同值；version 行点击删除，dex 不可点，上游 Updater 入口随之移除）；④ 顶部 transmit/pull 图标新增（标题行右侧，ic_action_upload/ic_action_download，padding 7dp，边距照 dex 布局；项目 MaterialToolbar 标题栏改为 dex 式标题行）。
- **cache 点击/长按**：dex 点击回调 `S3/t` case 2（清缓存目录后清点播配置 json 保存、刷新 cacheText），长按 case 3（刷新 cacheText、清 json 保存、非空重新加载配置）；项目 onCache 已补 json 清理，长按 onCacheLong 新增。
- **transmit 流程**（case 7）：请求写存储权限，授权后弹动作框（`A/h` 合并类 h(Fragment) 构造，dialog_transmit_action，dim 0；新建 TransmitActionDialog）。4 按钮捕获值对 case 号（绑定顺序 root/apk/pushRestore/vodConfig/wallConfig）：apk=0 设模式位 0 + 文件选择；vodConfig=1 直接 SyncDialog type=`vod_config` 表单 url=当前点播配置 url（非空才加）；wallConfig=2 模式位 1 + 文件选择；pushRestore=default 后台备份，成功带路径后 SyncDialog type=`push_restore` multipart 推送备份文件。文件选择结果回 SettingFragment launcher（`A0/C0036u` default）：模式 0→type=`apk`、1→type=`wall_config`，均 multipart（name + files-0）；其余为配置选文件（原有路径）。模式位 dex 是静态 `N6.h.f4766o`，项目改实例字段 + Consumer 回调。
- **pull 流程**（case 8）：确认框（transmit_pull_restore / transmit_pull_restore_desc，正按钮 dialog_positive），确认后 SyncDialog type=`pull_restore`，表单 ip=`http://<本机ip>:<port>`（即 Server.getAddress()）。
- **SyncDialog transmit 分支**（dex `R3/X`）：新增 `transmit(type, RequestBody)` API；点设备进度框 + POST `<ip>/action?do=transmit&type=<type>`（type=`push_url` 时 do=push），长按同点按；回调 `O3.o` case 4 成功关框+关进度框、失败 toast 错误+关进度框；mode 图标不显示（dex w0 不置 VISIBLE）。上游 history/keep 同步路径不变。

### 19.3 改动文件

- **新建** `ui/fragment/BackupFragment.java`（144 行）、`ui/dialog/TransmitActionDialog.java`（133 行）。
- `HomeActivity.java`（281→282 行）：getItem 加 position 4，返回键 isVisible(4)||isVisible(3)→change(1)，旧注释清除。
- `SettingFragment.java`（424→443 行）：行集对齐（见 19.2），绑定顺序照 dex r0()。
- `app/src/mobile/res/layout/fragment_setting.xml`（407→399 行）：行序与 id 集与 dex 布局一致（25 个 id），保持 mobile 版格式风格逐行改，未覆盖 main/res 解码版。
- `ui/dialog/SyncDialog.java`（211→256 行）：transmit 分支（见 19.2）。
- `db/AppDatabase.java`（152 行）：backup() 对齐 dex（见 19.1）。
- `SettingCustomFragment.java` 头注 position 4 旧说法更新。leanback 未动（grep BackupFragment/TransmitActionDialog 0 命中）。

### 19.4 静态核对（未编译）

- 6 个 Java 文件括号/圆括号平衡（词法扫描跳过注释/字符串/字符字面量）：BackupFragment 18/18、43/43；SettingFragment 63/63、313/313；HomeActivity 45/45、203/203；TransmitActionDialog 12/12、65/65（头注曾含 `*/*` 会提前结束块注释，已改措辞）；SyncDialog 38/38、175/175；AppDatabase 15/15、86/86。
- 引用符号逐项存在：PermissionUtil.requestFile(Fragment, Consumer)、RestoreDialog.create().show(activity, Callback)、AppDatabase.backup(Callback)、Notify.progress/show/dismiss、ResUtil.getStringArray、Prefers.getInt/put、Server.get().getAddress()、VodConfig.getUrl()/get().getConfig()、Config.json/save/isEmpty、FileChooser.from(launcher).show()、BuildConfig.FLAVOR_mode/FLAVOR_abi（leanback Updater 已用同式）；字符串 setting_backup_restore/setting_about/setting_backup_mode/transmit_* 五条/backup_success/backup_fail/restore_success/restore_fail/dialog_positive 与数组 select_backup 均在 main/res；drawable ic_action_upload/ic_action_download 在 main/res；binding 字段与三布局 id 一一对应（version 行 id 在布局、无 binding 使用，与 dex 一致）。
- 三布局 XML 合法、id 无重复（fragment_setting 25 个、fragment_backup 5 个、dialog_transmit_action 5 个）；SettingFragment 与布局 grep 无 incognito/sizeText/onBackup/onRestore/setOtherText 残留（仅头注记录）；HomeActivity 无“尚未恢复/暂缺”残留。

### 19.5 仍缺什么

- leanback 首页 history 菜单项；quickjs 5 个 JS 打包选择；chaquo Python 3.10 vs APK 3.8；~~首页工具栏整行差异与其余 8 个视图 + x0() 前三行 UI 模式~~已对齐（2026-12-14，§20）；详情页三处外观差异；DownloadAdapter TODO 2；BaseActivity Q() 窗口背景；空标记接口；Backup 是否含 Download 未定；main/res 重建（删 ~1694 个 apktool 库资源）；pyramid/youtube dex 实证。
- 首次 CI 编译验证；CN=Shmx keystore 与 release 签名；建 GitHub 仓库前先问用户用哪个账号。

## 20. 首页工具栏整行对齐 dex（2026-12-14）

用户指示“继续”：mobile VodFragment 工具栏整行对齐 dex，补其余 8 个视图并还原 `x0()` 前三行。只做这一件；未构建（无 Android SDK），静态核对。§16.4/§17.4/§18.5/§19.5 的工具栏缺口至此划掉。

### 20.1 dex 证据（`S3/G.java` 2165 行）

- **结构**：dex `fragment_vod` 无 MaterialToolbar/菜单。AppBarLayout（无 id）内两行：自定义图标行（padding 16/16/16/4，scrollFlags scroll|enterAlways）+ type 行（RecyclerView weight 1 + expand）。绑定类 `p160w3/p` 构造顺序 root/download/expand/filter/history/hot/keep/link/logo/pager/progress/retry/search/searchIcon/searchInput/title/top/type 对回布局 id；`q0()` 无 appBar/toolbar 字段，dex 也无 AppBar offset 监听（type paddingTop 固定 12dp，上游靠 offset 监听动态调）。
- **点击绑定**（`r0()`，同一匿名类 `S3.C` 内联 13 份，捕获值对 case 号）：top=6（回顶 + 显 filter/link，与上游 onTop 同）、link=11（`w0()` LinkDialog 等价）、logo=12（default 分支，见下）+ 长按（`S3.B` case 0，见下）、hot=0（`SearchActivity.S(activity, "")` 空关键词）、title=1（SiteDialog change，`A/h.k` + SiteAdapter.h=true）、keep=2（KeepActivity）、retry=3（`v0()` 重载首页）、filter=4（FilterDialog）+ 长按（`S3.B` default → `w0()`）、search=5（`SearchActivity.S(activity, hot 文本)`）、searchIcon=7（空关键词搜索）、history=8（HistoryActivity）、download=9（§16 已还原）、expand=10（TypeDialog，见下）。searchInput 容器本身无监听，只有内部 hot 文本与 search 图标可点——是假输入框。
- **`x0()` 全文**（`:2133-2138`）：`searchInput` 可见性 = `!H6.l.n0()`、`title`/`searchIcon` = `H6.l.n0()`、`download` = `builtin_download`。`H6.l.n0()` = `Prefers.getBoolean("home_display_name", true)`（即 SettingCustomFragment homeDisplayName 行，切换发 ConfigEvent VOD 刷新本行）。调用点 initView `t0()`（type/pager 装配后）与 onConfigEvent VOD（连带 `z0()` 刷 logo），与 §16 记录一致。
- **logo 点击**（case 12 default）：`home_display_name` 开（title 模式）→ `R3/C0269v`（dialog_history，type=0，**未设 readOnly**）；关（searchInput 模式，title 隐藏）→ SiteDialog change。上游 logo 恒 HistoryDialog.readOnly，dex 不同，已按 dex 改。
- **logo 长按**（`S3.B` case 0）：后台线程递归删缓存目录（`U3.u.a(new U3.g(new E(this,1),0))`），回主线程清点播配置 json 保存，非空则 VodConfig.load，成功 toast `config_refreshed`（回调 `O3.g` case 2：start 显示进度/隐 type+pager/刷 title+logo，success 显内容 + toast，error 关进度 + toast）。项目等价物 `FileUtil.clearCache(Callback)`。
- **hot 热词**（`t0()` 尾 + `R3/O.java` case 6）：初始 `Hot.get(Prefers "hot")`（bean/Hot 即上游 Word，`data[].title`，非空回写缓存）；请求 `https://api.web.360kan.com/v1/rank?cat=1`（Referer `https://www.360kan.com/rank/general`，与项目 SearchFragment 同源同式）更新列表；Runnable 每 10 秒重投，列表 >=10 时 hot 文本随机换一个（`SecureRandom.nextInt(11)`，dex 只查 >=10，恰好 10 个时有概率越界，项目钳制到列表大小并注释）；onDestroyView 移除回调（dex `S()`）。
- **expand**：结果观察者 `S3/A.java` 置可见性 `types.size() > 8`；点击开 `R3/Y`（dialog_type，BottomSheet）：网格列数按分类名平均长度 ceil 算（>=12→1、>=8→2、>=4→3、>=2→4、其余 5），条目 TypeAdapter viewType 3（adapter_type_grid，type 行是 viewType 0 adapter_type_hori），addAll 后 setActivated(当前下标) 并 scrollToPosition；条目点击（`T1/j` case 1/2）pager 切页 + type 高亮 + 关框。项目无 TypeDialog，新建之；TypeAdapter 加 grid 模式。
- **retry**：观察者置可见性 `adapter 为空`；`B0()`（showProgress）同时隐藏 retry；点击 `v0()`：showProgress + FAB 显隐(0) + expand GONE + adapter clear + homeContent + pager 重置 adapter（不刷 title，与项目 homeContent 差这一行，单独写 onRetry）。homeContent 等价路径同样隐藏 expand。
- **initView 顺序**（`t0()`）：注册 EventBus、title selected、type/pager 装配、`x0()`、ViewModel 观察、showProgress、setTitle、setLogo、hot 初始化。项目顺序一致，末尾加 initHot。

### 20.2 改动文件

- `app/src/mobile/res/layout/fragment_vod.xml`（128→214 行）：删 appBar id/MaterialToolbar/菜单，照 dex 结构逐行改（保持 mobile 格式）：图标行 logo 32dp、title（gone，weight 1，15sp）、searchInput（visible，weight 1，selector_item_round，内 hot + search）、searchIcon/keep/download/history 24dp；type 行 paddingTop 12dp + expand（gone，ic_action_menu）；pager 后加 retry（gone，56dp，ic_action_retry，居中）；progress/filter/link/top 不动。drawable 全部已在 main/res（ic_action_search/keep/history/menu/retry、selector_item_round），无缺失、无编造。
- `VodFragment.java`（386→537 行）：删 onMenuItemClick 与 AppBar offset 监听；8 视图逐个接线（行为见 20.1）；`setDownloadVisible()` 改名 `setToolbar()` 并完整还原 `x0()` 四行，调用点 initView + onConfigEvent VOD 不变；download 图标行为/可见性保持 §16 结果；setAdapter 加 expand/retry 可见性；showProgress 隐藏 retry；homeContent 隐藏 expand；onItemClick 关 TypeDialog；onDestroyView 移除 hot 回调。
- **新建** `ui/dialog/TypeDialog.java`（85 行，dialog_type main/res 原文布局）；`ui/adapter/TypeAdapter.java`（117 行）加 grid 构造（adapter_type_grid，main/res 已有）。
- **菜单资源去留**：mobile `res/menu/menu_vod.xml` 删除工具栏菜单后无引用（全树仅 main/res public.xml 声明残留）。按不乱删惯例保留文件、记录在此；main/res 解码版 menu_vod 本就是 apktool 资源集的一部分，不动。首次 CI 编译时 aapt 若对孤儿菜单报错再处理（菜单引用 R.id.search/keep/history 仍在布局中，预计无碍）。

### 20.3 静态核对（未编译）

- 3 个 Java 文件括号/圆括号平衡（状态机词法扫描）：VodFragment 深度归零、圆括号 362/362；TypeDialog 7/7、39/39；TypeAdapter 15/15、59/59。
- 布局 XML 合法、17 个 id 无重复（download/expand/filter/history/hot/keep/link/logo/pager/progress/retry/search/searchIcon/searchInput/title/top/type），与 dex id 集一致；VodFragment 全部 mBinding 字段与布局 id 一一对应。
- 引用符号逐项存在：SearchActivity.start(Activity,String)、KeepActivity.start、HistoryActivity.start、HistoryDialog.create(Fragment).type(0).show()、SiteDialog.create(Fragment).change().show()、FileUtil.clearCache(impl.Callback)、Config.json/save/isEmpty、VodConfig.load(Config,Callback)、Notify.show(int)、R.string.config_refreshed、OkHttp.newCall(String,Map)、Prefers.getBoolean(String,boolean)、App.post(Runnable,long)/removeCallbacks、Setting.getHot/putHot、Word.objectFrom/getData/Data.getTitle、DialogTypeBinding（main dialog_type，recycler）、AdapterTypeGridBinding（main adapter_type_grid，text）。
- grep 无 toolbar/onMenuItemClick/setDownloadVisible/appBar 代码残留（仅注释提及）；无“视图不存在/未还原”旧注释；leanback 无 fragment_vod/TypeDialog 引用，未动。
- 已知未顺带对齐（记录）：dex onRefreshEvent/onStateEvent/setSite 事件流与项目不同（dex setSite 发 RefreshEvent、setConfig 成功不发 RefreshEvent.config/video）；dex LinkDialog `w0()` 无 launcher 参数（项目带文件选择 launcher）。均在工具栏范围外，未改。

### 20.4 仍缺什么

- leanback 首页 history 菜单项；quickjs 5 个 JS 打包选择；chaquo Python 3.10 vs APK 3.8；详情页三处外观差异；DownloadAdapter TODO 2；BaseActivity Q() 窗口背景；空标记接口；Backup 是否含 Download 未定；main/res 重建（删 ~1694 个 apktool 库资源）；pyramid/youtube dex 实证；孤儿 menu_vod.xml 去留待首次编译确认。
- 首次 CI 编译验证；CN=Shmx keystore 与 release 签名；建 GitHub 仓库前先问用户用哪个账号。

## 21. leanback 首页菜单与 history 项（2026-12-14）

承 §14.5（启动方已查实）与 §20.4 遗留。复核 dex 后纠正 §14.7「两处各加 1 行」的旧估计：菜单生成方式本身与上游不同，只加 history 一行会留下硬编码列表与 dex 不符。

### 21.1 dex 证据

- **菜单生成**（`P3/e.java` a0()，P3/e 是 HomeActivity 的 presenter 侧合并类）：遍历 `Button.getButtons()`（home_button 偏好，默认按 home_ui 取 simple `0,1,2,3,4,6,7` 或 tvbox `1,2,3,4,6,7`），逐个 `Func.create(resId)`；live 项在直播 url 为空时跳过；项数 >1 时首项 nextFocusLeft 指向末项 id、末项 nextFocusRight 指向首项 id（焦点环绕）。Button id 对照：0 vod、1 live、2 search、3 keep、4 push、5 cast、6 home_history_short、7 setting——默认集含 history、不含 cast。
- **点击分发**（`P3/e.java` e0(Func)）：按 resId switch，`home_history_short` → 直接 `startActivity(HistoryActivity)`，无静态 start()，与 §14.5 一致。
- **Func**（dex bean/Func.java）：除 resId/drawable 外还有 `id = View.generateViewId()`、nextFocusLeft、nextFocusRight；setDrawable 含 `home_history_short → R.drawable.ic_home_history`。
- **Presenter**（`R3/x.java`）：bind 时把 Func id 写到根 LinearLayout、nextFocusLeft/Right 非 0 时写 setNextFocusLeftId/RightId；onCreate 按 home_ui 分流布局——home_ui==1 用 `adapter_func_horizontal`，否则 `adapter_func`，两布局 id 都是 icon/text。

### 21.2 改动文件

- leanback `HomeActivity.java`（535→543 行）：setFunc 改 Button 驱动 + 焦点环绕；onItemClick 加 history 分支（直接 startActivity）。
- leanback `bean/Func.java`（89→117 行）：history drawable case + id/nextFocus 字段。
- leanback `ui/presenter/FuncPresenter.java`（60→65 行）：bind 写 id/nextFocus 到根视图。home_ui 布局分流未做：项目只有 adapter_func.xml，adapter_func_horizontal 未恢复，记为遗留。
- 图标 `ic_home_history.png` hdpi/xhdpi/xxhdpi 从 leanback-arm64 解码树复制，md5 逐档一致（三棵 leanback 解码树相同）；mdpi 档项目无目录未建。

### 21.3 静态核对（未编译）

- 3 个 Java 文件括号/圆括号平衡（HomeActivity 79/79、431/431；Func 16/16、30/30；FuncPresenter 8/8、38/38）。
- 引用符号存在：Button.getButtons()、R.string.home_history_short（三语）、R.drawable.ic_home_history（三档新复制）、HistoryActivity（类 + leanback manifest :163 注册）、LiveConfig.hasUrl()。
- mobile 未动；leanback 其它 Func 调用方无（grep Func.create 仅 HomeActivity）。

### 21.4 仍缺什么

- adapter_func_horizontal 布局恢复 + FuncPresenter 按 home_ui（默认 1）切换——注意默认 home_ui=1 时 dex 用的是 horizontal 版，项目现在恒用 adapter_func，属外观差异。
- 其余同 §20.4：quickjs JS、chaquo Python、详情页三处外观、DownloadAdapter TODO 2、BaseActivity Q()、空标记接口、Backup 是否含 Download、main/res 重建、pyramid/youtube 实证、孤儿 menu_vod.xml；首次 CI 编译、CN=Shmx keystore、建仓库前问 GitHub 账号。

## 22. adapter_func_horizontal 恢复（2026-12-14）

承 §21.4 第一项遗留。dex `R3/x.java` onCreate 原文复核：`com.bumptech.glide.f.z()` 即 `Prefers.getInt("home_ui", 1)`，等于 1 时 inflate `R.layout.adapter_func_horizontal`，否则 `adapter_func`；两布局 id 均为 icon/text，bind 逻辑共用（id/nextFocus 写根视图）。

- 新建 leanback `res/layout/adapter_func_horizontal.xml`（29 行）：照三棵 leanback 解码树一致的原文（md5 b978165a…）——112×58dp 横向、gravity center、selector_item、focusable，icon 26dp，text 16sp 白色、marginLeft 8dp；控件类按项目 adapter_func.xml 同款 AppCompat/Material 写法。
- `FuncPresenter.java`（65→85 行）：onCreate 按 `Prefers.getInt("home_ui", 1) == 1` 分流两个 binding，ViewHolder 统一存 root/icon/text，bind 不变。注意默认 home_ui=1，dex 默认即 horizontal 版，此前项目恒用竖版属外观差异，现已对齐。
- 静态核对（未编译）：XML 合法、id 集 icon/text 与竖版一致；括号 10/10、圆括号 46/46；Prefers.getInt(String,int) 存在，viewBinding 已开，selector_item/@color/white 均存在。mobile 未动。
- 仍缺：~~quickjs JS 打包选择~~已定案（2026-12-14，§23）；chaquo Python 版本待用户定（§23）；详情页三处外观差异；DownloadAdapter TODO 2；BaseActivity Q()；空标记接口；Backup 是否含 Download 未定；main/res 重建；pyramid/youtube 实证；孤儿 menu_vod.xml 待首次编译确认；首次 CI 编译验证；CN=Shmx keystore；建仓库前问 GitHub 账号。

## 23. quickjs JS 打包定案 + chaquo Python 版本待定（2026-12-14）

承 §22 遗留第一项。quickjs JS 按 APK 基准定案并执行；chaquo 为真取舍，未改配置，留待用户定。未构建，静态核对。

### 23.1 quickjs JS

- **证据**：`app/src/main/assets/js/lib/`（APK 骨架）与 `quickjs/src/main/assets/js/lib/` 各 7 文件；后者 md5 与上游锚点 tarball 逐个一致，确为上游原文；上游 app 无 `js/lib`，模块是唯一所有者。引用方只有 quickjs：`Spider.java:171` 读 `js/lib/http.js`、`:201` 读 `js/lib/spider.js`，`Module.java:40` 把 `lib/xxx.js` 解析到 `js/lib/xxx.js`；app/其它模块无 `js/lib` 代码引用，删 app 副本不影响非 quickjs 路径，但保留骨架副本可留 APK 原文对照。
- **处置**：quickjs 内 cheerio.min.js、crypto-js.js、gbk.js、http.js、spider.js 五个与 APK 不同的文件替换为 APK 版；cat.js（ce5c0ecf…）、similarity.js（e5f3fe2b…）本就相同不动。五文件现 md5：cheerio.min.js 44122830…、crypto-js.js c8742a97…、gbk.js 38637052…、http.js 84310c69…、spider.js 9bbcec3d…（全表见 RESTORE §9.27）。执行后两处 7 文件 md5 全一致、`diff -qr` 无差异；JS 内容未改。两处副本今后改 JS 须同步。

### 23.2 chaquo Python 版本（待用户定）

- **APK 证据**：`app/src/main/assets/chaquopy/build.json:24` 的 `"python_version": "3.8"`，加 arm64/armeabi 两套 `libpython3.8.so`，APK 内确为 Python 3.8。
- **项目现状**：根 `build.gradle:7` Chaquopy 17.0.0，`chaquo/build.gradle:19` `version "3.10"`（均上游锚点原文），app/chaquo minSdk 23（APK 23、上游 24）。
- **官方支持范围**（2026-12-14 查 chaquo.com 版本表与 changelog）：17.0 支持 Python 3.10–3.14，3.8/3.9 已移除；16.0 起 minSdk 至少 API 24。16.1 支持 Python 3.8–3.13、AGP 7.0–8.13，minSdk 仍至少 24。15.0 支持 Python 3.8–3.12、minSdk 21，AGP 只到 8.5。故 AGP 8.13.2 + Python 3.8 + minSdk 23 无任何 Chaquopy 版本可同时满足，现配置（17.0.0 + 3.10 + minSdk 23）为官方不支持组合。
- **选项**：① 17.0.0 + 3.10 + minSdk 24（同上游、可维护，弃 API 23、Python 运行时变 3.10）；② 16.1.0 + 3.8 + minSdk 24（推荐，Python 与 APK 一致、AGP 在支持范围，弃 API 23、插件与 Python 均旧）；③ 15.0.1 + 3.8 + minSdk 23（保 API 23，但须连 AGP 一并降到 8.5 以下，不推荐）。本次未改配置，等用户定。骨架内 APK 的 chaquopy 生成物（assets/chaquopy、libpython3.8 等）与插件输出的取舍，选定后首次 CI 前处理。

### 23.3 静态核对与仍缺

- 两处 js/lib md5 一致、`diff -qr` 无差异；grep `js/lib` 引用方仅 quickjs 两文件；build.gradle 未改、括号平衡。
- 仍缺：chaquo Python 版本待用户定；~~详情页三处外观差异~~已对齐（2026-12-14，§24）；DownloadAdapter TODO 2；BaseActivity Q()；空标记接口；Backup 是否含 Download 未定；main/res 重建；pyramid/youtube 实证；孤儿 menu_vod.xml 待首次编译确认；首次 CI 编译验证；CN=Shmx keystore；建仓库前问 GitHub 账号。

## 24. 详情页三处外观差异对齐 APK（2026-12-14）

承 §15.2 记的三处外观差异。纯布局，未改点击行为，未动 chaquo 配置。未构建，静态核对。RESTORE 对应 §9.28。

### 24.1 APK 证据与处置

证据源：main/res apktool 解码 `layout/activity_video.xml` 与 `layout-sw600dp/activity_video.xml`，三处两份一致。项目 mobile 两份同名布局同步对齐（`res/layout/activity_video.xml` 342→354 行、`res/layout-sw600dp/activity_video.xml` 343→355 行）。

| 处 | APK 版属性 | 项目原状 → 处置 |
|---|---|---|
| flag/episode 标题 | MaterialTextView，16sp，`textStyle="bold"`，`@color/white`，wrap_content，无 id（默认版 flag 行 marginTop 16dp、sw600 版无，episode 行两版均 marginTop 16dp，与项目一致） | 16sp 白色无 textStyle → 两标题各加 `android:textStyle="bold"`，其余不变 |
| episode 行 more | MaterialTextView 文字按钮：14sp，白色，gravity center，`@id/more`，visibility gone，wrap_content，文字 `@string/detail_more`，`app:drawableEndCompat="@drawable/ic_detail_more"`，无 background、无 padding | AppCompatImageView 图标（`ic_action_more` + `?attr/selectableItemBackgroundBorderless` 背景，gone）→ 改为 MaterialTextView，属性照 APK，保留项目既有 `tools:visibility="visible"` |
| reverse 图标 | ImageView，20×20dp，marginStart 8dp，background `?selectableItemBackgroundBorderless`，visibility gone，`src="@drawable/ic_detail_reverse"` | AppCompatImageView，尺寸/边距/背景/可见性本就一致，仅 src 为 `ic_action_reverse` → 换为 `ic_detail_reverse`（类名保留上游 AppCompat 写法） |

- 资源：`ic_detail_more.xml`（20dp chevron 向量图）、`ic_detail_reverse.xml`（24dp 向量图）与 `detail_more` 字符串（values "More"、zh-rCN/zh-rTW "更多"）均已在 main/res 解码资源中存在，与 §15.2 下载按钮引用同一批资源的先例一致，未复制到 mobile、未自创。mobile 的 `ic_action_more.xml` / `ic_action_reverse.xml` 现无布局引用（grep 全项目仅剩本次注释与历史文档），保留未删，待 main/res 重建清理。
- Java：`more` 的 ViewBinding 类型由 AppCompatImageView 变 MaterialTextView（两份布局一致，不冲突）；mobile `VideoActivity.java` 仅 `mBinding.more.setOnClickListener(view -> onMore())`（:353）与 `setVisibility(...)`（:702）两处 View 通用调用，兼容，Java 未改，`onMore()` 行为不变。
- dialog：APK 版 `dialog_episode_grid.xml` 的 episode 标题（TextView，16sp，`?android:textColorPrimary`，gravity left，weight 1）无 textStyle，与项目 mobile 版一致，未改——即对话框标题在 APK 里本就不 bold。
- leanback：`leanback/res/layout/activity_video.xml` 无 more/reverse id 与相关引用，未动。
- 另见并已一并对齐：APK 两份布局 `name`（20sp）、`quality_text`（16sp）、`detail_content` 标题（16sp）亦 bold，项目 mobile 两份已同步加 textStyle="bold"（每份共 5 处 bold）。

### 24.2 静态核对与仍缺

- 两份改后布局 XML well-formed、无重复 id（各 26 个）；`detail_more` / `ic_detail_more` / `ic_detail_reverse` / `@color/white` 引用均存在；dialog 布局复核 well-formed、id 4 个无重复。
- 仍缺：~~chaquo Python 版本待用户定（§23 三选项）~~已定并执行（2026-12-15 选③，§25）；DownloadAdapter TODO 2；BaseActivity Q()；空标记接口；Backup 是否含 Download 未定；main/res 重建；pyramid/youtube 实证；孤儿 menu_vod.xml 待首次编译确认；首次 CI 编译验证；CN=Shmx keystore；建仓库前问 GitHub 账号。

## 25. chaquo 路线定案并执行：选③ 15.0.1 + Python 3.8 + 保 minSdk 23（2026-12-15）

承 §23.2 三选项。用户 2026-12-15 选③，接受降 AGP。RESTORE 对应 §9.29（逐项变更表以该节为准）。未构建、未装 SDK、未 push、未建 keystore，静态核对。

### 25.1 兼容链证据

- Chaquopy 官方版本表：15.0 支持 Python 3.8–3.12、AGP 7.0–8.5、minSdk ≥21；changelog：15.0.1（2023-12-24）为 15.0 线最新补丁，AGP 8.1–8.5，Python 3.8 运行时 3.8.18。故插件 **15.0.1**、AGP 上限 8.5（来源：https://chaquo.com/chaquopy/doc/15.0/versions.html 、https://chaquo.com/chaquopy/doc/current/changelog.html ，2026-12-15 查）。
- AGP 官方 8.5 发布说明：最高 API **34**，Gradle 最低/默认 **8.7**，Build Tools **34.0.0**，JDK **17**，8.5.2 为该线最新补丁（https://developer.android.com/build/releases/agp-8-5-0-release-notes ）。故 AGP **8.5.2**、compileSdk 全项目降 **34**（35 仍超限）、CI Gradle **8.7**、JDK 17 不变。
- 代码面：grep 无 API 35/36 常量、`SDK_INT` 35/36 比较、`@RequiresApi/@TargetApi(35/36)`；manifest 属性均 ≤34 时代。仅 `values-v35/colors.xml` 一处 v35 资源，保留待 CI。影响面在依赖 AAR metadata，不在自有代码。
- 构建机 Python：Chaquopy pip/字节码需构建机 Python 且 src/pip 字节码同 minor 版（3.8）；`ubuntu-latest`（26.04）setup-python 无 3.8 构建，`ubuntu-24.04` 有。CI build job 因此固定 ubuntu-24.04 + setup-python 3.8。

### 25.2 配置变更（摘要，逐项表见 RESTORE §9.29）

- 根 `build.gradle`：AGP 8.13.2 → **8.5.2**（application/library），Chaquopy 17.0.0 → **15.0.1**，注释写明用户 2026-12-15 选③保 minSdk 23 + Python 3.8 对齐 APK。
- `gradle/libs.versions.toml`：agp → 8.5.2、compileSdk 36 → 34、buildTools 36.0.0 → 34.0.0；minSdk 23、targetSdk 28 不动。
- `app/build.gradle`：compileSdk 36 → **34**；**minSdk 23、targetSdk 28 未动**；jniLibs 注释计数随生成物删除改 18/29。
- 9 个库模块（catvod/chaquo/quickjs/forcetech/jianpian/thunder/tvbus/zlive/hook）：compileSdk 36.1 DSL（minorApiLevel，AGP 8.5 无此 DSL）→ **compileSdk 34**，targetSdk 36 → **34**，minSdk 23 未动；含未接线 zlive。
- `chaquo/build.gradle`：python version "3.10" → **"3.8"**；requirements 未锁版本未动。
- CI `.github/workflows/build.yml`：Gradle 8.13 → **8.7**，SDK 包 android-36/build-tools 36.0.0 → **android-34/34.0.0**，build job 固定 **ubuntu-24.04** 并加 setup-python **3.8**；JDK 17、5 variant 矩阵、release job 未动。无关配置（依赖版本、flavor、gradle.properties、beforeVariants）未动。

### 25.3 生成物处置

插件在 `:chaquo` 库模块（arm64/armeabi 两 flavor）构建时生成 Python assets 与 JNI 库再 merge；预置同路径文件会重复/混包，且骨架 assets 只有 arm64 一套会污染 armeabi 包。故删：`app/src/main/assets/chaquopy/` 整树 20 文件（app.imy、bootstrap.imy、bootstrap-native 12 个 .so、build.json、cacert.pem、requirements/stdlib 各 2 个 .imy）+ 两 ABI jniLibs 的 Chaquopy/Python 运行时 10 个 .so（每 ABI libchaquopy_java/libcrypto_chaquopy/libpython3.8/libsqlite3_chaquopy/libssl_chaquopy）。删后 jniLibs arm64 18、armeabi 29，非 chaquopy .so 未动；`Platform.java:185` 按名加载的库改由插件生成。§23.2 引用的 build.json 证据文件已随之删除，结论保留于记录。

### 25.4 硬阻塞 / 高风险与静态核对

- **Material 1.13.0 高度可能硬阻塞**：以 compileSdk 35 / AGP 8.7.3 构建，AAR metadata 确切值未读到原文、不断言，但若声明 minCompileSdk 35/minAgp 8.7.3，compileSdk 34 + AGP 8.5.2 下 check AAR metadata 必失败；其它锚点期 AndroidX 与传递依赖（androidx.core 1.15.0 已知要求 compileSdk 35/AGP 8.6.0）同类风险。未降依赖版本、未改路线。
- **Media3 声明缺失（既有）**：26 文件 import androidx.media3、版本 pin 1.9.1，但无依赖声明、`app/libs/` 无 AAR；且 1.9 线为 compileSdk 35 线。未动，待定。
- gson/okhttp/NewPipeExtractor/glide/Room（annotationProcessor 路径）/JeffMony 未查到更高 compileSdk/AGP 要求证据，metadata 未逐一核实，待 CI，不作兼容断言。values-v35、requirements 在 Python 3.8 下解析同待 CI。
- 静态核对：11 个 build.gradle 括号差均为 0；workflow YAML 解析通过；构建文件/workflow 中旧版本号仅剩「was/原为」历史注释；minSdk 全项目 23、app targetSdk 28、compileSdk 全项目 34；生成物无残留，jniLibs 计数 18/29。
- 仍缺：~~chaquo 待定~~已执行（本节）；首次 CI 编译验证（AAR metadata、Media3 声明、values-v35、Chaquopy pip/生成物、Room 36.json、menu_vod.xml、@color/text、abiFilters）；DownloadAdapter TODO 2；BaseActivity Q()；空标记接口；Backup 是否含 Download 未定；main/res 重建；pyramid/youtube 实证；CN=Shmx keystore；建仓库前问 GitHub 账号。

## 26. 依赖选 A 执行与 nextlib 证据（2026-12-16）

用户 2026-12-16 选 A，审计报告 `~/workspace/proactivity/oktv-deps-audit-2026-12-15.md` 为证据基础。§25 的两条风险记录据审计实测更正：Material 1.13.0 metadata 为 minCompileSdk=1、解析出的 androidx.core 为 1.13.1（要求 34），均不卡；真卡 checkAarMetadata 的只有 core-splashscreen 1.2.0、leanback 1.2.0（+leanback-grid 1.0.0）、recyclerview 1.4.0、swiperefreshlayout 1.2.0。

- **降级执行**（libs.versions.toml）：core-splashscreen→1.0.1、recyclerview→1.3.2、swiperefreshlayout→1.1.0、leanback→1.2.0-alpha04（选 alpha04 而非稳定 1.0.0 的理由见 RESTORE §9.30：同线预发布、类数 739 与 1.2.0 相同、传递 grid alpha03/recyclerview 1.3.2 自洽；1.0.0 为 2018 年构件、行为差距最大）。代码 API 用法 grep 核对与审计粗查一致，无需改代码；方法级全量比对未做。
- **Media3 补声明 1.4.1**：pin 1.9.1→1.4.1，app/build.gradle 新增 exoplayer/ui/datasource-okhttp + hls/dash/rtsp/smoothstreaming 共 7 条。dex 证据：`androidx/media3/exoplayer/{hls,dash,rtsp,smoothstreaming}/` 下各有 MediaSource$Factory 类，证明 APK 含四个协议模块（DefaultMediaSourceFactory 反射加载）。import 模块 common/database/datasource/extractor 由 exoplayer 传递。
- **nextlib dex/上游证据**：dex 含 `io/github/anilbeesetti/nextlib/media3ext/ffdecoder/` 类（FfmpegAudioDecoder/FfmpegVideoDecoder/FfmpegLibrary 保留原名，其余 R8 混淆为 a–e），jniLibs 有 libmedia3ext.so；上游锚点无坐标声明，app/libs 被 gitignore（`*.aar`），vendored AAR 不在 git 里。公开 nextlib 最早配 Media3 1.7.1 且无 setAudioPrefer/setVideoPrefer，与 ExoUtil 调用不兼容。处置三选项（DefaultRenderersFactory / dex 提取 AAR / 源码重建 ffdecoder）待用户定，见 RESTORE §9.30。未改代码、未编造 AAR。
- 静态核对：括号平衡、旧版本号声明无残留、media3 声明覆盖 import 模块、minSdk/compileSdk 未动。未编译。
- 仍缺：nextlib 处置待定；首次 CI 编译验证；其余同 RESTORE §9.30 仍缺清单。

## 27. nextlib + Media3 魔改 API 垫片执行（2026-12-16）

用户 2026-12-16 选①+垫片。证据：依赖审计 `~/workspace/proactivity/oktv-deps-audit-2026-12-15.md` + 魔改 API 实测 `~/workspace/proactivity/oktv-media3-modified-api-2026-12-16.md`（公开 1.4.1 common/ui AAR 方法表：MediaItem.Builder 无 setAdblock/setDecode，SubtitleView 无 addPosition/subPosition/getPosition/addTextSize/subTextSize/getTextSize/setBottomPosition；11 处调用点）。§26 的 nextlib 三选项据此修订为合并处置，本节为执行记录，细节见 RESTORE §9.31。

- **dex 字幕字段证据**：`androidx/media3/ui/SubtitleView.java`（dex 保留原名）构造默认值 fractionalTextSize=0.0533、bottomPaddingFraction=0.08、bottomPosition=0.0；三者分开传给绘制端（T1/C0284d 的 a(cues, style, textSize, bottomPadding, bottomPosition)），即 position 是独立于 0.08 padding 的偏移字段。对话框 dex 等价类 R3/I.java：position 字段 ±0.005、textSize 字段 ±0.002、无钳制、随后持久化 subtitle_position/subtitle_text_size。垫片据此把位置折进 setBottomPaddingFraction(0.08f + position)、字号走 setFractionalTextSize(绝对值，首次基准 0.0533)，Setting 作状态源；reset 恢复 0.08 + setUserDefaultTextSize。已知差异：初始字号的系统 caption font scale 垫片不复现。
- **改动**：ExoUtil.java 125→152 行（nextlib import 删除、DefaultRenderersFactory 替代、原行注释 TODO；setAdblock/setDecode 两行注释 TODO；setSubtitleView 位置垫片；新增两常量）；SubtitleDialog.java 113→137 行（四按钮 + reset 改公开 API）；app/build.gradle nextlib 注释更新。工具链/依赖版本未动。
- **暂时失效**：FFmpeg 软解、audio/video prefer、广告拦截、解码偏好；补回路径为③扩大版（fork Media3 1.4.1 + 重建 ffdecoder），TODO 注释为接点。
- 静态核对：全仓 grep 魔改方法名活跃调用零残留（仅注释）；括号平衡；import 增删正确。未编译。
- 仍缺：首次 CI 编译验证（values-v35、Chaquopy pip cp38、Room 36.json、menu_vod.xml、@color/text、abiFilters、smoothstreaming metadata、降级依赖与 media3 方法级 API）；其余同 RESTORE §9.31 仍缺清单。
