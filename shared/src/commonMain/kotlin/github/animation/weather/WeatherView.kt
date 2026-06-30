package github.animation.weather

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.sqrt

/**
 * 天气动画 Composable
 * 对应原 WeatherView.java 自定义 View
 *
 * 动画流程：圆环放大 → 圆弧展开 → 太阳出现 → 太阳光环旋转 → 云朵出现 → 云朵阴影
 * 点击可重新播放动画
 *
 * @param modifier 修饰符
 */
@Composable
fun WeatherView(
    modifier: Modifier = Modifier
) {
    var state by remember { mutableStateOf(WeatherAnimState()) }
    var canvasSize by remember { mutableStateOf(Size.Zero) }
    var originalWidth by remember { mutableStateOf(0f) }
    var animationTrigger by remember { mutableIntStateOf(0) }

    // 启动动画
    LaunchedEffect(animationTrigger) {
        if (animationTrigger > 0 && canvasSize != Size.Zero) {
            val w = canvasSize.width
            val h = canvasSize.height

            // 记录原始宽度用于缩放
            originalWidth = w

            // 重置状态
            state = resetState(w, h)

            // 运行动画序列
            runWeatherAnimation(
                updateState = { state = it },
                getState = { state },
                width = w,
                height = h
            )
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f / 1.4f) // 对应原 onMeasure: width * 1.4f
            .pointerInput(Unit) {
                detectTapGestures {
                    // 点击重新播放动画
                    animationTrigger++
                }
            }
    ) {
        // 记录画布尺寸并首次触发动画
        if (canvasSize == Size.Zero) {
            canvasSize = size
            animationTrigger++
        }

        val w = size.width
        val h = size.height

        // 基于原始宽度计算的参数（动画状态中的值基于原始宽度）
        // 绘制时需要按当前宽度/原始宽度的比例缩放
        val maxFlowerWidth = sqrt((originalWidth / 2.0f) * (originalWidth / 2.0f) * 2)

        // 按顺序绘制各层 (对应原 onDraw 第122-136行)
        if (state.isDrawRing) {
            drawZoomRing(state, originalWidth)
        }
        if (state.isDrawArcLine) {
            drawArcLine(state, originalWidth)
        }
        if (state.isDrawSun) {
            drawSun(state, maxFlowerWidth, originalWidth)
        }
        if (state.isDrawSunShadow) {
            drawSunShadow(state, originalWidth)
        }
        if (state.isDrawCloudShadow) {
            drawCloudShadow(state, originalWidth)
        }
        if (state.isDrawCloud) {
            drawCloud(state, originalWidth)
        }
    }
}
