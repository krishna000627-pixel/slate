package com.slate.widgets.services.ui

import android.app.Activity
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.slate.widgets.coreconfig.BrandConfig
import com.slate.widgets.services.R

class SlateQuickInputActivity : Activity() {

    private lateinit var inputEdit: EditText
    private lateinit var charCount: TextView
    private lateinit var saveBtn: Button

    private var instanceId: String = ""
    private var inputKey: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Translucent overlay sheet
        window.addFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
        window.addFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS)
        window.clearFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)

        setContentView(R.layout.activity_quick_input)

        instanceId = intent.getStringExtra(BrandConfig.EXTRA_INSTANCE_ID) ?: ""
        inputKey = intent.getStringExtra(BrandConfig.EXTRA_INPUT_KEY) ?: ""

        inputEdit = findViewById(R.id.quick_input_edit)
        charCount = findViewById(R.id.quick_input_char_count)
        saveBtn = findViewById(R.id.quick_input_save)

        val title = findViewById<TextView>(R.id.quick_input_title)
        title.text = "Enter $inputKey"

        inputEdit.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val len = s?.length ?: 0
                charCount.text = "$len/${BrandConfig.MAX_TEXT_INPUT_CHARS}"
                saveBtn.isEnabled = len > 0 && len <= BrandConfig.MAX_TEXT_INPUT_CHARS
            }
        })

        saveBtn.setOnClickListener {
            val value = inputEdit.text.toString().trim()
            if (value.isNotEmpty() && value.length <= BrandConfig.MAX_TEXT_INPUT_CHARS) {
                // Persist via shared prefs keyed by instance + input key
                val prefs = getSharedPreferences("slate_input_values", MODE_PRIVATE)
                prefs.edit().putString("$instanceId.$inputKey", value).apply()
                Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show()
                setResult(RESULT_OK)
                finish()
            }
        }
    }
}
