package com.sun.daymemo.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.EventNote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sun.daymemo.model.Anniversary
import com.sun.daymemo.ui.components.AnniversaryDetailDialog
import com.sun.daymemo.ui.components.AnniversaryItem
import com.sun.daymemo.ui.theme.DayMemoTheme
import com.sun.daymemo.viewmodel.AnniversaryViewModel
import kotlinx.coroutines.delay

@Composable
fun AnniversaryListScreen(
        viewModel: AnniversaryViewModel =
                viewModel(
                        factory =
                                ViewModelProvider.AndroidViewModelFactory.getInstance(
                                        LocalContext.current.applicationContext as
                                                android.app.Application
                                )
                ),
        onItemClick: (Anniversary) -> Unit = {},
        onEditAnniversary: (Anniversary) -> Unit = {},
        onScrollChanged: (Int) -> Unit = {}
) {
        val anniversaries by viewModel.anniversaries.collectAsState()

        var showDetailDialog by remember { mutableStateOf(false) }
        var selectedAnniversary by remember { mutableStateOf<Anniversary?>(null) }

        // 列表滚动状态
        val listState = rememberLazyListState()

        // 优化滚动监听：仅在状态改变时触发回调，避免频繁重组
        val shouldShowFab by remember {
                androidx.compose.runtime.derivedStateOf {
                        listState.firstVisibleItemIndex == 0 &&
                                listState.firstVisibleItemScrollOffset < 100
                }
        }

        LaunchedEffect(shouldShowFab) {
                // 传递 0 表示显示 (offset < 50)，传递 100 表示隐藏 (offset >= 50)
                onScrollChanged(if (shouldShowFab) 0 else 100)
        }

        // 背景动画
        val infiniteTransition = rememberInfiniteTransition(label = "bgAnimation")
        val animOffset by
                infiniteTransition.animateFloat(
                        initialValue = 0f,
                        targetValue = 1f,
                        animationSpec =
                                infiniteRepeatable(
                                        animation = tween(8000, easing = LinearEasing),
                                        repeatMode = RepeatMode.Reverse
                                ),
                        label = "animOffset"
                )

        Box(modifier = Modifier.fillMaxSize()) {
                // 背景渐变
                Box(
                        modifier =
                                Modifier.fillMaxSize()
                                        .background(
                                                MaterialTheme.colorScheme.surfaceContainerLowest
                                        )
                )

                // 装饰背景元素
                Canvas(modifier = Modifier.fillMaxSize()) {
                        val width = size.width
                        val height = size.height

                        // 顶部装饰圆
                        drawCircle(
                                brush =
                                        Brush.radialGradient(
                                                colors =
                                                        listOf(
                                                                Color(0xFF6366F1)
                                                                        .copy(alpha = 0.05f),
                                                                Color.Transparent
                                                        ),
                                                center =
                                                        Offset(
                                                                width * 0.8f,
                                                                height * animOffset * 0.2f
                                                        ),
                                                radius = 200f
                                        ),
                                radius = 200f,
                                center = Offset(width * 0.8f, height * animOffset * 0.2f)
                        )

                        // 底部装饰圆
                        drawCircle(
                                brush =
                                        Brush.radialGradient(
                                                colors =
                                                        listOf(
                                                                Color(0xFFF472B6)
                                                                        .copy(alpha = 0.04f),
                                                                Color.Transparent
                                                        ),
                                                center =
                                                        Offset(
                                                                width * 0.2f,
                                                                height * (0.8f + animOffset * 0.1f)
                                                        ),
                                                radius = 180f
                                        ),
                                radius = 180f,
                                center = Offset(width * 0.2f, height * (0.8f + animOffset * 0.1f))
                        )
                }

                if (anniversaries.isEmpty()) {
                        // 空状态显示
                        Column(
                                modifier = Modifier.align(Alignment.Center).padding(48.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                        ) {
                                // 装饰图标背景
                                Box(
                                        modifier =
                                                Modifier.size(120.dp)
                                                        .clip(CircleShape)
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
                                                                                                        .primaryContainer
                                                                                                        .copy(
                                                                                                                alpha =
                                                                                                                        0.2f
                                                                                                        )
                                                                                        )
                                                                        )
                                                        ),
                                        contentAlignment = Alignment.Center
                                ) {
                                        Icon(
                                                imageVector = Icons.AutoMirrored.Outlined.EventNote,
                                                contentDescription = null,
                                                modifier = Modifier.size(56.dp),
                                                tint =
                                                        MaterialTheme.colorScheme.primary.copy(
                                                                alpha = 0.7f
                                                        )
                                        )
                                }

                                Spacer(modifier = Modifier.height(24.dp))

                                Text(
                                        text = "暂无纪念日",
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                        text = "点击下方按钮\n添加你的第一个纪念日",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        lineHeight =
                                                MaterialTheme.typography.bodyMedium.lineHeight *
                                                        1.4f
                                )
                        }
                } else {
                        LazyColumn(
                                state = listState,
                                contentPadding =
                                        PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                                itemsIndexed(items = anniversaries, key = { _, item -> item.id }) {
                                        index,
                                        anniversary ->
                                        var visible by remember { mutableStateOf(false) }
                                        LaunchedEffect(Unit) {
                                                delay(index * 60L)
                                                visible = true
                                        }
                                        AnimatedVisibility(
                                                visible = visible,
                                                enter =
                                                        fadeIn(animationSpec = tween(300)) +
                                                                slideInVertically(
                                                                        initialOffsetY = { it / 3 },
                                                                        animationSpec = tween(300)
                                                                )
                                        ) {
                                                AnniversaryItem(
                                                        anniversary = anniversary,
                                                        onItemClick = {
                                                                selectedAnniversary = anniversary
                                                                showDetailDialog = true
                                                                onItemClick(anniversary)
                                                        }
                                                )
                                        }
                                }

                                // 底部留白
                                item { Spacer(modifier = Modifier.height(80.dp)) }
                        }
                }

                if (showDetailDialog && selectedAnniversary != null) {
                        AnniversaryDetailDialog(
                                anniversary = selectedAnniversary!!,
                                onDismiss = { showDetailDialog = false },
                                onEdit = { anniversary ->
                                        onEditAnniversary(anniversary)
                                        showDetailDialog = false
                                },
                                onDelete = { anniversary ->
                                        viewModel.deleteAnniversary(anniversary.id)
                                        showDetailDialog = false
                                }
                        )
                }
        }
}

@Preview
@Composable
fun AnniversaryListPreview() {
        DayMemoTheme {
                AnniversaryListScreen(
                        viewModel =
                                viewModel(
                                        factory =
                                                ViewModelProvider.AndroidViewModelFactory
                                                        .getInstance(
                                                                androidx.compose.ui.platform
                                                                        .LocalContext.current
                                                                        .applicationContext as
                                                                        android.app.Application
                                                        )
                                ),
                        onItemClick = {},
                        onEditAnniversary = {}
                )
        }
}
