package com.example.videocompressor.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.videocompressor.ui.screens.CompressScreen
import com.example.videocompressor.ui.screens.HomeScreen
import com.example.videocompressor.ui.screens.SettingsScreen
import com.example.videocompressor.ui.theme.VideoCompressorTheme
import com.example.videocompressor.ui.viewmodel.CompressionViewModel

@Composable
fun VideoCompressorApp() {
    VideoCompressorTheme {
        val navController = rememberNavController()
        val vm: CompressionViewModel = viewModel()
        NavHost(navController = navController, startDestination = "home") {
            composable("home") { HomeScreen(navController, vm) }
            composable("videoinfo") {
                val v = vm.selected.value
                if (v != null) com.example.videocompressor.ui.screens.VideoInfoScreen(navController, v)
            }
            composable("settings") { SettingsScreen(navController) }
            composable("compress") { CompressScreen(navController, vm) }
        }
    }
}
