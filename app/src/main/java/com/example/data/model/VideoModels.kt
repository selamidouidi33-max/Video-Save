package com.example.data.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.FacebookAccent
import com.example.ui.theme.InstagramAccent
import com.example.ui.theme.OtherAccent
import com.example.ui.theme.TikTokAccent
import com.example.ui.theme.XAccent
import com.example.ui.theme.YouTubeAccent

/**
 * المنصات المدعومة للاكتشاف التلقائي والأزرار السريعة.
 */
enum class PlatformType(
    val id: String,
    val displayName: String,
    val shortLabel: String,
    val sampleUrl: String,
    val accentColor: Color,
    val hostHints: List<String>
) {
    TIKTOK(
        id = "tiktok",
        displayName = "TikTok",
        shortLabel = "TikTok",
        sampleUrl = "https://www.tiktok.com/@kholoud.studio/video/7419283746501",
        accentColor = TikTokAccent,
        hostHints = listOf("tiktok.com", "vm.tiktok.com", "vt.tiktok.com")
    ),
    INSTAGRAM(
        id = "instagram",
        displayName = "Instagram",
        shortLabel = "Instagram",
        sampleUrl = "https://www.instagram.com/reel/DF89kLpX2aQ/",
        accentColor = InstagramAccent,
        hostHints = listOf("instagram.com", "instagr.am")
    ),
    X(
        id = "x",
        displayName = "X",
        shortLabel = "X",
        sampleUrl = "https://x.com/tech_arabia/status/1892345678901234",
        accentColor = XAccent,
        hostHints = listOf("x.com", "twitter.com", "t.co")
    ),
    YOUTUBE(
        id = "youtube",
        displayName = "YouTube",
        shortLabel = "YouTube",
        sampleUrl = "https://www.youtube.com/watch?v=Ks9xL2mQp4R",
        accentColor = YouTubeAccent,
        hostHints = listOf("youtube.com", "youtu.be", "youtube-nocookie.com")
    ),
    FACEBOOK(
        id = "facebook",
        displayName = "Facebook",
        shortLabel = "Facebook",
        sampleUrl = "https://www.facebook.com/watch/?v=9928374615243",
        accentColor = FacebookAccent,
        hostHints = listOf("facebook.com", "fb.watch", "fb.com")
    ),
    OTHER(
        id = "other",
        displayName = "منصة أخرى",
        shortLabel = "وغيرها",
        sampleUrl = "https://vimeo.com/842910455",
        accentColor = OtherAccent,
        hostHints = emptyList()
    );

    companion object {
        fun detectFromUrl(rawUrl: String): PlatformType {
            val lower = rawUrl.trim().lowercase()
            if (lower.isEmpty()) return TIKTOK
            return entries.firstOrNull { platform ->
                platform.hostHints.any { hint -> lower.contains(hint) }
            } ?: OTHER
        }

        fun fromId(id: String): PlatformType =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: OTHER
    }
}

/**
 * خيار الجودة والصيغة المتاحة للتحميل.
 */
data class VideoFormatOption(
    val id: String,
    val label: String,
    val qualityBadge: String,
    val container: String,
    val resolutionOrBitrate: String,
    val estimatedSizeMb: Double,
    val isAudioOnly: Boolean = false
)

/**
 * بيانات الفيديو المستخرجة من الرابط لعرض المعاينة.
 */
data class VideoMetadata(
    val sourceUrl: String,
    val title: String,
    val author: String,
    val durationFormatted: String,
    val platform: PlatformType,
    val thumbnailUrl: String? = null,
    @param:DrawableRes val fallbackThumbRes: Int = R.drawable.img_thumb_creator,
    val viewsLabel: String = "128K مشاهدة",
    val publishedLabel: String = "منذ يومين",
    val availableFormats: List<VideoFormatOption>,
    val isMockData: Boolean = true
)

/**
 * حالات عملية التحميل.
 */
enum class DownloadStatus(val labelAr: String) {
    PENDING("قيد الانتظار"),
    DOWNLOADING("جاري التحميل"),
    COMPLETED("اكتمل"),
    FAILED("فشل"),
    CANCELLED("ملغى");

    companion object {
        fun fromName(name: String): DownloadStatus =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: PENDING
    }
}

/**
 * تحديث حيّ يبث أثناء تنزيل الفيديو عبر Flow.
 */
data class DownloadProgressUpdate(
    val status: DownloadStatus,
    val progress: Float,
    val downloadedMb: Double,
    val totalMb: Double,
    val speedLabel: String,
    val errorReason: String? = null,
    val localFilePath: String? = null
)

/**
 * عنصر تحميل معروض في الواجهة ومرتبط بسجل Room المحلي.
 */
data class DownloadTask(
    val id: String,
    val sourceUrl: String,
    val title: String,
    val author: String,
    val platform: PlatformType,
    val durationFormatted: String,
    val formatLabel: String,
    val formatId: String,
    val container: String,
    val isAudioOnly: Boolean,
    val status: DownloadStatus,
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

/**
 * بيانات الرابط القادم من Share Target أو Deep Link (?url=).
 */
data class ShareTargetInfo(
    val receivedUrl: String,
    val originLabel: String,
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * أداة اختيار صورة مصغرة محلية جذابة للوضع التجريبي Mock.
 */
@DrawableRes
fun resolveMockThumbnailRes(key: String): Int = when (key) {
    "travel" -> R.drawable.img_thumb_travel
    "tech" -> R.drawable.img_thumb_tech
    "music" -> R.drawable.img_thumb_music
    else -> R.drawable.img_thumb_creator
}
