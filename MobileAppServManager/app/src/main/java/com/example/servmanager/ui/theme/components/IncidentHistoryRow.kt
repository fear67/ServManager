package com.example.servmanager.ui.theme.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.servmanager.ui.theme.ServManagerTheme

@Composable
fun IncidentHistoryRow(
    title: String,
    timestampAndDuration: String, // "27 Oct, 08:12 UTC · 3 min"
    resolutionText: String,       // "Resolved · Peak 87%"
    variant: BadgeVariant,
    icon: @Composable (tint: Color) -> Unit,
    modifier: Modifier = Modifier
) {
    val (badgeBg, iconTint) = when (variant) {
        BadgeVariant.WARNING -> ServManagerTheme.colors.bgWarning to ServManagerTheme.colors.textWarning
        BadgeVariant.ERROR -> ServManagerTheme.colors.bgError to ServManagerTheme.colors.textError
        BadgeVariant.SUCCESS -> ServManagerTheme.colors.bgSuccess to ServManagerTheme.colors.textSuccess
        else -> MaterialTheme.colorScheme.surface to MaterialTheme.colorScheme.primary
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(badgeBg)
        ) {
            icon(iconTint)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = timestampAndDuration,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = resolutionText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}