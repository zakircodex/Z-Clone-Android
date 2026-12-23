package com.zclone.android.feature.dashboard

import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.pluralStringResource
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
import com.zclone.android.domain.model.WorkProfileStatus
import com.zclone.android.domain.usecase.ObserveProfileStatusUseCase
import com.zclone.android.domain.usecase.ObserveSelectedAppsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class DashboardState(
    val status: WorkProfileStatus,
    val selectedCount: Int,
    val inWorkCount: Int,
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    observeStatus: ObserveProfileStatusUseCase,
    observeSelected: ObserveSelectedAppsUseCase,
) : ViewModel() {
    val state = combine(observeStatus(), observeSelected()) { status, apps ->
        DashboardState(status, apps.size, apps.count { it.inWork })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}

@Composable
fun DashboardScreen(
    onSetUp: () -> Unit,
    onManageApps: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val current by viewModel.state.collectAsStateWithLifecycle()
    val state = current ?: return LoadingBox()
    val status = state.status

    ScreenColumn {
        InfoCard(stringResource(status.state.title())) {
            Text(stringResource(status.state.explanation()))
            if (status.state != ProfileState.INSIDE_WORK_PROFILE) {
                val ready = status.state == ProfileState.READY_TO_SET_UP
                Button(onClick = onSetUp) {
                    Text(stringResource(if (ready) R.string.action_set_up else R.string.action_details))
                }
            }
        }
        if (status.state != ProfileState.INSIDE_WORK_PROFILE) {
            InfoCard(stringResource(R.string.dashboard_apps_title)) {
                Text(
                    if (state.selectedCount == 0) {
                        stringResource(R.string.dashboard_apps_empty)
                    } else {
                        pluralStringResource(
                            R.plurals.dashboard_apps_count,
                            state.selectedCount,
                            state.selectedCount,
                            state.inWorkCount,
                        )
                    },
                )
                OutlinedButton(onClick = onManageApps) { Text(stringResource(R.string.action_manage_apps)) }
            }
        }
        InfoCard(stringResource(R.string.dashboard_device_title)) {
            Text(status.facts.deviceName)
            Text(stringResource(R.string.android_version, status.facts.androidRelease, status.facts.apiLevel))
        }
    }
}
