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
  - **Dynamic**: Clean Google Material You wallpaper-derived tonal palette (`dynamicDarkColorScheme` / `dynamicLightColorScheme`) with flat capsule keys, zero shadows, and balanced daylight/dark contrast.
- **Material 3 Expressive Animated Icons**: Geometric Canvas-drawn icons on `Material`, `Mono`, `Pastel`, and `Dynamic` themes that react with zero-recomposition spring motion on touch-down, plus animated header controls.
- **Engineered for 60 / 90 / 120Hz Fluidity**:
  - Frame-0 `ACTION_DOWN` touch illumination & independent native haptic feedback (`View.performHapticFeedback`).
  - Pre-composed `f(x)` scientific panel driven strictly in `layout` / `graphicsLayer` with constant main-key dimensions.
  - In-window spring-animated History & Settings sheets (`ExpressiveOverlaySheet`) eliminating `Dialog` window startup lag.
  - Single-pass pre-baked `ImageBitmap` ambient orbs paused during overlays.
- **Scientific, Undo/Redo, Sharing & Smart History**:
  - `f(x)` scientific keypad with `DEG`/`RAD` toggle, `sin`/`cos`/`tan`, inverse trig, `ln`, `log`, `log₂`, `eˣ`, `10ˣ`, `³√`, `x³`, `1/x`, `|x|`, `mod`, `√`, `x²`, `xʸ`, `π`, `e`, `x!`, smart parentheses, contextual `%`, persistent `MC`/`MR`/`M+`/`M−`, plus **Undo/Redo** and optional **Live Expression Preview**.
  - **Smart History**: Search calculations, star favourites (`★`), copy results, share as formatted text or a themed PNG card image, tap to insert only the numeric result into your active expression, or swipe to delete.
- **EMI Pro**:
  - Reducing-balance formula with 0% interest support, interactive Principal vs. Interest donut chart, live sliders, `Years`/`Months` auto-conversion, collapsible **Yearly & Monthly** amortization schedules, **Early Repayment (Prepayment) Savings Simulator**, side-by-side **Loan A vs Loan B Comparison**, Reset, Copy, and Share.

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
