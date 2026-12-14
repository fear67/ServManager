package com.example.servmanager.presentation.views

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.servmanager.domain.models.ServerGroup
import com.example.servmanager.presentation.viewmodels.AddResourceEffect
import com.example.servmanager.presentation.viewmodels.AddResourceIntent
import com.example.servmanager.presentation.viewmodels.AddResourceTab
import com.example.servmanager.presentation.viewmodels.AddResourceUiState
import com.example.servmanager.presentation.viewmodels.AddResourceViewModel
import com.example.servmanager.ui.theme.ServManagerTheme
import com.example.servmanager.ui.theme.components.DetailTopBar
import com.example.servmanager.ui.theme.components.ErrorBanner
import com.example.servmanager.ui.theme.components.PrimaryPillButton
import com.example.servmanager.ui.theme.components.ServInputBox

@Composable
fun AddServerRoute(
    onNavigateBack: () -> Unit,
    viewModel: AddResourceViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                AddResourceEffect.NavigateBack -> onNavigateBack()
            }
        }
    }

    AddServerScreen(
        state = state,
        onIntent = viewModel::onIntent
    )
}

@Composable
fun AddServerScreen(
    state: AddResourceUiState,
    onIntent: (AddResourceIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val isServerTab = state.selectedTab == AddResourceTab.SERVER
    val clipboard = androidx.compose.ui.platform.LocalClipboardManager.current
    val createdServer = state.createdServer

    if (createdServer != null) {
        val isWin = createdServer.OC_type.equals("Windows", ignoreCase = true)
        val installCommand = if (isWin) {
            "winget install -e --id Python.Python.3.12 --accept-package-agreements --accept-source-agreements; " +
                    "pip install requests psutil; " +
                    "python servmanager_agent.py --id ${createdServer.id} --token ${createdServer.Token}"
        } else {
            "sudo apt-get update && sudo apt-get install -y python3 python3-pip python3-venv && " +
                    "python3 -m venv /opt/servmanager-venv && " +
                    "/opt/servmanager-venv/bin/pip install requests psutil && " +
                    "nohup /opt/servmanager-venv/bin/python3 /opt/servmanager/servmanager_agent.py " +
                    "--id ${createdServer.id} --token ${createdServer.Token} > /var/log/servmanager.log 2>&1 &"
        }

        AlertDialog(
            onDismissRequest = {},
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "Server registered",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Run this command on '${createdServer.Name}' to connect the monitoring agent:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ServManagerTheme.colors.bgField,
                        border = BorderStroke(1.dp, ServManagerTheme.colors.borderCard),
                        modifier = Modifier.clickable {
                            clipboard.setText(androidx.compose.ui.text.AnnotatedString(installCommand))
                        }
                    ) {
                        Text(
                            text = installCommand,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { onIntent(AddResourceIntent.PairingDialogDoneClicked) }) {
                    Text("Done", color = ServManagerTheme.colors.textBrand, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                if (state.errorMessage != null) {
                    ErrorBanner(message = state.errorMessage)
                }
                DetailTopBar(
                    title = if (isServerTab) "Add server" else "Create group",
                    onBackClick = { onIntent(AddResourceIntent.BackClicked) },
                    onMenuClick = {}
                )
            }
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                PrimaryPillButton(
                    text = when {
                        state.isSubmitting -> "Saving..."
                        isServerTab -> "Register server"
                        else -> "Create group"
                    },
                    leadingIcon = Icons.Outlined.Add,
                    enabled = !state.isSubmitting,
                    onClick = { onIntent(AddResourceIntent.SubmitClicked) }
                )
            }
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Переключатель режима: New server / New group
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ServManagerTheme.colors.bgField,
                border = BorderStroke(1.dp, ServManagerTheme.colors.borderCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AddResourceTab.entries.forEach { tab ->
                        val selected = state.selectedTab == tab
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primary
                                    else Color.Transparent
                                )
                                .clickable { onIntent(AddResourceIntent.TabSelected(tab)) }
                        ) {
                            Text(
                                text = tab.title,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = if (selected) Color.White
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (isServerTab) {
                // --- ФОРМА ДОБАВЛЕНИЯ СЕРВЕРА ---
                Text(
                    text = "Server details",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )

                ServInputBox(
                    label = "Server name",
                    value = state.serverName,
                    onValueChange = { onIntent(AddResourceIntent.ServerNameChanged(it)) }
                )

                ServInputBox(
                    label = "IPv4 address",
                    value = state.serverIp,
                    onValueChange = { onIntent(AddResourceIntent.ServerIpChanged(it)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii)
                )

                Text(
                    text = "Operating system",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OsSelectCard(
                        title = "Linux",
                        icon = Icons.Outlined.Terminal,
                        selected = state.selectedOsType == "Linux",
                        onClick = { onIntent(AddResourceIntent.OsTypeSelected("Linux")) },
                        modifier = Modifier.weight(1f)
                    )
                    OsSelectCard(
                        title = "Windows",
                        icon = Icons.Outlined.Computer,
                        selected = state.selectedOsType == "Windows",
                        onClick = { onIntent(AddResourceIntent.OsTypeSelected("Windows")) },
                        modifier = Modifier.weight(1f)
                    )
                }

                ServInputBox(
                    label = "OS distribution / version (optional)",
                    value = state.serverOs,
                    onValueChange = { onIntent(AddResourceIntent.ServerOsChanged(it)) }
                )

                // Выбор группы для нового сервера
                if (state.availableGroups.isNotEmpty()) {
                    Text(
                        text = "Assign to group (optional)",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            SelectGroupChip(
                                title = "No group",
                                selected = state.selectedGroupId == null,
                                onClick = { onIntent(AddResourceIntent.GroupSelected(null)) }
                            )
                        }
                        items(state.availableGroups, key = { it.id }) { group ->
                            SelectGroupChip(
                                title = group.name,selected = state.selectedGroupId == group.id,
                                onClick = { onIntent(AddResourceIntent.GroupSelected(group.id)) }
                            )
                        }
                    }
                }
            } else {
// --- ФОРМА СОЗДАНИЯ ГРУППЫ ---
                Text(
                    text = "Group details",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                ServInputBox(
                    label = "Group name",
                    value = state.groupName,
                    onValueChange = { onIntent(AddResourceIntent.GroupNameChanged(it)) },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Folder,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                )
                Text(
                    text = "Groups help you organize servers by environment, region, or team.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
@Composable
private fun OsSelectCard(
    title: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.surface else ServManagerTheme.colors.bgField,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else ServManagerTheme.colors.borderCard
        ),
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (selected) ServManagerTheme.colors.textBrand else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                ),
                color = if (selected) ServManagerTheme.colors.textBrand else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
@Composable
private fun SelectGroupChip(
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.surface else ServManagerTheme.colors.bgField,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
            else ServManagerTheme.colors.borderCard
        ),
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = ServManagerTheme.colors.textBrand,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                ),
                color = if (selected) ServManagerTheme.colors.textBrand else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
@Preview(
    name = "AddServer - Light",
    uiMode = Configuration.UI_MODE_NIGHT_NO,
    showBackground = true,
    showSystemUi = true
)
@Preview(
    name = "AddServer - Dark",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun AddServerScreenPreview() {
    val sampleGroups = listOf(
        ServerGroup("g1", "", "Production", "u1"),
        ServerGroup("g2", "", "Staging", "u1")
    )
    ServManagerTheme(darkTheme = isSystemInDarkTheme()) {
        AddServerScreen(
            state = AddResourceUiState(
                selectedTab = AddResourceTab.SERVER,
                serverName = "atlas-worker-02",
                serverIp = "10.24.1.45",
                serverOs = "Ubuntu 24.04 LTS",
                selectedOsType = "Linux",
                availableGroups = sampleGroups,
                selectedGroupId = "g1"
            ),
            onIntent = {}
        )
    }
}