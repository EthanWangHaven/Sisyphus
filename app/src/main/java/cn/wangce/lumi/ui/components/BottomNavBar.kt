package cn.wangce.lumi.ui.components

import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.AvTimer
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import cn.wangce.lumi.R
import cn.wangce.lumi.navigation.Routes
import cn.wangce.lumi.ui.theme.DurState
import cn.wangce.lumi.ui.theme.LiquidGlassRimDark
import cn.wangce.lumi.ui.theme.LiquidGlassRimLight
import cn.wangce.lumi.ui.theme.LiquidGlassTintDark
import cn.wangce.lumi.ui.theme.LiquidGlassTintLight
import cn.wangce.lumi.ui.theme.LocalDarkTheme
import cn.wangce.lumi.ui.theme.ShadowDark
import cn.wangce.lumi.ui.theme.ShadowLight

// 底部悬浮玻璃栏预留空间：本体 68dp + 底部留白 10dp + 系统手势条。
@Composable
fun bottomNavSpace(): Dp =
    106.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

data class NavItem(
    @StringRes val labelRes: Int,
    val route: String,
    val icon: ImageVector,
)

// 五个一级分区，按“今天 → 内容 → 深度工作 → 身心状态 → 其他”组织：
// 今日 / 记录（笔记+瞬间）/ 专注 / 健康（运动+习惯）/ 更多（音乐+期待+设置）。
private val navItems = listOf(
    NavItem(R.string.nav_today, Routes.TASKS, Icons.Outlined.Home),
    NavItem(R.string.nav_journal, Routes.JOURNAL, Icons.Outlined.AutoStories),
    NavItem(R.string.se217c5, Routes.FOCUS, Icons.Outlined.AvTimer),
    NavItem(R.string.nav_health, Routes.HEALTH, Icons.Outlined.MonitorHeart),
    NavItem(R.string.nav_more, Routes.MORE, Icons.Outlined.GridView),
)

/**
 * 一体化液态玻璃底栏：
 * - 整条胶囊使用页面内容层做真实的模糊 + 边缘折射，不再拆分左右两段
 * - 每项带图标和文字，选中项有柔和胶囊底，功能入口一眼可辨
 * - 选中态切换轻快，按压即时收敛，回弹克制
 */
@Composable
fun BottomNavBar(
    currentRoute: String,
    contentLayer: GraphicsLayer? = null,
    modifier: Modifier = Modifier,
    onNavigate: (String) -> Unit,
) {
    val dark = LocalDarkTheme.current
    val capsule = RoundedCornerShape(34.dp)
    val shadowColor = if (dark) ShadowDark else ShadowLight
    val tint = if (dark) LiquidGlassTintDark else LiquidGlassTintLight
    val rim = if (dark) LiquidGlassRimDark else LiquidGlassRimLight

    LiquidGlassSurface(
        modifier = modifier
            .navigationBarsPadding()
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = 10.dp)
            .height(68.dp)
            .shadow(7.dp, capsule, ambientColor = shadowColor, spotColor = shadowColor),
        backdrop = contentLayer,
        cornerRadius = 34.dp,
        blur = 22f,
        refraction = 10.dp,
        chromatic = 0.055f,
        tint = tint,
        rimTint = rim,
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            navItems.forEach { item ->
                NavTab(
                    item = item,
                    selected = currentRoute == item.route,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(item.route) },
                )
            }
        }
    }
}

@Composable
private fun NavTab(
    item: NavItem,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val dark = LocalDarkTheme.current
    val shape = RoundedCornerShape(22.dp)
    val accent = MaterialTheme.colorScheme.tertiary
    val activeBg = accent.copy(alpha = if (dark) 0.22f else 0.13f)
    val bg by animateColorAsState(
        targetValue = if (selected) activeBg else Color.Transparent,
        animationSpec = tween(DurState),
        label = "navTabBg",
    )
    val activeColor = accent
    val idleColor = MaterialTheme.colorScheme.onSurfaceVariant
    val fg by animateColorAsState(
        targetValue = if (selected) activeColor else idleColor,
        animationSpec = tween(DurState),
        label = "navTabFg",
    )
    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.06f else 1f,
        animationSpec = tween(DurState),
        label = "navIconScale",
    )
    val label = stringResource(item.labelRes)

    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(shape)
            .background(bg)
            .pressScale(onPress = onClick, pressedScale = 0.94f),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier
                    .size(22.dp)
                    .scale(iconScale),
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = fg,
                maxLines = 1,
            )
        }
    }
}