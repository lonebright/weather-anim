package github.animation.weather

/**
 * 云朵圆形数据类，对应原 CircleInfo.java
 * 记录每个云朵组成圆的位置、半径和绘制状态
 *
 * @param x 圆心x坐标（相对于原始宽度的比例）
 * @param y 圆心y坐标（相对于原始高度的比例）
 * @param radius 半径（相对于原始宽度的比例）
 * @param canDraw 是否可绘制
 * @param originalWidth 原始宽度，用于缩放计算
 */
data class CircleInfo(
    val x: Float = 0f,
    val y: Float = 0f,
    val radius: Float = 0f,
    val canDraw: Boolean = false,
    val originalWidth: Float = 1f
) {
    /**
     * 根据当前画布尺寸缩放坐标
     * 用于窗口大小变化时保持云朵比例
     */
    fun scaledTo(currentWidth: Float): CircleInfo {
        val scale = currentWidth / originalWidth
        return copy(
            x = x * scale,
            y = y * scale,
            radius = radius * scale
        )
    }
}
