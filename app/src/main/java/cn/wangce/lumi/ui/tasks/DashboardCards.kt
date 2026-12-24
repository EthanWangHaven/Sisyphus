package cn.wangce.lumi.ui.tasks

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.BlurOn
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.FilterDrama
import androidx.compose.material.icons.outlined.FlashOn
import androidx.compose.material.icons.outlined.Grain
import androidx.compose.material.icons.outlined.Umbrella
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.wangce.lumi.R
import cn.wangce.lumi.ui.components.GlassCard
import cn.wangce.lumi.ui.theme.AccentInk
import cn.wangce.lumi.ui.theme.AccentPaper
import cn.wangce.lumi.ui.theme.DurState
import cn.wangce.lumi.ui.theme.LightCardBg
import cn.wangce.lumi.ui.theme.LocalDarkTheme
import cn.wangce.lumi.ui.theme.RadiusControl
import cn.wangce.lumi.ui.theme.RadiusHero
import cn.wangce.lumi.ui.theme.SpaceS
import cn.wangce.lumi.ui.theme.ShadowDark
import cn.wangce.lumi.ui.theme.ShadowLight
import cn.wangce.lumi.ui.theme.squircle
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import kotlin.math.roundToInt
import org.json.JSONObject

// ============ 天气（Open-Meteo，无 key，零依赖） ============

// 实时天气：城市 + 温度 + 条目码（显示层按语言取天气文案、按条目码取线条图标）+ 未来 4 小时预报
data class WeatherData(
    val city: String,
    val temperatureC: Int,
    val conditionCode: Int,
    val hourly: List<HourlyTemp> = emptyList(),
)

// 逐小时预报点：hour 为 24 小时制数字（列表首项为当前小时，显示「现在」）
data class HourlyTemp(
    val hour: Int,
    val conditionCode: Int,
    val temperatureC: Int,
)

// WMO weather_code → 天气条目码（0晴 1多云 2阴 3雾 4细雨 5冻雨 6雨 7雪 8雷雨）
private fun wmoToWeather(code: Int): Int = when (code) {
    0 -> 0
    1, 2 -> 1
    3 -> 2
    45, 48 -> 3
    51, 53, 55 -> 4
    56, 57, 66, 67 -> 5
    61, 63, 65, 80, 81, 82 -> 6
    71, 73, 75, 77, 85, 86 -> 7
    95, 96, 99 -> 8
    else -> 1
}

// 天气条目码 → Material 线条图标（替代 emoji，用户要求）
private fun iconForCondition(code: Int): ImageVector = when (code) {
    0 -> Icons.Outlined.WbSunny
    1 -> Icons.Outlined.FilterDrama
    2 -> Icons.Outlined.Cloud
    3 -> Icons.Outlined.BlurOn
    4 -> Icons.Outlined.Grain
    5 -> Icons.Outlined.WaterDrop
    6 -> Icons.Outlined.Umbrella
    7 -> Icons.Outlined.AcUnit
    else -> Icons.Outlined.FlashOn
}

// HttpURLConnection + org.json 拉取上海实时天气；任何异常返回 null（调用方优雅隐藏）
fun fetchWeatherFromOpenMeteo(): WeatherData? = try {
    val conn = URL(
        "https://api.open-meteo.com/v1/forecast" +
            "?latitude=31.2304&longitude=121.4737" +
            "&current=temperature_2m,weather_code" +
            "&hourly=temperature_2m,weather_code&forecast_days=2&timezone=Asia%2FShanghai",
    ).openConnection() as HttpURLConnection
    conn.connectTimeout = 8_000
    conn.readTimeout = 8_000
    val body = conn.inputStream.use { it.bufferedReader().readText() }
    conn.disconnect()
    val root = JSONObject(body)
    val current = root.getJSONObject("current")
    val condition = wmoToWeather(current.getInt("weather_code"))
    // 逐小时：定位当前小时（上海时区）索引，取未来 4 个点；定位失败则留空（UI 隐藏该行）
    val hourly = try {
        val obj = root.getJSONObject("hourly")
        val times = obj.getJSONArray("time")
        val temps = obj.getJSONArray("temperature_2m")
        val codes = obj.getJSONArray("weather_code")
        val now = LocalDateTime.now(ZoneId.of("Asia/Shanghai"))
        val key = "%04d-%02d-%02dT%02d".format(now.year, now.monthValue, now.dayOfMonth, now.hour)
        var start = -1
        for (i in 0 until times.length()) {
            if (times.getString(i).startsWith(key)) { start = i; break }
        }
        if (start >= 0 && start + 4 <= times.length()) {
            (start until start + 4).map { i ->
                HourlyTemp(
                    hour = times.getString(i).substring(11, 13).toInt(),
                    conditionCode = wmoToWeather(codes.getInt(i)),
                    temperatureC = temps.getDouble(i).roundToInt(),
                )
            }
        } else {
            emptyList()
        }
    } catch (_: Exception) {
        emptyList()
    }
    WeatherData(
        city = "上海",
        temperatureC = current.getDouble("temperature_2m").roundToInt(),
        conditionCode = condition,
        hourly = hourly,
    )
} catch (_: Exception) {
    null
}

