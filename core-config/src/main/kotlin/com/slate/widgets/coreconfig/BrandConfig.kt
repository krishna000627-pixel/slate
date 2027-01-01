package com.slate.widgets.coreconfig

object BrandConfig {
    // App identity
    const val APP_NAME = "Slate"
    const val PACKAGE_ID = "com.slate.widgets"

    // File formats
    const val FILE_EXT = ".slate"
    const val BACKUP_EXT = ".slate-backup.zip"
    const val MIME_TYPE = "application/vnd.slate.widget+zip"

    // Deep links
    const val DEEP_LINK_SCHEME = "slate"
    const val DEEP_LINK_HOST = "com.slate.widgets"
    const val DEEP_LINK_IMPORT_PATH = "/import"

    // Attribute prefix for widget markup
    const val ATTR_PREFIX = "data-slate-"

    // JS bridge exposed to widget HTML/JS
    const val JS_BRIDGE = "window.slate"

    // Spec filename for AI generation
    const val SPEC_FILENAME = "slate-ai-spec.txt"

    // Hosted full specification (web) — in-app prompt stays short and points here
    const val SPEC_RAW_URL =
        "https://raw.githubusercontent.com/krishna000627-pixel/slate/main/SLATE_AI_SPEC.md"

    // Archive entry names (ZIP root — no wrapper folder)
    const val ENTRY_MANIFEST = "manifest.json"
    const val ENTRY_HTML = "widget.html"
    const val ENTRY_CSS = "widget.css"
    const val ENTRY_JS = "widget.js"
    const val ENTRY_INPUTS = "inputs.json"
    const val ENTRY_PREVIEW = "preview.png"
    const val ENTRY_ASSETS_DIR = "assets"

    // Supported widget sizes (columns x rows)
    val SUPPORTED_SIZES = listOf("1x1", "2x1", "2x2", "4x1", "4x2", "4x4")

    // Refresh modes (minutes)
    enum class RefreshMode(val minutes: Long) {
        ON_TAP(-1),          // refresh only on user tap
        BATTERY_SAVER(60),   // 60 minutes
        BALANCED(15),        // 15 minutes
        CHARGING_LIVE(0)     // live while charging
    }

    // Max constraints per manifest.json spec
    const val MAX_INPUTS = 16
    const val MAX_LIST_FIELDS = 12
    const val MAX_LIST_ITEMS = 50
    const val MAX_SELECT_OPTIONS = 16
    const val MAX_TEXT_INPUT_CHARS = 500
    const val MAX_TAP_TARGETS = 10

    // Default size
    const val DEFAULT_SIZE = "4x2"

    // Deep link helper
    fun importDeepLink(payload: String): String = "$DEEP_LINK_SCHEME://$DEEP_LINK_HOST$DEEP_LINK_IMPORT_PATH?payload=$payload"

    // Intent action for internal widget refresh broadcasts
    const val ACTION_REFRESH_WIDGET = "${PACKAGE_ID}.action.REFRESH_WIDGET"
    const val ACTION_WIDGET_TAP = "${PACKAGE_ID}.action.WIDGET_TAP"
    const val ACTION_QUICK_INPUT = "${PACKAGE_ID}.action.QUICK_INPUT"

    // Extras keys
    const val EXTRA_WIDGET_ID = "${PACKAGE_ID}.extra.WIDGET_ID"
    const val EXTRA_INSTANCE_ID = "${PACKAGE_ID}.extra.INSTANCE_ID"
    const val EXTRA_ACTION = "${PACKAGE_ID}.extra.ACTION"
    const val EXTRA_INPUT_KEY = "${PACKAGE_ID}.extra.INPUT_KEY"
    const val EXTRA_INPUT_VALUE = "${PACKAGE_ID}.extra.INPUT_VALUE"
    const val EXTRA_TAP_TARGET_ID = "${PACKAGE_ID}.extra.TAP_TARGET_ID"
    const val EXTRA_SNAPSHOT_ID = "${PACKAGE_ID}.extra.SNAPSHOT_ID"
}
