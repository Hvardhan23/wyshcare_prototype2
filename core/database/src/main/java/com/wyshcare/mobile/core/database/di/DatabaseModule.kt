package com.wyshcare.mobile.core.database.di

import android.content.Context
import androidx.room.Room
import com.wyshcare.mobile.core.database.WyshCareDatabase
import com.wyshcare.mobile.core.database.dao.DeviceDao
import com.wyshcare.mobile.core.database.dao.VitalReadingDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): WyshCareDatabase =
        Room.databaseBuilder(context, WyshCareDatabase::class.java, WyshCareDatabase.NAME).build()

    @Provides
    fun provideVitalReadingDao(db: WyshCareDatabase): VitalReadingDao = db.vitalReadingDao()

    @Provides
    fun provideDeviceDao(db: WyshCareDatabase): DeviceDao = db.deviceDao()
}
