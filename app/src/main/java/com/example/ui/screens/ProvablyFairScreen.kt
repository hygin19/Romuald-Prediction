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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MultiplierCategory
import com.example.ui.components.MadagascarClockHeader
import com.example.ui.components.MultiplierBadge
import com.example.ui.theme.AviatorBg
import com.example.ui.theme.AviatorCard
import com.example.ui.theme.AviatorCardBorder
import com.example.ui.theme.AviatorCyan
import com.example.ui.theme.AviatorGold
import com.example.ui.theme.CategoryVert
import com.example.ui.theme.LiveRadarGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.RaviPredictViewModel
import java.util.Locale

@Composable
fun ProvablyFairScreen(
    viewModel: RaviPredictViewModel,
    onOpenWallpaperCustomizer: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val madagascarTime by viewModel.madagascarTime.collectAsState()
    val madagascarDate by viewModel.madagascarDate.collectAsState()
    val serverStatus by viewModel.serverStatus.collectAsState()

    val clientSeed by viewModel.pfClientSeed.collectAsState()
    val serverSeed by viewModel.pfServerSeed.collectAsState()
    val nonce by viewModel.pfNonce.collectAsState()
    val calculatedHash by viewModel.pfCalculatedHash.collectAsState()
    val calculatedMultiplier by viewModel.pfCalculatedMultiplier.collectAsState()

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

        // 2. Title & Server Node Banner
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, AviatorCyan.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
                color = AviatorCard
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(AviatorCyan.copy(alpha = 0.2f), CircleShape)
                                .border(1.dp, AviatorCyan, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = null,
                                tint = AviatorCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Column {
                            Text(
                                text = "Mpizara (Server) & Provably Fair SHA-256",
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Fanamarinana ara-drafitra ny Algorithme sy ny IP",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }

                    // Server IP diagnostics details
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(0xFF030712),
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1E293B))
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("• IP Mpizara: ${serverStatus.serverIp}", color = AviatorCyan, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                            Text("• Node Gateway: ${serverStatus.serverGateway}", color = TextSecondary, fontSize = 11.sp)
                            Text("• Latency / Ping: ${serverStatus.latencyMs}ms (Milaona tsara eto Madagasikara)", color = LiveRadarGreen, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // 3. Provably Fair Interactive Verifier
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, AviatorCardBorder, RoundedCornerShape(16.dp)),
                color = AviatorCard
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Laboratoire de Vérification SHA-256",
                        color = AviatorGold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )

                    // Client Seed Input
                    OutlinedTextField(
                        value = clientSeed,
                        onValueChange = { viewModel.updatePfClientSeed(it) },
                        label = { Text("Client Seed (Mpampiasa)", fontSize = 11.sp) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AviatorGold,
                            unfocusedBorderColor = AviatorCardBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Server Seed Input
                    OutlinedTextField(
                        value = serverSeed,
                        onValueChange = { viewModel.updatePfServerSeed(it) },
                        label = { Text("Server Seed (Mpizara)", fontSize = 11.sp) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AviatorCyan,
                            unfocusedBorderColor = AviatorCardBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Calculated Hash Output
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(0xFF030712),
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1E293B))
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text("SHA-256 Generated Hash:", color = TextMuted, fontSize = 10.sp)
                            Text(
                                text = calculatedHash,
                                color = AviatorCyan,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    // Multiplier Result
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(0xFF052E16),
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, LiveRadarGreen)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Vokatry ny Kajy Multiplier:", color = LiveRadarGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text("Lalao voamarina ara-dalàna", color = TextSecondary, fontSize = 10.sp)
                            }
                            MultiplierBadge(multiplier = calculatedMultiplier, fontSize = 18.sp)
                        }
                    }
                }
            }
        }
    }
}
