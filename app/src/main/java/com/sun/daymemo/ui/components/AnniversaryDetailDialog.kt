package com.sun.daymemo.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.icons.automirrored.outlined.Notes
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EventRepeat
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.sun.daymemo.model.Anniversary
import kotlin.math.sin

/** 纪念日详情对话框 */
@Composable
fun AnniversaryDetailDialog(
        anniversary: Anniversary,
        onDismiss: () -> Unit,
        onEdit: (Anniversary) -> Unit = {},
        onDelete: (Anniversary) -> Unit = {}
) {
        var showDeleteConfirmDialog by remember { mutableStateOf(false) }
        var visible by remember { mutableStateOf(false) }

        val isToday = anniversary.calculateDaysRemaining() == 0
        val theme = if (isToday) getFestivalTheme(listOf(anniversary.name)) else null

        // 入场动画
        LaunchedEffect(Unit) { visible = true }

        // 闪烁动画
        val infiniteTransition = rememberInfiniteTransition(label = "dialogShimmer")
        val shimmerOffset by
                infiniteTransition.animateFloat(
                        initialValue = 0f,
                        targetValue = 1f,
                        animationSpec =
                                infiniteRepeatable(
                                        animation = tween(2000, easing = LinearEasing),
                                        repeatMode = RepeatMode.Reverse
                                ),
                        label = "shimmerOffset"
                )

        Dialog(
                onDismissRequest = onDismiss,
                properties =
                        DialogProperties(
                                dismissOnBackPress = true,
                                dismissOnClickOutside = true,
                                usePlatformDefaultWidth = false
                        )
        ) {
                Box(
                        modifier =
                                Modifier.fillMaxSize()
                                        .background(Color.Black.copy(alpha = 0.6f))
                                        .clickable(
                                                interactionSource =
                                                        remember { MutableInteractionSource() },
                                                indication = null
                                        ) { onDismiss() }
                ) {
                        AnimatedVisibility(
                                visible = visible,
                                enter =
                                        fadeIn(animationSpec = tween(200)) +
                                                scaleIn(
                                                        initialScale = 0.9f,
                                                        animationSpec = spring(dampingRatio = 0.8f)
                                                ),
                                exit = fadeOut() + scaleOut(),
                                modifier = Modifier.align(Alignment.Center)
                        ) {
                                Card(
                                        modifier =
                                                Modifier.fillMaxWidth(0.92f)
                                                        .padding(16.dp)
                                                        .clickable(
                                                                interactionSource =
                                                                        remember {
                                                                                MutableInteractionSource()
                                                                        },
                                                                indication = null
                                                        ) { /* 阻止点击穿透 */},
                                        colors =
                                                CardDefaults.cardColors(
                                                        containerColor =
                                                                MaterialTheme.colorScheme.surface
                                                ),
                                        shape = RoundedCornerShape(24.dp),
                                        elevation =
                                                CardDefaults.cardElevation(defaultElevation = 8.dp)
                                ) {
                                        Column {
                                                // 顶部装饰区域
                                                Box(
                                                        modifier =
                                                                Modifier.fillMaxWidth()
                                                                        .height(
                                                                                if (isToday) 100.dp
                                                                                else 60.dp
                                                                        )
                                                                        .clip(
                                                                                RoundedCornerShape(
                                                                                        topStart =
                                                                                                24.dp,
                                                                                        topEnd =
                                                                                                24.dp
                                                                                )
                                                                        )
                                                ) {
                                                        if (isToday && theme != null) {
                                                                // 庆祝背景
                                                                Box(
                                                                        modifier =
                                                                                Modifier.matchParentSize()
                                                                                        .background(
                                                                                                brush =
                                                                                                        Brush.horizontalGradient(
                                                                                                                theme.gradientColors
                                                                                                        )
                                                                                        )
                                                                )
                                                                // 动态光晕
                                                                Canvas(
                                                                        modifier =
                                                                                Modifier.matchParentSize()
                                                                ) {
                                                                        val width = size.width
                                                                        val height = size.height
                                                                        drawCircle(
                                                                                brush =
                                                                                        Brush.radialGradient(
                                                                                                colors =
                                                                                                        listOf(
                                                                                                                Color.White
                                                                                                                        .copy(
                                                                                                                                alpha =
                                                                                                                                        0.3f
                                                                                                                        ),
                                                                                                                Color.Transparent
                                                                                                        ),
                                                                                                center =
                                                                                                        Offset(
                                                                                                                width *
                                                                                                                        shimmerOffset,
                                                                                                                height *
                                                                                                                        0.5f
                                                                                                        ),
                                                                                                radius =
                                                                                                        80f
                                                                                        ),
                                                                                radius = 80f,
                                                                                center =
                                                                                        Offset(
                                                                                                width *
                                                                                                        shimmerOffset,
                                                                                                height *
                                                                                                        0.5f
                                                                                        )
                                                                        )
                                                                        // 装饰粒子
                                                                        for (i in 0..5) {
                                                                                val x =
                                                                                        width *
                                                                                                (0.1f +
                                                                                                        i *
                                                                                                                0.15f)
                                                                                val y =
                                                                                        height *
                                                                                                (0.3f +
                                                                                                                sin(
                                                                                                                        shimmerOffset *
                                                                                                                                3.14f +
                                                                                                                                i
                                                                                                                ) *
                                                                                                                        0.2f)
                                                                                                        .toFloat()
                                                                                drawCircle(
                                                                                        color =
                                                                                                Color.White
                                                                                                        .copy(
                                                                                                                alpha =
                                                                                                                        0.2f
                                                                                                        ),
                                                                                        radius =
                                                                                                3f +
                                                                                                        (i %
                                                                                                                3),
                                                                                        center =
                                                                                                Offset(
                                                                                                        x,
                                                                                                        y
                                                                                                )
                                                                                )
                                                                        }
                                                                }
                                                                // 图案
                                                                Box(
                                                                        modifier =
                                                                                Modifier.matchParentSize()
                                                                ) { theme.pattern() }
                                                                // 庆祝文字
                                                                Column(
                                                                        modifier =
                                                                                Modifier.fillMaxSize()
                                                                                        .padding(
                                                                                                20.dp
                                                                                        ),
                                                                        verticalArrangement =
                                                                                Arrangement.Center
                                                                ) {
                                                                        Text(
                                                                                text =
                                                                                        theme.greeting,
                                                                                style =
                                                                                        MaterialTheme
                                                                                                .typography
                                                                                                .titleLarge,
                                                                                fontWeight =
                                                                                        FontWeight
                                                                                                .Bold,
                                                                                color = Color.White
                                                                        )
                                                                }
                                                        } else {
                                                                // 普通渐变背景
                                                                Box(
                                                                        modifier =
                                                                                Modifier.matchParentSize()
                                                                                        .background(
                                                                                                brush =
                                                                                                        Brush.verticalGradient(
                                                                                                                colors =
                                                                                                                        listOf(
                                                                                                                                MaterialTheme
                                                                                                                                        .colorScheme
                                                                                                                                        .primaryContainer
                                                                                                                                        .copy(
                                                                                                                                                alpha =
                                                                                                                                                        0.5f
                                                                                                                                        ),
                                                                                                                                MaterialTheme
                                                                                                                                        .colorScheme
                                                                                                                                        .surface
                                                                                                                        )
                                                                                                        )
                                                                                        )
                                                                )
                                                        }

                                                        // 关闭按钮
                                                        IconButton(
                                                                onClick = onDismiss,
                                                                modifier =
                                                                        Modifier.align(
                                                                                        Alignment
                                                                                                .TopEnd
                                                                                )
                                                                                .padding(8.dp)
                                                        ) {
                                                                Box(
                                                                        modifier =
                                                                                Modifier.size(32.dp)
                                                                                        .clip(
                                                                                                CircleShape
                                                                                        )
                                                                                        .background(
                                                                                                if (isToday
                                                                                                )
                                                                                                        Color.White
                                                                                                                .copy(
                                                                                                                        alpha =
                                                                                                                                0.2f
                                                                                                                )
                                                                                                else
                                                                                                        MaterialTheme
                                                                                                                .colorScheme
                                                                                                                .surfaceVariant
                                                                                        ),
                                                                        contentAlignment =
                                                                                Alignment.Center
                                                                ) {
                                                                        Icon(
                                                                                imageVector =
                                                                                        Icons.Default
                                                                                                .Close,
                                                                                contentDescription =
                                                                                        "关闭",
                                                                                tint =
                                                                                        if (isToday)
                                                                                                Color.White
                                                                                        else
                                                                                                MaterialTheme
                                                                                                        .colorScheme
                                                                                                        .onSurfaceVariant,
                                                                                modifier =
                                                                                        Modifier.size(
                                                                                                18.dp
                                                                                        )
                                                                        )
                                                                }
                                                        }
                                                }

                                                // 内容区域
                                                Column(
                                                        modifier =
                                                                Modifier.fillMaxWidth()
                                                                        .padding(24.dp),
                                                        verticalArrangement =
                                                                Arrangement.spacedBy(16.dp)
                                                ) {
                                                        // 标题和倒计时
                                                        Row(
                                                                modifier = Modifier.fillMaxWidth(),
                                                                horizontalArrangement =
                                                                        Arrangement.SpaceBetween,
                                                                verticalAlignment =
                                                                        Alignment.CenterVertically
                                                        ) {
                                                                Text(
                                                                        text = anniversary.name,
                                                                        style =
                                                                                MaterialTheme
                                                                                        .typography
                                                                                        .headlineSmall,
                                                                        fontWeight =
                                                                                FontWeight.Bold,
                                                                        maxLines = 2,
                                                                        overflow =
                                                                                TextOverflow
                                                                                        .Ellipsis,
                                                                        modifier =
                                                                                Modifier.weight(1f)
                                                                                        .padding(
                                                                                                end =
                                                                                                        12.dp
                                                                                        )
                                                                )
                                                                DaysRemainingBadge(anniversary)
                                                        }

                                                        HorizontalDivider(
                                                                color =
                                                                        MaterialTheme.colorScheme
                                                                                .outlineVariant
                                                                                .copy(alpha = 0.5f)
                                                        )

                                                        // 详细信息卡片
                                                        Surface(
                                                                modifier = Modifier.fillMaxWidth(),
                                                                color =
                                                                        MaterialTheme.colorScheme
                                                                                .surfaceVariant
                                                                                .copy(alpha = 0.3f),
                                                                shape = RoundedCornerShape(16.dp)
                                                        ) {
                                                                Column(
                                                                        modifier =
                                                                                Modifier.padding(
                                                                                        16.dp
                                                                                ),
                                                                        verticalArrangement =
                                                                                Arrangement
                                                                                        .spacedBy(
                                                                                                14.dp
                                                                                        )
                                                                ) {
                                                                        // 日期信息
                                                                        DetailRow(
                                                                                icon =
                                                                                        Icons.Outlined
                                                                                                .CalendarMonth,
                                                                                label = "日期",
                                                                                content = {
                                                                                        DateDisplay(
                                                                                                anniversary
                                                                                        )
                                                                                }
                                                                        )

                                                                        // 重复信息
                                                                        DetailRow(
                                                                                icon =
                                                                                        Icons.Outlined
                                                                                                .EventRepeat,
                                                                                label = "重复",
                                                                                content = {
                                                                                        Text(
                                                                                                text =
                                                                                                        when {
                                                                                                                anniversary
                                                                                                                        .weekly ->
                                                                                                                        "每周重复"
                                                                                                                anniversary
                                                                                                                        .monthly ->
                                                                                                                        "每月重复"
                                                                                                                anniversary
                                                                                                                        .yearly ->
                                                                                                                        "每年重复"
                                                                                                                else ->
                                                                                                                        "不重复"
                                                                                                        },
                                                                                                style =
                                                                                                        MaterialTheme
                                                                                                                .typography
                                                                                                                .bodyMedium,
                                                                                                color =
                                                                                                        MaterialTheme
                                                                                                                .colorScheme
                                                                                                                .onSurface
                                                                                        )
                                                                                }
                                                                        )

                                                                        // 提醒
                                                                        if (anniversary
                                                                                        .isReminderEnabled
                                                                        ) {
                                                                                DetailRow(
                                                                                        icon =
                                                                                                Icons.Outlined
                                                                                                        .Notifications,
                                                                                        label =
                                                                                                "提醒",
                                                                                        content = {
                                                                                                Text(
                                                                                                        text =
                                                                                                                "${anniversary.reminderTime} · 提前${anniversary.reminderAdvanceDays}天",
                                                                                                        style =
                                                                                                                MaterialTheme
                                                                                                                        .typography
                                                                                                                        .bodyMedium,
                                                                                                        color =
                                                                                                                MaterialTheme
                                                                                                                        .colorScheme
                                                                                                                        .onSurface
                                                                                                )
                                                                                        }
                                                                                )
                                                                        }

                                                                        // 备注信息
                                                                        if (!anniversary.notes
                                                                                        .isNullOrBlank()
                                                                        ) {
                                                                                DetailRow(
                                                                                        icon =
                                                                                                Icons.AutoMirrored
                                                                                                        .Outlined
                                                                                                        .Notes,
                                                                                        label =
                                                                                                "备注",
                                                                                        content = {
                                                                                                Text(
                                                                                                        text =
                                                                                                                anniversary
                                                                                                                        .notes,
                                                                                                        style =
                                                                                                                MaterialTheme
                                                                                                                        .typography
                                                                                                                        .bodyMedium,
                                                                                                        color =
                                                                                                                MaterialTheme
                                                                                                                        .colorScheme
                                                                                                                        .onSurface
                                                                                                )
                                                                                        }
                                                                                )
                                                                        }
                                                                }
                                                        }
                                                }

                                                // 按钮行
                                                Row(
                                                        modifier =
                                                                Modifier.fillMaxWidth()
                                                                        .padding(
                                                                                horizontal = 24.dp,
                                                                                vertical = 16.dp
                                                                        ),
                                                        horizontalArrangement =
                                                                Arrangement.spacedBy(12.dp)
                                                ) {
                                                        // 删除按钮
                                                        OutlinedButton(
                                                                onClick = {
                                                                        showDeleteConfirmDialog =
                                                                                true
                                                                },
                                                                modifier = Modifier.weight(1f),
                                                                colors =
                                                                        ButtonDefaults
                                                                                .outlinedButtonColors(
                                                                                        contentColor =
                                                                                                MaterialTheme
                                                                                                        .colorScheme
                                                                                                        .error
                                                                                )
                                                        ) {
                                                                Icon(
                                                                        imageVector =
                                                                                Icons.Default
                                                                                        .Delete,
                                                                        contentDescription = null,
                                                                        modifier =
                                                                                Modifier.size(18.dp)
                                                                )
                                                                Spacer(
                                                                        modifier =
                                                                                Modifier.width(6.dp)
                                                                )
                                                                Text("删除")
                                                        }

                                                        // 编辑按钮
                                                        Button(
                                                                onClick = { onEdit(anniversary) },
                                                                modifier = Modifier.weight(1f)
                                                        ) {
                                                                Icon(
                                                                        imageVector =
                                                                                Icons.Default.Edit,
                                                                        contentDescription = null,
                                                                        modifier =
                                                                                Modifier.size(18.dp)
                                                                )
                                                                Spacer(
                                                                        modifier =
                                                                                Modifier.width(6.dp)
                                                                )
                                                                Text("编辑")
                                                        }
                                                }
                                        }
                                }
                        }
                }
        }

        // 确认删除对话框
        if (showDeleteConfirmDialog) {
                DeleteConfirmDialog(
                        anniversaryName = anniversary.name,
                        onConfirm = {
                                onDelete(anniversary)
                                showDeleteConfirmDialog = false
                        },
                        onDismiss = { showDeleteConfirmDialog = false }
                )
        }
}

