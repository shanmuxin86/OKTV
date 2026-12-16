# OKTV 5.1.6 源码恢复第二阶段 — app/src/mobile 与 app/src/leanback flavor 剩余 Java 文件

> 基准：5.1.6 标准版 APK（com.fongmi.android.tv，5.1.6/516，SHA256 76fdb7edfc46cab43a3d6ead66822f97be2e6b06cf15e5bf200395360d372d17）。
> 上游锚点：FongMi/TV 提交 0848ae16a1f99bc1360d285c23df3bfdf63567fe（2026-01-28）。
> 上游源码：`~/workspace/rea-apk/upstream-5.1.6/`；骨架：`~/workspace/oktv-5.1.6/`。
> 本阶段只恢复 flavor Java 文件，未构建 APK，未 push GitHub，未生成 keystore，未动其他目录。
> 未从 FongMi/TV 5.9.3 复制任何内容。

## 1. 总览

| Flavor | 上游 Java 文件数 | 第一阶段已恢复 | 本阶段恢复 | 骨架现有总数 | 本阶段行数 |
|---|---|---|---|---|---|
| mobile | 86 | 10（上游文件）+ 2 OKTV 独有桩 | 76 | 88 | 7156 |
| leanback | 89 | 13 | 76 | 89 | 5797 |
| **合计** | **175** | **23** | **152** | **177** | **12953** |

注：行数按文件实际行统计（`splitlines` 口径）。`wc -l` 口径为 mobile 7143 / leanback 5773，差值 13 / 24 是因为上游原文件中有 13 / 24 个恢复文件本身就没有末尾换行符，逐字复制时原样保留，未补换行。

恢复前用 `comm` 对上游与骨架文件清单做了 diff：mobile 缺 76 个、leanback 缺 76 个，与任务预估（约 74/76）基本一致，mobile 实际为 76 个（86 − 10 个第一阶段已恢复的上游文件）。

## 2. mobile — 按子目录分组（76 个文件，7156 行）

| 子目录（`com/fongmi/android/tv/` 下） | 文件数 | 行数 |
|---|---|---|
| (tv root) | 2 | 177 |
| bean | 1 | 42 |
| receiver | 1 | 18 |
| ui/adapter | 24 | 1960 |
| ui/base | 4 | 119 |
| ui/custom | 6 | 467 |
| ui/dialog | 20 | 2137 |
| ui/fragment | 8 | 1711 |
| ui/holder | 5 | 188 |
| utils | 5 | 337 |

### mobile / (tv root)

| 文件 | 行数 |
|---|---|
| `com/fongmi/android/tv/Product.java` | 52 |
| `com/fongmi/android/tv/Updater.java` | 125 |

### mobile / bean

| 文件 | 行数 |
|---|---|
| `com/fongmi/android/tv/bean/CastVideo.java` | 42 |

### mobile / receiver

| 文件 | 行数 |
|---|---|
| `com/fongmi/android/tv/receiver/ShortcutReceiver.java` | 18 |

### mobile / ui/adapter

