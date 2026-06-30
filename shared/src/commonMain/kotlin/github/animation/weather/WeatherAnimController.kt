package github.animation.weather

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sqrt

/**
 * Android AccelerateDecelerateInterpolator 的精确复刻
 * 使用余弦曲线: cos((input + 1) * π) / 2 + 0.5
 * 比 AccelerateDecelerateEasing 更接近原版效果
 */
private val AccelerateDecelerateEasing = Easing { fraction ->
    ((cos((fraction + 1) * PI) / 2.0) + 0.5).toFloat()
}

/**
 * 天气动画控制器
 * 将原 WeatherView.java 的 ValueAnimator + Handler.postDelayed 动画序列
 * 迁移为 Compose 协程 + Animatable 实现
 */

/**
 * 计算动画初始化状态
 * 对应原 WeatherView.java resetAnim() 第535-583行
 */
fun resetState(w: Float, h: Float): WeatherAnimState {
    val circles = computeInitialCloudCircles(w, h)

    return WeatherAnimState(
        // 圆环
        isDrawRing = false,
        ringWidth = 30f,
        minRingCenterWidth = 10f,

        // 圆弧
        isDrawArcLine = false,
        centerArcAngle = 2f,
        centerArcEndAngle = 272f,
        outSideArcStartAngle = 180f,
        outSideArcAngle = 90f,

        // 太阳
        isDrawSun = false,
        sunWidth = 0f,
        sunRotateAngle = 0f,
        sunFlowerSize = 0f,

        // 云朵
        isDrawCloud = false,
        cloudCircleBottomOne = circles[0],
        cloudCircleTopOne = circles[1],
        cloudCircleBottomTwo = circles[2],
        cloudCircleTopTwo = circles[3],
        cloudCircleBottomThree = circles[4],

        // 云朵阴影
        isDrawCloudShadow = false,
        cloudShadowAlpha = 0,

        // 太阳阴影
        isDrawSunShadow = false,
        sunShadowWidth = 0f,
    )
}

/**
 * 运行完整天气动画序列
 * 对应原 WeatherView.java startAnim() → 各阶段动画
 *
 * @param updateState 状态更新函数
 * @param width 视图宽度
 * @param height 视图高度
 */
