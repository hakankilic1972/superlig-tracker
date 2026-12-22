package com.superlig.app.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.superlig.app.R
import com.superlig.app.ui.adaptive.AdaptiveLayoutInfo
import com.superlig.app.ui.components.StatusBanner
import com.superlig.app.ui.navigation.AppRoute
import com.superlig.app.ui.navigation.HomeMenuItem
import com.superlig.app.ui.theme.SuperLigGold
import com.superlig.app.ui.theme.SuperLigNavy
import com.superlig.app.ui.theme.SuperLigRed

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    layoutInfo: AdaptiveLayoutInfo,
    onNavigate: (AppRoute) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val horizontalPadding = layoutInfo.horizontalPadding
    val columns = layoutInfo.homeMenuColumns
    val menuRows = HomeMenuItem.entries.chunked(columns)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding()),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (layoutInfo.isTabletOrWide) {
                            Modifier.widthIn(max = layoutInfo.maxContentWidth)
                        } else {
                            Modifier
                        }
                    )
            ) {
                // Üst Başlık (Header) Alanı
                item(key = "header") {
                    HomeHeaderCard(
                        state = state,
                        isTabletOrWide = layoutInfo.isTabletOrWide,
                        isCompactHeight = layoutInfo.isCompactHeight,
                        horizontalPadding = horizontalPadding,
                        onRefreshClick = viewModel::onForceRefresh
                    )
                }

                // Çevrimdışı / Demo Bilgi Çubuğu
                item(key = "status_banner") {
                    StatusBanner(
                        syncStatus = state.syncStatus,
                        isDemoData = state.isDemoData,
                        modifier = Modifier.padding(horizontal = horizontalPadding)
                    )
                }

                // Bölüm Başlığı
                item(key = "section_title") {
                    Text(
                        text = "Lig Merkezi",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(
                            start = horizontalPadding + 4.dp,
                            end = horizontalPadding + 4.dp,
                            top = 2.dp
                        )
                    )
                }

                // Modüler Menü Kartları (Telefon: 2 sütun, Tablet/Geniş Ekran: 4 sütun, eşit genişlikli)
                items(
                    items = menuRows,
                    key = { row -> row.joinToString("_") { it.name } }
                ) { rowItems ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = horizontalPadding),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        rowItems.forEach { menuItem ->
                            HomeMenuCard(
                                item = menuItem,
                                isCompactHeight = layoutInfo.isCompactHeight,
                                onClick = { onNavigate(menuItem.route) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(columns - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeHeaderCard(
    state: HomeUiState,
    isTabletOrWide: Boolean,
    isCompactHeight: Boolean,
    horizontalPadding: androidx.compose.ui.unit.Dp,
    onRefreshClick: () -> Unit
) {
    val cardShape = if (isTabletOrWide) {
        RoundedCornerShape(24.dp)
    } else {
        RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
    }

    val outerModifier = if (isTabletOrWide) {
        Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = horizontalPadding, vertical = 12.dp)
            .clip(cardShape)
    } else {
        Modifier
            .fillMaxWidth()
            .clip(cardShape)
    }

    Box(
        modifier = outerModifier
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        SuperLigNavy,
                        Color(0xFF23324D)
                    )
                )
            )
            .then(if (!isTabletOrWide) Modifier.statusBarsPadding() else Modifier)
            .padding(
                horizontal = if (isTabletOrWide) 24.dp else 20.dp,
                vertical = if (isCompactHeight) 14.dp else 18.dp
            )
    ) {
        if (isTabletOrWide) {
            // Tablet / Geniş Ekran: Yatay başlık + sağda son güncelleme çubuğu
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_super_lig_logo),
                        contentDescription = "Türkiye Süper Ligi Logosu",
                        modifier = Modifier.size(if (isCompactHeight) 48.dp else 60.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = state.leagueName,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = SuperLigRed,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = state.seasonDisplay,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Surface(
                                color = Color.White.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "${state.currentRound}. Hafta",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SuperLigGold,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                SyncBar(
                    lastSyncDisplay = state.lastSyncDisplay,
                    isRefreshing = state.isRefreshing,
                    onRefreshClick = onRefreshClick,
                    modifier = Modifier.widthIn(min = 210.dp, max = 280.dp)
                )
            }
        } else {
            // Telefon: Dikey kompakt başlık
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.leagueName,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            color = SuperLigRed,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = state.seasonDisplay,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Image(
                        painter = painterResource(id = R.drawable.ic_super_lig_logo),
                        contentDescription = "Türkiye Süper Ligi Logosu",
                        modifier = Modifier.size(52.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                SyncBar(
                    lastSyncDisplay = state.lastSyncDisplay,
                    isRefreshing = state.isRefreshing,
                    onRefreshClick = onRefreshClick,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun SyncBar(
    lastSyncDisplay: String,
    isRefreshing: Boolean,
    onRefreshClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Son güncelleme",
                style = MaterialTheme.typography.labelSmall,
                color = SuperLigGold
            )
            Text(
                text = lastSyncDisplay,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.92f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        IconButton(
            onClick = onRefreshClick,
            enabled = !isRefreshing
        ) {
            if (isRefreshing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = SuperLigGold,
                    strokeWidth = 2.dp
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Verileri Yenile",
                    tint = Color.White
                )
            }
        }
    }
}

@Composable
private fun HomeMenuCard(
    item: HomeMenuItem,
    isCompactHeight: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val minHeight = if (isCompactHeight) 124.dp else 156.dp

    Card(
        modifier = modifier
            .heightIn(min = minHeight)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = minHeight)
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(item.accentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.title,
                    tint = item.accentColor,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
