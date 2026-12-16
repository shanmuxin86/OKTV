# OKTV 5.1.6 源码恢复 · 第二阶段 — app/src/main/java

恢复日期：2026-12-08。基准：5.1.6 标准版 APK（com.fongmi.android.tv，5.1.6/516，
SHA256 `76fdb7edfc46cab43a3d6ead66822f97be2e6b06cf15e5bf200395360d372d17`）。
上游锚点：FongMi/TV 提交 `0848ae16a1f99bc1360d285c23df3bfdf63567fe`（2026-01-28，5.1.6/516）。
上游源码：`~/workspace/rea-apk/upstream-5.1.6/`。目标：`~/workspace/oktv-5.1.6/app/src/main/java/`。

## 汇总

- 恢复文件数：**155** 个（上游 main/java 共 156 个 .java，减去第一阶段已恢复的
  `ui/activity/CrashActivity.java`，其余全部恢复，无遗漏）
- 总行数：**16480** 行（上游源码行数，不含每文件新增的 9 行来源头注释；
  含头注释的实际总行数为 17875 行）
- 逐字比对：**155/155 全部通过**（去掉 9 行头注释后与上游逐字一致，含头注释格式校验）
- 未构建 APK，未 push GitHub，未生成 keystore，未改动 main 以外的目录
- `README.md` 未动；`ui/activity/CrashActivity.java` 未动（第一阶段已恢复，73 行）

## 按子目录分组

| 子目录 | 文件数 | 行数 |
|---|---|---|
| `com/fongmi/android/tv` | 4 | 511 |
| `com/fongmi/android/tv/api` | 3 | 654 |
| `com/fongmi/android/tv/api/config` | 3 | 802 |
| `com/fongmi/android/tv/api/loader` | 4 | 365 |
| `com/fongmi/android/tv/bean` | 35 | 5866 |
| `com/fongmi/android/tv/db` | 2 | 168 |
| `com/fongmi/android/tv/db/dao` | 8 | 225 |
| `com/fongmi/android/tv/event` | 8 | 414 |
| `com/fongmi/android/tv/exception` | 1 | 12 |
| `com/fongmi/android/tv/gson` | 6 | 137 |
| `com/fongmi/android/tv/impl` | 16 | 314 |
| `com/fongmi/android/tv/model` | 3 | 543 |
| `com/fongmi/android/tv/player` | 3 | 1029 |
| `com/fongmi/android/tv/player/danmaku` | 4 | 286 |
| `com/fongmi/android/tv/player/exo` | 5 | 360 |
| `com/fongmi/android/tv/player/extractor` | 8 | 665 |
| `com/fongmi/android/tv/receiver` | 1 | 20 |
| `com/fongmi/android/tv/server` | 2 | 154 |
| `com/fongmi/android/tv/server/impl` | 1 | 13 |
| `com/fongmi/android/tv/server/process` | 6 | 593 |
| `com/fongmi/android/tv/service` | 1 | 165 |
| `com/fongmi/android/tv/ui/adapter` | 4 | 292 |
| `com/fongmi/android/tv/ui/custom` | 7 | 1054 |
| `com/fongmi/android/tv/ui/dialog` | 4 | 428 |
| `com/fongmi/android/tv/utils` | 16 | 1410 |
| **合计** | **155** | **16480** |

## 文件清单（含行数）

### `com/fongmi/android/tv`（4 个，511 行）

- `com/fongmi/android/tv/App.java` — 150 行
- `com/fongmi/android/tv/Constant.java` — 25 行
- `com/fongmi/android/tv/Setting.java` — 296 行
- `com/fongmi/android/tv/Startup.java` — 40 行

### `com/fongmi/android/tv/api`（3 个，654 行）

- `com/fongmi/android/tv/api/Decoder.java` — 86 行
- `com/fongmi/android/tv/api/EpgParser.java` — 189 行
- `com/fongmi/android/tv/api/LiveParser.java` — 379 行

### `com/fongmi/android/tv/api/config`（3 个，802 行）

