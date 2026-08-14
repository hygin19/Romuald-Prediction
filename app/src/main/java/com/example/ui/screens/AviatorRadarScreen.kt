package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AirplanemodeActive
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AviatorRound
import com.example.data.model.MultiplierCategory
import com.example.ui.components.MadagascarClockHeader
import com.example.ui.components.MultiplierBadge
import com.example.ui.components.SignalForecastCard
import com.example.ui.theme.AviatorBg
import com.example.ui.theme.AviatorCard
import com.example.ui.theme.AviatorCardBorder
import com.example.ui.theme.AviatorCyan
import com.example.ui.theme.AviatorGold
import com.example.ui.theme.AviatorRed
import com.example.ui.theme.CategoryBleu
import com.example.ui.theme.CategoryRose
import com.example.ui.theme.CategoryVert
import com.example.ui.theme.CategoryViolet
import com.example.ui.theme.LiveRadarGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.RaviPredictViewModel
import java.util.Locale

@Composable
fun AviatorRadarScreen(
    viewModel: RaviPredictViewModel,
    onNavigateToHistory: () -> Unit = {},
    onOpenWallpaperCustomizer: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val rounds by viewModel.allRounds.collectAsState()
    val madagascarTime by viewModel.madagascarTime.collectAsState()
    val madagascarDate by viewModel.madagascarDate.collectAsState()
    val serverStatus by viewModel.serverStatus.collectAsState()
    val isAutoSimulating by viewModel.isAutoSimulating.collectAsState()
    val liveMultiplier by viewModel.currentLiveMultiplier.collectAsState()
    val isLiveFlying by viewModel.isLiveFlying.collectAsState()
    val speedMode by viewModel.speedMode.collectAsState()
    val isFastScanning by viewModel.isFastScanning.collectAsState()

    val analysis = remember(rounds) { viewModel.calculatePatternAnalysis(rounds) }
    var showAddDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .padding(horizontal = 14.dp),
        contentPadding = PaddingValues(top = 10.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Madagascar Clock & Server Header
        item {
            MadagascarClockHeader(
                currentTime = madagascarTime,
                currentDate = madagascarDate,
                serverStatus = serverStatus,
                onOpenWallpaperCustomizer = onOpenWallpaperCustomizer
            )
        }

        // 2. Fast Analysis Control Bar (Speed Switcher & Flash Scan)
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, if (isFastScanning) AviatorGold else AviatorCardBorder, RoundedCornerShape(14.dp)),
                color = AviatorCard
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Speed,
                                contentDescription = null,
                                tint = AviatorGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Hafainganam-pandeha (Mode Rapide)",
                                color = TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Instant Scan Now button
                        Button(
                            onClick = { viewModel.triggerInstantFastScan() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isFastScanning) AviatorGold else AviatorGold.copy(alpha = 0.2f)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = null,
                                tint = if (isFastScanning) Color.Black else AviatorGold,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isFastScanning) "Mandinika..." else "Scan Rapide",
                                color = if (isFastScanning) Color.Black else AviatorGold,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Speed Pill Selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        RaviPredictViewModel.AnalysisSpeedMode.entries.forEach { mode ->
                            val isSelected = speedMode == mode
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) AviatorGold else AviatorCardBorder,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { viewModel.setSpeedMode(mode) },
                                color = if (isSelected) AviatorGold.copy(alpha = 0.18f) else Color(0xFF0F172A)
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = mode.label,
                                        color = if (isSelected) AviatorGold else TextSecondary,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Quick Add Multipliers Direct Strip (Fampidirana Haingana)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Fampidirana Haingana (1-Tap Quick Multipliers)",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    val quickMultipliers = listOf(1.15, 1.45, 1.85, 2.40, 3.60, 8.50, 55.00)
                    items(quickMultipliers) { mult ->
                        val cat = MultiplierCategory.fromMultiplier(mult)
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.dp, cat.mainColor.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                .clickable { viewModel.quickAddMultiplier(mult) },
                            color = cat.bgColor.copy(alpha = 0.25f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    tint = cat.lightColor,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = String.format(Locale.US, "%.2fx", mult),
                                    color = cat.lightColor,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Recent Multipliers Horizontal Ticker with 4 User Colors
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Tantaran'ny Tours Farany",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = onNavigateToHistory) {
                        Text("Hijery Rehetra (${rounds.size})", color = AviatorCyan, fontSize = 11.sp)
                    }
                }

                if (rounds.isEmpty()) {
                    Text(
                        text = "Tsy mbola misy lalao voarakitra. Atombohy ny simulation na mampidira multiplier.",
                        color = TextMuted,
                        fontSize = 12.sp
                    )
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        contentPadding = PaddingValues(horizontal = 2.dp)
                    ) {
                        items(rounds.take(15)) { round ->
                            MultiplierBadge(multiplier = round.multiplier, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // 5. Live Flight Radar Canvas & Visual Animation
        item {
            LiveFlightRadarCard(
                liveMultiplier = liveMultiplier,
                isFlying = isLiveFlying,
                isAutoSimulating = isAutoSimulating,
                speedMode = speedMode,
                onLaunchFlight = { viewModel.simulateLiveFlight() },
                onToggleAuto = { viewModel.toggleAutoSimulation() },
                onOpenManualAdd = { showAddDialog = true }
            )
        }

        // 6. Server Node & IP Diagnostics Information
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, AviatorCardBorder, RoundedCornerShape(12.dp)),
                color = AviatorCard
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Dns,
                                contentDescription = null,
                                tint = AviatorCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Mpizara (Serveur) & IP Aviator",
                                color = TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Surface(
                            color = LiveRadarGreen.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "VOAHITSY & MILAONA",
                                color = LiveRadarGreen,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Text(
                        text = "• IP Mpizara: ${serverStatus.serverIp} | Gateway: ${serverStatus.serverGateway}",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "• Fizarana (Trend): ${analysis.currentTrend}",
                        color = AviatorGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // 7. User Highlight Requirement: 3 TOURS PLUS 3.00X HOAVY (Ora, Minitra, Segondra)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = AviatorGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "3 TOURS PLUS 3.00x HOAVY",
                            color = AviatorGold,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp
                        )
                    }

                    Text(
                        text = "Madagasikara EAT",
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                }

                if (analysis.target3xForecasts.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = AviatorCard)
                    ) {
                        Text(
                            text = "Kajiana ny lamina sy ny elanelam-potoana...",
                            color = TextMuted,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        analysis.target3xForecasts.forEach { forecast ->
                            SignalForecastCard(forecast = forecast)
                        }
                    }
                }
            }
        }

        // 6. Color Multipliers Rule Reminder Guide
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, AviatorCardBorder, RoundedCornerShape(12.dp)),
                color = AviatorCard
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Fitsipiky ny Loko & Sanda (Multipliers):",
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("• Bleu: 1.00x - 1.99x", color = CategoryBleu, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Text("• Violet: 2.00x - 4.99x", color = CategoryViolet, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("• Rose: 5.00x - 49.99x", color = CategoryRose, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Text("• Vert: 50.00x+", color = CategoryVert, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }

    // Manual Add Dialog
    if (showAddDialog) {
        var multiplierInput by remember { mutableStateOf("") }
        var isError by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Ampidiro ny Multiplier Vaovao", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Ampidiro ny isa nianjerany (ohatra: 1.85, 3.40, 12.50):",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                    OutlinedTextField(
                        value = multiplierInput,
                        onValueChange = {
                            multiplierInput = it
                            isError = false
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        isError = isError,
                        placeholder = { Text("ohatra: 3.25", color = TextMuted) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AviatorGold,
                            unfocusedBorderColor = AviatorCardBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val num = multiplierInput.toDoubleOrNull()
                        if (num != null && num >= 1.00) {
                            viewModel.addManualRound(num)
                            showAddDialog = false
                        } else {
                            isError = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AviatorGold)
                ) {
                    Text("Tehirizo", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Aoka ihany", color = TextMuted)
                }
            },
            containerColor = AviatorCard
        )
    }
}

@Composable
fun LiveFlightRadarCard(
    liveMultiplier: Double,
    isFlying: Boolean,
    isAutoSimulating: Boolean,
    speedMode: RaviPredictViewModel.AnalysisSpeedMode = RaviPredictViewModel.AnalysisSpeedMode.RAPIDE,
    onLaunchFlight: () -> Unit,
    onToggleAuto: () -> Unit,
    onOpenManualAdd: () -> Unit
) {
    val category = MultiplierCategory.fromMultiplier(liveMultiplier)
    val infiniteTransition = rememberInfiniteTransition(label = "flight_anim")
    val pulseGlow by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (speedMode == RaviPredictViewModel.AnalysisSpeedMode.TURBO) 250 else 600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "radar_glow"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.5.dp, category.mainColor.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
        color = Color(0xFF070C18)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Radar display container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF030712))
                    .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                // Background Radar Grid Drawing
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Grid lines
                    drawLine(Color(0xFF1E293B), Offset(0f, h * 0.25f), Offset(w, h * 0.25f), strokeWidth = 1f)
                    drawLine(Color(0xFF1E293B), Offset(0f, h * 0.5f), Offset(w, h * 0.5f), strokeWidth = 1f)
                    drawLine(Color(0xFF1E293B), Offset(0f, h * 0.75f), Offset(w, h * 0.75f), strokeWidth = 1f)
                    drawLine(Color(0xFF1E293B), Offset(w * 0.33f, 0f), Offset(w * 0.33f, h), strokeWidth = 1f)
                    drawLine(Color(0xFF1E293B), Offset(w * 0.66f, 0f), Offset(w * 0.66f, h), strokeWidth = 1f)

                    // Dynamic Flight Arc Line
                    val arcPath = Path().apply {
                        moveTo(0f, h)
                        cubicTo(w * 0.3f, h * 0.85f, w * 0.6f, h * 0.45f, w * 0.85f, h * 0.2f)
                    }
                    drawPath(
                        path = arcPath,
                        color = category.mainColor.copy(alpha = 0.7f),
                        style = Stroke(width = 3.dp.toPx())
                    )
                }

                // Top left: speed badge
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                    color = AviatorGold.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(6.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, AviatorGold.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = speedMode.label,
                        color = AviatorGold,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                // Center Multiplier Counter
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (isFlying) {
                        Text(
                            text = if (speedMode == RaviPredictViewModel.AnalysisSpeedMode.TURBO) "⚡ TURBO FLY..." else "MANIDINA...",
                            color = AviatorGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }

                    Text(
                        text = String.format(Locale.US, "%.2fx", liveMultiplier),
                        color = category.lightColor,
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )

                    Surface(
                        color = category.bgColor.copy(alpha = 0.8f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "${category.name} (${category.rangeText})",
                            color = category.lightColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }

                // Airplane Icon positioned at top right
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AirplanemodeActive,
                        contentDescription = "Aviator Jet",
                        tint = if (isFlying) AviatorRed else AviatorGold,
                        modifier = Modifier
                            .size(28.dp)
                            .rotate(if (isFlying) -35f else 0f)
                    )
                }
            }

            // Controls Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Single Flight simulation
                Button(
                    onClick = onLaunchFlight,
                    enabled = !isFlying && !isAutoSimulating,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = AviatorGold),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.FlightTakeoff,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isFlying) "Manidina..." else "Andramo Tour",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }

                // Auto Live Stream Toggle
                OutlinedButton(
                    onClick = onToggleAuto,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = if (isAutoSimulating) AviatorRed else AviatorCyan
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isAutoSimulating) AviatorRed else AviatorCyan
                    )
                ) {
                    Icon(
                        imageVector = if (isAutoSimulating) Icons.Default.Stop else Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isAutoSimulating) "Atsaharo" else "Auto-Stream",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }

                // Add manual round
                IconButton(
                    onClick = onOpenManualAdd,
                    modifier = Modifier
                        .size(42.dp)
                        .background(AviatorCard, RoundedCornerShape(10.dp))
                        .border(1.dp, AviatorCardBorder, RoundedCornerShape(10.dp))
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Ampidiro Multiplier",
                        tint = TextPrimary
                    )
                }
            }
        }
    }
}
