package com.sun.daymemo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * 创建一个模糊背景效果
 *
 * @param alpha 背景的透明度
 * @param blurRadius 模糊半径，单位为dp
 * @param content 要显示在模糊背景上的内容
 */
@Composable
fun BlurredBackground(
    alpha: Float = 0.6f,
    blurRadius: Float = 10f,
    backgroundColor: Color = MaterialTheme.colorScheme.scrim.copy(alpha = alpha),
    content: @Composable () -> Unit
) {
    // 创建一个包含背景和内容的盒子
    Box(modifier = Modifier.fillMaxSize()) {
        // 半透明背景
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundColor)
        )

        // 显示内容
        content()
    }
}
