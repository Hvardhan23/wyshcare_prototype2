package com.wyshcare.mobile.feature.history

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

const val HISTORY_ROUTE = "history"

fun NavGraphBuilder.historyScreen() {
    composable(HISTORY_ROUTE) { HistoryRoute() }
}
