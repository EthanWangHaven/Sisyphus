package cn.wangce.lumi.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import cn.wangce.lumi.ui.expects.ExpectScreen
import cn.wangce.lumi.ui.focus.FocusScreen
import cn.wangce.lumi.ui.focus.PetScreen
import cn.wangce.lumi.ui.focus.PrintScreen
import cn.wangce.lumi.ui.focus.SmokeScreen
import cn.wangce.lumi.ui.habits.HabitsScreen
import cn.wangce.lumi.ui.health.HealthScreen
import cn.wangce.lumi.ui.journal.JournalScreen
import cn.wangce.lumi.ui.moments.MomentDetailScreen
import cn.wangce.lumi.ui.more.MoreScreen
import cn.wangce.lumi.ui.music.MusicScreen
import cn.wangce.lumi.ui.notes.NoteEditScreen
import cn.wangce.lumi.ui.settings.SettingsScreen
import cn.wangce.lumi.ui.tasks.TasksScreen
import cn.wangce.lumi.ui.theme.LumiAccent
import cn.wangce.lumi.ui.theme.LumiAccentTheme

private val TabEnter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
    fadeIn(tween(210)) + slideInVertically(initialOffsetY = { it / 28 }, animationSpec = tween(240, easing = FastOutSlowInEasing))
}
private val TabExit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
    fadeOut(tween(130))
}
private val PageEnter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
    slideInHorizontally(initialOffsetX = { it / 5 }, animationSpec = tween(260, easing = FastOutSlowInEasing)) +
        fadeIn(tween(190))
}
private val PageExit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
    fadeOut(tween(140))
}
private val PagePopEnter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
    fadeIn(tween(180))
}
private val PagePopExit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
    slideOutHorizontally(targetOffsetX = { it / 5 }, animationSpec = tween(220, easing = FastOutSlowInEasing)) +
        fadeOut(tween(170))
}

// 导航：今日 / 记录（笔记+瞬间）/ 专注 / 健康（运动+习惯）/ 更多（音乐+期待+设置）
@Composable
fun LumiNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = Routes.TASKS,
        modifier = modifier,
        enterTransition = TabEnter,
        exitTransition = TabExit,
        popEnterTransition = PagePopEnter,
        popExitTransition = PagePopExit,
    ) {
        composable(Routes.TASKS) {
            TasksScreen()
        }
        composable(Routes.JOURNAL) {
            JournalScreen(
                onOpenNote = { noteId -> navController.navigate(Routes.noteEdit(noteId)) },
                onNewNote = { navController.navigate(Routes.noteEdit(0L)) },
                onOpenMomentDetail = { momentId, index ->
                    navController.navigate(Routes.momentDetail(momentId, index))
                },
            )
        }
        composable(Routes.FOCUS) {
            FocusScreen(
                onOpenPet = { navController.navigate(Routes.PET) },
                onOpenSmoke = { navController.navigate(Routes.SMOKE) },
                onOpenPrint = { navController.navigate(Routes.PRINT) },
            )
        }
        composable(Routes.HEALTH) {
            HealthScreen()
        }
        composable(Routes.MORE) {
            MoreScreen(
                onOpenMusic = { navController.navigate(Routes.MUSIC) },
                onOpenExpects = { navController.navigate(Routes.EXPECTS_PAGE) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
            )
        }

        composable(
            route = Routes.PET,
            enterTransition = PageEnter,
            exitTransition = PageExit,
            popEnterTransition = PagePopEnter,
            popExitTransition = PagePopExit,
        ) {
            PetScreen(onBack = { navController.popBackStack() })
        }
        composable(
            route = Routes.SMOKE,
            enterTransition = PageEnter,
            exitTransition = PageExit,
            popEnterTransition = PagePopEnter,
            popExitTransition = PagePopExit,
        ) {
            SmokeScreen(onBack = { navController.popBackStack() })
        }
        composable(
            route = Routes.PRINT,
            enterTransition = PageEnter,
            exitTransition = PageExit,
            popEnterTransition = PagePopEnter,
            popExitTransition = PagePopExit,
        ) {
            PrintScreen(onBack = { navController.popBackStack() })
        }
        composable(
            route = Routes.EXPECTS_PAGE,
            enterTransition = PageEnter,
            exitTransition = PageExit,
            popEnterTransition = PagePopEnter,
            popExitTransition = PagePopExit,
        ) {
            LumiAccentTheme(accent = LumiAccent.Coral) {
                ExpectScreen(onBack = { navController.popBackStack() })
            }
        }
        composable(
            route = Routes.SETTINGS,
            enterTransition = PageEnter,
            exitTransition = PageExit,
            popEnterTransition = PagePopEnter,
            popExitTransition = PagePopExit,
        ) {
            SettingsScreen(onBack = { navController.popBackStack() })
        }
        composable(
            route = Routes.MUSIC,
            enterTransition = PageEnter,
            exitTransition = PageExit,
            popEnterTransition = PagePopEnter,
            popExitTransition = PagePopExit,
        ) {
            LumiAccentTheme(accent = LumiAccent.Sage) {
                MusicScreen(onBack = { navController.popBackStack() })
            }
        }
        composable(
            route = Routes.HABITS,
            enterTransition = PageEnter,
            exitTransition = PageExit,
            popEnterTransition = PagePopEnter,
            popExitTransition = PagePopExit,
        ) {
            LumiAccentTheme(accent = LumiAccent.Sage) {
                HabitsScreen(onBack = { navController.popBackStack() })
            }
        }
        composable(
            route = Routes.NOTE_EDIT,
            arguments = listOf(
                navArgument("noteId") {
                    type = NavType.LongType
                    defaultValue = 0L
                },
            ),
            enterTransition = PageEnter,
            exitTransition = PageExit,
            popEnterTransition = PagePopEnter,
            popExitTransition = PagePopExit,
        ) { backStackEntry ->
            val noteId = backStackEntry.arguments?.getLong("noteId") ?: 0L
            NoteEditScreen(
                noteId = noteId,
                onBack = { navController.popBackStack() },
            )
        }
        composable(
            route = Routes.MOMENT_DETAIL,
            arguments = listOf(
                navArgument("momentId") { type = NavType.LongType },
                navArgument("index") {
                    type = NavType.IntType
                    defaultValue = 0
                },
            ),
            enterTransition = PageEnter,
            exitTransition = PageExit,
            popEnterTransition = PagePopEnter,
            popExitTransition = PagePopExit,
        ) { backStackEntry ->
            val momentId = backStackEntry.arguments?.getLong("momentId") ?: 0L
            val index = backStackEntry.arguments?.getInt("index") ?: 0
            MomentDetailScreen(
                momentId = momentId,
                initialIndex = index,
                onBack = { navController.popBackStack() },
            )
        }
    }
}