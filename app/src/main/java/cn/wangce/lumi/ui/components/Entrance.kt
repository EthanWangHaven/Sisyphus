package cn.wangce.lumi.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/**
 * 错峰入场：淡入 + 轻微上浮 + 极轻收敛。
 *
 * 动效只改变 transform/opacity；index 越大越晚入场（约 36ms 步进），
 * 让主内容先到位、附属入口滞后半拍跟随。
 */
@Composable
fun StaggeredEntrance(
    index: Int = 0,
    modifier: Modifier = Modifier,
    distance: Dp = 14.dp,
    durationMs: Int = 360,
    stepDelayMs: Long = 36L,
    content: @Composable () -> Unit,
) {
    val progress = remember { Animatable(0f) }
    val density = LocalDensity.current
    LaunchedEffect(Unit) {
        if (index > 0) delay(index * stepDelayMs)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMs, easing = FastOutSlowInEasing),
        )
    }
    Box(
        modifier = modifier.graphicsLayer {
            val p = progress.value
            alpha = p
            translationY = with(density) { distance.toPx() } * (1f - p)
            val s = 0.985f + 0.015f * p
            scaleX = s
            scaleY = s
        },
    ) {
        content()
    }
}