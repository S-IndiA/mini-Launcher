# Changelog

All notable changes to **mini-Launcher** are documented in this file.

## [v0.0.50-beta] - 2026-12-18
- Added **Android 7.0+ (`minSdk 24`)** compatibility with API-guarded adaptive icons, Android 13+ themed monochrome icon toggle hiding, safe `WallpaperColors` fallback, `WindowCompat` insets, and zero blur overhead.
- Fixed universal swipe/double-tap gestures over icons, dock, folders, and widgets; resolved Dock-to-Home drag-and-drop freezes; enabled cross-mode Drawer-to-Home drag-and-drop; and auto-dismissed the soft keyboard when search or dialogs finish.
- Replaced standalone Spacing/Padding menus with **Live Mode Grid** overlays (defaults: `4x7` Home, `4x7` Drawer, `4x1` Dock), added a 1-tap **Enable Dock** checkbox, Home Edit Mode zoom-out mini page wheel + right-end **`+` pseudo-page**, swipeable stackable **Widgets** page in Minimal Home, and a Minimal **Clock Size** slider.
- Renamed drawer layouts to **Pages**, **Scroll**, **Folders**, and **Tabs**; replaced Drawer Edit icon with a **3-dot menu**; added correlated Search Bar alignment/shape/size controls, clean single-divider **Recent Apps** (`Top` | `Bottom`), closed folder scaling (`1x1` / `2x2` / `3x3`), animated wallpaper-only open folders with Opacity & 1/2-column **Minimal Mode**, `Folder First` sorting, D&D category ordering, unified Work Profile dialog (`First` | `Alphabetical` | `Last`), and visible Launcher icon in Drawer.
- Overhauled **Personalization** & **Settings**: removed `Component Surface Style`, all launcher UI borders, and all blur/`Frosted Glass` effects; added Settings giant rounded bordered cards, top Settings Search Bar, Reset-to-Root on Recents swipe-close, dropdown-first selectors, grouped `Home`/`Drawer`/`Dock` icon & label controls, 1-unit precise sliders with long-press Reset buttons, and reorganized Backup/Restore/Update sections.

## [v0.0.49-beta] - 2026-12-18
- Stopped automatically pinning the first N alphabetical drawer apps onto Dock and Minimal Home when empty; added optional **Show Recent Apps when empty** toggles in **Minimal Home** and **Dock Settings**.
- Replaced Drawer layout buttons with a **Dropdown Menu** adding a 5th **Minimal Drawer** layout (pure A–Z text app list with a `1–2` column slider, label typography controls, A–Z fast scrubber, and Work tab support).
- Separated **Minimal Home Clock alignment** (`Horizontal` & `Vertical`) from **Pinned Apps alignment**, and made alignment items in **Home Screen** & **Spacing** settings auto-enter the interactive **Live GUI editor** directly on the Minimal Home surface.
- Anchored a stationary root **Wallpaper** layer behind both Home and App Drawer transition layers so wallpapers remain fixed during drawer open/close animations.
- Extended **Work First Mode** across every App Drawer layout (including **Categories**, **Tab Mode**, and **Minimal Drawer**), removed redundant custom briefcase overlays from individual Work app icons in favor of Android's native system work badge (keeping explicit Work masks on Work folders, categories, and tabs), and handled Quick Settings Caffeine tile long-press (`QS_TILE_PREFERENCES`) directly to Caffeine settings.

## [v0.0.48-beta] - 2026-12-18
- Grouped **Minimal Home Screen** controls (`1–2` Column slider, continuous **Horizontal** & **Vertical** alignment sliders with an interactive real-time GUI editor directly on the Home Screen, and a `15` pinned apps limit).
- Unified Home Edit Mode interactions: long-pressing in **Minimal Mode** zooms out and displays the same **Wallpaper / Widgets / Settings** bottom GUI bar as Standard Grid, removed top **Done** / **Options** buttons and quick-settings toggles, and made tapping empty space exit Edit Mode across both modes.
- Removed the **Main Home Page** toggle setter from Settings; tapping the **Home icon** at the top of the zoomed-out Edit Mode page sets the main home page.
- Added **Caffeine Mode** (foreground keep-awake service, Android System Quick Settings tile, configurable duration, and one-tap tile installer) under a separate **Miscellaneous** settings menu.
- Separated **Category folder labels** from **In-Category app labels** so neither overrides the other, moved all icon shape controls into **Look & Feel**, added a dedicated **Work Folder App Icon Shape** (with a **Same as other icons** toggle that retains the Work badge mask overlay), and removed Monet icon customization while preserving third-party icon pack support.

