package com.zclone.android.device.admin

import android.app.Activity
import android.os.Bundle

/** Entry point for Android's setup flow. It has no screen of its own. */
class ProvisioningActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WorkProfileFinalizer.finish(this)
        setResult(RESULT_OK)
        finish()
    }
}
