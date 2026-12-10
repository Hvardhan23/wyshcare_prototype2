package com.wyshcare.mobile.feature.devices

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

const val DEVICES_ROUTE = "devices"

fun NavGraphBuilder.devicesScreen() {
    composable(DEVICES_ROUTE) { DevicesRoute() }
}
