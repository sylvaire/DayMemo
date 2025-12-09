package com.sun.daymemo.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sun.daymemo.model.Anniversary
import com.sun.daymemo.ui.screens.AddAnniversaryScreen
import com.sun.daymemo.ui.screens.AnniversaryListScreen
import com.sun.daymemo.viewmodel.AnniversaryViewModel

/** 应用导航路由 */
object AppRoutes {
    const val HOME = "home"
    const val ADD_ANNIVERSARY = "add_anniversary"
    const val EDIT_ANNIVERSARY = "edit_anniversary"
}

/** 应用导航控制器 */
class AppNavigationActions(private val navController: NavHostController) {

    /** 导航到添加纪念日页面 */
    fun navigateToAddAnniversary() {
        navController.navigate(AppRoutes.ADD_ANNIVERSARY)
    }

    /** 导航到编辑纪念日页面 */
    fun navigateToEditAnniversary(anniversaryId: Int) {
        navController.navigate("${AppRoutes.EDIT_ANNIVERSARY}/$anniversaryId")
    }

    /** 返回上一页 */
    fun navigateBack() {
        navController.popBackStack()
    }
}

/** 应用导航组件 */
@Composable
fun AppNavigation(
        modifier: Modifier = Modifier,
        startDestination: String = AppRoutes.HOME,
        navController: NavHostController = rememberNavController(),
        onSaveAnniversary: (Anniversary) -> Unit = {},
        viewModel: AnniversaryViewModel = viewModel(),
        onScrollChanged: (Int) -> Unit = {}
) {
    // 创建导航动作
    val navigationActions = remember(navController) { AppNavigationActions(navController) }

    NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = modifier
    ) {
        // 首页
        composable(AppRoutes.HOME) {
            AnniversaryListScreen(
                    viewModel = viewModel,
                    onItemClick = { /* 处理点击事件项 */},
                    onEditAnniversary = { anniversary ->
                        navigationActions.navigateToEditAnniversary(anniversary.id)
                    },
                    onScrollChanged = onScrollChanged
            )
        }

        // 添加纪念日页面
        composable(AppRoutes.ADD_ANNIVERSARY) {
            AddAnniversaryScreen(
                    onNavigateBack = { navigationActions.navigateBack() },
                    onSaveAnniversary = onSaveAnniversary,
                    viewModel = viewModel
            )
        }

        // 编辑纪念日页面
        composable(
                route = "${AppRoutes.EDIT_ANNIVERSARY}/{anniversaryId}",
                arguments = listOf(navArgument("anniversaryId") { type = NavType.IntType })
        ) { backStackEntry ->
            val anniversaryId = backStackEntry.arguments?.getInt("anniversaryId") ?: -1
            AddAnniversaryScreen(
                    onNavigateBack = { navigationActions.navigateBack() },
                    onSaveAnniversary = onSaveAnniversary,
                    viewModel = viewModel,
                    editingAnniversaryId = anniversaryId
            )
        }
    }
}
