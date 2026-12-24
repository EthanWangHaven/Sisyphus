package cn.wangce.lumi

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.graphics.Color as AndroidColor
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.os.LocaleList
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import cn.wangce.lumi.data.settings.AppLanguage
import cn.wangce.lumi.data.settings.ThemeStore
import cn.wangce.lumi.navigation.LumiNavGraph
import cn.wangce.lumi.navigation.Routes
import cn.wangce.lumi.ui.components.BottomNavBar
import cn.wangce.lumi.ui.components.LumiAmbientBackground
import cn.wangce.lumi.ui.theme.LumiTheme
import cn.wangce.lumi.ui.theme.ThemeMode
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

// 单 Activity：读取主题偏好 → LumiTheme → 氛围背景 + 导航 + 悬浮底栏
// 语言：attachBaseContext 按偏好包一层 locale，切换语言后 recreate() 生效
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var themeStore: ThemeStore

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(newBase.wrapAppLocale(ThemeStore(newBase).currentLanguage()))
    }

    private fun Context.wrapAppLocale(lang: AppLanguage): Context {
        val tag = lang.tag ?: return this
        val config = Configuration(resources.configuration)
        config.setLocales(LocaleList(java.util.Locale.forLanguageTag(tag)))
        return createConfigurationContext(config)
    }

    override fun onPostResume() {
        super.onPostResume()
        // Activity recreate 后 WindowManager 可能在首帧重新应用默认 inset；
        // 恢复后补一次配置，确保内容真正铺满到系统栏下方。
        window.decorView.post {
            if (!isFinishing && !isDestroyed) {
                configureEdgeToEdge(this, themeStore.isDarkNow())
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 在 setContent 之前按同步偏好确定系统栏明暗，避免首帧白条。
        configureEdgeToEdge(this, themeStore.isDarkNow())
        setContent {
            val themeMode by themeStore.themeMode.collectAsState(
                initial = themeStore.currentThemeMode(),
            )
            val fontBoost by themeStore.fontBoost.collectAsState(initial = 0)
            val fontScale by themeStore.fontScale.collectAsState(initial = 100)
            LumiTheme(themeMode = themeMode, fontBoost = fontBoost, fontScale = fontScale) {
                val darkTheme = when (themeMode) {
                    ThemeMode.LIGHT -> false
                    ThemeMode.DARK -> true
                    ThemeMode.SYSTEM -> isSystemInDarkTheme()
                }
                val view = LocalView.current
                LaunchedEffect(darkTheme) {
                    (view.context.findActivity() as? ComponentActivity)?.let { activity ->
                        // Activity recreate（语言切换等）后重新声明一次 edge-to-edge，
                        // 防止新窗口沿用默认的 decorFitsSystemWindows 状态而露出系统栏底色。
                        configureEdgeToEdge(activity, darkTheme)
                    }
                }
                // 开屏动画：图标缩放淡入 → 整体淡出
                SplashOverlay(darkTheme = darkTheme) {
                    LumiRoot(darkTheme = darkTheme)
                }
            }
        }
    }

}

private fun configureEdgeToEdge(activity: ComponentActivity, dark: Boolean) {
    val transparent = AndroidColor.TRANSPARENT
    val style = if (dark) {
        SystemBarStyle.dark(transparent)
    } else {
        SystemBarStyle.light(transparent, transparent)
    }
    activity.enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
    applySystemBarAppearance(activity, dark)
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Suppress("DEPRECATION")
private fun applySystemBarAppearance(activity: ComponentActivity, dark: Boolean) {
    val window = activity.window
    val decorView = window.decorView
    // 窗口底色跟随应用主题，覆盖 Activity 重建/转场瞬间可能露出的默认浅色底板。
    window.setBackgroundDrawable(
        ColorDrawable(if (dark) 0xFF101521.toInt() else 0xFFF5F7FB.toInt()),
    )
    WindowCompat.setDecorFitsSystemWindows(window, false)
    // Android 15 对 target 35 的 Activity 启用强制 edge-to-edge；部分系统版本在
    // recreate 后会恢复默认 fitInsets，因此这里再次显式清空窗口 fit 区域。
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        window.attributes = window.attributes.apply {
            fitInsetsTypes = 0
            fitInsetsSides = 0
        }
    }
    window.statusBarColor = AndroidColor.TRANSPARENT
    window.navigationBarColor = AndroidColor.TRANSPARENT
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        window.isStatusBarContrastEnforced = false
        window.isNavigationBarContrastEnforced = false
    }
    @Suppress("DEPRECATION")
    run {
        decorView.systemUiVisibility = decorView.systemUiVisibility or
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
    }
    WindowCompat.getInsetsController(window, decorView).apply {
        isAppearanceLightStatusBars = !dark
        isAppearanceLightNavigationBars = !dark
    }
}

