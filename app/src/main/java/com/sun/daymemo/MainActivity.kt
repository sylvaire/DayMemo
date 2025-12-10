package com.sun.daymemo

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.sun.daymemo.navigation.AppNavigation
import com.sun.daymemo.navigation.AppNavigationActions
import com.sun.daymemo.navigation.AppRoutes
import com.sun.daymemo.ui.components.getFestivalTheme
import com.sun.daymemo.ui.theme.DayMemoTheme
import com.sun.daymemo.viewmodel.AnniversaryViewModel
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.sin
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
        override fun onCreate(savedInstanceState: Bundle?) {
                val splashScreen = installSplashScreen()
                super.onCreate(savedInstanceState)
                enableEdgeToEdge()
                setContent {
                        DayMemoTheme {
                                var showSplash by remember { mutableStateOf(true) }
                                if (showSplash) {
                                        SplashScreen(onTimeout = { showSplash = false })
                                } else {
                                        MainScreen()
                                }
                        }
                }
        }
}

@Composable
fun SplashScreen(onTimeout: () -> Unit) {
        LaunchedEffect(Unit) {
                delay(2500)
                onTimeout()
        }

        // 颜色定义
        val backgroundColor = Color(0xFFE0F2F1) // 浅薄荷绿
        val primaryColor = Color(0xFF006A6A) // 青色
        val secondaryColor = Color(0xFF4FD8EB) // 亮青色
        val accentColor = Color(0xFF80CBC4) // 淡青色

        // 入场动画
        var visible by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) { visible = true }

        val logoScale by
                animateFloatAsState(
                        targetValue = if (visible) 1f else 0.5f,
                        animationSpec = tween(800, easing = FastOutSlowInEasing),
                        label = "logoScale"
                )
        val logoAlpha by
                animateFloatAsState(
                        targetValue = if (visible) 1f else 0f,
                        animationSpec = tween(600),
                        label = "logoAlpha"
                )
        val textAlpha by
                animateFloatAsState(
                        targetValue = if (visible) 1f else 0f,
                        animationSpec = tween(800, delayMillis = 400),
                        label = "textAlpha"
                )

        // 背景动画
        val infiniteTransition = rememberInfiniteTransition(label = "splash_bg")
        val glowAlpha1 by
                infiniteTransition.animateFloat(
                        initialValue = 0.15f,
                        targetValue = 0.35f,
                        animationSpec =
                                infiniteRepeatable(
                                        tween(2500, easing = FastOutSlowInEasing),
                                        repeatMode = RepeatMode.Reverse
                                ),
                        label = "glow1"
                )
        val glowAlpha2 by
                infiniteTransition.animateFloat(
                        initialValue = 0.25f,
                        targetValue = 0.1f,
                        animationSpec =
                                infiniteRepeatable(
                                        tween(3000, easing = FastOutSlowInEasing),
                                        repeatMode = RepeatMode.Reverse
                                ),
                        label = "glow2"
                )
        val glowOffset by
                infiniteTransition.animateFloat(
                        initialValue = 0f,
                        targetValue = 1f,
                        animationSpec =
                                infiniteRepeatable(
                                        tween(4000, easing = LinearEasing),
                                        repeatMode = RepeatMode.Reverse
                                ),
                        label = "glowOffset"
                )

        Box(modifier = Modifier.fillMaxSize().background(backgroundColor)) {
                // 动态背景渐变光晕
                Canvas(modifier = Modifier.fillMaxSize()) {
                        val (width, height) = size

                        // 左上角光晕
                        drawCircle(
                                brush =
                                        Brush.radialGradient(
                                                colors =
                                                        listOf(
                                                                primaryColor.copy(
                                                                        alpha = glowAlpha1
                                                                ),
                                                                Color.Transparent
                                                        ),
                                                center = Offset(width * 0.15f, height * 0.2f),
                                                radius = width * 0.6f
                                        ),
                                center = Offset(width * 0.15f, height * 0.2f),
                                radius = width * 0.6f
                        )

                        // 右下角光晕
                        drawCircle(
                                brush =
                                        Brush.radialGradient(
                                                colors =
                                                        listOf(
                                                                secondaryColor.copy(
                                                                        alpha = glowAlpha2
                                                                ),
                                                                Color.Transparent
                                                        ),
                                                center = Offset(width * 0.85f, height * 0.75f),
                                                radius = width * 0.7f
                                        ),
                                center = Offset(width * 0.85f, height * 0.75f),
                                radius = width * 0.7f
                        )

                        // 中心移动光点
                        drawCircle(
                                brush =
                                        Brush.radialGradient(
                                                colors =
                                                        listOf(
                                                                accentColor.copy(alpha = 0.3f),
                                                                Color.Transparent
                                                        ),
                                                center =
                                                        Offset(
                                                                width * (0.3f + glowOffset * 0.4f),
                                                                height * 0.5f
                                                        ),
                                                radius = width * 0.25f
                                        ),
                                center = Offset(width * (0.3f + glowOffset * 0.4f), height * 0.5f),
                                radius = width * 0.25f
                        )
                }

                // 主内容
                Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                ) {
                        // Logo with animation
                        Image(
                                painter = painterResource(id = R.drawable.ic_logo_app),
                                contentDescription = null,
                                modifier =
                                        Modifier.size(160.dp)
                                                .graphicsLayer {
                                                        scaleX = logoScale
                                                        scaleY = logoScale
                                                        alpha = logoAlpha
                                                }
                                                .clip(RoundedCornerShape(32.dp)),
                                contentScale = ContentScale.Fit
                        )

                        Spacer(modifier = Modifier.height(28.dp))

                        // App name
                        Text(
                                text = "Day Memo",
                                style = MaterialTheme.typography.headlineLarge,
                                color = primaryColor,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.graphicsLayer { alpha = textAlpha }
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Subtitle
                        Text(
                                text = "记录每一个珍贵时刻",
                                style = MaterialTheme.typography.bodyLarge,
                                color = primaryColor.copy(alpha = 0.7f),
                                modifier = Modifier.graphicsLayer { alpha = textAlpha }
                        )
                }

                // 底部装饰
                Text(
                        text = "❤️ Made with love",
                        style = MaterialTheme.typography.bodySmall,
                        color = primaryColor.copy(alpha = 0.4f),
                        modifier =
                                Modifier.align(Alignment.BottomCenter)
                                        .padding(bottom = 48.dp)
                                        .graphicsLayer { alpha = textAlpha }
                )
        }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
        val viewModel: AnniversaryViewModel =
                viewModel(
                        factory =
                                ViewModelProvider.AndroidViewModelFactory.getInstance(
                                        LocalContext.current.applicationContext as
                                                android.app.Application
                                )
                )

        val navController = rememberNavController()
        val navigationActions = remember(navController) { AppNavigationActions(navController) }
        val context = LocalContext.current

        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route

        var showMenu by remember { mutableStateOf(false) }

        // 控制标题栏是否展开
        var isExpanded by remember { mutableStateOf(true) }

        // 获取今天的纪念日
        val anniversaries by viewModel.anniversaries.collectAsState()
        val todayAnniversaries = anniversaries.filter { it.calculateDaysRemaining() == 0 }
        val hasTodayAnniversary = todayAnniversaries.isNotEmpty()

        // 获取节日主题
        val festivalTheme =
                if (hasTodayAnniversary) {
                        getFestivalTheme(todayAnniversaries.map { it.name })
                } else null

        // 动画高度
        val headerHeight by
                animateDpAsState(
                        targetValue = if (isExpanded) 160.dp else 80.dp,
                        animationSpec = tween(300),
                        label = "headerHeight"
                )

        val iconSize by
                animateDpAsState(
                        targetValue = if (isExpanded) 36.dp else 26.dp,
                        animationSpec = tween(300),
                        label = "iconSize"
                )

        // 闪烁动画
        val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
        val shimmerAlpha by
                infiniteTransition.animateFloat(
                        initialValue = 0.3f,
                        targetValue = 0.7f,
                        animationSpec =
                                infiniteRepeatable(
                                        animation = tween(1500, easing = LinearEasing),
                                        repeatMode = RepeatMode.Reverse
                                ),
                        label = "shimmerAlpha"
                )

        // 光晕位置动画
        val glowOffset by
                infiniteTransition.animateFloat(
                        initialValue = 0f,
                        targetValue = 1f,
                        animationSpec =
                                infiniteRepeatable(
                                        animation = tween(3000, easing = LinearEasing),
                                        repeatMode = RepeatMode.Reverse
                                ),
                        label = "glowOffset"
                )

        // 导出文件创建器
        val exportLauncher =
                rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.CreateDocument("application/json")
                ) { uri ->
                        uri?.let {
                                viewModel.exportData(it) { success, count ->
                                        if (success) {
                                                Toast.makeText(
                                                                context,
                                                                "成功导出 $count 条纪念日",
                                                                Toast.LENGTH_SHORT
                                                        )
                                                        .show()
                                        } else {
                                                Toast.makeText(context, "导出失败", Toast.LENGTH_SHORT)
                                                        .show()
                                        }
                                }
                        }
                }

        // 导入文件选择器
        val importLauncher =
                rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.OpenDocument()
                ) { uri ->
                        uri?.let {
                                viewModel.importData(it) { success, count ->
                                        if (success) {
                                                Toast.makeText(
                                                                context,
                                                                "成功导入 $count 条纪念日",
                                                                Toast.LENGTH_SHORT
                                                        )
                                                        .show()
                                        } else {
                                                Toast.makeText(
                                                                context,
                                                                "导入失败，请检查文件格式",
                                                                Toast.LENGTH_SHORT
                                                        )
                                                        .show()
                                        }
                                }
                        }
                }

        Scaffold(
                modifier = Modifier.fillMaxSize(),
                topBar = {
                        if (currentRoute == AppRoutes.HOME) {
                                if (hasTodayAnniversary && festivalTheme != null) {
                                        // 庆祝主题标题栏
                                        Box(
                                                modifier =
                                                        Modifier.fillMaxWidth()
                                                                .height(headerHeight)
                                                                .clip(RectangleShape)
                                        ) {
                                                // 渐变背景层
                                                Box(
                                                        modifier =
                                                                Modifier.matchParentSize()
                                                                        .background(
                                                                                brush =
                                                                                        Brush.verticalGradient(
                                                                                                festivalTheme
                                                                                                        .gradientColors
                                                                                        )
                                                                        )
                                                )

                                                // 动态光晕效果层
                                                Canvas(modifier = Modifier.matchParentSize()) {
                                                        val width = size.width
                                                        val height = size.height

                                                        // 移动的光晕圆
                                                        drawCircle(
                                                                brush =
                                                                        Brush.radialGradient(
                                                                                colors =
                                                                                        listOf(
                                                                                                Color.White
                                                                                                        .copy(
                                                                                                                alpha =
                                                                                                                        shimmerAlpha *
                                                                                                                                0.4f
                                                                                                        ),
                                                                                                Color.Transparent
                                                                                        ),
                                                                                center =
                                                                                        Offset(
                                                                                                width *
                                                                                                        glowOffset,
                                                                                                height *
                                                                                                        0.3f
                                                                                        ),
                                                                                radius = 150f
                                                                        ),
                                                                radius = 150f,
                                                                center =
                                                                        Offset(
                                                                                width * glowOffset,
                                                                                height * 0.3f
                                                                        )
                                                        )

                                                        // 底部渐变过渡
                                                        drawRect(
                                                                brush =
                                                                        Brush.verticalGradient(
                                                                                colors =
                                                                                        listOf(
                                                                                                Color.Transparent,
                                                                                                Color.White
                                                                                                        .copy(
                                                                                                                alpha =
                                                                                                                        0.1f
                                                                                                        )
                                                                                        ),
                                                                                startY =
                                                                                        height *
                                                                                                0.7f,
                                                                                endY = height
                                                                        )
                                                        )

                                                        // 闪烁粒子效果
                                                        val particleCount = 8
                                                        for (i in 0 until particleCount) {
                                                                val x = width * (0.1f + (i * 0.12f))
                                                                val y =
                                                                        height *
                                                                                (0.2f +
                                                                                                sin(
                                                                                                        glowOffset *
                                                                                                                3.14f +
                                                                                                                i
                                                                                                ) *
                                                                                                        0.3f)
                                                                                        .toFloat()
                                                                val alpha =
                                                                        (shimmerAlpha *
                                                                                        0.5f *
                                                                                        (1 +
                                                                                                sin(
                                                                                                        i.toFloat()
                                                                                                )))
                                                                                .toFloat()
                                                                drawCircle(
                                                                        color =
                                                                                Color.White.copy(
                                                                                        alpha =
                                                                                                alpha.coerceIn(
                                                                                                        0f,
                                                                                                        0.5f
                                                                                                )
                                                                                ),
                                                                        radius = 3f + (i % 3) * 2f,
                                                                        center = Offset(x, y)
                                                                )
                                                        }
                                                }

                                                // 背景图案层
                                                Box(
                                                        modifier =
                                                                Modifier.matchParentSize()
                                                                        .graphicsLayer {
                                                                                alpha = 0.8f
                                                                        }
                                                ) { festivalTheme.pattern() }

                                                // 顶部柔和光晕
                                                Box(
                                                        modifier =
                                                                Modifier.fillMaxWidth()
                                                                        .height(60.dp)
                                                                        .background(
                                                                                brush =
                                                                                        Brush.verticalGradient(
                                                                                                colors =
                                                                                                        listOf(
                                                                                                                Color.White
                                                                                                                        .copy(
                                                                                                                                alpha =
                                                                                                                                        0.15f
                                                                                                                        ),
                                                                                                                Color.Transparent
                                                                                                        )
                                                                                        )
                                                                        )
                                                )

                                                // 内容层
                                                Row(
                                                        modifier =
                                                                Modifier.fillMaxSize()
                                                                        .statusBarsPadding()
                                                                        .padding(
                                                                                horizontal = 20.dp
                                                                        ),
                                                        verticalAlignment =
                                                                Alignment.CenterVertically
                                                ) {
                                                        // 图标带发光效果
                                                        Box {
                                                                // 发光背景
                                                                Icon(
                                                                        imageVector =
                                                                                Icons.Filled
                                                                                        .Celebration,
                                                                        contentDescription = null,
                                                                        modifier =
                                                                                Modifier.size(
                                                                                                iconSize +
                                                                                                        8.dp
                                                                                        )
                                                                                        .blur(8.dp)
                                                                                        .graphicsLayer {
                                                                                                alpha =
                                                                                                        shimmerAlpha
                                                                                        },
                                                                        tint = Color.White
                                                                )
                                                                // 主图标
                                                                Icon(
                                                                        imageVector =
                                                                                Icons.Filled
                                                                                        .Celebration,
                                                                        contentDescription = null,
                                                                        modifier =
                                                                                Modifier.size(
                                                                                        iconSize
                                                                                ),
                                                                        tint = Color.White
                                                                )
                                                        }
                                                        Spacer(modifier = Modifier.width(14.dp))
                                                        Column(modifier = Modifier.weight(1f)) {
                                                                Text(
                                                                        text =
                                                                                todayAnniversaries
                                                                                        .joinToString(
                                                                                                "、"
                                                                                        ) {
                                                                                                it.name
                                                                                        },
                                                                        style =
                                                                                if (isExpanded)
                                                                                        MaterialTheme
                                                                                                .typography
                                                                                                .headlineSmall
                                                                                else
                                                                                        MaterialTheme
                                                                                                .typography
                                                                                                .titleMedium,
                                                                        fontWeight =
                                                                                FontWeight.Bold,
                                                                        color = Color.White,
                                                                        maxLines =
                                                                                if (isExpanded) 2
                                                                                else 1,
                                                                        overflow =
                                                                                TextOverflow
                                                                                        .Ellipsis
                                                                )
                                                                if (isExpanded) {
                                                                        Spacer(
                                                                                modifier =
                                                                                        Modifier.height(
                                                                                                6.dp
                                                                                        )
                                                                        )
                                                                        Text(
                                                                                text =
                                                                                        festivalTheme
                                                                                                .greeting,
                                                                                style =
                                                                                        MaterialTheme
                                                                                                .typography
                                                                                                .bodyLarge,
                                                                                color =
                                                                                        Color.White
                                                                                                .copy(
                                                                                                        alpha =
                                                                                                                0.95f
                                                                                                ),
                                                                                fontWeight =
                                                                                        FontWeight
                                                                                                .Medium
                                                                        )
                                                                }
                                                        }

                                                        // 菜单按钮
                                                        Box {
                                                                IconButton(
                                                                        onClick = {
                                                                                showMenu = true
                                                                        }
                                                                ) {
                                                                        Icon(
                                                                                Icons.Default
                                                                                        .MoreVert,
                                                                                contentDescription =
                                                                                        "更多选项",
                                                                                tint = Color.White
                                                                        )
                                                                }
                                                                DropdownMenu(
                                                                        expanded = showMenu,
                                                                        onDismissRequest = {
                                                                                showMenu = false
                                                                        },
                                                                        modifier =
                                                                                Modifier.padding(
                                                                                        horizontal =
                                                                                                8.dp
                                                                                )
                                                                ) {
                                                                        DropdownMenuItem(
                                                                                text = {
                                                                                        Text(
                                                                                                "导出数据",
                                                                                                style =
                                                                                                        MaterialTheme
                                                                                                                .typography
                                                                                                                .bodyLarge,
                                                                                                fontWeight =
                                                                                                        FontWeight
                                                                                                                .Medium
                                                                                        )
                                                                                },
                                                                                onClick = {
                                                                                        showMenu =
                                                                                                false
                                                                                        val fileName =
                                                                                                "daymemo_backup_${
                                                    LocalDateTime.now().format(
                                                        DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")
                                                    )
                                                }.json"
                                                                                        exportLauncher
                                                                                                .launch(
                                                                                                        fileName
                                                                                                )
                                                                                },
                                                                                leadingIcon = {
                                                                                        Icon(
                                                                                                Icons.Default
                                                                                                        .Upload,
                                                                                                contentDescription =
                                                                                                        null,
                                                                                                tint =
                                                                                                        MaterialTheme
                                                                                                                .colorScheme
                                                                                                                .primary
                                                                                        )
                                                                                },
                                                                                contentPadding =
                                                                                        PaddingValues(
                                                                                                horizontal =
                                                                                                        16.dp,
                                                                                                vertical =
                                                                                                        8.dp
                                                                                        )
                                                                        )
                                                                        DropdownMenuItem(
                                                                                text = {
                                                                                        Text(
                                                                                                "导入数据",
                                                                                                style =
                                                                                                        MaterialTheme
                                                                                                                .typography
                                                                                                                .bodyLarge,
                                                                                                fontWeight =
                                                                                                        FontWeight
                                                                                                                .Medium
                                                                                        )
                                                                                },
                                                                                onClick = {
                                                                                        showMenu =
                                                                                                false
                                                                                        importLauncher
                                                                                                .launch(
                                                                                                        arrayOf(
                                                                                                                "application/json"
                                                                                                        )
                                                                                                )
                                                                                },
                                                                                leadingIcon = {
                                                                                        Icon(
                                                                                                Icons.Default
                                                                                                        .Download,
                                                                                                contentDescription =
                                                                                                        null,
                                                                                                tint =
                                                                                                        MaterialTheme
                                                                                                                .colorScheme
                                                                                                                .secondary
                                                                                                                .takeIf {
                                                                                                                        MaterialTheme
                                                                                                                                .colorScheme
                                                                                                                                .primary !=
                                                                                                                                MaterialTheme
                                                                                                                                        .colorScheme
                                                                                                                                        .secondary
                                                                                                                }
                                                                                                                ?: MaterialTheme
                                                                                                                        .colorScheme
                                                                                                                        .primary
                                                                                        )
                                                                                },
                                                                                contentPadding =
                                                                                        PaddingValues(
                                                                                                horizontal =
                                                                                                        16.dp,
                                                                                                vertical =
                                                                                                        8.dp
                                                                                        )
                                                                        )
                                                                }
                                                        }
                                                }
                                        }
                                } else {
                                        // 普通标题栏
                                        TopAppBar(
                                                title = {
                                                        Text(
                                                                text = "纪念日",
                                                                style =
                                                                        MaterialTheme.typography
                                                                                .titleLarge
                                                        )
                                                },
                                                colors =
                                                        TopAppBarDefaults.topAppBarColors(
                                                                containerColor =
                                                                        MaterialTheme.colorScheme
                                                                                .surface,
                                                        ),
                                                actions = {
                                                        Box {
                                                                IconButton(
                                                                        onClick = {
                                                                                showMenu = true
                                                                        }
                                                                ) {
                                                                        Icon(
                                                                                Icons.Default
                                                                                        .MoreVert,
                                                                                contentDescription =
                                                                                        "更多选项"
                                                                        )
                                                                }
                                                                DropdownMenu(
                                                                        expanded = showMenu,
                                                                        onDismissRequest = {
                                                                                showMenu = false
                                                                        },
                                                                        modifier =
                                                                                Modifier.padding(
                                                                                        horizontal =
                                                                                                8.dp
                                                                                )
                                                                ) {
                                                                        DropdownMenuItem(
                                                                                text = {
                                                                                        Text(
                                                                                                "导出数据",
                                                                                                style =
                                                                                                        MaterialTheme
                                                                                                                .typography
                                                                                                                .bodyLarge,
                                                                                                fontWeight =
                                                                                                        FontWeight
                                                                                                                .Medium
                                                                                        )
                                                                                },
                                                                                onClick = {
                                                                                        showMenu =
                                                                                                false
                                                                                        val fileName =
                                                                                                "daymemo_backup_${
                                                    LocalDateTime.now().format(
                                                        DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")
                                                    )
                                                }.json"
                                                                                        exportLauncher
                                                                                                .launch(
                                                                                                        fileName
                                                                                                )
                                                                                },
                                                                                leadingIcon = {
                                                                                        Icon(
                                                                                                Icons.Default
                                                                                                        .Upload,
                                                                                                contentDescription =
                                                                                                        null,
                                                                                                tint =
                                                                                                        MaterialTheme
                                                                                                                .colorScheme
                                                                                                                .primary
                                                                                        )
                                                                                },
                                                                                contentPadding =
                                                                                        PaddingValues(
                                                                                                horizontal =
                                                                                                        16.dp,
                                                                                                vertical =
                                                                                                        8.dp
                                                                                        )
                                                                        )
                                                                        DropdownMenuItem(
                                                                                text = {
                                                                                        Text(
                                                                                                "导入数据",
                                                                                                style =
                                                                                                        MaterialTheme
                                                                                                                .typography
                                                                                                                .bodyLarge,
                                                                                                fontWeight =
                                                                                                        FontWeight
                                                                                                                .Medium
                                                                                        )
                                                                                },
                                                                                onClick = {
                                                                                        showMenu =
                                                                                                false
                                                                                        importLauncher
                                                                                                .launch(
                                                                                                        arrayOf(
                                                                                                                "application/json"
                                                                                                        )
                                                                                                )
                                                                                },
                                                                                leadingIcon = {
                                                                                        Icon(
                                                                                                Icons.Default
                                                                                                        .Download,
                                                                                                contentDescription =
                                                                                                        null,
                                                                                                tint =
                                                                                                        MaterialTheme
                                                                                                                .colorScheme
                                                                                                                .secondary
                                                                                                                .takeIf {
                                                                                                                        MaterialTheme
                                                                                                                                .colorScheme
                                                                                                                                .primary !=
                                                                                                                                MaterialTheme
                                                                                                                                        .colorScheme
                                                                                                                                        .secondary
                                                                                                                }
                                                                                                                ?: MaterialTheme
                                                                                                                        .colorScheme
                                                                                                                        .primary
                                                                                        )
                                                                                },
                                                                                contentPadding =
                                                                                        PaddingValues(
                                                                                                horizontal =
                                                                                                        16.dp,
                                                                                                vertical =
                                                                                                        8.dp
                                                                                        )
                                                                        )
                                                                }
                                                        }
                                                }
                                        )
                                }
                        }
                },
                floatingActionButton = {
                        if (currentRoute == AppRoutes.HOME) {
                                AnimatedVisibility(
                                        visible = isExpanded,
                                        enter =
                                                scaleIn(
                                                        animationSpec =
                                                                tween(
                                                                        durationMillis = 300,
                                                                        easing = FastOutSlowInEasing
                                                                )
                                                ) +
                                                        fadeIn(
                                                                animationSpec =
                                                                        tween(durationMillis = 300)
                                                        ),
                                        exit =
                                                scaleOut(
                                                        animationSpec =
                                                                tween(
                                                                        durationMillis = 200,
                                                                        easing =
                                                                                FastOutLinearInEasing
                                                                )
                                                ) +
                                                        fadeOut(
                                                                animationSpec =
                                                                        tween(durationMillis = 200)
                                                        )
                                ) {
                                        ExtendedFloatingActionButton(
                                                onClick = {
                                                        navigationActions.navigateToAddAnniversary()
                                                },
                                                icon = {
                                                        Icon(
                                                                Icons.Filled.Add,
                                                                contentDescription = null
                                                        )
                                                },
                                                text = { Text("添加") },
                                                containerColor = MaterialTheme.colorScheme.surface,
                                                contentColor = MaterialTheme.colorScheme.primary
                                        )
                                }
                        }
                }
        ) { innerPadding ->
                AppNavigation(
                        navController = navController,
                        modifier = Modifier.padding(innerPadding).navigationBarsPadding(),
                        viewModel = viewModel,
                        onSaveAnniversary = { anniversary ->
                                Toast.makeText(
                                                context,
                                                "已保存: ${anniversary.name}",
                                                Toast.LENGTH_SHORT
                                        )
                                        .show()
                        },
                        onScrollChanged = { scrollOffset -> isExpanded = scrollOffset < 50 }
                )
        }
}
