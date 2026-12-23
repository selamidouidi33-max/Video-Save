package com.example.data.service

import android.content.Context
import android.net.Uri
import com.example.data.model.DownloadProgressUpdate
import com.example.data.model.DownloadStatus
import com.example.data.model.PlatformType
import com.example.data.model.VideoFormatOption
import com.example.data.model.VideoMetadata
import com.example.data.model.resolveMockThumbnailRes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.URLEncoder
import java.util.concurrent.TimeUnit
import kotlin.math.abs

/**
 * استثناء مخصص برسالة عربية واضحة عند فشل جلب بيانات الفيديو أو الاتصال بالخادم.
 */
class VideoApiException(message: String, cause: Throwable? = null) : Exception(message, cause)

/**
 * طبقة جلب البيانات والتحميل المفصولة كلياً عن واجهة المستخدم.
 * تدعم تمرير API_BASE_URL لخادم خلفي حقيقي (مثل yt-dlp أو API مرخّص)
 * وتعمل افتراضياً في الوضع التجريبي (Mock) فوراً بدون أخطاء.
 */
class VideoApiService(
    private val context: Context,
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()
) {

    /**
     * التحقق من صحة رابط الفيديو قبل إرسال الطلب.
     */
    fun validateUrl(rawUrl: String): String {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) {
            throw VideoApiException("يرجى إدخال رابط فيديو صالح أولاً.")
        }
        val normalized = if (!trimmed.startsWith("http://", ignoreCase = true) &&
            !trimmed.startsWith("https://", ignoreCase = true)
        ) {
            "https://$trimmed"
        } else {
            trimmed
        }
        val uri = try {
            Uri.parse(normalized)
        } catch (e: Exception) {
            throw VideoApiException("صيغة الرابط غير صالحة، تأكد من نسخ الرابط بالكامل.", e)
        }
        val host = uri.host.orEmpty()
        if (host.isBlank() || !host.contains(".")) {
            throw VideoApiException("الرابط لا يحتوي على نطاق صحيح (مثال: tiktok.com أو youtube.com).")
        }
        return normalized
    }

    /**
     * جلب بيانات الفيديو (العنوان، الصورة المصغرة، المدة، المنصة، خيارات الجودة).
     * عند تحديد apiBaseUrl وتعطيل وضع Mock يتصل بـ GET {apiBaseUrl}/metadata?url=...
     */
    suspend fun fetchVideoMetadata(
        rawUrl: String,
        apiBaseUrl: String,
        forceMock: Boolean
    ): Result<VideoMetadata> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanUrl = validateUrl(rawUrl)
            val useMock = forceMock || apiBaseUrl.isBlank()
            if (useMock) {
                delay(750)
                buildMockMetadata(cleanUrl)
            } else {
                fetchRemoteMetadata(cleanUrl, normalizeBaseUrl(apiBaseUrl))
            }
        }
    }

    /**
     * بدء عملية التحميل وإصدار تدفق Flow لتحديث شريط التقدم الحقيقي والحالة.
     * عند تحديد apiBaseUrl وتعطيل وضع Mock يستدعي POST {apiBaseUrl}/download
     * ويتوقع إما ملف وسائط متدفق أو استجابة JSON تحتوي على downloadUrl.
     */
    fun startDownload(
        taskId: String,
        sourceUrl: String,
        title: String,
        format: VideoFormatOption,
        apiBaseUrl: String,
        forceMock: Boolean
    ): Flow<DownloadProgressUpdate> = flow {
        val useMock = forceMock || apiBaseUrl.isBlank()
        val totalMb = format.estimatedSizeMb

        emit(
            DownloadProgressUpdate(
                status = DownloadStatus.PENDING,
                progress = 0f,
                downloadedMb = 0.0,
                totalMb = totalMb,
                speedLabel = "جاري التجهيز..."
            )
        )
        delay(450)

        if (useMock) {
            // محاكاة تجربة فشل قابلة لإعادة المحاولة فقط إن كتب المستخدم كلمة "fail" في الرابط
            val simulateError = sourceUrl.contains("fail", ignoreCase = true)
            val steps = 28
            for (step in 1..steps) {
                val fraction = step / steps.toFloat()
                if (simulateError && step == 14) {
                    emit(
                        DownloadProgressUpdate(
                            status = DownloadStatus.FAILED,
                            progress = fraction,
                            downloadedMb = totalMb * fraction,
                            totalMb = totalMb,
                            speedLabel = "توقف",
                            errorReason = "انقطع الاتصال بالخادم أثناء التحميل (محاكاة خطأ تجريبية — اضغط إعادة المحاولة)."
                        )
                    )
                    return@flow
                }
                val speedMb = when {
                    format.isAudioOnly -> 2.4 + (step % 4) * 0.35
                    format.id == "mp4_1080" -> 6.8 + (step % 5) * 0.9
                    else -> 4.9 + (step % 4) * 0.7
                }
                emit(
                    DownloadProgressUpdate(
                        status = DownloadStatus.DOWNLOADING,
                        progress = fraction,
                        downloadedMb = totalMb * fraction,
                        totalMb = totalMb,
                        speedLabel = String.format("%.1f MB/s", speedMb)
                    )
                )
                delay(if (format.isAudioOnly) 95L else 130L)
            }

            val savedName = sanitizeFileName(title) + ".${format.container.lowercase()}"
            val mockPath = "Downloads/KholoudSave/$savedName"
            emit(
                DownloadProgressUpdate(
                    status = DownloadStatus.COMPLETED,
                    progress = 1f,
                    downloadedMb = totalMb,
                    totalMb = totalMb,
                    speedLabel = "مكتمل (تجريبي)",
                    localFilePath = mockPath
                )
            )
        } else {
            val base = normalizeBaseUrl(apiBaseUrl)
            try {
                val payload = JSONObject().apply {
                    put("url", sourceUrl)
                    put("formatId", format.id)
                    put("container", format.container)
                    put("title", title)
                }.toString()

                val request = Request.Builder()
                    .url("$base/download")
                    .post(payload.toRequestBody("application/json; charset=utf-8".toMediaType()))
                    .build()

                httpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        throw VideoApiException("رفض الخادم الطلب (رمز HTTP ${response.code}). تأكد من أن الخدمة تدعم /download.")
                    }
                    val body = response.body ?: throw VideoApiException("استجابة الخادم فارغة.")
                    val contentType = response.header("Content-Type").orEmpty()

                    if (contentType.contains("application/json", ignoreCase = true)) {
                        val json = JSONObject(body.string())
                        val directUrl = json.optString("downloadUrl").ifBlank { json.optString("url") }
                        if (directUrl.isBlank()) {
                            throw VideoApiException(
                                json.optString("error", "لم يُرجع الخادم رابط تحميل مباشر.")
                            )
                        }
                        streamDirectFile(directUrl, title, format, totalMb).collect { emit(it) }
                    } else {
                        val contentLength = body.contentLength()
                        val effectiveTotalMb = if (contentLength > 0) {
                            contentLength / (1024.0 * 1024.0)
                        } else {
                            totalMb
                        }
                        val outDir = File(context.getExternalFilesDir("KholoudSave"), "").apply { mkdirs() }
                        val outFile = File(outDir, "${sanitizeFileName(title)}_${taskId.take(6)}.${format.container.lowercase()}")

                        body.byteStream().use { input ->
                            FileOutputStream(outFile).use { output ->
                                val buffer = ByteArray(16 * 1024)
                                var bytesRead: Int
                                var totalRead = 0L
                                val startTime = System.currentTimeMillis()
                                var lastEmit = 0L

                                while (input.read(buffer).also { bytesRead = it } != -1) {
                                    output.write(buffer, 0, bytesRead)
                                    totalRead += bytesRead
                                    val now = System.currentTimeMillis()
                                    if (now - lastEmit >= 120L) {
                                        lastEmit = now
                                        val elapsedSec = ((now - startTime) / 1000.0).coerceAtLeast(0.2)
                                        val speed = (totalRead / (1024.0 * 1024.0)) / elapsedSec
                                        val progress = if (contentLength > 0) {
                                            (totalRead.toFloat() / contentLength).coerceIn(0f, 0.99f)
                                        } else {
                                            0.5f
                                        }
                                        emit(
                                            DownloadProgressUpdate(
                                                status = DownloadStatus.DOWNLOADING,
                                                progress = progress,
                                                downloadedMb = totalRead / (1024.0 * 1024.0),
                                                totalMb = effectiveTotalMb,
                                                speedLabel = String.format("%.1f MB/s", speed)
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        emit(
                            DownloadProgressUpdate(
                                status = DownloadStatus.COMPLETED,
                                progress = 1f,
                                downloadedMb = effectiveTotalMb,
                                totalMb = effectiveTotalMb,
                                speedLabel = "مكتمل",
                                localFilePath = outFile.absolutePath
                            )
                        )
                    }
                }
            } catch (e: Exception) {
                emit(
                    DownloadProgressUpdate(
                        status = DownloadStatus.FAILED,
                        progress = 0f,
                        downloadedMb = 0.0,
                        totalMb = totalMb,
                        speedLabel = "فشل",
                        errorReason = e.message ?: "تعذّر الاتصال بخادم التحميل الخارجي."
                    )
                )
            }
        }
    }.flowOn(Dispatchers.IO)

    /**
     * اختبار اتصال بسيط بخادم API الخارجي (GET /health أو /metadata).
     */
    suspend fun pingBackend(apiBaseUrl: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val base = normalizeBaseUrl(apiBaseUrl)
            val request = Request.Builder().url("$base/health").get().build()
            httpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    "تم الاتصال بنجاح (HTTP ${response.code})."
                } else {
                    "استجاب الخادم برمز HTTP ${response.code}."
                }
            }
        }
    }

    private fun streamDirectFile(
        directUrl: String,
        title: String,
        format: VideoFormatOption,
        fallbackTotalMb: Double
    ): Flow<DownloadProgressUpdate> = flow {
        val request = Request.Builder().url(directUrl).get().build()
        httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw VideoApiException("تعذّر تحميل الملف من الرابط المباشر (HTTP ${response.code}).")
            }
            val body = response.body ?: throw VideoApiException("الملف المستلم فارغ.")
            val contentLength = body.contentLength()
            val totalMb = if (contentLength > 0) contentLength / (1024.0 * 1024.0) else fallbackTotalMb
            val outDir = File(context.getExternalFilesDir("KholoudSave"), "").apply { mkdirs() }
            val outFile = File(outDir, "${sanitizeFileName(title)}.${format.container.lowercase()}")

            body.byteStream().use { input ->
                FileOutputStream(outFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    var read: Int
                    var downloaded = 0L
                    val started = System.currentTimeMillis()
                    var lastEmit = 0L
                    while (input.read(buffer).also { read = it } != -1) {
                        output.write(buffer, 0, read)
                        downloaded += read
                        val now = System.currentTimeMillis()
                        if (now - lastEmit >= 120L) {
                            lastEmit = now
                            val sec = ((now - started) / 1000.0).coerceAtLeast(0.2)
                            emit(
                                DownloadProgressUpdate(
                                    status = DownloadStatus.DOWNLOADING,
                                    progress = if (contentLength > 0) {
                                        (downloaded.toFloat() / contentLength).coerceIn(0f, 0.99f)
                                    } else 0.5f,
                                    downloadedMb = downloaded / (1024.0 * 1024.0),
                                    totalMb = totalMb,
                                    speedLabel = String.format("%.1f MB/s", (downloaded / (1024.0 * 1024.0)) / sec)
                                )
                            )
                        }
                    }
                }
            }
            emit(
                DownloadProgressUpdate(
                    status = DownloadStatus.COMPLETED,
                    progress = 1f,
                    downloadedMb = totalMb,
                    totalMb = totalMb,
                    speedLabel = "مكتمل",
                    localFilePath = outFile.absolutePath
                )
            )
        }
    }

    private fun fetchRemoteMetadata(cleanUrl: String, baseUrl: String): VideoMetadata {
        val encoded = URLEncoder.encode(cleanUrl, "UTF-8")
        val request = Request.Builder()
            .url("$baseUrl/metadata?url=$encoded")
            .get()
            .build()

        httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw VideoApiException(
                    "تعذّر جلب بيانات الفيديو من الخادم (HTTP ${response.code}). تحقق من API_BASE_URL أو فعّل الوضع التجريبي."
                )
            }
            val bodyString = response.body?.string().orEmpty()
            val json = JSONObject(bodyString)
            val platform = PlatformType.detectFromUrl(cleanUrl)
            val formatsJson = json.optJSONArray("formats") ?: JSONArray()
            val formats = mutableListOf<VideoFormatOption>()
            for (i in 0 until formatsJson.length()) {
                val f = formatsJson.getJSONObject(i)
                val container = f.optString("container", "MP4")
                formats += VideoFormatOption(
                    id = f.optString("id", "fmt_$i"),
                    label = f.optString("label", container),
                    qualityBadge = f.optString("quality", "HD"),
                    container = container,
                    resolutionOrBitrate = f.optString("detail", container),
                    estimatedSizeMb = f.optDouble("sizeMb", 18.5),
                    isAudioOnly = f.optBoolean("audioOnly", container.equals("MP3", true))
                )
            }

            return VideoMetadata(
                sourceUrl = cleanUrl,
                title = json.optString("title", "فيديو بدون عنوان"),
                author = json.optString("author", platform.displayName),
                durationFormatted = json.optString("duration", "02:30"),
                platform = platform,
                thumbnailUrl = json.optString("thumbnail").ifBlank { null },
                fallbackThumbRes = resolveMockThumbnailRes(pickThumbKey(platform)),
                viewsLabel = json.optString("views", "متاح عبر الخادم"),
                publishedLabel = json.optString("publishedAt", "مباشر"),
                availableFormats = formats.ifEmpty { defaultFormatOptions(platform) },
                isMockData = false
            )
        }
    }

    private fun buildMockMetadata(cleanUrl: String): VideoMetadata {
        val platform = PlatformType.detectFromUrl(cleanUrl)
        val thumbKey = pickThumbKey(platform)
        val hash = abs(cleanUrl.hashCode())

        val (title, author, duration, views) = when (platform) {
            PlatformType.TIKTOK -> listOf(
                "أسرار الإضاءة السينمائية لتصوير مقاطع ريلز احترافية بالهاتف",
                "@kholoud.studio",
                "01:14",
                "428K مشاهدة"
            )
            PlatformType.INSTAGRAM -> listOf(
                "جولة ليلية ساحرة فوق أفق دبي والأضواء الذهبية بدقة 4K",
                "@nomad.visuals",
                "00:48",
                "196K مشاهدة"
            )
            PlatformType.YOUTUBE -> listOf(
                "مراجعة شاملة لأفضل إعدادات الصوت والمونتاج لصنّاع المحتوى في 2026",
                "استوديو التقنية",
                "11:36",
                "92K مشاهدة"
            )
            PlatformType.X -> listOf(
                "كواليس هندسة الصوت الرقمي وتنقية المقاطع القصيرة بسرعة فائقة",
                "@audio_lab_ar",
                "02:05",
                "64K مشاهدة"
            )
            PlatformType.FACEBOOK -> listOf(
                "دليل عملي لبناء مساحة عمل إبداعية هادئة بأقل التكاليف",
                "مجتمع المبدعين",
                "05:42",
                "153K مشاهدة"
            )
            PlatformType.OTHER -> listOf(
                "مقطع فيديو تجريبي عالي الدقة — معاينة فورية عبر Kholoud Save",
                "مصدر خارجي #${hash % 99}",
                "03:20",
                "31K مشاهدة"
            )
        }

        return VideoMetadata(
            sourceUrl = cleanUrl,
            title = title,
            author = author,
            durationFormatted = duration,
            platform = platform,
            thumbnailUrl = null,
            fallbackThumbRes = resolveMockThumbnailRes(thumbKey),
            viewsLabel = views,
            publishedLabel = "منذ يومين • وضع تجريبي",
            availableFormats = defaultFormatOptions(platform),
            isMockData = true
        )
    }

    fun pickThumbKey(platform: PlatformType): String = when (platform) {
        PlatformType.TIKTOK -> "creator"
        PlatformType.INSTAGRAM -> "travel"
        PlatformType.YOUTUBE -> "tech"
        PlatformType.X -> "music"
        PlatformType.FACEBOOK -> "creator"
        PlatformType.OTHER -> "tech"
    }

    private fun defaultFormatOptions(platform: PlatformType): List<VideoFormatOption> {
        val factor = when (platform) {
            PlatformType.YOUTUBE -> 1.8
            PlatformType.FACEBOOK -> 1.3
            else -> 1.0
        }
        return listOf(
            VideoFormatOption(
                id = "mp4_1080",
                label = "MP4 1080p",
                qualityBadge = "Full HD",
                container = "MP4",
                resolutionOrBitrate = "1920×1080 • 60fps",
                estimatedSizeMb = (42.4 * factor).round1()
            ),
            VideoFormatOption(
                id = "mp4_720",
                label = "MP4 720p",
                qualityBadge = "HD",
                container = "MP4",
                resolutionOrBitrate = "1280×720 • 30fps",
                estimatedSizeMb = (21.6 * factor).round1()
            ),
            VideoFormatOption(
                id = "mp3_audio",
                label = "MP3 صوت فقط",
                qualityBadge = "320 kbps",
                container = "MP3",
                resolutionOrBitrate = "ستيريو عالي النقاء",
                estimatedSizeMb = (5.2 * factor).round1(),
                isAudioOnly = true
            )
        )
    }

    private fun normalizeBaseUrl(raw: String): String {
        val trimmed = raw.trim().trimEnd('/')
        return if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) {
            "https://$trimmed"
        } else {
            trimmed
        }
    }

    private fun sanitizeFileName(raw: String): String {
        return raw.replace(Regex("[^a-zA-Z0-9\\u0600-\\u06FF_-]"), "_")
            .take(48)
            .ifBlank { "kholoud_video" }
    }

    private fun Double.round1(): Double = kotlin.math.round(this * 10.0) / 10.0
}
