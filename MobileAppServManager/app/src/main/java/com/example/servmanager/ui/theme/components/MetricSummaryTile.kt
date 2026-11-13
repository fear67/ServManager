package com.example.servmanager.ui.theme.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.servmanager.ui.theme.ServManagerTheme

// 1. ВЕРХНИЕ ПЛИТКИ СТАТИСТИКИ (4 Online, 1 Critical, 1 Offline)
@Composable
fun MetricSummaryTile(
    count: String,
    label: String,
    variant: BadgeVariant,
    modifier: Modifier = Modifier
) {
    val (bg, contentColor) = when (variant) {
        BadgeVariant.SUCCESS -> ServManagerTheme.colors.bgSuccess to ServManagerTheme.colors.textSuccess
        BadgeVariant.ERROR -> ServManagerTheme.colors.bgError to ServManagerTheme.colors.textError
        BadgeVariant.WARNING -> ServManagerTheme.colors.bgWarning to ServManagerTheme.colors.textWarning
        else -> MaterialTheme.colorScheme.surface to MaterialTheme.colorScheme.onSurface
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = bg
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Text(
                text = count,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = contentColor
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = contentColor.copy(alpha = 0.85f)
            )
        }
    }
}