| 文件 | 行数 |
|---|---|
| `com/fongmi/android/tv/ui/adapter/ChannelAdapter.java` | 99 |
| `com/fongmi/android/tv/ui/adapter/CollectAdapter.java` | 71 |
| `com/fongmi/android/tv/ui/adapter/ConfigAdapter.java` | 81 |
| `com/fongmi/android/tv/ui/adapter/DeviceAdapter.java` | 66 |
| `com/fongmi/android/tv/ui/adapter/EpgDataAdapter.java` | 81 |
| `com/fongmi/android/tv/ui/adapter/EpisodeAdapter.java` | 105 |
| `com/fongmi/android/tv/ui/adapter/FileAdapter.java` | 65 |
| `com/fongmi/android/tv/ui/adapter/FilterAdapter.java` | 53 |
| `com/fongmi/android/tv/ui/adapter/FlagAdapter.java` | 106 |
| `com/fongmi/android/tv/ui/adapter/GroupAdapter.java` | 99 |
| `com/fongmi/android/tv/ui/adapter/HistoryAdapter.java` | 100 |
| `com/fongmi/android/tv/ui/adapter/KeepAdapter.java` | 93 |
| `com/fongmi/android/tv/ui/adapter/LiveAdapter.java` | 81 |
| `com/fongmi/android/tv/ui/adapter/ParseAdapter.java` | 97 |
| `com/fongmi/android/tv/ui/adapter/QualityAdapter.java` | 71 |
| `com/fongmi/android/tv/ui/adapter/QuickAdapter.java` | 83 |
| `com/fongmi/android/tv/ui/adapter/RecordAdapter.java` | 91 |
| `com/fongmi/android/tv/ui/adapter/RestoreAdapter.java` | 84 |
| `com/fongmi/android/tv/ui/adapter/SearchAdapter.java` | 59 |
| `com/fongmi/android/tv/ui/adapter/SiteAdapter.java` | 110 |
| `com/fongmi/android/tv/ui/adapter/TypeAdapter.java` | 90 |
| `com/fongmi/android/tv/ui/adapter/ValueAdapter.java` | 62 |
| `com/fongmi/android/tv/ui/adapter/VodAdapter.java` | 66 |
| `com/fongmi/android/tv/ui/adapter/WordAdapter.java` | 47 |

### mobile / ui/base

| 文件 | 行数 |
|---|---|
| `com/fongmi/android/tv/ui/base/BaseEpisodeHolder.java` | 17 |
| `com/fongmi/android/tv/ui/base/BaseFragment.java` | 69 |
| `com/fongmi/android/tv/ui/base/BaseVodHolder.java` | 19 |
| `com/fongmi/android/tv/ui/base/ViewType.java` | 14 |

### mobile / ui/custom

| 文件 | 行数 |
|---|---|
| `com/fongmi/android/tv/ui/custom/CustomFabBehavior.java` | 54 |
| `com/fongmi/android/tv/ui/custom/CustomKeyDown.java` | 242 |
| `com/fongmi/android/tv/ui/custom/CustomScroller.java` | 69 |
| `com/fongmi/android/tv/ui/custom/CustomTextListener.java` | 19 |
| `com/fongmi/android/tv/ui/custom/CustomViewPager.java` | 29 |
| `com/fongmi/android/tv/ui/custom/FragmentStateManager.java` | 54 |

### mobile / ui/dialog

| 文件 | 行数 |
|---|---|
| `com/fongmi/android/tv/ui/dialog/BufferDialog.java` | 54 |
| `com/fongmi/android/tv/ui/dialog/CastDialog.java` | 256 |
| `com/fongmi/android/tv/ui/dialog/ConfigDialog.java` | 141 |
| `com/fongmi/android/tv/ui/dialog/ControlDialog.java` | 208 |
| `com/fongmi/android/tv/ui/dialog/EpisodeGridDialog.java` | 128 |
| `com/fongmi/android/tv/ui/dialog/EpisodeListDialog.java` | 89 |
| `com/fongmi/android/tv/ui/dialog/FilterDialog.java` | 50 |
| `com/fongmi/android/tv/ui/dialog/HistoryDialog.java` | 95 |
| `com/fongmi/android/tv/ui/dialog/InfoDialog.java` | 96 |
| `com/fongmi/android/tv/ui/dialog/LinkDialog.java` | 84 |
| `com/fongmi/android/tv/ui/dialog/LiveDialog.java` | 113 |
| `com/fongmi/android/tv/ui/dialog/PassDialog.java` | 61 |
| `com/fongmi/android/tv/ui/dialog/ReceiveDialog.java` | 105 |
| `com/fongmi/android/tv/ui/dialog/RestoreDialog.java` | 62 |
| `com/fongmi/android/tv/ui/dialog/SiteDialog.java` | 117 |
| `com/fongmi/android/tv/ui/dialog/SpeedDialog.java` | 54 |
| `com/fongmi/android/tv/ui/dialog/SyncDialog.java` | 202 |
| `com/fongmi/android/tv/ui/dialog/TimerDialog.java` | 95 |
| `com/fongmi/android/tv/ui/dialog/UaDialog.java` | 89 |
| `com/fongmi/android/tv/ui/dialog/WebDialog.java` | 38 |

