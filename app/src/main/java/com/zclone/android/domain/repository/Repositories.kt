package com.zclone.android.domain.repository

import android.content.Intent
import android.graphics.Bitmap
import com.zclone.android.domain.model.AppActionResult
import com.zclone.android.domain.model.DeviceFacts
import com.zclone.android.domain.model.ManagedApp
import com.zclone.android.domain.model.ProfileType
import com.zclone.android.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow

interface WorkProfileRepository {
    /** Emits now, and again whenever Android reports a profile or app change. */
    fun observeFacts(): Flow<DeviceFacts>

    /** Forces a new reading, for example when the user returns to the app. */
    fun refresh()

    /** Android's own setup flow. The user reads the terms there and decides. */
    fun setupIntent(): Intent
}

interface AppsRepository {
    fun observeApps(): Flow<List<ManagedApp>>
    suspend fun loadIcon(packageName: String): Bitmap?
    fun open(packageName: String, profile: ProfileType): AppActionResult
    fun addToWork(packageName: String): AppActionResult
}

interface SelectedAppsRepository {
    val selectedPackages: Flow<Set<String>>
    suspend fun setSelected(packageName: String, selected: Boolean)
    suspend fun clear()
}

interface CopyNamesRepository {
    val names: Flow<Map<Pair<String, ProfileType>, String>>

    /** A blank name removes the custom name. */
    suspend fun rename(packageName: String, profile: ProfileType, name: String)
    suspend fun clear()
}

interface SettingsRepository {
    val themeMode: Flow<ThemeMode>
    suspend fun setThemeMode(mode: ThemeMode)
}
