package com.wyshcare.mobile.core.domain.repository

import com.wyshcare.mobile.core.model.ConnectionState
import kotlinx.coroutines.flow.Flow

/** Live connection state with the watch. Backed by the BLE layer from Phase 2. */
interface ConnectionRepository {
    val connectionState: Flow<ConnectionState>
}
