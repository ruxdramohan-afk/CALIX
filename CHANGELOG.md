# Changelog

All notable changes to **CALIX** (formerly PrismCalc) will be documented in this file.

## [2.1.0] - 2026-12-30

### Major Feature Release — Smart History, Live Preview Toggle, Undo/Redo, EMI Pro, Calculation Sharing, Scientific Expansion & Dynamic Theme Redesign
- **Smart History (`HistorySheet.kt`, `PreferencesStore.kt`)**:
  - Added live search across expressions, calculated results, and timestamps (`filterHistoryEntries`).
  - Added persistent favourite starring (`HistoryEntry.isFavorite`) with a dedicated `Starred (★)` filter chip, one-tap result copy, visual card/text sharing, and non-destructive result insertion.
- **Optional Live Expression Preview (`SettingsSheet.kt`, `PreferencesStore.kt`, `MainScreen.kt`)**:
  - Added a persistent **Live Expression Preview** toggle (`livePreviewEnabled`) under Settings so users can show or hide real-time auto-calculated previews while typing.
- **Undo & Redo (`MainScreen.kt`)**:
  - Added up to 60-step expression/result state snapshots (`CalcSnapshot`) with responsive `Undo` and `Redo` header controls to recover accidentally deleted digits or restore prior expressions.
- **EMI Pro (`EmiCalculator.kt`, `EmiScreen.kt`)**:
  - Added `Calculator | Prepay | Compare` modes in the EMI tab.
  - Added `Yearly | Monthly` paginated amortization breakdown (`MonthAmortization`).
  - Added **Early Repayment Simulator** (`calculatePrepayment`) supporting extra monthly payments + one-time lump-sum prepayments with exact months saved, interest saved, and shareable summary (`buildPrepaymentShareText`).
  - Added side-by-side **Loan Comparison** (`CompareLoansContent`) with EMI delta, interest delta, total repayment delta, and quick `Copy A → B` action.
- **Calculation Sharing (`CalculationShare.kt`, `AndroidManifest.xml`, `file_paths.xml`)**:
  - Added `ShareCalculationSheet` allowing users to share any calculation or Smart History entry either as clean formatted text or as a rendered themed `1080×680` PNG card image via `FileProvider`.
- **Scientific Mode Upgrades (`CalculatorEngine.kt`, `MainScreen.kt`)**:
  - Added direct header `DEG` / `RAD` toggle badge in scientific mode and upgraded the `2nd` 6×2 keypad with inverse trig (`sin⁻¹`, `cos⁻¹`, `tan⁻¹`), `eˣ`, `10ˣ`, cube root (`³√`), `x³`, reciprocal (`1/x`), `|x|`, binary log (`log₂`), and modulo (`mod`), alongside `sinh`/`cosh`/`tanh` parser support and existing `π`, `e`, `x!`, `ln`, and `log`.
- **Dynamic Theme Redesign (`Theme.kt`)**:
  - Redesigned `AppThemeStyle.DYNAMIC` to align cleanly with Google's Material You wallpaper palette (`dynamicDarkColorScheme`/`dynamicLightColorScheme`), replacing heavy borders, glare sheen, and ambient background orbs with flat capsule keys (`36.dp`), distinct tonal roles, and WCAG AA contrast safeguards across Light and Dark modes.

### Versioning
- Bumped `versionCode` to `10` and `versionName` to `2.1.0`.

## [2.0.2] - 2026-12-30

### Responsiveness, Swipe Navigation & Material 3 Redesign
- **Effortless Calculator <-> EMI Swipe (`MainScreen.kt`)**: Configured `HorizontalPager` with `PagerDefaults.flingBehavior(snapPositionalThreshold = 0.16f, snapAnimationSpec = AppMotion.pagerSnapSpring())` and removed horizontal drag consumption from `GlassDisplayPanel` so horizontal swipes work immediately across the entire screen with minimal drag resistance while preserving vertical pull-down-to-History on both display and keypad.
- **Zero-Wait Interruptible UI & Touch Handling (`ExpressiveOverlaySheet.kt`, `MainScreen.kt`, `Motion.kt`)**:
  - Updated `ExpressiveOverlaySheet` to emit `onDismiss()` synchronously on scrim tap, Back, handle flick, or history selection and drop scrim/sheet pointer filters immediately (`visible == false`), eliminating the ~900ms post-dismiss input freeze while remaining smoothly retargetable mid-transition.
  - Added pixel-thresholded `pagerSnapSpring()` (`visibilityThreshold = 1f`) so `HorizontalPager` never keeps `isScrollInProgress` alive during an invisible sub-pixel tail, paired with `PointerEventPass.Initial` tap/drag tracking in `ExpressiveCalcButton` and `SciKeyButton` so rapid taps never drop during ongoing animations.
  - Cancelled stale `tabScrollJob` animations immediately on repeated tab switches.
