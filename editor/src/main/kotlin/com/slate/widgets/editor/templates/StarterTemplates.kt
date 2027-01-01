package com.slate.widgets.editor.templates

import com.slate.widgets.coreconfig.BrandConfig
import com.slate.widgets.coremodel.Widget
import com.slate.widgets.coremodel.WidgetInputDef
import com.slate.widgets.databridge.SlateWidgetBundle
import com.slate.widgets.coremodel.WidgetManifest

data class StarterTemplate(
    val name: String,
    val description: String,
    val bundle: SlateWidgetBundle
)

object StarterTemplates {

    private val supportedSizes = listOf("1x1", "2x1", "2x2", "4x1", "4x2", "4x4")

    val all: List<StarterTemplate> = listOf(
        clockTemplate(),
        batteryRingTemplate(),
        weatherAqiTemplate(),
        nowPlayingTemplate(),
        habitCounterTemplate(),
        dailyChecklistTemplate()
    )

    private fun clockTemplate(): StarterTemplate {
        val manifest = WidgetManifest(
            name = "Clock",
            defaultSize = "4x2",
            supportedSizes = supportedSizes,
            permissions = emptyList(),
            refreshMode = BrandConfig.RefreshMode.BALANCED.name
        )
        val html = """
        <main>
          <div class="clock">
            <div class="time">{{time}}</div>
            <div class="date">{{date}}</div>
          </div>
        </main>
        """.trimStart()
        val css = """
        main { container-type: size; min-height: 100%; box-sizing: border-box; width: 100%; height: 100%; margin: 0; padding: 0; display: flex; flex-direction: column; align-items: center; justify-content: center; background: var(--surface); color: var(--on-surface); font-family: system-ui, sans-serif; }
        .time { font-size: 8cqmin; font-weight: 700; }
        .date { font-size: 2cqmin; margin-top: 4px; opacity: 0.8; }
        @media (max-width: 320px) { .time { font-size: 6cqmin; } }
        """.trimStart()
        val js = """
        // Clock widget — stateless, tokens injected by SlateTokenEngine
        """.trimStart()
        val inputs = emptyList<WidgetInputDef>()

        return StarterTemplate("Clock", "Analog/digital time and date widget.",
            SlateWidgetBundle(manifest, html, css, js, inputs, null, emptyList()))
    }

    private fun batteryRingTemplate(): StarterTemplate {
        val manifest = WidgetManifest(
            name = "Battery Ring",
            defaultSize = "2x2",
            supportedSizes = supportedSizes,
            permissions = listOf("battery"),
            refreshMode = BrandConfig.RefreshMode.BALANCED.name
        )
        val html = """
        <main>
          <div class="ring">
            <svg class="ring-bg" width="100%" height="100%"><circle cx="50%" cy="50%" r="40%"/></svg>
            <svg class="ring-progress" width="100%" height="100%"><circle class="progress" cx="50%" cy="50%" r="40%" stroke-dasharray="251" stroke-dashoffset="{{battery-offset}}"/></svg>
            <div class="pct">{{battery-pct}}</div>
          </div>
        </main>
        """.trimStart()
        val css = """
        main { container-type: size; min-height: 100%; box-sizing: border-box; width: 100%; height: 100%; margin: 0; padding: 0; display: flex; flex-direction: column; align-items: center; justify-content: center; background: var(--surface); color: var(--on-surface); }
        .ring { position: relative; width: 80%; height: 80%; }
        .pct { position: absolute; top: 50%; left: 50%; transform: translate(-50%, -50%); font-size: 6cqmin; font-weight: 700; }
        .progress { fill: none; stroke: var(--accent); stroke-width: 8; stroke-linecap: round; transform: rotate(-90deg); transform-origin: 50% 50%; }
        """.trimStart()
        val js = """
        // Battery ring — computes offset from battery-pct token
        """.trimStart()
        val inputs = emptyList<WidgetInputDef>()

        return StarterTemplate("Battery Ring", "Circular battery charge indicator.",
            SlateWidgetBundle(manifest, html, css, js, inputs, null, emptyList()))
    }

    private fun weatherAqiTemplate(): StarterTemplate {
        val manifest = WidgetManifest(
            name = "Weather + AQI",
            defaultSize = "4x2",
            supportedSizes = supportedSizes,
            permissions = listOf("weather", "location"),
            refreshMode = BrandConfig.RefreshMode.BALANCED.name
        )
        val html = """
        <main>
          <div class="weather">
            <div class="temp">{{weather}}</div>
            <div class="aqi">AQI {{aqi}}</div>
          </div>
        </main>
        """.trimStart()
        val css = """
        main { container-type: size; min-height: 100%; box-sizing: border-box; width: 100%; height: 100%; margin: 0; padding: 0; display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 8px; background: var(--surface); color: var(--on-surface); font-family: system-ui, sans-serif; }
        .temp { font-size: 8cqmin; font-weight: 700; }
        .aqi { font-size: 3cqmin; opacity: 0.8; }
        """.trimStart()
        val js = """
        // Weather + AQI — tokens injected by SlateTokenEngine
        """.trimStart()
        val inputs = emptyList<WidgetInputDef>()

        return StarterTemplate("Weather + AQI", "Current temperature and air quality.",
            SlateWidgetBundle(manifest, html, css, js, inputs, null, emptyList()))
    }

