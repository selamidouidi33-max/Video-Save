package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * واجهة الوصول لبيانات التحميلات المحلية باستخدام Flow التفاعلي.
 */
@Dao
interface DownloadDao {
    @Query("SELECT * FROM download_history ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<DownloadEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: DownloadEntity)

    @Query(
        """
        UPDATE download_history 
        SET statusName = :statusName, 
            progress = :progress, 
            downloadedMb = :downloadedMb, 
            speedLabel = :speedLabel, 
            errorReason = :errorReason,
            localFilePath = :localFilePath
        WHERE id = :id
        """
    )
    suspend fun updateProgress(
        id: String,
        statusName: String,
        progress: Float,
        downloadedMb: Double,
        speedLabel: String,
        errorReason: String?,
        localFilePath: String?
    )

    @Query("DELETE FROM download_history WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM download_history")
    suspend fun clearAll()
}
