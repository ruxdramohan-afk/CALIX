# CALIX

**CALIX** is a precision Android calculator & interactive EMI planning app crafted with Liquid Glass surfaces, Material 3 Expressive motion, and zero-delay tactile feedback.

## Highlights

- **Monochrome Geometric Identity**: Minimal monochrome CALIX emblem, custom adaptive & Android 13+ themed icons, and an Android 12+ monochrome splash screen.
- **6 Expressive Themes**:
  - **Liquid Glass**: Translucent frosted glass panels over GPU-cached ambient orbs.
  - **AMOLED Black**: Pure `#000000` high-contrast dark mode.
  - **Material**: Sculptural Material 3 tonal hierarchy with animated Expressive key & header icons.
  - **Pastel**: Soft dreamy palette with animated Expressive icons.
  - **Mono**: Strictly monochromatic architectural theme with animated Expressive icons.
  - **Dynamic**: Android 12+ wallpaper-derived dynamic color palette & ambient orbs.
- **Material 3 Expressive Animated Icons**: Geometric Canvas-drawn icons on `Material`, `Mono`, and `Pastel` themes that react with zero-recomposition spring motion on touch-down, plus animated header controls.
- **Engineered for 60 / 90 / 120Hz Fluidity**:
  - Frame-0 `ACTION_DOWN` touch illumination & independent native haptic feedback (`View.performHapticFeedback`).
  - Pre-composed `f(x)` scientific panel driven strictly in `layout` / `graphicsLayer` with constant main-key dimensions.
  - In-window spring-animated History & Settings sheets (`ExpressiveOverlaySheet`) eliminating `Dialog` window startup lag.
  - Single-pass pre-baked `ImageBitmap` ambient orbs paused during overlays.
- **Scientific, Memory & Smart History**:
  - `f(x)` scientific keypad (`sin`, `cos`, `tan`, inverse trig, `ln`, `log`, `exp`, `abs`, `√`, `x²`, `xʸ`, `π`, `e`, `x!`, `DEG`/`RAD`), smart parentheses, contextual `%`, persistent `MC`/`MR`/`M+`/`M−`.
  - Pull down anywhere on the display **or number pad** for History, tap an entry to insert only its numeric result into your active expression, or swipe to delete.
- **Interactive EMI Calculator**:
  - Reducing-balance formula with 0% interest support, interactive Principal vs. Interest donut chart, live sliders, `Years`/`Months` auto-conversion, collapsible yearly amortization, Reset, Copy, and Share.

## Download APK

Grab the signed release APK from [releases/Calix-release.apk](releases/Calix-release.apk) or the [Releases](../../releases) page.

## Build from Source

```bash
./gradlew testDebugUnitTest assembleDebug
```

For a signed, R8-minified release APK, provide signing credentials via environment variables (`CALIX_KEYSTORE_PATH`, `CALIX_KEYSTORE_PASS`, `CALIX_KEY_ALIAS`, `CALIX_KEY_PASS`) and run:

```bash
./gradlew clean assembleRelease
```

Output APK: `app/build/outputs/apk/release/app-release.apk`
