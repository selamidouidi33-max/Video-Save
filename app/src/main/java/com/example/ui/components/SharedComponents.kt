package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DownloadStatus
import com.example.data.model.PlatformType
import com.example.data.model.ShareTargetInfo
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberPending
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralError
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianBorderSubtle
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary

/**
 * ترويسة التطبيق العلوية مع شعار Kholoud Save وشارة وضع التشغيل.
 */
@Composable
fun BrandHeader(
    isMockMode: Boolean,
    apiBaseUrl: String,
    modifier: Modifier = Modifier
) {
    val activeMock = isMockMode || apiBaseUrl.isBlank()
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .border(
                        width = 2.dp,
                        brush = Brush.linearGradient(listOf(ElectricViolet, NeonCyan)),
                        shape = CircleShape
                    )
                    .padding(2.dp)
                    .clip(CircleShape)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_child_avatar),
                    contentDescription = "صورة شعار Kholoud Save",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
            }
            Column {
                Text(
                    text = "Kholoud Save",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "تحميل سريع بجودة عالية",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(50),
            color = if (activeMock) AmberContainer else EmeraldContainer,
            border = BorderStroke(
                1.dp,
                if (activeMock) AmberPending.copy(alpha = 0.45f) else EmeraldSuccess.copy(alpha = 0.45f)
            )
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(if (activeMock) AmberPending else EmeraldSuccess)
                )
                Text(
                    text = if (activeMock) "وضع Mock" else "API متصل",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (activeMock) AmberPending else EmeraldSuccess
                )
            }
        }
    }
}

/**
 * شريط أزرار سريعة لاختيار منصة الفيديو.
 */
@Composable
fun PlatformQuickRow(
    selectedPlatform: PlatformType,
    onPlatformClick: (PlatformType) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 2.dp)
    ) {
        items(PlatformType.entries, key = { it.id }) { platform ->
            val isSelected = platform == selectedPlatform
            val icon = platformIcon(platform)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isSelected) {
                    platform.accentColor.copy(alpha = 0.16f)
                } else {
                    ObsidianSurfaceVariant
                },
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) platform.accentColor.copy(alpha = 0.85f) else ObsidianBorderSubtle
                ),
                modifier = Modifier
                    .testTag("platform_chip_${platform.id}")
                    .height(48.dp)
                    .clickable { onPlatformClick(platform) }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = platform.displayName,
                        tint = if (isSelected) platform.accentColor else TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = platform.shortLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSelected) MaterialTheme.colorScheme.onBackground else TextSecondary
                    )
                }
            }
        }
    }
}

/**
 * رسالة توضيحية عند استقبال رابط عبر ميزة المشاركة (Share Target / ?url=).
 */
@Composable
fun ShareTargetBanner(
    info: ShareTargetInfo?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = info != null,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
        modifier = modifier
    ) {
        info?.let { payload ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF0E2238),
                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("share_target_banner")
            ) {
                Row(
                    modifier = Modifier.padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(NeonCyan.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "وضع المشاركة",
                            tint = NeonCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "تم استقبال رابط عبر وضع المشاركة",
                            style = MaterialTheme.typography.titleSmall,
                            color = NeonCyan
                        )
                        Text(
                            text = "المصدر: ${payload.originLabel} — جاهز للربط مع أندرويد و PWA عبر ‎?url=‎",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = payload.receivedUrl,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("dismiss_share_banner_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "إغلاق التنبيه",
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * تنبيه واضح حول متطلبات الخدمة الخلفية وحقوق النشر وشروط الاستخدام.
 */
@Composable
fun LegalNoticeCard(
    compact: Boolean = true,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ObsidianSurface.copy(alpha = 0.9f),
        border = BorderStroke(1.dp, ObsidianBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = if (compact) Alignment.CenterVertically else Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = "ملاحظة قانونية وتقنية",
                tint = AmberPending,
                modifier = Modifier.size(20.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = if (compact) {
                        "التحميل المباشر من منصات التواصل يتطلب خدمة خلفية (مثل yt-dlp أو API مرخّص) ويخضع لشروط الاستخدام وحقوق النشر."
                    } else {
                        "تنبيه الاستخدام والخدمة الخلفية"
                    },
                    style = if (compact) MaterialTheme.typography.bodySmall else MaterialTheme.typography.titleSmall,
                    color = if (compact) TextSecondary else AmberPending
                )
                if (!compact) {
                    Text(
                        text = "يعمل Kholoud Save حالياً في الوضع التجريبي (Mock) لمعاينة الواجهة والتفاعل الفوري بدون أخطاء. للتحميل الفعلي من منصات التواصل الاجتماعي يجب ربط التطبيق بخدمة خلفية خاصة بك (مثل yt-dlp أو API مرخّص) عبر إعداد API_BASE_URL، مع الالتزام الكامل بشروط الاستخدام وحقوق الملكية الفكرية لكل منصة.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

/**
 * شارة حالة التحميل الملوّنة.
 */
@Composable
fun DownloadStatusBadge(
    status: DownloadStatus,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (status) {
        DownloadStatus.PENDING -> AmberContainer to AmberPending
        DownloadStatus.DOWNLOADING -> Color(0xFF0D2D38) to NeonCyan
        DownloadStatus.COMPLETED -> EmeraldContainer to EmeraldSuccess
        DownloadStatus.FAILED -> CoralContainer to CoralError
        DownloadStatus.CANCELLED -> ObsidianSurfaceVariant to TextMuted
    }
    Surface(
        shape = RoundedCornerShape(50),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.4f)),
        modifier = modifier
    ) {
        Text(
            text = status.labelAr,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}

fun platformIcon(platform: PlatformType): ImageVector = when (platform) {
    PlatformType.TIKTOK -> Icons.Rounded.MusicNote
    PlatformType.INSTAGRAM -> Icons.Rounded.CameraAlt
    PlatformType.X -> Icons.Rounded.AlternateEmail
    PlatformType.YOUTUBE -> Icons.Rounded.PlayArrow
    PlatformType.FACEBOOK -> Icons.Rounded.ThumbUp
    PlatformType.OTHER -> Icons.Rounded.Public
}

@Composable
fun PlatformPill(
    platform: PlatformType,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = Color.Black.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, platform.accentColor.copy(alpha = 0.65f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = platformIcon(platform),
                contentDescription = platform.displayName,
                tint = platform.accentColor,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = platform.displayName,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White
            )
        }
    }
}

@Composable
fun LinkUrlPreviewRow(url: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Link,
            contentDescription = null,
            tint = TextMuted,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = url,
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
            color = TextMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
