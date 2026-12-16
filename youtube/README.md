# youtube (TODO)

OKTV-branch-only directory. There is NO top-level youtube/ module in the
upstream FongMi/TV 5.1.6 anchor (commit 0848ae16, 2026-01-28).

YouTube playback itself is NOT missing: upstream 5.1.6 already implements
it inside :app as `player/extractor/Youtube.java` (NewPipeExtractor
v0.25.1) plus `player/Source.java`. That extractor is already present in
the skeleton (`app/src/main/java/com/fongmi/android/tv/player/extractor/Youtube.java`,
restored by the parallel app-sources lane); it does not need a separate module.

Evidence in the 5.1.6 standard APKs (updated 2026-12-08, JADX full
decompile): case-insensitive grep for `youtube` over both decompiled
trees returns **14 files per flavor** (mobile + leanback, same set), and
**all of them are NewPipeExtractor internals, not an OKTV youtube
module**:

- `org/schabi/newpipe/extractor/services/youtube/` (kept unobfuscated
  by proguard) and its R8-obfuscated classes (`w7/*`, `x7/*`, `y7/*`
  mobile; `f7/*`, `g7/*`, `h7/*` leanback), all `youtubei/v1` /
  `youtube.com` / `youtu.be` InnerTube logic;
- the NewPipe `ServiceList` (`p029d7/i.java` mobile / `M6/l.java`
  leanback) registering the `"YouTube"` service;
- one merged app class: mobile `J3/c.java`, leanback `G3/c.java`
  (252 lines each). R8 merged the four `Source.Extractor`
  implementations (Proxy / Push / Strm / Youtube) into this single
  class, selected by an `int` field; **case 3 is the Youtube
  extractor**: `match()` is `contains("youtube.com") ||
  contains("youtu.be")`, and `fetch()` builds the same MPD template
  (`mediaPresentationDuration='PT…`, `data:application/dash+xml;base64,…`)
  as upstream `player/extractor/Youtube.java`, step for step.

Conclusion: **no separate youtube module exists in 5.1.6; YouTube
playback is the in-app extractor + NewPipeExtractor, and its dex logic
matches the already-restored upstream `Youtube.java`** (confidence:
high). Full keyword counts, file lists and the merged-class evidence:
`~/workspace/rea-apk/jadx/report-evidence.md` §1.

Reference only: okcaptain/TV 2.5.8 (frozen 2024-10-01) has a top-level
youtube/ directory whose 2.5.8 contents were not enumerated here.
That 2.5.8 code MUST NOT be copied as 5.1.6 source.

TODO: none for playback itself. Keep this directory as a pointer only;
do NOT invent a youtube module here.
