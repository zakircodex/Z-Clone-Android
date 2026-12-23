package com.zclone.android.feature.workprofile

import android.app.Activity
import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.Button
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.zclone.android.R
import com.zclone.android.core.ui.InfoCard
import com.zclone.android.core.ui.LoadingBox
import com.zclone.android.core.ui.ScreenColumn
import com.zclone.android.core.ui.explanation
import com.zclone.android.core.ui.title
import com.zclone.android.domain.model.ProfileState
import com.zclone.android.domain.repository.WorkProfileRepository
import com.zclone.android.domain.usecase.ObserveProfileStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class WorkProfileViewModel @Inject constructor(
    observeStatus: ObserveProfileStatusUseCase,
    private val repository: WorkProfileRepository,
) : ViewModel() {
    val status = observeStatus().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun setupIntent() = repository.setupIntent()
    fun refresh() = repository.refresh()
}

@Composable
fun WorkProfileScreen(
    snackbar: SnackbarHostState,
    viewModel: WorkProfileViewModel = hiltViewModel(),
) {
    val current by viewModel.status.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val cancelled = stringResource(R.string.setup_not_finished)
    val unavailable = stringResource(R.string.setup_unavailable)
    val setup = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        viewModel.refresh()
        if (it.resultCode != Activity.RESULT_OK) scope.launch { snackbar.showSnackbar(cancelled) }
    }
    val status = current ?: return LoadingBox()
    val facts = status.facts

    ScreenColumn {
        InfoCard(stringResource(status.state.title())) { Text(stringResource(status.state.explanation())) }

        if (status.state == ProfileState.READY_TO_SET_UP) {
            InfoCard(stringResource(R.string.setup_before_title)) {
                Text(stringResource(R.string.setup_before_admin))
                Text(stringResource(R.string.setup_before_one))
                Text(stringResource(R.string.setup_before_delete))
                Text(stringResource(R.string.setup_before_protect))
                Button(
                    onClick = {
                        try {
                            setup.launch(viewModel.setupIntent())
                        } catch (_: ActivityNotFoundException) {
                            scope.launch { snackbar.showSnackbar(unavailable) }
                        }
                    },
                ) { Text(stringResource(R.string.action_start_setup)) }
            }
        }

        InfoCard(stringResource(R.string.check_title)) {
            Check(R.string.check_managed_users, facts.supportsManagedUsers)
            Check(R.string.check_device_admin, facts.supportsDeviceAdmin)
            Check(R.string.check_setup_screen, facts.setupScreenAvailable)
            if (!facts.workProfileExists) Check(R.string.check_setup_allowed, facts.setupAllowed)
            Check(R.string.check_profile_exists, facts.workProfileExists)
            if (facts.workProfileExists) Check(R.string.check_connected, facts.connectedToWorkCopy)
        }
    }
}

@Composable
private fun Check(label: Int, passed: Boolean) {
    val answer = stringResource(if (passed) R.string.answer_yes else R.string.answer_no)
    Text(stringResource(R.string.check_row, stringResource(label), answer))
}
