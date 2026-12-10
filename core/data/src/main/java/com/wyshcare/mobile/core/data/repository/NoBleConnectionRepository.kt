package com.wyshcare.mobile.core.data.repository

import com.wyshcare.mobile.core.domain.repository.ConnectionRepository
import com.wyshcare.mobile.core.model.ConnectionState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

/**
 * Phase 1 placeholder: BLE communication is not implemented yet, so the app is always
 * disconnected. Replaced by a core:ble-backed implementation in Phase 2.
 */
internal class NoBleConnectionRepository @Inject constructor() : ConnectionRepository {
    override val connectionState: Flow<ConnectionState> = flowOf(ConnectionState.Disconnected)
}