@Composable
fun LumiRoot(darkTheme: Boolean) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.TASKS
    val showBottomBar = Routes.topLevel.contains(currentRoute)

    // 导航图内容层：底部导航栏用它做 backdrop 磨砂模糊（每帧录制页面绘制）
    val navContentLayer = rememberGraphicsLayer()
    var navGraphSize by remember { mutableStateOf(IntSize.Zero) }

    // 氛围渐变与页面内容一起录制，底栏液态玻璃才能同时折射背景和页面内容。
    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .onGloballyPositioned { navGraphSize = it.size }
                .drawWithContent {
                    navContentLayer.record(navGraphSize) { this@drawWithContent.drawContent() }
                    drawContent()
                },
        ) {
            LumiAmbientBackground(
                dark = darkTheme,
                modifier = Modifier.matchParentSize(),
            )
            LumiNavGraph(
                navController = navController,
                modifier = Modifier.matchParentSize(),
            )
        }

        if (showBottomBar) {
            BottomNavBar(
                currentRoute = currentRoute,
                contentLayer = navContentLayer,
                modifier = Modifier.align(Alignment.BottomCenter),
                onNavigate = { route ->
                    when {
                        currentRoute == route -> Unit
                        route == Routes.TASKS ->
                            navController.popBackStack(Routes.TASKS, false)
                        else -> navController.navigate(route) {
                            launchSingleTop = true
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            restoreState = true
                        }
                    }
                },
            )
        }
    }
}

// 开屏动画：居中 App 图标（白圆底 + 西西弗斯石）缩放淡入，随后整体淡出露出主页
@Composable
private fun SplashOverlay(darkTheme: Boolean, content: @Composable () -> Unit) {
    var phase by remember { mutableIntStateOf(0) } // 0=展示 1=淡出中 2=已移除
    val iconScale = remember { Animatable(0.85f) }
    val iconAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch { iconScale.animateTo(1f, tween(650, easing = FastOutSlowInEasing)) }
        launch { iconAlpha.animateTo(1f, tween(450)) }
        delay(900)
        phase = 1
        delay(360)
        phase = 2
    }

    val overlayAlpha by animateFloatAsState(
        targetValue = if (phase == 0) 1f else 0f,
        animationSpec = tween(350),
        label = "splashOverlay",
    )

    Box(modifier = Modifier.fillMaxSize()) {
        content()
        if (phase < 2) {
            // 与系统闪屏同底色（浅 #F5F5F7 / 深 #1C1C1E），衔接无跳变
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = overlayAlpha }
                    .background(if (darkTheme) Color(0xFF1C1C1E) else Color(0xFFF5F5F7)),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(104.dp)
                            .graphicsLayer {
                                scaleX = iconScale.value
                                scaleY = iconScale.value
                                alpha = iconAlpha.value
                            }
                            .clip(CircleShape)
                            .background(Color.White)
                            .padding(20.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_launcher_foreground),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    Spacer(Modifier.height(18.dp))
                    Text(
                        text = "Sisyphus",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.graphicsLayer { alpha = iconAlpha.value },
                    )
                }
            }
        }
    }
}