suspend fun runWeatherAnimation(
    updateState: (WeatherAnimState) -> Unit,
    getState: () -> WeatherAnimState,
    width: Float,
    height: Float
) = coroutineScope {
    val w = width
    val h = height
    val finalSunWidth = w * 0.7f
    val maxSunFlowerWidth = sqrt((w / 2.0f) * (w / 2.0f) * 2)
    val sunShadowHeight = w / 25

    // ========================================
    // 1. 圆环动画 (startRing)
    // ========================================
    updateState(getState().copy(isDrawRing = true))

    // 圆环放大: ringWidth → w*0.8 (500ms)
    val ringWidthAnim = Animatable(getState().ringWidth)
    launch {
        ringWidthAnim.animateTo(
            targetValue = w * 0.8f,
            animationSpec = tween(500, easing = AccelerateDecelerateEasing)
        ) {
            updateState(getState().copy(ringWidth = this.value))
        }
        // 圆环完成后启动圆弧
        updateState(getState().copy(isDrawArcLine = true))
    }

    // 圆心缩小: minRingCenterWidth → w*0.8 (300ms, 延迟300ms)
    val minRingAnim = Animatable(getState().minRingCenterWidth)
    launch {
        delay(300)
        minRingAnim.animateTo(
            targetValue = w * 0.8f,
            animationSpec = tween(300, easing = AccelerateDecelerateEasing)
        ) {
            updateState(getState().copy(minRingCenterWidth = this.value))
        }
        updateState(getState().copy(isDrawRing = false))
    }

    // 等待圆环主动画完成
    delay(500)

    // ========================================
    // 2. 圆弧动画 (startArcLine)
    // ========================================

    // 内圆弧长度: centerArcAngle → 180 → 0 (500ms)
    val centerArcAngleAnim = Animatable(getState().centerArcAngle)
    launch {
        centerArcAngleAnim.animateTo(
            targetValue = 180f,
            animationSpec = tween(250, easing = AccelerateDecelerateEasing)
        ) {
            updateState(getState().copy(centerArcAngle = this.value))
        }
        centerArcAngleAnim.animateTo(
            targetValue = 0f,
            animationSpec = tween(250, easing = AccelerateDecelerateEasing)
        ) {
            updateState(getState().copy(centerArcAngle = this.value))
        }
    }

    // 内圆弧移动: centerArcEndAngle → 630 (400ms)
    val centerArcMoveAnim = Animatable(getState().centerArcEndAngle)
    launch {
        centerArcMoveAnim.animateTo(
            targetValue = 630f,
            animationSpec = tween(400, easing = AccelerateDecelerateEasing)
        ) {
            updateState(getState().copy(centerArcEndAngle = this.value))
        }
        updateState(getState().copy(isDrawArcLine = false))
    }

    // 外圆弧长度: outSideArcAngle → 180 → 0 (400ms)
    val outSideArcAngleAnim = Animatable(getState().outSideArcAngle)
    launch {
        outSideArcAngleAnim.animateTo(
            targetValue = 180f,
            animationSpec = tween(200, easing = AccelerateDecelerateEasing)
        ) {
            updateState(getState().copy(outSideArcAngle = this.value))
        }
        outSideArcAngleAnim.animateTo(
            targetValue = 0f,
            animationSpec = tween(200, easing = AccelerateDecelerateEasing)
        ) {
            updateState(getState().copy(outSideArcAngle = this.value))
        }
    }

    // 外圆弧移动: outSideArcStartAngle → -90 (300ms)
    val outSideArcMoveAnim = Animatable(getState().outSideArcStartAngle)
    launch {
        outSideArcMoveAnim.animateTo(
            targetValue = -90f,
            animationSpec = tween(300, easing = AccelerateDecelerateEasing)
        ) {
            updateState(getState().copy(outSideArcStartAngle = this.value))
        }
    }

    // 延迟250ms后启动太阳
    delay(250)

    // ========================================
    // 3. 太阳动画 (startSun)
    // ========================================
    updateState(getState().copy(isDrawSun = true))

    // 太阳放大: 0 → w → finalSunWidth (400ms, AccelerateDecelerate)
    val sunWidthAnim = Animatable(0f)
    launch {
        sunWidthAnim.animateTo(
            targetValue = w,
            animationSpec = tween(200, easing = AccelerateDecelerateEasing)
        ) {
            updateState(getState().copy(sunWidth = this.value))
        }
        sunWidthAnim.animateTo(
            targetValue = finalSunWidth,
            animationSpec = tween(200, easing = AccelerateDecelerateEasing)
        ) {
            updateState(getState().copy(sunWidth = this.value))
        }
    }

    // 太阳光环: 0 → maxFlower → maxFlower*0.9 (400ms, 延迟100ms)
    val flowerSizeAnim = Animatable(0f)
    launch {
        delay(100)
        flowerSizeAnim.animateTo(
            targetValue = maxSunFlowerWidth,
            animationSpec = tween(200, easing = AccelerateDecelerateEasing)
        ) {
            updateState(getState().copy(sunFlowerSize = this.value))
        }
        flowerSizeAnim.animateTo(
            targetValue = maxSunFlowerWidth * 0.9f,
            animationSpec = tween(200, easing = AccelerateDecelerateEasing)
        ) {
            updateState(getState().copy(sunFlowerSize = this.value))
        }
        // 光环完成后启动太阳持续旋转
        launch {
            val rotateAnim = Animatable(0f)
            rotateAnim.animateTo(
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(30_000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                )
            ) {
                updateState(getState().copy(sunRotateAngle = this.value))
            }
        }
    }

    // 延迟300ms后启动云朵
    delay(300)
    launch {
        startCloud(updateState, getState, w, h)
    }

    // 延迟200ms后启动太阳阴影
    delay(200)
    launch {
        startSunShadow(updateState, getState, w, sunShadowHeight)
    }
}