## [v0.0.47-beta] - 2026-12-18
- Removed the uncategorized "Organize" banner/button and prompt dialog from the App Drawer.
- Fixed an unbounded-column icon collapse bug across Categories, Folders, Grids, Recent Apps, and Dock cells so app icons remain always visible when app labels are enabled, and added synced **Hide app labels** switches in **Categories Mode Settings** and **Categories & Apps**.
- Raised the **Minimal Text** Home Screen pinned favorite apps cap from 8 to 30 and enabled clean vertical scrolling across both top-anchored and bottom-anchored layouts.

## [v0.0.46-beta] - 2026-12-17
- Fixed invisible/clipped icon labels via a universal **Wallpaper Label Contrast Engine** (`WallpaperColors` luminance sampling with crisp `#FFFFFFFF` + drop-shadow fallback on null/ambiguous wallpapers, live `OnColorsChangedListener`, and `Modifier.weight(1f)` flex icon containers) plus dedicated **Label Settings** (`Show App Labels`, `Label Size`, `Auto`/`Custom` Color) inside every Home Screen and App Drawer layout sub-menu.
- Added universal **Edit Mode** viewport zoom-out across Home (`Standard Grid` & `Minimal Text`) and all 4 App Drawer layouts, long-press-to-edit on Home icons/folders/widgets with swallowed pointer release (`ACTION_UP` / `ACTION_CANCEL` shield), and strict Edit Mode launch locks across apps, folders, and widget hosts.
- Added a **stackable built-in Clock + Now Playing widget** automatically placed on fresh setup (swipeable stacks with page indicators, idle right-pane auto-hide, unstack/resize controls) and removed the legacy Dock Search pill and standalone Now Playing bar.
- Redesigned App Drawer navigation and backgrounds: **Search Apps** pill hidden during Edit Mode; strictly 4 App Drawer modes (`Horizontal` with Indicator Style & Loop Pages, `Vertical` with A–Z Fast Scrollbar, `Categories` with swipe-down inside open folders to step back & bottom-aligned default ON, `Tab Mode` with a vertical scroll-wheel edge rail, Left/Right placement, Collapsible option, & Last Open Tab memory), plus `DrawerBackgroundSource` (`System Wallpaper`, `Solid Color`, `Custom Image`) and stacked filters.
- Upgraded Home-to-Drawer transitions to pre-warmed 60/120fps `graphicsLayer` + spring physics with static pre-applied blur faded by alpha, added **Two-Column Layout** & label size controls in Minimal Text Home, added a pinned **Live Theme Preview Card** at the top of Appearance & Theme, split Settings into 5 top-level sections (**Home Screen**, **App Drawer**, **Appearance & Theme**, **Gestures**, and **System** with **Restart Launcher** & Quick Settings action), and upgraded storage/backup schemas to v4.

## [v0.0.45-beta] - 2026-12-13
- Added a Home-exclusive **Minimal Text** layout mode with clean negative-space typography, toggleable Clock/Date/Weather header, up to 8 reorderable text favorites (`48dp+` hit targets), Left/Center/Right indent alignment, `Align from Bottom`, wallpaper luminance Auto text contrast, and a Custom color picker while preserving all Standard Grid pages, folders, dock, and widgets.
- Removed Home Screen wallpaper scrims/tints and the visible Home Settings shortcut (preserving long-press and gesture access), added configurable **Main Home Page** selection, and added live Home grid columns/rows sliders inside the interactive **Live Grid Padding** overlay.
- Updated the App Drawer bar across all alignments by removing Settings and placing a side-by-side **Edit** button next to **Search Apps**, added live Drawer grid columns/rows inside **Live App Drawer Spacing**, updated the **Tab Mode** icon to a folder with left/right arrows, restricted **Align from Bottom** exclusively to `Categories` and `Tab Mode`, and fixed **Work Profile folder** tap expansion in `Horizontal` and `Vertical` modes.
- Added App Drawer-exclusive **Background Filters** (`None`, `Monochrome`, `Frosted Glass` with API 31+ blur & scrim fallback, `Gradient`, and `Vignette`) with a **Filter Intensity** slider and conditional **Filter Custom Color** picker.
- Added full **Adaptive Icon** support across rendered icons (`System Default`, `Circle`, `Squircle`, `Rounded Square`, `Teardrop`), `API 33+` `Themed Icons (Monochrome)`, Typography font presets, and adaptive `<adaptive-icon>` launcher resources (`mipmap-anydpi-v26`).
- Reorganized Settings into 4 progressive-disclosure pillars (**Home Screen**, **App Drawer**, **Appearance & Theme**, and **Gestures & System**) and updated Backup & Storage schemas to v3 with seamless migration.

