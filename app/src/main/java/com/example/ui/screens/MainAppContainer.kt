package com.example.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AirplanemodeActive
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SportsBasketball
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.outlined.AirplanemodeActive
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.SportsBasketball
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppBackgroundTheme
import com.example.ui.components.BackgroundCustomizerDialog
import com.example.ui.theme.AviatorBg
import com.example.ui.theme.AviatorCard
import com.example.ui.theme.AviatorCardBorder
import com.example.ui.theme.AviatorCyan
import com.example.ui.theme.AviatorGold
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.RaviPredictViewModel

enum class AppNavigationTab(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    AVIATOR_RADAR("Aviator", Icons.Filled.AirplanemodeActive, Icons.Outlined.AirplanemodeActive, "tab_aviator_radar"),
    DATABASE_EXCEL("Excel DB", Icons.Filled.TableChart, Icons.Outlined.TableChart, "tab_database_excel"),
    VIRTUAL_FOOTBALL("Foot", Icons.Filled.SportsSoccer, Icons.Outlined.SportsSoccer, "tab_virtual_football"),
    VIRTUAL_BASKETBALL("Basket", Icons.Filled.SportsBasketball, Icons.Outlined.SportsBasketball, "tab_virtual_basketball"),
    SERVER_SECURITY("Serveur", Icons.Filled.Security, Icons.Outlined.Security, "tab_server_security")
}

@Composable
fun MainAppContainer(
    viewModel: RaviPredictViewModel,
    modifier: Modifier = Modifier
) {
    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }
    var showWallpaperDialog by rememberSaveable { mutableStateOf(false) }

    val currentTheme by viewModel.currentBgTheme.collectAsState()
    val bgDimOpacity by viewModel.bgDimOpacity.collectAsState()

    if (showWallpaperDialog) {
        BackgroundCustomizerDialog(
            viewModel = viewModel,
            onDismiss = { showWallpaperDialog = false }
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Global background wallpaper layer
        if (currentTheme.drawableRes != null) {
            Image(
                painter = painterResource(id = currentTheme.drawableRes!!),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Translucent dim overlay so cards & text remain ultra crisp and high-contrast
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF030712).copy(alpha = bgDimOpacity))
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(AviatorBg)
            )
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            bottomBar = {
                NavigationBar(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .border(width = 1.dp, color = AviatorCardBorder),
                    containerColor = AviatorCard.copy(alpha = 0.95f),
                    tonalElevation = 8.dp
                ) {
                    AppNavigationTab.entries.forEachIndexed { index, tab ->
                        val isSelected = selectedTabIndex == index
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { selectedTabIndex = index },
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.title,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = tab.title,
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = AviatorGold,
                                selectedTextColor = AviatorGold,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextMuted,
                                indicatorColor = AviatorGold.copy(alpha = 0.18f)
                            ),
                            modifier = Modifier.testTag(tab.testTag)
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Crossfade(targetState = selectedTabIndex, label = "tab_transition") { tabIndex ->
                    when (AppNavigationTab.entries.getOrNull(tabIndex) ?: AppNavigationTab.AVIATOR_RADAR) {
                        AppNavigationTab.AVIATOR_RADAR -> AviatorRadarScreen(
                            viewModel = viewModel,
                            onNavigateToHistory = { selectedTabIndex = 1 },
                            onOpenWallpaperCustomizer = { showWallpaperDialog = true }
                        )
                        AppNavigationTab.DATABASE_EXCEL -> HistoryExcelScreen(
                            viewModel = viewModel,
                            onOpenWallpaperCustomizer = { showWallpaperDialog = true }
                        )
                        AppNavigationTab.VIRTUAL_FOOTBALL -> VirtualFootballScreen(
                            viewModel = viewModel,
                            onOpenWallpaperCustomizer = { showWallpaperDialog = true }
                        )
                        AppNavigationTab.VIRTUAL_BASKETBALL -> VirtualBasketballScreen(
                            viewModel = viewModel,
                            onOpenWallpaperCustomizer = { showWallpaperDialog = true }
                        )
                        AppNavigationTab.SERVER_SECURITY -> ProvablyFairScreen(
                            viewModel = viewModel,
                            onOpenWallpaperCustomizer = { showWallpaperDialog = true }
                        )
                    }
                }
            }
        }
    }
}