    private fun nowPlayingTemplate(): StarterTemplate {
        val manifest = WidgetManifest(
            name = "Now Playing",
            defaultSize = "4x2",
            supportedSizes = supportedSizes,
            permissions = listOf("media", "notifications"),
            refreshMode = BrandConfig.RefreshMode.ON_TAP.name
        )
        val html = """
        <main>
          <div class="nowplaying" data-slate-action="play-pause" id="btn-play">
            <div class="title">{{now-playing}}</div>
            <div class="controls">⏯</div>
          </div>
        </main>
        """.trimStart()
        val css = """
        main { container-type: size; min-height: 100%; box-sizing: border-box; width: 100%; height: 100%; margin: 0; padding: 0; display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 8px; background: var(--surface); color: var(--on-surface); font-family: system-ui, sans-serif; cursor: pointer; }
        .title { font-size: 5cqmin; font-weight: 600; text-align: center; }
        .controls { font-size: 6cqmin; }
        """.trimStart()
        val js = """
        // Now playing — tap to play/pause via data-slate-action
        """.trimStart()
        val inputs = emptyList<WidgetInputDef>()

        return StarterTemplate("Now Playing", "Media playback controls and now-playing info.",
            SlateWidgetBundle(manifest, html, css, js, inputs, null, emptyList()))
    }

    private fun habitCounterTemplate(): StarterTemplate {
        val manifest = WidgetManifest(
            name = "Habit Counter",
            defaultSize = "2x2",
            supportedSizes = supportedSizes,
            permissions = emptyList(),
            refreshMode = BrandConfig.RefreshMode.ON_TAP.name
        )
        val html = """
        <main>
          <div class="counter">
            <div class="label">{{habit-name}}</div>
            <div class="count" data-slate-action="text-input:habit-count" id="btn-count">{{habit-count}}</div>
          </div>
        </main>
        """.trimStart()
        val css = """
        main { container-type: size; min-height: 100%; box-sizing: border-box; width: 100%; height: 100%; margin: 0; padding: 0; display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 8px; background: var(--surface); color: var(--on-surface); font-family: system-ui, sans-serif; }
        .label { font-size: 3cqmin; }
        .count { font-size: 10cqmin; font-weight: 800; cursor: pointer; }
        """.trimStart()
        val js = """
        // Habit counter — tap to input count via SlateQuickInputActivity
        """.trimStart()
        val inputs = listOf(
            WidgetInputDef(key = "habit-name", label = "Habit name", type = "text", defaultValue = "Habit"),
            WidgetInputDef(key = "habit-count", label = "Count", type = "number", defaultValue = "0")
        )

        return StarterTemplate("Habit Counter", "Tap-to-increment habit tracker.",
            SlateWidgetBundle(manifest, html, css, js, inputs, null, emptyList()))
    }

    private fun dailyChecklistTemplate(): StarterTemplate {
        val manifest = WidgetManifest(
            name = "Daily Checklist",
            defaultSize = "4x2",
            supportedSizes = supportedSizes,
            permissions = emptyList(),
            refreshMode = BrandConfig.RefreshMode.ON_TAP.name
        )
        val html = """
        <main data-slate-scroll="list">
          <div class="title">Today</div>
          <div class="list" data-slate-stack>
            <div class="item">☐ {{item-1}}</div>
            <div class="item">☐ {{item-2}}</div>
            <div class="item">☐ {{item-3}}</div>
          </div>
        </main>
        """.trimStart()
        val css = """
        main { container-type: size; min-height: 100%; box-sizing: border-box; width: 100%; height: 100%; margin: 0; padding: 12px; display: flex; flex-direction: column; gap: 6px; background: var(--surface); color: var(--on-surface); font-family: system-ui, sans-serif; overflow: auto; }
        .title { font-size: 4cqmin; font-weight: 700; }
        .item { font-size: 3.5cqmin; padding: 6px; border-bottom: 1px solid var(--md-surface-container); }
        .list { display: flex; flex-direction: column; gap: 4px; }
        """.trimStart()
        val js = """
        // Daily checklist — declarative scrolling/stacking via data-slate-scroll
        """.trimStart()
        val inputs = listOf(
            WidgetInputDef(key = "item-1", label = "Item 1", type = "text", defaultValue = ""),
            WidgetInputDef(key = "item-2", label = "Item 2", type = "text", defaultValue = ""),
            WidgetInputDef(key = "item-3", label = "Item 3", type = "text", defaultValue = "")
        )

        return StarterTemplate("Daily Checklist", "Simple daily task checklist.",
            SlateWidgetBundle(manifest, html, css, js, inputs, null, emptyList()))
    }

    /** Convert a starter template to a persisted Widget entity. */
    fun toWidget(template: StarterTemplate): Widget {
        val m = template.bundle.manifest
        return Widget(
            name = m.name,
            author = m.author,
            version = m.version,
            defaultSize = m.defaultSize,
            supportedSizes = m.supportedSizes.joinToString(","),
            permissions = m.permissions.joinToString(","),
            refreshMode = m.refreshMode,
            allowRemix = m.allowRemix,
            manifestJson = m.toString(),
            widgetHtml = template.bundle.html,
            widgetCss = template.bundle.css,
            widgetJs = template.bundle.js,
            inputsJson = template.bundle.inputs.toString(),
            previewPng = "",
            assetsJson = "{}"
        )
    }
}
