package com.slate.widgets.coremodel

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

@Database(
    entities = [Widget::class, WidgetInstance::class, WidgetInput::class, WidgetVersion::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class SlateDatabase : RoomDatabase() {
    abstract fun widgetDao(): WidgetDao
    abstract fun instanceDao(): InstanceDao
    abstract fun inputDao(): InputDao
    abstract fun versionDao(): VersionDao

    companion object {
        @Volatile private var INSTANCE: SlateDatabase? = null

        fun getDatabase(context: android.content.Context): SlateDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = androidx.room.Room.databaseBuilder(
                    context.applicationContext,
                    SlateDatabase::class.java,
                    "slate_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

@TypeConverters
class Converters {

    @androidx.room.TypeConverter
    fun listToJson(list: List<String>?): String? = if (list == null) null else Json.encodeToString(list)

    @androidx.room.TypeConverter
    fun jsonToList(json: String?): List<String> = if (json.isNullOrBlank()) emptyList() else Json.decodeFromString(json)
}
