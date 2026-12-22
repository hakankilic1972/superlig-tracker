package com.superlig.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.superlig.app.data.repository.SyncStatus
import com.superlig.app.ui.theme.StatusBannerWarningBgDark
import com.superlig.app.ui.theme.StatusBannerWarningBgLight
import com.superlig.app.ui.theme.StatusBannerWarningTextDark
import com.superlig.app.ui.theme.StatusBannerWarningTextLight

@Composable
fun StatusBanner(
    syncStatus: SyncStatus,
    isDemoData: Boolean,
    modifier: Modifier = Modifier
) {
    val message = when (syncStatus) {
        is SyncStatus.OfflineCached -> syncStatus.message
        is SyncStatus.ErrorCached -> syncStatus.message
        is SyncStatus.DemoMode -> syncStatus.message
        else -> if (isDemoData) "Demo veriler gösteriliyor (API anahtarı bekleniyor)" else null
    } ?: return

    val isOffline = syncStatus is SyncStatus.OfflineCached || syncStatus is SyncStatus.ErrorCached
    val dark = isSystemInDarkTheme()
    val bgColor = if (dark) StatusBannerWarningBgDark else StatusBannerWarningBgLight
    val contentColor = if (dark) StatusBannerWarningTextDark else StatusBannerWarningTextLight

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = if (isOffline) Icons.Rounded.CloudOff else Icons.Rounded.Info,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = message,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor
        )
    }
}
