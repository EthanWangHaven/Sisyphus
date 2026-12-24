package cn.wangce.lumi.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import cn.wangce.lumi.ui.theme.LocalDarkTheme
import cn.wangce.lumi.ui.theme.ShadowDark
import cn.wangce.lumi.ui.theme.ShadowLight
import cn.wangce.lumi.ui.theme.squircle

// 液态玻璃卡片：
// 浅色 = 透白双层渐变 + 左上镜面亮边 + 右下极淡收边；深色 = 炭黑玻璃 + 冷白高光边。
// 连续圆角（iOS squircle）保留，卡片背后是全局氛围渐变，因此半透明层能真正“透”出底色。
private val LightCardBrush = Brush.verticalGradient(
    listOf(Color(0xE6FFFFFF), Color(0xC2FFFFFF)),
)
private val DarkCardBrush = Brush.verticalGradient(
    listOf(Color(0xD1262A32), Color(0xBF171A21)),
)
private val LightCardRim = Brush.linearGradient(
    listOf(Color(0xF2FFFFFF), Color(0x38FFFFFF), Color(0x1A8E8E93)),
)
private val DarkCardRim = Brush.linearGradient(
    listOf(Color(0x66FFFFFF), Color(0x1FFFFFFF), Color(0x0AFFFFFF)),
)

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Int = 24,
    elevation: Int = 2,
    shape: Shape? = null,
    content: @Composable () -> Unit,
) {
    val dark = LocalDarkTheme.current
    val cardShape = shape ?: squircle(cornerRadius.dp)
    val shadowColor = if (dark) ShadowDark else ShadowLight

    Box(
        modifier = modifier
            .shadow(elevation.dp, cardShape, ambientColor = shadowColor, spotColor = shadowColor)
            .clip(cardShape)
            .background(if (dark) DarkCardBrush else LightCardBrush, cardShape)
            .border(
                width = 0.8.dp,
                brush = if (dark) DarkCardRim else LightCardRim,
                shape = cardShape,
            )
            .drawBehind {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = if (dark) {
                            listOf(Color(0x14FFFFFF), Color.Transparent, Color(0x08FFFFFF))
                        } else {
                            listOf(Color(0x33FFFFFF), Color.Transparent, Color(0x0AFFFFFF))
                        },
                        start = Offset.Zero,
                        end = Offset(size.width, size.height),
                    ),
                )
            },
    ) {
        content()
    }
}