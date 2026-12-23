package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.DownloadStatus
import com.example.data.model.DownloadTask
import com.example.data.model.PlatformType

/**
 * جدول سجل التحميلات المحلي في قاعدة بيانات Room.
 */
@Entity(tableName = "download_history")
data class DownloadEntity(
    @PrimaryKey val id: String,
    val sourceUrl: String,
    val title: String,
    val author: String,
    val platformId: String,
    val durationFormatted: String,
    val formatLabel: String,
    val formatId: String,
    val container: String,
    val isAudioOnly: Boolean,
    val statusName: String,
    val progress: Float,
    val downloadedMb: Double,
    val totalMb: Double,
    val speedLabel: String,
    val errorReason: String?,
    val localFilePath: String?,
    val thumbnailUrl: String?,
    val thumbKey: String,
    val isMockData: Boolean,
    val createdAt: Long
)

fun DownloadEntity.toDomain(): DownloadTask = DownloadTask(
    id = id,
    sourceUrl = sourceUrl,
    title = title,
    author = author,
    platform = PlatformType.fromId(platformId),
    durationFormatted = durationFormatted,
    formatLabel = formatLabel,
    formatId = formatId,
    container = container,
    isAudioOnly = isAudioOnly,
    status = DownloadStatus.fromName(statusName),
    progress = progress,
    downloadedMb = downloadedMb,
    totalMb = totalMb,
    speedLabel = speedLabel,
    errorReason = errorReason,
    localFilePath = localFilePath,
    thumbnailUrl = thumbnailUrl,
    thumbKey = thumbKey,
    isMockData = isMockData,
    createdAt = createdAt
)

fun DownloadTask.toEntity(): DownloadEntity = DownloadEntity(
    id = id,
    sourceUrl = sourceUrl,
    title = title,
    author = author,
    platformId = platform.id,
    durationFormatted = durationFormatted,
    formatLabel = formatLabel,
    formatId = formatId,
    container = container,
    isAudioOnly = isAudioOnly,
    statusName = status.name,
    progress = progress,
    downloadedMb = downloadedMb,
    totalMb = totalMb,
    speedLabel = speedLabel,
    errorReason = errorReason,
    localFilePath = localFilePath,
    thumbnailUrl = thumbnailUrl,
    thumbKey = thumbKey,
    isMockData = isMockData,
    createdAt = createdAt
)
