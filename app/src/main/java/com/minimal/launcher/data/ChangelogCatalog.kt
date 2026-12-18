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
            versionCode = 50,
            versionName = "0.0.50-beta",
            highlights = listOf(
                "Lowered compatibility to Android 7.0+ (API 24) with guarded adaptive/themed icons, WallpaperColors shadow fallback, WindowCompat insets, and zero blur overhead.",
                "Upgraded gestures to work across the entire screen (including icons, dock, folders, and widgets), fixed Dock-to-Home drag freezes, enabled seamless Drawer-to-Home drag-and-drop across all modes, and auto-closed the soft keyboard when search or dialogs end.",
                "Redesigned Home & App Drawer grids to 4x7 Home / 4x7 Drawer / 4x1 Dock defaults with Live Mode Grid sliders, added a Dock Enable checkbox, a Home Edit Mode '+' pseudo-page and mini page scroll wheel, stackable Widgets on a swipeable Minimal Home page, and a Minimal Clock Size slider.",
                "Refined App Drawer to Pages/Scroll/Folders/Tabs layouts with 3-dot top bar menu, correlated Search Bar alignment/shape/size controls, single-divider Recent Apps row, scaled closed folders (1x1 to 3x3), wallpaper-only immersive open folders with Opacity control and Minimal Mode, Folder-First toggle, D&D category ordering, and unified Work Profile dialog with First/Alphabetical/Last placement.",
                "Renamed Appearance & Theme to Personalization with zero borders in launcher UI, giant rounded bordered boxes and Search Bar in Settings, grouped Home/Drawer/Dock icon & label controls, 1-unit precise sliders with long-press Reset icons, and Recents reset to root."
            )
        ),
        ChangelogEntry(
            versionCode = 49,
            versionName = "0.0.49-beta",
            highlights = listOf(
                "Removed forced auto-pinning of the first alphabetical apps on Home, Dock, and Minimal Home; empty favorites stay clean unless the new Recent Apps fallback toggle is enabled in Settings.",
                "Converted Drawer Layout selection into a Dropdown Menu featuring a 5th Minimal Drawer option (clean alphabetical A–Z text-only list with a 1–2 column slider, size/color styling, and A–Z fast scrubber).",
                "Separated Minimal Home Clock alignment from Pinned Apps alignment and updated Settings alignment items to auto-enter the interactive on-screen Live GUI editor directly.",
                "Anchored a fixed stationary wallpaper layer behind Home and App Drawer transitions so wallpapers never shift, scale, or flicker while opening/closing the drawer.",
                "Extended Work First Mode across all App Drawer layouts (Categories, Tabs, Horizontal, Vertical, and Minimal Drawer), kept only the native system badge on individual Work app icons while preserving explicit Work badges on Work folders/categories/tabs, and wired Quick Settings Caffeine tile long-press directly to Caffeine settings."
            )
        ),
        ChangelogEntry(
            versionCode = 48,
            versionName = "0.0.48-beta",
            highlights = listOf(
                "Grouped Minimal Home layout controls (1–2 Column slider, Horizontal & Vertical alignment sliders with live real-time Home Screen GUI preview, and 15 pinned apps limit).",
                "Unified Home Edit Mode: Minimal Mode long-press opens the same zoomed-out Wallpaper / Widgets / Settings GUI, removed Done/Options pills and quick-settings toggles, and tapping empty space exits Edit Mode across both modes.",
                "Replaced the Settings Main Home Page setter with a clean Home icon directly on top of each zoomed-out Edit Mode page.",
                "Added Caffeine Mode (display keep-awake service, Android Quick Settings tile, timeout options, and one-tap tile installer) inside a separate Miscellaneous settings menu.",
                "Separated Category folder labels from In-Category app labels so both toggle independently, moved icon shape settings into Look & Feel with a dedicated Work Folder icon shape (and a Same-as-other-icons toggle that keeps the Work badge mask), and removed Monet icon customization while preserving Third-Party Icon Packs."
            )
        ),
        ChangelogEntry(
            versionCode = 47,
            versionName = "0.0.47-beta",
            highlights = listOf(
                "Removed the Unknown apps Organize banner and dialog from the App Drawer.",
                "Fixed Category and grid/folder app icon visibility when labels are enabled so icons always stay rendered above labels, and added synced Hide App Labels toggles inside Category Settings and Categories & Apps.",
                "Raised Minimal Text Home Screen favorite apps limit from 8 to 30 with smooth vertical scrolling across both top and bottom anchor modes."
            )
        ),
        ChangelogEntry(
            versionCode = 46,
            versionName = "0.0.46-beta",
            highlights = listOf(
                "Fixed invisible/clipped icon labels across Light/Dark themes and live wallpapers via the universal Wallpaper Label Contrast Engine, safe white+shadow fallback when WallpaperColors is null, flex cell sizing, and dedicated Show Labels, Size & Auto/Custom Color controls inside Home Screen and every App Drawer layout.",
                "Added universal Edit Mode zoom-out across Home (Standard Grid & Minimal Text) and all 4 App Drawer modes, long-press-to-edit on Home items with swallowed pointer release, and strict Edit Mode launch locks preventing accidental app/widget launches.",
                "Added built-in stackable Clock + Now Playing widget on fresh start (with swipeable widget stacks, page indicator dots, and automatic full-width Clock expansion when idle), replacing the legacy Dock Search/Media pill.",
                "Redesigned Tab Mode with a vertical scroll-wheel edge rail (Left/Right alignment, Always Expanded/Collapsible modes, tab visibility & Last Open Tab memory), bottom-aligned Categories & Tab Mode defaults, Categories open-folder swipe-down step-back, Horizontal page indicators & looping, and Vertical A–Z fast scrollbar.",
                "Added App Drawer Custom Background sources (System Wallpaper, Solid Color, Custom Image) with stacked filters, pre-warmed 60/120fps drawer animations with static blur, Minimal Home Two-Column layout & font size controls, Live Theme Preview Card, separate top-level Gestures & System menus (with Long Press, Quick Settings & Restart Launcher), and v4 schema backups."
            )
        ),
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