- `com/fongmi/android/tv/api/config/LiveConfig.java` — 320 行
- `com/fongmi/android/tv/api/config/VodConfig.java` — 328 行
- `com/fongmi/android/tv/api/config/WallConfig.java` — 154 行

### `com/fongmi/android/tv/api/loader`（4 个，365 行）

- `com/fongmi/android/tv/api/loader/BaseLoader.java` — 101 行
- `com/fongmi/android/tv/api/loader/JarLoader.java` — 162 行
- `com/fongmi/android/tv/api/loader/JsLoader.java` — 52 行
- `com/fongmi/android/tv/api/loader/PyLoader.java` — 50 行

### `com/fongmi/android/tv/bean`（35 个，5866 行）

- `com/fongmi/android/tv/bean/Backup.java` — 117 行
- `com/fongmi/android/tv/bean/Catchup.java` — 126 行
- `com/fongmi/android/tv/bean/Cate.java` — 62 行
- `com/fongmi/android/tv/bean/Channel.java` — 401 行
- `com/fongmi/android/tv/bean/Class.java` — 196 行
- `com/fongmi/android/tv/bean/ClearKey.java` — 66 行
- `com/fongmi/android/tv/bean/Collect.java` — 115 行
- `com/fongmi/android/tv/bean/Config.java` — 279 行
- `com/fongmi/android/tv/bean/Core.java` — 116 行
- `com/fongmi/android/tv/bean/Danmaku.java` — 76 行
- `com/fongmi/android/tv/bean/DanmakuData.java` — 63 行
- `com/fongmi/android/tv/bean/Depot.java` — 33 行
- `com/fongmi/android/tv/bean/Device.java` — 199 行
- `com/fongmi/android/tv/bean/Drm.java` — 78 行
- `com/fongmi/android/tv/bean/Epg.java` — 109 行
- `com/fongmi/android/tv/bean/EpgData.java` — 122 行
- `com/fongmi/android/tv/bean/Episode.java` — 176 行
- `com/fongmi/android/tv/bean/Filter.java` — 118 行
- `com/fongmi/android/tv/bean/Flag.java` — 206 行
- `com/fongmi/android/tv/bean/Group.java` — 171 行
- `com/fongmi/android/tv/bean/History.java` — 371 行
- `com/fongmi/android/tv/bean/Keep.java` — 184 行
- `com/fongmi/android/tv/bean/Live.java` — 376 行
- `com/fongmi/android/tv/bean/Parse.java` — 187 行
- `com/fongmi/android/tv/bean/Result.java` — 377 行
- `com/fongmi/android/tv/bean/Rule.java` — 73 行
- `com/fongmi/android/tv/bean/Site.java` — 384 行
- `com/fongmi/android/tv/bean/Style.java` — 108 行
- `com/fongmi/android/tv/bean/Sub.java` — 80 行
- `com/fongmi/android/tv/bean/Track.java` — 103 行
- `com/fongmi/android/tv/bean/Tv.java` — 125 行
- `com/fongmi/android/tv/bean/Url.java` — 84 行
- `com/fongmi/android/tv/bean/Value.java` — 129 行
- `com/fongmi/android/tv/bean/Vod.java` — 399 行
- `com/fongmi/android/tv/bean/Word.java` — 57 行

### `com/fongmi/android/tv/db`（2 个，168 行）

- `com/fongmi/android/tv/db/AppDatabase.java` — 116 行
- `com/fongmi/android/tv/db/Migrations.java` — 52 行

### `com/fongmi/android/tv/db/dao`（8 个，225 行）

- `com/fongmi/android/tv/db/dao/BaseDao.java` — 41 行
- `com/fongmi/android/tv/db/dao/ConfigDao.java` — 38 行
- `com/fongmi/android/tv/db/dao/DeviceDao.java` — 18 行
- `com/fongmi/android/tv/db/dao/HistoryDao.java` — 33 行
- `com/fongmi/android/tv/db/dao/KeepDao.java` — 39 行
- `com/fongmi/android/tv/db/dao/LiveDao.java` — 18 行
- `com/fongmi/android/tv/db/dao/SiteDao.java` — 15 行
- `com/fongmi/android/tv/db/dao/TrackDao.java` — 23 行

