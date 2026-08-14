package com.example.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AviatorRound
import com.example.data.model.MultiplierCategory
import com.example.ui.components.MultiplierBadge
import com.example.ui.components.MultiplierCategoryLegendChip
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
fun HistoryExcelScreen(
    viewModel: RaviPredictViewModel,
    onOpenWallpaperCustomizer: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val rounds by viewModel.allRounds.collectAsState()
    val exportMessage by viewModel.exportMessage.collectAsState()

    var selectedFilterCategory by remember { mutableStateOf<MultiplierCategory?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredRounds = remember(rounds, selectedFilterCategory, searchQuery) {
        rounds.filter { round ->
            val matchCat = selectedFilterCategory == null || round.category == selectedFilterCategory
            val matchSearch = searchQuery.isEmpty() ||
                    String.format(Locale.US, "%.2f", round.multiplier).contains(searchQuery) ||
                    round.madagascarTime.contains(searchQuery) ||
                    round.roundNumber.toString().contains(searchQuery)
            matchCat && matchSearch
        }
    }

    // Statistical metrics
    val totalCount = rounds.size
    val blueCount = rounds.count { it.category == MultiplierCategory.BLEU }
    val violetCount = rounds.count { it.category == MultiplierCategory.VIOLET }
    val roseCount = rounds.count { it.category == MultiplierCategory.ROSE }
    val vertCount = rounds.count { it.category == MultiplierCategory.VERT }
    val count3x = rounds.count { it.multiplier >= 3.00 }
    val maxMultiplier = rounds.maxOfOrNull { it.multiplier } ?: 0.0

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .padding(horizontal = 14.dp),
        contentPadding = PaddingValues(top = 10.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Export Excel Action Banner
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, AviatorGold.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                color = AviatorCard
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.TableChart,
                                contentDescription = null,
                                tint = AviatorGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = "Base de Donnée & Excel Export",
                                    color = TextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "$totalCount tours voarakitra ao anaty Room Database",
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Button(
                            onClick = {
                                viewModel.exportToExcel { shareIntent ->
                                    val chooser = Intent.createChooser(shareIntent, "Sokafy amin'ny Excel na Zaraina")
                                    context.startActivity(chooser)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = LiveRadarGreen),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.FileDownload,
                                contentDescription = "Export Excel",
                                tint = Color.Black,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Avoaka Excel (CSV)",
                                color = Color.Black,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }

                    if (exportMessage != null) {
                        Surface(
                            color = LiveRadarGreen.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = exportMessage ?: "",
                                    color = LiveRadarGreen,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Statistical Color Summary Breakdown
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Fizarana Ara-Statistika ny Loko",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatMetricCard(
                        title = "Bleu (1.00-1.99x)",
                        value = "${if (totalCount > 0) (blueCount * 100 / totalCount) else 0}%",
                        countText = "$blueCount tours",
                        accentColor = CategoryBleu,
                        modifier = Modifier.weight(1f)
                    )
                    StatMetricCard(
                        title = "Violet (2.00-4.99x)",
                        value = "${if (totalCount > 0) (violetCount * 100 / totalCount) else 0}%",
                        countText = "$violetCount tours",
                        accentColor = CategoryViolet,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatMetricCard(
                        title = "Rose (5.00-49.99x)",
                        value = "${if (totalCount > 0) (roseCount * 100 / totalCount) else 0}%",
                        countText = "$roseCount tours",
                        accentColor = CategoryRose,
                        modifier = Modifier.weight(1f)
                    )
                    StatMetricCard(
                        title = "Vert (50.00x+)",
                        value = "${if (totalCount > 0) (vertCount * 100 / totalCount) else 0}%",
                        countText = "$vertCount tours",
                        accentColor = CategoryVert,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatMetricCard(
                        title = "Tours 3.00x+ (Tanjona)",
                        value = "$count3x tours",
                        countText = "${if (totalCount > 0) (count3x * 100 / totalCount) else 0}% matetika",
                        accentColor = AviatorGold,
                        modifier = Modifier.weight(1f)
                    )
                    StatMetricCard(
                        title = "Multiplier Avo Indrindra",
                        value = String.format(Locale.US, "%.2fx", maxMultiplier),
                        countText = "Record androany",
                        accentColor = AviatorCyan,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 3. Search & Filter Bar
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Hitady amin'ny multiplier na ora (ohatra: 3.50, 16:32)...", color = TextMuted, fontSize = 12.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = TextMuted) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AviatorGold,
                        unfocusedBorderColor = AviatorCardBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Category Filter Chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    item {
                        Surface(
                            onClick = { selectedFilterCategory = null },
                            shape = RoundedCornerShape(20.dp),
                            color = if (selectedFilterCategory == null) AviatorGold else AviatorCard,
                            border = androidx.compose.foundation.BorderStroke(1.dp, AviatorCardBorder)
                        ) {
                            Text(
                                text = "Rehetra ($totalCount)",
                                color = if (selectedFilterCategory == null) Color.Black else TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    items(MultiplierCategory.entries) { cat ->
                        MultiplierCategoryLegendChip(
                            category = cat,
                            isSelected = selectedFilterCategory == cat,
                            onClick = {
                                selectedFilterCategory = if (selectedFilterCategory == cat) null else cat
                            }
                        )
                    }
                }
            }
        }

        // 4. History Records Table List
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Lisitry ny Lalao Voatahiry (${filteredRounds.size})",
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )

                IconButton(onClick = { viewModel.resetHistory() }) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Avereno ny Tantaran'ny Lalao",
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        if (filteredRounds.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = AviatorCard)
                ) {
                    Text(
                        text = "Tsy misy lalao mifanaraka amin'ny sivana.",
                        color = TextMuted,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        } else {
            items(filteredRounds, key = { it.id }) { round ->
                RoundHistoryRowCard(
                    round = round,
                    onDelete = { viewModel.deleteRound(round.id) }
                )
            }
        }
    }
}

@Composable
fun StatMetricCard(
    title: String,
    value: String,
    countText: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, accentColor.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
        color = AviatorCard
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(text = title, color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Medium)
            Text(text = value, color = accentColor, fontSize = 16.sp, fontWeight = FontWeight.Black)
            Text(text = countText, color = TextMuted, fontSize = 10.sp)
        }
    }
}

@Composable
fun RoundHistoryRowCard(
    round: AviatorRound,
    onDelete: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, AviatorCardBorder, RoundedCornerShape(12.dp)),
        color = AviatorCard
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Tour # and Multiplier Tag
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column {
                    Text(
                        text = "#${round.roundNumber}",
                        color = TextMuted,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = round.category.name,
                        color = round.category.lightColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                MultiplierBadge(multiplier = round.multiplier, fontSize = 14.sp)
            }

            // Middle: Ora Madagasikara & Date
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = round.madagascarTime,
                    color = AviatorGold,
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = round.madagascarDate,
                    color = TextMuted,
                    fontSize = 10.sp
                )
            }

            // Right: Delete button
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Fafao",
                    tint = TextMuted.copy(alpha = 0.6f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
