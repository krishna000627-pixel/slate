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
                authorHandle = "",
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
                authorHandle = "",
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
                authorHandle = "",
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
        )        ,
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "starter-retro-weather",
                name = "Retro Weather Station",
                author = "Built-in",
                authorHandle = "",
                defaultSize = "4x2",
                supportedSizes = listOf("2x2", "4x2", "4x4"),
                permissions = listOf("weather", "battery", "time", "steps"),
                category = "Weather",
                description = "CRT-styled weather readout with pixel icon, battery ring, and day-progress bar.",
                widgetInfo = "Displays live temperature, condition, battery level, and steps inside a phosphor-lime retro CRT frame with a one-tap SYNC button.",
                isMotion = false,
                badges = listOf("Retro", "Live"),
                accentHex = "#CCFF3F"
            ),
            html = """
                <main class="rw" data-slate-action="block-open">
                  <div class="rw-head">
                    <span class="rw-tag">● WX-STATION</span>
                    <span class="rw-time">{{time}} · {{date}}</span>
                  </div>
                  <div class="rw-mid">
                    <div>
                      <div class="rw-temp">{{temp}}</div>
                      <div class="rw-cond">{{weather-condition}}</div>
                    </div>
                    <div class="rw-ring"><span>{{battery-pct}}</span></div>
                  </div>
                  <div class="rw-bar"><div></div></div>
                </main>
            """.trimIndent(),
            css = """
                main.rw {
                  container-type: size; min-height: 100%; height: 100%; box-sizing: border-box;
                  display: flex; flex-direction: column; justify-content: space-between;
                  padding: 6cqmin; border-radius: 18px;
                  background: repeating-linear-gradient(to bottom, rgba(255,255,255,0.03) 0 1px, transparent 1px 3px), #0B0A10;
                  border: 1.5px solid #2B2938; color: #F5F4F8; font-family: ui-monospace, monospace;
                }
                .rw-head { display: flex; justify-content: space-between; font-size: clamp(9px, 5.5cqmin, 12px); color: #8E8AA3; }
                .rw-tag { color: #CCFF3F; font-weight: 700; letter-spacing: .1em; }
                .rw-mid { display: flex; justify-content: space-between; align-items: center; }
                .rw-temp { font-size: clamp(22px, 22cqmin, 42px); font-weight: 800; line-height: 1; }
                .rw-cond { font-size: clamp(9px, 6cqmin, 12px); color: #A78BFA; text-transform: uppercase; margin-top: 4px; }
                .rw-ring {
                  width: clamp(48px, 34cqmin, 72px); height: clamp(48px, 34cqmin, 72px); border-radius: 999px;
                  display: grid; place-items: center; font-weight: 800; font-size: clamp(10px, 7cqmin, 14px);
                  background: radial-gradient(closest-side, #0B0A10 78%, transparent 80%), conic-gradient(#CCFF3F calc(clamp(0, var(--battery, .8), 1) * 1turn), #1C1B26 0);
                }
                .rw-bar { height: 5px; border-radius: 999px; background: #1C1B26; overflow: hidden; }
                .rw-bar > div { height: 100%; width: calc(clamp(0, var(--day-progress, .5), 1) * 100%); background: #CCFF3F; }
            """.trimIndent(),
            js = "",
            inputsSchema = SlateInputsSchema()
        ),
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "starter-pomodoro",
                name = "Tempo Focus Timer",
                author = "Built-in",
                authorHandle = "",
                defaultSize = "4x2",
                supportedSizes = listOf("2x2", "4x2"),
                permissions = listOf("time", "local-state"),
                category = "Focus",
                description = "High-contrast 25-minute deep focus timer with electric lime session pill.",
                widgetInfo = "Tactile Pomodoro session block designed for zero distraction on OLED home screens.",
                isMotion = false,
                badges = listOf("Focus"),
                accentHex = "#CCFF3F"
            ),
            html = """
                <main class="tm" data-slate-action="block-open">
                  <div class="tm-top"><span>tempo.</span><span class="tm-date">{{date}}</span></div>
                  <div class="tm-row">
                    <div class="tm-left"><small>● DEEP FOCUS</small><strong>25:00</strong></div>
                    <div class="tm-pill"><b>00</b><span>/04 sessions</span></div>
                  </div>
                </main>
            """.trimIndent(),
            css = """
                main.tm {
                  container-type: size; min-height: 100%; height: 100%; box-sizing: border-box;
                  display: flex; flex-direction: column; justify-content: space-between;
                  padding: 6cqmin; border-radius: 18px; background: #0E0D14; border: 1px solid #2B2938; color: #F5F4F8;
                }
                .tm-top { display: flex; justify-content: space-between; font-size: clamp(10px, 6cqmin, 13px); font-weight: 700; }
                .tm-date { color: #8E8AA3; font-family: ui-monospace, monospace; font-weight: 500; }
                .tm-row { display: flex; gap: 4cqmin; align-items: stretch; }
                .tm-left { flex: 1.3; background: #16151E; border-radius: 14px; padding: 4cqmin; border: 1px solid #2B2938; }
                .tm-left small { display: block; color: #CCFF3F; font-size: 9px; letter-spacing: .08em; }
                .tm-left strong { display: block; font-size: clamp(20px, 18cqmin, 34px); font-family: ui-monospace, monospace; margin-top: 2px; }
                .tm-pill { flex: 1; background: #CCFF3F; color: #0B0A10; border-radius: 14px; padding: 4cqmin; display: flex; flex-direction: column; justify-content: center; }
                .tm-pill b { font-size: clamp(18px, 16cqmin, 30px); font-family: ui-monospace, monospace; line-height: 1; }
                .tm-pill span { font-size: 10px; opacity: .75; margin-top: 2px; }
            """.trimIndent(),
            js = "",
            inputsSchema = SlateInputsSchema()
        ),
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "starter-world-clocks",
                name = "World Clocks Strip",
                author = "Built-in",
                authorHandle = "",
                defaultSize = "4x2",
                supportedSizes = listOf("4x1", "4x2"),
                permissions = listOf("time"),
                category = "Time",
                description = "Clean 3-city clock strip for Indore, Tokyo, and New York.",
                widgetInfo = "Side-by-side tabular monospace clocks ideal for travel or remote collaboration.",
                isMotion = false,
                badges = listOf("Minimal"),
                accentHex = "#A78BFA"
            ),
            html = """
                <main class="wc" data-slate-action="block-open">
                  <div class="wc-col"><small>LOCAL</small><b>{{time}}</b><span>IST</span></div>
                  <div class="wc-col"><small>TOKYO</small><b>+3h30</b><span>JST</span></div>
                  <div class="wc-col"><small>NEW YORK</small><b>-10h30</b><span>EST</span></div>
                </main>
            """.trimIndent(),
            css = """
                main.wc {
                  container-type: size; min-height: 100%; height: 100%; box-sizing: border-box;
                  display: grid; grid-template-columns: repeat(3, 1fr); gap: 3cqmin; padding: 5cqmin;
                  border-radius: 18px; background: #121119; border: 1px solid #2B2938; color: #F5F4F8;
                }
                .wc-col { background: #191824; border-radius: 14px; padding: 4cqmin; display: flex; flex-direction: column; justify-content: space-between; border: 1px solid #2B2938; }
                .wc-col small { font-size: 9px; color: #A78BFA; letter-spacing: .1em; font-weight: 700; }
                .wc-col b { font-size: clamp(13px, 10cqmin, 20px); font-family: ui-monospace, monospace; }
                .wc-col span { font-size: 9px; color: #6F6C80; }
            """.trimIndent(),
            js = "",
            inputsSchema = SlateInputsSchema()
        ),
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "starter-device-pulse",
                name = "Device Pulse",
                author = "Built-in",
                authorHandle = "",
                defaultSize = "4x2",
                supportedSizes = listOf("2x2", "4x2", "4x4"),
                permissions = listOf("battery", "device"),
                category = "Utilities",
                description = "Compact telemetry tile for battery, storage, and memory health.",
                widgetInfo = "Reads live local battery percentage, storage bar, and RAM bar with zero background polling.",
                isMotion = false,
                badges = listOf("Telemetry"),
                accentHex = "#60A5FA"
            ),
            html = """
                <main class="dp" data-slate-action="refresh">
                  <div class="dp-cell"><small>BATTERY</small><b>{{battery-pct}}</b><i class="b1"></i></div>
                  <div class="dp-cell"><small>STORAGE</small><b>{{storage-free}}</b><i class="b2"></i></div>
                  <div class="dp-cell"><small>STEPS</small><b>{{steps}}</b><i class="b3"></i></div>
                </main>
            """.trimIndent(),
            css = """
                main.dp {
                  container-type: size; min-height: 100%; height: 100%; box-sizing: border-box;
                  display: grid; grid-template-columns: repeat(3, 1fr); gap: 3cqmin; padding: 5cqmin;
                  border-radius: 18px; background: #0B0A10; border: 1px solid #2B2938; color: #F5F4F8;
                }
                .dp-cell { background: #16151E; border-radius: 14px; padding: 4cqmin; display: flex; flex-direction: column; justify-content: space-between; border: 1px solid #2B2938; }
                .dp-cell small { font-size: 9px; color: #8E8AA3; letter-spacing: .1em; }
                .dp-cell b { font-size: clamp(13px, 11cqmin, 22px); font-family: ui-monospace, monospace; }
                .dp-cell i { display: block; height: 4px; border-radius: 999px; background: #60A5FA; }
                .dp-cell i.b1 { background: #CCFF3F; width: calc(clamp(0, var(--battery, .75), 1) * 100%); }
                .dp-cell i.b2 { background: #60A5FA; width: calc(clamp(0, var(--storage, .55), 1) * 100%); }
                .dp-cell i.b3 { background: #A78BFA; width: calc(clamp(0, var(--steps, .4), 1) * 100%); }
            """.trimIndent(),
            js = "",
            inputsSchema = SlateInputsSchema()
        )

    )

    val curatedCollections: List<SlateCollection> = listOf(
        SlateCollection(
            id = "col-slate-originals",
            title = "Slate Originals",
            description = "Reference OLED widgets tuned for battery life and responsive resizing.",
            creatorName = "Built-in",
            creatorHandle = "",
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
            creatorName = "Built-in",
            creatorHandle = "",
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
            creatorName = "Built-in",
            creatorHandle = "",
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
            creatorName = "Built-in",
            creatorHandle = "",
            accentHex = "#4ADE80",
            backdropStartHex = "#19382C",
            backdropMidHex = "#162028",
            backdropEndHex = "#2D2545",
            tags = listOf("Health", "Focus"),
            featuredHeroIds = listOf("starter-habit-counter", "starter-weather-aqi", "starter-daily-checklist"),
            widgetIds = listOf("starter-habit-counter", "starter-weather-aqi", "starter-daily-checklist")
        )
,
        SlateCollection(
            id = "col-retro-telemetry",
            title = "Retro & Telemetry",
            description = "CRT phosphor weather stations, world clocks, and live device vitals.",
            creatorName = "Built-in",
            creatorHandle = "",
            accentHex = "#CCFF3F",
            backdropStartHex = "#1B2618",
            backdropMidHex = "#12131B",
            backdropEndHex = "#241E35",
            tags = listOf("Retro", "CRT", "Telemetry"),
            featuredHeroIds = listOf("starter-retro-weather", "starter-pomodoro", "starter-device-pulse"),
            widgetIds = listOf("starter-retro-weather", "starter-pomodoro", "starter-world-clocks", "starter-device-pulse")
        )
    )

    val presets: List<SlateWidgetPackage> get() = starters
}
