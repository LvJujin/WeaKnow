package me.ljj.weaknow.ui.screen

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.navigation.NavController
import me.ljj.weaknow.core.constant.Padding
import me.ljj.weaknow.ui.component.TitleContentConstraintType
import me.ljj.weaknow.ui.component.TopTitleBar

@Composable
fun UserLocationScreen(
    context: Context,
    navController: NavController
) {
    Scaffold(
        topBar = {
            TopTitleBar(
                containerColor = MaterialTheme.colorScheme.tertiary,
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
                        text = "管理城市",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.tertiary)
                    .padding(Padding.AREA_INNER),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                IconButton(
                    onClick = {
                        navController.navigate(Screen.AddLocation.route) {
                            launchSingleTop = true
                        }
                    },
                    colors = IconButtonDefaults.iconButtonColors(
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "添加城市"
                    )
                }
                Text(
                    text = "添加城市",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.tertiary)
                .padding(innerPadding)
                .padding(horizontal = Padding.AREA_INNER),
            contentAlignment = Alignment.Center
        ) {
            LazyColumn {

            }
        }
    }
}