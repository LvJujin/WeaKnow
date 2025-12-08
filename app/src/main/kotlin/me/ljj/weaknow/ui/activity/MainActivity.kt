package me.ljj.weaknow.ui.activity

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import me.ljj.weaknow.core.util.ToastManager
import me.ljj.weaknow.ui.theme.WeaKnowTheme

class MainActivity : ComponentActivity() {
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
                    finish()
                }
            }
        })
    }
}

@Composable
fun MainScreen() {
    SidebarMenu() {
        Scaffold(
            bottomBar = {
                BottomNavigationBar()
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {  }
        }
    }

}

@Composable
fun SidebarMenu(
    content: @Composable () -> Unit
) {
    ModalNavigationDrawer(
        drawerState = rememberDrawerState(DrawerValue.Closed),
        drawerContent = {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {  }
        }
    ) {
        content()
    }
}

@Composable
fun BottomNavigationBar() {

}