- **Redesigned Material Theme (`Theme.kt`)**: Replaced bevel borders, gradient mud, and sheen overlays with a clean, flat, shadow-free Material 3 Expressive tonal palette inspired by Google Calculator (`keyBorderWidth = 0.dp`, `panelBorderWidth = 0.dp`, `sheenAlpha = 0f`, full `36.dp` pill keys, dedicated `AC` tertiary accent key, and solid `SolidColor` draw fast-paths in both Dark and Light modes).

### Versioning
- Bumped `versionCode` to `9` and `versionName` to `2.0.2`.

## [2.0.1] - 2026-12-30

### Light & Dark Color Optimization
- **Eliminated Light Mode Display & Key Whitewash**: Removed hardcoded `30%` white display sheen and `24%` white button sheen glazes that washed light-mode panels out to near-`#FFFFFF`; replaced with `CalculatorPalette.sheenAlpha` (`0.05f–0.06f` subtle highlight for translucent Liquid Glass, Pastel, and Dynamic light themes; `0f` crisp matte for Mono, Material, and AMOLED daylight).
- **Grounded Daylight Canvas & Display Contrast (`Theme.kt`)**: Rebalanced light-mode backgrounds, frosted display panels, number/function/operator keys, and segmented pills across all 6 themes (**Liquid Glass**, **AMOLED Black Daylight**, **Material**, **Pastel**, **Mono**, and **Dynamic**) so display figures and keys stand out clearly without eye glare.
- **Tuned Dynamic & Dark Mode Readability**: Grounded `Dynamic` light wallpaper schemes via `surfaceDim`/`outlineVariant` blending and added automatic WCAG `ensureInkContrast` and `contrastContent()` ratio guards (`>= 4.5:1` across all 84 theme × mode × accent combinations, verified by `ThemeContrastTest`).
- **Crisper Chrome & Micro-Controls**: Improved contrast of the display pull-down handle bar, `"Pull down for history"` hint, disabled `MC`/`MR` chips, Copy/Paste pills, overlay sheet borders/scrims, History delete icon, and dark/light `AccentPreset` swatches.

### Versioning
- Bumped `versionCode` to `8` and `versionName` to `2.0.1`.

## [2.0.0] - 2026-12-30

### Rebrand to CALIX
- Renamed app across launcher (`CALIX`), Android 12+ splash screen (`Theme.Calix` + `ic_splash_calix`), Settings, new **About CALIX** card (with monochrome geometric emblem & gesture guide), EMI share text, Gradle metadata (`com.calix.calculator`), README, and GitHub repository (`CALIX`).
- Replaced the launcher & density mipmap icons with a minimal, monochrome geometric calculator emblem (`+`, `−`, `×`, solid `=` tile) plus Android 13+ monochrome themed icon support.

### Material 3 Expressive Icons & Mono Refinement
- Added `ExpressiveIcons.kt` with zero-recomposition `Canvas` animated key glyphs (`+`, `−`, `×`, `÷`, `=`, `%`, `( )`, `⌫`) and animated header controls (`AnimatedHistoryClockIcon`, `AnimatedSettingsTuneIcon`) active on **Material**, **Mono**, and **Pastel** themes.
- Upgraded **Mono** (`MINIMAL`) to a strictly monochromatic grayscale palette in both dark and light modes, and hid custom chromatic accent chips for Mono, Pastel, and wallpaper-driven Dynamic.

