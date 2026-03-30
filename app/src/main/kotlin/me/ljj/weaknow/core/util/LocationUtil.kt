package me.ljj.weaknow.core.util

import android.content.Context

object LocationUtil {
    fun checkAndToast(context: Context): Boolean {
        if (!isLocationPermission(context)) {
            ToastManager.show(context, "请先开启定位权限")
            return false
        } else {
            return true
        }
    }

    private fun isLocationPermission(context: Context): Boolean {
        return context.checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED
    }
}