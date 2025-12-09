package com.sun.daymemo.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import kotlin.math.cos
import kotlin.math.sin

/** 春节图案 - 灯笼 */
@Composable
fun SpringFestivalPattern(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // 绘制多个小灯笼
        drawLantern(Offset(width * 0.15f, height * 0.3f), 20f, Color.White.copy(alpha = 0.3f))
        drawLantern(Offset(width * 0.85f, height * 0.4f), 25f, Color.White.copy(alpha = 0.25f))
        drawLantern(Offset(width * 0.75f, height * 0.15f), 15f, Color.White.copy(alpha = 0.2f))

        // 绘制装饰圆点
        for (i in 0..5) {
            drawCircle(
                    color = Color.White.copy(alpha = 0.15f),
                    radius = 8f,
                    center = Offset(width * (0.1f + i * 0.15f), height * 0.8f)
            )
        }
    }
}

private fun DrawScope.drawLantern(center: Offset, radius: Float, color: Color) {
    // 灯笼主体 - 椭圆
    drawOval(
            color = color,
            topLeft = Offset(center.x - radius, center.y - radius * 1.3f),
            size = Size(radius * 2, radius * 2.6f)
    )
    // 灯笼顶部
    drawRect(
            color = color,
            topLeft = Offset(center.x - radius * 0.4f, center.y - radius * 1.5f),
            size = Size(radius * 0.8f, radius * 0.3f)
    )
    // 灯笼底部流苏
    drawRect(
            color = color,
            topLeft = Offset(center.x - radius * 0.15f, center.y + radius * 1.3f),
            size = Size(radius * 0.3f, radius * 0.8f)
    )
}

/** 元宵节图案 - 灯笼和汤圆 */
@Composable
fun LanternFestivalPattern(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // 灯笼
        drawLantern(Offset(width * 0.1f, height * 0.35f), 18f, Color.White.copy(alpha = 0.25f))
        drawLantern(Offset(width * 0.9f, height * 0.3f), 22f, Color.White.copy(alpha = 0.3f))

        // 汤圆（圆形）
        drawCircle(Color.White.copy(alpha = 0.2f), 12f, Offset(width * 0.7f, height * 0.6f))
        drawCircle(Color.White.copy(alpha = 0.15f), 10f, Offset(width * 0.75f, height * 0.7f))
        drawCircle(Color.White.copy(alpha = 0.18f), 11f, Offset(width * 0.65f, height * 0.65f))

        // 装饰星光
        drawStar(Offset(width * 0.3f, height * 0.2f), 6f, Color.White.copy(alpha = 0.2f))
        drawStar(Offset(width * 0.5f, height * 0.5f), 5f, Color.White.copy(alpha = 0.15f))
    }
}

/** 清明节图案 - 柳枝和青草 */
@Composable
fun QingmingPattern(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // 柳枝曲线
        for (i in 0..3) {
            val startX = width * (0.1f + i * 0.25f)
            drawLine(
                    color = Color.White.copy(alpha = 0.2f - i * 0.03f),
                    start = Offset(startX, 0f),
                    end = Offset(startX + 30f, height * 0.6f),
                    strokeWidth = 2f
            )
        }

        // 小草/叶子
        drawLeaf(Offset(width * 0.8f, height * 0.4f), 15f, Color.White.copy(alpha = 0.2f))
        drawLeaf(Offset(width * 0.85f, height * 0.6f), 12f, Color.White.copy(alpha = 0.15f))
        drawLeaf(Offset(width * 0.15f, height * 0.5f), 10f, Color.White.copy(alpha = 0.18f))
    }
}

private fun DrawScope.drawLeaf(center: Offset, size: Float, color: Color) {
    val path = Path()
    path.moveTo(center.x, center.y - size)
    path.quadraticTo(center.x + size * 0.8f, center.y, center.x, center.y + size)
    path.quadraticTo(center.x - size * 0.8f, center.y, center.x, center.y - size)
    path.close()
    drawPath(path, color)
}

