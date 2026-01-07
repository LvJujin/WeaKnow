@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalAnimationApi::class)

package me.ljj.weaknow.ui.activity

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import me.ljj.weaknow.core.util.ToastManager
import me.ljj.weaknow.data.local.database.AppDatabase
import me.ljj.weaknow.data.repository.AMapRepository
import me.ljj.weaknow.data.repository.DatabaseRepository
import me.ljj.weaknow.data.repository.PrefRepository
import me.ljj.weaknow.data.repository.QWeatherRepository
import me.ljj.weaknow.ui.screen.Navigation
import me.ljj.weaknow.ui.theme.WeaKnowTheme
import me.ljj.weaknow.viewmodel.HomeViewModel
import me.ljj.weaknow.viewmodel.HomeViewModelFactory

class HomeActivity : ComponentActivity() {
    private lateinit var viewModel: HomeViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        checkAndRequestPermission()
        initDispatcher()
        initViewModel()
        enableEdgeToEdge()
        setContent {
            WeaKnowTheme {
                Navigation(this, viewModel)
            }
        }
    }

    private fun checkAndRequestPermission() {
        val permissions = mutableListOf(
            Manifest.permission.ACCESS_FINE_LOCATION
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        val permissionsToRequest = permissions.filter { permission ->
            ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED
        }.toTypedArray()
        val locationPermissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            val allGranted = permissions.values.all { it }
            if (!allGranted) {
                ToastManager.show(this, "需要相关权限才能提供更好的服务", Toast.LENGTH_LONG)
            }
        }
        if (permissionsToRequest.isNotEmpty()) {
            locationPermissionLauncher.launch(permissionsToRequest)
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

    private fun initViewModel() {
        val qWeatherRepository = QWeatherRepository()
        val aMapRepository = AMapRepository(this)
        val databaseRepository = DatabaseRepository(AppDatabase.getDatabase(this))
        val prefRepository = PrefRepository(this)
        val factory = HomeViewModelFactory(qWeatherRepository, aMapRepository, databaseRepository, prefRepository)
        viewModel = ViewModelProvider(this, factory)[HomeViewModel::class.java]
    }
}