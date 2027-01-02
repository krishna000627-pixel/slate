package com.slate.widgets.ui.onboarding

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DeviceThermostat
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.slate.widgets.model.DiffLine
import com.slate.widgets.model.DiffLineType
import com.slate.widgets.model.UserPreferences
import com.slate.widgets.ui.components.AiBrand
import com.slate.widgets.ui.components.AiBrandBadge
import com.slate.widgets.ui.components.InlineDiffCard
import com.slate.widgets.ui.components.SlateLogoMark
import com.slate.widgets.ui.theme.SlateColors
import com.slate.widgets.ui.theme.SlateMonoFont

@Composable
fun OnboardingFlow(
    initialPrefs: UserPreferences,
    onSaveInterests: (Set<String>) -> Unit,
    onSaveUnits: (String, String, String, String) -> Unit,
    onFinish: () -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    var interests by remember { mutableStateOf(initialPrefs.interests) }
    var tempUnit by remember { mutableStateOf(initialPrefs.tempUnit) }
    var timeFormat by remember { mutableStateOf(initialPrefs.timeFormat) }
    var weekStarts by remember { mutableStateOf(initialPrefs.weekStarts) }
    var distanceUnit by remember { mutableStateOf(initialPrefs.distanceUnit) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateColors.BgCanvas)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        if (step == 0) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SlateLogoMark(26.dp)
                    Text("Slate", color = SlateColors.TextPrimary, style = MaterialTheme.typography.titleLarge)
                }
                Text(
                    "Skip",
                    color = SlateColors.TextSecondary,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { onFinish() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        } else {
            OnboardingStepTopBar(
                stepIndex = step,
                totalSteps = 6,
                onBack = { step = (step - 1).coerceAtLeast(0) },
                onSkip = onFinish
            )
        }

        Box(modifier = Modifier.weight(1f)) {
            when (step) {
                0 -> WelcomeStep(onGetStarted = { step = 1 }, onExistingAccount = onFinish)
                1 -> AiFlowStep(onContinue = { step = 2 })
                2 -> FourWaysTourStep(onContinue = { step = 3 })
                3 -> InterestsStep(
                    selected = interests,
                    onToggle = { item ->
                        interests = if (item in interests) interests - item else interests + item
                    },
                    onContinue = {
                        onSaveInterests(interests)
                        step = 4
                    }
                )
                4 -> UnitsRegionStep(
                    tempUnit = tempUnit,
                    timeFormat = timeFormat,
                    weekStarts = weekStarts,
                    distanceUnit = distanceUnit,
                    onChangeTemp = { tempUnit = it },
                    onChangeTime = { timeFormat = it },
                    onChangeWeek = { weekStarts = it },
                    onChangeDistance = { distanceUnit = it },
                    onContinue = {
                        onSaveUnits(tempUnit, timeFormat, weekStarts, distanceUnit)
                        step = 5
                    }
                )
                else -> SmartPermissionsStep(selectedInterests = interests, onContinue = onFinish)
            }
        }
    }
}

