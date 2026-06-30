package github.animation.weather

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect

/**
 * 计算初始云朵5个圆的位置，对应原 resetAnim() 第573-577行
 * @param w 视图宽度 (getMeasuredWidth)
 * @param h 视图高度 (getMeasuredHeight)
 */
fun computeInitialCloudCircles(w: Float, h: Float): List<CircleInfo> = listOf(
    // 左下1: (w/2, h/2 + w/10, w/10)
    CircleInfo(w / 2, h / 2 + w / 10, w / 10, false, w),
    // 顶1: (w/2 + w/14, h/2 - w/30, w/9)
    CircleInfo(w / 2 + w / 14, h / 2 - w / 30, w / 9, false, w),
    // 底部2: (w/2 + w/10*1.8, h/2 + w/10, w/9)
    CircleInfo(w / 2 + w / 10 * 1.8f, h / 2 + w / 10, w / 9, false, w),
    // 顶2: (w/2 + w/10*2.2, h/2 - w/120, w/10)
    CircleInfo(w / 2 + w / 10 * 2.2f, h / 2 - w / 120, w / 10, false, w),
    // 底3: (w/2 + w/10*3.5, h/2 + w/10, w/12)
    CircleInfo(w / 2 + w / 10 * 3.5f, h / 2 + w / 10, w / 12, false, w)
)

/**
 * 绘制圆环放大效果
 * 对应原 WeatherView.java drawZoomRing() 第207-15行
 */
internal fun DrawScope.drawZoomRing(state: WeatherAnimState, originalWidth: Float) {
    val w = size.width
    val scale = w / originalWidth
    val center = Offset(w / 2, size.height / 2)

    // 按当前尺寸缩放
    val scaledRingWidth = state.ringWidth * scale
    val scaledMinRing = state.minRingCenterWidth * scale

    // 外圆环
    drawCircle(
        color = WeatherAnimState.RING_COLOR,
        radius = scaledRingWidth / 2,
        center = center
    )
    // 内圆白色
    drawCircle(
        color = Color.White,
        radius = scaledMinRing / 2,
        center = center
    )
}

/**
 * 绘制圆弧展开效果
 * 对应原 WeatherView.java drawArcLine() 第197-205行
 */
internal fun DrawScope.drawArcLine(state: WeatherAnimState, originalWidth: Float) {
    val w = size.width
    val h = size.height
    val scale = w / originalWidth

    // 内圆弧矩形: (w/2-w/6, h/2-w/6) → (w/2+w/6, h/2+w/6)
    val centerArcRect = Rect(
        offset = Offset(w / 2 - w / 6, h / 2 - w / 6),
        size = Size(w / 3, w / 3)
    )
    drawArc(
        color = WeatherAnimState.RING_COLOR,
        startAngle = state.centerArcEndAngle - state.centerArcAngle,
        sweepAngle = state.centerArcAngle,
        useCenter = false,
        topLeft = centerArcRect.topLeft,
        size = centerArcRect.size,
        style = Stroke(width = w / 40, cap = StrokeCap.Round)
    )

    // 外圆弧矩形: (w/2-w/4, h/2-w/4) → (w/2+w/4, h/2+w/4)
    val outSideArcRect = Rect(
        offset = Offset(w / 2 - w / 4, h / 2 - w / 4),
        size = Size(w / 2, w / 2)
    )
    drawArc(
        color = WeatherAnimState.RING_COLOR,
        startAngle = state.outSideArcStartAngle,
        sweepAngle = state.outSideArcAngle,
        useCenter = false,
        topLeft = outSideArcRect.topLeft,
        size = outSideArcRect.size,
        style = Stroke(width = w / 25, cap = StrokeCap.Round)
    )
}

/**
 * 绘制太阳及光环旋转效果
 * 对应原 WeatherView.java drawSun() 第181-195行
 * @param originalWidth 动画开始时的原始宽度，用于缩放计算
 */
internal fun DrawScope.drawSun(
    state: WeatherAnimState,
    maxFlowerWidth: Float,
    originalWidth: Float
) {
    val w = size.width
    val scale = w / originalWidth

    val cx = w / 2
    val cy = size.height / 2

    // 按当前尺寸缩放太阳参数
    val scaledSunWidth = state.sunWidth * scale
    val scaledFlowerSize = state.sunFlowerSize * scale
    val scaledMaxFlower = maxFlowerWidth * scale

    // 光环渐变
    val flowerBrush = Brush.linearGradient(
        colors = WeatherAnimState.flowerGradientColors(),
        start = Offset(cx - scaledMaxFlower / 2, cy - scaledMaxFlower / 2),
        end = Offset(cx + scaledMaxFlower / 2, cy + scaledMaxFlower / 2)
    )
    val flowerRotateBrush = Brush.linearGradient(
        colors = WeatherAnimState.flowerRotateGradientColors(),
        start = Offset(cx - scaledMaxFlower / 2, cy - scaledMaxFlower / 2),
        end = Offset(cx + scaledMaxFlower / 2, cy - scaledMaxFlower / 2)
    )

    val flowerRect = Rect(
        offset = Offset(cx - scaledFlowerSize / 2, cy - scaledFlowerSize / 2),
        size = Size(scaledFlowerSize, scaledFlowerSize)
    )

    // 光环旋转绘制
    drawContext.transform.apply {
        rotate(state.sunRotateAngle, pivot = Offset(cx, cy))
    }
    drawRect(
        brush = flowerBrush,
        topLeft = flowerRect.topLeft,
        size = flowerRect.size
    )
    drawContext.transform.apply {
        rotate(45f, pivot = Offset(cx, cy))
    }
    drawRect(
        brush = flowerRotateBrush,
        topLeft = flowerRect.topLeft,
        size = flowerRect.size
    )
    drawContext.transform.apply {
        rotate(-(state.sunRotateAngle + 45f), pivot = Offset(cx, cy))
    }

    // 太阳本体
    drawCircle(
        color = WeatherAnimState.RING_COLOR,
        radius = scaledSunWidth / 2,
        center = Offset(cx, cy)
    )
}

