package me.ljj.weaknow.ui.activity

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.PowerManager
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.work.WorkInfo
import androidx.work.WorkManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import me.ljj.weaknow.core.constant.TimeConstants.AFTER_EXIT_RETENTION_TIME
import me.ljj.weaknow.core.constant.TimeConstants.DOUBLE_CLICK_EXIT_THRESHOLD
import me.ljj.weaknow.core.util.ToastManager
import me.ljj.weaknow.data.local.database.AppDatabase
import me.ljj.weaknow.data.repository.AMapRepository
import me.ljj.weaknow.data.repository.DatabaseRepository
import me.ljj.weaknow.data.repository.PrefRepository
import me.ljj.weaknow.data.repository.QWeatherRepository
import me.ljj.weaknow.ui.screen.Navigation
import me.ljj.weaknow.ui.screen.WeatherBackgroundType
import me.ljj.weaknow.ui.screen.getWeatherBackgroundType
import me.ljj.weaknow.ui.theme.WeaKnowTheme
import me.ljj.weaknow.viewmodel.HomeViewModel
import me.ljj.weaknow.viewmodel.HomeViewModelFactory

class HomeActivity : ComponentActivity() {
    private var exitJob: Job? = null
    private lateinit var viewModel: HomeViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        checkAndRequestPermissions()
        initDispatcher()
        initObserver()
        initViewModel()
        observeWorkManager()
        enableEdgeToEdge()
        setContent {
            val index by viewModel.index.collectAsState()
            val now by viewModel.nowWeathers.collectAsState()
            WeaKnowTheme(
                darkTheme = now[index]?.icon?.let {
                    getWeatherBackgroundType(it) == WeatherBackgroundType.NIGHT || isSystemInDarkTheme()
                } ?: isSystemInDarkTheme()
            ) {
                Navigation(this, viewModel)
            }
        }
    }

    private fun checkAndRequestPermissions() {
        checkAndRequestCommonPermission()
        checkAndRequestManageStoragePermission()
        checkAndRequestBatteryOptimizationExemption()
    }

    private fun checkAndRequestCommonPermission() {
        val permissionList = mutableListOf(
            Manifest.permission.ACCESS_FINE_LOCATION
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionList.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        val permissionsToRequest = permissionList.filter { permission ->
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

    private fun checkAndRequestManageStoragePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (!Environment.isExternalStorageManager()) {
                val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                intent.data = "package:$packageName".toUri()
                try {
                    startActivity(intent)
                } catch (_: Exception) {
                    // 如果上面的 Intent 失败，尝试打开更通用的设置页面
                    val generalIntent = Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
                    startActivity(generalIntent)
                }
            }
        }
    }

    @SuppressLint("BatteryLife")
    private fun checkAndRequestBatteryOptimizationExemption() {
        val powerManager = getSystemService(POWER_SERVICE) as PowerManager
        val packageName = packageName
        if (!powerManager.isIgnoringBatteryOptimizations(packageName)) {
            val intent = Intent().apply {
                action = Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS
                data = "package:$packageName".toUri()
            }
            startActivity(intent)
        }
    }

    private fun initDispatcher() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            private var exitTime: Long = 0

            override fun handleOnBackPressed() {
                val currentTime = System.currentTimeMillis()
                if (currentTime - exitTime > DOUBLE_CLICK_EXIT_THRESHOLD) {
                    ToastManager.show(this@HomeActivity, "再按一次退出程序", Toast.LENGTH_SHORT)
                    exitTime = currentTime
                } else {
                    ToastManager.cancel()
                    moveTaskToBack(true)
                    exitJob?.cancel()
                    exitJob = lifecycleScope.launch {
                        delay(AFTER_EXIT_RETENTION_TIME)
                        finish()
                    }
                }
            }
        })
    }

    private fun initObserver() {
        lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onResume(owner: LifecycleOwner) {
                exitJob?.apply {
                    if (isActive) cancel()
                }
                exitJob = null
            }
            override fun onPause(owner: LifecycleOwner) {}
        })
    }

    private fun initViewModel() {
        val qWeatherRepository = QWeatherRepository(this)
        val aMapRepository = AMapRepository(this)
        val databaseRepository = DatabaseRepository(AppDatabase.getDatabase(this))
        val prefRepository = PrefRepository(this)
        val factory = HomeViewModelFactory(qWeatherRepository, aMapRepository, databaseRepository, prefRepository)
        viewModel = ViewModelProvider(this, factory)[HomeViewModel::class.java]
    }

    private fun observeWorkManager() {
        WorkManager.getInstance(this)
            .getWorkInfosByTagLiveData("weather")
            .observe(this) { workInfos ->
                val hasNewSuccess = workInfos.any { it.state == WorkInfo.State.SUCCEEDED }
                if (hasNewSuccess) {
                    viewModel.reloadFromLocal()
                }
            }
    }
}