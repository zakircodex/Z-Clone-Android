package com.zclone.android.domain.usecase

import com.zclone.android.domain.model.AppCopy
import com.zclone.android.domain.model.ManagedApp
import com.zclone.android.domain.model.ProfileType
import com.zclone.android.domain.model.WorkProfileStatus
import com.zclone.android.domain.repository.AppsRepository
import com.zclone.android.domain.repository.CopyNamesRepository
import com.zclone.android.domain.repository.SelectedAppsRepository
import com.zclone.android.domain.repository.WorkProfileRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class ObserveProfileStatusUseCase @Inject constructor(
    private val repository: WorkProfileRepository,
    private val evaluate: EvaluateProfileStatusUseCase,
) {
    operator fun invoke(): Flow<WorkProfileStatus> = repository.observeFacts().map { evaluate(it) }
}

class ObserveSelectedAppsUseCase @Inject constructor(
    private val apps: AppsRepository,
    private val selected: SelectedAppsRepository,
) {
    operator fun invoke(): Flow<List<ManagedApp>> =
        combine(apps.observeApps(), selected.selectedPackages) { all, chosen ->
            all.filter { it.packageName in chosen }
        }
}

data class HomeApps(
    val copies: List<AppCopy>,
    /** Selected apps that have no Work copy yet. */
    val missingInWork: List<ManagedApp>,
)

class ObserveHomeAppsUseCase @Inject constructor(
    private val observeSelected: ObserveSelectedAppsUseCase,
    private val names: CopyNamesRepository,
) {
    operator fun invoke(): Flow<HomeApps> =
        combine(observeSelected(), names.names) { apps, custom -> toHomeApps(apps, custom) }
}

fun toHomeApps(apps: List<ManagedApp>, names: Map<Pair<String, ProfileType>, String>) = HomeApps(
    copies = apps.flatMap { app ->
        app.profiles.map { AppCopy(app.packageName, app.label, it, names[app.packageName to it]) }
    },
    missingInWork = apps.filter { !it.inWork },
)

class SearchAppsUseCase @Inject constructor() {
    operator fun invoke(apps: List<ManagedApp>, query: String): List<ManagedApp> {
        val term = query.trim()
        if (term.isEmpty()) return apps
        return apps.filter {
            it.label.contains(term, ignoreCase = true) ||
                it.packageName.contains(term, ignoreCase = true)
        }
    }
}
