package com.arisman.nangdia

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material3.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.arisman.nangdia.presentation.lists.ListsScreen
import com.arisman.nangdia.presentation.search.SearchScreen
import com.arisman.nangdia.presentation.search.AdvancedSearchScreen
import com.arisman.nangdia.presentation.home.HomeScreen
import com.arisman.nangdia.presentation.watchlist.WatchlistScreen
import com.arisman.nangdia.presentation.calendar.CalendarScreen
import com.arisman.nangdia.presentation.detail.MediaDetailScreen
import com.arisman.nangdia.presentation.detail.PersonDetailScreen
import com.arisman.nangdia.presentation.detail.MediaSeasonsScreen
import com.arisman.nangdia.presentation.settings.SettingsScreen
import com.arisman.nangdia.domain.model.MediaIdentity
import com.arisman.nangdia.domain.model.MediaSearchResult
import com.arisman.nangdia.ui.theme.PilemTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PilemTheme {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    bottomBar = {
                        val showBottomBar = currentDestination?.route in listOf("home", "search", "watchlist", "calendar", "lists")
                        if (showBottomBar) {
                            NavigationBar(
                                modifier = Modifier.height(60.dp),
                                containerColor = MaterialTheme.colorScheme.surface
                            ) {
                                NavigationBarItem(
                                    selected = currentDestination?.hierarchy?.any { it.route == "home" } == true,
                                    onClick = { navController.navigate("home") { popUpTo(navController.graph.findStartDestination().id) { saveState = true }; launchSingleTop = true; restoreState = true } },
                                    icon = {
                                        val selected = currentDestination?.hierarchy?.any { it.route == "home" } == true
                                        Icon(
                                            imageVector = if (selected) Icons.Filled.Home else Icons.Outlined.Home,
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
                                NavigationBarItem(
                                    selected = currentDestination?.hierarchy?.any { it.route == "search" } == true,
                                    onClick = { navController.navigate("search") { popUpTo(navController.graph.findStartDestination().id) { saveState = true }; launchSingleTop = true; restoreState = true } },
                                    icon = {
                                        val selected = currentDestination?.hierarchy?.any { it.route == "search" } == true
                                        Icon(
                                            imageVector = Icons.Filled.Search,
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
                                NavigationBarItem(
                                    selected = currentDestination?.hierarchy?.any { it.route == "lists" } == true,
                                    onClick = { navController.navigate("lists") { popUpTo(navController.graph.findStartDestination().id) { saveState = true }; launchSingleTop = true; restoreState = true } },
                                    icon = {
                                        val selected = currentDestination?.hierarchy?.any { it.route == "lists" } == true
                                        Icon(
                                            imageVector = if (selected) Icons.Filled.Explore else Icons.Outlined.Explore,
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
                                NavigationBarItem(
                                    selected = currentDestination?.hierarchy?.any { it.route == "calendar" } == true,
                                    onClick = { navController.navigate("calendar") { popUpTo(navController.graph.findStartDestination().id) { saveState = true }; launchSingleTop = true; restoreState = true } },
                                    icon = {
                                        val selected = currentDestination?.hierarchy?.any { it.route == "calendar" } == true
                                        Icon(
                                            imageVector = if (selected) Icons.Filled.CalendarMonth else Icons.Outlined.CalendarMonth,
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
                                NavigationBarItem(
                                    selected = currentDestination?.hierarchy?.any { it.route == "watchlist" } == true,
                                    onClick = { navController.navigate("watchlist") { popUpTo(navController.graph.findStartDestination().id) { saveState = true }; launchSingleTop = true; restoreState = true } },
                                    icon = {
                                        val selected = currentDestination?.hierarchy?.any { it.route == "watchlist" } == true
                                        Icon(
                                            imageVector = if (selected) Icons.Filled.Favorite else Icons.Outlined.Favorite,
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
