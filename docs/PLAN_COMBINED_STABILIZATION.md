# Combined stabilization and beta closeout

Owner requested continuation after the seven functional patches; design deferred.

Source review identified a stale selection path: the action sheet used the original selected app even after it left the visible catalog; shortcuts were suppressed but ordinary actions remained. Resolve against current visible apps, dismiss invalid selection, scope shortcut reload to relevant package revision and preference/HOME state. No change to platform launch permission or actual shortcut execution.

Add a Compose regression combining Intelligence recommendation, smart search/quick-navigation preferences and hiding an app with its sheet open. Use exact current app and synthetic history. Preserve all prior tests. Record .582 release evidence and the seven exact PR checks, keep physical acceptance items NOT RUN. No new release or speed claim until integrated CI, explicit signed dispatch and device observations. No changes to CI/signing policy.
