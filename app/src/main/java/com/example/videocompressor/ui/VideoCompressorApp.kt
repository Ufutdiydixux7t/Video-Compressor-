package com.example.videocompressor.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.example.videocompressor.ui.theme.NavySoft
import com.example.videocompressor.ui.theme.Ivory
import com.example.videocompressor.ui.theme.Champagne
import com.example.videocompressor.ui.theme.VideoCompressorTheme
import com.example.videocompressor.ui.viewmodel.CompressionViewModel
import com.example.videocompressor.ui.viewmodel.VideoLibraryViewModel
import kotlinx.coroutines.delay
import androidx.compose.ui.graphics.drawscope.Stroke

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
    Box(modifier = Modifier.fillMaxSize().background(Ivory)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val topWave = Path().apply {
                moveTo(0f, 0f)
                lineTo(size.width, 0f)
                lineTo(size.width, size.height * 0.12f)
                cubicTo(size.width * 0.75f, size.height * 0.23f, size.width * 0.38f, size.height * 0.12f, 0f, size.height * 0.43f)
                close()
            }
            drawPath(topWave, Navy)

            val topShade = Path().apply {
                moveTo(0f, 0f)
                lineTo(size.width * 0.70f, 0f)
                cubicTo(size.width * 0.58f, size.height * 0.15f, size.width * 0.30f, size.height * 0.17f, 0f, size.height * 0.31f)
                close()
            }
            drawPath(topShade, NavySoft.copy(alpha = 0.78f))

            val topGoldEdge = Path().apply {
                moveTo(0f, size.height * 0.45f)
                cubicTo(size.width * 0.20f, size.height * 0.28f, size.width * 0.43f, size.height * 0.18f, size.width * 0.67f, size.height * 0.17f)
                cubicTo(size.width * 0.82f, size.height * 0.17f, size.width * 0.93f, size.height * 0.16f, size.width, size.height * 0.12f)
            }
            drawPath(topGoldEdge, Champagne, style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round))

            val bottomWave = Path().apply {
                moveTo(0f, size.height * 0.84f)
                cubicTo(size.width * 0.20f, size.height * 0.78f, size.width * 0.33f, size.height * 0.92f, size.width * 0.55f, size.height * 0.84f)
                cubicTo(size.width * 0.76f, size.height * 0.76f, size.width * 0.88f, size.height * 0.88f, size.width, size.height * 0.82f)
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }
            drawPath(bottomWave, Navy)

            val bottomShade = Path().apply {
                moveTo(0f, size.height * 0.91f)
                cubicTo(size.width * 0.24f, size.height * 0.85f, size.width * 0.40f, size.height * 0.98f, size.width * 0.62f, size.height * 0.90f)
                cubicTo(size.width * 0.80f, size.height * 0.84f, size.width * 0.91f, size.height * 0.94f, size.width, size.height * 0.90f)
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }
            drawPath(bottomShade, NavySoft.copy(alpha = 0.75f))

            val bottomGoldEdge = Path().apply {
                moveTo(0f, size.height * 0.84f)
                cubicTo(size.width * 0.20f, size.height * 0.78f, size.width * 0.33f, size.height * 0.92f, size.width * 0.55f, size.height * 0.84f)
                cubicTo(size.width * 0.76f, size.height * 0.76f, size.width * 0.88f, size.height * 0.88f, size.width, size.height * 0.82f)
            }
            drawPath(bottomGoldEdge, Champagne, style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round))
        }

        Column(
            modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(Modifier.size(width = 120.dp, height = 140.dp))
            Text(
                text = stringResource(R.string.app_name),
                modifier = Modifier.padding(horizontal = 28.dp),
                style = MaterialTheme.typography.displaySmall.copy(lineHeight = 43.sp),
                color = Navy,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.splash_tagline),
                modifier = Modifier.padding(top = 16.dp, start = 24.dp, end = 24.dp),
                style = MaterialTheme.typography.titleMedium,
                color = NavySoft,
                textAlign = TextAlign.Center
            )
        }

        Column(
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(34.dp),
                strokeWidth = 3.dp,
                color = Champagne
            )
            Text(
                text = stringResource(R.string.splash_loading),
                modifier = Modifier.padding(top = 9.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFFAF7F1)
            )
        }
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
