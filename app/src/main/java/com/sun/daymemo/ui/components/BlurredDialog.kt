package com.sun.daymemo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer

/**
 * 带模糊背景的对话框
 *
 * @param onDismissRequest 当用户点击对话框外部时的回调
 * @param modifier 应用于对话框内容的修饰符
 * @param scrimColor 背景遮罩的颜色
 * @param scrimAlpha 背景遮罩的透明度
 * @param content 对话框的内容
 */
@Composable
fun BlurredDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    scrimColor: Color = MaterialTheme.colorScheme.scrim,
    scrimAlpha: Float = 0.6f,
    content: @Composable BoxScope.() -> Unit
) {
    // 全屏背景遮罩
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(scrimColor.copy(alpha = scrimAlpha))
            .clickable(onClick = onDismissRequest)
    ) {
        // 对话框内容，居中显示
        Box(
            modifier = modifier
                .align(Alignment.Center)
                .clickable(onClick = {}, enabled = false) // 防止点击穿透
                .graphicsLayer {
                    // 添加轻微的阴影效果
                    shadowElevation = 8f
                },
            content = content
        )
    }
}
