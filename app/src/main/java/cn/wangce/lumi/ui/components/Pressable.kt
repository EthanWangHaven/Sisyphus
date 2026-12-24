package cn.wangce.lumi.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.scale

/*
 * 统一按压反馈：
 * - 按下：80ms 快速收敛，手势一落就有回应（即时跟手）
 * - 抬起：轻微阻尼的弹簧回弹，有生命感但不做果冻抖动
 * - 动效只改变 transform，不驱动 layout。
 */
private val PressInSpec = tween<Float>(durationMillis = 80, easing = FastOutSlowInEasing)
private val PressReleaseSpec = spring<Float>(
    dampingRatio = 0.82f,
    stiffness = Spring.StiffnessMedium,
)

fun Modifier.pressScale(
    onPress: () -> Unit,
    pressedScale: Float = 0.97f,
): Modifier = composed {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val transition = updateTransition(targetState = pressed, label = "pressScale")
    val scale by transition.animateFloat(
        transitionSpec = {
            if (targetState) PressInSpec else PressReleaseSpec
        },
        label = "pressScaleValue",
    ) { isPressed -> if (isPressed) pressedScale else 1f }
    this
        .scale(scale)
        .clickable(
            interactionSource = interaction,
            indication = null,
            onClick = onPress,
        )
}

// 供统一按钮组件使用：绑定外部 interactionSource 的按压缩放（不自带 clickable，
// 便于按钮自定义 enabled/role/语义），规格同 pressScale。
fun Modifier.scaleOnPress(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.96f,
): Modifier = composed {
    val pressed by interactionSource.collectIsPressedAsState()
    val transition = updateTransition(targetState = pressed, label = "scaleOnPress")
    val scale by transition.animateFloat(
        transitionSpec = {
            if (targetState) PressInSpec else PressReleaseSpec
        },
        label = "scaleOnPressValue",
    ) { isPressed -> if (isPressed) pressedScale else 1f }
    this.scale(scale)
}