# Weather Animation - CMP

A weather animation component ported from the Android original [fengivy/Weather](https://github.com/fengivy/Weather) to Compose Multiplatform.

The original was a custom View that drew a small sun animation using Canvas. This project rewrites it in Compose Multiplatform so it can run on multiple platforms.

## Effect

Animation sequence: Ring expands → Arc unfolds → Sun appears → Halo rotates → Clouds appear → Shadow

Tap to replay.

## Supported Platforms

| Platform | Status | Notes |
|----------|--------|-------|
| Android | ✅ Working | |
| iOS | ⚠️ Theoretically available | Not tested on real device; feedback welcome |
| Web (JS/Wasm) | ✅ Working | |
| Desktop (JVM) | ✅ JAR only | Currently only compiles to JAR; no native window |
| Desktop (Native) | 🚧 Not supported yet | Native not supported for now |

For Desktop, a WinUI implementation is planned later, so only the JAR version is provided for now.

## Build & Run

```bash
# Android
./gradlew :androidApp:assembleDebug

# Web
./gradlew :webApp:jsBrowserDevelopmentRun

# Desktop (JAR)
./gradlew :desktopApp:run

# iOS
# Open the iosApp directory in Xcode and run
```

## Project Structure

```
shared/          # Shared code; core animation logic lives here
├── src/commonMain/kotlin/github/animation/weather/
│   ├── WeatherView.kt           # Main Composable
│   ├── WeatherAnimController.kt # Animation controller
│   ├── WeatherDrawFunctions.kt  # Drawing functions
│   ├── WeatherAnimState.kt      # State definitions
│   └── CircleInfo.kt            # Cloud data class

androidApp/      # Android app
iosApp/          # iOS app
webApp/          # Web app
desktopApp/      # Desktop app
```

## Changes from the Original

The original used Android's `Canvas` + `ValueAnimator`; this version uses Compose's `DrawScope` + `Animatable`.

Main changes:
- `Canvas.onDraw()` → `DrawScope` extension functions
- `ValueAnimator` → `Animatable` + coroutines
- `Handler.postDelayed()` → `delay()`
- `Paint` → DrawScope parameters directly
- `LinearGradient` → `Brush.linearGradient()`

The easing curve replicates the cosine formula of Android's `AccelerateDecelerateInterpolator` rather than Compose's built-in `FastOutSlowInEasing`, so the effect is closer to the original.

## Looking for Maintainers

This project is currently maintained by me alone with limited time. If you are interested in Compose Multiplatform or animation development, your help is welcome.

Help is especially needed in these areas:
- Real-device testing and adaptation for iOS
- Native window implementation for Desktop
- Performance optimization
- More weather animation effects

## Acknowledgements

- Original animation: [fengivy/Weather](https://github.com/fengivy/Weather)

## License

MIT License
