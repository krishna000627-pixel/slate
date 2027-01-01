package com.slate.widgets.coremodel

import androidx.room.*

@Dao
interface WidgetDao {
    @Query("SELECT * FROM widgets ORDER BY updated_at DESC")
    suspend fun getAllWidgets(): List<Widget>

    @Query("SELECT * FROM widgets WHERE id = :id")
    suspend fun getWidgetById(id: String): Widget?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWidget(widget: Widget): Long

    @Update
    suspend fun updateWidget(widget: Widget)

    @Delete
    suspend fun deleteWidget(widget: Widget)

    @Query("DELETE FROM widgets WHERE id = :id")
    suspend fun deleteWidgetById(id: String)
}

@Dao
interface InstanceDao {
    @Query("SELECT * FROM widget_instances WHERE widget_id = :widgetId ORDER BY created_at DESC")
    suspend fun getInstancesForWidget(widgetId: String): List<WidgetInstance>

    @Query("SELECT * FROM widget_instances WHERE instance_id = :instanceId")
    suspend fun getInstanceById(instanceId: String): WidgetInstance?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInstance(instance: WidgetInstance): Long

    @Update
    suspend fun updateInstance(instance: WidgetInstance)

    @Delete
    suspend fun deleteInstance(instance: WidgetInstance)

    @Query("DELETE FROM widget_instances WHERE instance_id = :instanceId")
    suspend fun deleteInstanceById(instanceId: String)

    @Query("UPDATE widget_instances SET last_refresh = :ts, snapshot_hash = :hash WHERE instance_id = :instanceId")
    suspend fun updateRefresh(instanceId: String, ts: Long, hash: String)
}

@Dao
interface InputDao {
    @Query("SELECT * FROM widget_inputs WHERE instance_id = :instanceId")
    suspend fun getInputsForInstance(instanceId: String): List<WidgetInput>

    @Query("SELECT * FROM widget_inputs WHERE instance_id = :instanceId AND key = :key")
    suspend fun getInput(instanceId: String, key: String): WidgetInput?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInput(input: WidgetInput): Long

    @Delete
    suspend fun deleteInput(input: WidgetInput)
}

@Dao
interface VersionDao {
    @Query("SELECT * FROM widget_versions WHERE widget_id = :widgetId ORDER BY created_at DESC")
    suspend fun getVersionsForWidget(widgetId: String): List<WidgetVersion>

    @Query("SELECT * FROM widget_versions WHERE id = :id")
    suspend fun getVersionById(id: String): WidgetVersion?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVersion(version: WidgetVersion): Long

    @Delete
    suspend fun deleteVersion(version: WidgetVersion)
}
