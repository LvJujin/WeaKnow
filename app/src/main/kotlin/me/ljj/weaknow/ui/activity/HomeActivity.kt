@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalAnimationApi::class)

package me.ljj.weaknow.ui.activity

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.lifecycle.ViewModelProvider
import me.ljj.weaknow.core.util.ToastManager
import me.ljj.weaknow.ui.screen.Navigation
import me.ljj.weaknow.ui.theme.WeaKnowTheme
import me.ljj.weaknow.viewmodel.HomeViewModel

class HomeActivity : ComponentActivity() {
    private lateinit var viewModel: HomeViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initDispatcher()
        viewModel = ViewModelProvider(this)[HomeViewModel::class.java]
        enableEdgeToEdge()
        setContent {
            WeaKnowTheme {
                Navigation(this, viewModel)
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
                    ToastManager.show(this@HomeActivity, "再按一次退出程序", Toast.LENGTH_SHORT)
                    exitTime = currentTime
                } else {
                    ToastManager.cancel()
                    finish()
                }
            }
        })
    }
}