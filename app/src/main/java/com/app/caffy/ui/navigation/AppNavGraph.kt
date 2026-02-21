package com.app.caffy.ui.navigation

import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.app.caffy.ui.home.DashboardScreen
import com.app.caffy.ui.settings.SettingsScreen
import kotlinx.serialization.Serializable

@Serializable
sealed interface Destinations : NavKey {
    @Serializable
    data object Dashboard : Destinations

    @Serializable
    data object Settings : Destinations
}

@Composable
fun AppNavGraph(
    windowSizeClass: WindowSizeClass,
    modifier: Modifier = Modifier
) {
    val backStack = rememberNavBackStack(Destinations.Dashboard)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        modifier = modifier,
        entryProvider = entryProvider {
            entry<Destinations.Dashboard> {
                DashboardScreen(
                    windowSizeClass = windowSizeClass,
                    onNavigateToSettings = {
                        backStack.add(Destinations.Settings)
                    }
                )
            }
            entry<Destinations.Settings> {
                SettingsScreen(
                    onBack = { backStack.removeLastOrNull() }
                )
            }
        }
    )
}
