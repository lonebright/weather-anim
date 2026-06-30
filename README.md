# Weather Animation - CMP

一个天气动画组件，从 [fengivy/Weather](https://github.com/fengivy/Weather) 的 Android 原版移植到 Compose Multiplatform。

原版是一个自定义 View，用 Canvas 画了个小太阳动画。这个项目把它改成了 Compose Multiplatform 的写法，能在多个平台上跑。

## 效果

动画流程：圆环放大 → 圆弧展开 → 太阳出现 → 光环旋转 → 云朵出现 → 阴影

点击可以重新播放。

## 支持的平台

| 平台 | 状态 | 备注 |
|------|------|------|
| Android | ✅ 正常 | |
| iOS | ⚠️ 理论可用 | 没有真机测试过，欢迎反馈 |
| Web (JS/Wasm) | ✅ 正常 | |
| Desktop (JVM) | ✅ 仅 JAR | 目前只能编译成 JAR 运行，没有原生窗口 |
| Desktop (Native) | 🚧 暂不支持  | Native暂不支持 |

Desktop 端以后打算用 WinUI 单独实现，所以暂时只做了 JAR 版本。

## 构建运行

```bash
# Android
./gradlew :androidApp:assembleDebug

# Web
./gradlew :webApp:jsBrowserDevelopmentRun

# Desktop (JAR)
./gradlew :desktopApp:run

# iOS
# 用 Xcode 打开 iosApp 目录运行
```

## 项目结构

```
shared/          # 共享代码，动画核心逻辑都在这里
├── src/commonMain/kotlin/github/animation/weather/
│   ├── WeatherView.kt           # 主 Composable
│   ├── WeatherAnimController.kt # 动画控制
│   ├── WeatherDrawFunctions.kt  # 绘制函数
│   ├── WeatherAnimState.kt      # 状态定义
│   └── CircleInfo.kt            # 云朵数据类

androidApp/      # Android 应用
iosApp/          # iOS 应用
webApp/          # Web 应用
desktopApp/      # 桌面应用
```

## 从原版改了什么

原版用的是 Android 的 `Canvas` + `ValueAnimator`，我改成了 Compose 的 `DrawScope` + `Animatable`。

主要改动：
- `Canvas.onDraw()` → `DrawScope` 扩展函数
- `ValueAnimator` → `Animatable` + 协程
- `Handler.postDelayed()` → `delay()`
- `Paint` 直接用 DrawScope 的参数
- `LinearGradient` → `Brush.linearGradient()`

缓动曲线用的是 Android `AccelerateDecelerateInterpolator` 的余弦公式复刻，不是 Compose 自带的 `FastOutSlowInEasing`，这样和原版效果更接近。

## 寻找维护者

这个项目目前只有我一个人在弄，精力有限。如果你对 Compose Multiplatform 或者动画开发感兴趣，欢迎来帮忙维护。

特别是这些方面需要帮助：
- iOS 端的真机测试和适配
- Desktop 端的原生窗口实现
- 性能优化
- 更多天气动画效果

## 致谢

- 原版动画：[fengivy/Weather](https://github.com/fengivy/Weather)

## 协议

MIT License
