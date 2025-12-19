package me.ljj.weaknow.core.util

import android.util.Base64

object SecurityUtil {
    fun decode(encoded: String): String {
        return try {
            Base64.decode(encoded, Base64.DEFAULT).toString(Charsets.UTF_8)
        } catch (e: Exception) {
            e.printStackTrace()
            ""
        }
    }
}