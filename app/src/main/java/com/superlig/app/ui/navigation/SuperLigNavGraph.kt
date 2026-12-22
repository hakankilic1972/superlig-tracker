package com.superlig.app.ui.navigation

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.superlig.app.R
import com.superlig.app.data.repository.SuperLigRepository
import com.superlig.app.ui.adaptive.AdaptiveLayoutInfo
import com.superlig.app.ui.adaptive.AdaptiveNavigationType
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

private data class TopLevelDestination(
    val route: AppRoute,
    val label: String,
    val shortLabel: String,
    val icon: ImageVector
)

private val topLevelDestinations: List<TopLevelDestination> = buildList {
    add(
        TopLevelDestination(
            route = AppRoute.Home,
            label = "Ana Sayfa",
            shortLabel = "Ana Sayfa",
            icon = Icons.Rounded.Home
        )
    )
    HomeMenuItem.entries.forEach { item ->
        add(
            TopLevelDestination(
                route = item.route,
                label = item.title,
                shortLabel = when (item) {
                    HomeMenuItem.STANDINGS -> "Puan"
                    HomeMenuItem.TOP_SCORERS -> "Goller"
                    else -> item.title
                },
                icon = item.icon
            )
        )
    }
}

@Composable
fun SuperLigNavGraph(
    repository: SuperLigRepository,
    layoutInfo: AdaptiveLayoutInfo
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isSplash = currentRoute == null || currentRoute == AppRoute.Splash.route

    val navigateTopLevel: (AppRoute) -> Unit = { targetRoute ->
        if (currentRoute != targetRoute.route) {
            navController.navigate(targetRoute.route) {
                popUpTo(AppRoute.Home.route) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        when {
            isSplash || layoutInfo.navigationType == AdaptiveNavigationType.PHONE_STACK -> {
                SuperLigNavHost(
                    navController = navController,
                    repository = repository,
                    layoutInfo = layoutInfo,
                    onNavigateTopLevel = { targetRoute ->
                        navController.navigate(targetRoute.route) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            layoutInfo.navigationType == AdaptiveNavigationType.PERMANENT_DRAWER -> {
                PermanentNavigationDrawer(
                    drawerContent = {
                        PermanentDrawerSheet(
                            modifier = Modifier.width(248.dp),
                            drawerContainerColor = MaterialTheme.colorScheme.surface
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .statusBarsPadding()
                                    .navigationBarsPadding()
                                    .verticalScroll(rememberScrollState())
                                    .padding(vertical = 16.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.ic_super_lig_logo),
                                        contentDescription = "Türkiye Süper Ligi Logosu",
                                        modifier = Modifier.size(40.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "Süper Lig",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Lig Merkezi",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                                )
                                Spacer(modifier = Modifier.height(12.dp))

                                topLevelDestinations.forEach { destination ->
                                    val selected = currentRoute == destination.route.route
                                    NavigationDrawerItem(
                                        selected = selected,
                                        onClick = { navigateTopLevel(destination.route) },
                                        icon = {
                                            Icon(
                                                imageVector = destination.icon,
                                                contentDescription = destination.label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = destination.label,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                }
                            }
                        }
                    }
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        SuperLigNavHost(
                            navController = navController,
                            repository = repository,
                            layoutInfo = layoutInfo,
                            onNavigateTopLevel = navigateTopLevel
                        )
                    }
                }
            }

            else -> {
                Row(modifier = Modifier.fillMaxSize()) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .displayCutoutPadding()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxHeight()
                                .statusBarsPadding()
                                .navigationBarsPadding()
                                .verticalScroll(rememberScrollState())
                                .padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_super_lig_logo),
                                contentDescription = "Türkiye Süper Ligi Logosu",
                                modifier = Modifier
                                    .padding(bottom = 8.dp)
                                    .size(36.dp)
                            )

                            topLevelDestinations.forEach { destination ->
                                val selected = currentRoute == destination.route.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(destination.route) },
                                    icon = {
                                        Icon(
                                            imageVector = destination.icon,
                                            contentDescription = destination.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = destination.shortLabel,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                )
                            }
                        }
                    }

                    VerticalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                    )

                    Box(modifier = Modifier.weight(1f)) {
                        SuperLigNavHost(
                            navController = navController,
                            repository = repository,
                            layoutInfo = layoutInfo,
                            onNavigateTopLevel = navigateTopLevel
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SuperLigNavHost(
    navController: NavHostController,
    repository: SuperLigRepository,
    layoutInfo: AdaptiveLayoutInfo,
    onNavigateTopLevel: (AppRoute) -> Unit
) {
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
                layoutInfo = layoutInfo,
                onNavigate = onNavigateTopLevel
            )
        }

        composable(AppRoute.Teams.route) {
            val vm: TeamsViewModel = viewModel(factory = TeamsViewModel.Factory(repository))
            TeamsScreen(
                viewModel = vm,
                layoutInfo = layoutInfo,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(AppRoute.Fixtures.route) {
            val vm: FixturesViewModel = viewModel(factory = FixturesViewModel.Factory(repository))
            FixturesScreen(
                viewModel = vm,
                layoutInfo = layoutInfo,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(AppRoute.Standings.route) {
            val vm: StandingsViewModel = viewModel(factory = StandingsViewModel.Factory(repository))
            StandingsScreen(
                viewModel = vm,
                layoutInfo = layoutInfo,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(AppRoute.TopScorers.route) {
            val vm: TopScorersViewModel = viewModel(factory = TopScorersViewModel.Factory(repository))
            TopScorersScreen(
                viewModel = vm,
                layoutInfo = layoutInfo,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
