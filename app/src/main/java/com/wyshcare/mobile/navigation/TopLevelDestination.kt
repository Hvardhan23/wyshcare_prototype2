package com.wyshcare.mobile.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.wyshcare.mobile.R
import com.wyshcare.mobile.core.designsystem.icon.WyshCareIcons
import com.wyshcare.mobile.feature.dashboard.DASHBOARD_ROUTE
import com.wyshcare.mobile.feature.devices.DEVICES_ROUTE
import com.wyshcare.mobile.feature.history.HISTORY_ROUTE
import com.wyshcare.mobile.feature.profile.PROFILE_ROUTE

/** Destinations shown in the bottom bar / navigation rail, in display order. */
enum class TopLevelDestination(
    val route: String,
    @StringRes val labelRes: Int,
    @DrawableRes val iconRes: Int,
) {
    HOME(DASHBOARD_ROUTE, R.string.nav_home, WyshCareIcons.Home),
    DEVICES(DEVICES_ROUTE, R.string.nav_devices, WyshCareIcons.Watch),
    HISTORY(HISTORY_ROUTE, R.string.nav_history, WyshCareIcons.History),
    PROFILE(PROFILE_ROUTE, R.string.nav_profile, WyshCareIcons.Person),
}
