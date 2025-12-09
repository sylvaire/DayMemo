package com.sun.daymemo.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sun.daymemo.model.Anniversary
import com.sun.daymemo.ui.theme.DayMemoTheme

@Composable
fun AnniversaryItem(anniversary: Anniversary, onItemClick: () -> Unit) {
        val interactionSource = remember { MutableInteractionSource() }
        val isPressed by interactionSource.collectIsPressedAsState()

        val scale by
                animateFloatAsState(
                        targetValue = if (isPressed) 0.98f else 1f,
                        animationSpec = tween(100),
                        label = "scale"
                )

        val isToday = anniversary.calculateDaysRemaining() == 0

        // 今天的纪念日有特殊动画
        val infiniteTransition = rememberInfiniteTransition(label = "todayGlow")
        val glowAlpha by
                infiniteTransition.animateFloat(
                        initialValue = 0.3f,
                        targetValue = 0.6f,
                        animationSpec =
                                infiniteRepeatable(
                                        animation = tween(1200, easing = LinearEasing),
                                        repeatMode = RepeatMode.Reverse
                                ),
                        label = "glowAlpha"
                )

        Card(
                modifier =
                        Modifier.fillMaxWidth()
                                .graphicsLayer {
                                        scaleX = scale
                                        scaleY = scale
                                }
                                .shadow(
                                        elevation = if (isToday) 8.dp else 2.dp,
                                        shape = RoundedCornerShape(16.dp),
                                        ambientColor =
                                                if (isToday)
                                                        MaterialTheme.colorScheme.primary.copy(
                                                                alpha = 0.3f
                                                        )
                                                else Color.Black.copy(alpha = 0.1f),
                                        spotColor =
                                                if (isToday)
                                                        MaterialTheme.colorScheme.primary.copy(
                                                                alpha = 0.3f
                                                        )
                                                else Color.Black.copy(alpha = 0.1f)
                                )
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(
                                        interactionSource = interactionSource,
                                        indication = null
                                ) { onItemClick() },
                colors =
                        CardDefaults.cardColors(
                                containerColor =
                                        if (isToday)
                                                MaterialTheme.colorScheme.primaryContainer.copy(
                                                        alpha = 0.3f
                                                )
                                        else MaterialTheme.colorScheme.surface
                        ),
                shape = RoundedCornerShape(16.dp)
        ) {
                Box {
                        // 今天的纪念日有渐变边框效果
                        if (isToday) {
                                Box(
                                        modifier =
                                                Modifier.matchParentSize()
                                                        .background(
                                                                brush =
                                                                        Brush.horizontalGradient(
                                                                                colors =
                                                                                        listOf(
                                                                                                MaterialTheme
                                                                                                        .colorScheme
                                                                                                        .primary
                                                                                                        .copy(
                                                                                                                alpha =
                                                                                                                        glowAlpha *
                                                                                                                                0.2f
                                                                                                        ),
                                                                                                MaterialTheme
                                                                                                        .colorScheme
                                                                                                        .tertiary
                                                                                                        .copy(
                                                                                                                alpha =
                                                                                                                        glowAlpha *
                                                                                                                                0.15f
                                                                                                        ),
                                                                                                MaterialTheme
                                                                                                        .colorScheme
                                                                                                        .primary
                                                                                                        .copy(
                                                                                                                alpha =
                                                                                                                        glowAlpha *
                                                                                                                                0.1f
                                                                                                        )
                                                                                        )
                                                                        )
                                                        )
                                )
                        }

                        Row(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                        ) {
                                // 左侧装饰条
                                Box(
                                        modifier =
                                                Modifier.size(4.dp, 48.dp)
                                                        .clip(RoundedCornerShape(2.dp))
                                                        .background(
                                                                if (isToday)
                                                                        MaterialTheme.colorScheme
                                                                                .primary
                                                                else
                                                                        MaterialTheme.colorScheme
                                                                                .outline.copy(
                                                                                alpha = 0.3f
                                                                        )
                                                        )
                                )

                                Spacer(modifier = Modifier.size(14.dp))

                                // 主内容
                                Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                        Row(
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.fillMaxWidth()
                                        ) {
                                                Text(
                                                        text = anniversary.name,
                                                        style =
                                                                MaterialTheme.typography
                                                                        .titleMedium,
                                                        fontWeight = FontWeight.SemiBold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier =
                                                                Modifier.weight(1f)
                                                                        .padding(end = 12.dp),
                                                        color =
                                                                if (isToday)
                                                                        MaterialTheme.colorScheme
                                                                                .primary
                                                                else
                                                                        MaterialTheme.colorScheme
                                                                                .onSurface
                                                )
                                                DaysRemainingBadge(anniversary)
                                        }

                                        DateDisplay(anniversary)

                                        anniversary.notes?.takeIf { it.isNotBlank() }?.let { notes
                                                ->
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                        text = notes,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color =
                                                                MaterialTheme.colorScheme
                                                                        .onSurfaceVariant,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                )
                                        }
                                }

                                // 右侧箭头
                                Box(
                                        modifier =
                                                Modifier.size(32.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                                MaterialTheme.colorScheme
                                                                        .surfaceVariant.copy(
                                                                        alpha = 0.5f
                                                                )
                                                        ),
                                        contentAlignment = Alignment.Center
                                ) {
                                        Icon(
                                                imageVector = Icons.Rounded.ChevronRight,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(20.dp)
                                        )
                                }
                        }
                }
        }
}

@Preview
@Composable
fun AnniversaryItemPreview() {
        DayMemoTheme {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        AnniversaryItem(
                                anniversary =
                                        Anniversary(
                                                id = 1,
                                                name = "测试项目",
                                                date = "2024-01-01",
                                                notes = "这是一个测试备注",
                                                calendarType =
                                                        com.sun.daymemo.model.CalendarType.GREGORIAN
                                        ),
                                onItemClick = {}
                        )
                }
        }
}

@Preview
@Composable
fun AnniversaryLunarItemPreview() {
        DayMemoTheme {
                AnniversaryItem(
                        anniversary =
                                Anniversary(
                                        id = 2,
                                        name = "春节",
                                        date = "",
                                        notes = "农历新年",
                                        calendarType = com.sun.daymemo.model.CalendarType.LUNAR,
                                        lunarMonth = 1,
                                        lunarDay = 1,
                                        yearly = true
                                ),
                        onItemClick = {}
                )
        }
}
