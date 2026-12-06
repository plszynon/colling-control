package com.collingstudio.control.core.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.collingstudio.control.core.ui.components.BottomItem
import com.collingstudio.control.core.ui.components.ColBottomBar
import com.collingstudio.control.core.ui.components.Glyph
import com.collingstudio.control.core.ui.theme.col
import com.collingstudio.control.feature.apps.AppsScreen
import com.collingstudio.control.feature.battery.BatteryScreen
import com.collingstudio.control.feature.dashboard.HomeScreen
import com.collingstudio.control.feature.diagnostics.DiagnosticsScreen
import com.collingstudio.control.feature.monitor.MonitorScreen
import com.collingstudio.control.feature.settings.SettingsScreen
import com.collingstudio.control.feature.storage.StorageScreen

object Routes {
    const val HOME = "home"
    const val MONITOR = "monitor"
    const val BATTERY = "battery"
    const val STORAGE = "storage"
    const val SETTINGS = "settings"
    const val DIAGNOSTICS = "diagnostics"
    const val APPS = "apps"
}

private val bottomItems = listOf(
    BottomItem(Routes.HOME, "Home", Glyph.HOME),
    BottomItem(Routes.MONITOR, "Monitor", Glyph.MONITOR),
    BottomItem(Routes.BATTERY, "Battery", Glyph.BATTERY),
    BottomItem(Routes.STORAGE, "Storage", Glyph.STORAGE),
    BottomItem(Routes.SETTINGS, "Settings", Glyph.SETTINGS),
)

private fun NavHostController.goTo(route: String) {
    if (bottomItems.any { it.route == route }) {
        navigate(route) {
            popUpTo(graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    } else {
        navigate(route) { launchSingleTop = true }
    }
}

@Composable
fun ColApp() {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val showBar = bottomItems.any { it.route == route }

    Scaffold(
        containerColor = col.background,
        bottomBar = {
            AnimatedVisibility(
                visible = showBar,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut(),
            ) { ColBottomBar(bottomItems, route) { nav.goTo(it) } }
        },
    ) { inner ->
        NavHost(
            navController = nav,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(inner),
            enterTransition = { fadeIn(tween(240)) + slideInVertically(tween(240)) { it / 24 } },
            exitTransition = { fadeOut(tween(120)) },
            popEnterTransition = { fadeIn(tween(240)) },
            popExitTransition = { fadeOut(tween(120)) + slideOutVertically(tween(200)) { it / 24 } },
        ) {
            composable(Routes.HOME) { HomeScreen(onOpen = { nav.goTo(it) }) }
            composable(Routes.MONITOR) { MonitorScreen() }
            composable(Routes.BATTERY) { BatteryScreen() }
            composable(Routes.STORAGE) { StorageScreen() }
            composable(Routes.SETTINGS) { SettingsScreen() }
            composable(Routes.DIAGNOSTICS) { DiagnosticsScreen(onBack = { nav.popBackStack() }) }
            composable(Routes.APPS) { AppsScreen(onBack = { nav.popBackStack() }) }
        }
    }
}
