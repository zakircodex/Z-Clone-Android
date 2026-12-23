package com.zclone.android.domain.model

data class ManagedApp(
    val packageName: String,
    val label: String,
    val inPersonal: Boolean,
    val inWork: Boolean,
    /** In a copy made by the phone itself, such as App Twin, when Android lets Z-Clone see it. */
    val inTwin: Boolean = false,
) {
    val profiles: List<ProfileType>
        get() = buildList {
            if (inPersonal) add(ProfileType.PERSONAL)
            if (inWork) add(ProfileType.WORK)
            if (inTwin) add(ProfileType.TWIN)
        }
}

/** One icon on the home screen. */
data class AppCopy(
    val packageName: String,
    val label: String,
    val profile: ProfileType,
    /** The user's own name for this copy, or null. */
    val customName: String?,
)

enum class ProfileType { PERSONAL, WORK, TWIN }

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
