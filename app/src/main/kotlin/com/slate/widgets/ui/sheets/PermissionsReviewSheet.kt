package com.slate.widgets.ui.sheets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.slate.widgets.model.SlateWidgetPackage
import com.slate.widgets.ui.theme.SlateColors

private data class PermissionEntry(
    val icon: ImageVector,
    val title: String,
    val detail: String
)

private val EXTERNAL_HOST_REGEX = Regex("""https://([a-zA-Z0-9.-]+\.[a-zA-Z]{2,})""")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PermissionsReviewSheet(
    widget: SlateWidgetPackage,
    onDismiss: () -> Unit,
    onContinue: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val entries = remember(widget.manifest.id, widget.manifest.permissions, widget.html, widget.css, widget.js) {
        buildPermissionEntries(widget)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SlateColors.SurfaceSheet
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "Add ${widget.manifest.name}?",
                    color = SlateColors.TextPrimary,
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    "Review permissions it uses before adding it.",
                    color = SlateColors.TextSecondary,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            entries.forEach { entry ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(SlateColors.SurfaceCard)
                        .border(1.dp, SlateColors.BorderSubtle, RoundedCornerShape(16.dp))
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SlateColors.SurfaceElevated),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = entry.icon,
                            contentDescription = null,
                            tint = SlateColors.TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            entry.title,
                            color = SlateColors.TextPrimary,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            entry.detail,
                            color = SlateColors.TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(0.4f).height(50.dp),
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text("Cancel", fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = onContinue,
                    modifier = Modifier.weight(0.6f).height(50.dp),
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SlateColors.AccentLavender,
                        contentColor = SlateColors.OnLavender
                    )
                ) {
                    Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Add to home", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private fun buildPermissionEntries(widget: SlateWidgetPackage): List<PermissionEntry> {
    val perms = widget.manifest.permissions.map { it.lowercase() }.distinct()
    val result = mutableListOf<PermissionEntry>()

    perms.forEach { perm ->
        val entry = when (perm) {
            "local-state" -> PermissionEntry(
                Icons.Rounded.Storage,
                "Local state",
                "Keeps widget inputs and progress on this phone"
            )
            "time" -> PermissionEntry(
                Icons.Rounded.Schedule,
                "Clock & date",
                "Reads current local time, date, and next alarm"
            )
            "battery" -> PermissionEntry(
                Icons.Rounded.BatteryChargingFull,
                "Battery",
                "Reads charge level, charging state, and temperature"
            )
            "weather" -> PermissionEntry(
                Icons.Rounded.WbSunny,
                "Weather",
                "Shows temperature, forecast, wind, and AQI via Open-Meteo"
            )
            "calendar" -> PermissionEntry(
                Icons.Rounded.CalendarMonth,
                "Calendar",
                "Reads today's event titles and start times"
            )
            "media" -> PermissionEntry(
                Icons.Rounded.MusicNote,
                "Media playback",
                "Shows current track info and play/pause controls"
            )
            "notifications" -> PermissionEntry(
                Icons.Rounded.Notifications,
                "Notifications",
                "Counts unread alerts (never reads private message text)"
            )
            "bluetooth" -> PermissionEntry(
                Icons.Rounded.Bluetooth,
                "Bluetooth",
                "Reads connected audio device name and battery"
            )
            "location" -> PermissionEntry(
                Icons.Rounded.LocationOn,
                "Location",
                "Coarse location for local weather conditions"
            )
            "health", "sensors" -> PermissionEntry(
                Icons.Rounded.FitnessCenter,
                "Activity & vitals",
                "Reads step count and basic wellness stats"
            )
            "device", "usage" -> PermissionEntry(
                Icons.Rounded.Memory,
                "Device stats",
                "Reads storage, RAM, and basic device info"
            )
            "network" -> null // Handled cleanly below with real host detection
            else -> PermissionEntry(
                Icons.Rounded.Tune,
                perm.replaceFirstChar { it.uppercaseChar() },
                "Used locally by this widget"
            )
        }
        if (entry != null) result += entry
    }

    // Detect real external HTTPS hosts while ignoring SVG namespaces (www.w3.org) and slate.local
    val combined = "${widget.html}\n${widget.css}\n${widget.js}"
    val realHosts = EXTERNAL_HOST_REGEX.findAll(combined)
        .map { it.groupValues[1].lowercase() }
        .filterNot { it == "www.w3.org" || it == "w3.org" || it == "slate.local" || it.endsWith("github.io") }
        .distinct()
        .toList()

    if ("network" in perms || realHosts.isNotEmpty()) {
        val detail = when {
            realHosts.isNotEmpty() -> "Connects to ${realHosts.take(2).joinToString(", ")}"
            "weather" in perms -> "Checks live connectivity and weather API"
            else -> "Checks Wi-Fi / mobile connection state"
        }
        result += PermissionEntry(Icons.Rounded.Language, "Network", detail)
    }

    if (result.isEmpty()) {
        result += PermissionEntry(
            Icons.Rounded.Storage,
            "Local only",
            "Runs fully offline on your phone"
        )
    }
    return result
}
