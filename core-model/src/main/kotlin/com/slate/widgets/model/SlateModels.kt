package com.slate.widgets.model

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonNames

@Serializable
data class SlateManifest(
    val format: String = "slate-widget",
    val schemaVersion: Int = 1,
    val id: String,
    val name: String,
    val author: String = "You",
    val authorHandle: String = "",
    val version: String = "1.0.0",
    val defaultSize: String = "4x2",
    val supportedSizes: List<String> = listOf("1x1", "2x2", "4x2", "4x4"),
    val permissions: List<String> = emptyList(),
    val refreshMode: String = RefreshMode.BALANCED.key,
    val allowRemix: Boolean = true,
    val category: String = "Utilities",
    val description: String = "",
    val widgetInfo: String = "",
    val isMotion: Boolean = false,
    val badges: List<String> = emptyList(),
    val accentHex: String = "#A78BFA"
)

enum class RefreshMode(val key: String, val label: String, val intervalMinutes: Long) {
    ON_TAP("on-tap", "On tap", 0L),
    BATTERY_SAVER("battery-saver", "Battery saver (60m)", 60L),
    BALANCED("balanced", "Balanced (15m)", 15L),
    CHARGING_LIVE("charging-live", "Charging live", 5L);

    companion object {
        fun fromKey(key: String): RefreshMode = entries.find { it.key == key } ?: BALANCED
    }
}

@Serializable
enum class InputType {
    text, number, toggle, select, color, date, timezone, url, image, list, secret
}

@Serializable
data class SlateInputDefinition(
    val key: String,
    val label: String,
    val type: InputType = InputType.text,
    @OptIn(ExperimentalSerializationApi::class)
    @JsonNames("default", "defaultValue")
    val defaultValue: String = "",
    val description: String = "",
    val options: List<String> = emptyList(),
    val fields: List<String> = emptyList()
)

@Serializable
data class SlateInputsSchema(
    val inputs: List<SlateInputDefinition> = emptyList()
)

@Serializable
data class SlateWidgetPackage(
    val manifest: SlateManifest,
    val html: String,
    val css: String,
    val js: String = "",
    val inputsSchema: SlateInputsSchema = SlateInputsSchema(),
    val inputValues: Map<String, String> = emptyMap(),
    val assets: Map<String, ByteArray> = emptyMap(),
    val previewPng: ByteArray? = null,
    val updatedAtMillis: Long = System.currentTimeMillis(),
    val isPinned: Boolean = false,
    val isFavorite: Boolean = false,
    val verifiedCreator: Boolean = false,
    val followersLabel: String = "",
    val primaryInputKey: String? = null
)

@Serializable
data class SlateVersionSnapshot(
    val id: Long = 0,
    val widgetId: String,
    val label: String,
    val html: String,
    val css: String,
    val js: String,
    val inputsJson: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Serializable
data class SlateCollection(
    val id: String,
    val title: String,
    val description: String,
    val creatorName: String = "You",
    val creatorHandle: String = "",
    val accentHex: String = "#A78BFA",
    val backdropStartHex: String = "#46386D",
    val backdropMidHex: String = "#232B3A",
    val backdropEndHex: String = "#2F595E",
    val visibility: String = "public",
    val tags: List<String> = emptyList(),
    val featuredHeroIds: List<String> = emptyList(),
    val widgetIds: List<String> = emptyList(),
    val isUserCreated: Boolean = false
)

enum class WidgetSize(val key: String, val label: String, val widthDp: Int, val heightDp: Int) {
    S_1X1("1x1", "1×1", 80, 80),
    S_2X1("2x1", "2×1", 160, 80),
    S_2X2("2x2", "2×2", 160, 160),
    S_4X1("4x1", "4×1", 320, 80),
    S_4X2("4x2", "4×2", 320, 160),
    S_4X4("4x4", "4×4", 320, 320);

    companion object {
        fun fromKey(key: String): WidgetSize = entries.find { it.key == key } ?: S_2X2
    }
}

enum class LintSeverity { ERROR, WARNING, INFO }

data class SlateLintIssue(
    val code: String,
    val file: String,
    val line: Int,
    val message: String,
    val severity: LintSeverity,
    val autoFixLabel: String? = null
)

@Serializable
data class UserPreferences(
    val onboardingCompleted: Boolean = false,
    val tempUnit: String = "°C",
    val timeFormat: String = "12h",
    val weekStarts: String = "Mon",
    val distanceUnit: String = "km",
    val interests: Set<String> = setOf("Clock", "Weather", "Battery", "Music", "Fitness"),
    val darkMode: Boolean = true,
    val hideCodeReference: Boolean = false,
    val aiProvider: String = "gemini",
    val aiModel: String = "gemini-2.0-flash",
    val aiBaseUrl: String = "",
    val displayName: String = "Slate Creator",
    val userHandle: String = "@creator",
    val creatorBio: String = "Crafting custom LCD-tuned Android widgets with Slate.",
    val draftHomePrompt: String = "",
    val lastEditedWidgetId: String = ""
)

data class DiffLine(
    val text: String,
    val type: DiffLineType
)

enum class DiffLineType { CONTEXT, ADD, REMOVE }
