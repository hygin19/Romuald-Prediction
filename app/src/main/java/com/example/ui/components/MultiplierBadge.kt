package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MultiplierCategory
import java.util.Locale

@Composable
fun MultiplierBadge(
    multiplier: Double,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 13.sp,
    cornerRadius: Dp = 8.dp,
    showPrefix: Boolean = false
) {
    val category = MultiplierCategory.fromMultiplier(multiplier)
    val textFormatted = String.format(Locale.US, "%.2fx", multiplier)

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .border(1.dp, category.lightColor.copy(alpha = 0.5f), RoundedCornerShape(cornerRadius)),
        color = category.bgColor.copy(alpha = 0.85f)
    ) {
        Text(
            text = textFormatted,
            color = category.lightColor,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            fontSize = fontSize,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun MultiplierCategoryLegendChip(
    category: MultiplierCategory,
    isSelected: Boolean = false,
    onClick: () -> Unit = {}
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = if (isSelected) category.mainColor else category.bgColor.copy(alpha = 0.6f),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isSelected) Color.White else category.lightColor.copy(alpha = 0.4f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(category.lightColor, CircleShape)
            )
            Text(
                text = " ${category.name} (${category.rangeText})",
                color = if (isSelected) Color.White else category.lightColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
