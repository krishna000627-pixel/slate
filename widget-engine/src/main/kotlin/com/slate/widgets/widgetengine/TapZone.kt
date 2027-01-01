package com.slate.widgets.widgetengine

data class TapZone(
    val targetId: String,
    val action: String,
    val left: Int,
    val top: Int,
    val right: Int,
    val bottom: Int
)
