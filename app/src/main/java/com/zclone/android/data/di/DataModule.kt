package com.zclone.android.data.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import com.zclone.android.core.database.SelectedAppDao
import com.zclone.android.core.database.ZCloneDatabase
import com.zclone.android.data.repository.AppsRepositoryImpl
import com.zclone.android.data.repository.SelectedAppsRepositoryImpl
import com.zclone.android.data.repository.SettingsRepositoryImpl
import com.zclone.android.data.repository.WorkProfileRepositoryImpl
import com.zclone.android.domain.repository.AppsRepository
import com.zclone.android.domain.repository.SelectedAppsRepository
import com.zclone.android.domain.repository.SettingsRepository
import com.zclone.android.domain.repository.WorkProfileRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface RepositoryModule {
    @Binds fun workProfile(impl: WorkProfileRepositoryImpl): WorkProfileRepository
    @Binds fun apps(impl: AppsRepositoryImpl): AppsRepository
    @Binds fun selectedApps(impl: SelectedAppsRepositoryImpl): SelectedAppsRepository
    @Binds fun settings(impl: SettingsRepositoryImpl): SettingsRepository
}

@Module
@InstallIn(SingletonComponent::class)
object StorageModule {
    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context): ZCloneDatabase =
        Room.databaseBuilder(context, ZCloneDatabase::class.java, "zclone.db").build()

    @Provides
    fun selectedAppDao(database: ZCloneDatabase): SelectedAppDao = database.selectedAppDao()

    @Provides
    @Singleton
    fun preferences(@ApplicationContext context: Context): DataStore<Preferences> =
        PreferenceDataStoreFactory.create { context.preferencesDataStoreFile("settings") }
}
