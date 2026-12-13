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