// ============ 本周日历胶囊栏 ============

// 周一至周日 7 胶囊，今日 = 墨黑实底（黑即强调，全 App 不用彩色渐变大色块）
@Composable
fun WeekBar() {
    val dark = LocalDarkTheme.current
    val today = remember { LocalDate.now() }
    val days = remember(today) {
        (0..6).map { offset ->
            today.minusDays((today.dayOfWeek.value - 1 - offset).toLong())
        }
    }
    // 今日墨黑锚点：浅色墨底白字，深色纸白底墨字
    val todayBg = MaterialTheme.colorScheme.tertiary
    val todayFg = Color.White
    // 周几标签（按当前语言取 一/二/… 或 Mon/Tue/…）
    val weekLabels = listOf(
        stringResource(R.string.s7941da),
        stringResource(R.string.s2d8be2),
        stringResource(R.string.se662ff),
        stringResource(R.string.s21716c),
        stringResource(R.string.s1fcc29),
        stringResource(R.string.s61b453),
        stringResource(R.string.s3edddd),
    )
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 20,
        elevation = 1,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            days.forEach { day ->
                val isToday = day == today
                val bg by animateColorAsState(
                    targetValue = if (isToday) todayBg else Color.Transparent,
                    animationSpec = tween(DurState),
                    label = "weekBg",
                )
                val cellShape = squircle(RadiusControl)
                val modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .then(
                        if (isToday) {
                            Modifier.shadow(
                                4.dp,
                                cellShape,
                                spotColor = if (dark) ShadowDark else ShadowLight,
                            )
                        } else {
                            Modifier
                        },
                    )
                    .clip(cellShape)
                    .background(bg)
                Column(
                    modifier = modifier,
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = weekLabels[day.dayOfWeek.value - 1],
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isToday) {
                            todayFg.copy(alpha = 0.72f)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                    Text(
                        text = day.dayOfMonth.toString(),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isToday) todayFg else MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

// ============ hero 主卡 ============

// 首页 hero 卡（对标组5 灰底白卡）：纯白卡 + 墨色大数字 + 极细描边（去掉蓝渐变与蓝投影，回归单强调色纪律）
// 内容：问候语（长按编辑）+ 今日待办大数字 + 进度条；右侧实时天气，底部逐小时预报
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ProgressWeatherCard(
    pending: Int,
    done: Int,
    weather: WeatherData?,
    greeting: String,
    onEditGreeting: () -> Unit = {},
) {
    val accent = MaterialTheme.colorScheme.tertiary
    val ringTrack = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    val total = pending + done
    val fraction = if (total == 0) 0f else done.toFloat() / total
    val animatedFraction by animateFloatAsState(
        targetValue = fraction,
        animationSpec = tween(520, easing = FastOutSlowInEasing),
        label = "heroProgress",
    )

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 24,
        elevation = 4,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = greeting,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.combinedClickable(
                            onClick = {},
                            onLongClick = onEditGreeting,
                        ),
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = stringResource(R.string.today_overview_label),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (weather != null) {
                    WeatherBadge(weather)
                }
            }

            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier.size(112.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = 10.dp.toPx()
                        drawArc(
                            color = ringTrack,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round),
                        )
                        drawArc(
                            color = accent,
                            startAngle = -90f,
                            sweepAngle = 360f * animatedFraction,
                            useCenter = false,
                            style = Stroke(width = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round),
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$pending",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "$done/$total",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(Modifier.width(18.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.today_todo),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (total == 0) {
                            stringResource(R.string.s48c14f)
                        } else {
                            stringResource(R.string.todo_progress_fmt, done, total)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(percent = 50))
                            .background(accent.copy(alpha = 0.12f))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.today_focus_label),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = accent,
                        )
                    }
                }
            }

            if (weather != null && weather.hourly.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    weather.hourly.forEachIndexed { index, h ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (index == 0) accent.copy(alpha = 0.10f)
                                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.035f),
                                )
                                .padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = "%02d:00".format(h.hour),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (index == 0) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (index == 0) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                            Spacer(Modifier.height(5.dp))
                            Icon(
                                imageVector = iconForCondition(h.conditionCode),
                                contentDescription = null,
                                tint = if (index == 0) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "${h.temperatureC}°",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherBadge(weather: WeatherData) {
    val condLabel = when (weather.conditionCode) {
        0 -> stringResource(R.string.seabe42)
        1 -> stringResource(R.string.s786139)
        2 -> stringResource(R.string.sca4062)
        3 -> stringResource(R.string.s090606)
        4 -> stringResource(R.string.s42b8a6)
        5 -> stringResource(R.string.sa65bb4)
        6 -> stringResource(R.string.s954337)
        7 -> stringResource(R.string.sc4fccd)
        else -> stringResource(R.string.sb2df13)
    }
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(percent = 50))
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.055f))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = iconForCondition(weather.conditionCode),
            contentDescription = condLabel,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = "${weather.temperatureC}°",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = condLabel,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

