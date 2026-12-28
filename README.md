# PrismCalc

A Material 3 Expressive, liquid-glass Android calculator & EMI planning app built with Kotlin and Jetpack Compose.

## Features

- **Liquid Glass & 6 Themes**: *Liquid Glass*, *AMOLED Black*, *Material You*, *Pastel*, *Minimal*, and *Dynamic* (Android 12+ wallpaper colors) — all with Dark, Light, and System modes plus 7 accent color presets.
- **One-Handed Ergonomics**: Flexible display area on top keeps keypad, memory, and scientific controls comfortably in the lower thumb zone. Swipe left/right on the display to delete, and swipe or tap to switch between Calculator and EMI tabs.
- **Material Expressive Physics & Haptics**: Spring-based button scale and corner-radius morphing on press, paired with tiered vibration feedback (with a toggle in Settings).
- **Scientific Mode**: Collapsible `f(x)` keypad with `2nd` toggle (`sin`, `cos`, `tan`, `sin⁻¹`, `cos⁻¹`, `tan⁻¹`, `ln`, `log`, `exp`, `abs`, `√`, `x²`, `xʸ`, `π`, `e`, `x!`), smart parentheses, contextual percentage, and `DEG`/`RAD` switch.
- **Memory & History**: Persistent `MC`, `MR`, `M+`, `M−` memory register, copy/paste actions, and calculation history with tap-to-restore and swipe-to-delete.
- **Interactive EMI Calculator**: Standard reducing-balance formula with 0% interest support, interactive Principal vs. Interest donut chart, live sliders, preset chips, Years/Months auto-conversion, collapsible yearly amortization schedule, Reset, Copy, and Share.

## Download APK

Grab the latest installable debug APK from the [Releases](../../releases) page.

## Build from Source

```bash
./gradlew testDebugUnitTest assembleDebug
```

Output APK: `app/build/outputs/apk/debug/app-debug.apk`
