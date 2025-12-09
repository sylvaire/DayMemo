package com.sun.daymemo.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.sun.daymemo.model.Anniversary
import com.sun.daymemo.model.CalendarType
import com.sun.daymemo.utils.LunarUtils
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun DateDisplay(date: String) {
    val formattedDate =
            try {
                val parsedDate = LocalDate.parse(date)
                parsedDate.format(DateTimeFormatter.ofPattern("yyyy年M月d日", Locale.CHINA))
            } catch (e: Exception) {
                "无效日期"
            }

    Text(
            text = formattedDate,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
fun DateDisplay(anniversary: Anniversary) {
    val formattedDate =
            if (anniversary.calendarType == CalendarType.LUNAR) {
                "农历 ${LunarUtils.formatLunarDate(anniversary.lunarMonth, anniversary.lunarDay, anniversary.isLeapMonth)}"
            } else {
                try {
                    val parsedDate = LocalDate.parse(anniversary.date)
                    parsedDate.format(DateTimeFormatter.ofPattern("yyyy年M月d日", Locale.CHINA))
                } catch (e: Exception) {
                    anniversary.date
                }
            }

    Text(
            text = formattedDate,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}
