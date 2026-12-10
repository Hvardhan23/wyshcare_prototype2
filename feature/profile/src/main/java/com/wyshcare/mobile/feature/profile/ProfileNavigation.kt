package com.wyshcare.mobile.feature.profile

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

const val PROFILE_ROUTE = "profile"

/** @param appVersion shown in the About section; supplied by the app module. */
fun NavGraphBuilder.profileScreen(appVersion: String) {
    composable(PROFILE_ROUTE) { ProfileRoute(appVersion = appVersion) }
}
