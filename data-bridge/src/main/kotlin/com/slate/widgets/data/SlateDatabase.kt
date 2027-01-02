package com.slate.widgets.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "widget_drafts")
data class DraftEntity(
    @PrimaryKey val id: String,
    val name: String,
    val manifestJson: String,
    val html: String,
    val css: String,
    val js: String,
    val inputsJson: String,
    val inputValuesJson: String,
    val isPinned: Boolean = false,
    val isFavorite: Boolean = false,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "widget_versions")
data class VersionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val widgetId: String,
    val label: String,
    val html: String,
    val css: String,
    val js: String,
    val inputsJson: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "widget_instances")
data class WidgetInstanceEntity(
    @PrimaryKey val appWidgetId: Int,
    val widgetDraftId: String,
    val sizeKey: String,
    val lastHash: String = "",
    val lastRenderedAtMillis: Long = 0L
)

@Entity(tableName = "collections")
data class CollectionEntity(
    @PrimaryKey val id: String,
    val collectionJson: String,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Dao
interface DraftDao {
    @Query("SELECT * FROM widget_drafts ORDER BY updatedAtMillis DESC")
    fun observeAll(): Flow<List<DraftEntity>>

    @Query("SELECT * FROM widget_drafts ORDER BY updatedAtMillis DESC")
    suspend fun getAll(): List<DraftEntity>

    @Query("SELECT * FROM widget_drafts WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): DraftEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(draft: DraftEntity)

    @Query("DELETE FROM widget_drafts WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("UPDATE widget_drafts SET isFavorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: String, favorite: Boolean)

    @Query("UPDATE widget_drafts SET isPinned = :pinned WHERE id = :id")
    suspend fun setPinned(id: String, pinned: Boolean)

    @Query("SELECT COUNT(*) FROM widget_drafts")
    suspend fun count(): Int
}

@Dao
interface VersionDao {
    @Query("SELECT * FROM widget_versions WHERE widgetId = :widgetId ORDER BY createdAtMillis DESC LIMIT 30")
    fun observeForWidget(widgetId: String): Flow<List<VersionEntity>>

    @Query("SELECT * FROM widget_versions WHERE widgetId = :widgetId ORDER BY createdAtMillis DESC LIMIT 30")
    suspend fun getForWidget(widgetId: String): List<VersionEntity>

    @Insert
    suspend fun insert(version: VersionEntity): Long

    @Query("DELETE FROM widget_versions WHERE widgetId = :widgetId")
    suspend fun deleteForWidget(widgetId: String)
}

@Dao
interface WidgetInstanceDao {
    @Query("SELECT * FROM widget_instances")
    fun observeAll(): Flow<List<WidgetInstanceEntity>>

    @Query("SELECT * FROM widget_instances WHERE appWidgetId = :appWidgetId LIMIT 1")
    suspend fun get(appWidgetId: Int): WidgetInstanceEntity?

    @Query("SELECT * FROM widget_instances WHERE widgetDraftId = :draftId")
    suspend fun getAllForDraft(draftId: String): List<WidgetInstanceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(instance: WidgetInstanceEntity)

    @Query("DELETE FROM widget_instances WHERE appWidgetId = :appWidgetId")
    suspend fun delete(appWidgetId: Int)
}

@Dao
interface CollectionDao {
    @Query("SELECT * FROM collections ORDER BY updatedAtMillis DESC")
    fun observeAll(): Flow<List<CollectionEntity>>

    @Query("SELECT * FROM collections")
    suspend fun getAll(): List<CollectionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(collection: CollectionEntity)

    @Query("DELETE FROM collections WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Database(
    entities = [
        DraftEntity::class,
        VersionEntity::class,
        WidgetInstanceEntity::class,
        CollectionEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SlateDatabase : RoomDatabase() {
    abstract fun draftDao(): DraftDao
    abstract fun versionDao(): VersionDao
    abstract fun widgetInstanceDao(): WidgetInstanceDao
    abstract fun collectionDao(): CollectionDao

    companion object {
        @Volatile
        private var instance: SlateDatabase? = null

        fun getInstance(context: Context): SlateDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    SlateDatabase::class.java,
                    "slate.db"
                ).fallbackToDestructiveMigration().build().also { instance = it }
            }
    }
}
