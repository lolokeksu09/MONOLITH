# Reliability & Performance — architecture audit D (#96)

Reviewed revision 143e86f3cdda3e44a9b56192d26218b3c5ae02ba. Published baseline beta.611; A/B/C merged. Exact #99 CI 46682291206 reported 12 warnings (not errors). No physical device connection, CPU/RAM/frame measurements or independent APK-byte verification.

| Finding | Count | Disposition |
| --- | ---: | --- |
| DataExtractionRules | 1 | Preserve allowBackup=false; explicit cloud/device-transfer exclusions on API31+, legacy exclusions for older systems. Android docs: https://developer.android.com/identity/data/autobackup ; OEM transfer behavior may have previously ignored allowBackup. No automatic transfer of launcher data intended; normal install-over unchanged. |
| PluralsCandidate | 1 | Real RU/EN quantity resources and localized assertions. |
| UseKtx | 1 | Equivalent ARGB_8888 createBitmap via existing androidx.core; locked icon source/geometry unchanged. |
| GradleDependency | 6 | Compose BOM, Activity, Core, three Lifecycle libraries: leave pinned until dedicated compatibility and API/device review. |
| NewerVersionAvailable | 2 | org.json and Robolectric: defer separate dependency/test-runtime upgrade. |
| OldTargetApi | 1 | target/compile 36 unchanged; future SDK bump requires platform compatibility checks. |

Do not report 9 remaining warnings until exact new CI inventory is observed. No warning suppression, deleted tests, speculative dependency removal or new libraries. Source audit found no evidence requiring Rust, SQLite, new Gradle modules or DI framework for this slice. Preserve Activity platform adapter, ViewModel StateFlow and repository ownership. Extract existing shortcut load/rank effect from MonolithScreen into rememberAppActionShortcuts; keep lifecycle, package revision and selected app behavior, use current loader on resumed query. Existing #95/#97 Compose tests exercise current sheet/shortcuts. Add localized quantities and explicit exclusion resource regressions. Final CI required. Resource test does not execute actual Android backup transport.

Stage E: merge after exact CI/review, main CI, manual release workflow, verify release artifact/identity. Physical acceptance remains separate; no claim of stable release.
