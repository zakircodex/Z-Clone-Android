package com.zclone.android.domain.model

data class ManagedApp(
    val packageName: String,
    val label: String,
    val inPersonal: Boolean,
    val inWork: Boolean,
)

enum class ProfileType { PERSONAL, WORK }

enum class AppActionResult {
    /** The app, or the exact Play Store page, was opened. */
    OPENED,

    /** Play Store was opened in the Work Profile, but the user must search for the app. */
    OPENED_STORE_HOME,
    NO_WORK_PROFILE,
    WORK_PROFILE_PAUSED,
    APP_NOT_FOUND,
    STORE_NOT_FOUND,
    BLOCKED_BY_ANDROID,
}
