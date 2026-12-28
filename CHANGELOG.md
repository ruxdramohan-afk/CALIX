# Changelog

All notable changes to **PrismCalc** will be documented in this file.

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
