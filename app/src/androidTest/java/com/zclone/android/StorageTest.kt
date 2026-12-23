package com.zclone.android

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.zclone.android.core.database.ZCloneDatabase
import com.zclone.android.data.repository.SelectedAppsRepositoryImpl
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
}