## [v0.0.44-beta] - 2026-12-13
- Enabled the Dock by default and added a bottom Search pill that morphs smoothly in place into active Now Playing media controls with Notification Listener permission handling and pause auto-dismiss.
- Unified global `60dp` default icon sizing across Home, Dock, and App Drawer, added "Same as Home" lock toggles, and added per-surface app label toggles.
- Added an in-place live on-surface Spacing editor across Home Screen, Dock, and App Drawer.
- Added a Recent Apps row across all App Drawer layouts, continuous gesture-driven Home-to-Drawer transition animations, and a Dock-to-Recent-Apps continuity morph.
- Added App Drawer Edit Mode gating all folder/tab/category edits and cross-surface dragging, plus multi-select bulk actions (Move, Hide, and sequential Batch Uninstall).
- Enabled inline compact grid folders and custom ordering in Horizontal/Vertical layouts, Custom Order drag-reordering in Category/Tabs modes, Work Profile badges across all folder tiles, top-left Add Apps action inside open folders, and the bottom "Organize" banner for uncategorized apps.
- Added a live-updating Default Launcher selector in Settings, an interactive Hide App toggle (with the launcher hidden from standard grids by default while remaining searchable), removed app cloning, and introduced uniform Opaque filter sliders with Light/Dark alpha parity.
- Hardened persistence with atomic writes + backup recovery, input sanitization/clamping, work-profile quiet-mode isolation, and widget provider binding safeguards.

## [v0.0.43-beta] - 2026-12-03
- Added Minimal Mode (clean, text-only labels on Home, Dock, and App Drawer with accessible touch targets).
- Added granular Layout Margins & Spacing controls with per-section reset across Home Screen, Folders, and App Drawer.
- Added Traditional vs. Large Home folders, larger open-folder typography, and unified overlay blur/transparency with translucent fallback.
- Added Work Profile display mode (Dedicated Work Tab vs. Work Folder) and folder management in Vertical/Horizontal App Drawer layouts.
- Added App Cloning (capped at 5 instances), expanded two-finger & app-launch gestures, and Smooth Launcher Handover (`.zip`, `.db`, `.xml` import with layout preview and widget placeholder frames).
- Added full local Backup & Restore (`.json` / `.zip` with schema versioning), quick layout switcher, in-app Update Changelog viewer, and aligned Dock drop slot previews.
- Removed the random wallpaper generator feature.
- Hardened manifest defaults, release R8/ProGuard rules, and repository `.gitignore` hygiene.

## [v0.0.42-beta] - 2026-12-02
- Replaced Dock long-press bottom sheet with an anchored floating pop-up menu.
- Restored Home sub-grid half-cell placement toggle and improved gesture vs. child-interaction isolation.
- Moved common Dock app auto-fill to internal initial setup only and removed the multi-color drawer background option.

## [v0.0.38-beta] - 2026-12-02
- Fixed initial setup button text contrast, removed built-in Home clock header, and added default system clock widget binding.

## [v0.0.37-beta] - 2026-12-02
- Merged update checking UI, added blurred wallpaper behind open folders, improved Dock/Home/Drawer drag interactivity, and added random wallpaper generation.

## [v0.0.36-beta] - 2026-12-02
- Matched folder preview icon styling, blurred folder wallpaper, search bar pill styling, and cross-surface Drawer/Home/Dock drag-and-drop.

## [v0.0.35-beta] - 2026-12-02
- Matched folder and drawer icon sizes and added bottom-anchored palm-reachable folder overlays.

## [v0.0.34-beta] - 2026-12-02
- Improved Create Tab/Category dialog, scoped drawer grid dimensions to grid/tab layouts, and aligned end-to-end grids.

