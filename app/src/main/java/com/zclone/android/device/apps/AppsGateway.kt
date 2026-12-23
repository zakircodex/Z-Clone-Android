package com.zclone.android.device.apps

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherActivityInfo
import android.content.pm.LauncherApps
import android.graphics.Bitmap
import android.os.Process
import android.os.UserHandle
import androidx.core.graphics.drawable.toBitmap
import com.zclone.android.device.profile.ProfileGateway
import com.zclone.android.domain.model.AppActionResult
import com.zclone.android.domain.model.ManagedApp
import com.zclone.android.domain.model.ProfileType
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** Lists and opens apps through LauncherApps, which covers both profiles. */
@Singleton
class AppsGateway @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val profiles: ProfileGateway,
) {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)

    fun loadApps(): List<ManagedApp> {
        val personal = labels(Process.myUserHandle())
        val work = profiles.workUser()?.let { labels(it) }.orEmpty()
        val twin = profiles.twinUser()?.let { labels(it) }.orEmpty()
        return mergeApps(personal, work, exclude = context.packageName, twin = twin)
    }

    fun loadIcon(packageName: String): Bitmap? {
        val activity = activities(packageName, Process.myUserHandle()).firstOrNull()
            ?: profiles.workUser()?.let { activities(packageName, it).firstOrNull() }
        return activity?.getIcon(0)?.toBitmap(ICON_SIZE, ICON_SIZE)
    }

    fun open(packageName: String, profile: ProfileType): AppActionResult {
        val user = when (profile) {
            ProfileType.PERSONAL -> Process.myUserHandle()
            ProfileType.WORK -> profiles.workUser() ?: return AppActionResult.NO_WORK_PROFILE
            ProfileType.TWIN -> profiles.twinUser() ?: return AppActionResult.APP_NOT_FOUND
        }
        if (profile == ProfileType.WORK && profiles.isPaused(user)) {
            return AppActionResult.WORK_PROFILE_PAUSED
        }
        val target = activities(packageName, user).firstOrNull() ?: return AppActionResult.APP_NOT_FOUND
        return attempt { launcherApps.startMainActivity(target.componentName, user, null, null) }
    }

    fun addToWork(packageName: String): AppActionResult {
        val user = profiles.workUser() ?: return AppActionResult.NO_WORK_PROFILE
        if (profiles.isPaused(user)) return AppActionResult.WORK_PROFILE_PAUSED
        if (activities(AddToWorkActivity.PLAY_STORE, user).isEmpty()) return AppActionResult.STORE_NOT_FOUND

        val intent = profiles.addToWorkIntent(packageName)
        if (intent != null) {
            return attempt { context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        }
        // Someone else manages this Work Profile, so only the store's first page can be opened.
        val result = open(AddToWorkActivity.PLAY_STORE, ProfileType.WORK)
        return if (result == AppActionResult.OPENED) AppActionResult.OPENED_STORE_HOME else result
    }

    private fun activities(packageName: String?, user: UserHandle): List<LauncherActivityInfo> =
        try {
            launcherApps.getActivityList(packageName, user)
        } catch (_: SecurityException) {
            emptyList()
        }

    private fun labels(user: UserHandle): Map<String, String> =
        activities(null, user).associate { it.componentName.packageName to it.label.toString() }

    private inline fun attempt(action: () -> Unit): AppActionResult =
        try {
            action()
            AppActionResult.OPENED
        } catch (_: ActivityNotFoundException) {
            AppActionResult.APP_NOT_FOUND
        } catch (_: SecurityException) {
            AppActionResult.BLOCKED_BY_ANDROID
        }

    private companion object {
        const val ICON_SIZE = 96
    }
}

/** Combines the profiles into one list, sorted by name. A twin only exists beside its original. */
fun mergeApps(
    personal: Map<String, String>,
    work: Map<String, String>,
    exclude: String,
    twin: Map<String, String> = emptyMap(),
): List<ManagedApp> =
    (personal.keys + work.keys)
        .filter { it != exclude }
        .map { name ->
            ManagedApp(
                packageName = name,
                label = personal[name] ?: work.getValue(name),
                inPersonal = name in personal,
                inWork = name in work,
                inTwin = name in twin,
            )
        }
        .sortedBy { it.label.lowercase() }
