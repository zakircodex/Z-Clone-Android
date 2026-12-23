package com.zclone.android.core.database

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Upsert
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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

/** A name the user gave to one copy of an app. */
@Entity(tableName = "copy_names", primaryKeys = ["packageName", "profile"])
data class CopyNameEntity(val packageName: String, val profile: String, val name: String)

@Dao
interface CopyNameDao {
    @Query("SELECT * FROM copy_names")
    fun observe(): Flow<List<CopyNameEntity>>

    @Upsert
    suspend fun save(name: CopyNameEntity)

    @Query("DELETE FROM copy_names WHERE packageName = :packageName AND profile = :profile")
    suspend fun delete(packageName: String, profile: String)

    @Query("DELETE FROM copy_names")
    suspend fun deleteAll()
}

/** Keeps the app list of people who already use version 0.1.0. */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `copy_names` (`packageName` TEXT NOT NULL, " +
                "`profile` TEXT NOT NULL, `name` TEXT NOT NULL, PRIMARY KEY(`packageName`, `profile`))",
        )
    }
}

@Database(entities = [SelectedAppEntity::class, CopyNameEntity::class], version = 2, exportSchema = false)
abstract class ZCloneDatabase : RoomDatabase() {
    abstract fun selectedAppDao(): SelectedAppDao
    abstract fun copyNameDao(): CopyNameDao
}