/** 端午节图案 - 粽子和龙舟 */
@Composable
fun DragonBoatPattern(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // 粽子三角形
        drawZongzi(Offset(width * 0.85f, height * 0.4f), 20f, Color.White.copy(alpha = 0.25f))
        drawZongzi(Offset(width * 0.1f, height * 0.3f), 15f, Color.White.copy(alpha = 0.2f))

        // 波浪（龙舟水面）
        for (i in 0..2) {
            val y = height * (0.7f + i * 0.1f)
            drawLine(
                    color = Color.White.copy(alpha = 0.15f - i * 0.03f),
                    start = Offset(0f, y),
                    end = Offset(width, y + 10f),
                    strokeWidth = 2f
            )
        }
    }
}

private fun DrawScope.drawZongzi(center: Offset, size: Float, color: Color) {
    val path = Path()
    path.moveTo(center.x, center.y - size)
    path.lineTo(center.x + size * 0.8f, center.y + size * 0.6f)
    path.lineTo(center.x - size * 0.8f, center.y + size * 0.6f)
    path.close()
    drawPath(path, color)
}

/** 中秋节图案 - 月亮和星星 */
@Composable
fun MidAutumnPattern(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // 大月亮
        drawCircle(
                color = Color.White.copy(alpha = 0.25f),
                radius = 35f,
                center = Offset(width * 0.85f, height * 0.35f)
        )

        // 月亮上的阴影（模拟月球表面）
        drawCircle(
                color = Color.White.copy(alpha = 0.1f),
                radius = 10f,
                center = Offset(width * 0.82f, height * 0.3f)
        )

        // 星星
        drawStar(Offset(width * 0.15f, height * 0.25f), 8f, Color.White.copy(alpha = 0.3f))
        drawStar(Offset(width * 0.25f, height * 0.6f), 6f, Color.White.copy(alpha = 0.2f))
        drawStar(Offset(width * 0.7f, height * 0.7f), 7f, Color.White.copy(alpha = 0.25f))
        drawStar(Offset(width * 0.5f, height * 0.2f), 5f, Color.White.copy(alpha = 0.15f))
    }
}

/** 重阳节图案 - 菊花和山峰 */
@Composable
fun ChongyangPattern(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // 山峰
        val mountainPath = Path()
        mountainPath.moveTo(0f, height)
        mountainPath.lineTo(width * 0.3f, height * 0.5f)
        mountainPath.lineTo(width * 0.5f, height * 0.7f)
        mountainPath.lineTo(width * 0.7f, height * 0.4f)
        mountainPath.lineTo(width, height * 0.6f)
        mountainPath.lineTo(width, height)
        mountainPath.close()
        drawPath(mountainPath, Color.White.copy(alpha = 0.1f))

        // 菊花（简化为花瓣圆形）
        drawCircle(Color.White.copy(alpha = 0.2f), 15f, Offset(width * 0.15f, height * 0.3f))
        drawCircle(Color.White.copy(alpha = 0.15f), 5f, Offset(width * 0.15f, height * 0.3f))
        drawCircle(Color.White.copy(alpha = 0.18f), 12f, Offset(width * 0.85f, height * 0.35f))
    }
}

/** 圣诞节图案 - 圣诞树和雪花 */
@Composable
fun ChristmasPattern(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // 圣诞树（三角形）
        drawChristmasTree(
                Offset(width * 0.85f, height * 0.5f),
                30f,
                Color.White.copy(alpha = 0.25f)
        )

        // 雪花（六角星）
        drawSnowflake(Offset(width * 0.15f, height * 0.3f), 10f, Color.White.copy(alpha = 0.3f))
        drawSnowflake(Offset(width * 0.3f, height * 0.6f), 8f, Color.White.copy(alpha = 0.2f))
        drawSnowflake(Offset(width * 0.6f, height * 0.2f), 6f, Color.White.copy(alpha = 0.15f))
        drawSnowflake(Offset(width * 0.75f, height * 0.7f), 7f, Color.White.copy(alpha = 0.18f))

        // 装饰圆点（彩灯）
        drawCircle(Color.White.copy(alpha = 0.2f), 4f, Offset(width * 0.8f, height * 0.35f))
        drawCircle(Color.White.copy(alpha = 0.2f), 4f, Offset(width * 0.9f, height * 0.4f))
    }
}

