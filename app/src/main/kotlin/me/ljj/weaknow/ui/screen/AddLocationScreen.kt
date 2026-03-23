package me.ljj.weaknow.ui.screen

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowBackIos
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.amap.api.location.AMapLocation
import me.ljj.weaknow.core.constant.City
import me.ljj.weaknow.core.constant.Padding
import me.ljj.weaknow.core.constant.RecommendedCities
import me.ljj.weaknow.core.constant.Size
import me.ljj.weaknow.core.constant.TimeConstants.ANIMATION_TIME
import me.ljj.weaknow.core.util.NetworkUtil
import me.ljj.weaknow.core.util.ToastManager
import me.ljj.weaknow.data.local.entity.LocationEntity
import me.ljj.weaknow.ui.component.GridItem
import me.ljj.weaknow.ui.component.SettingDivider
import me.ljj.weaknow.ui.component.SettingItem
import me.ljj.weaknow.ui.component.TitleContentConstraintType
import me.ljj.weaknow.ui.component.TopTitleBar
import me.ljj.weaknow.viewmodel.HomeViewModel

@Composable
fun AddLocationScreen(
    context: Context,
    viewModel: HomeViewModel,
    navController: NavController
) {
    var isSearchFocused by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    Scaffold(
        topBar = {
            Column {
                AnimatedVisibility(
                    visible = !isSearchFocused,
                    enter = expandVertically(
                        expandFrom = Alignment.Top,
                        animationSpec = tween(ANIMATION_TIME)
                    ),
                    exit = shrinkVertically(
                        shrinkTowards = Alignment.Top,
                        animationSpec = tween(ANIMATION_TIME)
                    )
                ) {
                    TopTitleBar(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentConstraintType = TitleContentConstraintType.START,
                        leftContent = {
                            IconButton(
                                onClick = {
                                    backToUserLocationScreen(navController)
                                },
                                colors = IconButtonDefaults.iconButtonColors(
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBackIos,
                                    contentDescription = "返回管理所在地页"
                                )
                            }
                        },
                        titleContent = {
                            Text(
                                text = "添加所在地",
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                    )
                }
                AnimatedVisibility(
                    visible = true,
                    enter = slideInVertically(
                        initialOffsetY = { if (isSearchFocused) 0 else it },
                        animationSpec = tween(ANIMATION_TIME)
                    ),
                    exit = slideOutVertically(
                        targetOffsetY = { if (isSearchFocused) 0 else it },
                        animationSpec = tween(ANIMATION_TIME)
                    )
                ) {
                    SearchArea(
                        context,
                        searchQuery = searchQuery,
                        onSearchQueryChange = {
                            searchQuery = it
                            if (searchQuery.isNotEmpty()) {
                                viewModel.lookupCity(searchQuery)
                            } else {
                                viewModel.clearLookupResult()
                            }
                        },
                        isFocused = isSearchFocused
                    ) {
                        isSearchFocused = it
                        if (!it) {
                            viewModel.clearLookupResult()
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        AddLocationContent(
            context,
            viewModel,
            navController,
            isSearchFocused,
            innerPadding
        )
    }
}

@Composable
fun AddLocationContent(
    context: Context,
    viewModel: HomeViewModel,
    navController: NavController,
    isSearchFocused: Boolean,
    innerPadding: PaddingValues = PaddingValues()
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(innerPadding)
    ) {
        AnimatedVisibility(
            visible = isSearchFocused,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = tween(ANIMATION_TIME)
            ),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = tween(ANIMATION_TIME)
            )
        ) {
            SearchResultArea(context, viewModel, navController)
        }
        AnimatedVisibility(
            visible = !isSearchFocused,
            enter = expandVertically(
                expandFrom = Alignment.Top,
                animationSpec = tween(ANIMATION_TIME)
            ),
            exit = shrinkVertically(
                shrinkTowards = Alignment.Top,
                animationSpec = tween(ANIMATION_TIME)
            )
        ) {
            RecommendedCityArea(context, viewModel, navController)
        }
    }
}

@Composable
private fun SearchArea(
    context: Context,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    isFocused: Boolean,
    onFocusChanged: (Boolean) -> Unit
) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val statusBarPadding = with(LocalDensity.current) {
        WindowInsets.statusBars.getTop(this).toDp()
    }
    val animatedPadding by animateDpAsState(
        targetValue = if (isFocused) statusBarPadding else 0.dp,
        animationSpec = tween(ANIMATION_TIME)
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = animatedPadding)
    ) {
        TextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(Padding.WIDGET_INNER)
                .onFocusChanged { focusState ->
                    val state = focusState.isFocused
                    onFocusChanged(state)
                    if (state) {
                        NetworkUtil.checkAndToast(context)
                    }
                },
            leadingIcon = {
                if (isFocused) {
                    IconButton(onClick = {
                        onSearchQueryChange("")
                        focusManager.clearFocus()
                        onFocusChanged(false)
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "返回"
                        )
                    }
                } else {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null
                    )
                }
            },
            placeholder = { Text(text = "请输入城市名称") },
            maxLines = 1,
            shape = RoundedCornerShape(Size.ROUNDED_CORNER),
            colors = TextFieldDefaults.colors(
                focusedIndicatorColor = MaterialTheme.colorScheme.primary
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(
                onSearch = {
                    // 搜索完成后隐藏键盘
                    keyboardController?.hide()
                }
            )
        )
    }
}

@Composable
private fun SearchResultArea(
    context: Context,
    viewModel: HomeViewModel,
    navController: NavController
) {
    val lookupResult = viewModel.lookupResult.collectAsState().value
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Text(
            "全部城市",
            modifier = Modifier.padding(Padding.AREA_INNER)
        )
        if (lookupResult.isNotEmpty()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                itemsIndexed(lookupResult) { index, location ->
                    SettingItem(
                        title = "${location.name}，${location.adm2}，${location.adm1}，${location.country}",
                        icon = null
                    ) {
                        viewModel.convertCoordinateToLocation(
                            location.lon.toDouble(), location.lat.toDouble(),
                            onSuccess = { aMapLocation ->
                                if (location.name != location.adm2) {
                                    // 区县精度
                                    viewModel.searchKeyword(
                                        location.name,
                                        location.adm2,
                                        onSuccess = { aMapSearchResponse ->
                                            if (aMapSearchResponse.pois.isNotEmpty()) {
                                                aMapLocation.district = aMapSearchResponse.pois.first { it.cityname.contains(location.adm2) }.adname
                                            } else {
                                                Toast.makeText(context, "无法获取区县名称，使用城市名称：${aMapLocation.city}", Toast.LENGTH_SHORT).show()
                                            }
                                            saveSelectedLocation(context, viewModel, aMapLocation, false)
                                            backToUserLocationScreen(navController)
                                        },
                                        onFailure = {
                                            Toast.makeText(context, "获取详细位置信息失败", Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                } else {
                                    // 城市精度
                                    saveSelectedLocation(context, viewModel, aMapLocation, false)
                                    backToUserLocationScreen(navController)
                                }
                            }
                        ) {
                            Toast.makeText(context, "获取位置信息失败", Toast.LENGTH_SHORT).show()
                        }
                    }
                    if (index != lookupResult.lastIndex) {
                        SettingDivider()
                    }
                }
            }
        } else {
            Text(
                text = "没有搜索结果",
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(Padding.WIDGET_INNER)
            )
        }
    }
}

@Composable
private fun RecommendedCityArea(
    context: Context,
    viewModel: HomeViewModel,
    navController: NavController
) {
    Column {
        Text(
            text = "推荐城市",
            modifier = Modifier.padding(Padding.WIDGET_INNER),
            style = MaterialTheme.typography.titleMedium
        )
        val columnSize = 3
        val existingLocations = viewModel.userLocationList.collectAsState().value
        LazyVerticalGrid(
            columns = GridCells.Fixed(columnSize),
            modifier = Modifier.fillMaxSize()
        ) {
            items(1 + RecommendedCities.cities.size) { index ->
                val city = when (index) {
                    0 -> City("当前位置", 0.0, 0.0)
                    else -> RecommendedCities.cities[index - 1]
                }
                GridItem(
                    text = city.name,
                    index = index,
                    columnSize = columnSize,
                    enabled = when (index) {
                        0 -> !existingLocations.any { it.isDefault }
                        else -> !existingLocations.any { it.name == city.name + "市" }
                    }
                ) {
                    if (!NetworkUtil.checkAndToast(context)) return@GridItem
                    when (index) {
                        0 -> {
                            viewModel.getLocation(
                                onSuccess = { aMapLocation ->
                                    saveSelectedLocation(context, viewModel, aMapLocation, true)
                                    backToUserLocationScreen(navController)
                                },
                                onFailure = { _ ->
                                    Toast.makeText(context, "获取位置信息失败", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                        else -> {
                            val lng = city.longitude
                            val lat = city.latitude
                            viewModel.convertCoordinateToLocation(
                                lng, lat,
                                onSuccess = { aMapLocation ->
                                    saveSelectedLocation(context, viewModel, aMapLocation, false)
                                    backToUserLocationScreen(navController)
                                }
                            ) {
                                Toast.makeText(context, "获取位置信息失败", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
            }
        }
    }

}

private fun saveSelectedLocation(
    context: Context,
    viewModel: HomeViewModel,
    location: AMapLocation,
    isDefault: Boolean = false
) {
    val id = if (!location.district.isNullOrBlank()) location.adCode.toInt() else location.cityCode.toInt()
    val name = if (!location.district.isNullOrBlank()) location.district else location.city
    val entity = LocationEntity(
        id, name, isDefault,
        location.longitude, location.latitude,
        location.province, location.city, location.district
    )
    viewModel.saveLocation(entity) { result ->
        if (result) {
            ToastManager.show(context, "所在地保存成功")
        } else {
            Toast.makeText(context, "已有相同的所在地", Toast.LENGTH_SHORT).show()
        }
    }
}

private fun backToUserLocationScreen(navController: NavController) {
    navController.navigate(Screen.UserLocation.route) {
        launchSingleTop = true
        popUpTo(Screen.AddLocation.route) { inclusive = true }
    }
}