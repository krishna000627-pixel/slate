package com.slate.widgets.coremodel

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.slate.widgets.coreconfig.BrandConfig
import kotlinx.serialization.Serializable
import java.util.UUID

@Entity(
    tableName = "widgets",
    indices = [Index("name"), Index("updated_at")]
)
data class Widget(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    @ColumnInfo(name = "name") val name: String = "My Widget",
    @ColumnInfo(name = "author") val author: String = "",
    @ColumnInfo(name = "version") val version: String = "1.0.0",
    @ColumnInfo(name = "default_size") val defaultSize: String = BrandConfig.DEFAULT_SIZE,
    @ColumnInfo(name = "supported_sizes") val supportedSizes: String = "1x1,2x1,2x2,4x1,4x2,4x4",
    @ColumnInfo(name = "permissions") val permissions: String = "[]",
    @ColumnInfo(name = "refresh_mode") val refreshMode: String = BrandConfig.RefreshMode.BALANCED.name,
    @ColumnInfo(name = "allow_remix") val allowRemix: Boolean = true,
    @ColumnInfo(name = "manifest_json") val manifestJson: String = "{}",
    @ColumnInfo(name = "widget_html") val widgetHtml: String = "",
    @ColumnInfo(name = "widget_css") val widgetCss: String = "",
    @ColumnInfo(name = "widget_js") val widgetJs: String = "",
    @ColumnInfo(name = "inputs_json") val inputsJson: String = "[]",
    @ColumnInfo(name = "preview_png") val previewPng: String = "",
    @ColumnInfo(name = "assets_json") val assetsJson: String = "{}",
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "updated_at") val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "widget_instances",
    indices = [Index("widget_id"), Index("instance_id")]
)
data class WidgetInstance(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    @ColumnInfo(name = "widget_id") val widgetId: String,
    @ColumnInfo(name = "instance_id") val instanceId: String = UUID.randomUUID().toString(),
    @ColumnInfo(name = "size") val size: String = BrandConfig.DEFAULT_SIZE,
    @ColumnInfo(name = "inputs_json") val inputsJson: String = "{}",
    @ColumnInfo(name = "is_pinned") val isPinned: Boolean = true,
    @ColumnInfo(name = "last_refresh") val lastRefresh: Long = 0,
    @ColumnInfo(name = "snapshot_hash") val snapshotHash: String = "",
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "widget_inputs",
    indices = [Index("instance_id")]
)
data class WidgetInput(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    @ColumnInfo(name = "instance_id") val instanceId: String,
    @ColumnInfo(name = "key") val key: String,
    @ColumnInfo(name = "value") val value: String,
    @ColumnInfo(name = "type") val type: String,
    @ColumnInfo(name = "updated_at") val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "widget_versions",
    indices = [Index("widget_id"), Index("created_at")]
)
data class WidgetVersion(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    @ColumnInfo(name = "widget_id") val widgetId: String,
    @ColumnInfo(name = "version_label") val versionLabel: String,
    @ColumnInfo(name = "change_summary") val changeSummary: String = "",
    @ColumnInfo(name = "manifest_json") val manifestJson: String = "{}",
    @ColumnInfo(name = "widget_html") val widgetHtml: String = "",
    @ColumnInfo(name = "widget_css") val widgetCss: String = "",
    @ColumnInfo(name = "widget_js") val widgetJs: String = "",
    @ColumnInfo(name = "inputs_json") val inputsJson: String = "[]",
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)

// ---- Value types used across layers ----

@Serializable
data class WidgetManifest(
    val format: String = "slate-widget",
    val schemaVersion: Int = 1,
    val id: String = UUID.randomUUID().toString(),
    val name: String = "My Widget",
    val author: String = "",
    val version: String = "1.0.0",
    val defaultSize: String = BrandConfig.DEFAULT_SIZE,
    val supportedSizes: List<String> = BrandConfig.SUPPORTED_SIZES,
    val permissions: List<String> = emptyList(),
    val refreshMode: String = BrandConfig.RefreshMode.BALANCED.name,
    val allowRemix: Boolean = true
)

@Serializable
data class WidgetInputDef(
    val key: String,
    val label: String,
    val type: String,
    val defaultValue: String = "",
    val options: List<String> = emptyList(),
    val min: Double? = null,
    val max: Double? = null,
    val step: Double? = null
)

@Serializable
data class AssetEntry(
    val name: String,
    val base64: String,
    val mimeType: String = "image/png"
)
