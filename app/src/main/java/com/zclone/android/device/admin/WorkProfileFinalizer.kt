package com.zclone.android.device.admin

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import com.zclone.android.R
import com.zclone.android.device.apps.AddToWorkActivity

/** Finishes setup inside the new Work Profile. Calling it more than once is safe. */
object WorkProfileFinalizer {
    fun adminComponent(context: Context) = ComponentName(context, ZCloneAdminReceiver::class.java)

    fun finish(context: Context): Boolean {
        val policy = context.getSystemService(DevicePolicyManager::class.java) ?: return false
        if (!policy.isProfileOwnerApp(context.packageName)) return false
        val admin = adminComponent(context)

        policy.setProfileName(admin, context.getString(R.string.work_profile_name))
        // The only link between the profiles: the personal copy may ask the work copy
        // to open an app's Play Store page.
        // This flag lets the work copy receive requests that the personal copy sends.
        policy.clearCrossProfileIntentFilters(admin)
        policy.addCrossProfileIntentFilter(
            admin,
            IntentFilter(AddToWorkActivity.ACTION).apply { addCategory(Intent.CATEGORY_DEFAULT) },
            DevicePolicyManager.FLAG_MANAGED_CAN_ACCESS_PARENT,
        )
        enablePlayStore(policy, admin)
        policy.setProfileEnabled(admin)
        return true
    }

    /** Some Android versions leave Play Store off in a new Work Profile. */
    private fun enablePlayStore(policy: DevicePolicyManager, admin: ComponentName) {
        try {
            policy.enableSystemApp(admin, AddToWorkActivity.PLAY_STORE)
        } catch (_: IllegalArgumentException) {
            // This device has no Play Store. The app explains that when it is needed.
        }
    }
}
