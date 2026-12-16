# pyramid (TODO)

OKTV-branch-only module. There is NO pyramid module, class, or reference
in the upstream FongMi/TV 5.1.6 anchor (commit 0848ae16, 2026-01-28):
a full-tree search returns zero hits.

Evidence in the 5.1.6 standard APKs (updated 2026-12-08, JADX full
decompile): no literal "pyramid" anywhere in either decompiled tree —
mobile `~/workspace/rea-apk/jadx/mobile/sources/` + `resources/` and
leanback `~/workspace/rea-apk/jadx/leanback/sources/` + `resources/`:
case-insensitive grep for `pyramid` / `Pyramid` / `PYRAMID`,
`PyramidStore`, `py.json` returns **0 files** in both flavors, and no
file or directory is named `*pyramid*`. String constants survive R8
obfuscation, so a pyramid module/aar would have left some trace
(package, `py.json`, `PyramidStore`, …). Conclusion: **pyramid does NOT
exist in the 5.1.6 standard APKs** (confidence: high). Full keyword
counts and method: `~/workspace/rea-apk/jadx/report-evidence.md` §1.

Reference only: okcaptain/TV 2.5.8 (frozen 2024-10-01) has a top-level
pyramid/ directory. In the TVBox community, Pyramid is a Python-spider
(py.json / PyramidStore) runtime, distributed as a prebuilt pyramid.aar.
That 2.5.8 code MUST NOT be copied as 5.1.6 source.

TODO: if a later original-author APK (e.g. a pro edition) shows pyramid,
re-verify from its dex; until then there is nothing to implement here.
Do NOT invent an implementation here.
