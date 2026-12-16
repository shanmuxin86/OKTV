# Java/Kotlin 源码 — 恢复中（2026-12-08）

这个目录不再是空的，但也远未恢复完。

- 已恢复：`ui/activity/CrashActivity.java`（上游锚点 0848ae16 原文）。
  12 个核心 Activity 和 BaseActivity 已按锚点恢复到 flavor 目录：
  `app/src/mobile/java/`（BaseActivity + 9 个 Activity + Download/Manga
  两个 OKTV 独有桩）和 `app/src/leanback/java/`（BaseActivity + 12 个
  Activity）。共 26 个 Java 文件，9288 行，详见 `RESTORE-5.1.6.md`。
- **重要更正：5.1.6 时代上游没有 PlaybackActivity**，所有 Activity
  都直接继承 BaseActivity（之前按 5.9.3 暂定的父类是错的）。
- 还缺：上游锚点 `app/src` 共有 331 个 Java 文件，骨架现在只有 26 个；
  `App`、bean、db、api、player、adapter、fragment、utils 等全部未恢复，
  `:catvod` / `:chaquo` / `:quickjs` 三个子模块也未恢复。
  现在还不能编译，见 `RESTORE-5.1.6.md` §7。
