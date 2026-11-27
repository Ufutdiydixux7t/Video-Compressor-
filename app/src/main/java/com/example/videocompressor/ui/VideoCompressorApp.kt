package com.example.videocompressor.ui

import androidx.compose.foundation.layout.Modifier
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.videocompressor.R
import com.example.videocompressor.ui.screens.CompressScreen
import com.example.videocompressor.ui.screens.HomeScreen
import com.example.videocompressor.ui.screens.SettingsScreen
import com.example.videocompressor.ui.screens.VideoCompareScreen
import com.example.videocompressor.ui.screens.VideoInfoScreen
import com.example.videocompressor.ui.screens.VideoLibraryScreen
import com.example.videocompressor.ui.theme.VideoCompressorTheme
import com.example.videocompressor.ui.viewmodel.CompressionViewModel
import com.example.videocompressor.ui.viewmodel.VideoLibraryViewModel

private data class AppTab(
    val route: String,
    val label: Int,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

@Composable
fun VideoCompressorApp() {
    VideoCompressorTheme {
        val navController = rememberNavController()
        val compressionViewModel: CompressionViewModel = viewModel()
        val libraryViewModel: VideoLibraryViewModel = viewModel()
        val context = androidx.compose.ui.platform.LocalContext.current
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = backStackEntry?.destination
        val currentRoute = currentDestination?.route
        val tabs = listOf(
            AppTab("home", R.string.nav_home, Icons.Outlined.Home),
            AppTab("library", R.string.nav_library, Icons.Outlined.VideoLibrary),
            AppTab("settings", R.string.settings, Icons.Outlined.Settings)
        )
        val showBottomBar = currentRoute in setOf("home", "library", "settings")

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ) {
                        tabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(navController, tab.route) },
                                icon = { Icon(tab.icon, contentDescription = null) },
                                label = { Text(stringResource(tab.label)) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primary,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = "home",
                modifier = Modifier.padding(innerPadding)
            ) {
                composable("home") {
                    HomeScreen(navController, compressionViewModel)
                }
                composable("videoinfo") {
                    val video = compressionViewModel.selected.collectAsState().value
                    if (video != null) {
                        VideoInfoScreen(navController, video) { config ->
                            compressionViewModel.start(video, config, context.cacheDir)
                            navController.navigate("compress")
                        }
                    }
                }
                composable("compress") {
                    CompressScreen(navController, compressionViewModel)
                }
                composable("library") {
                    VideoLibraryScreen(navController, libraryViewModel)
                }
                composable("settings") {
                    SettingsScreen(navController)
                }
                composable(
                    route = "compare/{videoId}",
                    arguments = listOf(navArgument("videoId") { type = NavType.LongType })
                ) { entry ->
                    val videoId = entry.arguments?.getLong("videoId") ?: return@composable
                    VideoCompareScreen(navController, libraryViewModel, videoId)
                }
            }
        }
    }
}

private fun navigateToTab(navController: NavController, route: String) {
    navController.navigate(route) {
        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
