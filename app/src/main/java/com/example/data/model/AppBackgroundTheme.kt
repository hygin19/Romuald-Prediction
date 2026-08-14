package com.example.data.model

import androidx.annotation.DrawableRes
import com.example.R

enum class AppBackgroundTheme(
    val title: String,
    val description: String,
    @DrawableRes val drawableRes: Int?
) {
    AVIATOR_RADAR(
        title = "Cockpit Aviator Radar",
        description = "Sary radar aviator futuriste sy trajectory mena & volamena",
        drawableRes = R.drawable.bg_aviator_radar
    ),
    CYBER_SPACE(
        title = "Cyber Space Gold",
        description = "Sary abstract matrix maizina misy hazavana volamena",
        drawableRes = R.drawable.bg_cyber_space
    ),
    DARK_MINIMAL(
        title = "Minimaliste mazava",
        description = "Loko maizina madio tsy misy sary ao ambadika",
        drawableRes = null
    )
}
