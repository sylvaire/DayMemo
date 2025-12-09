package com.sun.daymemo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sun.daymemo.model.Anniversary
import com.sun.daymemo.ui.theme.DayMemoTheme

/** 节日主题配置 */
data class FestivalTheme(
        val gradientColors: List<Color>,
        val pattern: @Composable () -> Unit,
        val greeting: String
)

/** 根据纪念日名称获取节日主题 */
fun getFestivalTheme(anniversaryNames: List<String>): FestivalTheme {
        val name = anniversaryNames.firstOrNull()?.lowercase() ?: ""

        return when {
                // 春节
                name.contains("春节") ||
                        name.contains("新年") ||
                        name.contains("过年") ||
                        name.contains("除夕") ->
                        FestivalTheme(
                                gradientColors =
                                        listOf(
                                                Color(0xFFE53935),
                                                Color(0xFFFF5722),
                                                Color(0xFFFFB300)
                                        ),
                                pattern = { SpringFestivalPattern() },
                                greeting = "🧧 恭喜发财，万事如意！"
                        )
                // 元宵节
                name.contains("元宵") || name.contains("上元") ->
                        FestivalTheme(
                                gradientColors =
                                        listOf(
                                                Color(0xFFFF7043),
                                                Color(0xFFFFAB40),
                                                Color(0xFFFFE082)
                                        ),
                                pattern = { LanternFestivalPattern() },
                                greeting = "🏮 元宵快乐，团团圆圆！"
                        )
                // 清明节
                name.contains("清明") ->
                        FestivalTheme(
                                gradientColors =
                                        listOf(
                                                Color(0xFF66BB6A),
                                                Color(0xFF81C784),
                                                Color(0xFFA5D6A7)
                                        ),
                                pattern = { QingmingPattern() },
                                greeting = "🌿 踏青好时节"
                        )
                // 端午节
                name.contains("端午") || name.contains("粽子") ->
                        FestivalTheme(
                                gradientColors =
                                        listOf(
                                                Color(0xFF26A69A),
                                                Color(0xFF4DB6AC),
                                                Color(0xFF80CBC4)
                                        ),
                                pattern = { DragonBoatPattern() },
                                greeting = "🐲 端午安康！"
                        )
                // 中秋节
                name.contains("中秋") || name.contains("月饼") ->
                        FestivalTheme(
                                gradientColors =
                                        listOf(
                                                Color(0xFFFF9800),
                                                Color(0xFFFFC107),
                                                Color(0xFFFFE082)
                                        ),
                                pattern = { MidAutumnPattern() },
                                greeting = "🥮 月圆人团圆！"
                        )
                // 重阳节
                name.contains("重阳") || name.contains("登高") ->
                        FestivalTheme(
                                gradientColors =
                                        listOf(
                                                Color(0xFFFFB74D),
                                                Color(0xFFFFD54F),
                                                Color(0xFFFFE082)
                                        ),
                                pattern = { ChongyangPattern() },
                                greeting = "🏔️ 登高望远，健康长寿！"
                        )
                // 国庆节
                name.contains("国庆") ->
                        FestivalTheme(
                                gradientColors =
                                        listOf(
                                                Color(0xFFE53935),
                                                Color(0xFFFF5252),
                                                Color(0xFFFF8A80)
                                        ),
                                pattern = { NationalDayPattern() },
                                greeting = "🇨🇳 祖国万岁！"
                        )
                // 劳动节
                name.contains("劳动") || name.contains("五一") ->
                        FestivalTheme(
                                gradientColors =
                                        listOf(
                                                Color(0xFF42A5F5),
                                                Color(0xFF64B5F6),
                                                Color(0xFF90CAF9)
                                        ),
                                pattern = { LaborDayPattern() },
                                greeting = "💪 劳动最光荣！"
                        )
                // 儿童节
                name.contains("儿童") || name.contains("六一") ->
                        FestivalTheme(
                                gradientColors =
                                        listOf(
                                                Color(0xFFFF7043),
                                                Color(0xFFFFAB40),
                                                Color(0xFFFFD54F)
                                        ),
                                pattern = { GenericCelebrationPattern() },
                                greeting = "🎈 六一快乐！"
                        )
                // 教师节
                name.contains("教师") ->
                        FestivalTheme(
                                gradientColors =
                                        listOf(
                                                Color(0xFF7E57C2),
                                                Color(0xFF9575CD),
                                                Color(0xFFB39DDB)
                                        ),
                                pattern = { GenericCelebrationPattern() },
                                greeting = "🌹 感谢师恩！"
                        )
                // 圣诞节
                name.contains("圣诞") || name.contains("平安夜") ->
                        FestivalTheme(
                                gradientColors =
                                        listOf(
                                                Color(0xFF2E7D32),
                                                Color(0xFF43A047),
                                                Color(0xFF66BB6A)
                                        ),
                                pattern = { ChristmasPattern() },
                                greeting = "🎄 Merry Christmas!"
                        )
                // 万圣节
                name.contains("万圣") || name.contains("halloween") ->
                        FestivalTheme(
                                gradientColors =
                                        listOf(
                                                Color(0xFFFF6F00),
                                                Color(0xFFFF8F00),
                                                Color(0xFFFFA726)
                                        ),
                                pattern = { GenericCelebrationPattern() },
                                greeting = "🎃 Happy Halloween!"
                        )
                // 感恩节
                name.contains("感恩") ->
                        FestivalTheme(
                                gradientColors =
                                        listOf(
                                                Color(0xFFFF8A65),
                                                Color(0xFFFFAB91),
                                                Color(0xFFFFCCBC)
                                        ),
                                pattern = { GenericCelebrationPattern() },
                                greeting = "🦃 感恩有你！"
                        )
                // 母亲节
                name.contains("母亲") ->
                        FestivalTheme(
                                gradientColors =
                                        listOf(
                                                Color(0xFFEC407A),
                                                Color(0xFFF48FB1),
                                                Color(0xFFF8BBD9)
                                        ),
                                pattern = { WeddingPattern() },
                                greeting = "💐 妈妈我爱你！"
                        )
                // 父亲节
                name.contains("父亲") ->
                        FestivalTheme(
                                gradientColors =
                                        listOf(
                                                Color(0xFF5C6BC0),
                                                Color(0xFF7986CB),
                                                Color(0xFF9FA8DA)
                                        ),
                                pattern = { GenericCelebrationPattern() },
                                greeting = "👔 爸爸辛苦了！"
                        )
                // 生日
                name.contains("生日") ->
                        FestivalTheme(
                                gradientColors =
                                        listOf(
                                                Color(0xFFE91E63),
                                                Color(0xFF9C27B0),
                                                Color(0xFFCE93D8)
                                        ),
                                pattern = { BirthdayPattern() },
                                greeting = "🎂 生日快乐！"
                        )
                // 结婚纪念日
                name.contains("结婚") || name.contains("婚礼") ->
                        FestivalTheme(
                                gradientColors =
                                        listOf(
                                                Color(0xFFF44336),
                                                Color(0xFFE91E63),
                                                Color(0xFFF8BBD9)
                                        ),
                                pattern = { WeddingPattern() },
                                greeting = "💕 幸福美满！"
                        )
                // 情人节/七夕
                name.contains("情人节") || name.contains("七夕") || name.contains("520") ->
                        FestivalTheme(
                                gradientColors =
                                        listOf(
                                                Color(0xFFE91E63),
                                                Color(0xFFFF4081),
                                                Color(0xFFF8BBD9)
                                        ),
                                pattern = { WeddingPattern() },
                                greeting = "💝 甜蜜幸福！"
                        )
                // 纪念日（通用）
                name.contains("纪念") ->
                        FestivalTheme(
                                gradientColors =
                                        listOf(
                                                Color(0xFF7E57C2),
                                                Color(0xFF9575CD),
                                                Color(0xFFB39DDB)
                                        ),
                                pattern = { GenericCelebrationPattern() },
                                greeting = "✨ 值得纪念的日子"
                        )
                // 默认
                else ->
                        FestivalTheme(
                                gradientColors =
                                        listOf(
                                                Color(0xFFFF6B6B),
                                                Color(0xFFFFB347),
                                                Color(0xFFFFD93D)
                                        ),
                                pattern = { GenericCelebrationPattern() },
                                greeting = "🎉 今天是特别的日子！"
                        )
        }
}

