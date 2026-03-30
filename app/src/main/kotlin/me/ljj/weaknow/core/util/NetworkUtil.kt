package me.ljj.weaknow.core.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

object NetworkUtil {
    /**
     * 检查网络是否可用，并弹出提示
     * @param context Context
     * @return 如果网络可用则返回true，否则返回 false
     */
    fun checkAndToast(context: Context): Boolean {
        if (!isNetworkAvailable(context)) {
            ToastManager.show(context, "当前无网络连接，请检查网络设置")
            return false
        } else {
            return true
        }
    }

    /**
     * 检查网络是否可用
     * @param context Context
     * @return true 如果网络可用，否则返回 false
     */
    private fun isNetworkAvailable(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = connectivityManager.activeNetwork
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }
}