### mobile / ui/fragment

| 文件 | 行数 |
|---|---|
| `com/fongmi/android/tv/ui/fragment/CollectFragment.java` | 195 |
| `com/fongmi/android/tv/ui/fragment/EpisodeFragment.java` | 67 |
| `com/fongmi/android/tv/ui/fragment/FolderFragment.java` | 102 |
| `com/fongmi/android/tv/ui/fragment/SearchFragment.java` | 237 |
| `com/fongmi/android/tv/ui/fragment/SettingFragment.java` | 369 |
| `com/fongmi/android/tv/ui/fragment/SettingPlayerFragment.java` | 185 |
| `com/fongmi/android/tv/ui/fragment/TypeFragment.java` | 209 |
| `com/fongmi/android/tv/ui/fragment/VodFragment.java` | 347 |

### mobile / ui/holder

| 文件 | 行数 |
|---|---|
| `com/fongmi/android/tv/ui/holder/EpisodeGridHolder.java` | 28 |
| `com/fongmi/android/tv/ui/holder/EpisodeHoriHolder.java` | 32 |
| `com/fongmi/android/tv/ui/holder/VodListHolder.java` | 38 |
| `com/fongmi/android/tv/ui/holder/VodOvalHolder.java` | 42 |
| `com/fongmi/android/tv/ui/holder/VodRectHolder.java` | 48 |

### mobile / utils

| 文件 | 行数 |
|---|---|
| `com/fongmi/android/tv/utils/Biometric.java` | 48 |
| `com/fongmi/android/tv/utils/DLNADevice.java` | 43 |
| `com/fongmi/android/tv/utils/PiP.java` | 97 |
| `com/fongmi/android/tv/utils/ScanTask.java` | 68 |
| `com/fongmi/android/tv/utils/Timer.java` | 81 |

## 2. leanback — 按子目录分组（76 个文件，5797 行）

| 子目录（`com/fongmi/android/tv/` 下） | 文件数 | 行数 |
|---|---|---|
| (tv root) | 2 | 162 |
| bean | 2 | 128 |
| receiver | 1 | 44 |
| ui/adapter | 11 | 875 |
| ui/base | 3 | 87 |
| ui/custom | 17 | 1215 |
| ui/dialog | 12 | 981 |
| ui/fragment | 3 | 538 |
| ui/holder | 3 | 128 |
| ui/presenter | 18 | 1046 |
| utils | 4 | 593 |

### leanback / (tv root)

| 文件 | 行数 |
|---|---|
| `com/fongmi/android/tv/Product.java` | 37 |
| `com/fongmi/android/tv/Updater.java` | 125 |

### leanback / bean

| 文件 | 行数 |
|---|---|
| `com/fongmi/android/tv/bean/Cache.java` | 48 |
| `com/fongmi/android/tv/bean/Func.java` | 80 |

### leanback / receiver

| 文件 | 行数 |
|---|---|
| `com/fongmi/android/tv/receiver/BootReceiver.java` | 44 |

### leanback / ui/adapter

| 文件 | 行数 |
|---|---|
| `com/fongmi/android/tv/ui/adapter/BaseDiffCallback.java` | 19 |
| `com/fongmi/android/tv/ui/adapter/ConfigAdapter.java` | 81 |
| `com/fongmi/android/tv/ui/adapter/DohAdapter.java` | 67 |
| `com/fongmi/android/tv/ui/adapter/KeepAdapter.java` | 105 |
| `com/fongmi/android/tv/ui/adapter/KeyboardAdapter.java` | 120 |
| `com/fongmi/android/tv/ui/adapter/LiveAdapter.java` | 81 |
| `com/fongmi/android/tv/ui/adapter/QualityAdapter.java` | 71 |
| `com/fongmi/android/tv/ui/adapter/RecordAdapter.java` | 90 |
| `com/fongmi/android/tv/ui/adapter/RestoreAdapter.java` | 79 |
| `com/fongmi/android/tv/ui/adapter/SiteAdapter.java` | 115 |
| `com/fongmi/android/tv/ui/adapter/WordAdapter.java` | 47 |