/**
 * 绘制太阳阴影
 * 对应原 WeatherView.java drawSunShadow() 第138-144行
 */
internal fun DrawScope.drawSunShadow(
    state: WeatherAnimState,
    originalWidth: Float
) {
    val w = size.width
    val h = size.height
    val scale = w / originalWidth
    val shadowHeight = w / 25  // 动态计算
    val scaledShadowWidth = state.sunShadowWidth * scale

    val rect = Rect(
        offset = Offset(w / 2 - scaledShadowWidth / 2, h - shadowHeight),
        size = Size(scaledShadowWidth, shadowHeight)
    )
    drawOval(
        color = WeatherAnimState.SUN_SHADOW_COLOR,
        topLeft = rect.topLeft,
        size = rect.size
    )
}

/**
 * 绘制云朵
 * 对应原 WeatherView.java drawCloud() 第161-179行
 */
internal fun DrawScope.drawCloud(
    state: WeatherAnimState,
    originalWidth: Float
) {
    val w = size.width
    val h = size.height
    val clipHeight = h / 2 + w / 7

    // 缩放云朵圆到当前尺寸
    val scaledBottomOne = state.cloudCircleBottomOne.scaledTo(w)
    val scaledTopOne = state.cloudCircleTopOne.scaledTo(w)
    val scaledBottomTwo = state.cloudCircleBottomTwo.scaledTo(w)
    val scaledTopTwo = state.cloudCircleTopTwo.scaledTo(w)
    val scaledBottomThree = state.cloudCircleBottomThree.scaledTo(w)

    // 云朵渐变
    val cloudBrush = Brush.linearGradient(
        colors = WeatherAnimState.cloudGradientColors(),
        start = Offset(
            scaledBottomOne.x - scaledBottomOne.radius,
            scaledTopOne.y - scaledTopOne.radius
        ),
        end = Offset(w, clipHeight)
    )

    // 构建云朵路径
    val path = Path().apply {
        fun addCircleIfDraw(info: CircleInfo) {
            if (info.canDraw && info.radius > 0f) {
                addOval(
                    Rect(
                        offset = Offset(info.x - info.radius, info.y - info.radius),
                        size = Size(info.radius * 2, info.radius * 2)
                    )
                )
            }
        }
        addCircleIfDraw(scaledBottomOne)
        addCircleIfDraw(scaledBottomTwo)
        addCircleIfDraw(scaledBottomThree)
        addCircleIfDraw(scaledTopOne)
        addCircleIfDraw(scaledTopTwo)
    }

    // 裁剪上半部分绘制
    clipRect(top = 0f, bottom = clipHeight) {
        drawPath(path = path, brush = cloudBrush)
    }
}

/**
 * 绘制云朵阴影
 * 对应原 WeatherView.java drawCloudShadow() 第146-159行
 * 阴影是三角形+弧形的组合形状
 */
internal fun DrawScope.drawCloudShadow(
    state: WeatherAnimState,
    originalWidth: Float
) {
    val w = size.width
    val h = size.height
    val clipTop = h / 2 + w / 7

    // 计算当前尺寸的阴影参数（动态缩放）
    val currentFinalSunWidth = w * 0.7f

    // 缩放云朵圆到当前尺寸
    val scaledBottomOne = state.cloudCircleBottomOne.scaledTo(w)

    // 阴影圆弧矩形
    val shadowRect = Rect(
        offset = Offset(w / 2 - currentFinalSunWidth / 2, h / 2 - currentFinalSunWidth / 2),
        size = Size(currentFinalSunWidth, currentFinalSunWidth)
    )

    // 构建阴影路径：三角形 + 弧形
    val shadowPath = Path().apply {
        moveTo(scaledBottomOne.x, clipTop)  // 云朵起点
        arcTo(shadowRect, 15f, 45f, false)  // 弧形（自动连线到弧起点）
        lineTo(scaledBottomOne.x, clipTop)  // 闭合三角形
        close()
    }

    clipRect(left = 0f, top = clipTop, right = w, bottom = h) {
        drawPath(
            path = shadowPath,
            color = WeatherAnimState.CLOUD_SHADOW_COLOR.copy(
                alpha = state.cloudShadowAlpha / 255f
            )
        )
    }
}
