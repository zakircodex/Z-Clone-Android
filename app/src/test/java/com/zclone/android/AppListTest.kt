package com.zclone.android

import com.zclone.android.device.apps.isValidPackageName
import com.zclone.android.device.apps.mergeApps
import com.zclone.android.domain.model.AppCopy
import com.zclone.android.domain.model.ManagedApp
import com.zclone.android.domain.model.ProfileType
import com.zclone.android.domain.usecase.SearchAppsUseCase
import com.zclone.android.domain.usecase.toHomeApps
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppListTest {
    private val apps = mergeApps(
        personal = mapOf("com.b" to "beta", "com.a" to "Alpha", "com.self" to "Z-Clone"),
        work = mapOf("com.a" to "Alpha", "com.c" to "Gamma", "com.self" to "Z-Clone"),
        exclude = "com.self",
    )

    @Test fun mergesBothProfilesInNameOrder() = assertEquals(
        listOf(
            ManagedApp("com.a", "Alpha", inPersonal = true, inWork = true),
            ManagedApp("com.b", "beta", inPersonal = true, inWork = false),
            ManagedApp("com.c", "Gamma", inPersonal = false, inWork = true),
        ),
        apps,
    )

    @Test fun searchMatchesNameAndPackage() {
        val search = SearchAppsUseCase()
        assertEquals(listOf("com.a"), search(apps, " alph ").map { it.packageName })
        assertEquals(listOf("com.c"), search(apps, "COM.C").map { it.packageName })
        assertEquals(apps, search(apps, " "))
        assertTrue(search(apps, "missing").isEmpty())
    }

    @Test fun homeShowsOneIconPerCopyWithItsOwnName() {
        val withTwin = mergeApps(
            personal = mapOf("com.a" to "Alpha", "com.b" to "Beta"),
            work = mapOf("com.a" to "Alpha"),
            exclude = "com.self",
            twin = mapOf("com.a" to "Alpha"),
        )
        val home = toHomeApps(withTwin, mapOf(("com.a" to ProfileType.WORK) to "Office"))
        assertEquals(
            listOf(
                AppCopy("com.a", "Alpha", ProfileType.PERSONAL, null),
                AppCopy("com.a", "Alpha", ProfileType.WORK, "Office"),
                AppCopy("com.a", "Alpha", ProfileType.TWIN, null),
                AppCopy("com.b", "Beta", ProfileType.PERSONAL, null),
            ),
            home.copies,
        )
        assertEquals(listOf("com.b"), home.missingInWork.map { it.packageName })
    }

    @Test fun rejectsTextThatIsNotAPackageName() {
        assertTrue(isValidPackageName("com.example.app_1"))
        listOf("", "app", "com.example&url=x", "com..app", "https://example.com", "com.1app")
            .forEach { assertFalse(it, isValidPackageName(it)) }
    }
}
