package com.wyshcare.mobile.core.data.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import com.wyshcare.mobile.core.data.repository.DataStoreUserPreferencesRepository
import com.wyshcare.mobile.core.data.repository.NoBleConnectionRepository
import com.wyshcare.mobile.core.data.repository.OfflineDeviceRepository
import com.wyshcare.mobile.core.data.repository.OfflineVitalReadingRepository
import com.wyshcare.mobile.core.domain.repository.ConnectionRepository
import com.wyshcare.mobile.core.domain.repository.DeviceRepository
import com.wyshcare.mobile.core.domain.repository.UserPreferencesRepository
import com.wyshcare.mobile.core.domain.repository.VitalReadingRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class DataModule {

    @Binds
    abstract fun bindVitalReadingRepository(impl: OfflineVitalReadingRepository): VitalReadingRepository

    @Binds
    abstract fun bindDeviceRepository(impl: OfflineDeviceRepository): DeviceRepository

    @Binds
    abstract fun bindConnectionRepository(impl: NoBleConnectionRepository): ConnectionRepository

    @Binds
    @Singleton
    abstract fun bindUserPreferencesRepository(impl: DataStoreUserPreferencesRepository): UserPreferencesRepository

    companion object {
        private const val USER_PREFERENCES_FILE = "user_preferences"

        /** Exactly one DataStore instance per file is allowed in a process, hence @Singleton. */
        @Provides
        @Singleton
        fun provideUserPreferencesDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
            PreferenceDataStoreFactory.create(
                produceFile = { context.preferencesDataStoreFile(USER_PREFERENCES_FILE) },
            )
    }
}
