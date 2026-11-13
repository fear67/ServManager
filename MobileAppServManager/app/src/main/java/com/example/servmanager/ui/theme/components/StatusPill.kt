package com.example.servmanager.ui.theme.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.servmanager.ui.theme.ServManagerTheme

// 1. СТАТУС-ПИЛЮЛЯ С ТОЧКОЙ (Online, Critical, Offline, Queued, Running, Completed)
enum class BadgeVariant { SUCCESS, WARNING, ERROR, INFO, NEUTRAL }

@Composable
fun StatusPill(
    text: String,
    variant: BadgeVariant,
    modifier: Modifier = Modifier
) {
    val (bg, contentColor) = when (variant) {
        BadgeVariant.SUCCESS -> ServManagerTheme.colors.bgSuccess to ServManagerTheme.colors.textSuccess
        BadgeVariant.WARNING -> ServManagerTheme.colors.bgWarning to ServManagerTheme.colors.textWarning
        BadgeVariant.ERROR -> ServManagerTheme.colors.bgError to ServManagerTheme.colors.textError
        BadgeVariant.INFO -> MaterialTheme.colorScheme.primary.copy(alpha = 0.14f) to ServManagerTheme.colors.textBrand
        BadgeVariant.NEUTRAL -> ServManagerTheme.colors.bgNeutral to ServManagerTheme.colors.textNeutral
    }

    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(contentColor)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = contentColor
        )
    }
}