package github.animation.weather

import androidx.compose.ui.graphics.Color

/**
 * 天气动画完整状态，对应原 WeatherView.java 中所有可变字段
 * 使用 data class + copy 实现状态驱动的 Compose recomposition
 */
data class WeatherAnimState(
    // ===== 圆环 =====
    val isDrawRing: Boolean = false,
    val ringWidth: Float = 0f,
    val minRingCenterWidth: Float = 10f,

    // ===== 圆弧 =====
    val isDrawArcLine: Boolean = false,
    val centerArcAngle: Float = 2f,
    val centerArcEndAngle: Float = 272f,
    val outSideArcStartAngle: Float = 180f,
    val outSideArcAngle: Float = 90f,

    // ===== 太阳 =====
    val isDrawSun: Boolean = false,
    val sunWidth: Float = 0f,
    val sunRotateAngle: Float = 0f,
    val sunFlowerSize: Float = 0f,

    // ===== 云朵（5个组成圆）=====
    val isDrawCloud: Boolean = false,
    val cloudCircleTopOne: CircleInfo = CircleInfo(),
    val cloudCircleTopTwo: CircleInfo = CircleInfo(),
    val cloudCircleBottomOne: CircleInfo = CircleInfo(),
    val cloudCircleBottomTwo: CircleInfo = CircleInfo(),
    val cloudCircleBottomThree: CircleInfo = CircleInfo(),

    // ===== 云朵阴影 =====
    val isDrawCloudShadow: Boolean = false,
    val cloudShadowAlpha: Int = 0,

    // ===== 太阳阴影 =====
    val isDrawSunShadow: Boolean = false,
    val sunShadowWidth: Float = 0f,
) {
    companion object {
        /** 圆环/太阳主色 #ffcf45 */
        val RING_COLOR = Color(0xFFFFCF45)

        /** 云朵阴影色 #bc9a31 */
        val CLOUD_SHADOW_COLOR = Color(0xFFBC9A31)

        /** 太阳阴影色 #bac3c3 */
        val SUN_SHADOW_COLOR = Color(0xFFBAC3C3)

        /** 太阳光环渐变色（黄色系）*/
        fun flowerGradientColors(): List<Color> = listOf(
            Color(0xFFFFF38E),
            Color(0xFFEBB228),
            Color(0xFFAE8200)
        )

        /** 太阳光环旋转渐变色（橙色系）*/
        fun flowerRotateGradientColors(): List<Color> = listOf(
            Color(0xFFF7B600),
            Color(0xFFAE8200)
        )

        /** 云朵渐变色（白灰色系）*/
        fun cloudGradientColors(): List<Color> = listOf(
            Color(0xFFFCFBF3),
            Color(0xFFEFEBDF),
            Color(0xFFD7D7C7)
        )
    }
}
