package com.slate.widgets.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.slate.widgets.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.slateDataStore by preferencesDataStore(name = "slate_prefs")

class SlatePreferencesStore(private val context: Context) {

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val TEMP_UNIT = stringPreferencesKey("temp_unit")
        val TIME_FORMAT = stringPreferencesKey("time_format")
        val WEEK_STARTS = stringPreferencesKey("week_starts")
        val DISTANCE_UNIT = stringPreferencesKey("distance_unit")
        val INTERESTS = stringSetPreferencesKey("interests")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val HIDE_CODE_REF = booleanPreferencesKey("hide_code_ref")
        val AI_PROVIDER = stringPreferencesKey("ai_provider")
        val AI_MODEL = stringPreferencesKey("ai_model")
        val AI_BASE_URL = stringPreferencesKey("ai_base_url")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val USER_HANDLE = stringPreferencesKey("user_handle")
        val CREATOR_BIO = stringPreferencesKey("creator_bio")
        val DRAFT_HOME_PROMPT = stringPreferencesKey("draft_home_prompt")
        val LAST_EDITED_WIDGET_ID = stringPreferencesKey("last_edited_widget_id")
    }

    val preferences: Flow<UserPreferences> = context.slateDataStore.data.map { p ->
        UserPreferences(
            onboardingCompleted = p[Keys.ONBOARDING_COMPLETED] ?: false,
            tempUnit = p[Keys.TEMP_UNIT] ?: "°C",
            timeFormat = p[Keys.TIME_FORMAT] ?: "12h",
            weekStarts = p[Keys.WEEK_STARTS] ?: "Mon",
            distanceUnit = p[Keys.DISTANCE_UNIT] ?: "km",
            interests = p[Keys.INTERESTS] ?: setOf("Clock", "Weather", "Battery", "Music", "Fitness"),
            darkMode = p[Keys.DARK_MODE] ?: true,
            hideCodeReference = p[Keys.HIDE_CODE_REF] ?: false,
            aiProvider = p[Keys.AI_PROVIDER] ?: "gemini",
            aiModel = p[Keys.AI_MODEL] ?: "gemini-2.0-flash",
            aiBaseUrl = p[Keys.AI_BASE_URL] ?: "",
            displayName = p[Keys.DISPLAY_NAME] ?: "Slate Creator",
            userHandle = p[Keys.USER_HANDLE] ?: "@creator",
            creatorBio = p[Keys.CREATOR_BIO] ?: "Crafting custom LCD-tuned Android widgets with Slate.",
            draftHomePrompt = p[Keys.DRAFT_HOME_PROMPT] ?: "",
            lastEditedWidgetId = p[Keys.LAST_EDITED_WIDGET_ID] ?: ""
        )
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.slateDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun updateUnits(temp: String, time: String, weekStarts: String, distance: String) {
        context.slateDataStore.edit {
            it[Keys.TEMP_UNIT] = temp
            it[Keys.TIME_FORMAT] = time
            it[Keys.WEEK_STARTS] = weekStarts
            it[Keys.DISTANCE_UNIT] = distance
        }
    }

    suspend fun updateInterests(interests: Set<String>) {
        context.slateDataStore.edit { it[Keys.INTERESTS] = interests }
    }

    suspend fun setDarkMode(dark: Boolean) {
        context.slateDataStore.edit { it[Keys.DARK_MODE] = dark }
    }

    suspend fun setHideCodeReference(hide: Boolean) {
        context.slateDataStore.edit { it[Keys.HIDE_CODE_REF] = hide }
    }

    suspend fun updateAiConfig(provider: String, model: String, baseUrl: String) {
        context.slateDataStore.edit {
            it[Keys.AI_PROVIDER] = provider
            it[Keys.AI_MODEL] = model
            it[Keys.AI_BASE_URL] = baseUrl
        }
    }

    suspend fun updateProfile(displayName: String, userHandle: String, creatorBio: String = "") {
        context.slateDataStore.edit {
            it[Keys.DISPLAY_NAME] = displayName.trim().ifBlank { "Slate Creator" }
            val cleanHandle = userHandle.trim().removePrefix("@").ifBlank { "creator" }
            it[Keys.USER_HANDLE] = "@$cleanHandle"
            if (creatorBio.isNotBlank()) {
                it[Keys.CREATOR_BIO] = creatorBio.trim()
            }
        }
    }

    suspend fun saveDraftHomePrompt(prompt: String) {
        context.slateDataStore.edit { it[Keys.DRAFT_HOME_PROMPT] = prompt }
    }

    suspend fun setLastEditedWidgetId(id: String) {
        context.slateDataStore.edit { it[Keys.LAST_EDITED_WIDGET_ID] = id }
    }
}
