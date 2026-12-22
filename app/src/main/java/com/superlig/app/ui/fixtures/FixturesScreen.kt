package com.superlig.app.ui.fixtures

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.superlig.app.core.DateTimeUtils
import com.superlig.app.data.local.entity.FixtureEntity
import com.superlig.app.ui.adaptive.AdaptiveLayoutInfo
import com.superlig.app.ui.components.SuperLigTopBar
import com.superlig.app.ui.components.TeamBadge
import com.superlig.app.ui.theme.StatusLiveGreen
import com.superlig.app.ui.theme.SuperLigRed

@Composable
fun FixturesScreen(
    viewModel: FixturesViewModel,
    layoutInfo: AdaptiveLayoutInfo,
    onNavigateBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    val horizontalPadding = layoutInfo.horizontalPadding

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            SuperLigTopBar(
                title = "Fikstür",
                onNavigateBack = onNavigateBack,
                showBackButton = !layoutInfo.hasPersistentNavigation
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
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
                // Üst Hafta Kontrol Çubuğu + Haftaya Git Alanı
                WeekControlCard(
                    state = state,
                    isWideLayout = layoutInfo.isTabletOrWide,
                    horizontalPadding = horizontalPadding,
                    onPrevious = viewModel::onPreviousRound,
                    onNext = viewModel::onNextRound,
                    onJumpInputChanged = viewModel::onJumpInputChanged,
                    onJumpSubmit = {
                        focusManager.clearFocus()
                        viewModel.onJumpToRound()
                    }
                )

                if (state.fixtures.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${state.selectedRound}. hafta için kayıtlı maç bulunamadı.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(layoutInfo.fixturesGridColumns),
                        contentPadding = PaddingValues(
                            start = horizontalPadding,
                            end = horizontalPadding,
                            top = 10.dp,
                            bottom = 24.dp
                        ),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(
                            items = state.fixtures,
                            key = { it.id }
                        ) { fixture ->
                            MatchCard(fixture = fixture)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeekControlCard(
    state: FixturesUiState,
    isWideLayout: Boolean,
    horizontalPadding: androidx.compose.ui.unit.Dp,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onJumpInputChanged: (String) -> Unit,
    onJumpSubmit: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            if (isWideLayout) {
                // Tablet / Yatay Ekran: Tek satırda hafta seçici + haftaya git
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    WeekStepperRow(
                        state = state,
                        onPrevious = onPrevious,
                        onNext = onNext,
                        modifier = Modifier.weight(1.1f)
                    )

                    WeekJumpRow(
                        state = state,
                        onJumpInputChanged = onJumpInputChanged,
                        onJumpSubmit = onJumpSubmit,
                        modifier = Modifier.weight(0.9f)
                    )
                }
            } else {
                // Telefon: Alt alta düzen
                WeekStepperRow(
                    state = state,
                    onPrevious = onPrevious,
                    onNext = onNext,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                WeekJumpRow(
                    state = state,
                    onJumpInputChanged = onJumpInputChanged,
                    onJumpSubmit = onJumpSubmit,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (state.jumpError != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = state.jumpError,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun WeekStepperRow(
    state: FixturesUiState,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(
            onClick = onPrevious,
            enabled = state.selectedRound > 1,
            colors = IconButtonDefaults.filledTonalIconButtonColors()
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                contentDescription = "Önceki Hafta"
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${state.selectedRound}. Hafta",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = if (state.selectedRound == state.activeRound) {
                    "Aktif Hafta · Toplam ${state.totalRounds} hafta"
                } else {
                    "Toplam ${state.totalRounds} hafta"
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (state.selectedRound == state.activeRound) {
                    SuperLigRed
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }

        IconButton(
            onClick = onNext,
            enabled = state.selectedRound < state.totalRounds,
            colors = IconButtonDefaults.filledTonalIconButtonColors()
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "Sonraki Hafta"
            )
        }
    }
}

@Composable
private fun WeekJumpRow(
    state: FixturesUiState,
    onJumpInputChanged: (String) -> Unit,
    onJumpSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedTextField(
            value = state.jumpInput,
            onValueChange = onJumpInputChanged,
            placeholder = {
                Text(
                    text = "Hafta no (1-${state.totalRounds})",
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            singleLine = true,
            isError = state.jumpError != null,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Go
            ),
            keyboardActions = KeyboardActions(onGo = { onJumpSubmit() }),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f)
        )

        Button(
            onClick = onJumpSubmit,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            ),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Text(
                text = "Git",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun MatchCard(fixture: FixtureEntity) {
    val dateTimeTr = DateTimeUtils.formatMatchDateTimeTr(fixture.kickoffEpochMs, fixture.kickoffUtc)
    val (statusLabel, statusBg, statusText) = when (fixture.status) {
        FixtureEntity.STATUS_LIVE -> Triple(
            fixture.matchMinute?.let { "Canlı · $it" } ?: "Canlı",
            StatusLiveGreen.copy(alpha = 0.16f),
            StatusLiveGreen
        )
        FixtureEntity.STATUS_FINISHED -> Triple(
            "Oynandı",
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant
        )
        FixtureEntity.STATUS_POSTPONED -> Triple(
            "Ertelendi",
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer
        )
        else -> Triple(
            "Başlamadı",
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
            MaterialTheme.colorScheme.onPrimaryContainer
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            // Üst Satır: Türkiye Tarihi/Saati + Durum Etiketi
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = dateTimeTr,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    color = statusBg,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusText,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
            Spacer(modifier = Modifier.height(12.dp))

            // Maç Satırı: Ev Sahibi - Skor/Saat - Deplasman
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Ev Sahibi
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = fixture.homeTeamName,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.End,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    TeamBadge(
                        teamName = fixture.homeTeamName,
                        logoUrl = fixture.homeTeamLogoUrl,
                        size = 32.dp
                    )
                }

                // Orta Skor Kutusu
                val scoreText = if (
                    (fixture.status == FixtureEntity.STATUS_FINISHED || fixture.status == FixtureEntity.STATUS_LIVE) &&
                    fixture.homeScore != null && fixture.awayScore != null
                ) {
                    "${fixture.homeScore} - ${fixture.awayScore}"
                } else {
                    DateTimeUtils.formatMatchTimeOnlyTr(fixture.kickoffEpochMs, fixture.kickoffUtc)
                }

                val scoreBg = when (fixture.status) {
                    FixtureEntity.STATUS_LIVE -> StatusLiveGreen
                    FixtureEntity.STATUS_FINISHED -> MaterialTheme.colorScheme.secondaryContainer
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }
                val scoreColor = when (fixture.status) {
                    FixtureEntity.STATUS_LIVE -> Color.White
                    FixtureEntity.STATUS_FINISHED -> MaterialTheme.colorScheme.onSecondaryContainer
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }

                Box(
                    modifier = Modifier
                        .padding(horizontal = 10.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(scoreBg)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = scoreText,
                        style = MaterialTheme.typography.titleSmall,
                        color = scoreColor,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }

                // Deplasman
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start
                ) {
                    TeamBadge(
                        teamName = fixture.awayTeamName,
                        logoUrl = fixture.awayTeamLogoUrl,
                        size = 32.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = fixture.awayTeamName,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Start,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
