package me.ljj.weaknow.ui.screen

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.RestoreFromTrash
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import me.ljj.weaknow.core.constant.Padding
import me.ljj.weaknow.core.constant.Size
import me.ljj.weaknow.core.util.ToastManager
import me.ljj.weaknow.ui.component.RoundedCornerCard
import me.ljj.weaknow.ui.component.SwipeableContainer
import me.ljj.weaknow.ui.component.TitleContentConstraintType
import me.ljj.weaknow.ui.component.TopTitleBar
import me.ljj.weaknow.viewmodel.HomeViewModel

@Composable
fun UserLocationScreen(
    context: Context,
    viewModel: HomeViewModel,
    navController: NavController
) {
    Scaffold(
        topBar = {
            TopTitleBar(
                containerColor = MaterialTheme.colorScheme.background,
                titleContentConstraintType = TitleContentConstraintType.START,
                leftContent = {
                    IconButton(
                        onClick = { navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.UserLocation.route) { inclusive = true }
                            launchSingleTop = true
                        } },
                        colors = IconButtonDefaults.iconButtonColors(
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "返回首页"
                        )
                    }
                },
                titleContent = {
                    Text(
                        text = "管理所在地",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            )
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(Padding.AREA_INNER),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(Size.ROUNDED_CORNER))
                        .clickable(onClick = {
                            navController.navigate(Screen.AddLocation.route) {
                                launchSingleTop = true
                            }
                        })
                        .padding(Padding.CARD_INNER),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "添加所在地"
                    )
                    Text(
                        text = "添加所在地",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    ) { innerPadding ->
        UserLocationContent(context, viewModel, navController, innerPadding)
    }
}

@Composable
fun UserLocationContent(
    context: Context,
    viewModel: HomeViewModel,
    navController: NavController,
    innerPadding: PaddingValues = PaddingValues()
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(innerPadding)
            .padding(horizontal = Padding.AREA_INNER),
        contentAlignment = Alignment.Center
    ) {
//        val updating = viewModel.updating.collectAsState().value
        val userLocationList by viewModel.userLocationList.collectAsState()
//        if (updating) {
//            Box(
//                modifier = Modifier.fillMaxSize(),
//                contentAlignment = Alignment.Center
//            ) {
//                CircularProgressIndicator(
//                    color = MaterialTheme.colorScheme.secondary,
//                    strokeWidth = 6.dp
//                )
//            }
//        } else
        if (userLocationList.isEmpty()) {
            Text(
                text = "暂无所在地",
                style = MaterialTheme.typography.titleLarge
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(Padding.CARD_BETWEEN)
            ) {
                items(userLocationList.size) { index ->
                    val scope = rememberCoroutineScope()
                    val userLocation = userLocationList[index]
                    val nowWeather = viewModel.nowWeathers.collectAsState().value[index]
                    val swipeState = rememberSwipeToDismissBoxState(
                        initialValue = SwipeToDismissBoxValue.Settled,
                        positionalThreshold = { it * 0.5f }
                    )
                    val cardHeight = remember { mutableFloatStateOf(0f) }
                    SwipeableContainer(
                        swipeState = swipeState,
                        backgroundContent = {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(cardHeight.floatValue.dp)
                                    .padding(Padding.CARD_INNER)
                                    .clip(RoundedCornerShape(Size.ROUNDED_CORNER))
                                    .background(MaterialTheme.colorScheme.primary),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = {
                                        viewModel.deleteLocation(userLocation.id) { result ->
                                            if (result){
                                                viewModel.updateAll()
                                                ToastManager.show(context, "删除成功")
                                            } else {
                                                ToastManager.show(context, "删除失败")
                                            }
                                        }
                                    },
                                    colors = IconButtonDefaults.iconButtonColors(
                                        contentColor = MaterialTheme.colorScheme.error
                                    )
                                ) {
                                    Icon(
                                        modifier = Modifier.size(Size.BUTTON_ICON),
                                        imageVector = Icons.Filled.RestoreFromTrash,
                                        contentDescription = "删除"
                                    )
                                }
                                Spacer(modifier = Modifier.width(Padding.CARD_BETWEEN))
                                IconButton(
                                    onClick = {
                                        scope.launch {
                                            swipeState.snapTo(SwipeToDismissBoxValue.Settled)
                                        }
                                    }
                                ) {
                                    Icon(
                                        modifier = Modifier.size(Size.BUTTON_ICON),
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                                        contentDescription = "关闭"
                                    )
                                }
                            }
                        },
                        foregroundContent = {
                            RoundedCornerCard(
                                onClick = {
                                    viewModel.updateIndex(index)
                                    navController.navigate(Screen.Home.route) {
                                        popUpTo(Screen.UserLocation.route) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                },
                                modifier = Modifier.onGloballyPositioned { coordinates ->
                                    cardHeight.floatValue = coordinates.size.height.toFloat()
                                },
                                color = MaterialTheme.colorScheme.primary,
                                content = {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(Padding.CARD_INNER),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row {
                                            Text(
                                                userLocation.district.ifEmpty { userLocation.city }
                                            )
                                            if (userLocation.isDefault) {
                                                Icon(
                                                    Icons.Default.LocationOn,
                                                    contentDescription = "当前所在地标记"
                                                )
                                            }
                                        }
                                        Row {
                                            Column(
                                                horizontalAlignment = Alignment.End,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                nowWeather?.let { weather ->
                                                    if (weather.temp.isEmpty() && weather.text.isEmpty()) {
                                                        Text("暂无数据")
                                                    } else {
                                                        if (weather.temp.isNotEmpty()) Text("${weather.temp}℃")
                                                        if (weather.text.isNotEmpty()) Text(weather.text)
                                                    }
                                                } ?: run {
                                                    Text("暂无数据")
                                                }
                                            }
                                        }
                                    }
                                }
                            )
                        }
                    )
                }
            }
        }
    }
}