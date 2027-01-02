# Compact HUD and controls

User feedback on 2 January 2027: HUD panels and Done, Settings and Reset controls occupy too much space. This development revision reduces the minimum text-panel width from 80 to 56 GUI units, horizontal padding from 8 to 6 and line spacing from 14 to 12. Text font size, saved HUD scale/positions, key geometry and module consent remain unchanged. Text still determines width when it needs more room.

The editor uses equal measured Done/Reset widths instead of a double-width Reset; toolbar controls are 20 units high. Module settings Reset is centered and sized to its translated label rather than stretched across the page. Close and module gear controls are more compact with their painted bounds matching their clickable bounds. Keyboard narration/focus remains. These are GUI units, so final physical touch size depends on resolution, GUI/menu scale and launcher.

Verification is pending on this isolated branch. Existing Python contracts, shared Java tests and all five actual production-JAR launches/captures must pass before integration. Review original 720p/1080p captures at native size. This change does not establish all-HUD automatic collision avoidance, physical touch usability or a performance improvement. Existing explicit HUD placements can still overlap each other or Vanilla indicators; those remaining layout issues must be addressed separately.

The separate moving FPS comparison must run at least 60 seconds per condition on a matched multi-chunk route with raw samples; short stationary historical numbers are not its results.
