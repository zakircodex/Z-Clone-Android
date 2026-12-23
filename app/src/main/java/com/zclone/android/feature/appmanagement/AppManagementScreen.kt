package com.zclone.android.feature.appmanagement

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.zclone.android.R
import com.zclone.android.core.ui.AppIcon
import com.zclone.android.core.ui.LoadingBox
import com.zclone.android.core.ui.message
import com.zclone.android.domain.model.AppActionResult
import com.zclone.android.domain.model.ManagedApp
import com.zclone.android.domain.model.ProfileState
import com.zclone.android.domain.model.ProfileType
import com.zclone.android.domain.repository.AppsRepository
import com.zclone.android.domain.repository.SelectedAppsRepository
import com.zclone.android.domain.usecase.ObserveProfileStatusUseCase
import com.zclone.android.domain.usecase.ObserveSelectedAppsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AppManagementState(val apps: List<ManagedApp>, val profile: ProfileState)

@HiltViewModel
class AppManagementViewModel @Inject constructor(
    observeSelected: ObserveSelectedAppsUseCase,
    observeStatus: ObserveProfileStatusUseCase,
    private val appsRepository: AppsRepository,
    private val selectedApps: SelectedAppsRepository,
) : ViewModel() {
    val state = combine(observeSelected(), observeStatus()) { apps, status ->
        AppManagementState(apps, status.state)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun open(app: ManagedApp, profile: ProfileType) = appsRepository.open(app.packageName, profile)
    fun addToWork(app: ManagedApp) = appsRepository.addToWork(app.packageName)
    suspend fun loadIcon(packageName: String) = appsRepository.loadIcon(packageName)

    fun removeFromList(app: ManagedApp) {
        viewModelScope.launch { selectedApps.setSelected(app.packageName, false) }
    }
}

@Composable
fun AppManagementScreen(
    snackbar: SnackbarHostState,
    onSelectApps: () -> Unit,
    viewModel: AppManagementViewModel = hiltViewModel(),
) {
    val current by viewModel.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val resources = LocalResources.current
    val state = current ?: return LoadingBox()

    fun report(result: AppActionResult) {
        result.message()?.let { id -> scope.launch { snackbar.showSnackbar(resources.getString(id)) } }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "select") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (state.apps.isEmpty()) Text(stringResource(R.string.dashboard_apps_empty))
                Button(onClick = onSelectApps) { Text(stringResource(R.string.action_select_apps)) }
            }
        }
        items(state.apps, key = { it.packageName }) { app ->
            Card(modifier = Modifier.fillMaxWidth().animateItem().animateContentSize()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        AppIcon(app.packageName, viewModel::loadIcon)
                        Text(app.label, style = MaterialTheme.typography.titleMedium)
                    }
                    PresenceText(R.string.profile_personal, app.inPersonal)
                    PresenceText(R.string.profile_work, app.inWork)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (app.inPersonal) {
                            OutlinedButton(onClick = { report(viewModel.open(app, ProfileType.PERSONAL)) }) {
                                Text(stringResource(R.string.action_open_personal))
                            }
                        }
                        if (app.inWork) {
                            Button(onClick = { report(viewModel.open(app, ProfileType.WORK)) }) {
                                Text(stringResource(R.string.action_open_work))
                            }
                        } else if (state.profile == ProfileState.ACTIVE) {
                            Button(onClick = { report(viewModel.addToWork(app)) }) {
                                Text(stringResource(R.string.action_add_to_work))
                            }
                        }
                        if (app.inTwin) {
                            OutlinedButton(onClick = { report(viewModel.open(app, ProfileType.TWIN)) }) {
                                Text(stringResource(R.string.action_open_twin))
                            }
                        }
                        TextButton(onClick = { viewModel.removeFromList(app) }) {
                            Text(stringResource(R.string.action_remove_from_list))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PresenceText(profile: Int, installed: Boolean) {
    val answer = stringResource(if (installed) R.string.app_installed else R.string.app_not_installed)
    Text(stringResource(R.string.check_row, stringResource(profile), answer))
}
