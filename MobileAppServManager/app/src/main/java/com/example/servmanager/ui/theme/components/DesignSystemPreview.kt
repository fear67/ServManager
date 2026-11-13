package com.example.servmanager.ui.theme.components

import android.content.res.Configuration
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.servmanager.ui.theme.*

@Preview(
    name = "Light Theme",
    uiMode = Configuration.UI_MODE_NIGHT_NO,
    showBackground = true,
    heightDp = 2200
)
@Preview(
    name = "Dark Theme",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true,
    heightDp = 2200
)
annotation class AllComponentsThemePreviews

@AllComponentsThemePreviews
@Composable
private fun ServManagerDesignCatalogPreview() {
    ServManagerTheme(darkTheme = isSystemInDarkTheme()) {
        Surface(
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(Dimens.PaddingStandard),
                verticalArrangement = Arrangement.spacedBy(Dimens.PaddingLarge)
            ) {
                // 1. ТИПОГРАФИКА И ШАПКА
                SectionTitle("1. Навигация и шапка сервера")
                DetailTopBar(
                    title = "Server overview",
                    onBackClick = {},
                    onMenuClick = {}
                )
                ServerIdentityHeader(
                    serverName = "atlas-prod-01",
                    subtitle = "10.24.1.10 · Production",
                    statusText = "Online",
                    statusVariant = BadgeVariant.SUCCESS,
                    serverIcon = { Text("🖥") }
                )

                // 2. СТАТУС-ПИЛЮЛИ
                SectionTitle("2. Статусы и бейджи")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusPill(text = "Online", variant = BadgeVariant.SUCCESS)
                    StatusPill(text = "Critical", variant = BadgeVariant.ERROR)
                    StatusPill(text = "Queued", variant = BadgeVariant.WARNING)
                    StatusPill(text = "Running", variant = BadgeVariant.INFO)
                    StatusPill(text = "Offline", variant = BadgeVariant.NEUTRAL)
                }

                // 3. СВОДКА И КАРТОЧКИ СЕРВЕРОВ
                SectionTitle("3. Сводка и список серверов")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricSummaryTile(
                        count = "4",
                        label = "Online",
                        variant = BadgeVariant.SUCCESS,
                        modifier = Modifier.weight(1f)
                    )
                    MetricSummaryTile(
                        count = "1",
                        label = "Critical",
                        variant = BadgeVariant.ERROR,
                        modifier = Modifier.weight(1f)
                    )
                    MetricSummaryTile(
                        count = "1",
                        label = "Offline",
                        variant = BadgeVariant.NEUTRAL,
                        modifier = Modifier.weight(1f)
                    )
                }

                ServerFleetCard(
                    name = "atlas-prod-01",
                    ipAndOs = "10.24.1.10 · Linux",
                    metricSummary = "CPU 42% · RAM 61%",
                    statusText = "Online",
                    statusVariant = BadgeVariant.SUCCESS,
                    osIcon = { Text("🐧") },
                    isSelected = true,
                    onClick = {}
                )

                ServerFleetCard(
                    name = "atlas-db-01",
                    ipAndOs = "10.24.1.20 · Linux",
                    metricSummary = "CPU 94% · Above threshold",
                    statusText = "Critical",
                    statusVariant = BadgeVariant.ERROR,
                    osIcon = { Text("🐧") },
                    isAlertMetric = true,
                    onClick = {}
                )

                // 4. ПОЛЯ ВВОДА И 2FA
                SectionTitle("4. Поля ввода и двухфакторная защита")
                ServInputBox(
                    label = "Email",
                    value = "alex@northstack.io",
                    onValueChange = {}
                )
                ServInputBox(
                    label = "CPU threshold",
                    value = "85",
                    onValueChange = {},
                    trailingText = "% utilization"
                )
                OtpCodeInput(
                    code = "84219",
                    onCodeChange = {}
                )

                // 5. ТЕЛЕМЕТРИЯ, КНОПКИ ПИТАНИЯ И ИНЦИДЕНТЫ
                SectionTitle("5. Ресурсы, управление питанием и инциденты")
                ResourceProgressRow(
                    label = "CPU",
                    percentageText = "42%",
                    detailText = "8 vCPU",
                    progress = 0.42f
                )
                ResourceProgressRow(
                    label = "RAM",
                    percentageText = "61%",
                    detailText = "9.8 / 16 GB",
                    progress = 0.61f
                )
                ServerPowerActions(
                    onRebootClick = {},
                    onPowerOffClick = {},
                    rebootIcon = { Text("↻", color = ServManagerTheme.colors.textBrand) },
                    powerOffIcon = { Text("⏻", color = ServManagerTheme.colors.textError) }
                )
                IncidentHistoryRow(
                    title = "CPU threshold exceeded",
                    timestampAndDuration = "27 Oct, 08:12 UTC · 3 min",
                    resolutionText = "Resolved · Peak 87%",
                    variant = BadgeVariant.WARNING,
                    icon = { tint -> Text("⚠", color = tint) }
                )

                // 6. ТЕРМИНАЛ И ОЧЕРЕДЬ КОМАНД
                SectionTitle("6. Очередь команд и консоль")
                TerminalCommandCard(
                    timestampAndAuthor = "09:41:03 UTC · Alex",
                    command = "sudo systemctl reload nginx",
                    statusText = "Running",
                    statusVariant = BadgeVariant.INFO,
                    consoleOutput = "[09:41:03] Reloading nginx.service...\n[09:41:04] Waiting for worker response..."
                )
                TerminalCommandBar(
                    command = "sudo nginx -t",
                    onCommandChange = {},
                    onQueueClick = {}
                )

                // 7. СОСТОЯНИЯ ОШИБОК, КНОПКИ И НАВИГАЦИЯ
                SectionTitle("7. Баннеры ошибок, кнопки и навигация")
                ErrorBanner(
                    message = "Error 500: Failed to sync with Supabase",
                    icon = { Text("ⓘ", color = MaterialTheme.colorScheme.onPrimary) }
                )
                PrimaryPillButton(
                    text = "Save changes",
                    onClick = {}
                )
//                ServBottomNavBar(
//                    items = listOf(
//                        ServNavItem("Servers", selected = true, icon = { tint -> Text("☰", color = tint) }, onClick = {}),
//                        ServNavItem("Alerts", selected = false, icon = { tint -> Text("🔔", color = tint) }, onClick = {}),
//                        ServNavItem("Settings", selected = false, icon = { tint -> Text("⚙", color = tint) }, onClick = {})
//                    )
//                )
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
        color = ServManagerTheme.colors.textBrand
    )
}