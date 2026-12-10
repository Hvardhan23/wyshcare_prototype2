package com.wyshcare.mobile.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.wyshcare.mobile.feature.dashboard.DASHBOARD_ROUTE
import com.wyshcare.mobile.feature.dashboard.dashboardScreen
import com.wyshcare.mobile.feature.devices.devicesScreen
import com.wyshcare.mobile.feature.history.historyScreen
import com.wyshcare.mobile.feature.profile.profileScreen
import com.wyshcare.mobile.navigation.TopLevelDestination

/**
 * App shell: adaptive navigation (bottom bar on phones, navigation rail on wider windows)
 * around the navigation host.
 */
@Composable
fun WyshCareApp(
    appVersion: String,
    navController: NavHostController = rememberNavController(),
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            TopLevelDestination.entries.forEach { destination ->
                val selected = currentDestination?.hierarchy?.any { it.route == destination.route } == true
                item(
                    selected = selected,
                    onClick = { navController.navigateToTopLevel(destination) },
                    icon = { Icon(painterResource(destination.iconRes), contentDescription = null) },
                    label = { Text(stringResource(destination.labelRes)) },
                    modifier = Modifier.testTag("nav_${destination.name}"),
                )
            }
        },
        navigationSuiteColors = NavigationSuiteDefaults.colors(
            navigationBarContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            navigationRailContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
        containerColor = MaterialTheme.colorScheme.background,
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            NavHost(
                navController = navController,
                startDestination = DASHBOARD_ROUTE,
                modifier = Modifier
                    .statusBarsPadding()
                    .displayCutoutPadding(),
            ) {
                dashboardScreen(onManageDevices = { navController.navigateToTopLevel(TopLevelDestination.DEVICES) })
                devicesScreen()
                historyScreen()
                profileScreen(appVersion = appVersion)
            }
        }
    }
}

/** Switches tabs keeping one back stack entry per tab and restoring each tab's state. */
internal fun NavHostController.navigateToTopLevel(destination: TopLevelDestination) {
    navigate(destination.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
