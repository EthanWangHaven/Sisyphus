package cn.wangce.lumi.ui.more

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import cn.wangce.lumi.R
import cn.wangce.lumi.ui.components.GlassCard
import cn.wangce.lumi.ui.components.bottomNavSpace
import cn.wangce.lumi.ui.components.StaggeredEntrance
import cn.wangce.lumi.ui.components.pressScale
import cn.wangce.lumi.ui.theme.CategoryColor
import cn.wangce.lumi.ui.theme.CategoryGray
import cn.wangce.lumi.ui.theme.CategoryIndigo
import cn.wangce.lumi.ui.theme.LocalDarkTheme
import cn.wangce.lumi.ui.theme.squircle

/**
 * 更多：先放一个沉浸式音乐主卡，再以两张等宽工具卡收纳期待与设置。
 * 不再用相同的列表堆叠所有入口，视觉主次和点击目标都更明确。
 */
@Composable
fun MoreScreen(
    onOpenMusic: () -> Unit,
    onOpenExpects: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.more_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = stringResource(R.string.more_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(18.dp))
        StaggeredEntrance(index = 1, modifier = Modifier.fillMaxWidth()) {
            MusicHeroCard(onClick = onOpenMusic)
        }
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StaggeredEntrance(index = 2, modifier = Modifier.weight(1f)) {
                ToolTile(
                    modifier = Modifier.fillMaxWidth(),
                    icon = Icons.Outlined.HourglassEmpty,
                    title = stringResource(R.string.sx_entry),
                    description = stringResource(R.string.more_expects_desc),
                    category = CategoryIndigo,
                    onClick = onOpenExpects,
                )
            }
            StaggeredEntrance(index = 3, modifier = Modifier.weight(1f)) {
                ToolTile(
                    modifier = Modifier.fillMaxWidth(),
                    icon = Icons.Outlined.Settings,
                    title = stringResource(R.string.se366cc),
                    description = stringResource(R.string.more_settings_desc),
                    category = CategoryGray,
                    onClick = onOpenSettings,
                )
            }
        }
        Spacer(Modifier.height(bottomNavSpace()))
    }
}

@Composable
private fun MusicHeroCard(onClick: () -> Unit) {
    val shape = squircle(26.dp)
    val pink = Color(0xFFFF5C8A)
    val coral = Color(0xFFFF8D5A)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(176.dp)
            .shadow(12.dp, shape, ambientColor = pink.copy(alpha = 0.26f), spotColor = pink.copy(alpha = 0.32f))
            .clip(shape)
            .background(Brush.linearGradient(listOf(pink, coral)))
            .border(
                1.dp,
                Brush.linearGradient(
                    listOf(Color(0x99FFFFFF), Color(0x22FFFFFF), Color(0x12FFFFFF)),
                ),
                shape,
            )
            .pressScale(onPress = onClick, pressedScale = 0.985f)
            .padding(20.dp),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.20f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MusicNote,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Spacer(Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.ChevronRight,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            Text(
                text = stringResource(R.string.s95521b),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.more_music_desc),
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.86f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ToolTile(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    title: String,
    description: String,
    category: CategoryColor,
    onClick: () -> Unit,
) {
    val dark = LocalDarkTheme.current
    val iconBg = if (dark) category.fg.copy(alpha = 0.18f) else category.bg
    GlassCard(
        modifier = modifier
            .height(156.dp)
            .pressScale(onPress = onClick, pressedScale = 0.98f),
        cornerRadius = 22,
        elevation = 2,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(iconBg),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = category.fg,
                        modifier = Modifier.size(21.dp),
                    )
                }
                Spacer(Modifier.weight(1f))
                Icon(
                    imageVector = Icons.Filled.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.50f),
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.weight(1f))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}