package com.zclone.android

import com.zclone.android.domain.model.DeviceFacts
import com.zclone.android.domain.model.ProfileState
import com.zclone.android.domain.usecase.EvaluateProfileStatusUseCase
import org.junit.Assert.assertEquals
import org.junit.Test

class ProfileStatusTest {
    private val ready = DeviceFacts(
        androidRelease = "15",
        apiLevel = 35,
        deviceName = "Test",
        supportsManagedUsers = true,
        supportsDeviceAdmin = true,
        setupScreenAvailable = true,
        setupAllowed = true,
        runningInsideWorkProfile = false,
        workProfileExists = false,
        workProfilePaused = false,
        connectedToWorkCopy = false,
    )

    private fun check(expected: ProfileState, facts: DeviceFacts) =
        assertEquals(expected, EvaluateProfileStatusUseCase()(facts).state)

    @Test fun supportedDeviceIsReady() = check(ProfileState.READY_TO_SET_UP, ready)

    @Test fun missingFeatureIsNotSupported() {
        check(ProfileState.NOT_SUPPORTED, ready.copy(supportsManagedUsers = false))
        check(ProfileState.NOT_SUPPORTED, ready.copy(supportsDeviceAdmin = false))
    }

    @Test fun refusedSetupIsBlocked() {
        check(ProfileState.SETUP_BLOCKED, ready.copy(setupAllowed = false))
        check(ProfileState.SETUP_BLOCKED, ready.copy(setupScreenAvailable = false))
    }

    @Test fun existingProfileWinsOverRefusedSetup() =
        check(ProfileState.ACTIVE, ready.copy(workProfileExists = true, setupAllowed = false))

    @Test fun pausedProfileIsPaused() =
        check(ProfileState.PAUSED, ready.copy(workProfileExists = true, workProfilePaused = true))

    @Test fun workCopyIsRecognised() =
        check(ProfileState.INSIDE_WORK_PROFILE, ready.copy(runningInsideWorkProfile = true))
}
