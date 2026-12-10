package com.wyshcare.mobile.feature.dashboard

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

const val DASHBOARD_ROUTE = "dashboard"

fun NavGraphBuilder.dashboardScreen(onManageDevices: () -> Unit) {
    composable(DASHBOARD_ROUTE) {
        DashboardRoute(onManageDevices = onManageDevices)
    }
}
