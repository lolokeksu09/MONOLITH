# Interaction controls — single functional patch

Owner requested easiest functionality first, design deferred, and one large patch without intermediate test runs.

- Keep HOME and drawer visuals, original icons, package, signing and existing preference keys unchanged.
- Opt-in Orbit open/close haptic feedback through View.performHapticFeedback, respecting system settings; no vibration permission.
- Optional initial focus on enabled drawer search (top or bottom). Focus only when the field enters composition / opt-in changes, not on catalog updates or every keypress.
- Independent HOME swipe and drawer header swipe-close toggles default to existing enabled behavior. Buttons and Back remain usable.
- NORMAL / FAST / OFF HOME and Orbit animations. Normal timing unchanged; fast halves tween durations and increases spring stiffness; system reduced motion overrides all preferences. Other Material dialog animations remain unchanged.
- New preferences default to legacy behavior, no migration or history change. Russian and English resources.
- Add regression tests for preference persistence, settings controls, focus and timing. Run existing checks together on the final PR revision; no intermediate test runs requested. Hardware IME, haptics, touch arbitration and animation acceptance remain open.
