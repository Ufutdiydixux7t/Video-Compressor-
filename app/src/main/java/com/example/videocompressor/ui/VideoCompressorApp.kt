package com.example.videocompressor.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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
import com.example.videocompressor.data.CompressionPreset
import com.example.videocompressor.data.CompressionSpeed
import com.example.videocompressor.data.OutputFormat
import com.example.videocompressor.data.SettingsDataStore
import com.example.videocompressor.ui.screens.CompressScreen
import com.example.videocompressor.ui.screens.HomeScreen
import com.example.videocompressor.ui.screens.SettingsScreen
import com.example.videocompressor.ui.screens.VideoCompareScreen
import com.example.videocompressor.ui.screens.VideoInfoScreen
import com.example.videocompressor.ui.screens.VideoLibraryScreen
import com.example.videocompressor.ui.screens.FirstRunWelcomeScreen
import com.example.videocompressor.ui.screens.StartupLoadingScreen
import com.example.videocompressor.ui.theme.Champagne
import com.example.videocompressor.ui.theme.Ivory
import com.example.videocompressor.ui.theme.Navy
import com.example.videocompressor.ui.theme.VideoCompressorTheme
import com.example.videocompressor.ui.viewmodel.CompressionViewModel
import com.example.videocompressor.ui.viewmodel.VideoLibraryViewModel
import kotlinx.coroutines.launch

private data class AppTab(
    val route: String,
    val label: Int,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

@Composable
fun VideoCompressorApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val settings = remember(context) { SettingsDataStore(context) }
    val themeMode by settings.theme.collectAsState(initial = "system")
    val defaultPresetName by settings.defaultPreset.collectAsState(initial = CompressionPreset.BALANCED.name)
    val defaultFormatName by settings.defaultFormat.collectAsState(initial = OutputFormat.MP4.name)
    val defaultSpeedName by settings.defaultSpeed.collectAsState(initial = CompressionSpeed.NORMAL.name)
    val welcomeShown: Boolean? by settings.welcomeShown.collectAsState(initial = null)
    val scope = rememberCoroutineScope()

    val isDark = when (themeMode) {
        "dark" -> true
        "light" -> false
        else -> androidx.compose.foundation.isSystemInDarkTheme()
    }
    VideoCompressorTheme(darkTheme = if (welcomeShown != true) false else isDark) {
        when (welcomeShown) {
            null -> StartupLoadingScreen()
            false -> FirstRunWelcomeScreen {
                scope.launch { settings.setWelcomeShown(true) }
            }
            true -> MainAppContent(
                settings = settings,
                defaultPresetName = defaultPresetName,
                defaultFormatName = defaultFormatName,
                defaultSpeedName = defaultSpeedName
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainAppContent(
    settings: SettingsDataStore,
    defaultPresetName: String,
    defaultFormatName: String,
    defaultSpeedName: String
) {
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

    val showBackButton = currentRoute !in setOf("home", "library", "settings")

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    androidx.compose.foundation.layout.Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(R.drawable.app_logo),
                            contentDescription = null,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Ivory,
                            modifier = Modifier.padding(start = 10.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Navy,
                    titleContentColor = Ivory
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Navy),
                navigationIcon = {
                    if (showBackButton) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = stringResource(R.string.back),
                                tint = Champagne,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (showBottomBar) {
                val pillShape = RoundedCornerShape(30.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    NavigationBar(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(elevation = 14.dp, shape = pillShape)
                            .clip(pillShape),
                        containerColor = Navy,
                        contentColor = Ivory,
                        windowInsets = WindowInsets(0, 0, 0, 0)
                    ) {
                        tabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(navController, tab.route) },
                                icon = {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .shadow(
                                                elevation = if (selected) 6.dp else 0.dp,
                                                shape = CircleShape,
                                                ambientColor = Champagne.copy(alpha = 0.30f),
                                                spotColor = Champagne.copy(alpha = 0.34f)
                                            )
                                            .background(
                                                color = if (selected) Color.White else Color.Transparent,
                                                shape = CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(tab.icon, contentDescription = null, modifier = Modifier.size(21.dp))
                                    }
                                },
                                label = { Text(stringResource(tab.label), style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Champagne,
                                    selectedTextColor = Champagne,
                                    indicatorColor = Color.Transparent,
                                    unselectedIconColor = Ivory.copy(alpha = 0.76f),
                                    unselectedTextColor = Ivory.copy(alpha = 0.76f)
                                )
                            )
                        }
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
                    VideoInfoScreen(
                        video = video,
                        defaultPresetName = defaultPresetName,
                        defaultFormatName = defaultFormatName,
                        defaultSpeedName = defaultSpeedName
                    ) { config ->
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
                SettingsScreen(settings)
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

private fun navigateToTab(navController: NavController, route: String) {
    navController.navigate(route) {
        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
