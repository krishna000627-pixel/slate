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
        // 1. Mint Pixel Retro Summary (dot-matrix + pixel donut SVG + live stats)
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "starter-clock-progress",
                name = "Mint Pixel Summary",
                author = "Built-in",
                authorHandle = "",
                defaultSize = "4x2",
                supportedSizes = listOf("2x2", "4x2", "4x4"),
                permissions = listOf("time", "battery", "weather", "notifications", "health", "calendar"),
                category = "Clock",
                description = "Retro mint pixel summary with battery, alerts & steps.",
                widgetInfo = "Retro dot-matrix dashboard pairing a pixel donut step card with live battery, alerts, weather, and event count. Uses rich sample data offline until permissions are granted.",
                isMotion = false,
                badges = listOf("Retro", "Offline"),
                accentHex = "#5EEAD4"
            ),
            html = """
                <main data-slate-action="refresh" class="card">
                  <div class="left">
                    <div class="top-bar"><span></span><span></span><span></span><span></span><span></span></div>
                    <svg viewBox="0 0 12 12" class="donut" shape-rendering="crispEdges">
                      <rect x="3" y="2" width="6" height="1" fill="#1F2937"/>
                      <rect x="2" y="3" width="1" height="1" fill="#1F2937"/><rect x="9" y="3" width="1" height="1" fill="#1F2937"/>
                      <rect x="1" y="4" width="1" height="4" fill="#1F2937"/><rect x="10" y="4" width="1" height="4" fill="#1F2937"/>
                      <rect x="2" y="8" width="1" height="1" fill="#1F2937"/><rect x="9" y="8" width="1" height="1" fill="#1F2937"/>
                      <rect x="3" y="9" width="6" height="1" fill="#1F2937"/>
                      <rect x="3" y="3" width="6" height="3" fill="#F472B6"/>
                      <rect x="2" y="4" width="8" height="2" fill="#F472B6"/>
                      <rect x="2" y="6" width="8" height="2" fill="#FCD34D"/>
                      <rect x="3" y="8" width="6" height="1" fill="#FCD34D"/>
                      <rect x="5" y="5" width="2" height="2" fill="#5EEAD4"/>
                    </svg>
                    <div class="steps-row"><span class="num">{{steps}}</span><span class="lbl">STEPS</span></div>
                  </div>
                  <div class="right">
                    <div class="hdr"><span class="hdr-title">SUMMARY</span><span class="hdr-time">{{day-short}}</span></div>
                    <div class="grid">
                      <div class="cell"><b class="mint">{{battery-pct}}</b><small>BATTERY</small></div>
                      <div class="cell"><b>{{notif-count}}</b><small>ALERTS</small></div>
                      <div class="cell"><b class="mint">{{temp}}</b><small>WEATHER</small></div>
                      <div class="cell"><b>{{events-today}}</b><small>EVENTS</small></div>
                    </div>
                  </div>
                </main>
            """.trimIndent(),
            css = """
                main.card {
                  container-type: size; height: 100%; min-height: 100%; width: 100%;
                  background: #06211B; border-radius: 14cqmin; padding: 6cqmin;
                  border: 1.5px solid #134E4A; display: flex; gap: 6cqmin; overflow: hidden;
                  font-family: ui-monospace, monospace; color: #ECFDF5;
                }
                .left {
                  width: 39%; min-width: 0; background: radial-gradient(circle, rgba(6,78,59,0.22) 1px, transparent 1px), #5EEAD4;
                  background-size: 5px 5px; border-radius: 10cqmin; padding: 5cqmin;
                  display: flex; flex-direction: column; justify-content: space-between; align-items: center;
                  color: #052E2B; overflow: hidden;
                }
                .top-bar { display: flex; gap: 2px; width: 100%; }
                .top-bar span { flex: 1; height: 3px; border-radius: 2px; background: rgba(5,46,43,0.34); }
                .donut { width: 68%; max-width: 68px; height: auto; flex-shrink: 0; }
                .steps-row { width: 100%; display: flex; flex-direction: column; align-items: center; line-height: 1.05; }
                .num { font-size: clamp(10px, 9.5cqmin, 18px); font-weight: 800; white-space: nowrap; }
                .lbl { font-size: clamp(7px, 5cqmin, 10px); font-weight: 700; opacity: 0.78; letter-spacing: 0.06em; }
                .right { flex: 1; min-width: 0; display: flex; flex-direction: column; justify-content: space-between; padding: 1cqmin 0; overflow: hidden; }
                .hdr { display: flex; justify-content: space-between; align-items: center; gap: 6px; font-size: clamp(7px, 5.5cqmin, 11px); color: #6EE7B7; letter-spacing: 0.06em; border-bottom: 1px solid rgba(94,234,212,0.22); padding-bottom: 3px; }
                .hdr-title, .hdr-time { white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
                .grid { display: grid; grid-template-columns: minmax(0,1fr) minmax(0,1fr); gap: 5cqmin 6cqmin; }
                .cell { min-width: 0; overflow: hidden; }
                b { display: block; font-size: clamp(11px, 11cqmin, 20px); color: #ECFDF5; line-height: 1.15; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
                b.mint { color: #5EEAD4; }
                small { display: block; font-size: clamp(6px, 4.8cqmin, 9px); color: #6EE7B7; opacity: 0.72; letter-spacing: 0.05em; white-space: nowrap; }
                @container (max-width: 190px) {
                  .hdr-time { display: none; }
                  .donut { width: 78%; }
                }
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
                  background: linear-gradient(145deg, rgba(36,44,60,0.86) 0%, rgba(22,27,38,0.92) 100%);
                  backdrop-filter: blur(22px);
                  border-radius: 20cqmin;
                  padding: 10cqmin;
                  border: 1px solid rgba(255,255,255,0.18);
                }
                .ring {
                  width: 76cqmin;
                  height: 76cqmin;
                  border-radius: 50%;
                  background: conic-gradient(var(--accent, #C4F169) calc(var(--battery, 0.82) * 360deg), rgba(255,255,255,0.11) 0);
                  display: grid;
                  place-items: center;
                  box-shadow: 0 8px 20px rgba(0,0,0,0.28);
                }
                .inner {
                  width: 58cqmin;
                  height: 58cqmin;
                  border-radius: 50%;
                  background: linear-gradient(160deg, #252C3B 0%, #1B202B 100%);
                  display: flex;
                  flex-direction: column;
                  align-items: center;
                  justify-content: center;
                }
                .pct { font-size: 18cqmin; font-weight: 800; color: #F0F4F8; font-family: ui-monospace, monospace; }
                .sub { font-size: clamp(9px, 7cqmin, 12px); color: #9FB0C7; margin-top: 2cqmin; }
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
                    <div class="temp-row">
                      <img src="{{weather-icon}}" class="wico" alt=""/>
                      <div>
                        <div class="temp">{{temp}}</div>
                        <div class="cond">{{weather-condition}} · {{city}}</div>
                      </div>
                    </div>
                    <div class="aqi">AQI {{aqi}} · {{aqi-label}}</div>
                  </div>
                  <div class="metrics">
                    <span>Humidity <b>{{humidity}}</b></span>
                    <span>Wind <b>{{wind}}</b></span>
                    <span>UV <b>{{uv-index}}</b></span>
                  </div>
                </main>
            """.trimIndent(),
            css = """
                main.glass {
                  container-type: size;
                  height: 100%; width: 100%; min-height: 100%;
                  padding: 10cqmin 12cqmin;
                  border-radius: 18cqmin;
                  background: linear-gradient(145deg, rgba(44,58,86,0.78) 0%, rgba(24,33,48,0.88) 100%);
                  backdrop-filter: blur(24px);
                  border: 1px solid rgba(255,255,255,0.22);
                  color: #F0F4F8;
                  display: flex;
                  flex-direction: column;
                  justify-content: space-between;
                }
                .top { display: flex; justify-content: space-between; align-items: flex-start; gap: 8px; }
                .temp-row { display: flex; align-items: center; gap: 10px; min-width: 0; }
                .wico { width: clamp(28px, 28cqmin, 44px); height: clamp(28px, 28cqmin, 44px); flex-shrink: 0; }
                .temp { font-size: clamp(22px, 26cqmin, 38px); font-weight: 800; letter-spacing: -0.04em; line-height: 1; }
                .cond { font-size: clamp(9px, 7.5cqmin, 12px); color: #BFD0E6; margin-top: 3px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
                .aqi { font-size: clamp(8px, 6.5cqmin, 11px); font-weight: 700; color: #34D399; background: rgba(52,211,153,0.18); border: 1px solid rgba(52,211,153,0.34); padding: 4px 9px; border-radius: 99px; white-space: nowrap; }
                .metrics { display: flex; gap: 10px; font-size: clamp(9px, 7cqmin, 11px); color: #CBD5E1; background: rgba(255,255,255,0.06); border: 1px solid rgba(255,255,255,0.1); padding: 6px 10px; border-radius: 12px; }
                .metrics b { color: #F8FAFC; font-weight: 700; }
            """.trimIndent(),
            primaryInputKey = "city",
            verifiedCreator = true,
            followersLabel = "14.8k"
        ),

        // 4. Wavy Now Playing Media Player (animated wave + working play/pause/skip + rich artwork)
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "starter-now-playing",
                name = "Wavy Player",
                author = "Built-in",
                authorHandle = "",
                version = "1.1.1",
                defaultSize = "4x2",
                supportedSizes = listOf("4x1", "4x2", "4x4"),
                permissions = listOf("media", "notifications", "local-state"),
                category = "Media",
                description = "Animated wavy audio player with working play/pause & track skip.",
                widgetInfo = "Connects to Slate's NotificationListenerService for live track title and artist. Tap play/pause or skip buttons inside the widget for instant visual control.",
                isMotion = true,
                badges = listOf("Motion", "Audio", "Interactive"),
                accentHex = "#CCFF3F"
            ),
            inputsSchema = SlateInputsSchema(
                inputs = listOf(
                    SlateInputDefinition("playing", "Playback State", InputType.select, "1", options = listOf("1", "0"), description = "1 = playing, 0 = paused."),
                    SlateInputDefinition("track_idx", "Demo Track", InputType.number, "0", description = "Cycles sample tracks when offline.")
                )
            ),
            inputValues = mapOf("playing" to "1", "track_idx" to "0"),
            html = """
                <main class="player" id="plRoot">
                  <div class="top">
                    <div class="art">
                      <svg viewBox="0 0 60 60" class="art-svg">
                        <defs>
                          <linearGradient id="gSky" x1="0" y1="0" x2="1" y2="1">
                            <stop offset="0%" stop-color="#A78BFA"/>
                            <stop offset="55%" stop-color="#4C1D95"/>
                            <stop offset="100%" stop-color="#0F172A"/>
                          </linearGradient>
                        </defs>
                        <rect width="60" height="60" rx="14" fill="url(#gSky)"/>
                        <circle cx="42" cy="18" r="7" fill="#CCFF3F" opacity="0.92"/>
                        <path d="M0 44 Q15 28 32 41 T60 36 V60 H0Z" fill="rgba(11,10,16,0.58)"/>
                        <path d="M0 50 Q18 39 38 48 T60 45 V60 H0Z" fill="rgba(11,10,16,0.85)"/>
                        <circle cx="15" cy="17" r="1.6" fill="#FFFFFF" opacity="0.8"/>
                        <circle cx="24" cy="11" r="1.1" fill="#FFFFFF" opacity="0.6"/>
                      </svg>
                    </div>
                    <div class="meta">
                      <div class="kicker"><span class="live-dot"></span><span id="plStatus">NOW PLAYING</span></div>
                      <div class="title" id="plTitle">{{media-title}}</div>
                      <div class="artist" id="plArtist">{{media-artist}}</div>
                    </div>
                    <div class="eq" id="plEq"><i></i><i></i><i></i><i></i></div>
                  </div>
                  <div class="wave-row">
                    <div class="wave-wrap">
                      <div class="wave-track"></div>
                      <div class="wave-prog" id="plProg"></div>
                    </div>
                    <span class="dur" id="plDur">{{media-duration}}</span>
                  </div>
                  <div class="ctrls">
                    <button type="button" class="ctl" id="plPrev" aria-label="Previous">⏮</button>
                    <button type="button" class="play" id="plPlay" aria-label="Play or Pause">⏸</button>
                    <button type="button" class="ctl" id="plNext" aria-label="Next">⏭</button>
                    <span class="src">HI-FI</span>
                  </div>
                </main>
            """.trimIndent(),
            css = """
                main.player {
                  container-type: size; height: 100%; min-height: 100%;
                  padding: 12px 14px; border-radius: 20px;
                  background: radial-gradient(circle at 90% 10%, rgba(167,139,250,0.28), transparent 55%), linear-gradient(145deg, #211938 0%, #111018 100%);
                  color: #F5F4F8; display: flex; flex-direction: column; justify-content: space-between;
                  border: 1px solid rgba(167,139,250,0.32); overflow: hidden;
                }
                .top { display: flex; align-items: center; gap: 11px; min-width: 0; }
                .art { width: 48px; height: 48px; flex-shrink: 0; border-radius: 13px; overflow: hidden; box-shadow: 0 6px 16px rgba(0,0,0,0.4); }
                .art-svg { width: 100%; height: 100%; display: block; }
                .meta { flex: 1; min-width: 0; }
                .kicker { display: flex; align-items: center; gap: 5px; font-size: 8.5px; font-weight: 800; letter-spacing: 0.1em; color: #CCFF3F; margin-bottom: 2px; }
                .live-dot { width: 5px; height: 5px; border-radius: 50%; background: #CCFF3F; box-shadow: 0 0 6px #CCFF3F; }
                .paused .live-dot { background: #6F6C80; box-shadow: none; }
                .paused .kicker { color: #8E8AA3; }
                .title { font-size: 14px; font-weight: 800; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; line-height: 1.15; }
                .artist { font-size: 11px; color: #B4B0C7; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
                .eq { display: flex; align-items: flex-end; gap: 2.5px; height: 18px; flex-shrink: 0; }
                .eq i { display: block; width: 3px; border-radius: 99px; background: #CCFF3F; animation: eqBounce 0.9s ease-in-out infinite; }
                .eq i:nth-child(1) { height: 7px; animation-delay: 0s; }
                .eq i:nth-child(2) { height: 16px; animation-delay: 0.18s; }
                .eq i:nth-child(3) { height: 10px; animation-delay: 0.36s; }
                .eq i:nth-child(4) { height: 14px; animation-delay: 0.12s; }
                .paused .eq i { animation: none; height: 4px !important; background: #4E4A62; }
                @keyframes eqBounce { 0%, 100% { transform: scaleY(0.45); } 50% { transform: scaleY(1); } }
                .wave-row { display: flex; align-items: center; gap: 9px; }
                .wave-wrap { position: relative; flex: 1; height: 6px; display: flex; align-items: center; }
                .wave-track { width: 100%; height: 4px; border-radius: 99px; background: rgba(255,255,255,0.14); }
                .wave-prog { position: absolute; left: 0; top: 1px; height: 4px; width: 62%; border-radius: 99px; background: linear-gradient(90deg, #A78BFA, #CCFF3F); }
                .dur { font-size: 9.5px; color: #A4A1B5; font-family: ui-monospace, monospace; }
                .ctrls { display: flex; align-items: center; gap: 10px; }
                .ctl { border: none; background: rgba(255,255,255,0.08); color: #F5F4F8; border-radius: 50%; width: 28px; height: 28px; font-size: 11px; cursor: pointer; display: grid; place-items: center; }
                .play { border: none; background: #CCFF3F; color: #0B0A10; border-radius: 50%; width: 32px; height: 32px; font-size: 12px; font-weight: 900; cursor: pointer; display: grid; place-items: center; }
                .src { margin-left: auto; font-size: 8.5px; font-weight: 800; letter-spacing: 0.08em; color: #A78BFA; background: rgba(167,139,250,0.14); border: 1px solid rgba(167,139,250,0.3); padding: 3px 7px; border-radius: 99px; }
            """.trimIndent(),
            js = """
                (function() {
                  var tracks = [
                    { t: "{{media-title}}", a: "{{media-artist}}", d: "{{media-duration}}", p: 62 },
                    { t: "Velvet Orbit", a: "Kairo", d: "2:54", p: 38 },
                    { t: "Neon Drift", a: "Mira Vale", d: "4:12", p: 76 }
                  ];
                  var playing = window.slate.getInput("playing", "1") !== "0";
                  var idx = Math.abs(parseInt(window.slate.getInput("track_idx", "0"), 10) || 0) % tracks.length;
                  var root = document.getElementById("plRoot");
                  var st = document.getElementById("plStatus");
                  var btn = document.getElementById("plPlay");
                  var ttl = document.getElementById("plTitle");
                  var art = document.getElementById("plArtist");
                  var dur = document.getElementById("plDur");
                  var prog = document.getElementById("plProg");
                  function render() {
                    if (root) root.className = "player" + (playing ? "" : " paused");
                    if (st) st.textContent = playing ? "NOW PLAYING" : "PAUSED";
                    if (btn) btn.textContent = playing ? "⏸" : "▶";
                    var tr = tracks[idx];
                    if (ttl && tr.t) ttl.textContent = tr.t;
                    if (art && tr.a) art.textContent = tr.a;
                    if (dur && tr.d) dur.textContent = tr.d;
                    if (prog) prog.style.width = tr.p + "%";
                  }
                  render();
                  if (btn) btn.onclick = function(e) {
                    if (e) e.stopPropagation();
                    playing = !playing;
                    render();
                    window.slate.setInput("playing", playing ? "1" : "0");
                    window.slate.action(playing ? "play" : "pause");
                  };
                  var prev = document.getElementById("plPrev");
                  var next = document.getElementById("plNext");
                  if (prev) prev.onclick = function(e) {
                    if (e) e.stopPropagation();
                    idx = (idx - 1 + tracks.length) % tracks.length;
                    playing = true; render();
                    window.slate.setInput("track_idx", idx);
                    window.slate.action("previous");
                  };
                  if (next) next.onclick = function(e) {
                    if (e) e.stopPropagation();
                    idx = (idx + 1) % tracks.length;
                    playing = true; render();
                    window.slate.setInput("track_idx", idx);
                    window.slate.action("next");
                  };
                })();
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
                    SlateInputDefinition("habit_label", "Habit Name", InputType.text, "Hydration", description = "Shown at the top of the card."),
                    SlateInputDefinition("count", "Current Count", InputType.number, "5", description = "Tap + or - inside the widget to update live."),
                    SlateInputDefinition("goal", "Daily Goal", InputType.number, "8", description = "Target number for today.")
                )
            ),
            inputValues = mapOf("habit_label" to "Hydration", "count" to "5", "goal" to "8"),
            html = """
                <main data-slate-action="block-open" class="card">
                  <div class="row">
                    <span class="lbl">{{habit_label}}</span>
                    <button id="btnReset" class="rst">↺</button>
                  </div>
                  <div class="num">{{count}}<span>/{{goal}}</span></div>
                  <div class="bar"><div id="fill" class="fill"></div></div>
                  <div class="actions">
                    <button id="btnMinus" class="step">−</button>
                    <button id="btnPlus" class="step add">+1</button>
                  </div>
                </main>
            """.trimIndent(),
            css = """
                main.card {
                  container-type: size; height: 100%; min-height: 100%;
                  padding: 10cqmin; border-radius: 18cqmin;
                  background: #102019; border: 1px solid rgba(74,222,128,0.28);
                  color: #F5F4F8; display: flex; flex-direction: column; justify-content: space-between;
                }
                .row { display: flex; justify-content: space-between; align-items: center; }
                .lbl { font-size: clamp(10px, 8.5cqmin, 14px); color: #4ADE80; font-weight: 700; }
                .rst { border: none; background: rgba(255,255,255,0.08); color: #A4A1B5; border-radius: 99px; width: 22px; height: 22px; font-size: 12px; }
                .num { font-size: clamp(22px, 24cqmin, 38px); font-weight: 800; font-family: monospace; line-height: 1; }
                .num span { font-size: clamp(12px, 12cqmin, 18px); color: #6F6C80; }
                .bar { height: 6px; border-radius: 99px; background: #1F332A; overflow: hidden; }
                .fill { height: 100%; width: 62%; background: linear-gradient(90deg, #4ADE80, #CCFF3F); border-radius: 99px; }
                .actions { display: flex; gap: 8px; }
                .step { flex: 1; border: none; border-radius: 99px; padding: 6px 0; font-size: 14px; font-weight: 700; background: #1F332A; color: #F5F4F8; }
                .step.add { background: #4ADE80; color: #052E16; }
            """.trimIndent(),
            js = """
                (function() {
                  var c = parseInt(window.slate.getInput("count", "5"), 10) || 0;
                  var g = Math.max(1, parseInt(window.slate.getInput("goal", "8"), 10) || 8);
                  var numEl = document.querySelector(".num");
                  var fill = document.getElementById("fill");
                  function render() {
                    if (numEl) numEl.innerHTML = c + "<span>/" + g + "</span>";
                    if (fill) fill.style.width = Math.min(100, Math.round((c / g) * 100)) + "%";
                  }
                  render();
                  var p = document.getElementById("btnPlus");
                  var m = document.getElementById("btnMinus");
                  var r = document.getElementById("btnReset");
                  if (p) p.onclick = function(e) { if (e) e.stopPropagation(); c = c + 1; render(); window.slate.setInput("count", c); };
                  if (m) m.onclick = function(e) { if (e) e.stopPropagation(); c = Math.max(0, c - 1); render(); window.slate.setInput("count", c); };
                  if (r) r.onclick = function(e) { if (e) e.stopPropagation(); c = 0; render(); window.slate.setInput("count", 0); };
                })();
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
                author = "Built-in",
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
                    SlateInputDefinition("title", "List Title", InputType.text, "TODAY", description = "Heading shown at top left."),
                    SlateInputDefinition("items", "Tasks", InputType.list, "Review UI sketches\nShip v1 release\nEvening walk", description = "Add up to 8 tasks — tap any row in preview to check off.")
                )
            ),
            inputValues = mapOf(
                "title" to "TODAY",
                "items" to "Review UI sketches\nShip v1 release\nEvening walk",
                "done_mask" to "1,0,0"
            ),
            html = """
                <main data-slate-action="block-open" class="card">
                  <div class="head">
                    <span>{{title}}</span>
                    <span id="leftCount" class="badge">2 left</span>
                  </div>
                  <div id="list" class="list"></div>
                </main>
            """.trimIndent(),
            css = """
                main.card {
                  container-type: size; height: 100%; min-height: 100%;
                  padding: 9cqmin; border-radius: 16cqmin;
                  background: #16151E; border: 1px solid rgba(255,255,255,0.09);
                  color: #F5F4F8; display: flex; flex-direction: column; gap: 6cqmin; overflow: hidden;
                }
                .head { display: flex; justify-content: space-between; align-items: center; font-size: clamp(9px, 7cqmin, 12px); color: #A78BFA; font-weight: 700; letter-spacing: 0.08em; }
                .badge { background: rgba(204,255,63,0.16); color: #CCFF3F; padding: 2px 8px; border-radius: 99px; font-family: monospace; font-size: 10px; }
                .list { display: flex; flex-direction: column; gap: 5px; overflow: hidden; }
                .item { display: flex; align-items: center; gap: 8px; font-size: clamp(10px, 8cqmin, 13px); padding: 6px 9px; background: #1D1B28; border-radius: 10px; border: 1px solid rgba(255,255,255,0.05); }
                .item.done { opacity: 0.55; text-decoration: line-through; }
                .dot { width: 14px; height: 14px; border-radius: 50%; border: 2px solid #6F6C80; flex-shrink: 0; display: grid; place-items: center; font-size: 9px; }
                .item.done .dot { background: #CCFF3F; border-color: #CCFF3F; color: #0E0B1A; font-weight: 800; }
            """.trimIndent(),
            js = """
                (function() {
                  var raw = window.slate.getInput("items", "Review UI sketches\nShip v1 release\nEvening walk");
                  var items = raw.split(/\r?\n/).map(function(s) { return s.trim(); }).filter(function(s) { return s.length > 0; }).slice(0, 6);
                  var maskRaw = window.slate.getInput("done_mask", "1,0,0");
                  var mask = maskRaw ? maskRaw.split(",") : [];
                  while (mask.length < items.length) mask.push("0");
                  var host = document.getElementById("list");
                  var b = document.getElementById("leftCount");
                  if (!host) return;
                  function render() {
                    var left = 0;
                    host.innerHTML = "";
                    items.forEach(function(label, idx) {
                      var done = mask[idx] === "1";
                      if (!done) left++;
                      var row = document.createElement("button");
                      row.type = "button";
                      row.className = "item" + (done ? " done" : "");
                      row.style.cssText = "width:100%;text-align:left;color:inherit;cursor:pointer;font-family:inherit;";
                      var dot = document.createElement("span");
                      dot.className = "dot";
                      dot.textContent = done ? "✓" : "";
                      var txt = document.createElement("span");
                      txt.textContent = label;
                      row.appendChild(dot);
                      row.appendChild(txt);
                      row.onclick = function(e) {
                        if (e) e.stopPropagation();
                        mask[idx] = mask[idx] === "1" ? "0" : "1";
                        render();
                        window.slate.setInput("done_mask", mask.join(","));
                      };
                      host.appendChild(row);
                    });
                    if (b) b.textContent = left + " left";
                  }
                  render();
                })();
            """.trimIndent(),
            primaryInputKey = "item_1",
            verifiedCreator = true,
            followersLabel = "11.5k"
        ),

        // 7. Nothing Dot Status (Monochrome + Red Accent)
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "starter-nothing-dot",
                name = "Nothing Dot Status",
                author = "Built-in",
                authorHandle = "",
                version = "1.1.0",
                defaultSize = "4x2",
                supportedSizes = listOf("2x2", "4x2", "4x4"),
                permissions = listOf("time", "battery", "local-state"),
                category = "Clock",
                description = "Monochrome dot-matrix clock with red accent & live mode toggle.",
                widgetInfo = "Inspired by crisp industrial dot-matrix hardware. Tap the bottom pill to cycle Focus/Torch/Silent status saved locally.",
                isMotion = false,
                badges = listOf("Nothing Style", "Interactive"),
                accentHex = "#FF3B30"
            ),
            inputsSchema = SlateInputsSchema(
                inputs = listOf(
                    SlateInputDefinition("label", "Header Tag", InputType.text, "NODE-01", description = "Short label shown top left."),
                    SlateInputDefinition("mode", "Quick Mode", InputType.select, "RING", options = listOf("RING", "FOCUS", "SILENT"), description = "Tap pill on widget to cycle.")
                )
            ),
            inputValues = mapOf("label" to "NODE-01", "mode" to "RING"),
            html = """
                <main class="nd">
                  <div class="nd-top">
                    <span class="nd-tag"><i class="dot"></i>{{label}}</span>
                    <span class="nd-date">{{day-short}}</span>
                  </div>
                  <div class="nd-time">{{time}}</div>
                  <div class="nd-bot">
                    <div class="nd-bat">
                      <span class="nd-lbl">PWR</span>
                      <div class="nd-track"><div class="nd-fill"></div></div>
                      <span class="nd-pct">{{battery-pct}}</span>
                    </div>
                    <button id="ndMode" type="button" class="nd-pill">{{mode}}</button>
                  </div>
                </main>
            """.trimIndent(),
            css = """
                main.nd {
                  container-type: size; height: 100%; width: 100%;
                  background: radial-gradient(rgba(255,255,255,0.11) 1px, transparent 1px) 0 0 / 8px 8px, linear-gradient(145deg, rgba(32,36,46,0.86), rgba(20,23,30,0.92));
                  backdrop-filter: blur(22px);
                  border: 1px solid rgba(255,255,255,0.22); border-radius: 16cqmin;
                  padding: 8cqmin; color: #F0F4F8; font-family: ui-monospace, monospace;
                  display: flex; flex-direction: column; justify-content: space-between;
                }
                .nd-top { display: flex; justify-content: space-between; align-items: center; font-size: clamp(8px, 6cqmin, 11px); letter-spacing: 0.14em; color: #A1A1AA; }
                .nd-tag { display: inline-flex; align-items: center; gap: 6px; color: #FFFFFF; font-weight: 700; }
                .dot { width: 7px; height: 7px; border-radius: 50%; background: #FF3B30; display: inline-block; box-shadow: 0 0 8px #FF3B30; }
                .nd-time { font-size: clamp(24px, 32cqmin, 48px); font-weight: 800; letter-spacing: 0.06em; line-height: 1; text-shadow: 0 0 18px rgba(255,255,255,0.14); }
                .nd-bot { display: flex; align-items: center; justify-content: space-between; gap: 8px; }
                .nd-bat { flex: 1; min-width: 0; display: flex; align-items: center; gap: 6px; font-size: clamp(8px, 5.5cqmin, 11px); }
                .nd-lbl { color: #71717A; }
                .nd-track { flex: 1; height: 6px; border-radius: 99px; background: #27272A; overflow: hidden; }
                .nd-fill { height: 100%; width: calc(clamp(0.05, var(--battery, 0.72), 1) * 100%); background: #FFFFFF; border-radius: 99px; }
                .nd-pct { color: #FFFFFF; font-weight: 700; }
                .nd-pill {
                  border: 1px solid #FF3B30; background: #FF3B30; color: #FFFFFF;
                  border-radius: 99px; padding: 4px 10px; font-size: clamp(8px, 5.5cqmin, 10px);
                  font-weight: 800; letter-spacing: 0.1em; font-family: inherit; cursor: pointer;
                }
            """.trimIndent(),
            js = """
                (function() {
                  var modes = ["RING", "FOCUS", "SILENT"];
                  var cur = window.slate.getInput("mode", "RING");
                  var btn = document.getElementById("ndMode");
                  function paint() {
                    if (!btn) return;
                    btn.textContent = cur;
                    if (cur === "RING") {
                      btn.style.background = "#FF3B30"; btn.style.color = "#FFFFFF"; btn.style.borderColor = "#FF3B30";
                    } else if (cur === "FOCUS") {
                      btn.style.background = "#FFFFFF"; btn.style.color = "#09090B"; btn.style.borderColor = "#FFFFFF";
                    } else {
                      btn.style.background = "transparent"; btn.style.color = "#A1A1AA"; btn.style.borderColor = "#3F3F46";
                    }
                  }
                  paint();
                  if (btn) btn.onclick = function(e) {
                    if (e) e.stopPropagation();
                    var i = (modes.indexOf(cur) + 1) % modes.length;
                    cur = modes[i];
                    paint();
                    window.slate.setInput("mode", cur);
                  };
                })();
            """.trimIndent(),
            primaryInputKey = "mode",
            verifiedCreator = true,
            followersLabel = "29.4k"
        ),

        // 8. Material You Vitals (Expressive M3 Pastel Bento)
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "starter-material-vitals",
                name = "Material You Vitals",
                author = "Built-in",
                authorHandle = "",
                version = "1.1.0",
                defaultSize = "4x2",
                supportedSizes = listOf("2x2", "4x2", "4x4"),
                permissions = listOf("health", "time", "battery"),
                category = "Health",
                description = "Expressive Material 3 pastel bento tiles for HR, kcal, steps & sleep.",
                widgetInfo = "Playful rounded M3 expressive bento layout adapting softly to dark OLED screens with clear hierarchy across key daily vitals.",
                isMotion = false,
                badges = listOf("Material You", "Health"),
                accentHex = "#A78BFA"
            ),
            inputsSchema = SlateInputsSchema(
                inputs = listOf(
                    SlateInputDefinition("sleep_label", "Sleep Summary", InputType.text, "7h 42m", description = "Shown in the Sleep pill."),
                    SlateInputDefinition("kcal_label", "Calories", InputType.text, "518 kcal", description = "Daily active burn.")
                )
            ),
            inputValues = mapOf("sleep_label" to "7h 42m", "kcal_label" to "518 kcal"),
            html = """
                <main class="mv">
                  <div class="mv-tile lavender">
                    <small>STEPS</small>
                    <b>{{steps}}</b>
                    <div class="mv-pill">GOAL 10K</div>
                  </div>
                  <div class="mv-col">
                    <div class="mv-mini lime">
                      <small>HEART</small>
                      <b>{{heart-rate}}</b>
                    </div>
                    <div class="mv-mini row">
                      <div class="mv-chip sky"><small>SLEEP</small><b>{{sleep_label}}</b></div>
                      <div class="mv-chip rose"><small>BURN</small><b>{{kcal_label}}</b></div>
                    </div>
                  </div>
                </main>
            """.trimIndent(),
            css = """
                main.mv {
                  container-type: size; height: 100%; width: 100%;
                  background: #14121C; border-radius: 20px; padding: 6px;
                  border: 1px solid rgba(255,255,255,0.08);
                  display: flex; gap: 6px; color: #161320; font-family: -apple-system, Roboto, sans-serif;
                }
                .mv-tile {
                  width: 42%; min-width: 0; border-radius: 16px; padding: 10px;
                  display: flex; flex-direction: column; justify-content: space-between;
                }
                .lavender { background: linear-gradient(155deg, #D8CBFF, #A78BFA); }
                .lime { background: linear-gradient(135deg, #E2FF7A, #CCFF3F); }
                .sky { background: #BAE6FD; }
                .rose { background: #FECDD3; }
                .mv-col { flex: 1; min-width: 0; display: flex; flex-direction: column; gap: 6px; }
                .mv-mini { flex: 1; min-width: 0; border-radius: 14px; padding: 7px 10px; display: flex; flex-direction: column; justify-content: center; }
                .mv-mini.row { padding: 0; background: transparent; flex-direction: row; gap: 6px; }
                .mv-chip { flex: 1; min-width: 0; border-radius: 14px; padding: 6px 8px; display: flex; flex-direction: column; justify-content: center; overflow: hidden; }
                small { display: block; font-size: clamp(7px, 5cqmin, 9px); font-weight: 800; letter-spacing: 0.08em; opacity: 0.65; }
                b { display: block; font-size: clamp(11px, 11cqmin, 20px); font-weight: 900; line-height: 1.1; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
                .mv-tile b { font-size: clamp(16px, 18cqmin, 28px); }
                .mv-pill { align-self: flex-start; font-size: 8px; font-weight: 800; background: rgba(22,19,32,0.14); padding: 3px 7px; border-radius: 99px; }
                .mv-chip b { font-size: clamp(9px, 8cqmin, 12px); }
            """.trimIndent(),
            verifiedCreator = true,
            followersLabel = "24.2k"
        ),

        // 9. Flow Finance Tracker (Interactive Expense Logger)
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "starter-finance-tracker",
                name = "Flow Finance Tracker",
                author = "Built-in",
                authorHandle = "",
                version = "1.1.0",
                defaultSize = "4x2",
                supportedSizes = listOf("2x2", "4x2", "4x4"),
                permissions = listOf("local-state"),
                category = "Utilities",
                description = "Track daily spend live with one-tap +10, +50, −10 and reset buttons.",
                widgetInfo = "Fast offline expense logger persisted locally via window.slate.setInput(). Set your daily budget and currency symbol in Setup.",
                isMotion = false,
                badges = listOf("Interactive", "Finance"),
                accentHex = "#4ADE80"
            ),
            inputsSchema = SlateInputsSchema(
                inputs = listOf(
                    SlateInputDefinition("currency", "Currency", InputType.select, "$", options = listOf("$", "₹", "€", "£"), description = "Symbol shown beside amounts."),
                    SlateInputDefinition("budget", "Daily Budget", InputType.number, "200", description = "Target spend cap for today."),
                    SlateInputDefinition("spent", "Spent Today", InputType.number, "42", description = "Tap buttons on widget to log spend.")
                )
            ),
            inputValues = mapOf("currency" to "$", "budget" to "200", "spent" to "42"),
            html = """
                <main class="fn">
                  <div class="fn-top">
                    <div>
                      <small class="fn-lbl">SPENT TODAY</small>
                      <div id="fnSpent" class="fn-big">{{currency}}{{spent}}</div>
                    </div>
                    <div class="fn-right">
                      <small id="fnRem" class="fn-rem">Left {{currency}}158</small>
                      <svg viewBox="0 0 80 22" class="fn-spark">
                        <polyline points="2,18 18,13 32,15 48,7 64,10 78,4" fill="none" stroke="#4ADE80" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"/>
                      </svg>
                    </div>
                  </div>
                  <div class="fn-bar"><div id="fnFill" class="fn-fill"></div></div>
                  <div class="fn-actions">
                    <button id="fnSub" type="button" class="fn-btn">−10</button>
                    <button id="fnAdd10" type="button" class="fn-btn acc">+10</button>
                    <button id="fnAdd50" type="button" class="fn-btn acc">+50</button>
                    <button id="fnRst" type="button" class="fn-btn rst">↺</button>
                  </div>
                </main>
            """.trimIndent(),
            css = """
                main.fn {
                  container-type: size; height: 100%; width: 100%;
                  background: linear-gradient(145deg, #101D18 0%, #0E1116 100%);
                  border: 1px solid rgba(74,222,128,0.28); border-radius: 18px;
                  padding: 12px; color: #F5F4F8; display: flex; flex-direction: column; justify-content: space-between;
                }
                .fn-top { display: flex; justify-content: space-between; align-items: flex-start; gap: 8px; }
                .fn-lbl { font-size: 9px; font-weight: 800; letter-spacing: 0.1em; color: #4ADE80; }
                .fn-big { font-size: clamp(20px, 22cqmin, 32px); font-weight: 900; font-family: ui-monospace, monospace; line-height: 1.05; margin-top: 2px; }
                .fn-right { display: flex; flex-direction: column; align-items: flex-end; gap: 4px; }
                .fn-rem { font-size: 10px; color: #A4A1B5; font-family: ui-monospace, monospace; }
                .fn-spark { width: 72px; height: 22px; }
                .fn-bar { height: 6px; border-radius: 99px; background: #1E2E27; overflow: hidden; }
                .fn-fill { height: 100%; width: 21%; background: linear-gradient(90deg, #4ADE80, #CCFF3F); border-radius: 99px; transition: width 0.2s; }
                .fn-actions { display: flex; gap: 6px; }
                .fn-btn {
                  flex: 1; border: 1px solid rgba(255,255,255,0.1); background: #1B2420; color: #F5F4F8;
                  border-radius: 99px; padding: 6px 0; font-size: 12px; font-weight: 800; font-family: ui-monospace, monospace; cursor: pointer;
                }
                .fn-btn.acc { background: #4ADE80; color: #052E16; border-color: #4ADE80; }
                .fn-btn.rst { flex: 0.55; color: #A4A1B5; }
            """.trimIndent(),
            js = """
                (function() {
                  var cur = window.slate.getInput("currency", "$");
                  var budget = Math.max(1, parseInt(window.slate.getInput("budget", "200"), 10) || 200);
                  var spent = Math.max(0, parseInt(window.slate.getInput("spent", "42"), 10) || 0);
                  var spentEl = document.getElementById("fnSpent");
                  var remEl = document.getElementById("fnRem");
                  var fillEl = document.getElementById("fnFill");
                  function render() {
                    if (spentEl) spentEl.textContent = cur + spent;
                    var left = budget - spent;
                    if (remEl) {
                      remEl.textContent = left >= 0 ? ("Left " + cur + left) : ("Over " + cur + Math.abs(left));
                      remEl.style.color = left >= 0 ? "#A4A1B5" : "#F87171";
                    }
                    if (fillEl) {
                      fillEl.style.width = Math.min(100, Math.round((spent / budget) * 100)) + "%";
                      fillEl.style.background = left >= 0 ? "linear-gradient(90deg, #4ADE80, #CCFF3F)" : "#F87171";
                    }
                  }
                  render();
                  function bump(delta) {
                    return function(e) {
                      if (e) e.stopPropagation();
                      spent = delta === null ? 0 : Math.max(0, spent + delta);
                      render();
                      window.slate.setInput("spent", spent);
                    };
                  }
                  var s = document.getElementById("fnSub");
                  var a1 = document.getElementById("fnAdd10");
                  var a5 = document.getElementById("fnAdd50");
                  var r = document.getElementById("fnRst");
                  if (s) s.onclick = bump(-10);
                  if (a1) a1.onclick = bump(10);
                  if (a5) a5.onclick = bump(50);
                  if (r) r.onclick = bump(null);
                })();
            """.trimIndent(),
            primaryInputKey = "budget",
            verifiedCreator = true,
            followersLabel = "16.8k"
        ),

        // 10. Cyber CRT Terminal (Retro Phosphor Status)
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "starter-retro-crt",
                name = "Cyber CRT Terminal",
                author = "Built-in",
                authorHandle = "",
                version = "1.1.0",
                defaultSize = "4x2",
                supportedSizes = listOf("2x2", "4x2", "4x4"),
                permissions = listOf("time", "battery", "device", "local-state"),
                category = "Battery",
                description = "Phosphor-lime scanline CRT console with RAM/BAT meters & SYNC ping.",
                widgetInfo = "Classic green-phosphor monospace terminal displaying live clock, battery, and RAM usage. Tap SYNC to trigger a pulse ping.",
                isMotion = false,
                badges = listOf("Retro", "CRT"),
                accentHex = "#CCFF3F"
            ),
            inputsSchema = SlateInputsSchema(
                inputs = listOf(
                    SlateInputDefinition("prompt_tag", "Host Tag", InputType.text, "slate@android", description = "Shown in the top terminal line.")
                )
            ),
            inputValues = mapOf("prompt_tag" to "slate@android", "pings" to "1"),
            html = """
                <main class="crt">
                  <div class="crt-head"><span>&gt; {{prompt_tag}}</span><span id="crtState">ONLINE</span></div>
                  <div class="crt-clock">{{time}}</div>
                  <div class="crt-rows">
                    <div class="crt-r"><span>BAT</span><div class="crt-m"><div class="b"></div></div><b>{{battery-pct}}</b></div>
                    <div class="crt-r"><span>RAM</span><div class="crt-m"><div class="r"></div></div><b>{{ram-used}}</b></div>
                  </div>
                  <div class="crt-foot">
                    <span>{{day-short}} · {{temp}}</span>
                    <button id="crtSync" type="button">SYNC</button>
                  </div>
                </main>
            """.trimIndent(),
            css = """
                main.crt {
                  container-type: size; height: 100%; width: 100%;
                  background: repeating-linear-gradient(to bottom, rgba(204,255,63,0.04) 0 1px, transparent 1px 3px), #050805;
                  border: 1.5px solid #2D4A1E; border-radius: 14px; padding: 10px 12px;
                  color: #CCFF3F; font-family: ui-monospace, monospace;
                  display: flex; flex-direction: column; justify-content: space-between;
                }
                .crt-head { display: flex; justify-content: space-between; font-size: 9px; opacity: 0.8; letter-spacing: 0.08em; }
                .crt-clock { font-size: clamp(22px, 26cqmin, 38px); font-weight: 800; line-height: 1; text-shadow: 0 0 12px rgba(204,255,63,0.4); }
                .crt-rows { display: flex; flex-direction: column; gap: 4px; font-size: 9px; }
                .crt-r { display: flex; align-items: center; gap: 6px; }
                .crt-m { flex: 1; height: 5px; background: #14220E; border-radius: 2px; overflow: hidden; }
                .crt-m .b { height: 100%; width: calc(clamp(0.05, var(--battery, 0.72), 1) * 100%); background: #CCFF3F; }
                .crt-m .r { height: 100%; width: 58%; background: #4ADE80; }
                .crt-foot { display: flex; justify-content: space-between; align-items: center; font-size: 9px; color: #86EFAC; }
                #crtSync {
                  border: 1px solid #CCFF3F; background: transparent; color: #CCFF3F;
                  border-radius: 6px; padding: 3px 9px; font-family: inherit; font-size: 9px; font-weight: 800; cursor: pointer;
                }
            """.trimIndent(),
            js = """
                (function() {
                  var n = parseInt(window.slate.getInput("pings", "1"), 10) || 1;
                  var btn = document.getElementById("crtSync");
                  var st = document.getElementById("crtState");
                  if (btn) btn.onclick = function(e) {
                    if (e) e.stopPropagation();
                    n = n + 1;
                    if (st) st.textContent = "SYNC #" + n;
                    window.slate.setInput("pings", n);
                  };
                })();
            """.trimIndent(),
            primaryInputKey = "prompt_tag",
            verifiedCreator = true,
            followersLabel = "14.1k"
        ),

        // 11. Minimal Desk Note (Editable Quote/Note Card)
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "starter-quick-note",
                name = "Minimal Desk Note",
                author = "Built-in",
                authorHandle = "",
                version = "1.1.0",
                defaultSize = "4x2",
                supportedSizes = listOf("2x2", "4x2", "4x4"),
                permissions = listOf("time", "local-state"),
                category = "Utilities",
                description = "Calm pinned note or daily mantra with instant Dark/Paper toggle.",
                widgetInfo = "Edit the note and attribution anytime in Setup. Tap the Theme pill to flip between OLED Dark and warm Paper card styling.",
                isMotion = false,
                badges = listOf("Minimal", "Interactive"),
                accentHex = "#FB923C"
            ),
            inputsSchema = SlateInputsSchema(
                inputs = listOf(
                    SlateInputDefinition("note", "Note Text", InputType.text, "Ship small, ship often, stay curious.", description = "Displayed prominently on the card."),
                    SlateInputDefinition("author", "Attribution", InputType.text, "Daily note", description = "Shown bottom left."),
                    SlateInputDefinition("paper", "Style", InputType.select, "dark", options = listOf("dark", "paper"), description = "Tap pill on widget to toggle.")
                )
            ),
            inputValues = mapOf("note" to "Ship small, ship often, stay curious.", "author" to "Daily note", "paper" to "dark"),
            html = """
                <main id="qnCard" class="qn">
                  <div class="qn-top">
                    <span class="qn-mark">“</span>
                    <button id="qnToggle" type="button" class="qn-pill">PAPER</button>
                  </div>
                  <div class="qn-text">{{note}}</div>
                  <div class="qn-foot"><span>{{author}}</span><span>{{date}}</span></div>
                </main>
            """.trimIndent(),
            css = """
                main.qn {
                  container-type: size; height: 100%; width: 100%;
                  background: #1A1622; color: #F5F4F8; border: 1px solid rgba(251,146,60,0.3);
                  border-radius: 18px; padding: 14px; display: flex; flex-direction: column; justify-content: space-between;
                }
                main.qn.paper {
                  background: #FBF7F0; color: #1F1B16; border-color: rgba(31,27,22,0.12);
                }
                .qn-top { display: flex; justify-content: space-between; align-items: center; }
                .qn-mark { font-size: 28px; line-height: 0.7; color: #FB923C; font-weight: 900; }
                .qn-pill {
                  border: 1px solid rgba(251,146,60,0.45); background: rgba(251,146,60,0.14); color: #FB923C;
                  border-radius: 99px; padding: 3px 9px; font-size: 9px; font-weight: 800; letter-spacing: 0.08em; cursor: pointer;
                }
                .qn-text { font-size: clamp(13px, 11cqmin, 19px); font-weight: 700; line-height: 1.3; }
                .qn-foot { display: flex; justify-content: space-between; font-size: 10px; opacity: 0.65; }
            """.trimIndent(),
            js = """
                (function() {
                  var mode = window.slate.getInput("paper", "dark");
                  var card = document.getElementById("qnCard");
                  var btn = document.getElementById("qnToggle");
                  function paint() {
                    if (card) card.className = "qn" + (mode === "paper" ? " paper" : "");
                    if (btn) btn.textContent = mode === "paper" ? "DARK" : "PAPER";
                  }
                  paint();
                  if (btn) btn.onclick = function(e) {
                    if (e) e.stopPropagation();
                    mode = mode === "paper" ? "dark" : "paper";
                    paint();
                    window.slate.setInput("paper", mode);
                  };
                })();
            """.trimIndent(),
            primaryInputKey = "note",
            verifiedCreator = true,
            followersLabel = "9.3k"
        ),

        // 12. Signal Hub (Live Wi-Fi / Mobile / Offline / VPN / Bluetooth)
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "starter-connectivity-hub",
                name = "Signal Hub",
                author = "Built-in",
                authorHandle = "",
                version = "1.1.1",
                defaultSize = "4x2",
                supportedSizes = listOf("2x2", "4x2"),
                permissions = listOf("network", "bluetooth", "battery"),
                category = "Network",
                description = "Live Wi-Fi signal bar, Mobile/Offline state, VPN & earbuds battery.",
                widgetInfo = "Reads real Android ConnectivityManager status (never fakes Wi-Fi when offline) alongside VPN and connected Bluetooth headset battery.",
                isMotion = false,
                badges = listOf("Live", "Network"),
                accentHex = "#60A5FA"
            ),
            html = """
                <main class="sig">
                  <div class="sig-top">
                    <span class="sig-badge"><i class="sdot"></i>{{network-status}}</span>
                    <span class="sig-vpn">VPN {{vpn-state}}</span>
                  </div>
                  <div class="sig-mid">
                    <div class="sig-card">
                      <small>WI-FI</small>
                      <b>{{wifi-state}}</b>
                    </div>
                    <div class="sig-card">
                      <small>BLUETOOTH</small>
                      <b>{{bt-battery}}</b>
                    </div>
                  </div>
                  <div class="sig-bars">
                    <div class="sig-lbl"><span>SIGNAL</span><span>{{wifi-signal}}</span></div>
                    <div class="sig-track"><div class="sig-fill"></div></div>
                  </div>
                </main>
            """.trimIndent(),
            css = """
                main.sig {
                  container-type: size; height: 100%; width: 100%;
                  background: linear-gradient(145deg, #101A2B 0%, #0C1018 100%);
                  border: 1px solid rgba(96,165,250,0.3); border-radius: 18px;
                  padding: 12px; color: #F5F4F8; display: flex; flex-direction: column; justify-content: space-between;
                }
                .sig-top { display: flex; justify-content: space-between; align-items: center; }
                .sig-badge { display: inline-flex; align-items: center; gap: 6px; font-size: 11px; font-weight: 800; color: #93C5FD; }
                .sdot { width: 7px; height: 7px; border-radius: 50%; background: #4ADE80; box-shadow: 0 0 8px #4ADE80; display: inline-block; }
                .sig-vpn { font-size: 9px; font-weight: 700; padding: 3px 8px; border-radius: 99px; background: rgba(255,255,255,0.08); color: #CBD5E1; font-family: ui-monospace, monospace; }
                .sig-mid { display: flex; gap: 8px; }
                .sig-card { flex: 1; background: rgba(255,255,255,0.045); border: 1px solid rgba(255,255,255,0.07); border-radius: 12px; padding: 8px 10px; min-width: 0; }
                small { display: block; font-size: 8px; letter-spacing: 0.1em; color: #94A3B8; font-weight: 700; }
                b { display: block; font-size: 13px; color: #F8FAFC; margin-top: 2px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
                .sig-lbl { display: flex; justify-content: space-between; font-size: 9px; color: #93C5FD; font-family: ui-monospace, monospace; margin-bottom: 4px; }
                .sig-track { height: 6px; border-radius: 99px; background: rgba(96,165,250,0.16); overflow: hidden; }
                .sig-fill { height: 100%; width: {{wifi-signal}}; background: linear-gradient(90deg, #60A5FA, #5EEAD4); border-radius: 99px; }
            """.trimIndent(),
            verifiedCreator = true,
            followersLabel = "12.4k"
        ),

        // 13. Quote Clock (Editorial Serif weaving live time into a calm poetic line)
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "starter-quote-clock",
                name = "Quote Clock",
                author = "Built-in",
                authorHandle = "",
                version = "1.3.0",
                defaultSize = "4x2",
                supportedSizes = listOf("2x2", "4x2", "4x4"),
                permissions = listOf("time", "local-state"),
                category = "Clock",
                description = "Editorial serif clock weaving live time inside a calm quote.",
                widgetInfo = "KWGT-caliber literary clock where the live time sits naturally inside a serif sentence. Tap the pill to switch between Slate Glass and warm Paper.",
                isMotion = false,
                badges = listOf("Editorial", "Serif"),
                accentHex = "#C4F169"
            ),
            inputsSchema = SlateInputsSchema(
                inputs = listOf(
                    SlateInputDefinition("mood", "Quote Mood", InputType.select, "focus", options = listOf("focus", "calm", "bold"), description = "Changes the poetic line around the time."),
                    SlateInputDefinition("paper", "Surface", InputType.select, "dark", options = listOf("dark", "paper"), description = "Tap pill on widget to toggle.")
                )
            ),
            inputValues = mapOf("mood" to "focus", "paper" to "dark"),
            html = """
                <main id="qcRoot" class="qc">
                  <div class="qc-top">
                    <span class="qc-kicker">{{day}} · {{month-short}}</span>
                    <button id="qcBtn" type="button" class="qc-pill">PAPER</button>
                  </div>
                  <div id="qcText" class="qc-line">It’s <em>{{time}}</em> — a quiet hour to build something lasting.</div>
                  <div class="qc-foot"><span>{{weather-condition}}</span><span>{{date}}</span></div>
                </main>
            """.trimIndent(),
            css = """
                main.qc {
                  container-type: size; height: 100%; width: 100%;
                  background: linear-gradient(145deg, rgba(32,37,49,0.92), rgba(20,23,31,0.96));
                  backdrop-filter: blur(22px);
                  border: 1px solid rgba(255,255,255,0.18); border-radius: 20px; padding: 14px 16px;
                  color: #F0F4F8; display: flex; flex-direction: column; justify-content: space-between;
                  font-family: Georgia, 'Noto Serif', serif;
                }
                main.qc.paper {
                  background: linear-gradient(145deg, #FBF8F1, #F1EAE0);
                  color: #1D1A16; border-color: rgba(29,26,22,0.12);
                }
                .qc-top { display: flex; justify-content: space-between; align-items: center; font-family: system-ui, sans-serif; }
                .qc-kicker { font-size: 9px; font-weight: 700; letter-spacing: 0.14em; text-transform: uppercase; opacity: 0.65; }
                .qc-pill {
                  border: 1px solid rgba(196,241,105,0.45); background: rgba(196,241,105,0.15); color: #C4F169;
                  border-radius: 99px; padding: 3px 9px; font-size: 8.5px; font-weight: 800; letter-spacing: 0.1em; cursor: pointer;
                }
                main.qc.paper .qc-pill { color: #3F6212; border-color: rgba(63,98,18,0.3); background: rgba(63,98,18,0.08); }
                .qc-line { font-size: clamp(16px, 14cqmin, 24px); line-height: 1.28; font-weight: 500; letter-spacing: -0.01em; }
                .qc-line em { font-style: italic; font-weight: 700; color: var(--accent, #C4F169); }
                main.qc.paper .qc-line em { color: #3F6212; }
                .qc-foot { display: flex; justify-content: space-between; font-family: system-ui, sans-serif; font-size: 9.5px; opacity: 0.58; }
            """.trimIndent(),
            js = """
                (function() {
                  var paper = window.slate.getInput("paper", "dark") === "paper";
                  var mood = window.slate.getInput("mood", "focus");
                  var root = document.getElementById("qcRoot");
                  var btn = document.getElementById("qcBtn");
                  var txt = document.getElementById("qcText");
                  var lines = {
                    focus: "It’s <em>{{time}}</em> — a quiet hour to build something lasting.",
                    calm: "Pause at <em>{{time}}</em>. Breathe deep, keep moving gently.",
                    bold: "It’s <em>{{time}}</em>. Ship the work you came here to do."
                  };
                  if (txt && lines[mood]) txt.innerHTML = lines[mood];
                  function paint() {
                    if (root) root.className = "qc" + (paper ? " paper" : "");
                    if (btn) btn.textContent = paper ? "SLATE" : "PAPER";
                  }
                  paint();
                  if (btn) btn.onclick = function(e) {
                    if (e) e.stopPropagation();
                    paper = !paper;
                    paint();
                    window.slate.setInput("paper", paper ? "paper" : "dark");
                  };
                })();
            """.trimIndent(),
            primaryInputKey = "mood",
            verifiedCreator = true,
            followersLabel = "22.6k"
        ),

        // 14. Material 3 Expressive Temp Pill
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "starter-m3-temp-pill",
                name = "M3 Expressive Temp",
                author = "Built-in",
                authorHandle = "",
                version = "1.3.0",
                defaultSize = "4x2",
                supportedSizes = listOf("2x2", "4x2", "4x4"),
                permissions = listOf("weather", "location", "network"),
                category = "Weather",
                description = "Oversized Material 3 pastel pill weather with inline SVG icon.",
                widgetInfo = "Playful expressive Material 3 pill layout pairing crisp sky/lavender tonal cards with real Open-Meteo temperature, UV, and humidity.",
                isMotion = false,
                badges = listOf("Material 3", "Weather"),
                accentHex = "#60A5FA"
            ),
            html = """
                <main data-slate-action="refresh" class="m3t">
                  <div class="m3t-hero">
                    <img src="{{weather-icon}}" class="m3t-ico" alt=""/>
                    <div class="m3t-temp">{{temp}}</div>
                  </div>
                  <div class="m3t-side">
                    <div class="m3t-city">{{city}}</div>
                    <div class="m3t-cond">{{weather-condition}}</div>
                    <div class="m3t-pills">
                      <span>UV {{uv-index}}</span>
                      <span>{{humidity}}</span>
                    </div>
                  </div>
                </main>
            """.trimIndent(),
            css = """
                main.m3t {
                  container-type: size; height: 100%; width: 100%;
                  background: linear-gradient(135deg, #DBEAFE 0%, #EDE9FE 100%);
                  border-radius: 28px; padding: 12px 16px; color: #172554;
                  border: 1px solid rgba(255,255,255,0.65);
                  display: flex; align-items: center; justify-content: space-between; gap: 12px;
                }
                .m3t-hero {
                  display: flex; align-items: center; gap: 8px;
                  background: rgba(255,255,255,0.65); border-radius: 999px;
                  padding: 10px 16px; flex-shrink: 0;
                }
                .m3t-ico { width: 34px; height: 34px; }
                .m3t-temp { font-size: clamp(24px, 28cqmin, 38px); font-weight: 900; letter-spacing: -0.04em; line-height: 1; }
                .m3t-side { flex: 1; min-width: 0; display: flex; flex-direction: column; align-items: flex-end; gap: 4px; text-align: right; }
                .m3t-city { font-size: 15px; font-weight: 800; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; max-width: 100%; }
                .m3t-cond { font-size: 11px; color: #334155; font-weight: 600; }
                .m3t-pills { display: flex; gap: 5px; margin-top: 2px; }
                .m3t-pills span { font-size: 9.5px; font-weight: 800; background: #1E3A8A; color: #EFF6FF; padding: 3px 8px; border-radius: 99px; }
            """.trimIndent(),
            verifiedCreator = true,
            followersLabel = "19.5k"
        ),

        // 15. Thermostat Arc Gauge
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "starter-thermostat-arc",
                name = "Thermo Arc Gauge",
                author = "Built-in",
                authorHandle = "",
                version = "1.3.0",
                defaultSize = "2x2",
                supportedSizes = listOf("2x2", "4x2", "4x4"),
                permissions = listOf("weather", "location", "network"),
                category = "Weather",
                description = "Sleek curved cool-to-warm thermostat dial with live AQI.",
                widgetInfo = "Precision SVG thermal arc dial mapping outdoor temperature smoothly from cool sky blue to warm amber.",
                isMotion = false,
                badges = listOf("Gauge", "Sleek"),
                accentHex = "#FB923C"
            ),
            html = """
                <main data-slate-action="refresh" class="th">
                  <svg viewBox="0 0 120 82" class="th-svg">
                    <defs>
                      <linearGradient id="thGrad" x1="0" y1="1" x2="1" y2="0">
                        <stop offset="0%" stop-color="#60A5FA"/>
                        <stop offset="50%" stop-color="#C4F169"/>
                        <stop offset="100%" stop-color="#FB923C"/>
                      </linearGradient>
                    </defs>
                    <path d="M16 70 A 48 48 0 1 1 104 70" fill="none" stroke="rgba(255,255,255,0.12)" stroke-width="10" stroke-linecap="round"/>
                    <path d="M16 70 A 48 48 0 1 1 92 34" fill="none" stroke="url(#thGrad)" stroke-width="10" stroke-linecap="round"/>
                  </svg>
                  <div class="th-center">
                    <div class="th-temp">{{temp}}</div>
                    <div class="th-lbl">{{city}}</div>
                  </div>
                  <div class="th-foot"><span>HUM {{humidity}}</span><span>AQI {{aqi}}</span></div>
                </main>
            """.trimIndent(),
            css = """
                main.th {
                  container-type: size; height: 100%; width: 100%; position: relative;
                  background: linear-gradient(155deg, rgba(30,36,48,0.92), rgba(18,22,30,0.96));
                  backdrop-filter: blur(22px);
                  border: 1px solid rgba(255,255,255,0.16); border-radius: 22px; padding: 10px 12px;
                  color: #F0F4F8; display: flex; flex-direction: column; align-items: center; justify-content: space-between;
                }
                .th-svg { width: 88%; max-width: 150px; height: auto; }
                .th-center { position: absolute; top: 44%; left: 50%; transform: translate(-50%, -44%); text-align: center; }
                .th-temp { font-size: clamp(20px, 24cqmin, 32px); font-weight: 800; line-height: 1; font-family: ui-monospace, monospace; }
                .th-lbl { font-size: 9px; color: #9FB0C7; margin-top: 2px; letter-spacing: 0.08em; text-transform: uppercase; }
                .th-foot { width: 100%; display: flex; justify-content: space-between; font-size: 8.5px; color: #9FB0C7; font-family: ui-monospace, monospace; }
            """.trimIndent(),
            verifiedCreator = true,
            followersLabel = "15.2k"
        ),

        // 16. Editorial Split Clock (KWGT-caliber stacked typography)
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "starter-editorial-clock",
                name = "Editorial Split Clock",
                author = "Built-in",
                authorHandle = "",
                version = "1.3.0",
                defaultSize = "2x2",
                supportedSizes = listOf("2x2", "4x2", "4x4"),
                permissions = listOf("time", "battery"),
                category = "Clock",
                description = "Oversized stacked hour/minute typography with date rail.",
                widgetInfo = "Bold magazine-inspired split clock pairing crisp stacked numerals with a slim vertical date and battery rail.",
                isMotion = false,
                badges = listOf("KWGT Style", "Bold"),
                accentHex = "#9C8CFF"
            ),
            html = """
                <main data-slate-action="refresh" class="ec">
                  <div class="ec-left">
                    <div class="ec-hr">{{hour}}</div>
                    <div class="ec-min">{{minute}}</div>
                  </div>
                  <div class="ec-rail">
                    <span class="ec-day">{{day-short}}</span>
                    <span class="ec-dt">{{date}}</span>
                    <div class="ec-bar"><div class="ec-fill"></div></div>
                    <span class="ec-bat">{{battery-pct}}</span>
                  </div>
                </main>
            """.trimIndent(),
            css = """
                main.ec {
                  container-type: size; height: 100%; width: 100%;
                  background: linear-gradient(155deg, rgba(31,36,48,0.94), rgba(18,21,28,0.98));
                  backdrop-filter: blur(22px);
                  border: 1px solid rgba(255,255,255,0.18); border-radius: 22px; padding: 12px 14px;
                  color: #F0F4F8; display: flex; align-items: stretch; justify-content: space-between; gap: 10px;
                }
                .ec-left { display: flex; flex-direction: column; justify-content: center; line-height: 0.84; flex: 1; min-width: 0; }
                .ec-hr { font-size: clamp(34px, 42cqmin, 66px); font-weight: 900; letter-spacing: -0.05em; color: #F0F4F8; }
                .ec-min { font-size: clamp(34px, 42cqmin, 66px); font-weight: 300; letter-spacing: -0.05em; color: var(--accent, #9C8CFF); }
                .ec-rail { display: flex; flex-direction: column; align-items: flex-end; justify-content: space-between; text-align: right; font-family: ui-monospace, monospace; }
                .ec-day { font-size: 10px; font-weight: 800; color: var(--accent, #9C8CFF); letter-spacing: 0.14em; text-transform: uppercase; }
                .ec-dt { font-size: 9px; color: #9FB0C7; }
                .ec-bar { width: 4px; flex: 1; margin: 6px 0; border-radius: 99px; background: rgba(255,255,255,0.12); overflow: hidden; display: flex; align-items: flex-end; }
                .ec-fill { width: 100%; height: calc(clamp(0.08, var(--battery, 0.72), 1) * 100%); background: #C4F169; border-radius: 99px; }
                .ec-bat { font-size: 9.5px; font-weight: 800; color: #C4F169; }
            """.trimIndent(),
            verifiedCreator = true,
            followersLabel = "27.1k"
        ),

        // 17. Nothing Dot Weather
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "starter-nothing-weather",
                name = "Nothing Dot Weather",
                author = "Built-in",
                authorHandle = "",
                version = "1.3.0",
                defaultSize = "4x2",
                supportedSizes = listOf("2x2", "4x2"),
                permissions = listOf("weather", "time", "network"),
                category = "Weather",
                description = "Monochrome dot-matrix glass weather with red accent dot.",
                widgetInfo = "Minimal industrial weather tile pairing dot-matrix background texture, bold tabular temp, and a single crimson status dot.",
                isMotion = false,
                badges = listOf("Nothing Style", "Glass"),
                accentHex = "#FF3B30"
            ),
            html = """
                <main data-slate-action="refresh" class="nw">
                  <div class="nw-top">
                    <span class="nw-tag"><i class="nw-dot"></i>{{city}}</span>
                    <span class="nw-cond">{{weather-condition}}</span>
                  </div>
                  <div class="nw-mid">
                    <div class="nw-temp">{{temp}}</div>
                    <img src="{{weather-icon}}" class="nw-ico" alt=""/>
                  </div>
                  <div class="nw-bot"><span>WIND {{wind}}</span><span>HUM {{humidity}}</span><span>AQI {{aqi}}</span></div>
                </main>
            """.trimIndent(),
            css = """
                main.nw {
                  container-type: size; height: 100%; width: 100%;
                  background: radial-gradient(rgba(255,255,255,0.12) 1px, transparent 1px) 0 0 / 8px 8px, linear-gradient(145deg, rgba(31,34,42,0.88), rgba(18,20,26,0.94));
                  backdrop-filter: blur(22px);
                  border: 1px solid rgba(255,255,255,0.22); border-radius: 20px; padding: 12px 14px;
                  color: #F0F4F8; font-family: ui-monospace, monospace;
                  display: flex; flex-direction: column; justify-content: space-between;
                }
                .nw-top { display: flex; justify-content: space-between; align-items: center; font-size: 9.5px; letter-spacing: 0.1em; text-transform: uppercase; color: #9FB0C7; }
                .nw-tag { display: inline-flex; align-items: center; gap: 6px; color: #F0F4F8; font-weight: 800; }
                .nw-dot { width: 7px; height: 7px; border-radius: 50%; background: #FF3B30; box-shadow: 0 0 8px #FF3B30; display: inline-block; }
                .nw-mid { display: flex; justify-content: space-between; align-items: center; }
                .nw-temp { font-size: clamp(28px, 34cqmin, 46px); font-weight: 800; letter-spacing: -0.02em; line-height: 1; }
                .nw-ico { width: 42px; height: 42px; opacity: 0.95; }
                .nw-bot { display: flex; justify-content: space-between; font-size: 9px; color: #9FB0C7; border-top: 1px solid rgba(255,255,255,0.12); padding-top: 6px; }
            """.trimIndent(),
            verifiedCreator = true,
            followersLabel = "24.8k"
        ),

        // 18. Bento Command Bar (4x2 All-in-one KWGT Dashboard)
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "starter-bento-command",
                name = "Bento Command Bar",
                author = "Built-in",
                authorHandle = "",
                version = "1.3.0",
                defaultSize = "4x2",
                supportedSizes = listOf("4x2", "4x4"),
                permissions = listOf("time", "weather", "battery", "network", "calendar"),
                category = "Utilities",
                description = "All-in-one frosted bento dashboard: Clock, Temp, Wi-Fi & Event.",
                widgetInfo = "Replaces 4 separate widgets with one cohesive frosted slate command panel covering time, weather, battery, connectivity, and your next calendar event.",
                isMotion = false,
                badges = listOf("KWGT Style", "All-in-One"),
                accentHex = "#5EEAD4"
            ),
            html = """
                <main data-slate-action="refresh" class="bc">
                  <div class="bc-main">
                    <div class="bc-time">{{time}}</div>
                    <div class="bc-evt">{{next-event-time}} · {{next-event}}</div>
                  </div>
                  <div class="bc-grid">
                    <div class="bc-tile"><small>TEMP</small><b>{{temp}}</b></div>
                    <div class="bc-tile"><small>BAT</small><b class="lim">{{battery-pct}}</b></div>
                    <div class="bc-tile"><small>NET</small><b>{{cell-type}}</b></div>
                    <div class="bc-tile"><small>ALERTS</small><b class="lav">{{notif-count}}</b></div>
                  </div>
                </main>
            """.trimIndent(),
            css = """
                main.bc {
                  container-type: size; height: 100%; width: 100%;
                  background: linear-gradient(145deg, rgba(31,38,52,0.9), rgba(19,23,32,0.95));
                  backdrop-filter: blur(22px);
                  border: 1px solid rgba(255,255,255,0.18); border-radius: 22px; padding: 11px 13px;
                  color: #F0F4F8; display: flex; flex-direction: column; justify-content: space-between; gap: 8px;
                }
                .bc-main { display: flex; justify-content: space-between; align-items: baseline; gap: 8px; min-width: 0; }
                .bc-time { font-size: clamp(22px, 26cqmin, 36px); font-weight: 900; letter-spacing: -0.04em; line-height: 1; }
                .bc-evt { font-size: 10px; color: #9FB0C7; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; max-width: 55%; }
                .bc-grid { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 6px; }
                .bc-tile { background: rgba(255,255,255,0.06); border: 1px solid rgba(255,255,255,0.1); border-radius: 12px; padding: 7px 6px; text-align: center; min-width: 0; overflow: hidden; }
                small { display: block; font-size: 7.5px; letter-spacing: 0.08em; color: #9FB0C7; font-weight: 700; }
                b { display: block; font-size: 12px; font-weight: 800; margin-top: 2px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
                b.lim { color: #C4F169; }
                b.lav { color: #9C8CFF; }
            """.trimIndent(),
            verifiedCreator = true,
            followersLabel = "31.4k"
        ),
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
                  <div class="wc-col"><small>TOKYO</small><b id="tzTokyo">--:--</b><span>JST</span></div>
                  <div class="wc-col"><small>NEW YORK</small><b id="tzNy">--:--</b><span>EST</span></div>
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
            js = """
                function fmt(tz) {
                  try { return new Intl.DateTimeFormat('en-GB', { hour: '2-digit', minute: '2-digit', hour12: false, timeZone: tz }).format(new Date()); }
                  catch (e) { return '--:--'; }
                }
                var t = document.getElementById('tzTokyo');
                var n = document.getElementById('tzNy');
                if (t) t.textContent = fmt('Asia/Tokyo');
                if (n) n.textContent = fmt('America/New_York');
            """.trimIndent(),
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

        ,
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "w-minimal-time",
                name = "Pure Time",
                author = "Built-in",
                authorHandle = "",
                defaultSize = "2x2",
                supportedSizes = listOf("1x1", "2x2", "4x2", "4x4"),
                permissions = listOf("time", "battery", "weather", "steps", "media", "calendar", "device", "local-state"),
                category = "Time",
                description = "Pure Time — Minimal Slate widget ready to customize.",
                widgetInfo = "Pure Time uses live Slate tokens and adapts automatically across sizes.",
                isMotion = false,
                badges = listOf("Minimal"),
                accentHex = "#A78BFA"
            ),
            html = """<main data-slate-action="block-open" class="st"><div style="display:grid;place-items:center;height:100%;text-align:center"><div><div style="font-size:clamp(22px,24cqmin,44px);font-weight:800;letter-spacing:-.04em">{{time}}</div><div style="font-size:clamp(9px,7cqmin,12px);color:#8E8AA3;margin-top:4px">{{date}}</div></div></div></main>""",
            css = """main.st { container-type: size; width: 100%; height: 100%; min-height: 100%; box-sizing: border-box; padding: 12px 14px; border-radius: 18px; background: #0B0A10; border: 1px solid rgba(255,255,255,0.08); color: #F5F4F8; font-family: -apple-system, Roboto, sans-serif; }""",
            js = "",
            inputsSchema = SlateInputsSchema()
        )
        ,
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "w-lime-clock",
                name = "Acid Clock",
                author = "Built-in",
                authorHandle = "",
                defaultSize = "4x2",
                supportedSizes = listOf("1x1", "2x2", "4x2", "4x4"),
                permissions = listOf("time", "battery", "weather", "steps", "media", "calendar", "device", "local-state"),
                category = "Time",
                description = "Acid Clock — OLED Slate widget ready to customize.",
                widgetInfo = "Acid Clock uses live Slate tokens and adapts automatically across sizes.",
                isMotion = false,
                badges = listOf("OLED"),
                accentHex = "#CCFF3F"
            ),
            html = """<main data-slate-action="block-open" class="st"><div style="display:flex;justify-content:space-between;align-items:flex-end;height:100%"><div><div style="font-size:10px;color:#CCFF3F;letter-spacing:.12em;font-weight:700">LIVE</div><div style="font-size:clamp(26px,26cqmin,48px);font-weight:800;font-family:monospace;line-height:1">{{time}}</div></div><div style="font-size:12px;color:#A4A1B5">{{date}}</div></div></main>""",
            css = """main.st { container-type: size; width: 100%; height: 100%; min-height: 100%; box-sizing: border-box; padding: 12px 14px; border-radius: 18px; background: #0E0F0B; border: 1px solid rgba(255,255,255,0.08); color: #F5F4F8; font-family: -apple-system, Roboto, sans-serif; }""",
            js = "",
            inputsSchema = SlateInputsSchema()
        )
        ,
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "w-day-arc",
                name = "Day Progress",
                author = "Built-in",
                authorHandle = "",
                defaultSize = "2x2",
                supportedSizes = listOf("1x1", "2x2", "4x2", "4x4"),
                permissions = listOf("time", "battery", "weather", "steps", "media", "calendar", "device", "local-state"),
                category = "Time",
                description = "Day Progress — Progress Slate widget ready to customize.",
                widgetInfo = "Day Progress uses live Slate tokens and adapts automatically across sizes.",
                isMotion = false,
                badges = listOf("Progress"),
                accentHex = "#60A5FA"
            ),
            html = """<main data-slate-action="block-open" class="st"><div style="display:flex;flex-direction:column;justify-content:space-between;height:100%"><small style="color:#60A5FA;font-weight:700;letter-spacing:.1em">DAY</small><b style="font-size:clamp(20px,20cqmin,36px);font-family:monospace">{{day-progress-pct}}</b><div style="height:6px;border-radius:99px;background:#23273A;overflow:hidden"><div style="height:100%;width:calc(clamp(0,var(--day-progress,.5),1)*100%);background:#60A5FA"></div></div></div></main>""",
            css = """main.st { container-type: size; width: 100%; height: 100%; min-height: 100%; box-sizing: border-box; padding: 12px 14px; border-radius: 18px; background: #11131D; border: 1px solid rgba(255,255,255,0.08); color: #F5F4F8; font-family: -apple-system, Roboto, sans-serif; }""",
            js = "",
            inputsSchema = SlateInputsSchema()
        )
        ,
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "w-alarm-card",
                name = "Next Alarm",
                author = "Built-in",
                authorHandle = "",
                defaultSize = "2x2",
                supportedSizes = listOf("1x1", "2x2", "4x2", "4x4"),
                permissions = listOf("time", "battery", "weather", "steps", "media", "calendar", "device", "local-state"),
                category = "Time",
                description = "Next Alarm — Utility Slate widget ready to customize.",
                widgetInfo = "Next Alarm uses live Slate tokens and adapts automatically across sizes.",
                isMotion = false,
                badges = listOf("Utility"),
                accentHex = "#FBBF24"
            ),
            html = """<main data-slate-action="block-open" class="st"><div style="display:flex;flex-direction:column;justify-content:space-between;height:100%"><small style="color:#FBBF24;font-weight:700">ALARM</small><b style="font-size:clamp(18px,18cqmin,32px);font-family:monospace">{{next-alarm}}</b><span style="font-size:10px;color:#A4A1B5">{{date}}</span></div></main>""",
            css = """main.st { container-type: size; width: 100%; height: 100%; min-height: 100%; box-sizing: border-box; padding: 12px 14px; border-radius: 18px; background: #17140D; border: 1px solid rgba(255,255,255,0.08); color: #F5F4F8; font-family: -apple-system, Roboto, sans-serif; }""",
            js = "",
            inputsSchema = SlateInputsSchema()
        )
        ,
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "w-night-stand",
                name = "Nightstand",
                author = "Built-in",
                authorHandle = "",
                defaultSize = "4x2",
                supportedSizes = listOf("1x1", "2x2", "4x2", "4x4"),
                permissions = listOf("time", "battery", "weather", "steps", "media", "calendar", "device", "local-state"),
                category = "Time",
                description = "Nightstand — OLED Slate widget ready to customize.",
                widgetInfo = "Nightstand uses live Slate tokens and adapts automatically across sizes.",
                isMotion = false,
                badges = listOf("OLED"),
                accentHex = "#F87171"
            ),
            html = """<main data-slate-action="block-open" class="st"><div style="display:flex;align-items:center;justify-content:space-between;height:100%"><b style="font-size:clamp(28px,28cqmin,52px);color:#F87171;font-family:monospace">{{time}}</b><div style="text-align:right;font-size:11px;color:#8E8AA3"><div>{{battery-pct}}</div><div>{{date}}</div></div></div></main>""",
            css = """main.st { container-type: size; width: 100%; height: 100%; min-height: 100%; box-sizing: border-box; padding: 12px 14px; border-radius: 18px; background: #09070A; border: 1px solid rgba(255,255,255,0.08); color: #F5F4F8; font-family: -apple-system, Roboto, sans-serif; }""",
            js = "",
            inputsSchema = SlateInputsSchema()
        )
        ,
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "w-dot-matrix-clock",
                name = "Dot Matrix Clock",
                author = "Built-in",
                authorHandle = "",
                defaultSize = "4x2",
                supportedSizes = listOf("1x1", "2x2", "4x2", "4x4"),
                permissions = listOf("time", "battery", "weather", "steps", "media", "calendar", "device", "local-state"),
                category = "Time",
                description = "Dot Matrix Clock — Retro Slate widget ready to customize.",
                widgetInfo = "Dot Matrix Clock uses live Slate tokens and adapts automatically across sizes.",
                isMotion = false,
                badges = listOf("Retro"),
                accentHex = "#F5F4F8"
            ),
            html = """<main data-slate-action="block-open" class="st"><div style="display:flex;flex-direction:column;justify-content:center;gap:6px;height:100%"><div style="font-size:9px;letter-spacing:.2em;color:#6F6C80">CHRONO · {{date}}</div><div style="font-size:clamp(28px,26cqmin,48px);font-weight:800;font-family:monospace;letter-spacing:.08em">{{time}}</div></div></main>""",
            css = """main.st { container-type: size; width: 100%; height: 100%; min-height: 100%; box-sizing: border-box; padding: 12px 14px; border-radius: 18px; background: #0A0A0D; border: 1px solid rgba(255,255,255,0.08); color: #F5F4F8; font-family: -apple-system, Roboto, sans-serif; }""",
            js = "",
            inputsSchema = SlateInputsSchema()
        )
        ,
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "w-glass-date",
                name = "Calendar Tile",
                author = "Built-in",
                authorHandle = "",
                defaultSize = "2x2",
                supportedSizes = listOf("1x1", "2x2", "4x2", "4x4"),
                permissions = listOf("time", "battery", "weather", "steps", "media", "calendar", "device", "local-state"),
                category = "Calendar",
                description = "Calendar Tile — Minimal Slate widget ready to customize.",
                widgetInfo = "Calendar Tile uses live Slate tokens and adapts automatically across sizes.",
                isMotion = false,
                badges = listOf("Minimal"),
                accentHex = "#A78BFA"
            ),
            html = """<main data-slate-action="block-open" class="st"><div style="display:flex;flex-direction:column;justify-content:space-between;height:100%"><span style="font-size:10px;color:#A78BFA;font-weight:700;letter-spacing:.12em">TODAY</span><b style="font-size:clamp(14px,13cqmin,22px)">{{date}}</b><span style="font-size:10px;color:#8E8AA3">{{time}}</span></div></main>""",
            css = """main.st { container-type: size; width: 100%; height: 100%; min-height: 100%; box-sizing: border-box; padding: 12px 14px; border-radius: 18px; background: #181524; border: 1px solid rgba(255,255,255,0.08); color: #F5F4F8; font-family: -apple-system, Roboto, sans-serif; }""",
            js = "",
            inputsSchema = SlateInputsSchema()
        )
        ,
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "w-next-event",
                name = "Up Next",
                author = "Built-in",
                authorHandle = "",
                defaultSize = "4x2",
                supportedSizes = listOf("1x1", "2x2", "4x2", "4x4"),
                permissions = listOf("time", "battery", "weather", "steps", "media", "calendar", "device", "local-state"),
                category = "Calendar",
                description = "Up Next — Live Slate widget ready to customize.",
                widgetInfo = "Up Next uses live Slate tokens and adapts automatically across sizes.",
                isMotion = false,
                badges = listOf("Live"),
                accentHex = "#60A5FA"
            ),
            html = """<main data-slate-action="block-open" class="st"><div style="display:flex;flex-direction:column;justify-content:space-between;height:100%"><span style="font-size:10px;color:#60A5FA;font-weight:700;letter-spacing:.1em">NEXT EVENT</span><b style="font-size:clamp(14px,12cqmin,20px)">{{next-event}}</b><span style="font-size:11px;color:#A4A1B5">{{next-event-time}}</span></div></main>""",
            css = """main.st { container-type: size; width: 100%; height: 100%; min-height: 100%; box-sizing: border-box; padding: 12px 14px; border-radius: 18px; background: #131722; border: 1px solid rgba(255,255,255,0.08); color: #F5F4F8; font-family: -apple-system, Roboto, sans-serif; }""",
            js = "",
            inputsSchema = SlateInputsSchema()
        )
        ,
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "w-agenda-mini",
                name = "Agenda Card",
                author = "Built-in",
                authorHandle = "",
                defaultSize = "4x2",
                supportedSizes = listOf("1x1", "2x2", "4x2", "4x4"),
                permissions = listOf("time", "battery", "weather", "steps", "media", "calendar", "device", "local-state"),
                category = "Calendar",
                description = "Agenda Card — Schedule Slate widget ready to customize.",
                widgetInfo = "Agenda Card uses live Slate tokens and adapts automatically across sizes.",
                isMotion = false,
                badges = listOf("Schedule"),
                accentHex = "#CCFF3F"
            ),
            html = """<main data-slate-action="block-open" class="st"><div style="display:flex;justify-content:space-between;align-items:center;height:100%"><div><small style="color:#CCFF3F;font-weight:700">AGENDA</small><div style="font-size:15px;font-weight:700;margin-top:4px">{{next-event}}</div></div><b style="font-family:monospace;font-size:13px">{{next-event-time}}</b></div></main>""",
            css = """main.st { container-type: size; width: 100%; height: 100%; min-height: 100%; box-sizing: border-box; padding: 12px 14px; border-radius: 18px; background: #121512; border: 1px solid rgba(255,255,255,0.08); color: #F5F4F8; font-family: -apple-system, Roboto, sans-serif; }""",
            js = "",
            inputsSchema = SlateInputsSchema()
        )
        ,
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "w-week-strip",
                name = "Week Pulse",
                author = "Built-in",
                authorHandle = "",
                defaultSize = "4x1",
                supportedSizes = listOf("1x1", "2x2", "4x2", "4x4"),
                permissions = listOf("time", "battery", "weather", "steps", "media", "calendar", "device", "local-state"),
                category = "Calendar",
                description = "Week Pulse — Compact Slate widget ready to customize.",
                widgetInfo = "Week Pulse uses live Slate tokens and adapts automatically across sizes.",
                isMotion = false,
                badges = listOf("Compact"),
                accentHex = "#A78BFA"
            ),
            html = """<main data-slate-action="block-open" class="st"><div style="display:flex;justify-content:space-between;align-items:center;height:100%;font-family:monospace;font-size:11px;color:#8E8AA3"><span data-d="1">M</span><span data-d="2">T</span><span data-d="3">W</span><span data-d="4">T</span><span data-d="5">F</span><span data-d="6">S</span><span data-d="0">S</span></div></main>""",
            css = """main.st { container-type: size; width: 100%; height: 100%; min-height: 100%; box-sizing: border-box; padding: 12px 14px; border-radius: 18px; background: #14131D; border: 1px solid rgba(255,255,255,0.08); color: #F5F4F8; font-family: -apple-system, Roboto, sans-serif; }""",
            js = """(function(){var d=String(new Date().getDay());document.querySelectorAll("[data-d]").forEach(function(el){if(el.getAttribute("data-d")===d){el.style.cssText="color:#0B0A10;background:#A78BFA;padding:4px 8px;border-radius:99px;font-weight:800;";}});})();""",
            inputsSchema = SlateInputsSchema()
        )
        ,
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "w-temp-pill",
                name = "Sky Temp",
                author = "Built-in",
                authorHandle = "",
                defaultSize = "2x2",
                supportedSizes = listOf("1x1", "2x2", "4x2", "4x4"),
                permissions = listOf("time", "battery", "weather", "steps", "media", "calendar", "device", "local-state"),
                category = "Weather",
                description = "Sky Temp — Live Slate widget ready to customize.",
                widgetInfo = "Sky Temp uses live Slate tokens and adapts automatically across sizes.",
                isMotion = false,
                badges = listOf("Live"),
                accentHex = "#60A5FA"
            ),
            html = """<main data-slate-action="block-open" class="st"><div style="display:flex;flex-direction:column;justify-content:space-between;height:100%"><span style="font-size:10px;color:#60A5FA;font-weight:700">{{city}}</span><b style="font-size:clamp(22px,24cqmin,40px)">{{temp}}</b><span style="font-size:10px;color:#A4A1B5">{{weather-condition}}</span></div></main>""",
            css = """main.st { container-type: size; width: 100%; height: 100%; min-height: 100%; box-sizing: border-box; padding: 12px 14px; border-radius: 18px; background: #141B29; border: 1px solid rgba(255,255,255,0.08); color: #F5F4F8; font-family: -apple-system, Roboto, sans-serif; }""",
            js = "",
            inputsSchema = SlateInputsSchema()
        )
        ,
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "w-aqi-badge",
                name = "Air Quality",
                author = "Built-in",
                authorHandle = "",
                defaultSize = "2x2",
                supportedSizes = listOf("1x1", "2x2", "4x2", "4x4"),
                permissions = listOf("time", "battery", "weather", "steps", "media", "calendar", "device", "local-state"),
                category = "Weather",
                description = "Air Quality — Health Slate widget ready to customize.",
                widgetInfo = "Air Quality uses live Slate tokens and adapts automatically across sizes.",
                isMotion = false,
                badges = listOf("Health"),
                accentHex = "#4ADE80"
            ),
            html = """<main data-slate-action="block-open" class="st"><div style="display:flex;flex-direction:column;justify-content:space-between;height:100%"><small style="color:#4ADE80;font-weight:700;letter-spacing:.1em">AQI</small><b style="font-size:clamp(22px,24cqmin,40px);font-family:monospace">{{aqi}}</b><span style="font-size:10px;color:#8E8AA3">{{city}}</span></div></main>""",
            css = """main.st { container-type: size; width: 100%; height: 100%; min-height: 100%; box-sizing: border-box; padding: 12px 14px; border-radius: 18px; background: #0E1C16; border: 1px solid rgba(255,255,255,0.08); color: #F5F4F8; font-family: -apple-system, Roboto, sans-serif; }""",
            js = "",
            inputsSchema = SlateInputsSchema()
        )
        ,
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "w-humidity-card",
                name = "Humidity Dial",
                author = "Built-in",
                authorHandle = "",
                defaultSize = "2x2",
                supportedSizes = listOf("1x1", "2x2", "4x2", "4x4"),
                permissions = listOf("time", "battery", "weather", "steps", "media", "calendar", "device", "local-state"),
                category = "Weather",
                description = "Humidity Dial — Live Slate widget ready to customize.",
                widgetInfo = "Humidity Dial uses live Slate tokens and adapts automatically across sizes.",
                isMotion = false,
                badges = listOf("Live"),
                accentHex = "#38BDF8"
            ),
            html = """<main data-slate-action="block-open" class="st"><div style="display:flex;flex-direction:column;justify-content:space-between;height:100%"><small style="color:#38BDF8;font-weight:700">HUMIDITY</small><b style="font-size:clamp(20px,22cqmin,36px);font-family:monospace">{{humidity}}</b><span style="font-size:10px;color:#8E8AA3">{{weather-condition}}</span></div></main>""",
            css = """main.st { container-type: size; width: 100%; height: 100%; min-height: 100%; box-sizing: border-box; padding: 12px 14px; border-radius: 18px; background: #0E1924; border: 1px solid rgba(255,255,255,0.08); color: #F5F4F8; font-family: -apple-system, Roboto, sans-serif; }""",
            js = "",
            inputsSchema = SlateInputsSchema()
        )
        ,
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "w-wind-gauge",
                name = "Wind Speed",
                author = "Built-in",
                authorHandle = "",
                defaultSize = "2x2",
                supportedSizes = listOf("1x1", "2x2", "4x2", "4x4"),
                permissions = listOf("time", "battery", "weather", "steps", "media", "calendar", "device", "local-state"),
                category = "Weather",
                description = "Wind Speed — Live Slate widget ready to customize.",
                widgetInfo = "Wind Speed uses live Slate tokens and adapts automatically across sizes.",
                isMotion = false,
                badges = listOf("Live"),
                accentHex = "#A78BFA"
            ),
            html = """<main data-slate-action="block-open" class="st"><div style="display:flex;flex-direction:column;justify-content:space-between;height:100%"><small style="color:#A78BFA;font-weight:700">WIND</small><b style="font-size:clamp(16px,16cqmin,28px);font-family:monospace">{{wind}}</b><span style="font-size:10px;color:#8E8AA3">{{city}}</span></div></main>""",
            css = """main.st { container-type: size; width: 100%; height: 100%; min-height: 100%; box-sizing: border-box; padding: 12px 14px; border-radius: 18px; background: #151322; border: 1px solid rgba(255,255,255,0.08); color: #F5F4F8; font-family: -apple-system, Roboto, sans-serif; }""",
            js = "",
            inputsSchema = SlateInputsSchema()
        )
        ,
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "w-sunset-bar",
                name = "Golden Hour",
                author = "Built-in",
                authorHandle = "",
                defaultSize = "4x2",
                supportedSizes = listOf("1x1", "2x2", "4x2", "4x4"),
                permissions = listOf("time", "battery", "weather", "steps", "media", "calendar", "device", "local-state"),
                category = "Weather",
                description = "Golden Hour — Glass Slate widget ready to customize.",
                widgetInfo = "Golden Hour uses live Slate tokens and adapts automatically across sizes.",
                isMotion = false,
                badges = listOf("Glass"),
                accentHex = "#FB923C"
            ),
            html = """<main data-slate-action="block-open" class="st"><div style="display:flex;flex-direction:column;justify-content:space-between;height:100%"><div style="display:flex;justify-content:space-between;font-size:10px;color:#FB923C;font-weight:700"><span>{{city}}</span><span>{{weather-condition}}</span></div><b style="font-size:clamp(24px,22cqmin,40px)">{{temp}}</b><div style="height:5px;border-radius:99px;background:#332018;overflow:hidden"><div style="height:100%;width:calc(clamp(0,var(--day-progress,.5),1)*100%);background:#FB923C"></div></div></div></main>""",
            css = """main.st { container-type: size; width: 100%; height: 100%; min-height: 100%; box-sizing: border-box; padding: 12px 14px; border-radius: 18px; background: #1E130D; border: 1px solid rgba(255,255,255,0.08); color: #F5F4F8; font-family: -apple-system, Roboto, sans-serif; }""",
            js = "",
            inputsSchema = SlateInputsSchema()
        )
        ,
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "w-weather-compact",
                name = "Pocket Weather",
                author = "Built-in",
                authorHandle = "",
                defaultSize = "4x1",
                supportedSizes = listOf("1x1", "2x2", "4x2", "4x4"),
                permissions = listOf("time", "battery", "weather", "steps", "media", "calendar", "device", "local-state"),
                category = "Weather",
                description = "Pocket Weather — Compact Slate widget ready to customize.",
                widgetInfo = "Pocket Weather uses live Slate tokens and adapts automatically across sizes.",
                isMotion = false,
                badges = listOf("Compact"),
                accentHex = "#60A5FA"
            ),
            html = """<main data-slate-action="block-open" class="st"><div style="display:flex;justify-content:space-between;align-items:center;height:100%"><b style="font-size:20px">{{temp}}</b><span style="font-size:12px;color:#A4A1B5">{{weather-condition}} · {{city}}</span></div></main>""",
            css = """main.st { container-type: size; width: 100%; height: 100%; min-height: 100%; box-sizing: border-box; padding: 12px 14px; border-radius: 18px; background: #131926; border: 1px solid rgba(255,255,255,0.08); color: #F5F4F8; font-family: -apple-system, Roboto, sans-serif; }""",
            js = "",
            inputsSchema = SlateInputsSchema()
        )
        ,
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "w-batt-pill",
                name = "Power Pill",
                author = "Built-in",
                authorHandle = "",
                defaultSize = "2x1",
                supportedSizes = listOf("1x1", "2x2", "4x2", "4x4"),
                permissions = listOf("time", "battery", "weather", "steps", "media", "calendar", "device", "local-state"),
                category = "Battery",
                description = "Power Pill — Compact Slate widget ready to customize.",
                widgetInfo = "Power Pill uses live Slate tokens and adapts automatically across sizes.",
                isMotion = false,
                badges = listOf("Compact"),
                accentHex = "#CCFF3F"
            ),
            html = """<main data-slate-action="block-open" class="st"><div style="display:flex;align-items:center;justify-content:space-between;height:100%"><b style="font-family:monospace;font-size:18px;color:#CCFF3F">{{battery-pct}}</b><span style="font-size:10px;color:#A4A1B5">{{battery-state}}</span></div></main>""",
            css = """main.st { container-type: size; width: 100%; height: 100%; min-height: 100%; box-sizing: border-box; padding: 12px 14px; border-radius: 18px; background: #11140B; border: 1px solid rgba(255,255,255,0.08); color: #F5F4F8; font-family: -apple-system, Roboto, sans-serif; }""",
            js = "",
            inputsSchema = SlateInputsSchema()
        )
        ,
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "w-batt-bar",
                name = "Charge Bar",
                author = "Built-in",
                authorHandle = "",
                defaultSize = "4x2",
                supportedSizes = listOf("1x1", "2x2", "4x2", "4x4"),
                permissions = listOf("time", "battery", "weather", "steps", "media", "calendar", "device", "local-state"),
                category = "Battery",
                description = "Charge Bar — Live Slate widget ready to customize.",
                widgetInfo = "Charge Bar uses live Slate tokens and adapts automatically across sizes.",
                isMotion = false,
                badges = listOf("Live"),
                accentHex = "#4ADE80"
            ),
            html = """<main data-slate-action="block-open" class="st"><div style="display:flex;flex-direction:column;justify-content:space-between;height:100%"><div style="display:flex;justify-content:space-between"><b style="font-family:monospace;font-size:26px">{{battery-pct}}</b><span style="color:#4ADE80;font-size:11px;font-weight:700">{{battery-state}}</span></div><div style="height:10px;border-radius:99px;background:#1B2B22;overflow:hidden"><div style="height:100%;width:calc(clamp(0,var(--battery,.8),1)*100%);background:#4ADE80"></div></div></div></main>""",
            css = """main.st { container-type: size; width: 100%; height: 100%; min-height: 100%; box-sizing: border-box; padding: 12px 14px; border-radius: 18px; background: #0E1712; border: 1px solid rgba(255,255,255,0.08); color: #F5F4F8; font-family: -apple-system, Roboto, sans-serif; }""",
            js = "",
            inputsSchema = SlateInputsSchema()
        )
        ,
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "w-batt-mono",
                name = "Mono Cell",
                author = "Built-in",
                authorHandle = "",
                defaultSize = "2x2",
                supportedSizes = listOf("1x1", "2x2", "4x2", "4x4"),
                permissions = listOf("time", "battery", "weather", "steps", "media", "calendar", "device", "local-state"),
                category = "Battery",
                description = "Mono Cell — OLED Slate widget ready to customize.",
                widgetInfo = "Mono Cell uses live Slate tokens and adapts automatically across sizes.",
                isMotion = false,
                badges = listOf("OLED"),
                accentHex = "#F5F4F8"
            ),
            html = """<main data-slate-action="block-open" class="st"><div style="display:flex;flex-direction:column;justify-content:space-between;height:100%"><small style="color:#6F6C80;letter-spacing:.14em">CELL</small><b style="font-family:monospace;font-size:clamp(22px,24cqmin,40px)">{{battery-pct}}</b><span style="font-size:10px;color:#A4A1B5">{{battery-state}}</span></div></main>""",
            css = """main.st { container-type: size; width: 100%; height: 100%; min-height: 100%; box-sizing: border-box; padding: 12px 14px; border-radius: 18px; background: #0A0A0D; border: 1px solid rgba(255,255,255,0.08); color: #F5F4F8; font-family: -apple-system, Roboto, sans-serif; }""",
            js = "",
            inputsSchema = SlateInputsSchema()
        )
        ,
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "w-bt-buds",
                name = "Bluetooth Buds",
                author = "Built-in",
                authorHandle = "",
                defaultSize = "4x2",
                supportedSizes = listOf("1x1", "2x2", "4x2", "4x4"),
                permissions = listOf("time", "battery", "weather", "steps", "media", "calendar", "device", "local-state"),
                category = "Battery",
                description = "Bluetooth Buds — Device Slate widget ready to customize.",
                widgetInfo = "Bluetooth Buds uses live Slate tokens and adapts automatically across sizes.",
                isMotion = false,
                badges = listOf("Device"),
                accentHex = "#A78BFA"
            ),
            html = """<main data-slate-action="block-open" class="st"><div style="display:flex;justify-content:space-between;align-items:center;height:100%"><div><small style="color:#A78BFA;font-weight:700">AUDIO</small><div style="font-size:15px;font-weight:700;margin-top:4px">{{bt-device}}</div></div><b style="font-family:monospace;font-size:22px;color:#CCFF3F">{{bt-battery}}</b></div></main>""",
            css = """main.st { container-type: size; width: 100%; height: 100%; min-height: 100%; box-sizing: border-box; padding: 12px 14px; border-radius: 18px; background: #161422; border: 1px solid rgba(255,255,255,0.08); color: #F5F4F8; font-family: -apple-system, Roboto, sans-serif; }""",
            js = "",
            inputsSchema = SlateInputsSchema()
        )
        ,
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "w-storage-meter",
                name = "Storage Vault",
                author = "Built-in",
                authorHandle = "",
                defaultSize = "2x2",
                supportedSizes = listOf("1x1", "2x2", "4x2", "4x4"),
                permissions = listOf("time", "battery", "weather", "steps", "media", "calendar", "device", "local-state"),
                category = "Utilities",
                description = "Storage Vault — Telemetry Slate widget ready to customize.",
                widgetInfo = "Storage Vault uses live Slate tokens and adapts automatically across sizes.",
                isMotion = false,
                badges = listOf("Telemetry"),
                accentHex = "#60A5FA"
            ),
            html = """<main data-slate-action="block-open" class="st"><div style="display:flex;flex-direction:column;justify-content:space-between;height:100%"><small style="color:#60A5FA;font-weight:700">STORAGE</small><b style="font-family:monospace;font-size:18px">{{storage-free}}</b><div style="height:6px;border-radius:99px;background:#1E293B;overflow:hidden"><div style="height:100%;width:calc(clamp(0,var(--storage,.6),1)*100%);background:#60A5FA"></div></div></div></main>""",
            css = """main.st { container-type: size; width: 100%; height: 100%; min-height: 100%; box-sizing: border-box; padding: 12px 14px; border-radius: 18px; background: #101622; border: 1px solid rgba(255,255,255,0.08); color: #F5F4F8; font-family: -apple-system, Roboto, sans-serif; }""",
            js = "",
            inputsSchema = SlateInputsSchema()
        )
        ,
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "w-ram-gauge",
                name = "Memory Gauge",
                author = "Built-in",
                authorHandle = "",
                defaultSize = "2x2",
                supportedSizes = listOf("1x1", "2x2", "4x2", "4x4"),
                permissions = listOf("time", "battery", "weather", "steps", "media", "calendar", "device", "local-state"),
                category = "Utilities",
                description = "Memory Gauge — Telemetry Slate widget ready to customize.",
                widgetInfo = "Memory Gauge uses live Slate tokens and adapts automatically across sizes.",
                isMotion = false,
                badges = listOf("Telemetry"),
                accentHex = "#F472B6"
            ),
            html = """<main data-slate-action="block-open" class="st"><div style="display:flex;flex-direction:column;justify-content:space-between;height:100%"><small style="color:#F472B6;font-weight:700">MEMORY</small><b style="font-family:monospace;font-size:18px">{{ram-pct}}</b><div style="height:6px;border-radius:99px;background:#341E2E;overflow:hidden"><div style="height:100%;width:calc(clamp(0,var(--ram,.5),1)*100%);background:#F472B6"></div></div></div></main>""",
            css = """main.st { container-type: size; width: 100%; height: 100%; min-height: 100%; box-sizing: border-box; padding: 12px 14px; border-radius: 18px; background: #1D111A; border: 1px solid rgba(255,255,255,0.08); color: #F5F4F8; font-family: -apple-system, Roboto, sans-serif; }""",
            js = "",
            inputsSchema = SlateInputsSchema()
        )
        ,
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "w-torch-tile",
                name = "Flashlight",
                author = "Built-in",
                authorHandle = "",
                defaultSize = "1x1",
                supportedSizes = listOf("1x1", "2x2", "4x2", "4x4"),
                permissions = listOf("time", "battery", "weather", "steps", "media", "calendar", "device", "local-state"),
                category = "Utilities",
                description = "Flashlight — Action Slate widget ready to customize.",
                widgetInfo = "Flashlight uses live Slate tokens and adapts automatically across sizes.",
                isMotion = false,
                badges = listOf("Action"),
                accentHex = "#FBBF24"
            ),
            html = """<main data-slate-action="block-open" class="st"><button data-slate-action="torch" style="width:100%;height:100%;border:0;background:transparent;color:#FBBF24;font-weight:800;font-size:12px">TORCH</button></main>""",
            css = """main.st { container-type: size; width: 100%; height: 100%; min-height: 100%; box-sizing: border-box; padding: 12px 14px; border-radius: 18px; background: #1A160B; border: 1px solid rgba(255,255,255,0.08); color: #F5F4F8; font-family: -apple-system, Roboto, sans-serif; }""",
            js = "",
            inputsSchema = SlateInputsSchema()
        )
        ,
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "w-refresh-tile",
                name = "Quick Sync",
                author = "Built-in",
                authorHandle = "",
                defaultSize = "1x1",
                supportedSizes = listOf("1x1", "2x2", "4x2", "4x4"),
                permissions = listOf("time", "battery", "weather", "steps", "media", "calendar", "device", "local-state"),
                category = "Utilities",
                description = "Quick Sync — Action Slate widget ready to customize.",
                widgetInfo = "Quick Sync uses live Slate tokens and adapts automatically across sizes.",
                isMotion = false,
                badges = listOf("Action"),
                accentHex = "#CCFF3F"
            ),
            html = """<main data-slate-action="block-open" class="st"><button data-slate-action="refresh" style="width:100%;height:100%;border:0;background:transparent;color:#CCFF3F;font-weight:800;font-size:11px">SYNC</button></main>""",
            css = """main.st { container-type: size; width: 100%; height: 100%; min-height: 100%; box-sizing: border-box; padding: 12px 14px; border-radius: 18px; background: #12160C; border: 1px solid rgba(255,255,255,0.08); color: #F5F4F8; font-family: -apple-system, Roboto, sans-serif; }""",
            js = "",
            inputsSchema = SlateInputsSchema()
        )
        ,
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "w-quick-note",
                name = "Quick Note",
                author = "Built-in",
                authorHandle = "",
                defaultSize = "4x2",
                supportedSizes = listOf("1x1", "2x2", "4x2", "4x4"),
                permissions = listOf("time", "battery", "weather", "steps", "media", "calendar", "device", "local-state"),
                category = "Utilities",
                description = "Quick Note — Interactive Slate widget ready to customize.",
                widgetInfo = "Quick Note uses live Slate tokens and adapts automatically across sizes.",
                isMotion = false,
                badges = listOf("Interactive"),
                accentHex = "#A78BFA"
            ),
            html = """<main data-slate-action="block-open" class="st"><div style="display:flex;flex-direction:column;justify-content:space-between;height:100%"><div style="display:flex;justify-content:space-between"><small style="color:#A78BFA;font-weight:700">SCRATCHPAD</small><button data-slate-action="text-input:note" style="border:0;background:#A78BFA;color:#0B0A10;border-radius:99px;padding:2px 10px;font-weight:700;font-size:10px">Edit</button></div><div style="font-size:13px;color:#E5E4EC">Tap Edit to jot a line from your home screen.</div></div></main>""",
            css = """main.st { container-type: size; width: 100%; height: 100%; min-height: 100%; box-sizing: border-box; padding: 12px 14px; border-radius: 18px; background: #16151E; border: 1px solid rgba(255,255,255,0.08); color: #F5F4F8; font-family: -apple-system, Roboto, sans-serif; }""",
            js = "",
            inputsSchema = SlateInputsSchema()
        )
        ,
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "w-now-play-mini",
                name = "Now Playing Mini",
                author = "Built-in",
                authorHandle = "",
                defaultSize = "2x2",
                supportedSizes = listOf("1x1", "2x2", "4x2", "4x4"),
                permissions = listOf("time", "battery", "weather", "steps", "media", "calendar", "device", "local-state"),
                category = "Media",
                description = "Now Playing Mini — Media Slate widget ready to customize.",
                widgetInfo = "Now Playing Mini uses live Slate tokens and adapts automatically across sizes.",
                isMotion = false,
                badges = listOf("Media"),
                accentHex = "#A78BFA"
            ),
            html = """<main data-slate-action="block-open" class="st"><div style="display:flex;flex-direction:column;justify-content:space-between;height:100%"><small style="color:#A78BFA;font-weight:700">PLAYING</small><div><b style="font-size:13px">{{media-title}}</b><div style="font-size:10px;color:#A4A1B5">{{media-artist}}</div></div><button data-slate-action="play-pause" style="border:0;background:#A78BFA;color:#0B0A10;border-radius:99px;padding:6px;font-weight:800;font-size:10px">PLAY / PAUSE</button></div></main>""",
            css = """main.st { container-type: size; width: 100%; height: 100%; min-height: 100%; box-sizing: border-box; padding: 12px 14px; border-radius: 18px; background: #1C162B; border: 1px solid rgba(255,255,255,0.08); color: #F5F4F8; font-family: -apple-system, Roboto, sans-serif; }""",
            js = "",
            inputsSchema = SlateInputsSchema()
        )
        ,
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "w-media-bar",
                name = "Transport Bar",
                author = "Built-in",
                authorHandle = "",
                defaultSize = "4x1",
                supportedSizes = listOf("1x1", "2x2", "4x2", "4x4"),
                permissions = listOf("time", "battery", "weather", "steps", "media", "calendar", "device", "local-state"),
                category = "Media",
                description = "Transport Bar — Media Slate widget ready to customize.",
                widgetInfo = "Transport Bar uses live Slate tokens and adapts automatically across sizes.",
                isMotion = false,
                badges = listOf("Media"),
                accentHex = "#CCFF3F"
            ),
            html = """<main data-slate-action="block-open" class="st"><div style="display:flex;justify-content:space-between;align-items:center;height:100%;gap:8px"><div style="min-width:0;overflow:hidden"><b style="font-size:12px">{{media-title}}</b></div><div style="display:flex;gap:6px"><button data-slate-action="previous" style="border:0;background:#252822;color:#fff;border-radius:99px;padding:6px 9px;font-size:10px">◄</button><button data-slate-action="play-pause" style="border:0;background:#CCFF3F;color:#0B0A10;border-radius:99px;padding:6px 10px;font-size:10px;font-weight:800">⏯</button><button data-slate-action="next" style="border:0;background:#252822;color:#fff;border-radius:99px;padding:6px 9px;font-size:10px">►</button></div></div></main>""",
            css = """main.st { container-type: size; width: 100%; height: 100%; min-height: 100%; box-sizing: border-box; padding: 12px 14px; border-radius: 18px; background: #141612; border: 1px solid rgba(255,255,255,0.08); color: #F5F4F8; font-family: -apple-system, Roboto, sans-serif; }""",
            js = "",
            inputsSchema = SlateInputsSchema()
        )
        ,
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "w-vinyl-card",
                name = "Studio Deck",
                author = "Built-in",
                authorHandle = "",
                defaultSize = "4x2",
                supportedSizes = listOf("1x1", "2x2", "4x2", "4x4"),
                permissions = listOf("time", "battery", "weather", "steps", "media", "calendar", "device", "local-state"),
                category = "Media",
                description = "Studio Deck — Media Slate widget ready to customize.",
                widgetInfo = "Studio Deck uses live Slate tokens and adapts automatically across sizes.",
                isMotion = false,
                badges = listOf("Media"),
                accentHex = "#F472B6"
            ),
            html = """<main data-slate-action="block-open" class="st"><div style="display:flex;justify-content:space-between;align-items:center;height:100%"><div><small style="color:#F472B6;font-weight:700">DECK</small><div style="font-size:16px;font-weight:800;margin-top:4px">{{media-title}}</div><div style="font-size:11px;color:#A4A1B5">{{media-artist}}</div></div><button data-slate-action="play-pause" style="border:0;background:#F472B6;color:#0B0A10;border-radius:99px;width:44px;height:44px;font-weight:900">▶</button></div></main>""",
            css = """main.st { container-type: size; width: 100%; height: 100%; min-height: 100%; box-sizing: border-box; padding: 12px 14px; border-radius: 18px; background: #1C1119; border: 1px solid rgba(255,255,255,0.08); color: #F5F4F8; font-family: -apple-system, Roboto, sans-serif; }""",
            js = "",
            inputsSchema = SlateInputsSchema()
        )
        ,
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "w-steps-ring",
                name = "Steps Counter",
                author = "Built-in",
                authorHandle = "",
                defaultSize = "2x2",
                supportedSizes = listOf("1x1", "2x2", "4x2", "4x4"),
                permissions = listOf("time", "battery", "weather", "steps", "media", "calendar", "device", "local-state"),
                category = "Health",
                description = "Steps Counter — Health Slate widget ready to customize.",
                widgetInfo = "Steps Counter uses live Slate tokens and adapts automatically across sizes.",
                isMotion = false,
                badges = listOf("Health"),
                accentHex = "#4ADE80"
            ),
            html = """<main data-slate-action="block-open" class="st"><div style="display:flex;flex-direction:column;justify-content:space-between;height:100%"><small style="color:#4ADE80;font-weight:700">STEPS</small><b style="font-family:monospace;font-size:clamp(18px,20cqmin,32px)">{{steps}}</b><span style="font-size:10px;color:#8E8AA3">{{steps-pct}} of goal</span></div></main>""",
            css = """main.st { container-type: size; width: 100%; height: 100%; min-height: 100%; box-sizing: border-box; padding: 12px 14px; border-radius: 18px; background: #0E1A14; border: 1px solid rgba(255,255,255,0.08); color: #F5F4F8; font-family: -apple-system, Roboto, sans-serif; }""",
            js = "",
            inputsSchema = SlateInputsSchema()
        )
        ,
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "w-water-log",
                name = "Water Log",
                author = "Built-in",
                authorHandle = "",
                defaultSize = "2x2",
                supportedSizes = listOf("1x1", "2x2", "4x2", "4x4"),
                permissions = listOf("time", "battery", "weather", "steps", "media", "calendar", "device", "local-state"),
                category = "Health",
                description = "Water Log — Health Slate widget ready to customize.",
                widgetInfo = "Water Log uses live Slate tokens and adapts automatically across sizes.",
                isMotion = false,
                badges = listOf("Health"),
                accentHex = "#38BDF8"
            ),
            html = """<main data-slate-action="block-open" class="st"><div style="display:flex;flex-direction:column;justify-content:space-between;height:100%"><small style="color:#38BDF8;font-weight:700">WATER</small><b id="wlVal" style="font-family:monospace;font-size:24px">0 / 8</b><button id="wlBtn" style="border:0;background:#38BDF8;color:#0B0A10;border-radius:99px;padding:4px 10px;font-weight:800;font-size:10px">+1 Glass</button></div></main>""",
            css = """main.st { container-type: size; width: 100%; height: 100%; min-height: 100%; box-sizing: border-box; padding: 12px 14px; border-radius: 18px; background: #0E1924; border: 1px solid rgba(255,255,255,0.08); color: #F5F4F8; font-family: -apple-system, Roboto, sans-serif; }""",
            js = """(function(){var s=window.slate||{};var n=parseInt((s.getInput&&s.getInput("water_count","0"))||"0",10)||0;var v=document.getElementById("wlVal");var b=document.getElementById("wlBtn");if(v)v.textContent=n+" / 8";if(b)b.addEventListener("click",function(){n=n>=8?0:n+1;if(v)v.textContent=n+" / 8";if(s.setInput)s.setInput("water_count",String(n));});})();""",
            inputsSchema = SlateInputsSchema()
        )
        ,
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "w-chai-counter",
                name = "Chai Counter",
                author = "Built-in",
                authorHandle = "",
                defaultSize = "2x2",
                supportedSizes = listOf("1x1", "2x2", "4x2", "4x4"),
                permissions = listOf("time", "battery", "weather", "steps", "media", "calendar", "device", "local-state"),
                category = "Health",
                description = "Chai Counter — Fun Slate widget ready to customize.",
                widgetInfo = "Chai Counter uses live Slate tokens and adapts automatically across sizes.",
                isMotion = false,
                badges = listOf("Fun"),
                accentHex = "#FB923C"
            ),
            html = """<main data-slate-action="block-open" class="st"><div style="display:flex;flex-direction:column;justify-content:space-between;height:100%"><small style="color:#FB923C;font-weight:700">CHAI</small><b id="chVal" style="font-family:monospace;font-size:24px">0 cups</b><button id="chBtn" style="border:0;background:#FB923C;color:#0B0A10;border-radius:99px;padding:4px 10px;font-weight:800;font-size:10px">+1 Cup</button></div></main>""",
            css = """main.st { container-type: size; width: 100%; height: 100%; min-height: 100%; box-sizing: border-box; padding: 12px 14px; border-radius: 18px; background: #1E140E; border: 1px solid rgba(255,255,255,0.08); color: #F5F4F8; font-family: -apple-system, Roboto, sans-serif; }""",
            js = """(function(){var s=window.slate||{};var n=parseInt((s.getInput&&s.getInput("chai_count","0"))||"0",10)||0;var v=document.getElementById("chVal");var b=document.getElementById("chBtn");if(v)v.textContent=n+" cups";if(b)b.addEventListener("click",function(){n=n+1;if(v)v.textContent=n+" cups";if(s.setInput)s.setInput("chai_count",String(n));});})();""",
            inputsSchema = SlateInputsSchema()
        )
        ,
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "w-sleep-card",
                name = "Sleep Window",
                author = "Built-in",
                authorHandle = "",
                defaultSize = "4x2",
                supportedSizes = listOf("1x1", "2x2", "4x2", "4x4"),
                permissions = listOf("time", "battery", "weather", "steps", "media", "calendar", "device", "local-state"),
                category = "Health",
                description = "Sleep Window — Health Slate widget ready to customize.",
                widgetInfo = "Sleep Window uses live Slate tokens and adapts automatically across sizes.",
                isMotion = false,
                badges = listOf("Health"),
                accentHex = "#A78BFA"
            ),
            html = """<main data-slate-action="block-open" class="st"><div style="display:flex;justify-content:space-between;align-items:center;height:100%"><div><small style="color:#A78BFA;font-weight:700">SLEEP</small><b style="display:block;font-size:24px;margin-top:4px">7h 30m</b></div><span style="font-size:11px;color:#A4A1B5">23:15 → 06:45</span></div></main>""",
            css = """main.st { container-type: size; width: 100%; height: 100%; min-height: 100%; box-sizing: border-box; padding: 12px 14px; border-radius: 18px; background: #161326; border: 1px solid rgba(255,255,255,0.08); color: #F5F4F8; font-family: -apple-system, Roboto, sans-serif; }""",
            js = "",
            inputsSchema = SlateInputsSchema()
        )
        ,
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "w-mood-check",
                name = "Mood Check-In",
                author = "Built-in",
                authorHandle = "",
                defaultSize = "4x2",
                supportedSizes = listOf("1x1", "2x2", "4x2", "4x4"),
                permissions = listOf("time", "battery", "weather", "steps", "media", "calendar", "device", "local-state"),
                category = "Health",
                description = "Mood Check-In — Interactive Slate widget ready to customize.",
                widgetInfo = "Mood Check-In uses live Slate tokens and adapts automatically across sizes.",
                isMotion = false,
                badges = listOf("Interactive"),
                accentHex = "#F472B6"
            ),
            html = """<main data-slate-action="block-open" class="st"><div style="display:flex;flex-direction:column;justify-content:space-between;height:100%"><small style="color:#F472B6;font-weight:700">CHECK-IN</small><div style="display:grid;grid-template-columns:repeat(4,1fr);gap:6px;text-align:center;font-size:11px"><span style="background:#262030;padding:8px 0;border-radius:10px">Great</span><span style="background:#262030;padding:8px 0;border-radius:10px">Calm</span><span style="background:#262030;padding:8px 0;border-radius:10px">Tired</span><span style="background:#262030;padding:8px 0;border-radius:10px">Low</span></div></div></main>""",
            css = """main.st { container-type: size; width: 100%; height: 100%; min-height: 100%; box-sizing: border-box; padding: 12px 14px; border-radius: 18px; background: #1A141E; border: 1px solid rgba(255,255,255,0.08); color: #F5F4F8; font-family: -apple-system, Roboto, sans-serif; }""",
            js = "",
            inputsSchema = SlateInputsSchema()
        )
        ,
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "w-breathe-478",
                name = "Breathe 4-7-8",
                author = "Built-in",
                authorHandle = "",
                defaultSize = "2x2",
                supportedSizes = listOf("1x1", "2x2", "4x2", "4x4"),
                permissions = listOf("time", "battery", "weather", "steps", "media", "calendar", "device", "local-state"),
                category = "Focus",
                description = "Breathe 4-7-8 — Calm Slate widget ready to customize.",
                widgetInfo = "Breathe 4-7-8 uses live Slate tokens and adapts automatically across sizes.",
                isMotion = false,
                badges = listOf("Calm"),
                accentHex = "#4ADE80"
            ),
            html = """<main data-slate-action="block-open" class="st"><div style="display:grid;place-items:center;height:100%;text-align:center"><div><div style="font-size:10px;color:#4ADE80;letter-spacing:.16em;font-weight:700">INHALE</div><b style="font-size:28px;font-family:monospace">4·7·8</b></div></div></main>""",
            css = """main.st { container-type: size; width: 100%; height: 100%; min-height: 100%; box-sizing: border-box; padding: 12px 14px; border-radius: 18px; background: #0C1814; border: 1px solid rgba(255,255,255,0.08); color: #F5F4F8; font-family: -apple-system, Roboto, sans-serif; }""",
            js = "",
            inputsSchema = SlateInputsSchema()
        )
        ,
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "w-focus-pill",
                name = "Deep Work",
                author = "Built-in",
                authorHandle = "",
                defaultSize = "4x1",
                supportedSizes = listOf("1x1", "2x2", "4x2", "4x4"),
                permissions = listOf("time", "battery", "weather", "steps", "media", "calendar", "device", "local-state"),
                category = "Focus",
                description = "Deep Work — Focus Slate widget ready to customize.",
                widgetInfo = "Deep Work uses live Slate tokens and adapts automatically across sizes.",
                isMotion = false,
                badges = listOf("Focus"),
                accentHex = "#CCFF3F"
            ),
            html = """<main data-slate-action="block-open" class="st"><div style="display:flex;justify-content:space-between;align-items:center;height:100%"><span style="font-size:11px;color:#CCFF3F;font-weight:700">● FOCUS</span><b style="font-family:monospace;font-size:16px">25:00</b><button data-slate-action="timer-toggle" style="border:0;background:#CCFF3F;color:#0B0A10;border-radius:99px;padding:4px 12px;font-weight:800;font-size:10px">START</button></div></main>""",
            css = """main.st { container-type: size; width: 100%; height: 100%; min-height: 100%; box-sizing: border-box; padding: 12px 14px; border-radius: 18px; background: #12150D; border: 1px solid rgba(255,255,255,0.08); color: #F5F4F8; font-family: -apple-system, Roboto, sans-serif; }""",
            js = "",
            inputsSchema = SlateInputsSchema()
        )
        ,
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "w-affirmation",
                name = "Daily Focus",
                author = "Built-in",
                authorHandle = "",
                defaultSize = "4x2",
                supportedSizes = listOf("1x1", "2x2", "4x2", "4x4"),
                permissions = listOf("time", "battery", "weather", "steps", "media", "calendar", "device", "local-state"),
                category = "Focus",
                description = "Daily Focus — Quote Slate widget ready to customize.",
                widgetInfo = "Daily Focus uses live Slate tokens and adapts automatically across sizes.",
                isMotion = false,
                badges = listOf("Quote"),
                accentHex = "#A78BFA"
            ),
            html = """<main data-slate-action="block-open" class="st"><div style="display:flex;flex-direction:column;justify-content:center;gap:6px;height:100%"><small style="color:#A78BFA;letter-spacing:.12em;font-weight:700">MANTRA</small><div style="font-size:clamp(14px,12cqmin,20px);font-weight:700;line-height:1.25">Ship small, polish deep, stay consistent.</div></div></main>""",
            css = """main.st { container-type: size; width: 100%; height: 100%; min-height: 100%; box-sizing: border-box; padding: 12px 14px; border-radius: 18px; background: #151320; border: 1px solid rgba(255,255,255,0.08); color: #F5F4F8; font-family: -apple-system, Roboto, sans-serif; }""",
            js = "",
            inputsSchema = SlateInputsSchema()
        )
        ,
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "w-study-block",
                name = "Exam Countdown",
                author = "Built-in",
                authorHandle = "",
                defaultSize = "4x2",
                supportedSizes = listOf("1x1", "2x2", "4x2", "4x4"),
                permissions = listOf("time", "battery", "weather", "steps", "media", "calendar", "device", "local-state"),
                category = "Focus",
                description = "Exam Countdown — Focus Slate widget ready to customize.",
                widgetInfo = "Exam Countdown uses live Slate tokens and adapts automatically across sizes.",
                isMotion = false,
                badges = listOf("Focus"),
                accentHex = "#60A5FA"
            ),
            html = """<main data-slate-action="block-open" class="st"><div style="display:flex;justify-content:space-between;align-items:center;height:100%"><div><small style="color:#60A5FA;font-weight:700">STUDY GOAL</small><div style="font-size:15px;font-weight:700;margin-top:4px">Today · 3 blocks</div></div><b style="font-family:monospace;font-size:24px;color:#CCFF3F">03</b></div></main>""",
            css = """main.st { container-type: size; width: 100%; height: 100%; min-height: 100%; box-sizing: border-box; padding: 12px 14px; border-radius: 18px; background: #111623; border: 1px solid rgba(255,255,255,0.08); color: #F5F4F8; font-family: -apple-system, Roboto, sans-serif; }""",
            js = "",
            inputsSchema = SlateInputsSchema()
        )
        ,
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "w-stopwatch",
                name = "Stopwatch Tile",
                author = "Built-in",
                authorHandle = "",
                defaultSize = "2x2",
                supportedSizes = listOf("1x1", "2x2", "4x2", "4x4"),
                permissions = listOf("time", "battery", "weather", "steps", "media", "calendar", "device", "local-state"),
                category = "Focus",
                description = "Stopwatch Tile — Interactive Slate widget ready to customize.",
                widgetInfo = "Stopwatch Tile uses live Slate tokens and adapts automatically across sizes.",
                isMotion = false,
                badges = listOf("Interactive"),
                accentHex = "#FBBF24"
            ),
            html = """<main data-slate-action="block-open" class="st"><div style="display:flex;flex-direction:column;justify-content:space-between;height:100%"><small style="color:#FBBF24;font-weight:700">TIMER</small><b style="font-family:monospace;font-size:22px">00:00</b><button data-slate-action="timer-toggle" style="border:0;background:#FBBF24;color:#0B0A10;border-radius:99px;padding:5px;font-weight:800;font-size:10px">TOGGLE</button></div></main>""",
            css = """main.st { container-type: size; width: 100%; height: 100%; min-height: 100%; box-sizing: border-box; padding: 12px 14px; border-radius: 18px; background: #18150E; border: 1px solid rgba(255,255,255,0.08); color: #F5F4F8; font-family: -apple-system, Roboto, sans-serif; }""",
            js = "",
            inputsSchema = SlateInputsSchema()
        )
        ,
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "w-habit-streak",
                name = "Streak Flame",
                author = "Built-in",
                authorHandle = "",
                defaultSize = "2x2",
                supportedSizes = listOf("1x1", "2x2", "4x2", "4x4"),
                permissions = listOf("time", "battery", "weather", "steps", "media", "calendar", "device", "local-state"),
                category = "Focus",
                description = "Streak Flame — Habit Slate widget ready to customize.",
                widgetInfo = "Streak Flame uses live Slate tokens and adapts automatically across sizes.",
                isMotion = false,
                badges = listOf("Habit"),
                accentHex = "#FB923C"
            ),
            html = """<main data-slate-action="block-open" class="st"><div style="display:flex;flex-direction:column;justify-content:space-between;height:100%"><small style="color:#FB923C;font-weight:700">STREAK</small><b style="font-family:monospace;font-size:24px">{{steps}}</b><span style="font-size:10px;color:#A4A1B5">{{steps-pct}} today</span></div></main>""",
            css = """main.st { container-type: size; width: 100%; height: 100%; min-height: 100%; box-sizing: border-box; padding: 12px 14px; border-radius: 18px; background: #1F140E; border: 1px solid rgba(255,255,255,0.08); color: #F5F4F8; font-family: -apple-system, Roboto, sans-serif; }""",
            js = "",
            inputsSchema = SlateInputsSchema()
        )
        ,
        SlateWidgetPackage(
            manifest = SlateManifest(
                id = "w-glance-classic",
                name = "At a Glance",
                author = "Built-in",
                authorHandle = "",
                defaultSize = "4x1",
                supportedSizes = listOf("1x1", "2x2", "4x2", "4x4"),
                permissions = listOf("time", "battery", "weather", "steps", "media", "calendar", "device", "local-state"),
                category = "Utilities",
                description = "At a Glance — Minimal Slate widget ready to customize.",
                widgetInfo = "At a Glance uses live Slate tokens and adapts automatically across sizes.",
                isMotion = false,
                badges = listOf("Minimal"),
                accentHex = "#F5F4F8"
            ),
            html = """<main data-slate-action="block-open" class="st"><div style="display:flex;justify-content:space-between;align-items:center;height:100%"><b style="font-size:13px">{{date}}</b><span style="font-size:12px;color:#A4A1B5">{{temp}} · {{battery-pct}}</span></div></main>""",
            css = """main.st { container-type: size; width: 100%; height: 100%; min-height: 100%; box-sizing: border-box; padding: 12px 14px; border-radius: 18px; background: #121118; border: 1px solid rgba(255,255,255,0.08); color: #F5F4F8; font-family: -apple-system, Roboto, sans-serif; }""",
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
            featuredHeroIds = listOf("starter-finance-tracker", "starter-habit-counter", "starter-daily-checklist"),
            widgetIds = listOf("starter-finance-tracker", "starter-now-playing", "starter-daily-checklist", "starter-habit-counter", "starter-quick-note")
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
            featuredHeroIds = listOf("starter-material-vitals", "starter-habit-counter", "starter-weather-aqi"),
            widgetIds = listOf("starter-material-vitals", "starter-habit-counter", "starter-weather-aqi", "starter-daily-checklist")
        )
