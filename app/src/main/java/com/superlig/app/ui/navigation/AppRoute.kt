package com.superlig.app.ui.navigation

/**
 * Uygulama navigasyon rotaları.
 * İleride "Asist Krallığı", "Takım Detay", "Canlı Skorlar" gibi yeni ekranlar
 * eklemek için buraya yeni bir rota eklenmesi yeterlidir.
 */
enum class AppRoute(val route: String) {
    Splash("splash"),
    Home("home"),
    Teams("teams"),
    Fixtures("fixtures"),
    Standings("standings"),
    TopScorers("top_scorers")
}
