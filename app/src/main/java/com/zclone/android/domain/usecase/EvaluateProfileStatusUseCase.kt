package com.zclone.android.domain.usecase

import com.zclone.android.domain.model.DeviceFacts
import com.zclone.android.domain.model.ProfileState
import com.zclone.android.domain.model.WorkProfileStatus
import javax.inject.Inject

class EvaluateProfileStatusUseCase @Inject constructor() {
    operator fun invoke(facts: DeviceFacts): WorkProfileStatus {
        val state = when {
            facts.runningInsideWorkProfile -> ProfileState.INSIDE_WORK_PROFILE
            facts.workProfileExists && facts.workProfilePaused -> ProfileState.PAUSED
            facts.workProfileExists -> ProfileState.ACTIVE
            !facts.supportsManagedUsers || !facts.supportsDeviceAdmin -> ProfileState.NOT_SUPPORTED
            !facts.setupScreenAvailable || !facts.setupAllowed -> ProfileState.SETUP_BLOCKED
            else -> ProfileState.READY_TO_SET_UP
        }
        return WorkProfileStatus(facts, state)
    }
}