### Deep Performance & Frame-Pacing Audit
- **Theme Engine (`Theme.kt`)**: Removed per-frame `LocalCalcPalette` mutations; `palette` updates strictly once per theme switch while root background crossfades smoothly in `drawBehind`. Memoized `dynamicDarkColorScheme`/`dynamicLightColorScheme` and marked `AppPreferences`, `HistoryEntry`, `EmiResult`, and `YearAmortization` `@Immutable`.
- **Zero-Recomposition `f(x)` Scientific Mode**: Kept main button heights constant and pre-composed the `f(x)` panel and `DEG/RAD` chip driven via a single `Animatable` inside `.layout` / `.graphicsLayer` — 0 main-key re-measures or `drawWithCache` invalidations on first or repeat taps.
- **Zero-Recomposition Rapid Tapping**: Stabilized `onKeyDown` / `onKeyTap` callbacks on `ExpressiveCalcButton` and removed overlapping `AnimatedContent` text teardown during digit typing.
- **In-Window Overlay Sheets (`ExpressiveOverlaySheet`)**: Replaced `ModalBottomSheet` (separate `Dialog` window startup lag) with an in-window spring-animated sheet with swipe-to-dismiss and `BackHandler`, plus paused aurora background orbs while sheets are open.
- **EMI Precision & Release Build**: Fixed `Float` truncation on large EMI values, enabled R8 minification & resource shrinking (`isMinifyEnabled = true`, `isShrinkResources = true`), and added Compose Compiler metrics verification.

### Versioning
- Bumped `versionCode` to `7` and `versionName` to `2.0.0`.

## [1.4.1] - 2026-12-29

### Performance & Anti-Jitter
- **Eliminated 33-Way Theme Recomposition Storm**: Switched `LocalCalcPalette` from `staticCompositionLocalOf` to `compositionLocalOf` and reduced animated theme state from 33 properties (including layout-thrashing corner radii) down to 3 core surface/accent colors (`background`, `accent`, `sheetBackground`) with memoized `ColorScheme`.
- **20x Lighter Aurora GPU Pipeline**: Replaced 3 full-screen radial gradient shader layers in `LiquidAmbientBackground` with pre-baked `160x160` `ImageBitmap` orbs drawn in a single `Canvas` pass, eliminating 3x full-screen overdraw.
- **Unified `f(x)` Scientific Panel Spring**: Drove both scientific panel reveal and `buttonMaxHeight` from a single `sciProgress` spring, eliminating fighting spring oscillations/jitter on toggle.
- **Zero-Allocation Touch Dragging**: Eliminated per-frame coroutine allocations during keypad pull-down (`graphicsLayer` snapshot `Float`) and eliminated `GlassDisplayPanel` recompositions during drag moves.
- **EMI Slider & Formatter Optimization**: Deferred 360-month amortization schedule calculation until the yearly breakdown is expanded and cached `NumberFormat` instances per locale via `ThreadLocal`.
- **Settings Swatch Memoization**: Memoized `ThemeStyleCard` swatch gradients via `remember(style)`.

### Versioning
- Bumped `versionCode` to `6` and `versionName` to `1.4.1`.

## [1.4.0] - 2026-12-29

### Fixed
- **`f(x)` Scientific Panel Initial Lag**: Replaced lazy `AnimatedVisibility` mounting with a pre-composed scientific panel animated solely via `layout` height and `graphicsLayer` alpha/translation (`sciReveal`). All 12 scientific buttons are warm from launch so the very first tap on `f(x)` is as fluid as subsequent taps.
- **Dynamic vs. Material You Theme Separation**: Restricted Android 12+ `dynamicDarkColorScheme`/`dynamicLightColorScheme` strictly to `DYNAMIC` (wallpaper-derived + ambient aurora orbs). Gave `MATERIAL_YOU` its own dedicated sculptural Material 3 Expressive tonal palette (zero orbs, distinct indigo/lavender-slate surfaces) with full custom accent color support across both light and dark modes.
- **Accent Chip Hiding/Showing Stutter**: Replaced two competing `AnimatedVisibility` (`expandVertically`/`shrinkVertically`) blocks in `SettingsSheet` with an isolated, fixed-height (`52.dp`) `Crossfade` `AccentColorSlot` composable—eliminating layout jumps and stutter when switching themes.