/**
 * 云朵动画
 * 对应原 WeatherView.java startCloud() 第255-268行
 * 5个圆以不同延迟依次出现
 */
private suspend fun startCloud(
    updateState: (WeatherAnimState) -> Unit,
    getState: () -> WeatherAnimState,
    w: Float,
    h: Float
) = coroutineScope {
    updateState(getState().copy(isDrawCloud = true))

    // 每个圆的动画配置
    data class CloudAnimConfig(
        val getCircle: () -> CircleInfo,
        val setCircle: (CircleInfo) -> WeatherAnimState,
        val delayMs: Long
    )

    val configs = listOf(
        CloudAnimConfig(
            getCircle = { getState().cloudCircleBottomOne },
            setCircle = { getState().copy(cloudCircleBottomOne = it) },
            delayMs = 0
        ),
        CloudAnimConfig(
            getCircle = { getState().cloudCircleBottomTwo },
            setCircle = { getState().copy(cloudCircleBottomTwo = it) },
            delayMs = 200
        ),
        CloudAnimConfig(
            getCircle = { getState().cloudCircleBottomThree },
            setCircle = { getState().copy(cloudCircleBottomThree = it) },
            delayMs = 450
        ),
        CloudAnimConfig(
            getCircle = { getState().cloudCircleTopOne },
            setCircle = { getState().copy(cloudCircleTopOne = it) },
            delayMs = 300
        ),
        CloudAnimConfig(
            getCircle = { getState().cloudCircleTopTwo },
            setCircle = { getState().copy(cloudCircleTopTwo = it) },
            delayMs = 350
        )
    )

    configs.forEach { config ->
        launch {
            val target = config.getCircle()
            val startY = target.y + target.radius
            val targetY = target.y
            val targetRadius = target.radius

            // 先等待延迟，再标记开始绘制（避免ghost frame）
            delay(config.delayMs)

            // 标记开始绘制
            updateState(config.setCircle(target.copy(
                y = startY,
                radius = 0f,
                canDraw = true
            )))

            // 插值动画 (替代 CircleTypeEvaluator)
            val anim = Animatable(0f)
            anim.animateTo(
                targetValue = 1f,
                animationSpec = tween(600, easing = AccelerateDecelerateEasing)
            ) {
                updateState(config.setCircle(
                    target.copy(
                        y = startY + this.value * (targetY - startY),
                        radius = this.value * targetRadius,
                        canDraw = true
                    )
                ))
            }
        }
    }

    // 600ms后启动云朵阴影
    delay(600)
    startCloudShadow(updateState, getState)
}

/**
 * 云朵阴影动画
 * 对应原 WeatherView.java startCloudShadow() 第292-307行
 */
private suspend fun startCloudShadow(
    updateState: (WeatherAnimState) -> Unit,
    getState: () -> WeatherAnimState
) {
    updateState(getState().copy(isDrawCloudShadow = true))

    val alphaAnim = Animatable(0f)
    alphaAnim.animateTo(
        targetValue = 255f,
        animationSpec = tween(600, easing = LinearEasing)
    ) {
        updateState(getState().copy(cloudShadowAlpha = this.value.toInt()))
    }
}

/**
 * 太阳阴影动画
 * 对应原 WeatherView.java startSunShadow() 第369-384行
 */
private suspend fun startSunShadow(
    updateState: (WeatherAnimState) -> Unit,
    getState: () -> WeatherAnimState,
    w: Float,
    shadowHeight: Float
) {
    updateState(getState().copy(isDrawSunShadow = true))

    val shadowWidthAnim = Animatable(0f)
    shadowWidthAnim.animateTo(
        targetValue = w,
        animationSpec = tween(200, easing = AccelerateDecelerateEasing)
    ) {
        updateState(getState().copy(sunShadowWidth = this.value))
    }
    shadowWidthAnim.animateTo(
        targetValue = w * 0.8f,
        animationSpec = tween(200, easing = AccelerateDecelerateEasing)
    ) {
        updateState(getState().copy(sunShadowWidth = this.value))
    }
}
