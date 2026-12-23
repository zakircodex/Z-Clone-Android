package com.zclone.android.device.apps

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.core.net.toUri
import com.zclone.android.R

/** Opens the Play Store page of one app inside the Work Profile. The user taps Install. */
class AddToWorkActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val target = intent.getStringExtra(EXTRA_PACKAGE)
        if (target != null && isValidPackageName(target)) {
            val page = Intent(Intent.ACTION_VIEW, "market://details?id=$target".toUri())
                .setPackage(PLAY_STORE)
            try {
                startActivity(page)
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(this, R.string.result_store_not_found, Toast.LENGTH_LONG).show()
            }
        }
        finish()
    }

    companion object {
        const val ACTION = "com.zclone.android.action.ADD_TO_WORK"
        const val EXTRA_PACKAGE = "com.zclone.android.extra.PACKAGE"
        const val PLAY_STORE = "com.android.vending"
    }
}

private val packageNamePattern = Regex("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+")

fun isValidPackageName(name: String): Boolean = packageNamePattern.matches(name)
