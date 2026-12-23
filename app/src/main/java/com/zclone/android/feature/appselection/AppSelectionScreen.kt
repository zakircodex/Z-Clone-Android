package com.zclone.android.feature.appselection

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ListItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.zclone.android.R
import com.zclone.android.core.ui.AppIcon
import com.zclone.android.core.ui.LoadingBox
import com.zclone.android.domain.model.ManagedApp
import com.zclone.android.domain.repository.AppsRepository
import com.zclone.android.domain.repository.SelectedAppsRepository
import com.zclone.android.domain.usecase.SearchAppsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SelectableApp(val app: ManagedApp, val selected: Boolean)

@HiltViewModel
class AppSelectionViewModel @Inject constructor(
    private val appsRepository: AppsRepository,
    private val selectedApps: SelectedAppsRepository,
    private val search: SearchAppsUseCase,
) : ViewModel() {
    private val queryState = MutableStateFlow("")
    val query = queryState.asStateFlow()

    val apps = combine(
        appsRepository.observeApps(),
        selectedApps.selectedPackages,
        queryState,
    ) { all, selected, query ->
        search(all, query).map { SelectableApp(it, it.packageName in selected) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun setQuery(value: String) {
        queryState.value = value
    }

    fun setSelected(packageName: String, selected: Boolean) {
        viewModelScope.launch { selectedApps.setSelected(packageName, selected) }
    }

    suspend fun loadIcon(packageName: String) = appsRepository.loadIcon(packageName)
}

@Composable
fun AppSelectionScreen(viewModel: AppSelectionViewModel = hiltViewModel()) {
    val current by viewModel.apps.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    val apps = current ?: return LoadingBox()

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = viewModel::setQuery,
            label = { Text(stringResource(R.string.select_search)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(16.dp),
        )
        if (apps.isEmpty()) {
            Text(stringResource(R.string.select_none_found), modifier = Modifier.padding(16.dp))
        }
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(apps, key = { it.app.packageName }) { item ->
                ListItem(
                    headlineContent = { Text(item.app.label) },
                    supportingContent = { Text(item.app.packageName) },
                    leadingContent = { AppIcon(item.app.packageName, viewModel::loadIcon) },
                    trailingContent = { Checkbox(checked = item.selected, onCheckedChange = null) },
                    modifier = Modifier
                        .animateItem()
                        .toggleable(
                            value = item.selected,
                            role = Role.Checkbox,
                            onValueChange = { viewModel.setSelected(item.app.packageName, it) },
                        ),
                )
            }
        }
    }
}
