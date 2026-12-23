package com.example.data.repository

import com.example.data.local.DownloadDao
import com.example.data.local.PreferencesManager
import com.example.data.local.toDomain
import com.example.data.local.toEntity
import com.example.data.model.DownloadProgressUpdate
import com.example.data.model.DownloadStatus
import com.example.data.model.DownloadTask
import com.example.data.model.PlatformType
import com.example.data.model.VideoFormatOption
import com.example.data.model.VideoMetadata
import com.example.data.service.VideoApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * مستودع موحّد يجمع بين طبقة API (أو Mock) وقاعدة بيانات Room المحلية والإعدادات.
 */
class VideoRepository(
    private val apiService: VideoApiService,
    private val downloadDao: DownloadDao,
    private val prefs: PreferencesManager
) {
    val downloads: Flow<List<DownloadTask>> = downloadDao.observeAll().map { list ->
        list.map { it.toDomain() }
    }

    fun getApiBaseUrl(): String = prefs.apiBaseUrl
    fun setApiBaseUrl(url: String) {
        prefs.apiBaseUrl = url
    }

    fun isMockMode(): Boolean = prefs.mockModeEnabled
    fun setMockMode(enabled: Boolean) {
        prefs.mockModeEnabled = enabled
    }

    suspend fun fetchVideoMetadata(url: String): Result<VideoMetadata> {
        return apiService.fetchVideoMetadata(
            rawUrl = url,
            apiBaseUrl = prefs.apiBaseUrl,
            forceMock = prefs.mockModeEnabled
        )
    }

    fun startDownloadStream(
        taskId: String,
        sourceUrl: String,
        title: String,
        format: VideoFormatOption
    ): Flow<DownloadProgressUpdate> {
        return apiService.startDownload(
            taskId = taskId,
            sourceUrl = sourceUrl,
            title = title,
            format = format,
            apiBaseUrl = prefs.apiBaseUrl,
            forceMock = prefs.mockModeEnabled
        )
    }

    suspend fun pingBackend(apiBaseUrl: String): Result<String> =
        apiService.pingBackend(apiBaseUrl)

    suspend fun saveTask(task: DownloadTask) {
        downloadDao.upsert(task.toEntity())
    }

    suspend fun updateTaskProgress(taskId: String, update: DownloadProgressUpdate) {
        downloadDao.updateProgress(
            id = taskId,
            statusName = update.status.name,
            progress = update.progress,
            downloadedMb = update.downloadedMb,
            speedLabel = update.speedLabel,
            errorReason = update.errorReason,
            localFilePath = update.localFilePath
        )
    }

    suspend fun markCancelled(taskId: String) {
        downloadDao.updateProgress(
            id = taskId,
            statusName = DownloadStatus.CANCELLED.name,
            progress = 0f,
            downloadedMb = 0.0,
            speedLabel = "ملغى",
            errorReason = "تم إلغاء التحميل بواسطة المستخدم.",
            localFilePath = null
        )
    }

    suspend fun deleteTask(taskId: String) {
        downloadDao.deleteById(taskId)
    }

    suspend fun clearAllHistory() {
        downloadDao.clearAll()
    }

    fun thumbKeyFor(platform: PlatformType): String = apiService.pickThumbKey(platform)
}
