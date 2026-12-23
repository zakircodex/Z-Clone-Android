package com.zclone.android.feature.settings

import android.app.LocaleManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.LocaleList
import android.provider.Settings
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.zclone.android.BuildConfig
import com.zclone.android.R
import com.zclone.android.core.ui.InfoCard
import com.zclone.android.core.ui.ScreenColumn
import com.zclone.android.domain.model.ThemeMode
import com.zclone.android.domain.repository.CopyNamesRepository
import com.zclone.android.domain.repository.SelectedAppsRepository
import com.zclone.android.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settings: SettingsRepository,
    private val selectedApps: SelectedAppsRepository,
    private val copyNames: CopyNamesRepository,
) : ViewModel() {
    val themeMode = settings.themeMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ThemeMode.SYSTEM)

    fun setTheme(mode: ThemeMode) {
        viewModelScope.launch { settings.setThemeMode(mode) }
    }

    fun clearList() {
        viewModelScope.launch {
            selectedApps.clear()
            copyNames.clear()
        }
    }
}

@Composable
fun SettingsScreen(snackbar: SnackbarHostState, viewModel: SettingsViewModel = hiltViewModel()) {
    val theme by viewModel.themeMode.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val cleared = stringResource(R.string.settings_list_cleared)
    var confirmClear by rememberSaveable { mutableStateOf(false) }

    ScreenColumn {
        InfoCard(stringResource(R.string.settings_theme)) {
            Choice(R.string.theme_system, theme == ThemeMode.SYSTEM) { viewModel.setTheme(ThemeMode.SYSTEM) }
            Choice(R.string.theme_light, theme == ThemeMode.LIGHT) { viewModel.setTheme(ThemeMode.LIGHT) }
            Choice(R.string.theme_dark, theme == ThemeMode.DARK) { viewModel.setTheme(ThemeMode.DARK) }
        }
        InfoCard(stringResource(R.string.settings_language)) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                LanguageChoices(context)
            } else {
                Text(stringResource(R.string.settings_language_system))
            }
        }
        InfoCard(stringResource(R.string.settings_list)) {
            Text(stringResource(R.string.settings_list_text))
            OutlinedButton(onClick = { confirmClear = true }) { Text(stringResource(R.string.action_clear_list)) }
        }
        InfoCard(stringResource(R.string.settings_remove_profile)) {
            Text(stringResource(R.string.settings_remove_profile_text))
            OutlinedButton(
                onClick = {
                    try {
                        context.startActivity(Intent(Settings.ACTION_SYNC_SETTINGS))
                    } catch (_: ActivityNotFoundException) {
                        context.startActivity(Intent(Settings.ACTION_SETTINGS))
                    }
                },
            ) { Text(stringResource(R.string.action_open_settings)) }
        }
        Text(stringResource(R.string.settings_version, BuildConfig.VERSION_NAME))
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text(stringResource(R.string.action_clear_list)) },
            text = { Text(stringResource(R.string.settings_list_confirm)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmClear = false
                        viewModel.clearList()
                        scope.launch { snackbar.showSnackbar(cleared) }
                    },
                ) { Text(stringResource(R.string.action_clear_list)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text(stringResource(R.string.action_cancel)) }
            },
        )
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
private fun LanguageChoices(context: Context) {
    val manager = context.getSystemService(LocaleManager::class.java)
    val current = manager.applicationLocales.takeIf { !it.isEmpty }?.get(0)?.language
    Choice(R.string.language_system, current == null) {
        manager.applicationLocales = LocaleList.getEmptyLocaleList()
    }
    Choice(R.string.language_english, current == "en") {
        manager.applicationLocales = LocaleList.forLanguageTags("en")
    }
    Choice(R.string.language_bengali, current == "bn") {
        manager.applicationLocales = LocaleList.forLanguageTags("bn")
    }
}

@Composable
private fun Choice(label: Int, selected: Boolean, onSelect: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, role = Role.RadioButton, onClick = onSelect)
            .padding(vertical = 12.dp),
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(stringResource(label), modifier = Modifier.padding(start = 12.dp))
    }
}
