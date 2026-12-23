package com.zclone.android.feature.dashboard

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.zclone.android.R
import com.zclone.android.core.ui.AppIcon
import com.zclone.android.core.ui.InfoCard
import com.zclone.android.core.ui.LoadingBox
import com.zclone.android.core.ui.explanation
import com.zclone.android.core.ui.message
import com.zclone.android.core.ui.title
import com.zclone.android.domain.model.AppActionResult
import com.zclone.android.domain.model.AppCopy
import com.zclone.android.domain.model.ProfileState
import com.zclone.android.domain.model.WorkProfileStatus
import com.zclone.android.domain.repository.AppsRepository
import com.zclone.android.domain.repository.CopyNamesRepository
import com.zclone.android.domain.usecase.HomeApps
import com.zclone.android.domain.usecase.ObserveHomeAppsUseCase
import com.zclone.android.domain.usecase.ObserveProfileStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DashboardState(val status: WorkProfileStatus, val home: HomeApps)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    observeStatus: ObserveProfileStatusUseCase,
    observeHomeApps: ObserveHomeAppsUseCase,
    private val apps: AppsRepository,
    private val names: CopyNamesRepository,
) : ViewModel() {
    val state = combine(observeStatus(), observeHomeApps(), ::DashboardState)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun open(copy: AppCopy) = apps.open(copy.packageName, copy.profile)
    fun addToWork(packageName: String) = apps.addToWork(packageName)
    suspend fun loadIcon(packageName: String) = apps.loadIcon(packageName)

    fun rename(copy: AppCopy, name: String) {
        viewModelScope.launch { names.rename(copy.packageName, copy.profile, name) }
    }
}

@Composable
fun DashboardScreen(
    snackbar: SnackbarHostState,
    onSetUp: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val current by viewModel.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val resources = LocalResources.current
    var renaming by remember { mutableStateOf<AppCopy?>(null) }
    val state = current ?: return LoadingBox()
    val status = state.status
    val insideWork = status.state == ProfileState.INSIDE_WORK_PROFILE

    fun report(result: AppActionResult) {
        result.message()?.let { id -> scope.launch { snackbar.showSnackbar(resources.getString(id)) } }
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 96.dp),
        modifier = Modifier.fillMaxSize(),
        // The extra space at the bottom keeps the last row clear of the + button.
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 96.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "status", span = { GridItemSpan(maxLineSpan) }) {
            InfoCard(stringResource(status.state.title())) {
                if (status.state != ProfileState.ACTIVE) Text(stringResource(status.state.explanation()))
                if (status.state == ProfileState.READY_TO_SET_UP) {
                    Button(onClick = onSetUp) { Text(stringResource(R.string.action_set_up)) }
                } else if (!insideWork) {
                    TextButton(onClick = onSetUp) { Text(stringResource(R.string.action_details)) }
                }
            }
        }
        if (!insideWork) {
            item(key = "hint", span = { GridItemSpan(maxLineSpan) }) {
                val empty = state.home.copies.isEmpty()
                Text(
                    text = stringResource(if (empty) R.string.home_empty else R.string.home_hint),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            items(state.home.copies, key = { "${it.packageName}/${it.profile}" }) { copy ->
                CopyTile(
                    name = copy.customName ?: copy.label,
                    detail = stringResource(copy.profile.title()),
                    icon = { AppIcon(copy.packageName, viewModel::loadIcon, size = 56.dp) },
                    onClick = { report(viewModel.open(copy)) },
                    onRename = { renaming = copy },
                    modifier = Modifier.animateItem(),
                )
            }
            if (status.state == ProfileState.ACTIVE) {
                items(state.home.missingInWork, key = { "${it.packageName}/add" }) { app ->
                    CopyTile(
                        name = app.label,
                        detail = stringResource(R.string.home_add_work),
                        icon = { AppIcon(app.packageName, viewModel::loadIcon, size = 56.dp) },
                        onClick = { report(viewModel.addToWork(app.packageName)) },
                        onRename = null,
                        modifier = Modifier.animateItem(),
                    )
                }
            }
        }
        item(key = "device", span = { GridItemSpan(maxLineSpan) }) {
            InfoCard(stringResource(R.string.dashboard_device_title)) {
                Text(status.facts.deviceName)
                Text(stringResource(R.string.android_version, status.facts.androidRelease, status.facts.apiLevel))
            }
        }
    }

    renaming?.let { copy ->
        RenameDialog(
            initial = copy.customName.orEmpty(),
            onSave = {
                viewModel.rename(copy, it)
                renaming = null
            },
            onDismiss = { renaming = null },
        )
    }
}

/** A tile without [onRename] stands for a copy that does not exist yet, so its icon is faded. */
@Composable
private fun CopyTile(
    name: String,
    detail: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
    onRename: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .combinedClickable(
                role = Role.Button,
                onClick = onClick,
                onLongClick = onRename,
                onLongClickLabel = onRename?.let { stringResource(R.string.action_rename) },
            )
            .padding(8.dp),
    ) {
        Column(modifier = Modifier.alpha(if (onRename == null) 0.4f else 1f)) { icon() }
        Text(
            text = name,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = detail,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun RenameDialog(initial: String, onSave: (String) -> Unit, onDismiss: () -> Unit) {
    var text by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.home_rename_title)) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it.take(30) },
                label = { Text(stringResource(R.string.home_rename_hint)) },
                singleLine = true,
            )
        },
        confirmButton = { TextButton(onClick = { onSave(text) }) { Text(stringResource(R.string.action_save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}
