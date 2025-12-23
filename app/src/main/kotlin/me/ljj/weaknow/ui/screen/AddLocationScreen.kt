package me.ljj.weaknow.ui.screen

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBackIos
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import me.ljj.weaknow.core.constant.Alpha
import me.ljj.weaknow.core.constant.Padding
import me.ljj.weaknow.core.constant.RecommendedCities
import me.ljj.weaknow.core.util.ToastManager
import me.ljj.weaknow.ui.component.TitleContentConstraintType
import me.ljj.weaknow.ui.component.TopTitleBar
import me.ljj.weaknow.viewmodel.HomeViewModel

@Composable
fun AddLocationScreen(
    context: Context,
    viewModel: HomeViewModel,
    navController: NavController
) {
    Scaffold(
        topBar = {
            TopTitleBar(
                containerColor = MaterialTheme.colorScheme.tertiary,
                titleContentConstraintType = TitleContentConstraintType.START,
                leftContent = {
                    IconButton(
                        onClick = { navController.navigate(Screen.UserLocation.route) {
                            launchSingleTop = true
                        } },
                        colors = IconButtonDefaults.iconButtonColors(
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBackIos,
                            contentDescription = "返回管理城市页"
                        )
                    }
                },
                titleContent = {
                    Text(
                        text = "添加城市",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.tertiary)
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            val columnSize = 3
            LazyVerticalGrid(
                columns = GridCells.Fixed(columnSize),
                modifier = Modifier.fillMaxSize()
            ) {
                val itemsCount = 1 + RecommendedCities.cities.size
                items(7) { index ->
                    val itemText = when (index) {
                        0 -> "当前位置"
                        else -> RecommendedCities.cities[index - 1].name
                    }
                    GridItem(
                        text = itemText,
                        showTopBorder = index < columnSize,
                        showLeftBorder = index % columnSize == 0,
                    ) {
                        when (index) {
                            0 -> { viewModel.getLocation { result ->
                                if (result.isSuccess) {
                                    ToastManager.show(context, result.getOrNull()?.address.toString())
                                } else {
                                    ToastManager.show(
                                        context,
                                        result.exceptionOrNull()?.message.toString()
                                    )
                                }
                            } }
                            else -> {
                                ToastManager.show(context, "点击了${itemText}")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GridItem(
    text: String,
    showTopBorder: Boolean = false,
    showLeftBorder: Boolean = false,
    onClick: () -> Unit
) {
    val borderColor = MaterialTheme.colorScheme.onTertiary.copy(alpha = Alpha.BORDER)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .drawBehind {
                drawLine(
                    color = borderColor,
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = 1.dp.toPx()
                )
                drawLine(
                    color = borderColor,
                    start = Offset(size.width, 0f),
                    end = Offset(size.width, size.height),
                    strokeWidth = 1.dp.toPx()
                )
                if (showTopBorder) {
                    drawLine(
                        color = borderColor,
                        start = Offset(0f, 0f),
                        end = Offset(size.width, 0f),
                        strokeWidth = 1.dp.toPx()
                    )
                }
                if (showLeftBorder) {
                    drawLine(
                        color = borderColor,
                        start = Offset(0f, 0f),
                        end = Offset(0f, size.height),
                        strokeWidth = 1.dp.toPx()
                    )
                }
            }
            .padding(horizontal = Padding.CARD_INNER, vertical = Padding.LOCATION_CARD_INNER),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}