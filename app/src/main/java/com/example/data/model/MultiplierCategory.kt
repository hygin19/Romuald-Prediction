package com.example.data.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CategoryBleu
import com.example.ui.theme.CategoryBleuBg
import com.example.ui.theme.CategoryBleuLight
import com.example.ui.theme.CategoryRose
import com.example.ui.theme.CategoryRoseBg
import com.example.ui.theme.CategoryRoseLight
import com.example.ui.theme.CategoryVert
import com.example.ui.theme.CategoryVertBg
import com.example.ui.theme.CategoryVertLight
import com.example.ui.theme.CategoryViolet
import com.example.ui.theme.CategoryVioletBg
import com.example.ui.theme.CategoryVioletLight

enum class MultiplierCategory(
    val labelMalagasy: String,
    val rangeText: String,
    val mainColor: Color,
    val lightColor: Color,
    val bgColor: Color,
    val minMultiplier: Double,
    val maxMultiplier: Double
) {
    BLEU(
        labelMalagasy = "Manga (Bleu)",
        rangeText = "1.00x - 1.99x",
        mainColor = CategoryBleu,
        lightColor = CategoryBleuLight,
        bgColor = CategoryBleuBg,
        minMultiplier = 1.00,
        maxMultiplier = 1.999
    ),
    VIOLET(
        labelMalagasy = "Volomparasy (Violet)",
        rangeText = "2.00x - 4.99x",
        mainColor = CategoryViolet,
        lightColor = CategoryVioletLight,
        bgColor = CategoryVioletBg,
        minMultiplier = 2.00,
        maxMultiplier = 4.999
    ),
    ROSE(
        labelMalagasy = "Mavokely (Rose)",
        rangeText = "5.00x - 49.99x",
        mainColor = CategoryRose,
        lightColor = CategoryRoseLight,
        bgColor = CategoryRoseBg,
        minMultiplier = 5.00,
        maxMultiplier = 49.999
    ),
    VERT(
        labelMalagasy = "Maintso (Vert)",
        rangeText = "50.00x+",
        mainColor = CategoryVert,
        lightColor = CategoryVertLight,
        bgColor = CategoryVertBg,
        minMultiplier = 50.00,
        maxMultiplier = 10000.0
    );

    companion object {
        fun fromMultiplier(multiplier: Double): MultiplierCategory {
            return when {
                multiplier < 2.00 -> BLEU
                multiplier < 5.00 -> VIOLET
                multiplier < 50.00 -> ROSE
                else -> VERT
            }
        }

        fun fromString(name: String): MultiplierCategory {
            return entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: BLEU
        }
    }
}