// 右侧天气列：线条图标 + 温度/描述（hero 白卡内统一墨色层级）
@Composable
private fun WeatherColumn(weather: WeatherData) {
    // 天气条目码 → 按当前语言的天气文案
    val condLabel = when (weather.conditionCode) {
        0 -> stringResource(R.string.seabe42)
        1 -> stringResource(R.string.s786139)
        2 -> stringResource(R.string.sca4062)
        3 -> stringResource(R.string.s090606)
        4 -> stringResource(R.string.s42b8a6)
        5 -> stringResource(R.string.sa65bb4)
        6 -> stringResource(R.string.s954337)
        7 -> stringResource(R.string.sc4fccd)
        else -> stringResource(R.string.sb2df13)
    }
    val fg = MaterialTheme.colorScheme.onSurface
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = iconForCondition(weather.conditionCode),
            contentDescription = condLabel,
            tint = fg,
            modifier = Modifier.size(32.dp),
        )
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = "${weather.temperatureC}°",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
                color = fg,
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = condLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 3.dp),
            )
        }
    }
}

// 天气未获取到时的占位装饰：圆环 + 圆角方块 + 小圆（墨色 alpha 层级）
@Composable
private fun GeometryDecoration() {
    val ink = MaterialTheme.colorScheme.onSurface
    Canvas(modifier = Modifier.size(width = 92.dp, height = 64.dp)) {
        drawCircle(
            color = ink.copy(alpha = 0.55f),
            radius = 22.dp.toPx(),
            center = Offset(30.dp.toPx(), 30.dp.toPx()),
            style = Stroke(width = 10.dp.toPx()),
        )
        drawRoundRect(
            color = ink.copy(alpha = 0.22f),
            topLeft = Offset(60.dp.toPx(), 8.dp.toPx()),
            size = Size(26.dp.toPx(), 26.dp.toPx()),
            cornerRadius = CornerRadius(8.dp.toPx()),
        )
        drawCircle(
            color = ink.copy(alpha = 0.10f),
            radius = 7.dp.toPx(),
            center = Offset(24.dp.toPx(), 56.dp.toPx()),
        )
    }
}
