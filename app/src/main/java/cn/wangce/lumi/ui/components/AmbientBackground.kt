package cn.wangce.lumi.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * 全局氛围背景：冷白/夜空渐变 + 极淡的环境色光斑。
 *
 * 光斑只提供液态玻璃可折射的底，不抢内容焦点：浅色以雾蓝、鼠尾草绿、暖桃为主，
 * 深色以深海蓝、暮紫、青绿为主。背景本身静态绘制，避免无意义的持续重绘。
 */
@Composable
fun LumiAmbientBackground(
    dark: Boolean,
    modifier: Modifier = Modifier,
) {
    val baseColors = if (dark) {
        listOf(Color(0xFF171C28), Color(0xFF0F1420), Color(0xFF090C13))
    } else {
        listOf(Color(0xFFF8FBFF), Color(0xFFF1F6FD), Color(0xFFE9F0F8))
    }
    val glowA = if (dark) Color(0x99213E76) else Color(0x8ABFD9FF)
    val glowB = if (dark) Color(0x8844316E) else Color(0x78CDE9DB)
    val glowC = if (dark) Color(0x661B4A43) else Color(0x66FFD9CD)
    val glowD = if (dark) Color(0x66402C78) else Color(0x66D8CFFF)
    val clear = Color.Transparent

    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = baseColors,
                startY = 0f,
                endY = size.height,
            ),
        )
        val radiusA = size.minDimension * 0.82f
        val centerA = Offset(size.width * 0.96f, size.height * 0.08f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glowA, clear),
                center = centerA,
                radius = radiusA,
            ),
            radius = radiusA,
            center = centerA,
        )
        val radiusB = size.minDimension * 0.72f
        val centerB = Offset(-size.width * 0.08f, size.height * 0.48f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glowB, clear),
                center = centerB,
                radius = radiusB,
            ),
            radius = radiusB,
            center = centerB,
        )
        val radiusC = size.minDimension * 0.68f
        val centerC = Offset(size.width * 0.92f, size.height * 0.84f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glowC, clear),
                center = centerC,
                radius = radiusC,
            ),
            radius = radiusC,
            center = centerC,
        )
        val radiusD = size.minDimension * 0.58f
        val centerD = Offset(size.width * 0.30f, size.height * 0.80f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glowD, clear),
                center = centerD,
                radius = radiusD,
            ),
            radius = radiusD,
            center = centerD,
        )
    }
}