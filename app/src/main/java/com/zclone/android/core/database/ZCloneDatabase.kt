package com.zclone.android.core.database

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

/** An app the user chose to manage. Nothing else about the app is stored. */
@Entity(tableName = "selected_apps")
data class SelectedAppEntity(@PrimaryKey val packageName: String)

@Dao
interface SelectedAppDao {
    @Query("SELECT packageName FROM selected_apps")
    fun observePackageNames(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(app: SelectedAppEntity)

    @Query("DELETE FROM selected_apps WHERE packageName = :packageName")
    suspend fun delete(packageName: String)

    @Query("DELETE FROM selected_apps")
    suspend fun deleteAll()
}

@Database(entities = [SelectedAppEntity::class], version = 1, exportSchema = false)
abstract class ZCloneDatabase : RoomDatabase() {
    abstract fun selectedAppDao(): SelectedAppDao
}
