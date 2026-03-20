package me.ljj.weaknow.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import me.ljj.weaknow.data.local.entity.AlertEntity

@Dao
interface AlertDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(alert: AlertEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlerts(alerts: List<AlertEntity>): List<Long>

    @Query("DELETE FROM alert WHERE locationId = :locationId")
    suspend fun deleteAlertByLocationId(locationId: Int): Int

    @Query("DELETE FROM alert WHERE alertId = :alertId")
    suspend fun deleteAlertByAlertId(alertId: String): Int

    @Query("DELETE FROM alert WHERE alertId IN (:alertIds)")
    suspend fun deleteAlertsByAlertIds(alertIds: List<String>): Int

    @Query("SELECT * FROM alert WHERE locationId = :locationId")
    suspend fun getAlertsByLocationId(locationId: Int): List<AlertEntity>

    /**
     * 事务操作：先删除被替代的预警，再插入新预警
     *
     * @param alertEntity 要插入的新预警实体
     * @param supersedesIds 要被删除的旧预警 ID 列表
     * @return 插入操作的结果（影响的行数）
     */
    @Transaction
    suspend fun updateAlertWithSupersedes(alertEntity: AlertEntity, supersedesIds: List<String>): Long {
        // 先删除被替代的旧预警
        if (supersedesIds.isNotEmpty()) {
            deleteAlertsByAlertIds(supersedesIds)
        }
        // 再插入新预警
        return insertAlert(alertEntity)
    }
}