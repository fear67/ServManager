package com.example.servmanager.ui.theme.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.servmanager.ui.theme.ConsoleTextStyle
import com.example.servmanager.ui.theme.DarkBackground
import com.example.servmanager.ui.theme.DarkTextMain
import com.example.servmanager.ui.theme.ServManagerTheme


// 7. КАРТОЧКА КОМАНДЫ В ОЧЕРЕДИ ТЕРМИНАЛА (с консольным выводом)
@Composable
fun TerminalCommandCard(
    timestampAndAuthor: String, // "09:41:03 UTC · Alex"
    command: String,            // "sudo systemctl reload nginx"
    statusText: String,
    statusVariant: BadgeVariant,
    consoleOutput: String? = null,
    subStatusText: String? = null, // "Position 1 · Waiting for active command"
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = ServManagerTheme.colors.bgField,
        border = BorderStroke(1.dp, ServManagerTheme.colors.borderCard)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = timestampAndAuthor,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                StatusPill(text = statusText, variant = statusVariant)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "$ $command",
                style = ConsoleTextStyle.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            if (subStatusText != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = subStatusText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (consoleOutput != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(DarkBackground) // Темная консоль даже в светлой теме, как в макете
                        .padding(12.dp)
                ) {
                    Text(
                        text = consoleOutput,
                        style = ConsoleTextStyle,
                        color = DarkTextMain
                    )
                }
            }
        }
    }
}