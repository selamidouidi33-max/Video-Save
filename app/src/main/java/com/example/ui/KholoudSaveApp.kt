package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.DownloadStatus
import com.example.ui.screens.DownloadsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TextMuted
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.MainViewModel

/**
 * الهيكل التكيفي الرئيسي لتطبيق Kholoud Save:
 * يبدّل تلقائياً بين NavigationBar على الهواتف و NavigationRail على الأجهزة اللوحية/الشاشات العريضة.
 */
@Composable
fun KholoudSaveApp(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val downloads by viewModel.downloads.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val activeDownloadCount = remember(downloads) {
        downloads.count { it.status == DownloadStatus.DOWNLOADING || it.status == DownloadStatus.PENDING }
    }

    // إظهار رسائل Toast/Snackbar التفاعلية
    LaunchedEffect(state.snackbarMessage) {
        val message = state.snackbarMessage
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearSnackbar()
        }
    }

    // دعم زر الرجوع في أندرويد للعودة إلى الشاشة الرئيسية
    if (state.currentTab != AppTab.HOME) {
        BackHandler {
            viewModel.selectTab(AppTab.HOME)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBackground)
            .drawBehind {
                // إضاءة محيطية ناعمة تمنح الواجهة عمقاً عصرياً فاخراً
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(ElectricViolet.copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(size.width * 0.85f, size.height * 0.08f),
                        radius = size.maxDimension * 0.45f
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(NeonCyan.copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(size.width * 0.1f, size.height * 0.85f),
                        radius = size.maxDimension * 0.42f
                    )
                )
            }
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 760.dp

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useNavigationRail) {
                        NavigationBar(
                            containerColor = ObsidianSurface.copy(alpha = 0.96f),
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = tab == state.currentTab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        TabIconWithBadge(
                                            tab = tab,
                                            selected = selected,
                                            activeCount = activeDownloadCount
                                        )
                                    },
                                    label = { Text(tab.labelAr) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = NeonCyan,
                                        selectedTextColor = MaterialTheme.colorScheme.onBackground,
                                        indicatorColor = ElectricViolet.copy(alpha = 0.22f),
                                        unselectedIconColor = TextMuted,
                                        unselectedTextColor = TextMuted
                                    ),
                                    modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavigationRail) {
                        NavigationRail(
                            containerColor = ObsidianSurface.copy(alpha = 0.92f),
                            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = tab == state.currentTab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        TabIconWithBadge(
                                            tab = tab,
                                            selected = selected,
                                            activeCount = activeDownloadCount
                                        )
                                    },
                                    label = { Text(tab.labelAr) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = NeonCyan,
                                        selectedTextColor = MaterialTheme.colorScheme.onBackground,
                                        indicatorColor = ElectricViolet.copy(alpha = 0.22f),
                                        unselectedIconColor = TextMuted,
                                        unselectedTextColor = TextMuted
                                    ),
                                    modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        when (state.currentTab) {
                            AppTab.HOME -> HomeScreen(
                                state = state,
                                recentDownloads = downloads,
                                onUrlChange = viewModel::onUrlChanged,
                                onClearUrl = viewModel::clearUrl,
                                onAutoPaste = viewModel::pasteFromClipboard,
                                onFetchMetadata = { viewModel.fetchMetadata() },
                                onPlatformSelected = viewModel::onPlatformSelected,
                                onFormatSelected = viewModel::selectFormat,
                                onStartDownload = viewModel::startDownloadFromPreview,
                                onCancelDownload = viewModel::cancelDownload,
                                onRetryDownload = viewModel::retryDownload,
                                onDeleteDownload = viewModel::deleteDownload,
                                onViewAllDownloads = { viewModel.selectTab(AppTab.DOWNLOADS) },
                                onDismissShareBanner = viewModel::dismissShareBanner,
                                onSimulateShare = viewModel::simulateShareTargetDeepLink
                            )

                            AppTab.DOWNLOADS -> DownloadsScreen(
                                downloads = downloads,
                                selectedFilter = state.downloadFilter,
                                onSelectFilter = viewModel::setDownloadFilter,
                                onCancel = viewModel::cancelDownload,
                                onRetry = viewModel::retryDownload,
                                onDelete = viewModel::deleteDownload,
                                onClearAll = viewModel::clearAllHistory,
                                onGoHome = { viewModel.selectTab(AppTab.HOME) }
                            )

                            AppTab.SETTINGS -> SettingsScreen(
                                state = state,
                                onToggleMockMode = viewModel::toggleMockMode,
                                onApiBaseUrlChanged = viewModel::onApiBaseUrlInputChanged,
                                onSaveApiConfig = viewModel::saveApiConfiguration,
                                onTestConnection = viewModel::testApiConnection,
                                onSimulateShareTarget = viewModel::simulateShareTargetDeepLink
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TabIconWithBadge(
    tab: AppTab,
    selected: Boolean,
    activeCount: Int
) {
    val icon = when (tab) {
        AppTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
        AppTab.DOWNLOADS -> if (selected) Icons.Rounded.Download else Icons.Outlined.Download
        AppTab.SETTINGS -> if (selected) Icons.Rounded.Settings else Icons.Outlined.Settings
    }
    if (tab == AppTab.DOWNLOADS && activeCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = NeonCyan,
                    contentColor = Color(0xFF041C24)
                ) {
                    Text(activeCount.toString())
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = tab.labelAr)
        }
    } else {
        Icon(imageVector = icon, contentDescription = tab.labelAr)
    }
}