### `com/fongmi/android/tv/event`（8 个，414 行）

- `com/fongmi/android/tv/event/ActionEvent.java` — 68 行
- `com/fongmi/android/tv/event/CastEvent.java` — 36 行
- `com/fongmi/android/tv/event/ErrorEvent.java` — 69 行
- `com/fongmi/android/tv/event/PlayerEvent.java` — 47 行
- `com/fongmi/android/tv/event/RefreshEvent.java` — 90 行
- `com/fongmi/android/tv/event/ScanEvent.java` — 20 行
- `com/fongmi/android/tv/event/ServerEvent.java` — 52 行
- `com/fongmi/android/tv/event/StateEvent.java` — 32 行

### `com/fongmi/android/tv/exception`（1 个，12 行）

- `com/fongmi/android/tv/exception/ExtractException.java` — 12 行

### `com/fongmi/android/tv/gson`（6 个，137 行）

- `com/fongmi/android/tv/gson/DanmakuAdapter.java` — 27 行
- `com/fongmi/android/tv/gson/ExtAdapter.java` — 18 行
- `com/fongmi/android/tv/gson/FilterAdapter.java` — 32 行
- `com/fongmi/android/tv/gson/HeaderAdapter.java` — 18 行
- `com/fongmi/android/tv/gson/MsgAdapter.java` — 16 行
- `com/fongmi/android/tv/gson/UrlAdapter.java` — 26 行

### `com/fongmi/android/tv/impl`（16 个，314 行）

- `com/fongmi/android/tv/impl/BufferCallback.java` — 6 行
- `com/fongmi/android/tv/impl/Callback.java` — 34 行
- `com/fongmi/android/tv/impl/ConfigCallback.java` — 8 行
- `com/fongmi/android/tv/impl/CustomTarget.java` — 27 行
- `com/fongmi/android/tv/impl/Diffable.java` — 8 行
- `com/fongmi/android/tv/impl/DohCallback.java` — 8 行
- `com/fongmi/android/tv/impl/FilterCallback.java` — 8 行
- `com/fongmi/android/tv/impl/LiveCallback.java` — 8 行
- `com/fongmi/android/tv/impl/NewPipeImpl.java` — 70 行
- `com/fongmi/android/tv/impl/ParseCallback.java` — 10 行
- `com/fongmi/android/tv/impl/PassCallback.java` — 6 行
- `com/fongmi/android/tv/impl/PermissionCallback.java` — 52 行
- `com/fongmi/android/tv/impl/SessionCallback.java` — 49 行
- `com/fongmi/android/tv/impl/SiteCallback.java` — 8 行
- `com/fongmi/android/tv/impl/SpeedCallback.java` — 6 行
- `com/fongmi/android/tv/impl/UaCallback.java` — 6 行

### `com/fongmi/android/tv/model`（3 个，543 行）

- `com/fongmi/android/tv/model/LiveViewModel.java` — 180 行
- `com/fongmi/android/tv/model/SearchTask.java` — 69 行
- `com/fongmi/android/tv/model/SiteViewModel.java` — 294 行

### `com/fongmi/android/tv/player`（3 个，1029 行）

- `com/fongmi/android/tv/player/ParseJob.java` — 232 行
- `com/fongmi/android/tv/player/Players.java` — 690 行
- `com/fongmi/android/tv/player/Source.java` — 107 行

### `com/fongmi/android/tv/player/danmaku`（4 个，286 行）

- `com/fongmi/android/tv/player/danmaku/DanPlayer.java` — 146 行
- `com/fongmi/android/tv/player/danmaku/Loader.java` — 37 行
- `com/fongmi/android/tv/player/danmaku/Parser.java` — 69 行
- `com/fongmi/android/tv/player/danmaku/Sync.java` — 34 行

### `com/fongmi/android/tv/player/exo`（5 个，360 行）