/** 庆祝横幅组件 */
@Composable
fun CelebrationBanner(todayAnniversaries: List<Anniversary>, modifier: Modifier = Modifier) {
        if (todayAnniversaries.isEmpty()) return

        val anniversaryNames = todayAnniversaries.map { it.name }
        val theme = getFestivalTheme(anniversaryNames)

        Box(
                modifier =
                        modifier.fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(brush = Brush.horizontalGradient(theme.gradientColors))
        ) {
                // 背景图案层
                Box(modifier = Modifier.matchParentSize()) { theme.pattern() }

                // 内容层
                Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                        imageVector = Icons.Filled.Celebration,
                                        contentDescription = null,
                                        modifier = Modifier.size(32.dp),
                                        tint = Color.White
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                        Text(
                                                text = anniversaryNames.joinToString("、"),
                                                style = MaterialTheme.typography.titleLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                        )
                                }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                                text = theme.greeting,
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.White.copy(alpha = 0.9f)
                        )
                }
        }
}

@Preview
@Composable
fun CelebrationBannerPreview() {
        DayMemoTheme {
                Column {
                        CelebrationBanner(
                                todayAnniversaries =
                                        listOf(
                                                Anniversary(
                                                        id = 1,
                                                        name = "春节",
                                                        date = "2024-02-10"
                                                )
                                        ),
                                modifier = Modifier.padding(16.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        CelebrationBanner(
                                todayAnniversaries =
                                        listOf(
                                                Anniversary(
                                                        id = 2,
                                                        name = "生日",
                                                        date = "2024-12-09"
                                                )
                                        ),
                                modifier = Modifier.padding(16.dp)
                        )
                }
        }
}