### Improved
- **Pull-Down-to-Open-History on Number Pad**: Extended the downward pull-to-History gesture across the entire calculator keypad using `PointerEventPass.Initial` arbitration:
  - Normal taps, rapid consecutive presses, and `ACTION_DOWN` haptics/illumination remain unaffected.
  - Horizontal drags yield immediately to `HorizontalPager` (swipe-to-switch-EMI).
  - Deliberate downward pulls past touch slop cleanly cancel the underlying key tap, apply rubber-band spring feedback, and open History smoothly.
  - Preserves the existing display-panel pull-down and horizontal swipe-to-delete gestures.

### Versioning
- Bumped `versionCode` to `5` and `versionName` to `1.4.0`.

## [1.3.0] - 2026-12-28

### Fixed
- **Instant Button Press Illumination**: Removed the 100ms Compose `TapIndicationDelay` caused by `collectIsPressedAsState()` inside `clickable`. `ExpressiveCalcButton` and `SciKeyButton` now use `awaitEachGesture` + `awaitFirstDown` to fire haptic feedback and snap illumination glow to 100% on frame 0 (`ACTION_DOWN`), smoothly releasing with `AppMotion.tactileSpring()` and a 210ms glow tail even during ultra-rapid taps. Preserved TalkBack accessibility via explicit `Role.Button` and `onClick` semantics.

### Improved
- **Light-Mode Theme Balancing** (dark modes untouched):
  - **Pastel Light**: Deeper blush-lavender background (`#F3DDE9`), frosted rose-pearl display, richer lavender function keys, berry-blush operators, emerald-mint equals, and higher-contrast plum text.
  - **Minimal Light**: Balanced architectural cool-stone tones (`#E6E9EE` bg, `#F2F4F7` display, distinct `#D5DBE5` function & `#CBD3E0` operator keys) with zero washed-out pure white glare.
  - **Material You Light**: Switched dynamic background from pure-white `surfaceContainerLowest` to soft tonal `surfaceContainerLow`.

### Added
- **3 Subtle Easter Eggs** (non-intrusive, zero impact on normal math or accessibility):
  - **Secret Results**: Evaluating `42`, `777`, `1337`, or `314159` reveals a playful toast message while preserving exact results & history.
  - **Spectrum Pulse**: Tap the calculator display 7 times rapidly to trigger a prismatic glass shimmer pulse.
  - **Aurora Boost**: Swipe upward on the display panel to toggle energized, faster-drifting aurora orbs.

### Versioning
- Bumped `versionCode` to `4` and `versionName` to `1.3.0`.

## [1.2.0] - 2026-12-28

### Fixed
- **History Delete Icon & Swipe-to-Delete**: Replaced the clipped `28.dp` `IconButton` with a properly sized `40.dp` circular delete button, restricted `SwipeToDismissBox` background icon to appear only while actively dragging, and disabled accidental left-to-right dismiss.
- **History Timestamps**: Fixed timestamp formatting to display exact, accurate local date/time (`Today, 3:42 PM`, `Yesterday, 3:42 PM`, `28 Dec, 3:42 PM`).
- **History Persistence Resilience**: Hardened `PreferencesStore.loadHistory()` to skip any single malformed entry instead of dropping the whole history list on restart.
- **Smart History Insertion**: Tapping a history entry now inserts **only** its numeric result into the active expression (e.g., `250+` + `750` → `250+750` with live preview `= 1000`), automatically wrapping negative results in parentheses after operators (`250+(-50)`).
- **Rapid-Tap Haptic Feedback**: Switched from throttled `Vibrator.vibrate()` on `onClick` (`ACTION_UP`) to native, zero-latency `View.performHapticFeedback()` (`KEYBOARD_PRESS`, `CLOCK_TICK`, `CONFIRM` with `FLAG_IGNORE_VIEW_SETTING`) triggered immediately on `PressInteraction.Press` (`ACTION_DOWN`).
- **Accent Color Chip Clipping**: Fixed selected accent chip scaling outside its scroll container bounds by keeping every chip inside a fixed `48.dp` slot and animating the inner swatch/selection ring cleanly inside.