- `com/fongmi/android/tv/player/exo/CacheManager.java` — 38 行
- `com/fongmi/android/tv/player/exo/ErrorMsgProvider.java` — 40 行
- `com/fongmi/android/tv/player/exo/ExoUtil.java` — 116 行
- `com/fongmi/android/tv/player/exo/MediaSourceFactory.java` — 105 行
- `com/fongmi/android/tv/player/exo/TrackUtil.java` — 61 行

### `com/fongmi/android/tv/player/extractor`（8 个，665 行）

- `com/fongmi/android/tv/player/extractor/Force.java` — 72 行
- `com/fongmi/android/tv/player/extractor/JianPian.java` — 72 行
- `com/fongmi/android/tv/player/extractor/Push.java` — 32 行
- `com/fongmi/android/tv/player/extractor/Strm.java` — 44 行
- `com/fongmi/android/tv/player/extractor/TVBus.java` — 124 行
- `com/fongmi/android/tv/player/extractor/Thunder.java` — 119 行
- `com/fongmi/android/tv/player/extractor/Video.java` — 27 行
- `com/fongmi/android/tv/player/extractor/Youtube.java` — 175 行

### `com/fongmi/android/tv/receiver`（1 个，20 行）

- `com/fongmi/android/tv/receiver/ActionReceiver.java` — 20 行

### `com/fongmi/android/tv/server`（2 个，154 行）

- `com/fongmi/android/tv/server/Nano.java` — 88 行
- `com/fongmi/android/tv/server/Server.java` — 66 行

### `com/fongmi/android/tv/server/impl`（1 个，13 行）

- `com/fongmi/android/tv/server/impl/Process.java` — 13 行

### `com/fongmi/android/tv/server/process`（6 个，593 行）

- `com/fongmi/android/tv/server/process/Action.java` — 211 行
- `com/fongmi/android/tv/server/process/Cache.java` — 36 行
- `com/fongmi/android/tv/server/process/Local.java` — 187 行
- `com/fongmi/android/tv/server/process/Media.java` — 88 行
- `com/fongmi/android/tv/server/process/Parse.java` — 33 行
- `com/fongmi/android/tv/server/process/Proxy.java` — 38 行

### `com/fongmi/android/tv/service`（1 个，165 行）

- `com/fongmi/android/tv/service/PlaybackService.java` — 165 行

### `com/fongmi/android/tv/ui/adapter`（4 个，292 行）

- `com/fongmi/android/tv/ui/adapter/BaseDiffAdapter.java` — 120 行
- `com/fongmi/android/tv/ui/adapter/BaseItemCallback.java` — 19 行
- `com/fongmi/android/tv/ui/adapter/DanmakuAdapter.java` — 76 行
- `com/fongmi/android/tv/ui/adapter/TrackAdapter.java` — 77 行

### `com/fongmi/android/tv/ui/custom`（7 个，1054 行）

- `com/fongmi/android/tv/ui/custom/CustomMovement.java` — 205 行
- `com/fongmi/android/tv/ui/custom/CustomRecyclerView.java` — 120 行
- `com/fongmi/android/tv/ui/custom/CustomSeekView.java` — 145 行
- `com/fongmi/android/tv/ui/custom/CustomWallView.java` — 173 行
- `com/fongmi/android/tv/ui/custom/CustomWebView.java` — 231 行
- `com/fongmi/android/tv/ui/custom/ProgressLayout.java` — 137 行
- `com/fongmi/android/tv/ui/custom/SpaceItemDecoration.java` — 43 行

### `com/fongmi/android/tv/ui/dialog`（4 个，428 行）

- `com/fongmi/android/tv/ui/dialog/BaseDialog.java` — 94 行
- `com/fongmi/android/tv/ui/dialog/DanmakuDialog.java` — 86 行
- `com/fongmi/android/tv/ui/dialog/SubtitleDialog.java` — 104 行
- `com/fongmi/android/tv/ui/dialog/TrackDialog.java` — 144 行

### `com/fongmi/android/tv/utils`（16 个，1410 行）

