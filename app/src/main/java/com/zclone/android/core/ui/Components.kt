package com.zclone.android.core.ui

import android.graphics.Bitmap
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.zclone.android.R
import com.zclone.android.domain.model.AppActionResult
import com.zclone.android.domain.model.ProfileState
import com.zclone.android.domain.model.ProfileType

@Composable
fun ScreenColumn(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content,
    )
}

@Composable
fun InfoCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() },
            )
            content()
        }
    }
}

@Composable
fun LoadingBox() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
fun AppIcon(packageName: String, load: suspend (String) -> Bitmap?, size: Dp = 40.dp) {
    val icon by produceState<Bitmap?>(initialValue = null, packageName) { value = load(packageName) }
    Box(modifier = Modifier.size(size)) {
        icon?.let { Image(it.asImageBitmap(), contentDescription = null, modifier = Modifier.fillMaxSize()) }
    }
}

@StringRes
fun ProfileType.title(): Int = when (this) {
    ProfileType.PERSONAL -> R.string.profile_personal
    ProfileType.WORK -> R.string.profile_work
    ProfileType.TWIN -> R.string.profile_twin
}

@StringRes
fun ProfileState.title(): Int = when (this) {
    ProfileState.NOT_SUPPORTED -> R.string.state_not_supported
    ProfileState.SETUP_BLOCKED -> R.string.state_blocked
    ProfileState.READY_TO_SET_UP -> R.string.state_ready
    ProfileState.ACTIVE -> R.string.state_active
    ProfileState.PAUSED -> R.string.state_paused
    ProfileState.INSIDE_WORK_PROFILE -> R.string.state_inside
}

@StringRes
fun ProfileState.explanation(): Int = when (this) {
    ProfileState.NOT_SUPPORTED -> R.string.state_not_supported_text
    ProfileState.SETUP_BLOCKED -> R.string.state_blocked_text
    ProfileState.READY_TO_SET_UP -> R.string.state_ready_text
    ProfileState.ACTIVE -> R.string.state_active_text
    ProfileState.PAUSED -> R.string.state_paused_text
    ProfileState.INSIDE_WORK_PROFILE -> R.string.state_inside_text
}

/** The message to show, or null when the result is already visible to the user. */
@StringRes
fun AppActionResult.message(): Int? = when (this) {
    AppActionResult.OPENED -> null
    AppActionResult.OPENED_STORE_HOME -> R.string.result_store_home
    AppActionResult.NO_WORK_PROFILE -> R.string.result_no_profile
    AppActionResult.WORK_PROFILE_PAUSED -> R.string.result_paused
    AppActionResult.APP_NOT_FOUND -> R.string.result_app_not_found
    AppActionResult.STORE_NOT_FOUND -> R.string.result_store_not_found
    AppActionResult.BLOCKED_BY_ANDROID -> R.string.result_blocked
}