### leanback / ui/base

| 文件 | 行数 |
|---|---|
| `com/fongmi/android/tv/ui/base/BaseFragment.java` | 61 |
| `com/fongmi/android/tv/ui/base/BaseVodHolder.java` | 18 |
| `com/fongmi/android/tv/ui/base/ViewType.java` | 8 |

### leanback / ui/custom

| 文件 | 行数 |
|---|---|
| `com/fongmi/android/tv/ui/custom/CustomEditText.java` | 38 |
| `com/fongmi/android/tv/ui/custom/CustomKeyDownLive.java` | 134 |
| `com/fongmi/android/tv/ui/custom/CustomKeyDownVod.java` | 114 |
| `com/fongmi/android/tv/ui/custom/CustomKeyboard.java` | 89 |
| `com/fongmi/android/tv/ui/custom/CustomLeftRightLayout.java` | 59 |
| `com/fongmi/android/tv/ui/custom/CustomLiveListView.java` | 59 |
| `com/fongmi/android/tv/ui/custom/CustomMic.java` | 98 |
| `com/fongmi/android/tv/ui/custom/CustomRowPresenter.java` | 43 |
| `com/fongmi/android/tv/ui/custom/CustomScroller.java` | 72 |
| `com/fongmi/android/tv/ui/custom/CustomSearchView.java` | 38 |
| `com/fongmi/android/tv/ui/custom/CustomSelector.java` | 72 |
| `com/fongmi/android/tv/ui/custom/CustomTextListener.java` | 69 |
| `com/fongmi/android/tv/ui/custom/CustomTitleView.java` | 97 |
| `com/fongmi/android/tv/ui/custom/CustomTypeView.java` | 60 |
| `com/fongmi/android/tv/ui/custom/CustomUpDownView.java` | 59 |
| `com/fongmi/android/tv/ui/custom/CustomVerticalGridView.java` | 90 |
| `com/fongmi/android/tv/ui/custom/CustomViewPager.java` | 24 |

### leanback / ui/dialog

| 文件 | 行数 |
|---|---|
| `com/fongmi/android/tv/ui/dialog/BufferDialog.java` | 53 |
| `com/fongmi/android/tv/ui/dialog/ConfigDialog.java` | 172 |
| `com/fongmi/android/tv/ui/dialog/DescDialog.java` | 33 |
| `com/fongmi/android/tv/ui/dialog/DohDialog.java` | 66 |
| `com/fongmi/android/tv/ui/dialog/HistoryDialog.java` | 78 |
| `com/fongmi/android/tv/ui/dialog/LiveDialog.java` | 96 |
| `com/fongmi/android/tv/ui/dialog/PassDialog.java` | 63 |
| `com/fongmi/android/tv/ui/dialog/RestoreDialog.java` | 68 |
| `com/fongmi/android/tv/ui/dialog/SiteDialog.java` | 135 |
| `com/fongmi/android/tv/ui/dialog/SpeedDialog.java` | 53 |
| `com/fongmi/android/tv/ui/dialog/UaDialog.java` | 120 |
| `com/fongmi/android/tv/ui/dialog/WebDialog.java` | 44 |

### leanback / ui/fragment

| 文件 | 行数 |
|---|---|
| `com/fongmi/android/tv/ui/fragment/CollectFragment.java` | 142 |
| `com/fongmi/android/tv/ui/fragment/FolderFragment.java` | 101 |
| `com/fongmi/android/tv/ui/fragment/TypeFragment.java` | 295 |

### leanback / ui/holder

| 文件 | 行数 |
|---|---|
| `com/fongmi/android/tv/ui/holder/VodListHolder.java` | 38 |
| `com/fongmi/android/tv/ui/holder/VodOvalHolder.java` | 42 |
| `com/fongmi/android/tv/ui/holder/VodRectHolder.java` | 48 |

### leanback / ui/presenter

