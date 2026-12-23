package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.DownloadTask
import com.example.data.model.PlatformType
import com.example.ui.components.BrandHeader
import com.example.ui.components.DownloadItemCard
import com.example.ui.components.LegalNoticeCard
import com.example.ui.components.PlatformQuickRow
import com.example.ui.components.ShareTargetBanner
import com.example.ui.components.VideoPreviewCard
import com.example.ui.theme.CoralError
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.MainUiState

/**
 * الشاشة الرئيسية لتطبيق Kholoud Save:
 * متجاوبة بالكامل بين عمود واحد على الهاتف وتخطيط مزدوج على الشاشات العريضة.
 */
@Composable
fun HomeScreen(
    state: MainUiState,
    recentDownloads: List<DownloadTask>,
    onUrlChange: (String) -> Unit,
    onClearUrl: () -> Unit,
    onAutoPaste: () -> Unit,
    onFetchMetadata: () -> Unit,
    onPlatformSelected: (PlatformType) -> Unit,
    onFormatSelected: (String) -> Unit,
    onStartDownload: () -> Unit,
    onCancelDownload: (String) -> Unit,
    onRetryDownload: (DownloadTask) -> Unit,
    onDeleteDownload: (String) -> Unit,
    onViewAllDownloads: () -> Unit,
    onDismissShareBanner: () -> Unit,
    onSimulateShare: () -> Unit,
    modifier: Modifier = Modifier
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val scrollState = rememberScrollState()

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 760.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = if (isWide) 28.dp else 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            BrandHeader(
                isMockMode = state.isMockMode,
                apiBaseUrl = state.apiBaseUrlInput
            )

            ShareTargetBanner(
                info = state.shareTargetInfo,
                onDismiss = onDismissShareBanner
            )

            if (isWide) {
                // تخطيط سطح المكتب / الجهاز اللوحي: الإدخال يميناً والمعاينة يساراً
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        HeroAndInputSection(
                            state = state,
                            onUrlChange = onUrlChange,
                            onClearUrl = onClearUrl,
                            onAutoPaste = onAutoPaste,
                            onFetchMetadata = {
                                keyboardController?.hide()
                                onFetchMetadata()
                            },
                            onPlatformSelected = onPlatformSelected
                        )
                        LegalNoticeCard(compact = true)
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        PreviewOrEmptyState(
                            state = state,
                            onFormatSelected = onFormatSelected,
                            onStartDownload = onStartDownload,
                            onSimulateShare = onSimulateShare
                        )
                        RecentDownloadsStrip(
                            downloads = recentDownloads.take(2),
                            onCancel = onCancelDownload,
                            onRetry = onRetryDownload,
                            onDelete = onDeleteDownload,
                            onViewAll = onViewAllDownloads
                        )
                    }
                }
            } else {
                // تخطيط الهاتف العمودي
                HeroAndInputSection(
                    state = state,
                    onUrlChange = onUrlChange,
                    onClearUrl = onClearUrl,
                    onAutoPaste = onAutoPaste,
                    onFetchMetadata = {
                        keyboardController?.hide()
                        onFetchMetadata()
                    },
                    onPlatformSelected = onPlatformSelected
                )

                PreviewOrEmptyState(
                    state = state,
                    onFormatSelected = onFormatSelected,
                    onStartDownload = onStartDownload,
                    onSimulateShare = onSimulateShare
                )

                RecentDownloadsStrip(
                    downloads = recentDownloads.take(2),
                    onCancel = onCancelDownload,
                    onRetry = onRetryDownload,
                    onDelete = onDeleteDownload,
                    onViewAll = onViewAllDownloads
                )

                LegalNoticeCard(compact = true)
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun HeroAndInputSection(
    state: MainUiState,
    onUrlChange: (String) -> Unit,
    onClearUrl: () -> Unit,
    onAutoPaste: () -> Unit,
    onFetchMetadata: () -> Unit,
    onPlatformSelected: (PlatformType) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // عنوان ترحيبي أنيق
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "حمّل فيديوهاتك المفضّلة بأقصى سرعة",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "الصق الرابط من TikTok أو Instagram أو X أو YouTube أو Facebook واختر الجودة المناسبة.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }

        // بطاقة إدخال الرابط والأزرار
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = ObsidianSurface,
            border = BorderStroke(1.dp, ObsidianBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = state.urlInput,
                    onValueChange = onUrlChange,
                    placeholder = {
                        Text(
                            text = "https://www.tiktok.com/@user/video/...",
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily),
                            color = TextMuted
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Link,
                            contentDescription = "رابط الفيديو",
                            tint = NeonCyan
                        )
                    },
                    trailingIcon = {
                        if (state.urlInput.isNotEmpty()) {
                            IconButton(
                                onClick = onClearUrl,
                                modifier = Modifier.testTag("clear_url_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "مسح الرابط",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = JetBrainsMonoFamily,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Uri,
                        imeAction = ImeAction.Search
                    ),
                    keyboardActions = KeyboardActions(onSearch = { onFetchMetadata() }),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = ObsidianBorder,
                        focusedContainerColor = ObsidianSurfaceVariant,
                        unfocusedContainerColor = ObsidianSurfaceVariant,
                        cursorColor = NeonCyan
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("video_url_input")
                )

                // خطأ التحقق أو الجلب إن وجد
                AnimatedVisibility(
                    visible = !state.fetchError.isNullOrBlank(),
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(CoralError.copy(alpha = 0.12f))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = "تنبيه خطأ",
                            tint = CoralError,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = state.fetchError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = CoralError
                        )
                    }
                }

                // صف زر لصق تلقائي + زر جلب المعلومات
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onAutoPaste,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ObsidianBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier
                            .height(50.dp)
                            .weight(0.45f)
                            .testTag("auto_paste_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentPaste,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "لصق تلقائي",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    Box(
                        modifier = Modifier
                            .height(50.dp)
                            .weight(0.55f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.horizontalGradient(listOf(ElectricViolet, NeonCyan))
                            )
                    ) {
                        Button(
                            onClick = onFetchMetadata,
                            enabled = !state.isFetchingMetadata,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Transparent,
                                contentColor = Color.White,
                                disabledContainerColor = Color.Transparent,
                                disabledContentColor = Color.White.copy(alpha = 0.7f)
                            ),
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("fetch_metadata_button")
                        ) {
                            if (state.isFetchingMetadata) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("جاري الجلب...")
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "جلب المعلومات",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // قسم اختيار المنصة السريع
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "اختر منصة سريعة للتجربة",
                style = MaterialTheme.typography.titleSmall,
                color = TextSecondary
            )
            PlatformQuickRow(
                selectedPlatform = state.selectedPlatform,
                onPlatformClick = onPlatformSelected
            )
        }
    }
}