- `com/fongmi/android/tv/utils/Clock.java` — 81 行
- `com/fongmi/android/tv/utils/ColorGenerator.java` — 64 行
- `com/fongmi/android/tv/utils/Download.java` — 101 行
- `com/fongmi/android/tv/utils/FileChooser.java` — 203 行
- `com/fongmi/android/tv/utils/FileUtil.java` — 133 行
- `com/fongmi/android/tv/utils/Github.java` — 18 行
- `com/fongmi/android/tv/utils/ImgUtil.java` — 122 行
- `com/fongmi/android/tv/utils/Notify.java` — 82 行
- `com/fongmi/android/tv/utils/OkGlideModule.java` — 32 行
- `com/fongmi/android/tv/utils/PermissionUtil.java` — 26 行
- `com/fongmi/android/tv/utils/ResUtil.java` — 144 行
- `com/fongmi/android/tv/utils/Sniffer.java` — 51 行
- `com/fongmi/android/tv/utils/Traffic.java` — 40 行
- `com/fongmi/android/tv/utils/UrlUtil.java` — 61 行
- `com/fongmi/android/tv/utils/Util.java` — 208 行
- `com/fongmi/android/tv/utils/WebViewUtil.java` — 44 行

## 验证方法

脚本逐文件执行：① 目标文件存在；② 前 9 行为规定格式的来源头注释
（含锚点提交号与正确的 `Upstream file: app/src/main/java/<相对路径>`）；
③ 去掉头注释后与上游文件逐字（字节级字符串）相等；④ 每个文件存在顶层
public 类/接口/枚举且文件名一致；⑤ package 声明与所在路径一致。
结果：155 个文件全部通过，0 失败。另用 `diff` 抽查 Vod.java、Util.java、
BaseDialog.java 三个文件，去头注释后与上游完全一致。

## 发现的异常 / 说明

1. **同名类（不同包，属上游原样，无冲突）**：`Parse` 同时存在于
   `bean/Parse.java` 与 `server/process/Parse.java`；`DanmakuAdapter` 同时存在于
   `gson/DanmakuAdapter.java` 与 `ui/adapter/DanmakuAdapter.java`。两者包名不同，
   与上游一致，不做改动。
2. **嵌套类型（非异常）**：12 个文件含有缩进声明的嵌套 public 枚举/接口/监听器
   （如 `event/ErrorEvent.java` 内的 `public enum Type`、`player/Source.java` 内的
   `public interface Extractor`、`ui/adapter/DanmakuAdapter.java` 内的 `OnClickListener` /
   `ViewHolder` 等），均为类内部嵌套类型，每个文件仍只有一个顶层 public 类。
3. **首行空行（原样保留）**：`ui/dialog/DanmakuDialog.java` 上游首行为空行，
   头注释加在其前，正文逐字未动，比对通过。
4. **包名与路径**：全部 155 个文件的 package 声明与所在目录路径一致，0 不符；
   顶层 public 类名与文件名一致，0 不符。
5. **无缺失**：上游 main/java 的 156 个 .java 中，除 CrashActivity.java 外的 155 个
   已全部恢复；目标目录现共 156 个 .java（含 CrashActivity.java）。
6. **未做 APK 差异修正**：本阶段只做上游源码原样恢复 + 头注释；APK 与上游的已知差异
   （如 HomeActivity.onConfigEvent、DownloadActivity/MangaActivity 为 OKTV 分支新增等）
   仍以 `RESTORE-5.1.6.md` 为准，本阶段未静默修补。

## 未完成 / 后续

- 本阶段只恢复 `app/src/main/java` 的 .java 文件；非 Java 文件（res/assets 等）
  不在本任务范围内。
- main/java 恢复完毕后，`app/src/main/java` 共 156 个文件；mobile/leanback flavor
  目录与子模块（catvod/chaquo/quickjs、forcetech/jianpian/thunder/tvbus/zlive、
  pyramid/youtube）由其他阶段处理。
- 仍不可编译：缺 flavor 资源、子模块与依赖，属预期状态。