| 文件 | 行数 |
|---|---|
| `com/fongmi/android/tv/ui/presenter/ArrayPresenter.java` | 64 |
| `com/fongmi/android/tv/ui/presenter/ChannelPresenter.java` | 64 |
| `com/fongmi/android/tv/ui/presenter/CollectPresenter.java` | 41 |
| `com/fongmi/android/tv/ui/presenter/EpgDataPresenter.java` | 59 |
| `com/fongmi/android/tv/ui/presenter/EpisodePresenter.java` | 68 |
| `com/fongmi/android/tv/ui/presenter/FilePresenter.java` | 55 |
| `com/fongmi/android/tv/ui/presenter/FilterPresenter.java` | 57 |
| `com/fongmi/android/tv/ui/presenter/FlagPresenter.java` | 60 |
| `com/fongmi/android/tv/ui/presenter/FuncPresenter.java` | 52 |
| `com/fongmi/android/tv/ui/presenter/GroupPresenter.java` | 51 |
| `com/fongmi/android/tv/ui/presenter/HeaderPresenter.java` | 39 |
| `com/fongmi/android/tv/ui/presenter/HistoryPresenter.java` | 99 |
| `com/fongmi/android/tv/ui/presenter/ParsePresenter.java` | 52 |
| `com/fongmi/android/tv/ui/presenter/PartPresenter.java` | 60 |
| `com/fongmi/android/tv/ui/presenter/ProgressPresenter.java` | 33 |
| `com/fongmi/android/tv/ui/presenter/QuickPresenter.java` | 65 |
| `com/fongmi/android/tv/ui/presenter/TypePresenter.java` | 64 |
| `com/fongmi/android/tv/ui/presenter/VodPresenter.java` | 63 |

### leanback / utils

| 文件 | 行数 |
|---|---|
| `com/fongmi/android/tv/utils/KeyUtil.java` | 46 |
| `com/fongmi/android/tv/utils/PartUtil.java` | 46 |
| `com/fongmi/android/tv/utils/QRCode.java` | 38 |
| `com/fongmi/android/tv/utils/ZhuToPin.java` | 463 |

## 3. 逐字比对验证

方法：对恢复后的 152 个文件逐个去掉 9 行来源头注释后，与上游对应文件做字节级比对（Python 字符串相等 + 独立复核脚本重读磁盘比对）。

| 检查项 | 结果 |
|---|---|
| 恢复文件逐字比对（去头注释后 vs 上游） | **152 / 152 通过，0 失败** |
| 头注释格式 | 152 个文件均为 9 行标准头注释，`Upstream file:` 路径与上游相对路径一致 |
| 第一阶段 25 个 flavor 文件（未动） | 去头注释后与上游逐字一致（复核通过） |
| mobile DownloadActivity.java / MangaActivity.java（OKTV 独有桩，未动） | 无恢复头注释，内容与修改前一致 |
| 非 Java 文件 | 上游 flavor java 目录下无非 Java 文件，本阶段未恢复任何非 Java 文件 |
| CRLF | 上游 flavor Java 文件中无 CRLF，复制后无换行符改动 |

## 4. Flavor 隔离说明（同名同包不同实现）

mobile 与 leanback 共有 38 个相同相对路径但内容不同的文件，属于 flavor 隔离的正常现象，已分别放在各自 flavor 目录下，**未做任何“去重”合并**：