@Composable
private fun PreviewOrEmptyState(
    state: MainUiState,
    onFormatSelected: (String) -> Unit,
    onStartDownload: () -> Unit,
    onSimulateShare: () -> Unit
) {
    val preview = state.previewMetadata
    if (preview != null) {
        VideoPreviewCard(
            metadata = preview,
            selectedFormatId = state.selectedFormatId,
            onSelectFormat = onFormatSelected,
            onStartDownload = onStartDownload
        )
    } else {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = ObsidianSurface.copy(alpha = 0.72f),
            border = BorderStroke(1.dp, ObsidianBorder.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(ElectricViolet.copy(alpha = 0.25f), NeonCyan.copy(alpha = 0.2f))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = NeonCyan,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Text(
                    text = "معاينة الفيديو ستظهر هنا",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "اضغط على أي منصة أعلاه أو الصق رابطاً لجلب الصورة المصغرة وخيارات MP4 1080p و 720p و MP3.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
                TextButton(
                    onClick = onSimulateShare,
                    modifier = Modifier.testTag("simulate_share_home_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        tint = NeonCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "تجربة وضع المشاركة ‎?url=‎",
                        color = NeonCyan
                    )
                }
            }
        }
    }
}

@Composable
private fun RecentDownloadsStrip(
    downloads: List<DownloadTask>,
    onCancel: (String) -> Unit,
    onRetry: (DownloadTask) -> Unit,
    onDelete: (String) -> Unit,
    onViewAll: () -> Unit
) {
    if (downloads.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "آخر التحميلات",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            TextButton(onClick = onViewAll) {
                Text("عرض الكل", color = NeonCyan)
            }
        }
        downloads.forEach { task ->
            DownloadItemCard(
                task = task,
                onCancel = { onCancel(task.id) },
                onRetry = { onRetry(task) },
                onDelete = { onDelete(task.id) }
            )
        }
    }
}
