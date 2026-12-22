package com.superlig.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FormatListNumbered
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.superlig.app.ui.theme.SuperLigGold
import com.superlig.app.ui.theme.SuperLigNavy
import com.superlig.app.ui.theme.SuperLigRed
import com.superlig.app.ui.theme.ZoneEuropeBlue

/**
 * Ana ekrandaki modüler menü kartlarını tanımlar.
 * Yeni bir özellik (ör. Asist Krallığı, Canlı Skorlar) eklemek için
 * bu enum'a tek bir öğe ekleyip NavGraph'a hedef ekranı bağlamak yeterlidir.
 */
enum class HomeMenuItem(
    val route: AppRoute,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accentColor: Color
) {
    TEAMS(
        route = AppRoute.Teams,
        title = "Takımlar",
        subtitle = "18 Süper Lig kulübü",
        icon = Icons.Rounded.Groups,
        accentColor = SuperLigRed
    ),
    FIXTURES(
        route = AppRoute.Fixtures,
        title = "Fikstür",
        subtitle = "Haftalık maç programı",
        icon = Icons.Rounded.CalendarMonth,
        accentColor = ZoneEuropeBlue
    ),
    STANDINGS(
        route = AppRoute.Standings,
        title = "Puan Durumu",
        subtitle = "Güncel lig tablosu",
        icon = Icons.Rounded.FormatListNumbered,
        accentColor = SuperLigNavy
    ),
    TOP_SCORERS(
        route = AppRoute.TopScorers,
        title = "Gol Krallığı",
        subtitle = "En golcü 10 oyuncu",
        icon = Icons.Rounded.EmojiEvents,
        accentColor = SuperLigGold
    )
}