@Composable
private fun DetailRow(
        icon: androidx.compose.ui.graphics.vector.ImageVector,
        label: String,
        content: @Composable () -> Unit
) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                        Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        content()
                }
        }
}

@Composable
private fun DeleteConfirmDialog(
        anniversaryName: String,
        onConfirm: () -> Unit,
        onDismiss: () -> Unit
) {
        Dialog(
                onDismissRequest = onDismiss,
                properties =
                        DialogProperties(
                                dismissOnBackPress = true,
                                dismissOnClickOutside = true,
                                usePlatformDefaultWidth = false
                        )
        ) {
                Box(
                        modifier =
                                Modifier.fillMaxSize()
                                        .background(Color.Black.copy(alpha = 0.4f))
                                        .clickable(
                                                interactionSource =
                                                        remember { MutableInteractionSource() },
                                                indication = null
                                        ) { onDismiss() }
                ) {
                        Card(
                                modifier =
                                        Modifier.fillMaxWidth(0.85f)
                                                .align(Alignment.Center)
                                                .clickable(
                                                        interactionSource =
                                                                remember {
                                                                        MutableInteractionSource()
                                                                },
                                                        indication = null
                                                ) { /* 阻止点击穿透 */},
                                colors =
                                        CardDefaults.cardColors(
                                                containerColor = MaterialTheme.colorScheme.surface
                                        ),
                                shape = RoundedCornerShape(20.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                        ) {
                                Column(
                                        modifier = Modifier.padding(24.dp),
                                        verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                        // 警告图标
                                        Box(
                                                modifier =
                                                        Modifier.size(56.dp)
                                                                .clip(CircleShape)
                                                                .background(
                                                                        MaterialTheme.colorScheme
                                                                                .errorContainer
                                                                ),
                                                contentAlignment = Alignment.Center
                                        ) {
                                                Icon(
                                                        imageVector = Icons.Default.Delete,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.error,
                                                        modifier = Modifier.size(28.dp)
                                                )
                                        }

                                        Text(
                                                text = "确认删除",
                                                style = MaterialTheme.typography.titleLarge,
                                                fontWeight = FontWeight.Bold
                                        )

                                        Text(
                                                text = "您确定要删除「$anniversaryName」吗？\n此操作无法撤销。",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )

                                        Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                                FilledTonalButton(
                                                        onClick = onDismiss,
                                                        modifier = Modifier.weight(1f)
                                                ) { Text("取消") }

                                                Button(
                                                        onClick = onConfirm,
                                                        modifier = Modifier.weight(1f),
                                                        colors =
                                                                ButtonDefaults.buttonColors(
                                                                        containerColor =
                                                                                MaterialTheme
                                                                                        .colorScheme
                                                                                        .error
                                                                )
                                                ) { Text("删除") }
                                        }
                                }
                        }
                }
        }
}
