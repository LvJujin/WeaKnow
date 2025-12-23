@file:OptIn(ExperimentalMaterial3Api::class)

package me.ljj.weaknow.ui.screen

import android.content.Context
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import me.ljj.weaknow.R
import me.ljj.weaknow.core.constant.Alpha
import me.ljj.weaknow.core.constant.Padding
import me.ljj.weaknow.core.util.ToastManager
import me.ljj.weaknow.ui.component.TopTitleBar
import me.ljj.weaknow.ui.component.TransparentCard
import me.ljj.weaknow.viewmodel.HomeViewModel

enum class Screen(val route: String) {
    Home("home"),
    UserLocation("userLocation"),
    AddLocation("addLocation")
}

enum class WallPaperType {
    IMAGE, COLOR, GRADIENT
}

@Composable
fun Navigation(context: Context, viewModel: HomeViewModel) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(context, viewModel, navController)
        }
        composable(
            Screen.UserLocation.route,
            enterTransition = {
                slideInHorizontally(
                    initialOffsetX = { fullWidth -> -fullWidth },
                    animationSpec = tween(240)
                )
            },
            exitTransition = {
                slideOutHorizontally(
                    targetOffsetX = { fullWidth -> -fullWidth },
                    animationSpec = tween(240)
                )
            }
        ) {
            UserLocationScreen(context, navController)
        }
        composable(
            Screen.AddLocation.route,
            enterTransition = {
                slideInHorizontally(
                    initialOffsetX = { fullWidth -> 2 * fullWidth },
                    animationSpec = tween(240)
                )
            },
            exitTransition = {
                slideOutHorizontally(
                    targetOffsetX = { fullWidth -> -2 * fullWidth },
                    animationSpec = tween(240)
                )
            }
        ) {
            AddLocationScreen(context, viewModel, navController)
        }
    }
}

/**
 * 主页
 */
@Composable
fun HomeScreen(
    context: Context,
    viewModel: HomeViewModel,
    navController: NavController
) {
    Scaffold(
        topBar = {
            TopTitleBar(
                leftContent = {
                    IconButton(
                        onClick = {
                            navController.navigate(Screen.UserLocation.route) {
                                launchSingleTop = true
                            }
                        },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = Alpha.BUTTON),
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "所在地管理")
                    }
                },
                titleContent = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "标题",
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.titleLarge
                        )
                        LazyRow {  }
                    }
                },
                rightContent = {
                    Box {
                        var expanded by remember { mutableStateOf(false) }
                        IconButton(
                            onClick = { expanded = true },
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = Alpha.BUTTON),
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Icon(Icons.Default.Menu, contentDescription = "菜单")
                        }
                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("设置") },
                                onClick = {
                                    expanded = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("关于") },
                                onClick = {
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        BackgroundWallpaper {
            ContentArea(context, viewModel, innerPadding)
        }
    }
}

/**
 * 背景壁纸，可使用图片、纯色、渐变色等
 */
@Composable
fun BackgroundWallpaper(
    type: WallPaperType = WallPaperType.COLOR,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize().then(
            when (type) {
                WallPaperType.IMAGE -> Modifier
                WallPaperType.COLOR -> Modifier.background(MaterialTheme.colorScheme.tertiary)
                WallPaperType.GRADIENT -> Modifier.background(
                    Brush.verticalGradient(
                        listOf(MaterialTheme.colorScheme.tertiary, MaterialTheme.colorScheme.secondary)
                    )
                )
            }
        )
    ) {
        if (type == WallPaperType.IMAGE) {
            Image(
                painter = painterResource(R.drawable.bg),
                contentDescription = "天气背景",
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(alpha = Alpha.BACKGROUND),
                contentScale = ContentScale.Crop
            )
        }
        content()
    }
}

/**
 * 内容区
 */
@Composable
fun ContentArea(
    context: Context,
    viewModel: HomeViewModel,
    innerPadding: PaddingValues = PaddingValues()
) {
    var isRefreshing by remember { mutableStateOf(false) }
    var showTips by remember { mutableStateOf(true) }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .padding(horizontal = Padding.AREA_INNER)
    ) {
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = {
                isRefreshing = true
                viewModel.updateCurrentWeather(39.9, 116.4) { result ->
                    isRefreshing = false
                    if (result.isSuccess) {
                        ToastManager.show(context, "当前天气：${result.getOrNull()?.now?.text}")
                    } else {
                        ToastManager.show(context, "刷新失败，请检查网络连接")
                    }
                }
            },
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(Padding.CARD_BETWEEN)
            ) {
                if (showTips) {
                    item {
                        TransparentCard(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "提示",
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                    }
                }
                item {
                    TransparentCard(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "24小时天气",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                }
                item {
                    TransparentCard(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "7天天气",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                }
                // LazyVerticalStaggeredGrid
            }
        }
    }
}