@Composable
private fun OnboardingStepTopBar(stepIndex: Int, totalSteps: Int, onBack: () -> Unit, onSkip: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.Rounded.ChevronLeft, contentDescription = "Back", tint = SlateColors.TextPrimary)
        }
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            repeat(totalSteps) { idx ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(3.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (idx <= stepIndex) SlateColors.TextPrimary else SlateColors.BorderSubtle)
                )
            }
        }
        Text(
            "Skip",
            color = SlateColors.TextSecondary,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .clickable(onClick = onSkip)
                .padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun PrimaryCtaButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp),
        shape = RoundedCornerShape(999.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = SlateColors.AccentLavender,
            contentColor = SlateColors.OnLavender
        )
    ) {
        Text(label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun WelcomeStep(onGetStarted: () -> Unit, onExistingAccount: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(Modifier.height(10.dp))

        // Floating tilted widget collage
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(330.dp),
            contentAlignment = Alignment.Center
        ) {
            // Gradient weather card
            Column(
                modifier = Modifier
                    .width(240.dp)
                    .height(108.dp)
                    .graphicsLayer {
                        translationY = -105f
                        rotationZ = -4f
                    }
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF5144FF), Color(0xFFA78BFA), Color(0xFFEC4899))))
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("24°", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
                        listOf(24.dp, 36.dp, 28.dp, 40.dp, 32.dp).forEach { h ->
                            Box(
                                Modifier
                                    .width(5.dp)
                                    .height(h)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(Color.White.copy(alpha = 0.85f))
                            )
                        }
                    }
                }
                Text("Clear night · 29° / 18°", color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp)
            }

            // Dark clock card
            Column(
                modifier = Modifier
                    .size(134.dp)
                    .graphicsLayer {
                        translationX = -135f
                        translationY = 48f
                        rotationZ = -3f
                    }
                    .clip(RoundedCornerShape(22.dp))
                    .background(SlateColors.SurfaceCard)
                    .border(1.dp, SlateColors.BorderLight, RoundedCornerShape(22.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text("21:43", color = SlateColors.AccentLavender, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text("Sunday · 18 Oct", color = SlateColors.TextSecondary, fontSize = 10.sp)
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(SlateColors.BorderSubtle)
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(0.72f)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(999.dp))
                            .background(SlateColors.AccentLavender)
                    )
                }
            }

            // Lime battery ring card
            Box(
                modifier = Modifier
                    .size(134.dp)
                    .graphicsLayer {
                        translationX = 135f
                        translationY = 66f
                        rotationZ = 4f
                    }
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xFF10130C))
                    .border(1.dp, SlateColors.AccentLime.copy(alpha = 0.25f), RoundedCornerShape(22.dp)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(Modifier.size(86.dp)) {
                    drawArc(Color(0xFF282B20), 0f, 360f, false, style = Stroke(10.dp.toPx()))
                    drawArc(SlateColors.AccentLime, -90f, 302f, false, style = Stroke(10.dp.toPx()))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("84%", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("charging", color = SlateColors.AccentLime, fontSize = 10.sp)
                }
            }

            // Code snippet card
            Column(
                modifier = Modifier
                    .width(235.dp)
                    .graphicsLayer {
                        translationX = 50f
                        translationY = 250f
                        rotationZ = -2f
                    }
                    .clip(RoundedCornerShape(16.dp))
                    .background(SlateColors.SurfaceSheet)
                    .border(1.dp, SlateColors.BorderSubtle, RoundedCornerShape(16.dp))
                    .padding(12.dp)
            ) {
                Text(".ring {", color = SlateColors.AccentLime, fontFamily = SlateMonoFont, fontSize = 11.sp)
                Text("  background: conic-gradient(", color = SlateColors.AccentSky, fontFamily = SlateMonoFont, fontSize = 10.sp)
                Text("    #CCFF3F var(--battery))", color = SlateColors.AccentLavender, fontFamily = SlateMonoFont, fontSize = 10.sp)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Column {
                Text("Browse.", color = SlateColors.TextPrimary, style = MaterialTheme.typography.displaySmall, fontSize = 34.sp)
                Text("Find one you love.", color = SlateColors.AccentLavender, style = MaterialTheme.typography.displaySmall, fontSize = 34.sp)
            }
            Text(
                "Clocks, weather, music and more — built with AI, visual blocks, or code. Zero limits.",
                color = SlateColors.TextSecondary,
                style = MaterialTheme.typography.bodyMedium
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 6.dp)) {
                Box(Modifier.width(18.dp).height(4.dp).clip(RoundedCornerShape(999.dp)).background(SlateColors.AccentLavender))
                repeat(5) {
                    Box(Modifier.size(4.dp).clip(CircleShape).background(SlateColors.BorderSubtle))
                }
            }
            PrimaryCtaButton("Get started", onClick = onGetStarted)
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(
                    "100% local · No account required",
                    color = SlateColors.TextMuted,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun AiFlowStep(onContinue: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Build widgets with", color = SlateColors.TextPrimary, style = MaterialTheme.typography.displaySmall)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("any AI", color = SlateColors.AccentLavender, style = MaterialTheme.typography.displaySmall)
                Box(
                    Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(SlateColors.AccentLimeSoft)
                        .border(1.dp, SlateColors.AccentLime.copy(alpha = 0.7f), RoundedCornerShape(999.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text("Free · 1 tap", color = SlateColors.AccentLime, style = MaterialTheme.typography.labelSmall)
                }
            }
            Text(
                "Use your own AI, share the .slate file, and add straight to your home screen.",
                color = SlateColors.TextSecondary,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(6.dp))

            // Step 1
            FlowStepCard("1", "Ask any AI", badge = "1 tap") {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    AiBrand.entries.forEach { brand ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            AiBrandBadge(brand = brand, size = 44.dp, circular = false, showBorder = true)
                            Text(brand.label, color = SlateColors.TextSecondary, fontSize = 11.sp)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SlateColors.SurfaceSheet)
                        .padding(horizontal = 12.dp, vertical = 9.dp)
                ) {
                    Text("“A battery widget with gradient ring”", color = SlateColors.TextSecondary, style = MaterialTheme.typography.bodySmall)
                }
            }

            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.KeyboardArrowDown, null, tint = SlateColors.TextMuted)
            }

            // Step 2
            FlowStepCard("2", "Share the .slate file") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SlateColors.SurfaceSheet)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Description, null, tint = SlateColors.AccentLavender, modifier = Modifier.size(18.dp))
                        Text("sunset-battery.slate", color = SlateColors.TextPrimary, fontFamily = SlateMonoFont, fontSize = 12.sp)
                    }
                    Text("Widget file", color = SlateColors.TextMuted, fontSize = 11.sp)
                }
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SlateColors.SurfaceSheet)
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Share, null, tint = SlateColors.TextPrimary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Share", color = SlateColors.TextPrimary, style = MaterialTheme.typography.labelMedium)
                    }
                    Row(
                        modifier = Modifier
                            .weight(1.3f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SlateColors.AccentLavenderSoft)
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Share to Slate", color = SlateColors.AccentLavender, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.KeyboardArrowDown, null, tint = SlateColors.TextMuted)
            }

            // Step 3
            FlowStepCard("3", "Tap Add to Home Screen") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.linearGradient(listOf(Color(0xFFFB923C), Color(0xFFEC4899))))
                            .padding(8.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Battery", color = Color.White, fontSize = 9.sp)
                        Text("85%", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Battery · Ready in Slate", color = SlateColors.TextPrimary, style = MaterialTheme.typography.titleMedium)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(999.dp))
                                .background(SlateColors.AccentLavender)
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("+ Add to Home Screen", color = SlateColors.OnLavender, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        PrimaryCtaButton("Continue", onClick = onContinue)
    }
}

@Composable
private fun FlowStepCard(num: String, title: String, badge: String? = null, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(SlateColors.SurfaceCard)
            .border(1.dp, SlateColors.BorderSubtle, RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Box(
                Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(SlateColors.SurfaceSheet),
                contentAlignment = Alignment.Center
            ) {
                Text(num, color = SlateColors.TextPrimary, style = MaterialTheme.typography.labelSmall)
            }
            Spacer(Modifier.width(10.dp))
            Text(title, color = SlateColors.TextPrimary, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            if (badge != null) {
                Box(
                    Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .border(1.dp, SlateColors.AccentLime.copy(alpha = 0.7f), RoundedCornerShape(999.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(badge, color = SlateColors.AccentLime, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
        content()
    }
}

@Composable
private fun FourWaysTourStep(onContinue: () -> Unit) {
    var mode by remember { mutableIntStateOf(1) }
    var accent by remember { mutableStateOf(Color(0xFF4FD1C5)) }
    val hash = when (mode) {
        0 -> "------"
        1 -> if (accent == Color(0xFF4FD1C5)) "419572" else "8f2a9c"
        else -> "9ce505"
    }
    val swatchHex = when (accent) {
        Color(0xFF4FD1C5) -> "#4FD1C5"
        Color(0xFFFB923C) -> "#FB923C"
        Color(0xFFEC4899) -> "#EC4899"
        Color(0xFF60A5FA) -> "#60A5FA"
        else -> "#CCFF3F"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(
                when (mode) {
                    0 -> "Four ways to edit"
                    1 -> "Four ways to personalize"
                    else -> "Four ways to create"
                },
                color = SlateColors.TextPrimary,
                style = MaterialTheme.typography.displaySmall
            )
            Text(
                "Whichever you use, it’s the exact same .slate file underneath.",
                color = SlateColors.TextSecondary,
                style = MaterialTheme.typography.bodyMedium
            )

            // Live demo card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(SlateColors.SurfaceCard)
                    .border(1.dp, SlateColors.BorderSubtle, RoundedCornerShape(22.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    if (mode == 0) {
                        Canvas(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                            drawRoundRect(
                                color = SlateColors.AccentLavender.copy(alpha = 0.55f),
                                size = Size(size.width, size.height),
                                cornerRadius = CornerRadius(16.dp.toPx()),
                                style = Stroke(2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)))
                            )
                        }
                    } else {
                        val cardBg = if (mode == 2) Color(0xFF22170F) else Color(0xFF141C1E)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(cardBg)
                                .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("WEATHER", color = if (mode == 2) Color(0xFFFB923C) else accent, style = MaterialTheme.typography.labelSmall)
                                Text("27°", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                                Text("Clear · H 31° L 19°", color = SlateColors.TextSecondary, fontSize = 11.sp)
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("8,412 steps", color = Color.White, fontFamily = SlateMonoFont, fontSize = 12.sp)
                                Text("42 min move", color = SlateColors.TextSecondary, fontSize = 11.sp)
                            }
                        }
                    }
                }
                Box(
                    Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(SlateColors.SurfaceSheet)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text("same code · $hash", color = SlateColors.TextSecondary, fontFamily = SlateMonoFont, fontSize = 11.sp)
                }
            }

            // 4-tab switcher with icons
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                listOf(
                    "Make" to Icons.Rounded.AutoAwesome,
                    "Blocks" to Icons.Rounded.GridView,
                    "Code" to Icons.Rounded.Code,
                    "Ask AI" to Icons.Rounded.ChatBubbleOutline
                ).forEachIndexed { idx, (label, icon) ->
                    val active = idx == mode
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { mode = idx }
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth(0.75f)
                                .height(2.dp)
                                .background(if (active) SlateColors.TextPrimary else Color.Transparent)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(
                                icon,
                                contentDescription = null,
                                tint = if (active) SlateColors.AccentLavender else SlateColors.TextMuted,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(label, color = if (active) SlateColors.TextPrimary else SlateColors.TextMuted, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            // Active mode card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(SlateColors.SurfaceCard)
                    .border(1.dp, SlateColors.BorderSubtle, RoundedCornerShape(18.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (mode) {
                    0 -> {
                        Text("“Weather & fitness. Calm and rounded.”", color = SlateColors.TextPrimary, style = MaterialTheme.typography.bodyMedium)
                        Text("1 PROMPT · Describe it. Slate AI writes the code.", color = SlateColors.AccentLavender, style = MaterialTheme.typography.labelSmall)
                    }
                    1 -> {
                        Text("Accent color", color = SlateColors.TextPrimary, style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf(Color(0xFF4FD1C5), Color(0xFFFB923C), Color(0xFFEC4899), Color(0xFF60A5FA), Color(0xFFCCFF3F)).forEach { col ->
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(col)
                                        .border(if (col == accent) 2.5.dp else 0.dp, Color.White, CircleShape)
                                        .clickable { accent = col }
                                )
                            }
                        }
                        Text("writes line 2 · --accent: $swatchHex", color = SlateColors.TextSecondary, fontFamily = SlateMonoFont, fontSize = 11.sp)
                    }
                    2 -> {
                        Text("widget.css", color = SlateColors.AccentLime, fontFamily = SlateMonoFont, fontSize = 12.sp)
                        InlineDiffCard(
                            listOf(
                                DiffLine("--bg: #17171B", DiffLineType.REMOVE),
                                DiffLine("--bg: #22170F", DiffLineType.ADD)
                            )
                        )
                    }
                    else -> {
                        Text("“Make it warmer”", color = SlateColors.TextPrimary, style = MaterialTheme.typography.labelLarge)
                        InlineDiffCard(
                            listOf(
                                DiffLine("--bg: #17171B", DiffLineType.REMOVE),
                                DiffLine("--bg: #22170F", DiffLineType.ADD)
                            )
                        )
                        Text("1 MESSAGE · Live patch + version snapshot.", color = SlateColors.AccentLavender, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
        PrimaryCtaButton("Continue", onClick = onContinue)
    }
}

private data class InterestItem(val name: String, val icon: ImageVector)

@Composable
private fun InterestsStep(selected: Set<String>, onToggle: (String) -> Unit, onContinue: () -> Unit) {
    val items = remember {
        listOf(
            InterestItem("Clock", Icons.Rounded.Schedule),
            InterestItem("Weather", Icons.Rounded.WbSunny),
            InterestItem("Music", Icons.Rounded.MusicNote),
            InterestItem("Fun", Icons.Rounded.Celebration),
            InterestItem("Games", Icons.Rounded.SportsEsports),
            InterestItem("Battery", Icons.Rounded.BatteryChargingFull),
            InterestItem("Calendar", Icons.Rounded.CalendarMonth),
            InterestItem("Camera", Icons.Rounded.CameraAlt),
            InterestItem("Fitness", Icons.Rounded.FitnessCenter),
            InterestItem("Health", Icons.Rounded.Favorite)
        )
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("What do you like on your home screen?", color = SlateColors.TextPrimary, style = MaterialTheme.typography.displaySmall)
        Text("Pick a few so we only ask for permissions your picks actually use.", color = SlateColors.TextSecondary, style = MaterialTheme.typography.bodyMedium)

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            items(items) { item ->
                val isSelected = item.name in selected
                Column(
                    modifier = Modifier
                        .height(92.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(SlateColors.SurfaceCard)
                        .border(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) SlateColors.TextPrimary else SlateColors.BorderSubtle,
                            shape = RoundedCornerShape(18.dp)
                        )
                        .clickable { onToggle(item.name) }
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                        Icon(item.icon, null, tint = if (isSelected) SlateColors.TextPrimary else SlateColors.TextSecondary, modifier = Modifier.size(22.dp))
                        if (isSelected) {
                            Box(
                                Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(SlateColors.TextPrimary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Check, null, tint = SlateColors.BgCanvas, modifier = Modifier.size(13.dp))
                            }
                        }
                    }
                    Text(item.name, color = SlateColors.TextPrimary, style = MaterialTheme.typography.titleMedium)
                }
            }
        }

        Text("${selected.size} PICKED", color = SlateColors.TextSecondary, style = MaterialTheme.typography.labelSmall, modifier = Modifier.align(Alignment.CenterHorizontally))
        PrimaryCtaButton("Explore Widgets", onClick = onContinue)
    }
}

@Composable
private fun UnitsRegionStep(
    tempUnit: String,
    timeFormat: String,
    weekStarts: String,
    distanceUnit: String,
    onChangeTemp: (String) -> Unit,
    onChangeTime: (String) -> Unit,
    onChangeWeek: (String) -> Unit,
    onChangeDistance: (String) -> Unit,
    onContinue: () -> Unit
) {
    val sampleTime = if (timeFormat == "24h") "15:06" else "3:06pm"
    val sampleTemp = if (tempUnit == "°F") "81°F" else "27°C"
    val sampleDist = if (distanceUnit == "mi") "3.8 mi" else "6.1 km"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Units and region", color = SlateColors.TextPrimary, style = MaterialTheme.typography.displaySmall)
            Text("Detected from your phone. Change anything.", color = SlateColors.TextSecondary, style = MaterialTheme.typography.bodyMedium)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(999.dp))
                    .background(SlateColors.SurfaceCard)
                    .border(1.dp, SlateColors.BorderSubtle, RoundedCornerShape(999.dp))
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("$sampleTime · $sampleTemp · $sampleDist · week starts $weekStarts", color = SlateColors.TextPrimary, fontFamily = SlateMonoFont, fontSize = 12.sp)
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(SlateColors.SurfaceCard)
                    .border(1.dp, SlateColors.BorderSubtle, RoundedCornerShape(20.dp))
            ) {
                UnitToggleRow(Icons.Rounded.DeviceThermostat, "Temperature", listOf("°C", "°F"), tempUnit, onChangeTemp)
                HorizontalDivider(color = SlateColors.BorderSubtle)
                UnitToggleRow(Icons.Rounded.Schedule, "Time", listOf("12h", "24h"), timeFormat, onChangeTime)
                HorizontalDivider(color = SlateColors.BorderSubtle)
                UnitToggleRow(Icons.Rounded.CalendarMonth, "Week starts", listOf("Mon", "Sun", "Sat"), weekStarts, onChangeWeek)
                HorizontalDivider(color = SlateColors.BorderSubtle)
                UnitToggleRow(Icons.Rounded.DirectionsWalk, "Distance", listOf("km", "mi"), distanceUnit, onChangeDistance)
            }
        }
        PrimaryCtaButton("Continue", onClick = onContinue)
    }
}

@Composable
private fun UnitToggleRow(icon: ImageVector, label: String, options: List<String>, selected: String, onSelect: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(icon, contentDescription = null, tint = SlateColors.TextSecondary, modifier = Modifier.size(18.dp))
            Text(label, color = SlateColors.TextPrimary, style = MaterialTheme.typography.titleMedium)
        }
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(SlateColors.SurfaceSheet)
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            options.forEach { opt ->
                val active = opt == selected
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (active) SlateColors.TextPrimary else Color.Transparent)
                        .clickable { onSelect(opt) }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        opt,
                        color = if (active) SlateColors.BgCanvas else SlateColors.TextSecondary,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

private data class PermissionCardSpec(
    val id: String,
    val title: String,
    val note: String,
    val icon: ImageVector,
    val runtimePermission: String? = null,
    val opensNotificationSettings: Boolean = false,
    val relatedInterests: Set<String> = emptySet()
)

@Composable
private fun SmartPermissionsStep(selectedInterests: Set<String>, onContinue: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    fun checkGrantedMap(): Map<String, Boolean> {
        val hasPerm = { perm: String ->
            ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
        }
        val notifEnabled = NotificationManagerCompat.getEnabledListenerPackages(context)
            .contains(context.packageName)
        return mapOf(
            "activity" to if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) hasPerm(Manifest.permission.ACTIVITY_RECOGNITION) else true,
            "location" to hasPerm(Manifest.permission.ACCESS_COARSE_LOCATION),
            "notifications" to notifEnabled,
            "calendar" to hasPerm(Manifest.permission.READ_CALENDAR),
            "bluetooth" to if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) hasPerm(Manifest.permission.BLUETOOTH_CONNECT) else true
        )
    }

    var grantedMap by remember { mutableStateOf(checkGrantedMap()) }
    var showOther by remember { mutableStateOf(false) }

    val singlePermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        grantedMap = checkGrantedMap()
    }

    val multiPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        grantedMap = checkGrantedMap()
    }

    // Re-check Notification Access & permissions when user returns from System Settings
    DisposableEffect(lifecycleOwner) {
        val obs = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                grantedMap = checkGrantedMap()
            }
        }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
    }

    val allSpecs = remember {
        buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                add(
                    PermissionCardSpec(
                        id = "activity",
                        title = "Physical activity",
                        note = "For Fitness · Step count only, nothing else.",
                        icon = Icons.Rounded.DirectionsWalk,
                        runtimePermission = Manifest.permission.ACTIVITY_RECOGNITION,
                        relatedInterests = setOf("Fitness", "Health")
                    )
                )
            }
            add(
                PermissionCardSpec(
                    id = "location",
                    title = "Location",
                    note = "For Weather · Approximate area only, never exact.",
                    icon = Icons.Rounded.LocationOn,
                    runtimePermission = Manifest.permission.ACCESS_COARSE_LOCATION,
                    relatedInterests = setOf("Weather")
                )
            )
            add(
                PermissionCardSpec(
                    id = "notifications",
                    title = "Notification access",
                    note = "For Music · Song and counts only, never message text.",
                    icon = Icons.Rounded.Notifications,
                    opensNotificationSettings = true,
                    relatedInterests = setOf("Music")
                )
            )
            add(
                PermissionCardSpec(
                    id = "calendar",
                    title = "Calendar",
                    note = "For Calendar · Today's agenda titles & times.",
                    icon = Icons.Rounded.CalendarMonth,
                    runtimePermission = Manifest.permission.READ_CALENDAR,
                    relatedInterests = setOf("Calendar")
                )
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add(
                    PermissionCardSpec(
                        id = "bluetooth",
                        title = "Nearby devices",
                        note = "For Battery · Connected earbuds & watch battery.",
                        icon = Icons.Rounded.BatteryChargingFull,
                        runtimePermission = Manifest.permission.BLUETOOTH_CONNECT,
                        relatedInterests = setOf("Battery")
                    )
                )
            }
        }
    }

    val primaryCards = allSpecs.filter { it.relatedInterests.any { i -> i in selectedInterests } }.ifEmpty { allSpecs.take(3) }
    val otherCards = allSpecs.filterNot { it in primaryCards }

    fun requestCard(spec: PermissionCardSpec) {
        when {
            spec.opensNotificationSettings -> {
                runCatching {
                    context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                }
            }
            spec.runtimePermission != null -> {
                singlePermLauncher.launch(spec.runtimePermission)
            }
        }
    }

    fun requestAllForPicks() {
        val needed = primaryCards
            .filter { grantedMap[it.id] != true && it.runtimePermission != null }
            .mapNotNull { it.runtimePermission }
            .toTypedArray()
        if (needed.isNotEmpty()) {
            multiPermLauncher.launch(needed)
        } else if (primaryCards.any { it.opensNotificationSettings && grantedMap[it.id] != true }) {
            runCatching {
                context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Allow only what your picks need", color = SlateColors.TextPrimary, style = MaterialTheme.typography.displaySmall)
            Text("Every widget works either way. Real Android dialogs only ask for what you tap.", color = SlateColors.TextSecondary, style = MaterialTheme.typography.bodyMedium)

            primaryCards.forEach { spec ->
                PermissionRowCard(
                    spec = spec,
                    granted = grantedMap[spec.id] == true,
                    onAllow = { requestCard(spec) }
                )
            }

            if (otherCards.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .clip(RoundedCornerShape(999.dp))
                        .background(SlateColors.SurfaceCard)
                        .border(1.dp, SlateColors.BorderSubtle, RoundedCornerShape(999.dp))
                        .clickable { showOther = !showOther }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        if (showOther) "Hide optional" else "Other (${otherCards.size})",
                        color = SlateColors.TextSecondary,
                        style = MaterialTheme.typography.labelMedium
                    )
                    Icon(
                        if (showOther) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        tint = SlateColors.TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
                if (showOther) {
                    otherCards.forEach { spec ->
                        PermissionRowCard(
                            spec = spec,
                            granted = grantedMap[spec.id] == true,
                            onAllow = { requestCard(spec) }
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            val ungrantedCount = primaryCards.count { grantedMap[it.id] != true }
            if (ungrantedCount > 0) {
                Text(
                    "Allow for my picks ($ungrantedCount left)",
                    color = SlateColors.AccentLavender,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { requestAllForPicks() }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
            PrimaryCtaButton("Continue", onClick = onContinue)
        }
    }
}

@Composable
private fun PermissionRowCard(
    spec: PermissionCardSpec,
    granted: Boolean,
    onAllow: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(SlateColors.SurfaceCard)
            .border(1.dp, if (granted) SlateColors.SuccessGreen.copy(alpha = 0.4f) else SlateColors.BorderSubtle, RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(if (granted) SlateColors.SuccessTint else SlateColors.SurfaceSheet),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                if (granted) Icons.Rounded.Check else spec.icon,
                null,
                tint = if (granted) SlateColors.SuccessGreen else SlateColors.TextPrimary,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(spec.title, color = SlateColors.TextPrimary, style = MaterialTheme.typography.titleMedium)
            Text(spec.note, color = SlateColors.TextSecondary, style = MaterialTheme.typography.bodySmall)
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(if (granted) SlateColors.SuccessTint else SlateColors.AccentLavender)
                .clickable(enabled = !granted, onClick = onAllow)
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Text(
                if (granted) "Allowed" else "Allow",
                color = if (granted) SlateColors.SuccessGreen else SlateColors.OnLavender,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
