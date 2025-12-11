@file:OptIn(ExperimentalMaterial3Api::class)

package me.ljj.weaknow.ui.activity

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import me.ljj.weaknow.R
import me.ljj.weaknow.core.util.ToastManager
import me.ljj.weaknow.ui.theme.WeaKnowTheme

class MainActivity : ComponentActivity() {
    private val context = this

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initDispatcher()
        enableEdgeToEdge()
        setContent {
            WeaKnowTheme {
                MainScreen()
            }
        }
    }

    private fun initDispatcher() {
        // 双击返回退出功能
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            private var exitTime: Long = 0
            override fun handleOnBackPressed() {
                // 双击退出
                val currentTime = System.currentTimeMillis()
                if (currentTime - exitTime > 2000) {
                    ToastManager.show(this@MainActivity, "再按一次退出程序", Toast.LENGTH_SHORT)
                    exitTime = currentTime
                } else {
                    ToastManager.cancel()
                    finish()
                }
            }
        })
    }

    @Composable
    fun MainScreen() {
        Scaffold(
            topBar = {
                TopTitleBar()
            }
        ) { innerPadding ->
            BackgroundWallpaper {
                ContentArea(innerPadding)
            }
        }
    }

    /**
     * 背景壁纸
     */
    @Composable
    fun BackgroundWallpaper(
        content: @Composable () -> Unit
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.background_test),
                contentDescription = "天气背景",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            content()
        }
    }

    /**
     * 顶部标题栏
     */
    @Composable
    fun TopTitleBar() {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Transparent)
                .padding(top = with(LocalDensity.current) { WindowInsets.statusBars.getTop(this).toDp() })
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = { /* 左侧按钮 */ },
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(Icons.Default.Add, contentDescription = "所在地管理")
            }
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
            IconButton(
                onClick = { /* 右侧按钮 */ },
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(Icons.Default.Menu, contentDescription = "菜单")
            }
        }
    }

    /**
     * 内容区
     */
    @Composable
    fun ContentArea(
        innerPadding: PaddingValues = PaddingValues()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn {

            }
        }
    }

    @Composable
    @Preview
    fun MianScreenPreview() {
        MainScreen()
    }
}