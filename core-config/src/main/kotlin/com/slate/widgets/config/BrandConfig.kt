package com.slate.widgets.config

/**
 * Single source of truth for Slate brand & contract constants.
 * All filenames, MIME types, attributes, deep links, and services derive from here.
 */
object BrandConfig {
    const val APP_NAME = "Slate"
    const val PACKAGE_ID = "com.slate.widgets"
    const val FILE_EXT = ".slate"
    const val BACKUP_EXT = ".slate-backup.zip"
    const val MIME_TYPE = "application/vnd.slate.widget+zip"
    const val DEEP_LINK_SCHEME = "slate"
    const val DEEP_LINK_IMPORT_HOST = "import"
    const val DEEP_LINK_IMPORT_PREFIX = "$DEEP_LINK_SCHEME://$DEEP_LINK_IMPORT_HOST?payload="
    const val ATTR_PREFIX = "data-slate-"
    const val ATTR_ACTION = "${ATTR_PREFIX}action"
    const val ATTR_BLOCK_ID = "${ATTR_PREFIX}block-id"
    const val ATTR_SCROLL = "${ATTR_PREFIX}scroll"
    const val ATTR_STACK = "${ATTR_PREFIX}stack"
    const val JS_BRIDGE = "window.slate"
    const val SPEC_FILENAME = "slate-ai-spec.txt"
    const val SPEC_BASE_URL = "https://krishna000627-pixel.github.io/slate"
    const val SPEC_URL = "$SPEC_BASE_URL/$SPEC_FILENAME"
    const val SPEC_FULL_URL = "$SPEC_BASE_URL/llms-full.txt"

    const val MANIFEST_FILE = "manifest.json"
    const val HTML_FILE = "widget.html"
    const val CSS_FILE = "widget.css"
    const val JS_FILE = "widget.js"
    const val INPUTS_FILE = "inputs.json"
    const val PREVIEW_FILE = "preview.png"
    const val ASSETS_DIR = "assets"

    const val MAX_INPUTS = 16
    const val MAX_LIST_FIELDS = 12
    const val MAX_LIST_ITEMS = 50
    const val MAX_SELECT_OPTIONS = 16
    const val MAX_TAP_TARGETS = 10
    const val MAX_QUICK_INPUT_CHARS = 500

    val ALLOWED_SIZES = listOf("1x1", "2x1", "2x2", "4x1", "4x2", "4x4")

    val ALLOWED_PERMISSIONS = setOf(
        "time", "calendar", "battery", "device", "usage", "weather",
        "network", "media", "notifications", "bluetooth", "location",
        "health", "sensors", "theme", "local-state"
    )

    val BUILT_IN_ACTIONS = setOf(
        "block-open",
        "refresh",
        "play-pause",
        "next",
        "previous",
        "timer-start",
        "timer-pause",
        "timer-reset",
        "timer-toggle",
        "torch",
        "open-url"
    )

    val ACTION_PREFIXES = listOf(
        "open-app:",
        "api:",
        "text-input:",
        "broadcast:",
        "tone:"
    )

    val KNOWN_TOKENS = setOf(
        // Time & Calendar
        "time", "time-12h", "time-24h", "hour", "minute", "ampm",
        "date", "day", "day-short", "month", "month-short", "year",
        "day-progress", "day-progress-pct", "next-alarm",
        "next-event", "next-event-time", "events-today", "free-until",
        "agenda-1", "agenda-2", "agenda-3", "agenda-4", "agenda-5",
        "agenda-6", "agenda-7", "agenda-8", "agenda-9", "agenda-10",
        // Battery & Device
        "battery", "battery-pct", "battery-state", "battery-temp",
        "battery-voltage", "battery-health", "battery-cycles", "charging",
        "storage-used", "storage-free", "storage-pct",
        "ram-used", "ram-total", "ram-pct",
        "screen-time", "top-app-1", "top-app-2", "top-app-3",
        "device-model", "os-version", "uptime",
        // Weather & Web
        "temp", "temp-c", "temp-f", "weather-condition", "weather-icon",
        "humidity", "wind", "aqi", "aqi-label", "city", "uv-index",
        "forecast-1", "forecast-2", "forecast-3", "forecast-4",
        // Media & Notifications
        "media-title", "media-artist", "media-album", "media-playing",
        "media-progress", "media-duration", "media-art",
        "notif-count", "unread-count",
        // Connectivity & Bluetooth
        "wifi-ssid", "wifi-state", "cell-type", "vpn-state", "data-used",
        "bt-device", "bt-battery", "earbuds-left", "earbuds-right", "earbuds-case",
        // Health & Sensors
        "steps", "steps-goal", "steps-pct", "sleep", "heart-rate", "hrv",
        "hydration", "calories", "light-lux", "pressure", "heading",
        // Theme & Material You
        "dark-mode", "font-scale", "accent",
        "wallpaper-primary", "wallpaper-secondary", "wallpaper-tertiary"
    )
}
