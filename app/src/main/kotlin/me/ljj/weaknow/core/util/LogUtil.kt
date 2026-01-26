package me.ljj.weaknow.core.util

import android.util.Log

@Suppress("unused")
class LogUtil {
    companion object {
        const val TAG = "WeaKnow"

        fun d(msg: String) {
            Log.d(TAG, msg)
        }
    }
}