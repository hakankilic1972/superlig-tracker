package com.superlig.app.ui.standings

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.superlig.app.data.local.entity.StandingEntity
import com.superlig.app.ui.components.SuperLigTopBar
import com.superlig.app.ui.components.TeamBadge
import com.superlig.app.ui.theme.SuperLigGold
import com.superlig.app.ui.theme.ZoneChampionsGreen
import com.superlig.app.ui.theme.ZoneEuropeBlue
import com.superlig.app.ui.theme.ZoneRelegationRed

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun StandingsScreen(
    viewModel: StandingsViewModel,
    onNavigateBack: () -> Unit
) {
    val standings by viewModel.standings.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            SuperLigTopBar(
                title = "Puan Durumu",
                onNavigateBack = onNavigateBack
            )
        }
    ) { innerPadding ->
        if (standings.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Puan durumu verisi bulunamadı.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                // Sabit (Sticky) Tablo Başlığı
                stickyHeader {
                    StandingsHeaderRow()
                }

                itemsIndexed(
                    items = standings,
                    key = { _, item -> item.teamId }
                ) { index, row ->
                    StandingsTableRow(
                        row = row,
                        isEven = index % 2 == 0
                    )
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                    )
                }

                // Alt Renk Şeridi Göstergesi (Legend)
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    StandingsLegendCard(
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StandingsHeaderRow() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(start = 10.dp, end = 12.dp, top = 11.dp, bottom = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "#",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(26.dp)
        )
        Text(
            text = "Takım",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        StatHeaderCell("O")
        StatHeaderCell("G")
        StatHeaderCell("B")
        StatHeaderCell("M")
        StatHeaderCell("AV", widthDp = 32)
        Text(
            text = "P",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(34.dp)
        )
    }
}

@Composable
private fun StatHeaderCell(label: String, widthDp: Int = 26) {
    Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.width(widthDp.dp)
    )
}

@Composable
private fun StandingsTableRow(
    row: StandingEntity,
    isEven: Boolean
) {
    val zoneColor = when (row.zoneType) {
        StandingEntity.ZONE_CHAMPIONS_LEAGUE -> ZoneChampionsGreen
        StandingEntity.ZONE_EUROPE -> ZoneEuropeBlue
        StandingEntity.ZONE_RELEGATION -> ZoneRelegationRed
        else -> Color.Transparent
    }

    val rowBackground = if (isEven) {
        MaterialTheme.colorScheme.surface
    } else {
        MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .background(rowBackground)
            .padding(end = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Sol Bölge Renk Şeridi
        Box(
            modifier = Modifier
                .width(4.dp)
                .fillMaxHeight()
                .background(zoneColor)
        )

        Spacer(modifier = Modifier.width(6.dp))

        // Sıra Numarası (1. sıraya altın vurgu)
        if (row.position == 1) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(SuperLigGold.copy(alpha = 0.28f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "1",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.width(2.dp))
        } else {
            Text(
                text = row.position.toString(),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(26.dp)
            )
        }

        // Takım Arması + Adı
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TeamBadge(
                teamName = row.teamName,
                logoUrl = row.teamLogoUrl,
                size = 24.dp
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = row.teamName,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (row.position <= 4) FontWeight.SemiBold else FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        StatCell(row.played.toString())
        StatCell(row.won.toString())
        StatCell(row.drawn.toString())
        StatCell(row.lost.toString())
        val avText = if (row.goalDifference > 0) "+${row.goalDifference}" else row.goalDifference.toString()
        StatCell(avText, widthDp = 32)

        // Puan Sütunu (Kalın ve Vurgulu)
        Box(
            modifier = Modifier
                .width(34.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.11f))
                .padding(vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = row.points.toString(),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun StatCell(value: String, widthDp: Int = 26) {
    Text(
        text = value,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
        modifier = Modifier.width(widthDp.dp)
    )
}

@Composable
private fun StandingsLegendCard(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Sıralama Bölgeleri",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            LegendItem(color = ZoneChampionsGreen, label = "Şampiyon / UEFA Şampiyonlar Ligi")
            LegendItem(color = ZoneEuropeBlue, label = "Avrupa Kupaları Potası (2 - 4. Sıra)")
            LegendItem(color = ZoneRelegationRed, label = "Düşme Hattı (Son 3 Sıra)")
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(width = 12.dp, height = 12.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
