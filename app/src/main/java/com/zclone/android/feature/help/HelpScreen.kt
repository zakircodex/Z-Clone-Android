package com.zclone.android.feature.help

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.zclone.android.R
import com.zclone.android.core.ui.InfoCard
import com.zclone.android.core.ui.ScreenColumn

private val topics = listOf(
    R.string.help_start_title to R.string.help_start_text,
    R.string.help_blocked_title to R.string.help_blocked_text,
    R.string.help_update_title to R.string.help_update_text,
    R.string.help_protect_title to R.string.help_protect_text,
    R.string.help_store_title to R.string.help_store_text,
    R.string.help_paused_title to R.string.help_paused_text,
    R.string.help_accounts_title to R.string.help_accounts_text,
    R.string.help_limit_title to R.string.help_limit_text,
    R.string.help_privacy_title to R.string.help_privacy_text,
)

@Composable
fun HelpScreen() {
    ScreenColumn {
        topics.forEach { (title, text) ->
            InfoCard(stringResource(title)) { Text(stringResource(text)) }
        }
    }
}
