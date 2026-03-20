package me.ljj.weaknow.core.interfaze

import me.ljj.weaknow.domain.response.Alert

interface AlertChannel {
    /**
     * 推送或更新单个预警
     * @param alert 预警
     */
    suspend fun pushAlert(alert: Alert)

    /**
     * 取消展示指定预警
     * @param alertId 预警 ID
     */
    suspend fun cancelAlert(alertId: String)
}