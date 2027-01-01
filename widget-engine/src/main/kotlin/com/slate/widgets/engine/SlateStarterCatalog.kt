package com.slate.widgets.engine

import com.slate.widgets.model.InputType
import com.slate.widgets.model.SlateCollection
import com.slate.widgets.model.SlateInputDefinition
import com.slate.widgets.model.SlateInputsSchema
import com.slate.widgets.model.SlateManifest
import com.slate.widgets.model.SlateWidgetPackage

/**
 * 6 rich offline starter widgets + curated Slate Collections following
 * the AI Collection Builder spec (featuredHeroIds, backdropGradient, badges, widgetInfo).
 */
object SlateStarterCatalog {

    val starters: List<SlateWidgetPackage> = listOf(
        // 1. Minimal Clock + Day Progress
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "starter-clock-progress",
                name = "Horizon Clock",
                author = "Slate Originals",
                authorHandle = "@slate",
                defaultSize = "4x2",
                supportedSizes = listOf("2x2", "4x2", "4x4"),
                permissions = listOf("time", "local-state"),
                category = "Clock",
                description = "Crisp time with a live day-progress bar.",
                widgetInfo = "Displays local time, date, and a glowing horizon progress bar showing how much of your day has elapsed. Tap the widget to refresh immediately. Works 100% offline.",
                isMotion = false,
                badges = listOf("Offline", "Fast Path"),
                accentHex = "#A78BFA"
            ),
            html = """
                <main data-slate-action="block-open" class="card">
                  <div data-slate-block-id="hdr" class="row">
                    <span class="label">{{date}}</span>
                    <span class="chip">{{day-progress-pct}}</span>
                  </div>
                  <div data-slate-block-id="clock" class="time">{{time}}</div>
                  <div data-slate-block-id="bar" class="track">
                    <div class="fill"></div>
                  </div>
                </main>
            """.trimIndent(),
            css = """
                main.card {
                  container-type: size;
                  min-height: 100%;
                  padding: 12cqmin;
                  border-radius: 18cqmin;
                  background: #16151E;
                  color: #F5F4F8;
                  display: flex;
                  flex-direction: column;
                  justify-content: space-between;
                  border: 1px solid rgba(255,255,255,0.08);
                }
                .row { display: flex; justify-content: space-between; align-items: center; }
                .label { font-size: 9cqmin; color: #A4A1B5; font-weight: 500; }
                .chip { font-size: 8cqmin; color: #CCFF3F; font-family: monospace; }
                .time { font-size: 32cqmin; font-weight: 700; letter-spacing: -0.04em; }
                .track { height: 6cqmin; border-radius: 99px; background: #2B2938; overflow: hidden; }
                .fill { height: 100%; width: calc(var(--day-progress) * 100%); background: linear-gradient(90deg, #A78BFA, #CCFF3F); border-radius: 99px; }
            """.trimIndent(),
            verifiedCreator = true,
            followersLabel = "18.4k"
        ),

        // 2. Lime Battery Ring
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "starter-battery-ring",
                name = "Volt Battery Ring",
                author = "Kaito UI",
                authorHandle = "@kaito",
                defaultSize = "2x2",
                supportedSizes = listOf("1x1", "2x2", "4x2"),
                permissions = listOf("battery", "device"),
                category = "Battery",
                description = "Conic lime battery ring with temp & health.",
                widgetInfo = "Uses live Android battery telemetry to draw a high-contrast conic-gradient charge ring with temperature and charging status. Updates automatically on balanced battery-saver schedules.",
                isMotion = true,
                badges = listOf("Motion", "Live"),
                accentHex = "#CCFF3F"
            ),
            html = """
                <main data-slate-action="refresh" class="card">
                  <div class="ring">
                    <div class="inner">
                      <span class="pct">{{battery-pct}}</span>
                      <span class="sub">{{battery-state}}</span>
                    </div>
                  </div>
                </main>
            """.trimIndent(),
            css = """
                main.card {
                  container-type: size;
                  min-height: 100%;
                  display: grid;
                  place-items: center;
                  background: #0E0D14;
                  border-radius: 20cqmin;
                  padding: 10cqmin;
                  border: 1px solid rgba(255,255,255,0.08);
                }
                .ring {
                  width: 76cqmin;
                  height: 76cqmin;
                  border-radius: 50%;
                  background: conic-gradient(var(--accent, #CCFF3F) calc(var(--battery, 0.82) * 360deg), #262533 0);
                  display: grid;
                  place-items: center;
                }
                .inner {
                  width: 58cqmin;
                  height: 58cqmin;
                  border-radius: 50%;
                  background: #16151E;
                  display: flex;
                  flex-direction: column;
                  align-items: center;
                  justify-content: center;
                }
                .pct { font-size: 18cqmin; font-weight: 700; color: #F5F4F8; font-family: monospace; }
                .sub { font-size: 7cqmin; color: #A4A1B5; margin-top: 2cqmin; }
            """.trimIndent(),
            verifiedCreator = true,
            followersLabel = "9.2k"
        ),

        // 3. Weather + AQI Glass Card
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "starter-weather-aqi",
                name = "Glass Forecast",
                author = "Nora Chen",
                authorHandle = "@norachen",
                defaultSize = "4x2",
                supportedSizes = listOf("2x2", "4x2", "4x4"),
                permissions = listOf("weather", "location", "network"),
                category = "Weather",
                description = "Frosted forecast card with AQI & humidity.",
                widgetInfo = "Displays current temperature, condition summary, wind, and air quality index in a frosted glass layout. Detects backdrop-filter for automatic wallpaper blur behind the widget. Falls back to the last cached reading offline.",
                isMotion = false,
                badges = listOf("Live API", "Frosted"),
                accentHex = "#60A5FA"
            ),
            inputsSchema = SlateInputsSchema(
                inputs = listOf(
                    SlateInputDefinition(
                        key = "city",
                        label = "City",
                        type = InputType.text,
                        defaultValue = "Local"
                    )
                )
            ),
            inputValues = mapOf("city" to "Local"),
            html = """
                <main data-slate-action="refresh" class="glass">
                  <div class="top">
                    <div>
                      <div class="temp">{{temp}}</div>
                      <div class="cond">{{weather-condition}} · {{city}}</div>
                    </div>
                    <div class="aqi">AQI {{aqi}} · {{aqi-label}}</div>
                  </div>
                  <div class="metrics">
                    <span>Humidity {{humidity}}</span>
                    <span>Wind {{wind}}</span>
                    <span>UV {{uv-index}}</span>
                  </div>
                </main>
            """.trimIndent(),
            css = """
                main.glass {
                  container-type: size;
                  min-height: 100%;
                  padding: 12cqmin;
                  border-radius: 18cqmin;
                  background: rgba(28, 30, 48, 0.72);
                  backdrop-filter: blur(22px);
                  border: 1px solid rgba(255,255,255,0.12);
                  color: #F5F4F8;
                  display: flex;
                  flex-direction: column;
                  justify-content: space-between;
                }
                .top { display: flex; justify-content: space-between; align-items: flex-start; }
                .temp { font-size: 30cqmin; font-weight: 700; letter-spacing: -0.04em; }
                .cond { font-size: 9cqmin; color: #A4A1B5; }
                .aqi { font-size: 8cqmin; color: #4ADE80; background: rgba(74,222,128,0.14); padding: 3cqmin 6cqmin; border-radius: 99px; }
                .metrics { display: flex; gap: 8cqmin; font-size: 8cqmin; color: #C5C2D6; }
            """.trimIndent(),
            primaryInputKey = "city",
            verifiedCreator = true,
            followersLabel = "14.8k"
        ),

        // 4. Wavy Now Playing Media Player
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "starter-now-playing",
                name = "Wavy Player",
                author = "Slate Originals",
                authorHandle = "@slate",
                defaultSize = "4x2",
                supportedSizes = listOf("4x1", "4x2"),
                permissions = listOf("media", "notifications"),
                category = "Media",
                description = "Live track controls with wavy progress accent.",
                widgetInfo = "Connects to Slate's NotificationListenerService to read song title, artist, and playback state only (never private message text). Includes single-tap previous, play/pause, and next controls.",
                isMotion = true,
                badges = listOf("Motion", "Interactive"),
                accentHex = "#A78BFA"
            ),
            html = """
                <main data-slate-action="block-open" class="player">
                  <div class="meta">
                    <div class="title">{{media-title}}</div>
                    <div class="artist">{{media-artist}}</div>
                  </div>
                  <div class="controls">
                    <button data-slate-action="previous">⏮</button>
                    <button class="play" data-slate-action="play-pause">⏯</button>
                    <button data-slate-action="next">⏭</button>
                  </div>
                </main>
            """.trimIndent(),
            css = """
                main.player {
                  container-type: size;
                  min-height: 100%;
                  padding: 12cqmin;
                  border-radius: 18cqmin;
                  background: linear-gradient(135deg, #271E3E, #16151E);
                  color: #F5F4F8;
                  display: flex;
                  flex-direction: column;
                  justify-content: space-between;
                  border: 1px solid rgba(167,139,250,0.22);
                }
                .title { font-size: 13cqmin; font-weight: 700; }
                .artist { font-size: 9cqmin; color: #A4A1B5; margin-top: 2cqmin; }
                .controls { display: flex; gap: 6cqmin; align-items: center; }
                button { border: none; background: #2B2938; color: #F5F4F8; border-radius: 99px; width: 22cqmin; height: 22cqmin; font-size: 10cqmin; }
                button.play { background: #A78BFA; color: #0E0B1A; }
            """.trimIndent(),
            verifiedCreator = true,
            followersLabel = "21.0k"
        ),

        // 5. Habit Counter
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "starter-habit-counter",
                name = "Pulse Habit Counter",
                author = "Devon Park",
                authorHandle = "@devonp",
                defaultSize = "2x2",
                supportedSizes = listOf("1x1", "2x2", "4x2"),
                permissions = listOf("local-state", "health"),
                category = "Health",
                description = "Tap to log water, reading, or focus reps.",
                widgetInfo = "Zero-battery local counter persisted with window.slate.setInput(). Customize the habit label and daily target in Inputs. Tap the card to increment today's count.",
                isMotion = false,
                badges = listOf("Interactive", "Offline"),
                accentHex = "#4ADE80"
            ),
            inputsSchema = SlateInputsSchema(
                inputs = listOf(
                    SlateInputDefinition("habit_label", "Habit Name", InputType.text, "Hydration"),
                    SlateInputDefinition("count", "Count", InputType.number, "5"),
                    SlateInputDefinition("goal", "Daily Goal", InputType.number, "8")
                )
            ),
            inputValues = mapOf("habit_label" to "Hydration", "count" to "5", "goal" to "8"),
            html = """
                <main data-slate-action="text-input:count" class="card">
                  <div class="lbl">{{habit_label}}</div>
                  <div class="num">{{count}}<span>/{{goal}}</span></div>
                  <div class="cta">Tap to log</div>
                </main>
            """.trimIndent(),
            css = """
                main.card {
                  container-type: size;
                  min-height: 100%;
                  padding: 12cqmin;
                  border-radius: 18cqmin;
                  background: #131B17;
                  border: 1px solid rgba(74,222,128,0.22);
                  color: #F5F4F8;
                  display: flex;
                  flex-direction: column;
                  justify-content: space-between;
                }
                .lbl { font-size: 9cqmin; color: #4ADE80; font-weight: 600; }
                .num { font-size: 28cqmin; font-weight: 700; font-family: monospace; }
                .num span { font-size: 13cqmin; color: #6F6C80; }
                .cta { font-size: 8cqmin; color: #A4A1B5; }
            """.trimIndent(),
            primaryInputKey = "habit_label",
            verifiedCreator = false,
            followersLabel = "4.6k"
        ),

        // 6. Daily Checklist
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "starter-daily-checklist",
                name = "Focus Checklist",
                author = "Slate Originals",
                authorHandle = "@slate",
                defaultSize = "4x4",
                supportedSizes = listOf("2x2", "4x2", "4x4"),
                permissions = listOf("local-state", "calendar"),
                category = "Calendar",
                description = "Calm top-3 daily task card with quick add.",
                widgetInfo = "Keeps your three most important tasks right on your home screen. Tap Quick Add to open Slate's translucent input sheet without leaving your launcher.",
                isMotion = false,
                badges = listOf("Interactive", "Offline"),
                accentHex = "#A78BFA"
            ),
            inputsSchema = SlateInputsSchema(
                inputs = listOf(
                    SlateInputDefinition("item_1", "Task 1", InputType.text, "Review UI sketches"),
                    SlateInputDefinition("item_2", "Task 2", InputType.text, "Ship v1 release"),
                    SlateInputDefinition("item_3", "Task 3", InputType.text, "Evening walk")
                )
            ),
            inputValues = mapOf(
                "item_1" to "Review UI sketches",
                "item_2" to "Ship v1 release",
                "item_3" to "Evening walk"
            ),
            html = """
                <main data-slate-action="block-open" class="card">
                  <div class="head">
                    <span>TODAY</span>
                    <button data-slate-action="text-input:item_1">+ Add</button>
                  </div>
                  <div class="item">● {{item_1}}</div>
                  <div class="item">○ {{item_2}}</div>
                  <div class="item">○ {{item_3}}</div>
                </main>
            """.trimIndent(),
            css = """
                main.card {
                  container-type: size;
                  min-height: 100%;
                  padding: 10cqmin;
                  border-radius: 14cqmin;
                  background: #16151E;
                  border: 1px solid rgba(255,255,255,0.08);
                  color: #F5F4F8;
                  display: flex;
                  flex-direction: column;
                  gap: 6cqmin;
                }
                .head { display: flex; justify-content: space-between; align-items: center; font-size: 7cqmin; color: #A4A1B5; }
                button { border: none; background: rgba(167,139,250,0.18); color: #A78BFA; padding: 2cqmin 6cqmin; border-radius: 99px; font-size: 7cqmin; }
                .item { font-size: 8.5cqmin; padding: 4cqmin 6cqmin; background: #1B1A24; border-radius: 6cqmin; }
            """.trimIndent(),
            primaryInputKey = "item_1",
            verifiedCreator = true,
            followersLabel = "11.5k"
        )
    )

    val curatedCollections: List<SlateCollection> = listOf(
        SlateCollection(
            id = "col-slate-originals",
            title = "Slate Originals",
            description = "Reference OLED widgets tuned for battery life and responsive resizing.",
            creatorName = "Slate Team",
            creatorHandle = "@slate",
            accentHex = "#A78BFA",
            backdropStartHex = "#46386D",
            backdropMidHex = "#232B3A",
            backdropEndHex = "#2F595E",
            tags = listOf("Minimal", "OLED", "Official"),
            featuredHeroIds = listOf("starter-clock-progress", "starter-battery-ring", "starter-weather-aqi"),
            widgetIds = listOf("starter-clock-progress", "starter-battery-ring", "starter-now-playing", "starter-daily-checklist")
        ),
        SlateCollection(
            id = "col-almost-nothing",
            title = "Almost Nothing",
            description = "Ultra-calm dark monochrome surfaces that vanish into OLED screens.",
            creatorName = "Kaito UI",
            creatorHandle = "@kaito",
            accentHex = "#CCFF3F",
            backdropStartHex = "#1D1C26",
            backdropMidHex = "#121319",
            backdropEndHex = "#222E24",
            tags = listOf("Dark", "Minimal"),
            featuredHeroIds = listOf("starter-battery-ring", "starter-clock-progress", "starter-habit-counter"),
            widgetIds = listOf("starter-battery-ring", "starter-clock-progress", "starter-habit-counter")
        ),
        SlateCollection(
            id = "col-interactive",
            title = "Interactive Widgets",
            description = "Single-tap controls for music, checklists, and fast habit logging.",
            creatorName = "Nora Chen",
            creatorHandle = "@norachen",
            accentHex = "#60A5FA",
            backdropStartHex = "#273A5C",
            backdropMidHex = "#1D1E31",
            backdropEndHex = "#3A2853",
            tags = listOf("Interactive", "Tap Actions"),
            featuredHeroIds = listOf("starter-now-playing", "starter-daily-checklist", "starter-habit-counter"),
            widgetIds = listOf("starter-now-playing", "starter-daily-checklist", "starter-habit-counter")
        ),
        SlateCollection(
            id = "col-focus-timers",
            title = "Focus & Wellness",
            description = "Ambient progress bars, hydration counters, and calm daily agendas.",
            creatorName = "Devon Park",
            creatorHandle = "@devonp",
            accentHex = "#4ADE80",
            backdropStartHex = "#19382C",
            backdropMidHex = "#162028",
            backdropEndHex = "#2D2545",
            tags = listOf("Health", "Focus"),
            featuredHeroIds = listOf("starter-habit-counter", "starter-weather-aqi", "starter-daily-checklist"),
            widgetIds = listOf("starter-habit-counter", "starter-weather-aqi", "starter-daily-checklist")
        )
    )

    val presets: List<SlateWidgetPackage> get() = starters
}
