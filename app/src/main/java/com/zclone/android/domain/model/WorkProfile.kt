package com.zclone.android.domain.model

/** Raw facts read from Android. The rules that interpret them live in the use case. */
data class DeviceFacts(
    val androidRelease: String,
    val apiLevel: Int,
    val deviceName: String,
    val supportsManagedUsers: Boolean,
    val supportsDeviceAdmin: Boolean,
    val setupScreenAvailable: Boolean,
    val setupAllowed: Boolean,
    val runningInsideWorkProfile: Boolean,
    val workProfileExists: Boolean,
    val workProfilePaused: Boolean,
    val connectedToWorkCopy: Boolean,
)

enum class ProfileState {
    /** The device lacks the features Work Profile needs. */
    NOT_SUPPORTED,

    /** The device supports Work Profile, but Android refuses a new one right now. */
    SETUP_BLOCKED,
    READY_TO_SET_UP,
    ACTIVE,
    PAUSED,

    /** This is the copy of Z-Clone inside the Work Profile. */
    INSIDE_WORK_PROFILE,
}

data class WorkProfileStatus(
    val facts: DeviceFacts,
    val state: ProfileState,
)
