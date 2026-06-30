package github.animation.weather

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.text.font.FontFamily
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.preloadFont

import weather.webapp.generated.resources.NotoSansSC
import weather.webapp.generated.resources.Res

@OptIn(ExperimentalResourceApi::class)
@Composable
internal inline fun WithFontResourcesLoaded(
    content: @Composable () -> Unit
) {
    // 直接显示内容，不等待字体加载
    // 字体加载是可选的，不影响动画显示
    content()
}