,
        SlateCollection(
            id = "col-retro-telemetry",
            title = "Retro & Telemetry",
            description = "Nothing dot-matrix clocks, CRT phosphor terminals, and live device vitals.",
            creatorName = "Built-in",
            creatorHandle = "",
            accentHex = "#CCFF3F",
            backdropStartHex = "#1B2618",
            backdropMidHex = "#12131B",
            backdropEndHex = "#241E35",
            tags = listOf("Retro", "CRT", "Nothing", "Network"),
            featuredHeroIds = listOf("starter-nothing-dot", "starter-connectivity-hub", "starter-retro-crt"),
            widgetIds = listOf("starter-nothing-dot", "starter-connectivity-hub", "starter-retro-crt", "starter-retro-weather", "starter-pomodoro", "starter-world-clocks", "starter-device-pulse")
        ),
        SlateCollection(
            id = "col-kwgt-editorial",
            title = "Editorial & Weather",
            description = "KWGT-caliber serif Quote Clock, M3 temp pills, thermal arc gauge, and Bento dashboard.",
            creatorName = "Built-in",
            creatorHandle = "",
            accentHex = "#9C8CFF",
            backdropStartHex = "#2E3A59",
            backdropMidHex = "#1E2534",
            backdropEndHex = "#264B4F",
            tags = listOf("Editorial", "Weather", "Minimal"),
            featuredHeroIds = listOf("starter-quote-clock", "starter-m3-temp-pill", "starter-editorial-clock"),
            widgetIds = listOf("starter-quote-clock", "starter-m3-temp-pill", "starter-thermostat-arc", "starter-editorial-clock", "starter-nothing-weather", "starter-bento-command")
        )
    )

    val presets: List<SlateWidgetPackage> get() = starters

    /** Exact set of every built-in catalog ID (starter-* and w-*) so Your Created stays accurate. */
    val builtInIds: Set<String> by lazy { starters.map { it.manifest.id }.toSet() }
}
