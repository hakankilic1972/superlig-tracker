package com.superlig.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.superlig.app.data.repository.SuperLigRepository
import com.superlig.app.ui.fixtures.FixturesScreen
import com.superlig.app.ui.fixtures.FixturesViewModel
import com.superlig.app.ui.home.HomeScreen
import com.superlig.app.ui.home.HomeViewModel
import com.superlig.app.ui.splash.SplashScreen
import com.superlig.app.ui.splash.SplashViewModel
import com.superlig.app.ui.standings.StandingsScreen
import com.superlig.app.ui.standings.StandingsViewModel
import com.superlig.app.ui.teams.TeamsScreen
import com.superlig.app.ui.teams.TeamsViewModel
import com.superlig.app.ui.topscorers.TopScorersScreen
import com.superlig.app.ui.topscorers.TopScorersViewModel

@Composable
fun SuperLigNavGraph(repository: SuperLigRepository) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppRoute.Splash.route
    ) {
        composable(AppRoute.Splash.route) {
            val vm: SplashViewModel = viewModel(factory = SplashViewModel.Factory(repository))
            SplashScreen(
                viewModel = vm,
                onNavigateToHome = {
                    navController.navigate(AppRoute.Home.route) {
                        popUpTo(AppRoute.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(AppRoute.Home.route) {
            val vm: HomeViewModel = viewModel(factory = HomeViewModel.Factory(repository))
            HomeScreen(
                viewModel = vm,
                onNavigate = { targetRoute ->
                    navController.navigate(targetRoute.route) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(AppRoute.Teams.route) {
            val vm: TeamsViewModel = viewModel(factory = TeamsViewModel.Factory(repository))
            TeamsScreen(
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(AppRoute.Fixtures.route) {
            val vm: FixturesViewModel = viewModel(factory = FixturesViewModel.Factory(repository))
            FixturesScreen(
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(AppRoute.Standings.route) {
            val vm: StandingsViewModel = viewModel(factory = StandingsViewModel.Factory(repository))
            StandingsScreen(
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(AppRoute.TopScorers.route) {
            val vm: TopScorersViewModel = viewModel(factory = TopScorersViewModel.Factory(repository))
            TopScorersScreen(
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
