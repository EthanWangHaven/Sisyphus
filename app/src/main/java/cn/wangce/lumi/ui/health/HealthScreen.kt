package cn.wangce.lumi.ui.health

import androidx.annotation.StringRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cn.wangce.lumi.R
import cn.wangce.lumi.ui.components.SegmentedControl
import cn.wangce.lumi.ui.components.SegmentedOption
import cn.wangce.lumi.ui.habits.HabitsScreen
import cn.wangce.lumi.ui.workout.WorkoutScreen

private enum class HealthTab(@StringRes val labelRes: Int) {
    OVERVIEW(R.string.wk_overview),
    STATS(R.string.sx_stats),
    HABITS(R.string.wk_habits),
}

/**
 * 健康分区：运动概览、运动统计、习惯打卡共享同一层入口。
 * 这样「健康」不再只是运动页，也不需要把习惯藏进首页快捷卡片。
 */
@Composable
fun HealthScreen() {
    var tab by rememberSaveable { mutableStateOf(HealthTab.OVERVIEW) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.health_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = stringResource(R.string.health_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(14.dp))
        SegmentedControl(
            options = HealthTab.entries.map { item ->
                SegmentedOption(item, stringResource(item.labelRes))
            },
            selected = tab,
            onSelect = { tab = it },
        )
        Spacer(Modifier.height(12.dp))

        Crossfade(
            targetState = tab,
            animationSpec = tween(220),
            label = "healthTab",
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) { current ->
            when (current) {
                HealthTab.OVERVIEW -> WorkoutScreen(embedded = true, externalTab = 0)
                HealthTab.STATS -> WorkoutScreen(embedded = true, externalTab = 1)
                HealthTab.HABITS -> HabitsScreen(onBack = {}, embedded = true)
            }
        }
    }
}