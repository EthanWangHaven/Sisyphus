package cn.wangce.lumi.ui.journal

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Notes
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cn.wangce.lumi.R
import cn.wangce.lumi.ui.components.SegmentedControl
import cn.wangce.lumi.ui.components.SegmentedOption
import cn.wangce.lumi.ui.moments.MomentsScreen
import cn.wangce.lumi.ui.notes.NotesScreen

private enum class JournalTab(
    @StringRes val labelRes: Int,
    val icon: ImageVector,
) {
    NOTES(R.string.s7051dc, Icons.AutoMirrored.Outlined.Notes),
    MOMENTS(R.string.s8e5e86, Icons.Outlined.PhotoLibrary),
}

/**
 * 记录分区：把「笔记」和「瞬间」收进同一套内容工作台。
 * 顶部只保留一个分段控件，进入后分别是完整的笔记/回忆体验，避免两个相似入口散落在底栏。
 */
@Composable
fun JournalScreen(
    onOpenNote: (Long) -> Unit,
    onNewNote: () -> Unit,
    onOpenMomentDetail: (Long, Int) -> Unit,
) {
    var tab by rememberSaveable { mutableStateOf(JournalTab.NOTES) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.journal_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = stringResource(R.string.journal_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(14.dp))
        SegmentedControl(
            options = JournalTab.entries.map { item ->
                SegmentedOption(item, stringResource(item.labelRes), item.icon)
            },
            selected = tab,
            onSelect = { tab = it },
        )
        Spacer(Modifier.height(12.dp))

        Crossfade(
            targetState = tab,
            animationSpec = tween(200),
            label = "journalTab",
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) { current ->
            when (current) {
                JournalTab.NOTES -> NotesScreen(
                    onOpenNote = onOpenNote,
                    onNewNote = onNewNote,
                    embedded = true,
                    startOnNotes = true,
                    showTabs = false,
                )
                JournalTab.MOMENTS -> MomentsScreen(
                    onOpenDetail = onOpenMomentDetail,
                    embedded = true,
                )
            }
        }
    }
}