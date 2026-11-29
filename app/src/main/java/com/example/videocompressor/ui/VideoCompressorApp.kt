package com.example.videocompressor.ui

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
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
import com.example.videocompressor.data.OutputFormat
import com.example.videocompressor.data.SettingsDataStore
import com.example.videocompressor.ui.screens.CompressScreen
import com.example.videocompressor.ui.screens.HomeScreen
import com.example.videocompressor.ui.screens.SettingsScreen
import com.example.videocompressor.ui.screens.VideoCompareScreen
import com.example.videocompressor.ui.screens.VideoInfoScreen
import com.example.videocompressor.ui.screens.VideoLibraryScreen
import com.example.videocompressor.ui.theme.Navy
import com.example.videocompressor.ui.theme.VideoCompressorTheme
import com.example.videocompressor.ui.viewmodel.CompressionViewModel
import com.example.videocompressor.ui.viewmodel.VideoLibraryViewModel
import kotlinx.coroutines.delay

private data class AppTab(
    val route: String,
    val label: Int,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

@Composable
fun VideoCompressorApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val settings = remember(context) { SettingsDataStore(context) }
    val languageState by settings.language.collectAsState(initial = null)
    val themeMode by settings.theme.collectAsState(initial = "system")
    val defaultPresetName by settings.defaultPreset.collectAsState(initial = CompressionPreset.BALANCED.name)
    val defaultFormatName by settings.defaultFormat.collectAsState(initial = OutputFormat.MP4.name)

    LaunchedEffect(languageState) {
        val targetLang = languageState ?: return@LaunchedEffect
        val targetLocales = if (targetLang == "system") {
            LocaleListCompat.getEmptyLocaleList()
        } else {
            LocaleListCompat.forLanguageTags(targetLang)
        }
        val currentLocales = AppCompatDelegate.getApplicationLocales()
        if (currentLocales.toLanguageTags() != targetLocales.toLanguageTags()) {
            AppCompatDelegate.setApplicationLocales(targetLocales)
        }
    }

    val isDark = when (themeMode) {
        "dark" -> true
        "light" -> false
        else -> androidx.compose.foundation.isSystemInDarkTheme()
    }
    VideoCompressorTheme(darkTheme = isDark) {
        var showBrandSplash by rememberSaveable { mutableStateOf(true) }
        LaunchedEffect(Unit) {
            delay(900)
            showBrandSplash = false
        }
        if (showBrandSplash) {
            BrandSplashScreen()
        } else {
            MainAppContent(
                settings = settings,
                defaultPresetName = defaultPresetName,
                defaultFormatName = defaultFormatName
            )
        }
    }
}

@Composable
private fun BrandSplashScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Navy)
            .statusBarsPadding()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(R.drawable.brand_mark),
            contentDescription = stringResource(R.string.app_name),
            modifier = Modifier.size(112.dp)
        )
        Text(
            text = stringResource(R.string.app_name),
            modifier = Modifier.padding(top = 20.dp),
            style = MaterialTheme.typography.headlineMedium,
            color = Color(0xFFFAF7F1),
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = stringResource(R.string.home_tagline),
            modifier = Modifier.padding(top = 7.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFFD4AD68)
        )
        CircularProgressIndicator(
            modifier = Modifier.padding(top = 30.dp).size(24.dp),
            strokeWidth = 2.dp,
            color = Color(0xFFD4AD68)
        )
    }
}

@Composable
private fun MainAppContent(
    settings: SettingsDataStore,
    defaultPresetName: String,
    defaultFormatName: String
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
                    VideoInfoScreen(
                        navController = navController,
                        video = video,
                        defaultPresetName = defaultPresetName,
                        defaultFormatName = defaultFormatName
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
