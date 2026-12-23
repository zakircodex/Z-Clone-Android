package com.zclone.android

import android.content.Context
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.zclone.android.core.database.MIGRATION_1_2
import com.zclone.android.core.database.ZCloneDatabase
import com.zclone.android.data.repository.CopyNamesRepositoryImpl
import com.zclone.android.data.repository.SelectedAppsRepositoryImpl
import com.zclone.android.domain.model.ProfileType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class StorageTest {
    @Test fun selectedAppsAreSavedAndCleared() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val database = Room.inMemoryDatabaseBuilder(context, ZCloneDatabase::class.java).build()
        val repository = SelectedAppsRepositoryImpl(database.selectedAppDao())

        repository.setSelected("com.a", true)
        repository.setSelected("com.a", true)
        repository.setSelected("com.b", true)
        repository.setSelected("com.a", false)
        assertEquals(setOf("com.b"), repository.selectedPackages.first())

        repository.clear()
        assertEquals(emptySet<String>(), repository.selectedPackages.first())
        database.close()
    }

    /** Opens a database exactly as version 0.1.0 left it. */
    @Test fun updateKeepsTheAppListAndAddsNames() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "migration-test.db"
        context.deleteDatabase(name)
        context.openOrCreateDatabase(name, Context.MODE_PRIVATE, null).use { old ->
            old.execSQL("CREATE TABLE `selected_apps` (`packageName` TEXT NOT NULL, PRIMARY KEY(`packageName`))")
            old.execSQL("INSERT INTO selected_apps VALUES ('com.a')")
            old.version = 1
        }
        val database = Room.databaseBuilder(context, ZCloneDatabase::class.java, name)
            .addMigrations(MIGRATION_1_2)
            .build()
        assertEquals(listOf("com.a"), database.selectedAppDao().observePackageNames().first())

        val names = CopyNamesRepositoryImpl(database.copyNameDao())
        names.rename("com.a", ProfileType.WORK, " Office ")
        assertEquals(mapOf(("com.a" to ProfileType.WORK) to "Office"), names.names.first())
        names.rename("com.a", ProfileType.WORK, " ")
        assertEquals(emptyMap<Pair<String, ProfileType>, String>(), names.names.first())
        database.close()
        context.deleteDatabase(name)
        Unit
    }
}
