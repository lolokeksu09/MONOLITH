# Phase 3A — app-published quick actions

2026-11-30: owner reports the signed v0.25.1-beta.561 works and authorizes phase 3. This is general owner acceptance, not independent evidence for every device checklist or benchmark.

Motorola documents long-press task shortcuts: https://help.motorola.com/hc/3413/14/global/en-us/CGd0e407.html .
Implement the public Android LauncherApps contract independently: https://developer.android.com/reference/android/content/pm/LauncherApps .

- Use current-profile, activity-scoped enabled manifest/dynamic shortcuts only, up to four, preserving app rank and stable ID tie-break.
- Query only while an app action sheet is active and MONOLITH is default HOME; use IO and cancellation. Recheck platform permission before launching, gracefully handle removed/disabled shortcuts and do not increment history after failed launch.
- Reuse the existing action sheet, navigation, launch statistics, original icons, preferences and production signing; no privileged Quickstep, root, additional permission, pinned-shortcut creation or profile expansion.
- Compose regressions cover successful selection and non-HOME fallback; platform behavior must be exercised on a real device with apps publishing shortcuts. No pre-fix test execution, benchmark, or physical acceptance claimed.
- Future mechanisms require separate review and test evidence; this is not a port or audit of Motorola proprietary APK code.
