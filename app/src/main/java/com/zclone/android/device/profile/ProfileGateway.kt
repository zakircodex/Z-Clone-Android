package com.zclone.android.device.profile

import android.app.admin.DevicePolicyManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.os.UserHandle
import android.os.UserManager
import androidx.core.content.ContextCompat
import com.zclone.android.device.admin.WorkProfileFinalizer
import com.zclone.android.device.apps.AddToWorkActivity
import com.zclone.android.domain.model.DeviceFacts
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate

/** Reads Work Profile information through Android's public APIs. */
@Singleton
class ProfileGateway @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val userManager = context.getSystemService(UserManager::class.java)
    private val policyManager = context.getSystemService(DevicePolicyManager::class.java)

    private fun otherUsers(): List<UserHandle> =
        launcherApps.profiles.filter { it != Process.myUserHandle() }

    /**
     * Android 15 can say exactly which profile is the Work Profile. On older versions, the one
     * that contains Z-Clone is preferred, so that a phone maker's twin space is not mistaken for it.
     */
    fun workUser(): UserHandle? {
        val others = otherUsers()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            return others.firstOrNull {
                launcherApps.getLauncherUserInfo(it)?.userType == UserManager.USER_TYPE_PROFILE_MANAGED
            }
        }
        return others.firstOrNull { containsZClone(it) } ?: others.firstOrNull()
    }

    /** A copy space made by the phone, such as App Twin. Many phones hide it from other apps. */
    fun twinUser(): UserHandle? {
        val work = workUser()
        return otherUsers().firstOrNull { it != work }
    }

    private fun containsZClone(user: UserHandle): Boolean =
        try {
            launcherApps.getActivityList(context.packageName, user).isNotEmpty()
        } catch (_: SecurityException) {
            false
        }

    fun isPaused(user: UserHandle): Boolean = userManager.isQuietModeEnabled(user)

    fun readFacts(): DeviceFacts {
        val packages = context.packageManager
        val inside = isInsideWorkProfile()
        val work = if (inside) null else workUser()
        val action = DevicePolicyManager.ACTION_PROVISION_MANAGED_PROFILE
        return DeviceFacts(
            androidRelease = Build.VERSION.RELEASE,
            apiLevel = Build.VERSION.SDK_INT,
            deviceName = "${Build.MANUFACTURER} ${Build.MODEL}",
            supportsManagedUsers = packages.hasSystemFeature(PackageManager.FEATURE_MANAGED_USERS),
            supportsDeviceAdmin = packages.hasSystemFeature(PackageManager.FEATURE_DEVICE_ADMIN),
            setupScreenAvailable = provisioningIntent().resolveActivity(packages) != null,
            setupAllowed = policyManager.isProvisioningAllowed(action),
            runningInsideWorkProfile = inside,
            workProfileExists = work != null,
            workProfilePaused = work != null && isPaused(work),
            connectedToWorkCopy = work != null && addToWorkIntent("") != null,
        )
    }

    /** Opens Android's own setup flow, where the user reads the terms and decides. */
    fun provisioningIntent(): Intent =
        Intent(DevicePolicyManager.ACTION_PROVISION_MANAGED_PROFILE).putExtra(
            DevicePolicyManager.EXTRA_PROVISIONING_DEVICE_ADMIN_COMPONENT_NAME,
            WorkProfileFinalizer.adminComponent(context),
        )

    /**
     * An intent that reaches the work copy of Z-Clone, or null when Z-Clone does not manage
     * the Work Profile. Android lists its cross-profile forwarder under the "android" package.
     */
    fun addToWorkIntent(packageName: String): Intent? {
        val intent = Intent(AddToWorkActivity.ACTION)
            .addCategory(Intent.CATEGORY_DEFAULT)
            .putExtra(AddToWorkActivity.EXTRA_PACKAGE, packageName)
        val forwarder = context.packageManager
            .queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)
            .firstOrNull { it.activityInfo.packageName == "android" }
            ?: return null
        return intent.setClassName(forwarder.activityInfo.packageName, forwarder.activityInfo.name)
    }

    fun changes(): Flow<Unit> = callbackFlow {
        val callback = object : LauncherApps.Callback() {
            override fun onPackageAdded(packageName: String, user: UserHandle) { trySend(Unit) }
            override fun onPackageRemoved(packageName: String, user: UserHandle) { trySend(Unit) }
            override fun onPackageChanged(packageName: String, user: UserHandle) { trySend(Unit) }
            override fun onPackagesAvailable(names: Array<out String>, user: UserHandle, replacing: Boolean) {
                trySend(Unit)
            }
            override fun onPackagesUnavailable(names: Array<out String>, user: UserHandle, replacing: Boolean) {
                trySend(Unit)
            }
        }
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) { trySend(Unit) }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_MANAGED_PROFILE_ADDED)
            addAction(Intent.ACTION_MANAGED_PROFILE_REMOVED)
            addAction(Intent.ACTION_MANAGED_PROFILE_AVAILABLE)
            addAction(Intent.ACTION_MANAGED_PROFILE_UNAVAILABLE)
            addAction(Intent.ACTION_MANAGED_PROFILE_UNLOCKED)
        }
        launcherApps.registerCallback(callback, Handler(Looper.getMainLooper()))
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        trySend(Unit)
        awaitClose {
            launcherApps.unregisterCallback(callback)
            context.unregisterReceiver(receiver)
        }
    }.conflate()

    /** Before Android 11 only the administrator can tell, which covers profiles made by Z-Clone. */
    private fun isInsideWorkProfile(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            userManager.isManagedProfile
        } else {
            policyManager.isProfileOwnerApp(context.packageName)
        }
}
