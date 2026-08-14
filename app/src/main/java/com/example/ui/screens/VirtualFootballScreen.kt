package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.VirtualFootballMatch
import com.example.ui.components.MadagascarClockHeader
import com.example.ui.theme.AviatorBg
import com.example.ui.theme.AviatorCard
import com.example.ui.theme.AviatorCardBorder
import com.example.ui.theme.AviatorCyan
import com.example.ui.theme.AviatorGold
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
fun VirtualFootballScreen(
    viewModel: RaviPredictViewModel,
    onOpenWallpaperCustomizer: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val matches by viewModel.footballMatches.collectAsState()
    val madagascarTime by viewModel.madagascarTime.collectAsState()
    val madagascarDate by viewModel.madagascarDate.collectAsState()
    val serverStatus by viewModel.serverStatus.collectAsState()

    // Interactive custom simulator sliders
    var homeAttackRating by remember { mutableFloatStateOf(1.6f) }
    var awayDefenseRating by remember { mutableFloatStateOf(1.1f) }
    var awayAttackRating by remember { mutableFloatStateOf(1.2f) }
    var homeDefenseRating by remember { mutableFloatStateOf(0.9f) }

    val customPrediction = remember(homeAttackRating, awayDefenseRating, awayAttackRating, homeDefenseRating) {
        viewModel.calculateCustomPoissonScore(
            homeAttack = homeAttackRating.toDouble(),
            awayDefense = awayDefenseRating.toDouble(),
            awayAttack = awayAttackRating.toDouble(),
            homeDefense = homeDefenseRating.toDouble()
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .padding(horizontal = 14.dp),
        contentPadding = PaddingValues(top = 10.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Clock Header
        item {
            MadagascarClockHeader(
                currentTime = madagascarTime,
                currentDate = madagascarDate,
                serverStatus = serverStatus,
                onOpenWallpaperCustomizer = onOpenWallpaperCustomizer
            )
        }

        // 2. Virtual Football Title Header
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, CategoryVert.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
                color = AviatorCard
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(CategoryVert.copy(alpha = 0.2f), CircleShape)
                            .border(1.dp, CategoryVert, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.SportsSoccer,
                            contentDescription = "Foot Virtoaly",
                            tint = CategoryVert,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column {
                        Text(
                            text = "Analyse Foot Virtoaly & Scor Exact",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Kajy statistika Poisson sy vinavina azo antoka (Confidence 80%+)",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        // 3. Featured Virtual Matches with Exact Score Prediction
        item {
            Text(
                text = "Lalao Virtoaly Androany (Scor Exact Asurena)",
                color = AviatorGold,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }

        items(matches, key = { it.id }) { match ->
            VirtualFootballCard(match = match)
        }

        // 4. Interactive Custom Match Poisson Score Simulator
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, AviatorCyan.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                color = Color(0xFF0C1425)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Calculate,
                            contentDescription = null,
                            tint = AviatorCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Kajy Scor Exact Manokana (Poisson Simulator)",
                            color = TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = "Amboary ny hery fanafihana sy fiarovan'ny ekipa roa mba hahitana ny scor exact azo antoka:",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )

                    // Sliders
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Fanafihan'ny Mpampiantrano (Home Attack)", color = TextSecondary, fontSize = 11.sp)
                            Text(String.format(Locale.US, "%.1f", homeAttackRating), color = AviatorGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = homeAttackRating,
                            onValueChange = { homeAttackRating = it },
                            valueRange = 0.5f..3.0f,
                            colors = SliderDefaults.colors(thumbColor = AviatorGold, activeTrackColor = AviatorGold)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Fiarovan'ny Vahiny (Away Defense)", color = TextSecondary, fontSize = 11.sp)
                            Text(String.format(Locale.US, "%.1f", awayDefenseRating), color = AviatorCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = awayDefenseRating,
                            onValueChange = { awayDefenseRating = it },
                            valueRange = 0.5f..3.0f,
                            colors = SliderDefaults.colors(thumbColor = AviatorCyan, activeTrackColor = AviatorCyan)
                        )
                    }

                    // Result Box
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(0xFF030712),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, LiveRadarGreen)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "SCOR EXACT ASURENA",
                                color = LiveRadarGreen,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = customPrediction.first,
                                color = TextPrimary,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "Taha fahatokisana: ${customPrediction.second}%",
                                color = AviatorGold,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )

                            // Alternative scores
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                customPrediction.third.take(3).forEach { (sc, prob) ->
                                    Text(
                                        text = "$sc ($prob%)",
                                        color = TextSecondary,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VirtualFootballCard(
    match: VirtualFootballMatch,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, AviatorCardBorder, RoundedCornerShape(14.dp)),
        color = AviatorCard
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Match Header & League
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = match.league,
                    color = TextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = AviatorGold,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = match.scheduledTimeMadagascar,
                        color = AviatorGold,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Teams display
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Home team
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = match.homeLogoEmoji, fontSize = 26.sp)
                    Text(
                        text = match.homeTeam,
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(text = match.homeForm, color = TextMuted, fontSize = 9.sp)
                }

                // Center: VS & Scor Exact Badge
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(text = "VS", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Black)

                    Surface(
                        color = Color(0xFF052E16),
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, LiveRadarGreen)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "SCOR EXACT",
                                color = LiveRadarGreen,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = match.exactScore,
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "${match.exactScoreConfidence}% Azo Antoka",
                                color = AviatorGold,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Away team
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = match.awayLogoEmoji, fontSize = 26.sp)
                    Text(
                        text = match.awayTeam,
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(text = match.awayForm, color = TextMuted, fontSize = 9.sp)
                }
            }

            // Probabilities Bar (1 - X - 2)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("1 (Home): ${match.homeWinProb}%", color = CategoryBleu, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("X (Draw): ${match.drawProb}%", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("2 (Away): ${match.awayWinProb}%", color = CategoryRose, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Over 2.5 Goals: ${match.over25Prob}%", color = CategoryVert, fontSize = 11.sp)
                    Text("BTTS (samy mahafaty): ${match.bothTeamsScoreProb}%", color = AviatorGold, fontSize = 11.sp)
                }
            }

            // Best Advice Pill
            Surface(
                color = Color(0xFF0F172A),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = AviatorGold,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Torohevitra: ${match.bestBetAdvice}",
                        color = TextPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
