package com.example.servmanager.ui.theme.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.servmanager.ui.theme.ConsoleTextStyle
import com.example.servmanager.ui.theme.ServManagerTheme

@Composable
fun ServerFleetCard(
    name: String,
    ipAndOs: String,        // "10.24.1.10 · Linux"
    metricSummary: String,  // "CPU 42% · RAM 61%" или "CPU 94% · Above threshold"
    statusText: String,
    statusVariant: BadgeVariant,
    osIcon: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    isAlertMetric: Boolean = false
) {
    val containerColor = if (isSelected) {
        MaterialTheme.colorScheme.surface
    } else {
        ServManagerTheme.colors.bgField
    }
    val borderColor = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        ServManagerTheme.colors.borderCard
    }

    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    osIcon()
                    Text(
                        text = name,
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                StatusPill(text = statusText, variant = statusVariant)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = ipAndOs,
                    style = ConsoleTextStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = metricSummary,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (isAlertMetric) FontWeight.SemiBold else FontWeight.Normal
                    ),
                    color = if (isAlertMetric) ServManagerTheme.colors.textError else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}