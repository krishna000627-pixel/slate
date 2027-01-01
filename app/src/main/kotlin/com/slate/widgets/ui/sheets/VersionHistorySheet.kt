package com.slate.widgets.ui.sheets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.slate.widgets.editor.SlateVisualBlocksEngine
import com.slate.widgets.model.SlateVersionSnapshot
import com.slate.widgets.ui.components.InlineDiffCard
import com.slate.widgets.ui.theme.SlateColors
import com.slate.widgets.ui.theme.SlateMonoFont
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VersionHistorySheet(
    currentHtml: String,
    versions: List<SlateVersionSnapshot>,
    onDismiss: () -> Unit,
    onRestore: (SlateVersionSnapshot) -> Unit
) {
    var selected by remember(versions) { mutableStateOf(versions.firstOrNull()) }
    val fmt = remember { SimpleDateFormat("MMM d · h:mm a", Locale.getDefault()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = SlateColors.SurfaceSheet
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.History, null, tint = SlateColors.AccentLavender)
                    Text("Version history", color = SlateColors.TextPrimary, style = MaterialTheme.typography.titleLarge)
                }
                IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, null, tint = SlateColors.TextSecondary) }
            }

            if (versions.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(SlateColors.SurfaceCard)
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "No snapshots yet. Save your widget to record automatic versions.",
                        color = SlateColors.TextSecondary,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.height(170.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(versions, key = { it.id }) { snap ->
                        val active = snap.id == selected?.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (active) SlateColors.AccentLavenderSoft else SlateColors.SurfaceCard)
                                .border(
                                    1.dp,
                                    if (active) SlateColors.AccentLavender else SlateColors.BorderSubtle,
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable { selected = snap }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(snap.label, color = SlateColors.TextPrimary, style = MaterialTheme.typography.labelLarge)
                                Text(
                                    fmt.format(Date(snap.createdAtMillis)),
                                    color = SlateColors.TextSecondary,
                                    fontFamily = SlateMonoFont,
                                    fontSize = 11.sp
                                )
                            }
                            if (active) {
                                Text("Viewing diff", color = SlateColors.AccentLavender, fontSize = 11.sp)
                            }
                        }
                    }
                }

                selected?.let { snap ->
                    val diffLines = remember(snap.id, currentHtml) {
                        SlateVisualBlocksEngine.computeLineDiff(snap.html, currentHtml).take(10)
                    }
                    Text(
                        "DIFF VS CURRENT (${diffLines.size} lines)",
                        color = SlateColors.TextMuted,
                        style = MaterialTheme.typography.labelSmall
                    )
                    InlineDiffCard(diffLines)
                    Button(
                        onClick = { onRestore(snap); onDismiss() },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SlateColors.AccentLavender,
                            contentColor = SlateColors.OnLavender
                        )
                    ) {
                        Icon(Icons.Rounded.Restore, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Restore this version", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