- `com/fongmi/android/tv/Product.java`
- `com/fongmi/android/tv/Updater.java`
- `com/fongmi/android/tv/ui/activity/FileActivity.java`
- `com/fongmi/android/tv/ui/activity/HomeActivity.java`
- `com/fongmi/android/tv/ui/activity/KeepActivity.java`
- `com/fongmi/android/tv/ui/activity/LiveActivity.java`
- `com/fongmi/android/tv/ui/activity/SearchActivity.java`
- `com/fongmi/android/tv/ui/activity/VideoActivity.java`
- `com/fongmi/android/tv/ui/adapter/ConfigAdapter.java`
- `com/fongmi/android/tv/ui/adapter/KeepAdapter.java`
- `com/fongmi/android/tv/ui/adapter/LiveAdapter.java`
- `com/fongmi/android/tv/ui/adapter/QualityAdapter.java`
- `com/fongmi/android/tv/ui/adapter/RecordAdapter.java`
- `com/fongmi/android/tv/ui/adapter/RestoreAdapter.java`
- `com/fongmi/android/tv/ui/adapter/SiteAdapter.java`
- `com/fongmi/android/tv/ui/base/BaseActivity.java`
- `com/fongmi/android/tv/ui/base/BaseFragment.java`
- `com/fongmi/android/tv/ui/base/BaseVodHolder.java`
- `com/fongmi/android/tv/ui/base/ViewType.java`
- `com/fongmi/android/tv/ui/custom/CustomScroller.java`
- `com/fongmi/android/tv/ui/custom/CustomTextListener.java`
- `com/fongmi/android/tv/ui/custom/CustomViewPager.java`
- `com/fongmi/android/tv/ui/dialog/BufferDialog.java`
- `com/fongmi/android/tv/ui/dialog/ConfigDialog.java`
- `com/fongmi/android/tv/ui/dialog/HistoryDialog.java`
- `com/fongmi/android/tv/ui/dialog/LiveDialog.java`
- `com/fongmi/android/tv/ui/dialog/PassDialog.java`
- `com/fongmi/android/tv/ui/dialog/RestoreDialog.java`
- `com/fongmi/android/tv/ui/dialog/SiteDialog.java`
- `com/fongmi/android/tv/ui/dialog/SpeedDialog.java`
- `com/fongmi/android/tv/ui/dialog/UaDialog.java`
- `com/fongmi/android/tv/ui/dialog/WebDialog.java`
- `com/fongmi/android/tv/ui/fragment/CollectFragment.java`
- `com/fongmi/android/tv/ui/fragment/FolderFragment.java`
- `com/fongmi/android/tv/ui/fragment/TypeFragment.java`
- `com/fongmi/android/tv/ui/holder/VodListHolder.java`
- `com/fongmi/android/tv/ui/holder/VodOvalHolder.java`
- `com/fongmi/android/tv/ui/holder/VodRectHolder.java`

## 5. 异常清单

| # | 异常 | 处理 / 说明 |
|---|---|---|
| 1 | mobile 实际缺失 76 个而非任务预估的约 74 个 | 以 `comm` diff 实测为准：上游 mobile 86 个，第一阶段已恢复其中 10 个，剩余 76 个，全部恢复 |
| 2 | 13 个 mobile / 24 个 leanback 恢复文件在上游就没有末尾换行符 | 原样保留，未补换行；`wc -l` 口径行数因此比实际行数少 13 / 24 |
| 3 | 同 flavor 内重复类检查 | 无：mobile、leanback 各自 flavor 内均无重复全限定类名 |
| 4 | 38 个跨 flavor 同路径不同内容文件 | 属 flavor 隔离，已分别保留，未合并（见第 4 节） |
| 5 | 本阶段未发现其他异常 | 无缺失文件、无无法复制的文件、无编码问题 |

## 6. 未动范围确认

- 未动第一阶段已恢复的 25 个 flavor 文件（mobile 12、leanback 13，含 mobile 的 DownloadActivity / MangaActivity 两个 OKTV 独有桩）。
- 未动 `app/src/main/` 及其他任何目录。
- 未恢复任何非 Java 文件。
- 未构建 APK，未 push GitHub，未生成 keystore。

## 7. 遗留 / 下一步（不在本阶段范围内）

- `app/src/main/` 约 155 个 Java 文件、catvod / chaquo / quickjs 子模块、forcetech / jianpian / thunder / tvbus / zlive 模块、pyramid / youtube（OKTV 独有）、leanback 资源、settings / flavor 配置统一仍待恢复（第二阶段主任务范围）。
- APK 独有的 HomeActivity.onConfigEvent、DownloadActivity 逻辑仍待按 APK 证据补入（见 RESTORE-5.1.6.md）。
- 本阶段恢复的文件尚未编译验证。