## [v0.0.33-beta] - 2026-12-02
- Added Dark, Light, and System Default themes, dynamic drawer grids, and Category naming.

## [v0.0.32-beta] - 2026-12-02
- Added nested Settings submenus, Drawer quick-create action, Home Edit swipe handling, and a grouped visual widget picker.

## [v0.0.31-beta] - 2026-12-02
- Added live visual previews for icon sizes and a Recents-persistent Settings task.

## [v0.0.30-beta] - 2026-12-02
- Added Home edit zoom-out canvas, title-only folder menu, row × column grid inputs, and high-contrast Settings bars.

## [v0.0.29-beta] - 2026-12-02
- Added Home & Drawer dynamic grid sliders, bottom Tab navigation rail, long-press pop-up menus, and zoom-out Home drag area.

## [v0.0.28-beta] - 2026-12-02
- Replaced App Drawer mode toggle with four App Drawer styles (Horizontal Grid, Vertical Grid, Categories, Tab).

## [v0.0.27-beta] - 2026-12-02
- Added Drawer-to-Home drag handoff, folder background blur, bottom-right app placement, and Settings cleanup.

## [v0.0.26-beta] - 2026-12-02
- Added bottom clearance in multi-select mode above the action bar.

## [v0.0.25-beta] - 2026-12-02
- Added empty-space Home long-press editing, multi-app selection & batch drag, free widget placement & resizing, and bottom-half folders with an add button.

## [v0.0.24-beta] - 2026-12-02
- Moved icon size sliders into Icon Pack settings and surfaced the Dock visibility toggle.

## [v0.0.23-beta] - 2026-12-02
- Added multi-page grid-based Home canvas with free placement & folders, diagonal add-page gesture, 4-app direct folder access, immersive bottom-up folders, and factory reset.

## [v0.0.22-beta] - 2026-12-02
- Added standard vs. dynamic category App Drawer modes, loose bottom apps, multi-select Create Folder, and cross-folder drag-and-drop.

## [v0.0.21-beta] - 2026-12-02
- Added Home Free Mode, automatic post-download update prompt, and alphabetical App Drawer default.

## [v0.0.20-beta] - 2026-12-02
- Added fast category rail, smart search, multi-select manual folder sorting, and resolved Home drag vs. gesture conflicts.

## [v0.0.19-beta] - 2026-12-01
- Removed Home screen bottom alignment mode.

## [v0.0.18-beta] - 2026-12-01
- Added pinch-to-edit Home, promoted Icon Pack submenu, and unified long-press popups & drag-and-drop.

## [v0.0.17-beta] - 2026-12-01
- Standardized 2x2/2x3 folder previews, circular pill dock, folder transparency, blank-space tap to open, and folder auto-sort.

## [v0.0.16-beta] - 2026-12-01
- Restricted icon sizes per surface, removed update notifications, and added 2x2/3x3 folder sizing with bottom labels.

## [v0.0.15-beta] - 2026-12-01
- Added immersive folders, Pinch In/Out gestures, fixed drawer swipe-down, cross-page & drawer-to-home drag-and-drop, and Home item long-press menu.

## [v0.0.14-beta] - 2026-12-01
- Added 5-app Dock, per-area icon sizes, screen-wide gestures, full-screen widget picker, and Home app drag-and-drop.

## [v0.0.13-beta] - 2026-12-01
- Added Home sub-grid layout, overlap toggle, hide Home apps toggle, and auto-add new apps to Home.

## [v0.0.12-beta] - 2026-12-01
- Added widget host support, multi-page Home screen, Home long-press menu, and update notifications.

## [v0.0.11-beta] - 2026-12-01
- Added 2x2 category cards (3 direct apps + mini-cluster folder opener) and removed folder app counters.

## [v0.0.10-beta] - 2026-12-01
- Added cabinet-style drawer folders and customizable dynamic color & monochrome icon styling.

## [v0.0.9-beta] - 2026-12-01
- Added 0–100% drawer transparency, dynamic wallpaper color backgrounds, external icon pack support, and submenu Settings.

## [v0.0.1-beta – v0.0.7-beta] - 2026-12-01
- Initial release series: minimalist Home screen, standard use-case auto-categorization, list/grid App Drawer, built-in wallpapers, configurable gestures, release update checker, release signing configuration, unit test suite, and CI/CD build workflow.