private fun DrawScope.drawChristmasTree(center: Offset, size: Float, color: Color) {
    val path = Path()
    // 三层三角形
    path.moveTo(center.x, center.y - size)
    path.lineTo(center.x + size * 0.6f, center.y - size * 0.3f)
    path.lineTo(center.x - size * 0.6f, center.y - size * 0.3f)
    path.close()

    path.moveTo(center.x, center.y - size * 0.5f)
    path.lineTo(center.x + size * 0.8f, center.y + size * 0.2f)
    path.lineTo(center.x - size * 0.8f, center.y + size * 0.2f)
    path.close()

    path.moveTo(center.x, center.y)
    path.lineTo(center.x + size, center.y + size * 0.7f)
    path.lineTo(center.x - size, center.y + size * 0.7f)
    path.close()

    drawPath(path, color)

    // 树干
    drawRect(
            color = color,
            topLeft = Offset(center.x - size * 0.15f, center.y + size * 0.7f),
            size = Size(size * 0.3f, size * 0.3f)
    )
}

private fun DrawScope.drawSnowflake(center: Offset, radius: Float, color: Color) {
    // 六条线组成雪花
    for (i in 0..5) {
        val angle = i * Math.PI / 3
        val endX = center.x + (radius * cos(angle)).toFloat()
        val endY = center.y + (radius * sin(angle)).toFloat()
        drawLine(color, center, Offset(endX, endY), strokeWidth = 1.5f)
    }
}

/** 国庆节图案 - 五角星和烟花 */
@Composable
fun NationalDayPattern(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // 五角星
        drawStar(Offset(width * 0.85f, height * 0.35f), 20f, Color.White.copy(alpha = 0.3f))
        drawStar(Offset(width * 0.15f, height * 0.4f), 12f, Color.White.copy(alpha = 0.2f))
        drawStar(Offset(width * 0.25f, height * 0.25f), 8f, Color.White.copy(alpha = 0.15f))

        // 烟花效果
        drawFirework(Offset(width * 0.5f, height * 0.3f), 25f, Color.White.copy(alpha = 0.2f))
        drawFirework(Offset(width * 0.7f, height * 0.6f), 18f, Color.White.copy(alpha = 0.15f))
    }
}

private fun DrawScope.drawFirework(center: Offset, radius: Float, color: Color) {
    // 烟花放射线
    for (i in 0..11) {
        val angle = i * Math.PI / 6
        val endX = center.x + (radius * cos(angle)).toFloat()
        val endY = center.y + (radius * sin(angle)).toFloat()
        drawLine(color, center, Offset(endX, endY), strokeWidth = 1.5f)
        // 末端小圆点
        drawCircle(color, 2f, Offset(endX, endY))
    }
}

/** 劳动节图案 - 齿轮和工具 */
@Composable
fun LaborDayPattern(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // 齿轮（简化为带齿的圆）
        drawGear(Offset(width * 0.85f, height * 0.4f), 25f, Color.White.copy(alpha = 0.25f))
        drawGear(Offset(width * 0.15f, height * 0.35f), 18f, Color.White.copy(alpha = 0.2f))

        // 装饰
        drawCircle(Color.White.copy(alpha = 0.1f), 6f, Offset(width * 0.5f, height * 0.3f))
        drawCircle(Color.White.copy(alpha = 0.1f), 4f, Offset(width * 0.6f, height * 0.6f))
    }
}

private fun DrawScope.drawGear(center: Offset, radius: Float, color: Color) {
    // 齿轮外圈
    drawCircle(color, radius, center)
    // 齿轮内圈（透明）
    drawCircle(color.copy(alpha = color.alpha * 0.3f), radius * 0.5f, center)
    // 齿
    for (i in 0..7) {
        val angle = i * Math.PI / 4
        val innerR = radius * 0.9f
        val outerR = radius * 1.2f
        val x1 = center.x + (innerR * cos(angle)).toFloat()
        val y1 = center.y + (innerR * sin(angle)).toFloat()
        val x2 = center.x + (outerR * cos(angle)).toFloat()
        val y2 = center.y + (outerR * sin(angle)).toFloat()
        drawLine(color, Offset(x1, y1), Offset(x2, y2), strokeWidth = 4f)
    }
}

