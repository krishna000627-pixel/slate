package com.slate.widgets.services

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.text.InputFilter
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import com.slate.widgets.config.BrandConfig
import com.slate.widgets.data.SlateDatabase
import com.slate.widgets.data.SlateZipCodec
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString

/**
 * Lightweight translucent overlay activity launched by `data-slate-action="text-input:<name>"`.
 * Captures up to 500 chars and persists straight into the target Input key.
 */
class SlateQuickInputActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val inputKey = intent.getStringExtra(EXTRA_INPUT_KEY).orEmpty().ifBlank { "note" }
        val widgetId = intent.getStringExtra(EXTRA_WIDGET_ID).orEmpty()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#B80B0A10"))
            setPadding(48, 48, 48, 48)
        }

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#1B1A24"))
            setPadding(48, 40, 48, 40)
        }

        val title = TextView(this).apply {
            text = "Update $inputKey"
            textSize = 18f
            setTextColor(Color.parseColor("#F5F4F8"))
        }

        val edit = EditText(this).apply {
            hint = "Type up to ${BrandConfig.MAX_QUICK_INPUT_CHARS} chars…"
            setTextColor(Color.parseColor("#F5F4F8"))
            setHintTextColor(Color.parseColor("#6F6C80"))
            filters = arrayOf(InputFilter.LengthFilter(BrandConfig.MAX_QUICK_INPUT_CHARS))
        }

        val saveBtn = Button(this).apply {
            text = "Save to widget"
            setBackgroundColor(Color.parseColor("#A78BFA"))
            setTextColor(Color.parseColor("#0E0B1A"))
            setOnClickListener {
                val value = edit.text.toString().trim()
                if (widgetId.isNotBlank()) {
                    CoroutineScope(Dispatchers.IO).launch {
                        val dao = SlateDatabase.getInstance(applicationContext).draftDao()
                        dao.getById(widgetId)?.let { draft ->
                            val map = runCatching {
                                SlateZipCodec.json.decodeFromString<Map<String, String>>(draft.inputValuesJson)
                            }.getOrDefault(emptyMap()).toMutableMap()
                            map[inputKey] = value
                            dao.upsert(
                                draft.copy(
                                    inputValuesJson = SlateZipCodec.json.encodeToString(map),
                                    updatedAtMillis = System.currentTimeMillis()
                                )
                            )
                        }
                        BaseSlateWidgetProvider.refreshAll(applicationContext)
                    }
                }
                finish()
            }
        }

        card.addView(title)
        card.addView(edit)
        card.addView(saveBtn)
        root.addView(card)
        setContentView(root)
    }

    companion object {
        const val EXTRA_INPUT_KEY = "slate_input_key"
        const val EXTRA_WIDGET_ID = "slate_widget_id"
    }
}