### Improved
- **Material You Theme Redesign**: Connected `MATERIAL_YOU` directly to Android 12+ `dynamicScheme` tonal hierarchy (`surfaceContainerLowest/High`, `secondaryContainer`, `tertiaryContainer`, `primary`) with subtle glass-like rim depth and clear Operator/Equals differentiation (plus a cohesive tonal fallback on Android < 12).
- **Light Mode Refinement**: Reduced harsh pure-white glare in Liquid Glass Light Mode with softer slate-blue frosted surfaces, balanced borders, and stronger accessible text contrast.
- **Conditional Accent Settings**: Custom accent color picker now smoothly hides for wallpaper-derived themes (*Dynamic* & *Material You* on Android 12+) and the fixed *Pastel* palette, displaying a clear status note while preserving the user's saved accent preference.
- **Pull-Down-to-Open-History Gesture**: Added a subtle drag handle cue at the top of the display panel with rubber-band spring feedback and smart axis locking so vertical pull-down opens History without conflicting with horizontal swipe-to-delete.

### Versioning
- Bumped `versionCode` to `3` and `versionName` to `1.2.0`.

## [1.1.0] - 2026-12-28

### Performance & Refresh Rate
- Added smart display refresh-rate negotiation in `MainActivity` to request the highest supported refresh rate (e.g., 90Hz / 120Hz) matching the device's active physical resolution without forcing unsupported modes.
- Rewrote `LiquidAmbientBackground` to cache radial gradients once via `drawWithCache` and animate solely through `graphicsLayer` translations, eliminating per-frame Compose recompositions and `Brush` allocations.
- Refactored `ExpressiveCalcButton` and `GlassDisplayPanel` to cache glass gradients and rim strokes inside `drawWithCache` and animate press glow via GPU `graphicsLayer` alpha.
- Memoized calculator preview evaluation and EMI amortization calculations cleanly to avoid redundant main-thread work.

### Fluid Motion & Liquid Glass Polish
- Introduced centralized Material 3 Expressive spring tokens in `AppMotion` (`tactileSpring`, `spatialSpring`, `expressiveSpring`, `dpSpring`, `colorTransition`, `quickFade`).
- Added smooth animated color and corner-radius morphing across all 6 themes, light/dark modes, and accent presets in `LiquidGlassCalculatorTheme`.
- Upgraded the header switcher to a real-time sliding capsule indicator tracking `HorizontalPager` scroll offset.
- Added coordinated layered depth scaling on the main canvas when opening History or Settings sheets.
- Animated calculator result transitions, live preview visibility, memory badge transitions, and added a subtle liquid-glass shimmer sweep when evaluating (`=`).
- Animated rolling EMI headline, total interest, total repayment, and spring-interpolated donut chart segment strokes.
- Added `animateItem()` placement transitions for History entries and tactile spring feedback on header and utility buttons.
- Synced system status and navigation bar icon contrast dynamically with the active light/dark theme.

### Versioning
- Bumped `versionCode` to `2` and `versionName` to `1.1.0`.

## [1.0.0] - 2026-12-28

### Added
- Rebranded app to **PrismCalc** with a custom frosted liquid-glass adaptive launcher icon (plus Android 13+ monochrome themed icon).
- Upgraded Calculator engine with full recursive-descent parser supporting parentheses, implicit multiplication, contextual percentages, powers, factorials, scientific functions (`sin`, `cos`, `tan`, `asin`, `acos`, `atan`, `ln`, `log`, `exp`, `abs`, `√`), constants (`π`, `e`), and `DEG`/`RAD` modes.
- One-handed ergonomic layout with swipe-to-delete on the display panel, copy/paste buttons, persistent memory register (`MC`, `MR`, `M+`, `M−`), and swipeable Calculator / EMI tabs.
- 6 customizable themes (*Liquid Glass*, *AMOLED Black*, *Material You*, *Pastel*, *Minimal*, *Dynamic*), Dark/Light/System modes, 7 accent colors, and persistent `SharedPreferences` storage.
- Tiered haptic feedback helper with vibration toggle in Settings.
- Dedicated interactive **EMI Calculator** with reducing-balance formula, zero-interest handling, interactive Principal vs. Interest donut chart, live sliders, preset chips, Years/Months toggle, yearly amortization breakdown, Reset, Copy, and Share.
- Persistent calculation history sheet with tap-to-restore, swipe-to-delete, and clear all.
- Unit test suite covering arithmetic, scientific mode, parentheses, percentages, and EMI calculations.
