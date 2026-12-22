package com.superlig.app.ui.topscorers

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.superlig.app.data.local.entity.TopScorerEntity
import com.superlig.app.ui.adaptive.AdaptiveLayoutInfo
import com.superlig.app.ui.components.SuperLigTopBar
import com.superlig.app.ui.components.TeamBadge
import com.superlig.app.ui.theme.MedalBronze
import com.superlig.app.ui.theme.MedalGold
import com.superlig.app.ui.theme.MedalSilver

@Composable
fun TopScorersScreen(
    viewModel: TopScorersViewModel,
    layoutInfo: AdaptiveLayoutInfo,
    onNavigateBack: () -> Unit
) {
    val scorers by viewModel.topScorers.collectAsStateWithLifecycle()
    val horizontalPadding = layoutInfo.horizontalPadding

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            SuperLigTopBar(
                title = "Gol Krallığı",
                onNavigateBack = onNavigateBack,
                showBackButton = !layoutInfo.hasPersistentNavigation
            )
        }
    ) { innerPadding ->
        if (scorers.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Gol krallığı verisi bulunamadı.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(layoutInfo.topScorersGridColumns),
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (layoutInfo.isTabletOrWide) {
                                Modifier.widthIn(max = layoutInfo.maxContentWidth)
                            } else {
                                Modifier
                            }
                        ),
                    contentPadding = PaddingValues(
                        start = horizontalPadding,
                        end = horizontalPadding,
                        top = 10.dp,
                        bottom = 24.dp
                    ),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        items = scorers,
                        key = { it.id }
                    ) { scorer ->
                        TopScorerCard(scorer = scorer)
                    }
                }
            }
        }
    }
}

@Composable
private fun TopScorerCard(scorer: TopScorerEntity) {
    val medalColor: Color? = when (scorer.rank) {
        1 -> MedalGold
        2 -> MedalSilver
        3 -> MedalBronze
        else -> null
    }

    val extraParts = buildList {
        scorer.matchesPlayed?.takeIf { it > 0 }?.let { add("$it Maç") }
        scorer.penalties?.takeIf { it > 0 }?.let { add("$it Penaltı") }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = medalColor?.let { BorderStroke(1.5.dp, it.copy(alpha = 0.65f)) },
        elevation = CardDefaults.cardElevation(defaultElevation = if (medalColor != null) 2.5.dp else 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Sıra Rozeti (İlk 3'e Altın, Gümüş, Bronz)
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(
                        medalColor ?: MaterialTheme.colorScheme.surfaceVariant
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = scorer.rank.toString(),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = when (scorer.rank) {
                        1 -> Color(0xFF2B2100)
                        2, 3 -> Color.White
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Oyuncu Adı + Takım + Alt Bilgi
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = scorer.playerName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(3.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    TeamBadge(
                        teamName = scorer.teamName,
                        logoUrl = scorer.teamLogoUrl,
                        size = 20.dp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = scorer.teamName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (extraParts.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = extraParts.joinToString(" · "),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Sağda Belirgin Gol Sayısı
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        (medalColor ?: MaterialTheme.colorScheme.primary).copy(alpha = 0.14f)
                    )
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = scorer.goals.toString(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (scorer.rank == 1) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
                Text(
                    text = "Gol",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
