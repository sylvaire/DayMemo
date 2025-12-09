package com.sun.daymemo.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sun.daymemo.model.Anniversary
import com.sun.daymemo.ui.theme.DayMemoTheme

@Composable
fun DaysRemainingBadge(
        days: Int,
        yearly: Boolean = false,
        monthly: Boolean = false,
        weekly: Boolean = false
) {
        val repeatable = yearly || monthly || weekly
        DisplayDaysRemainingBadge(days, repeatable)
}

@Composable
fun DaysRemainingBadge(anniversary: Anniversary) {
        val days = anniversary.calculateDaysRemaining()
        val repeatable = anniversary.yearly || anniversary.monthly || anniversary.weekly
        DisplayDaysRemainingBadge(days, repeatable)
}

@Composable
private fun DisplayDaysRemainingBadge(days: Int, repeatable: Boolean) {
        val isToday = days == 0
        val isPast = days < 0 && !repeatable

        // 今天的徽章有动画效果
        val infiniteTransition = rememberInfiniteTransition(label = "badgePulse")
        val pulseAlpha by
                infiniteTransition.animateFloat(
                        initialValue = 0.8f,
                        targetValue = 1f,
                        animationSpec =
                                infiniteRepeatable(
                                        animation = tween(800, easing = LinearEasing),
                                        repeatMode = RepeatMode.Reverse
                                ),
                        label = "pulseAlpha"
                )

        val (text, gradientColors, textColor) =
                when {
                        isToday ->
                                Triple(
                                        "今天",
                                        listOf(Color(0xFFFF6B6B), Color(0xFFFF8E53)),
                                        Color.White
                                )
                        isPast ->
                                Triple(
                                        "已过 ${-days}天",
                                        listOf(
                                                MaterialTheme.colorScheme.errorContainer,
                                                MaterialTheme.colorScheme.errorContainer
                                        ),
                                        MaterialTheme.colorScheme.onErrorContainer
                                )
                        days <= 7 ->
                                Triple(
                                        "剩余 $days 天",
                                        listOf(Color(0xFFFFB347), Color(0xFFFFCC70)),
                                        Color.White
                                )
                        days <= 30 ->
                                Triple(
                                        "剩余 $days 天",
                                        listOf(
                                                MaterialTheme.colorScheme.primaryContainer,
                                                MaterialTheme.colorScheme.primaryContainer
                                        ),
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                )
                        else ->
                                Triple(
                                        "剩余 $days 天",
                                        listOf(
                                                MaterialTheme.colorScheme.surfaceVariant,
                                                MaterialTheme.colorScheme.surfaceVariant
                                        ),
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                )
                }

        Box(
                modifier =
                        Modifier.clip(RoundedCornerShape(20.dp))
                                .background(
                                        brush = Brush.horizontalGradient(gradientColors),
                                        alpha = if (isToday) pulseAlpha else 1f
                                )
                                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
                Text(
                        text = text,
                        color = textColor,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight =
                                if (isToday || days <= 7) FontWeight.Bold else FontWeight.Medium
                )
        }
}

@Preview
@Composable
fun DaysRemainingBadgePreview() {
        DayMemoTheme {
                Column {
                        DaysRemainingBadge(0)
                        Spacer(modifier = Modifier.padding(4.dp))
                        DaysRemainingBadge(3, yearly = true)
                        Spacer(modifier = Modifier.padding(4.dp))
                        DaysRemainingBadge(15, monthly = true)
                        Spacer(modifier = Modifier.padding(4.dp))
                        DaysRemainingBadge(45)
                        Spacer(modifier = Modifier.padding(4.dp))
                        DaysRemainingBadge(-3, monthly = false)
                }
        }
}
