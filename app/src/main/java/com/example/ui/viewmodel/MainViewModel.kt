package com.example.ui.viewmodel

import android.app.Application
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.DownloadDatabase
import com.example.data.local.PreferencesManager
import com.example.data.model.DownloadStatus
import com.example.data.model.DownloadTask
import com.example.data.model.PlatformType
import com.example.data.model.ShareTargetInfo
import com.example.data.model.VideoFormatOption
import com.example.data.model.VideoMetadata
import com.example.data.repository.VideoRepository
import com.example.data.service.VideoApiService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * تبويبات التنقل الرئيسية في التطبيق.
 */
enum class AppTab(val labelAr: String) {
    HOME("الرئيسية"),
    DOWNLOADS("التحميلات"),
    SETTINGS("الإعدادات")
}

/**
 * فلاتر سجل التحميلات المحلي.
 */
enum class DownloadFilter(val labelAr: String) {
    ALL("الكل"),
    ACTIVE("نشط"),
    COMPLETED("مكتمل"),
    FAILED("فشل")
}

/**
 * حالة واجهة المستخدم الشاملة لتطبيق Kholoud Save.
 */
data class MainUiState(
    val currentTab: AppTab = AppTab.HOME,
    val urlInput: String = "",
    val selectedPlatform: PlatformType = PlatformType.TIKTOK,
    val isFetchingMetadata: Boolean = false,
    val fetchError: String? = null,
    val previewMetadata: VideoMetadata? = null,
    val selectedFormatId: String = "mp4_1080",
    val shareTargetInfo: ShareTargetInfo? = null,
    val downloadFilter: DownloadFilter = DownloadFilter.ALL,
    val apiBaseUrlInput: String = "",
    val isMockMode: Boolean = true,
    val isTestingConnection: Boolean = false,
    val connectionTestResult: String? = null,
    val snackbarMessage: String? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = DownloadDatabase.getInstance(application)
    private val prefs = PreferencesManager(application)
    private val apiService = VideoApiService(application)
    private val repository = VideoRepository(
        apiService = apiService,
        downloadDao = database.downloadDao(),
        prefs = prefs
    )

    private val _uiState = MutableStateFlow(
        MainUiState(
            apiBaseUrlInput = repository.getApiBaseUrl(),
            isMockMode = repository.isMockMode()
        )
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    val downloads: StateFlow<List<DownloadTask>> = repository.downloads
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // خريطة لمتابعة مهام التحميل النشطة وتمكين الإلغاء الفوري
    private val activeJobs = mutableMapOf<String, Job>()

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(currentTab = tab) }
    }

    fun onUrlChanged(newUrl: String) {
        val detected = if (newUrl.isNotBlank()) PlatformType.detectFromUrl(newUrl) else _uiState.value.selectedPlatform
        _uiState.update {
            it.copy(
                urlInput = newUrl,
                selectedPlatform = detected,
                fetchError = null
            )
        }
    }

    fun clearUrl() {
        _uiState.update {
            it.copy(
                urlInput = "",
                fetchError = null,
                previewMetadata = null,
                shareTargetInfo = null
            )
        }
    }

    /**
     * اختيار منصة سريعة: يحدّث الشارة ويدرج رابطاً تجريبياً في الوضع التجريبي لتجربة فورية.
     */
    fun onPlatformSelected(platform: PlatformType) {
        val state = _uiState.value
        val shouldFillSample = state.isMockMode || state.apiBaseUrlInput.isBlank()
        _uiState.update {
            it.copy(
                selectedPlatform = platform,
                urlInput = if (shouldFillSample) platform.sampleUrl else it.urlInput,
                fetchError = null
            )
        }
        if (shouldFillSample) {
            fetchMetadata(platform.sampleUrl)
        }
    }

    /**
     * لصق تلقائي من حافظة النظام مع جلب المعلومات تلقائياً إذا كان الرابط صالحاً.
     */
    fun pasteFromClipboard() {
        val clipboard = getApplication<Application>()
            .getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val clipText = clipboard?.primaryClip?.getItemAt(0)?.coerceToText(getApplication())
            ?.toString()?.trim().orEmpty()

        if (clipText.isBlank()) {
            val fallbackSample = _uiState.value.selectedPlatform.sampleUrl
            _uiState.update {
                it.copy(
                    urlInput = fallbackSample,
                    snackbarMessage = "الحافظة فارغة — تم إدراج رابط تجريبي لتجربة التطبيق فوراً."
                )
            }
            return
        }

        val extractedUrl = extractFirstUrl(clipText) ?: clipText
        val detected = PlatformType.detectFromUrl(extractedUrl)
        _uiState.update {
            it.copy(
                urlInput = extractedUrl,
                selectedPlatform = detected,
                fetchError = null,
                snackbarMessage = "تم لصق الرابط تلقائياً (${detected.displayName})."
            )
        }
        if (extractedUrl.startsWith("http", ignoreCase = true)) {
            fetchMetadata(extractedUrl)
        }
    }

    /**
     * جلب بيانات الفيديو عبر طبقة VideoRepository المفصولة.
     */
    fun fetchMetadata(explicitUrl: String? = null) {
        val urlToFetch = (explicitUrl ?: _uiState.value.urlInput).trim()
        if (urlToFetch.isBlank()) {
            _uiState.update {
                it.copy(fetchError = "الرجاء لصق رابط فيديو أولاً قبل الضغط على جلب المعلومات.")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isFetchingMetadata = true,
                    fetchError = null,
                    selectedPlatform = PlatformType.detectFromUrl(urlToFetch)
                )
            }

            val result = repository.fetchVideoMetadata(urlToFetch)
            result.onSuccess { metadata ->
                _uiState.update {
                    it.copy(
                        isFetchingMetadata = false,
                        previewMetadata = metadata,
                        selectedPlatform = metadata.platform,
                        selectedFormatId = metadata.availableFormats.firstOrNull()?.id ?: "mp4_1080",
                        fetchError = null
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isFetchingMetadata = false,
                        fetchError = error.message ?: "تعذّر جلب معلومات الفيديو."
                    )
                }
            }
        }
    }

    fun selectFormat(formatId: String) {
        _uiState.update { it.copy(selectedFormatId = formatId) }
    }

    /**
     * بدء تحميل الفيديو بالصيغة المختارة وحفظه ومتابعته في سجل Room المحلي.
     */
    fun startDownloadFromPreview() {
        val metadata = _uiState.value.previewMetadata ?: return
        val format = metadata.availableFormats.firstOrNull {
            it.id == _uiState.value.selectedFormatId
        } ?: metadata.availableFormats.firstOrNull() ?: return

        val taskId = UUID.randomUUID().toString()
        val task = DownloadTask(
            id = taskId,
            sourceUrl = metadata.sourceUrl,
            title = metadata.title,
            author = metadata.author,
            platform = metadata.platform,
            durationFormatted = metadata.durationFormatted,
            formatLabel = format.label,
            formatId = format.id,
            container = format.container,
            isAudioOnly = format.isAudioOnly,
            status = DownloadStatus.PENDING,
            progress = 0f,
            downloadedMb = 0.0,
            totalMb = format.estimatedSizeMb,
            speedLabel = "في قائمة الانتظار",
            errorReason = null,
            localFilePath = null,
            thumbnailUrl = metadata.thumbnailUrl,
            thumbKey = repository.thumbKeyFor(metadata.platform),
            isMockData = metadata.isMockData,
            createdAt = System.currentTimeMillis()
        )

        launchDownloadTask(task, format)
        _uiState.update {
            it.copy(
                snackbarMessage = "تمت إضافة \"${format.label}\" إلى قائمة التحميلات."
            )
        }
    }

    private fun launchDownloadTask(task: DownloadTask, format: VideoFormatOption) {
        activeJobs[task.id]?.cancel()
        val job = viewModelScope.launch {
            repository.saveTask(task)
            try {
                repository.startDownloadStream(
                    taskId = task.id,
                    sourceUrl = task.sourceUrl,
                    title = task.title,
                    format = format
                ).collect { update ->
                    repository.updateTaskProgress(task.id, update)
                }
            } catch (_: CancellationException) {
                repository.markCancelled(task.id)
            } finally {
                activeJobs.remove(task.id)
            }
        }
        activeJobs[task.id] = job
    }

    fun cancelDownload(taskId: String) {
        activeJobs[taskId]?.cancel()
        viewModelScope.launch {
            repository.markCancelled(taskId)
            _uiState.update { it.copy(snackbarMessage = "تم إلغاء عملية التحميل.") }
        }
    }

    fun retryDownload(task: DownloadTask) {
        val cleanedUrl = if (task.sourceUrl.contains("fail", ignoreCase = true)) {
            task.sourceUrl.replace("fail", "ok", ignoreCase = true)
        } else {
            task.sourceUrl
        }
        val retryFormat = VideoFormatOption(
            id = task.formatId,
            label = task.formatLabel,
            qualityBadge = if (task.isAudioOnly) "320 kbps" else task.container,
            container = task.container,
            resolutionOrBitrate = task.formatLabel,
            estimatedSizeMb = task.totalMb,
            isAudioOnly = task.isAudioOnly
        )
        val refreshedTask = task.copy(
            sourceUrl = cleanedUrl,
            status = DownloadStatus.PENDING,
            progress = 0f,
            downloadedMb = 0.0,
            speedLabel = "إعادة المحاولة...",
            errorReason = null,
            createdAt = System.currentTimeMillis()
        )
        launchDownloadTask(refreshedTask, retryFormat)
    }

    fun deleteDownload(taskId: String) {
        activeJobs[taskId]?.cancel()
        viewModelScope.launch {
            repository.deleteTask(taskId)
        }
    }

    fun clearAllHistory() {
        activeJobs.values.forEach { it.cancel() }
        activeJobs.clear()
        viewModelScope.launch {
            repository.clearAllHistory()
            _uiState.update { it.copy(snackbarMessage = "تم مسح سجل التحميلات المحلي.") }
        }
    }

    fun setDownloadFilter(filter: DownloadFilter) {
        _uiState.update { it.copy(downloadFilter = filter) }
    }

    /**
     * معالجة الروابط الواردة من ميزة المشاركة في أندرويد (ACTION_SEND)
     * أو الروابط العميقة (?url=...).
     */
    fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return
        when (intent.action) {
            Intent.ACTION_SEND -> {
                val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT).orEmpty()
                val extracted = extractFirstUrl(sharedText) ?: sharedText.trim()
                if (extracted.isNotBlank()) {
                    applyIncomingShareUrl(extracted, "قائمة المشاركة في أندرويد (Share Sheet)")
                }
            }

            Intent.ACTION_VIEW -> {
                val data: Uri? = intent.data
                val urlParam = data?.getQueryParameter("url")
                if (!urlParam.isNullOrBlank()) {
                    applyIncomingShareUrl(urlParam.trim(), "رابط عميق ‎?url=‎ (Deep Link / PWA)")
                }
            }
        }
    }

    /**
     * محاكاة استقبال رابط عبر ?url= داخل التطبيق لتجربة وضع المشاركة مباشرة.
     */
    fun simulateShareTargetDeepLink() {
        val sample = "https://www.instagram.com/reel/KholoudShareDemo2026/"
        applyIncomingShareUrl(sample, "معاينة رابط مشاركة ‎?url=‎ (PWA / Android)")
    }

    fun dismissShareBanner() {
        _uiState.update { it.copy(shareTargetInfo = null) }
    }

    private fun applyIncomingShareUrl(url: String, origin: String) {
        val detected = PlatformType.detectFromUrl(url)
        _uiState.update {
            it.copy(
                currentTab = AppTab.HOME,
                urlInput = url,
                selectedPlatform = detected,
                shareTargetInfo = ShareTargetInfo(receivedUrl = url, originLabel = origin),
                fetchError = null
            )
        }
        fetchMetadata(url)
    }

    fun onApiBaseUrlInputChanged(value: String) {
        _uiState.update { it.copy(apiBaseUrlInput = value, connectionTestResult = null) }
    }

    fun toggleMockMode(enabled: Boolean) {
        repository.setMockMode(enabled)
        _uiState.update {
            it.copy(
                isMockMode = enabled,
                connectionTestResult = null,
                snackbarMessage = if (enabled) {
                    "تم تفعيل الوضع التجريبي Mock بنجاح."
                } else {
                    "تم التبديل لوضع API الخارجي — تأكد من إدخال رابط الخادم."
                }
            )
        }
    }

    fun saveApiConfiguration() {
        val url = _uiState.value.apiBaseUrlInput.trim()
        repository.setApiBaseUrl(url)
        if (url.isBlank() && !_uiState.value.isMockMode) {
            repository.setMockMode(true)
            _uiState.update {
                it.copy(
                    isMockMode = true,
                    snackbarMessage = "رابط الخادم فارغ — تم تفعيل الوضع التجريبي Mock تلقائياً."
                )
            }
        } else {
            _uiState.update {
                it.copy(snackbarMessage = "تم حفظ إعدادات API_BASE_URL محلياً.")
            }
        }
    }

    fun testApiConnection() {
        val url = _uiState.value.apiBaseUrlInput.trim()
        if (url.isBlank()) {
            _uiState.update {
                it.copy(connectionTestResult = "يرجى إدخال عنوان API_BASE_URL أولاً لاختبار الاتصال.")
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isTestingConnection = true, connectionTestResult = null) }
            val result = repository.pingBackend(url)
            _uiState.update {
                it.copy(
                    isTestingConnection = false,
                    connectionTestResult = result.getOrElse { err ->
                        "تعذّر الاتصال: ${err.message ?: "خطأ غير معروف"}"
                    }
                )
            }
        }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    private fun extractFirstUrl(text: String): String? {
        val regex = Regex("https?://[\\w\\-._~:/?#\\[\\]@!$&'()*+,;=%]+", RegexOption.IGNORE_CASE)
        return regex.find(text)?.value
    }
}