private fun DrawScope.drawStar(center: Offset, radius: Float, color: Color) {
    val path = Path()
    val points = 5
    val innerRadius = radius * 0.4f

    for (i in 0 until points * 2) {
        val r = if (i % 2 == 0) radius else innerRadius
        val angle = Math.PI / 2 + i * Math.PI / points
        val x = center.x + (r * cos(angle)).toFloat()
        val y = center.y - (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color)
}

/** 生日图案 - 蛋糕和蜡烛 */
@Composable
fun BirthdayPattern(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // 蛋糕底部
        drawRoundRect(
                color = Color.White.copy(alpha = 0.2f),
                topLeft = Offset(width * 0.7f, height * 0.5f),
                size = Size(50f, 30f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(5f)
        )

        // 蛋糕顶部
        drawRoundRect(
                color = Color.White.copy(alpha = 0.25f),
                topLeft = Offset(width * 0.72f, height * 0.35f),
                size = Size(46f, 25f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(5f)
        )

        // 蜡烛
        drawRect(
                color = Color.White.copy(alpha = 0.3f),
                topLeft = Offset(width * 0.78f, height * 0.2f),
                size = Size(4f, 20f)
        )

        // 火焰
        drawCircle(
                color = Color.White.copy(alpha = 0.4f),
                radius = 5f,
                center = Offset(width * 0.78f + 2f, height * 0.17f)
        )

        // 装饰气球
        drawCircle(Color.White.copy(alpha = 0.15f), 15f, Offset(width * 0.15f, height * 0.3f))
        drawCircle(Color.White.copy(alpha = 0.2f), 12f, Offset(width * 0.25f, height * 0.5f))
        drawCircle(Color.White.copy(alpha = 0.18f), 10f, Offset(width * 0.1f, height * 0.6f))
    }
}

/** 结婚纪念日图案 - 爱心 */
@Composable
fun WeddingPattern(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // 绘制多个爱心
        drawHeart(Offset(width * 0.85f, height * 0.35f), 25f, Color.White.copy(alpha = 0.3f))
        drawHeart(Offset(width * 0.15f, height * 0.4f), 18f, Color.White.copy(alpha = 0.2f))
        drawHeart(Offset(width * 0.75f, height * 0.7f), 12f, Color.White.copy(alpha = 0.15f))
        drawHeart(Offset(width * 0.3f, height * 0.2f), 10f, Color.White.copy(alpha = 0.15f))

        // 装饰圆点
        drawCircle(Color.White.copy(alpha = 0.1f), 5f, Offset(width * 0.5f, height * 0.3f))
        drawCircle(Color.White.copy(alpha = 0.1f), 4f, Offset(width * 0.6f, height * 0.6f))
    }
}

private fun DrawScope.drawHeart(center: Offset, size: Float, color: Color) {
    val path = Path()
    val x = center.x
    val y = center.y

    path.moveTo(x, y + size * 0.3f)
    path.cubicTo(x - size, y - size * 0.5f, x - size * 0.5f, y - size, x, y - size * 0.3f)
    path.cubicTo(x + size * 0.5f, y - size, x + size, y - size * 0.5f, x, y + size * 0.3f)
    path.close()
    drawPath(path, color, style = Fill)
}

/** 通用庆祝图案 - 彩带和星星 */
@Composable
fun GenericCelebrationPattern(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // 彩带效果 - 波浪线
        for (i in 0..2) {
            val yOffset = height * (0.2f + i * 0.3f)
            drawLine(
                    color = Color.White.copy(alpha = 0.15f - i * 0.03f),
                    start = Offset(0f, yOffset),
                    end = Offset(width, yOffset + 20f),
                    strokeWidth = 3f
            )
        }

        // 装饰圆点（五彩纸屑效果）
        val confettiPositions =
                listOf(
                        Offset(width * 0.1f, height * 0.3f),
                        Offset(width * 0.25f, height * 0.5f),
                        Offset(width * 0.4f, height * 0.2f),
                        Offset(width * 0.6f, height * 0.6f),
                        Offset(width * 0.75f, height * 0.35f),
                        Offset(width * 0.9f, height * 0.5f),
                )
        confettiPositions.forEachIndexed { index, pos ->
            drawCircle(
                    color = Color.White.copy(alpha = 0.1f + (index % 3) * 0.05f),
                    radius = 4f + (index % 3) * 2f,
                    center = pos
            )
        }

        // 星星
        drawStar(Offset(width * 0.85f, height * 0.25f), 10f, Color.White.copy(alpha = 0.25f))
        drawStar(Offset(width * 0.15f, height * 0.7f), 8f, Color.White.copy(alpha = 0.2f))
    }
}
