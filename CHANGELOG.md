# Slate Changelog

## 1.3.1 → 1.3.2
 
**1.3.2** is a speed and fixes release:
 
- **Faster start:** Slate now remembers app names between starts instead of reading each one from its app, which took most of the time before your apps appeared. On my phone with 114 apps, the home screen has its apps about 40% sooner (332 -> 189 ms), and the more apps you have installed, the more it saves. Names are read fresh when an app updates, the system language changes or the system itself updates.
- **Toolbar buttons stay put:** In edit mode, the edit tools appeared between the four main buttons and pushed them along. The main buttons now keep their place, and the edit tools appear ahead of them. Part of #13.
- **Broken entries no longer empty the home screen:** One unreadable entry in the saved home layout or guide lines dropped the whole list. Slate now skips just that entry and keeps the rest.
- **Add apps list as a card:** The add apps list sits on the same opaque card as settings, so it stays readable on any wallpaper. Requested by @108dom (#18).
- **Smaller cleanups:** Slate no longer starts emoji support it didn't use, which saves about half a megabyte of memory, and `scripts/startup-time.sh` measures cold start for anyone working on speed.

## 1.3 → 1.3.1
 
**1.3.1** is a memory optimisation release without new features:
 
- **Lower memory use:** Slate kept the original icon of every installed app in memory, including apps that aren't on the home screen.
Those originals are decoded larger than anything Slate draws, so they cost far more than the icons themselves. Slate now loads an icon only to draw it at the size it's shown, keeps that, and lets the original go.
- **Icons render in the background:** Icons are drawn off the main thread, so cold start stays as fast as before.
Installing or updating an app no longer redraws the home screen on the main thread either: each icon stays up until its new version is ready.
- **Smaller cleanups:** Settings no longer loads the icons of installed icon packs, which it never showed, and the home screen creates less short-lived garbage while it redraws.

## 1.2.3 → 1.3

**1.3** brings distribute, the second feature from a contributor:

- **Distribute:** In freescreen edit mode, select 3 or more icons and a distribute button appears in the toolbar.
Pick horizontally or vertically, and the icons between the two outermost ones are spaced so their centers are evenly apart.
The outermost icons stay where they are, so nothing gets pushed off screen.
Horizontal spacing accounts for labels wider than their icon. Vertical spacing uses the icon itself, the same center guide lines snap to.
Requested and built by @mjlongfl (#9, #12).

## 1.2.2 → 1.2.3
 
**1.2.3** is a bugfix release for the system wallpaper mode:
 
- **Readable toolbar on system wallpapers:** In system mode, Slate picked light or dark icons from the wallpaper's "primary color", which Android defines as its most eye-catching color, not its overall brightness.
On a dark wallpaper with bright accents that meant dark icons on a black screen.
On Android 12 and newer, Slate now uses Android's own hint for whether dark text suits the wallpaper, the same signal other launchers use.
Android 10 and 11 keep the old behavior, since the hint doesn't exist there. Reported by @reinold-p (#11).

## 1.2.1 → 1.2.2
 
**1.2.2** is a bugfix release for readability:
 
- **Readable settings:** Section titles, descriptions, unselected options and other secondary text in settings and the edit dialogs used a grey too close to the dark background. It's lighter now, so it stays readable at low brightness. Borders, slider tracks and switches got the same lift. Reported by @reinold-p (#11).
- **Text over the wallpaper:** The "add apps" header and the empty home screen hint used a fixed grey that disappeared on dark wallpapers. They now follow the wallpaper's text color, like the rest of the home screen.

## 1.2 → 1.2.1

**1.2.1** is a bugfix release, and the first with a fix from a **contributor**:

- **Vertical toolbar title:** With the toolbar on the left or right, the title was only rotated when drawn, so for layout it still took up the width of horizontal text. Anything longer than a few characters made the toolbar wider and ran into the status bar. The title now takes up rotated space, so the toolbar stays slim, and very long titles are cut off with "…" instead of pushing the buttons off the toolbar. Reported and fixed by @mjlongfl (#7, #10).

## 1.1 → 1.2
 
**1.2** brings four changes:
 
- **Swipe up to search:** Opt-in, under **swipe up** in settings. Swipe up on the home screen, type part of an app's name, and it opens as soon as only one app matches. Matching is fuzzy.
- **System wallpaper:** A new `system` mode in the wallpaper picker. Slate shows the wallpaper Android already has and never writes over it.
- **Group drag:** In freescreen edit mode, drag any icon in a multi-selection and the whole selection moves with it, keeping its arrangement. The group stops as one when its outermost icon reaches a screen edge, and the icon under your finger still snaps to guide lines.
- **Settings are opaque now:** The settings sheet is an opaque rounded card instead of drawing straight over the wallpaper.


## 1.0.1 → 1.1
 
**1.1** is a quality-of-life bundle. Four features, two of were feature requests from people actually using Slate:
 
- **Search when adding apps:** The picker has a search bar now.
- **Guide patterns:** A new border halving icon in freescreen edit mode. Tap a region of the screen, it highlights, and two buttons cut it in half along either axis. 
Tap a half and halve it again to quarter it. And so on. Regions stop offering to split once the halves would fall under 56dp.
- **Multi-select:** In freescreen edit mode, drag a box across empty canvas to select icons, the way you're probably used to on Windows or KDE Plasma. Selected icons get an outline. 
The Tune button then applies to the selection instead of to everything. Empty selection still means all apps, so blanket-set is unchanged.
- **Home app switching:** Settings gains a **home app** section that names whichever launcher currently has the role and offers a shortcut straight to the system screen that reassigns it. 
This is a shortcut and not a switch, the button only appears when there is something to switch to.


## 1.0 → 1.0.1

**1.0.1** is the first bugfix release after landing on F-Droid, no new features:
 
- **Second drag works:** In freescreen, the second and every later drag of an icon moved it only on release. 
- **Drag is edit-only:** Freescreen icons no longer move in normal mode, matching list mode and the toolbar description.
- **Snap math lives once:** The per-axis guide snapping (stick, slide, break free) that was duplicated for X and Y is a single `AxisSnap` class.
- **Image wallpaper updates every time:** Picking a second image wrote over the same `wallpaper.webp`, so the stored path never changed and the in-window wallpaper only reloaded on restart. Each pick now gets a unique filename and unused files are pruned on save and on dismiss. Cancelling the picker after choosing an image no longer destroys the wallpaper you had.
- **Icons rasterize on demand:** Every installed app was rendered to a 96dp bitmap at load, ~330KB each on a 3x screen, whether or not it was on the home screen. `AppInfo` now keeps the `Drawable` and renders bitmaps at the size actually requested, once per size. The picker draws at 32dp, home icons at their own size.
- **Settings open without decoding:** The settings sheet and wallpaper picker decoded the full wallpaper image on the main thread during composition. Both now reuse the bitmap MainActivity already holds via `LocalWallpaperImage`. Icon pack discovery moved off the main thread as well.


## 0.9 → 1.0 

**Full Release** is here, besides preparing this project F-Droid, signing the release, and portrait locking there is **no other functional change from 0.9**

## 0.8.0 → 0.9

**0.9** is the pre-release version that should be ready for F-Droid, I fixed a couple bugs from actually daily-driving slate, more fixes might come.

- **Guide lines are now finger-friendly:** wider edge zones
- **Icons with wide labels now snap correctly:** to their true visual center onto guide lines
- Fixed edits from the per-app dialog occasionally not applying
- **Faster cold start:** app icons rasterize in parallel

## 0.7.6 → 0.8.0
 
**0.8.0** is the production-readiness release
 
- **Work profile support:** App loading migrated from `PackageManager.queryIntentActivities` to the `LauncherApps` API, so apps in managed profiles (Shelter, Island) now show up, badged with the system work indicator. 
- **Profile-aware launching:** Apps launch and open their App Info page via `LauncherApps` with the correct user handle, so work apps launch into the work profile.
- **Live profile events:** Package change tracking migrated from broadcasts to `LauncherApps.Callback`, which also fires for work-profile installs/removals and profile availability (freeze/unfreeze).
- **Set as default launcher:** Settings now has a "default launcher" section using `RoleManager.createRequestRoleIntent(ROLE_HOME)`.
- **F-Droid metadata:** Fastlane structure added (`fastlane/metadata/android/en-US/`) with title, short/full descriptions, and per-versionCode changelogs. Screenshots go in `images/phoneScreenshots/`.
- Known limitation, deliberately deferred: swipe-down-for-notification-shade. There is no public API for it, peers use the hidden `expandNotificationsPanel` via reflection. 

## 0.7.5 → 0.7.6
 
**0.7.6** features a lot of fixes:
 
- **Home button resets state:** The manifest declared `singleTask` but nothing handled the re-delivered intent, so pressing home while adding, editing, or sitting in settings left you exactly where you were.
- **Back closes things:** A single BackHandler turns off the topmost layer per press: wallpaper picker → blanket-set → edit dialog → settings → active mode. On the bare home screen back deliberately does nothing.
- **Long-press → App Info:** Long-press any home screen icon (normal mode, both layouts) to open the system App Info sheet for uninstall, force stop, and permissions.
- **48dp touch targets:** Toolbar buttons and dialog close buttons grew from 40/36/32dp to the Android accessibility minimum of 48dp. 
- **One state owner:** The five scattered overlay/mode flags in AppDrawerScreen moved into `HomeUiState`, which owns exactly two transitions: `dismissTopmost()` (back) and `reset()` (home). The overlay layer order is now written down in one place instead of implied across a 280-line composable.
- **Loader/actions split:** `launchApp` moved out of AppLoader into a new `AppActions.kt` next to `openAppInfo`. AppLoader lists apps; AppActions acts on them.

## 0.7.4 → 0.7.5
 
**0.7.5** fixes toolbar visibility on mid-brightness warm wallpapers (the dark-on-brown bug):
 
- **Perceptual luminance:** Light/dark foreground was decided by Rec. 601 luma computed on gamma-encoded sRGB with a 0.5 cutoff, which overestimates the brightness of mid-tone warm colors and flipped browns/tans to dark text too early. The decision now uses WCAG relative luminance (linearized sRGB, Rec. 709 weights) with the flip point at Y = 0.27.
- **One contrast module:** The light-vs-dark decision, the text color constants, and the luminance math now live in a single `Contrast.kt`, shared by the edge sampler and the solid/gradient config path. Previously the same threshold logic and constants were duplicated in two files and could drift apart.
- **Cheap per-pixel math:** Image-edge sampling linearizes pixels through a 256-entry lookup table, so the more correct math costs a table read per channel instead of three pow() calls per pixel.

## 0.7.3.1 → 0.7.4
 
**0.7.4** brings no new features, the launcher just behaves like it should on real devices with real app counts.
 
- **No more per-frame icon rendering:** Icons are rasterized exactly once when the app list loads, instead of allocating and redrawing a fresh bitmap on every recomposition.
- **Cold start off the main thread:** Querying installed apps, loading their icons, parsing icon pack appfilter.xml, and decoding the image wallpaper all moved to a background thread. The UI no longer freezes on launch while PackageManager churns through 200 apps.
- **Live app list:** Slate now listens for package install/update/removal broadcasts.
- **Ghost entry pruning:** Uninstalling an app that was on your home screen now removes its stored entry instead of leaving invisible stale data in DataStore forever.
- **Debug logging removed:** Leftover development logs stripped from the mode-switching path.
- **Housekeeping:** versionCode now increments per release (required for F-Droid), and editor/LSP cache files are no longer tracked in git.

## 0.7.2 → 0.7.3
 
**0.7.3** makes the system surfaces match Slate's wallpaper:
 
- **Consistent Oveview:** Saving a wallpaper now also writes it to the real system wallpaper, so those surfaces match the home screen.
- **Same pixels everywhere:** The system wallpaper is rendered from the very same config with the same gradient direction and the same image center-crop, so it is pixel-identical to what Slate paints.
- **Home only, lock untouched:** Only the system (home/recents) wallpaper is set, your lock-screen wallpaper is left alone. (only so far)
- **Shared gradient math:** Gradient direction now lives in one helper used by both the in-window background and the system-wallpaper renderer, so they can't drift apart.
- **Fails safe:** If a locked-down ROM or work profile refuses the wallpaper write, Slate keeps its painted home background and simply skips the system update instead of crashing.

## 0.7.1  → 0.7.2

**0.7.2** extends auto-contrast to the system bars and frees the toolbar title:

- **System bar adaptation:** The status bar and navigation bar icons now follow the same wallpaper-aware contrast logic as the toolbar.
- **Edge-anchored:** The status bar always samples the top of the screen and the navigation bar the bottom, regardless of where the toolbar is snapped, since the system bars stay fixed to those edges.
- **Shared resolver:** Toolbar text and system bar icons now derive from one edge-color resolver, so they can't disagree.
- **Customizable title:** The toolbar title is no longer hardcoded to "slate" as it used to be. Set your own text in settings under "title," or leave it empty to hide the title entirely.

## 0.7.0 → 0.7.1
 
**0.7.1** fixes toolbar text contrast on image wallpapers:
 
- **Position-aware image sampling:** The toolbar now samples a thin pixel strip from the actual bitmap region behind it instead of relying on the whole-image dominant color.
- **Center-crop aware:** The sampling replicates the exact center-crop transform used for rendering, so the sampled region matches what's actually displayed at the toolbar edge.
- **Graceful fallback:** Falls back to the existing dominant color logic if the bitmap isn't loaded yet or the screen hasn't laid out.

## 0.6.1 → 0.7.0
 
**0.7.0** fixes toolbar text visibility on gradients:
 
- **Position-aware toolbar contrast:** The toolbar now samples the gradient color at its actual screen edge instead of averaging the two gradient stops.
- **All directions covered:** Works for all 8 gradient directions and all 4 toolbar positions, including diagonals (projects the edge midpoint onto the gradient axis).
- **No effect on content text:** App labels, guide lines, and other scattered elements still use the midpoint average, which remains the best single-color guess for content spread across the screen.

## 0.6 → 0.6.1
 
**0.6.1** adds icon rotation:
 
- **Icon rotation:** Rotate any icon from -360° to 360° via a continuous slider. Works in both freescreen and list modes.
- **Per-app rotation:** In edit mode, tap any app to set its rotation individually.
- **Blanket-set rotation:** The blanket-edit dialog includes rotation, so you can set all icons to the same angle at once.
- **Shape-aware rotation:** The icon shape (hexagon, octagon, etc.) rotates together with the icon as a single unit.
- **Zero snapping disruption:** Rotation is purely visual (graphicsLayer). Drag positioning, guideline snapping, and touch targets remain unaffected.

## 0.5.2 → 0.6
 
**0.6** adds icon pack support:
 
- **Icon packs:** Slate discovers installed icon packs and lists them in settings under "icon pack." Select one and all home screen icons update immediately. Apps the pack doesn't cover keep their system icon.
- **Three-source parsing:** Reads `appfilter.xml` from `res/xml/`, `res/raw/`, or `assets/`, that covers all major pack formats.
- **Density-correct icon rendering:** Icons are now rasterized at the correct physical pixel count instead of using the dp value as pixels. Fixes blurry icons on high-density screens.
- **Manifest queries:** Added intent queries for the 5 standard icon pack actions so discovery works under Android 11+ package visibility restrictions.

## 0.5.1 → 0.5.2
 
**0.5.2** adds icon shape customization:
 
- **Icon shapes:** Five clipping shapes for app icons: round (default), square, squircle, hexagon, and octagon.
- **Per-app shape:** In edit mode, tap any app and pick a shape in its settings dialog. Works in both freescreen and list modes.
- **Blanket-set shape:** The bulk-edit dialog now includes the shape picker, so you can set all icons to the same shape at once.
- **Unmasked icon rendering:** Adaptive icon drawables are now rendered without the system's circular mask, so square and squircle shapes display correctly instead of clipping an already-circular bitmap.
- **Position-stable resizing:** Changing an icon's size in the edit dialog or via blanket-set now adjusts its stored position so the icon center stays in place relative to guide lines.
- **Fixed stale edit data:** The edit dialog now resolves app data live from DataStore instead of using a snapshot from tap time, preventing position corruption after drag-then-edit sequences.
- **Fixed stale snap math:** The drag gesture handler now recreates when icon size changes, so guideline snapping uses the correct center offset for the current size instead of the original.


## 0.5 → 0.5.1
 
**0.5.1** adds toolbar position snapping:
 
- **Toolbar position:** The toolbar can now sit on any edge of the screen. Set it in settings under "toolbar position."
- Top and bottom positions keep the familiar horizontal layout. Left and right switch to a vertical strip with the "slate" title rotated sideways.
- System bar insets adapt per position: status bar padding on top, navigation bar padding on bottom, both on sides.
- Settings panel now scrolls to accommodate the extra options.

## 0.4.1 → 0.5

**0.5** introduces guide lines for freescreen mode:

- **Guide lines:** In edit mode, swipe inward from the left, right, or bottom edge of the screen to pull out a guide line. Vertical guides come from the sides, horizontal from the bottom. Drag them wherever you want.
- **Snap-to-guide:** Drag an icon near a guide line and its center snaps onto it, constraining movement along the line. Drag perpendicular hard enough and it breaks free.
- **Intersection snapping:** Vertical and horizontal guides are tracked independently per axis, so when two guides cross, an icon snaps to both. You can break free from one axis while staying on the other.
- **Delete by returning:** Drag a guide line back to any screen edge to remove it.
- Guide lines are persisted in DataStore as JSON.

## 0.4.0 → 0.4.1

**0.4.1** adds image wallpapers:

- **Image wallpapers:** Pick any image from your device via the system file picker. The image is copied to internal storage as WebP (scaled down if oversized) so it loads fast and doesn't depend on the original file sticking around.
- **Palette color extraction:** On pick, `androidx.palette` analyzes the image and extracts a dominant color used for auto-contrast text, same as solid/gradient. Stored in the config.
- **Wallpaper picker:** Mode row now shows `solid | gradient | image`. Image mode shows a thumbnail preview and a pick/change button.
- Backward compatible.

## 0.3.2 → 0.4

**0.4.0** adds wallpaper support, the first visual customization beyond layout:

- **Solid color wallpapers:** Pick any color via hex input or RGB sliders. Defaults to the original black `#080808`.
- **Gradient wallpapers:** Toggle to gradient mode and configure two color stops independently. Choose from 8 directions via an arrow grid: cardinal and diagonal.
- **Auto-contrast text:** App labels, the toolbar title, and toolbar icons adapt between white and dark automatically based on the luminance of the wallpaper behind them.
- Wallpaper config is persisted in DataStore alongside the rest of launcher preferences. Existing installs default to solid `#080808`.

## 0.3.1 → 0.3.2

**0.3.2** adds drag-to-reorder in list mode:

- **Drag reordering:** In edit mode (pen icon), drag any app to rearrange it. Tap still opens the per-app settings dialog, drag moves it, same behavior as freescreen, constrained to one axis. Non-dragged items animate into place on swap.
- Scroll is disabled while in edit mode so drag gestures don't fight the list. Exit edit mode to scroll normally.

## 0.3 → 0.3.1

**0.3.1** adds in-app settings and bulk customization:

- **Settings panel:** Gear icon in the toolbar opens a settings sheet where you can switch between freescreen and list mode. Switching resets arrangements with a confirmation warning. List orientation is also adjustable here.
- **Blanket-set:** A Tune icon appears next to the pen in edit mode. Tap it to set icon size, text size, or show/hide labels for all apps at once.
- **Reorder arrows removed** from list mode. A better reordering solution is planned for a future update.

## 0.2 → 0.3

**0.3** expands list mode customization:

- **Vertical or horizontal list:** Setup now asks list users which direction they want. Horizontal mode lays out icon-on-top, label-below and scrolls left/right.
- **Per-app icon size in list mode:** The edit dialog (pen) now controls icon size (20–64dp) alongside text size. Freescreen and list icon sizes are independent.

## 0.1 → 0.2

**0.1** was me checking I could make a working launcher at all. It worked, so now I can experiment with my visions and opinions in **0.2+**

**0.2** is the first real move toward what Slate is supposed to be:

- **Freescreen mode option:** No grid or snapping. Drag any icon to any coordinate. Your home screen is a canvas. A blank **slate** even ;)
- **You curate what shows up.** Instead of dumping every installed app on screen, you add the ones you want. With a toolbar on the top that you can use to either add, edit, or delete apps from the drawer.
- **List mode still exists** for when you want ordered rows. Reorder with arrow buttons in edit mode, resize text per entry, toggle icons per entry. Might add dragging since it's for phones, so far arrows were convenient for a VM.
