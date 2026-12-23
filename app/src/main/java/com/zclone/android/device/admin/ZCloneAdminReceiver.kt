package com.zclone.android.device.admin

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent

class ZCloneAdminReceiver : DeviceAdminReceiver() {
    override fun onProfileProvisioningComplete(context: Context, intent: Intent) {
        WorkProfileFinalizer.finish(context)
    }
}
