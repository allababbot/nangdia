package com.arisman.nangdia

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.arisman.nangdia.domain.model.MediaIdentity
import com.arisman.nangdia.presentation.calendar.CalendarScreen
import com.arisman.nangdia.presentation.detail.MediaDetailScreen
import com.arisman.nangdia.presentation.detail.MediaSeasonsScreen
import com.arisman.nangdia.presentation.detail.PersonDetailScreen
import com.arisman.nangdia.presentation.home.HomeScreen
import com.arisman.nangdia.presentation.lists.ListsScreen
import com.arisman.nangdia.presentation.search.AdvancedSearchScreen
import com.arisman.nangdia.presentation.search.SearchScreen
import com.arisman.nangdia.presentation.settings.SettingsScreen
import com.arisman.nangdia.presentation.watchlist.WatchlistScreen
import com.arisman.nangdia.ui.theme.LocalCompactLayout
import com.arisman.nangdia.ui.theme.PilemTheme
import com.arisman.nangdia.ui.theme.ThemeSettings
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var themeSettings: ThemeSettings

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CompositionLocalProvider(LocalCompactLayout provides themeSettings.isCompactLayout) {
                PilemTheme(darkTheme = themeSettings.isDarkMode) {
                    val navController = rememberNavController()
                    val navBackStackEntry by navController.currentBackStackEntryAsState()
                    val currentDestination = navBackStackEntry?.destination

                    Scaffold(
                        containerColor = MaterialTheme.colorScheme.background,
                        bottomBar = {
                            val showBottomBar = currentDestination?.route in BOTTOM_BAR_ROUTES
                            if (showBottomBar) {
                                NavigationBar(
                                    modifier = Modifier.height(60.dp),
                                    containerColor = MaterialTheme.colorScheme.surface
                                ) {
                                    BottomNavItem("home", Icons.Filled.Home, Icons.Outlined.Home, navController)
                                    BottomNavItem("search", Icons.Filled.Search, Icons.Filled.Search, navController)
                                    BottomNavItem("lists", Icons.Filled.Explore, Icons.Outlined.Explore, navController)
                                    BottomNavItem("calendar", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth, navController)
                                    BottomNavItem("watchlist", Icons.Filled.Favorite, Icons.Outlined.Favorite, navController)
                                }
                            }
                        }
                    ) { innerPadding ->
                        Surface(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(bottom = innerPadding.calculateBottomPadding()),
                            color = MaterialTheme.colorScheme.background
                        ) {
                            NavHost(
                                navController = navController,
                                startDestination = "home",
                                enterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(300)) + fadeIn(tween(300)) },
                                exitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(300)) + fadeOut(tween(300)) },
                                popEnterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(300)) + fadeIn(tween(300)) },
                                popExitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(300)) + fadeOut(tween(300)) }
                            ) {
                                composable("home") {
                                    HomeScreen(
                                        onNavigateToDetail = { media ->
                                            navController.navigate(MediaIdentity.forResult(media).toRoute())
                                        },
                                        onNavigateToSettings = {
                                            navController.navigate("settings")
                                        }
                                    )
                                }
                                composable("lists") {
                                    ListsScreen(
                                        onNavigateToDetail = { media ->
                                            navController.navigate(MediaIdentity.forResult(media).toRoute())
                                        }
                                    )
                                }
                                composable("search") {
                                    SearchScreen(
                                        onNavigateToDetail = { media ->
                                            navController.navigate(MediaIdentity.forResult(media).toRoute())
                                        },
                                        onNavigateToAdvancedSearch = {
                                            navController.navigate("advanced_search")
                                        }
                                    )
                                }
                                composable("advanced_search") {
                                    AdvancedSearchScreen(
                                        onNavigateBack = { navController.popBackStack() },
                                        onNavigateToDetail = { media ->
                                            navController.navigate(MediaIdentity.forResult(media).toRoute())
                                        }
                                    )
                                }
                                composable("watchlist") {
                                    WatchlistScreen(
                                        onNavigateToDetail = { mediaId, mediaType, provider ->
                                            navController.navigate("detail/$mediaId/$mediaType/$provider")
                                        }
                                    )
                                }
                                composable("calendar") {
                                    CalendarScreen(
                                        onNavigateBack = { navController.popBackStack() },
                                        onNavigateToDetail = { media ->
                                            navController.navigate(MediaIdentity.forResult(media).toRoute())
                                        }
                                    )
                                }
                                composable(
                                    route = "detail/{mediaId}/{mediaType}/{provider}",
                                    arguments = listOf(
                                        navArgument("mediaId") { type = NavType.StringType },
                                        navArgument("mediaType") { type = NavType.StringType },
                                        navArgument("provider") { type = NavType.StringType }
                                    )
                                ) {
                                    MediaDetailScreen(
                                        onNavigateToDetail = { id, type, provider ->
                                            navController.navigate(MediaIdentity.fromRouteArgs(id, type, provider).toRoute())
                                        },
                                        onNavigateToPerson = { personId ->
                                            navController.navigate("person/$personId")
                                        },
                                        onNavigateToSeasons = { id, type, provider ->
                                            navController.navigate(MediaIdentity.fromRouteArgs(id, type, provider).toSeasonsRoute())
                                        },
                                        onNavigateBack = { navController.popBackStack() }
                                    )
                                }
                                composable(
                                    route = "person/{personId}",
                                    arguments = listOf(
                                        navArgument("personId") { type = NavType.IntType }
                                    )
                                ) {
                                    PersonDetailScreen(
                                        onNavigateToDetail = { id, type, provider ->
                                            navController.navigate(MediaIdentity.fromRouteArgs(id, type, provider).toRoute())
                                        },
                                        onNavigateBack = { navController.popBackStack() }
                                    )
                                }
                                composable(
                                    route = "media_seasons/{mediaId}/{mediaType}/{provider}",
                                    arguments = listOf(
                                        navArgument("mediaId") { type = NavType.StringType },
                                        navArgument("mediaType") { type = NavType.StringType },
                                        navArgument("provider") { type = NavType.StringType }
                                    )
                                ) {
                                    MediaSeasonsScreen(
                                        onNavigateBack = { navController.popBackStack() }
                                    )
                                }
                                composable("settings") {
                                    SettingsScreen(
                                        onNavigateBack = { navController.popBackStack() }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RowScope.BottomNavItem(
    route: String,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    navController: NavHostController
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val selected = currentDestination?.hierarchy?.any { it.route == route } == true

    NavigationBarItem(
        selected = selected,
        onClick = {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        },
        icon = {
            Icon(
                imageVector = if (selected) selectedIcon else unselectedIcon,
                contentDescription = null,
                modifier = Modifier.size(if (selected) 28.dp else 24.dp)
            )
        },
        label = null,
        alwaysShowLabel = false,
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = MaterialTheme.colorScheme.primary,
            selectedTextColor = MaterialTheme.colorScheme.onSurface,
            indicatorColor = Color.Transparent,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    )
}

private val BOTTOM_BAR_ROUTES = listOf("home", "search", "watchlist", "calendar", "lists")
