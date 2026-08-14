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
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SportsBasketball
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbUp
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
import com.example.data.model.VirtualBasketballMatch
import com.example.ui.components.MadagascarClockHeader
import com.example.ui.theme.AviatorBg
import com.example.ui.theme.AviatorCard
import com.example.ui.theme.AviatorCardBorder
import com.example.ui.theme.AviatorCyan
import com.example.ui.theme.AviatorGold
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
fun VirtualBasketballScreen(
    viewModel: RaviPredictViewModel,
    onOpenWallpaperCustomizer: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val matches by viewModel.basketballMatches.collectAsState()
    val madagascarTime by viewModel.madagascarTime.collectAsState()
    val madagascarDate by viewModel.madagascarDate.collectAsState()
    val serverStatus by viewModel.serverStatus.collectAsState()

    // Interactive matchup calculator
    var homePower by remember { mutableFloatStateOf(115f) }
    var awayPower by remember { mutableFloatStateOf(104f) }

    val calculatedWinner = remember(homePower, awayPower) {
        val diff = homePower - awayPower
        val homeWinProb = (50 + (diff * 2.2f)).coerceIn(10f, 95f).toInt()
        val expectedHomeScore = (homePower * 0.95f).toInt()
        val expectedAwayScore = (awayPower * 0.95f).toInt()
        val totalPoints = expectedHomeScore + expectedAwayScore
        val winnerName = if (diff >= 0) "Equipe Mpampiantrano (Home)" else "Equipe Vahiny (Away)"
        Triple(winnerName, if (diff >= 0) homeWinProb else (100 - homeWinProb), "$expectedHomeScore - $expectedAwayScore (Total: $totalPoints pts)")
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

        // 2. Virtual Basketball Title Header
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, AviatorGold.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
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
                            .background(AviatorGold.copy(alpha = 0.2f), CircleShape)
                            .border(1.dp, AviatorGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.SportsBasketball,
                            contentDescription = "Bascket Virtoaly",
                            tint = AviatorGold,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column {
                        Text(
                            text = "Analyse Basketball & Equipe Tsara Mandresy",
                            color = TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Fandinihana hery fanafihana, elanelan-teboka (Handicap) & Total Pts",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        // 3. Featured Basketball Matches
        item {
            Text(
                text = "Lalao Bascket Androany (Equipe Tsara Mandresy)",
                color = AviatorGold,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }

        items(matches, key = { it.id }) { match ->
            VirtualBasketballCard(match = match)
        }

        // 4. Interactive Basketball Power Simulator
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, CategoryViolet.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                color = Color(0xFF140D24)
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
                            tint = CategoryViolet,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Kajy Equipe Tsara Mandresy Manokana",
                            color = TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = "Amboary ny Power Rating hahitana ny ekipa manana taham-pandresena ambony indrindra:",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )

                    // Sliders
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Hery Mpampiantrano (Home Power)", color = TextSecondary, fontSize = 11.sp)
                            Text("${homePower.toInt()} pts", color = AviatorGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = homePower,
                            onValueChange = { homePower = it },
                            valueRange = 80f..140f,
                            colors = SliderDefaults.colors(thumbColor = AviatorGold, activeTrackColor = AviatorGold)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Hery Vahiny (Away Power)", color = TextSecondary, fontSize = 11.sp)
                            Text("${awayPower.toInt()} pts", color = CategoryRose, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = awayPower,
                            onValueChange = { awayPower = it },
                            valueRange = 80f..140f,
                            colors = SliderDefaults.colors(thumbColor = CategoryRose, activeTrackColor = CategoryRose)
                        )
                    }

                    // Result Box
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(0xFF070414),
                        shape = RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, AviatorGold)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "EQUIPE TSARA MANDRESY",
                                color = AviatorGold,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = calculatedWinner.first,
                                color = TextPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = "Fahatokisana: ${calculatedWinner.second}% fandresena",
                                color = LiveRadarGreen,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Vinavina isa: ${calculatedWinner.third}",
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

@Composable
fun VirtualBasketballCard(
    match: VirtualBasketballMatch,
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
            // Header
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
                // Home Team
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
                    Text(text = "Rating: ${match.homeOffenseRating}", color = AviatorGold, fontSize = 10.sp)
                }

                // Center: Score Prediction
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(text = "VS", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Black)

                    Surface(
                        color = Color(0xFF281C06),
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, AviatorGold)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "VINAVINA ISA",
                                color = AviatorGold,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = match.predictedScore,
                                color = Color.White,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }

                // Away Team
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
                    Text(text = "Rating: ${match.awayOffenseRating}", color = CategoryRose, fontSize = 10.sp)
                }
            }

            // BEST WINNING TEAM HIGHLIGHT BOX
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFF032612),
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, LiveRadarGreen)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = LiveRadarGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Column {
                            Text(
                                text = "EQUIPE TSARA MANDRESY",
                                color = LiveRadarGreen,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = match.bestWinningTeam,
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Surface(
                        color = LiveRadarGreen.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "${match.winProbability}% Mandresy",
                            color = LiveRadarGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Metrics: Spread & Total Points
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Handicap: ${match.spreadHandicap}", color = AviatorCyan, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Text("Total Points: ${match.totalPointsLine} (${match.totalPointsConfidence}%)", color = CategoryRose, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }

            // Key Advice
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
                        imageVector = Icons.Default.ThumbUp,
                        contentDescription = null,
                        tint = AviatorGold,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = match.keyAdvice,
                        color = TextPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
