package com.minimal.launcher.data

/**
 * Versioned in-app release changelog shown once per version update and accessible in Settings.
 */
object ChangelogCatalog {

    data class ChangelogEntry(
        val versionCode: Int,
        val versionName: String,
        val highlights: List<String>
    )

    val entries: List<ChangelogEntry> = listOf(
        ChangelogEntry(
            versionCode = 45,
            versionName = "0.0.45-beta",
            highlights = listOf(
                "Added Home-exclusive Minimal Text layout mode with up to 8 customizable text favorites (48dp+ touch targets), Clock/Date/Weather header toggles, alignment & bottom-anchor options, Auto luminance text contrast, and Custom text color picker while preserving Standard Grid layouts untouched.",
                "Removed wallpaper scrims/tints and the fixed Settings icon from the Home Screen, and added Main Home Page selection plus live grid rows/columns & padding adjustment directly on Home.",
                "Replaced the App Drawer Settings icon with a side-by-side Edit & Organize icon next to Search Apps across all layouts and alignments.",
                "Added interactive grid row/column controls inside the Live App Drawer Spacing overlay, updated Tab Mode icon to a folder with left/right arrows, restricted Align from Bottom strictly to Categories & Tab Mode, and fixed tapping the Work Profile folder in Horizontal & Vertical layouts.",
                "Added exclusive App Drawer Background Filters (None, Monochrome, Frosted Glass blur/scrim, Gradient, Vignette) with filter intensity and conditional custom color picking.",
                "Added Adaptive Icon shape masks (System Default, Circle, Squircle, Rounded Square, Teardrop), Themed Monochrome Icons, Font Style presets, adaptive launcher app icons (mipmap-anydpi-v26), Scheduled Dark Mode, and reorganized Settings into Home Screen, App Drawer, Appearance & Theme, and Gestures & System."
            )
        ),
        ChangelogEntry(
            versionCode = 44,
            versionName = "0.0.44-beta",
            highlights = listOf(
                "Enabled the Dock by default with a bottom Search pill that morphs smoothly into live Now Playing media controls.",
                "Set 60dp default icon sizing across Home, Dock, and App Drawer with Same as Home sync and independent label toggles.",
                "Added top Recent Apps row in all drawer layouts, 5 Home-to-Drawer transition animations, and Dock-to-Recent-Apps morph continuity.",
                "Added dedicated App Drawer Edit Mode (bottom-right toggle, Edit-only bottom toolbar, bulk Move, Unhide, and sequential Batch Uninstall).",
                "Added inline compact H/V drawer folders, custom category/tab ordering, top-left Add Apps button inside folders, Work badges, Unknown group Organize banner, and in-app Default Launcher selector.",
                "Added interactive live on-surface Spacing overlays (Home, Dock, App Drawer) and Opaque filter slider with uniform Light/Dark container parity.",
                "Removed app cloning, set self-hiding default (accessible in Search/Edit Mode), and hardened storage with AtomicFile + backup recovery and strict input validation."
            )
        ),
        ChangelogEntry(
            versionCode = 43,
            versionName = "0.0.43-beta",
            highlights = listOf(
                "Added Minimal Mode (clean text-only labels on Home, Dock, and App Drawer).",
                "Added granular Layout Margins & Spacing controls with per-section reset.",
                "Added Traditional vs. Large Home folders, larger open-folder typography, and unified overlay blur/transparency.",
                "Added Work Profile Tab vs. Work Folder display mode and Vertical/Horizontal Drawer folders.",
                "Added App Cloning (up to 5 instances), expanded 2-finger & app-launch gestures, and Smooth Launcher Handover.",
                "Added full Backup & Restore (.json / .zip), quick layout switcher, and aligned Dock drop slot previews."
            )
        ),
        ChangelogEntry(
            versionCode = 42,
            versionName = "0.0.42-beta",
            highlights = listOf(
                "Dock long-press floating pop-up menu.",
                "Restored Home sub-grid placement and improved gesture isolation."
            )
        )
    )

    fun latest(): ChangelogEntry = entries.first()
}
