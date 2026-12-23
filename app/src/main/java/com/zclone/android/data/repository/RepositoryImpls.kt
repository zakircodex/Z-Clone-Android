package com.zclone.android.data.repository

import android.content.Intent
import android.graphics.Bitmap
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.zclone.android.core.database.CopyNameDao
import com.zclone.android.core.database.CopyNameEntity
import com.zclone.android.core.database.SelectedAppDao
import com.zclone.android.core.database.SelectedAppEntity
import com.zclone.android.device.apps.AppsGateway
import com.zclone.android.device.profile.ProfileGateway
import com.zclone.android.domain.model.AppActionResult
import com.zclone.android.domain.model.DeviceFacts
import com.zclone.android.domain.model.ManagedApp
import com.zclone.android.domain.model.ProfileType
import com.zclone.android.domain.model.ThemeMode
import com.zclone.android.domain.repository.AppsRepository
import com.zclone.android.domain.repository.CopyNamesRepository
import com.zclone.android.domain.repository.SelectedAppsRepository
import com.zclone.android.domain.repository.SettingsRepository
import com.zclone.android.domain.repository.WorkProfileRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.withContext

@Singleton
class WorkProfileRepositoryImpl @Inject constructor(
    private val gateway: ProfileGateway,
) : WorkProfileRepository {
    private val manualRefresh = MutableSharedFlow<Unit>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )

    override fun observeFacts(): Flow<DeviceFacts> =
        merge(gateway.changes(), manualRefresh)
            .map { gateway.readFacts() }
            .distinctUntilChanged()
            .flowOn(Dispatchers.IO)

    override fun refresh() {
        manualRefresh.tryEmit(Unit)
    }

    override fun setupIntent(): Intent = gateway.provisioningIntent()
}

@Singleton
class AppsRepositoryImpl @Inject constructor(
    private val gateway: AppsGateway,
    private val profiles: ProfileGateway,
) : AppsRepository {
    override fun observeApps(): Flow<List<ManagedApp>> =
        profiles.changes().map { gateway.loadApps() }.distinctUntilChanged().flowOn(Dispatchers.IO)

    override suspend fun loadIcon(packageName: String): Bitmap? =
        withContext(Dispatchers.IO) { gateway.loadIcon(packageName) }

    override fun open(packageName: String, profile: ProfileType): AppActionResult =
        gateway.open(packageName, profile)

    override fun addToWork(packageName: String): AppActionResult = gateway.addToWork(packageName)
}

@Singleton
class SelectedAppsRepositoryImpl @Inject constructor(
    private val dao: SelectedAppDao,
) : SelectedAppsRepository {
    override val selectedPackages: Flow<Set<String>> = dao.observePackageNames().map { it.toSet() }

    override suspend fun setSelected(packageName: String, selected: Boolean) {
        if (selected) dao.insert(SelectedAppEntity(packageName)) else dao.delete(packageName)
    }

    override suspend fun clear() = dao.deleteAll()
}

@Singleton
class CopyNamesRepositoryImpl @Inject constructor(
    private val dao: CopyNameDao,
) : CopyNamesRepository {
    override val names: Flow<Map<Pair<String, ProfileType>, String>> = dao.observe().map { rows ->
        rows.mapNotNull { row ->
            val profile = ProfileType.entries.firstOrNull { it.name == row.profile }
            profile?.let { (row.packageName to it) to row.name }
        }.toMap()
    }

    override suspend fun rename(packageName: String, profile: ProfileType, name: String) {
        val clean = name.trim()
        if (clean.isEmpty()) {
            dao.delete(packageName, profile.name)
        } else {
            dao.save(CopyNameEntity(packageName, profile.name, clean))
        }
    }

    override suspend fun clear() = dao.deleteAll()
}

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : SettingsRepository {
    override val themeMode: Flow<ThemeMode> = dataStore.data.map { preferences ->
        ThemeMode.entries.firstOrNull { it.name == preferences[THEME] } ?: ThemeMode.SYSTEM
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[THEME] = mode.name }
    }

    private companion object {
        val THEME = stringPreferencesKey("theme_mode")
    }
}
