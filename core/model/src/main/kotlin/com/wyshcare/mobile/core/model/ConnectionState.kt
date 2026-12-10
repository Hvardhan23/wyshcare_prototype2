package com.wyshcare.mobile.core.model

/** Connection state between the app and a watch. */
sealed interface ConnectionState {
    data object Disconnected : ConnectionState
    data class Connecting(val deviceId: String) : ConnectionState
    data class Connected(val deviceId: String) : ConnectionState
}
