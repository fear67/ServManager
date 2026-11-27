package com.example.servmanager.presentation.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.servmanager.ui.theme.ServManagerTheme

data class NavItemData(
    val navItem: NavItem,
    val icon: ImageVector
)

object NavItems {
    val all = listOf(
        NavItemData(NavItem.Servers, Icons.Outlined.Dns),
        NavItemData(NavItem.Alerts, Icons.Outlined.Notifications),
        NavItemData(NavItem.Settings, Icons.Outlined.Settings)
    )
}

@Composable
fun BottomNavigationPanel(
    items: List<NavItemData>,
    selectedItem: NavItem,
    onItemSelected: (NavItem) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 36.dp, vertical = 14.dp)
            .height(64.dp),
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(
            containerColor = ServManagerTheme.colors.bgField.copy(alpha = 0.95f)
        ),
        border = BorderStroke(1.dp, ServManagerTheme.colors.borderCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { itemData ->
                ItemNav(
                    item = itemData.navItem,
                    selected = selectedItem == itemData.navItem,
                    onClick = { onItemSelected(itemData.navItem) },
                    icon = itemData.icon
                )
            }
        }
    }
}

@Composable
fun ItemNav(
    item: NavItem,
    selected: Boolean,
    onClick: () -> Unit,
    icon: ImageVector
) {
    val contentColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .width(76.dp)
            .height(48.dp)
            .clip(RoundedCornerShape(50))
            .background(
                if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                else androidx.compose.ui.graphics.Color.Transparent
            )
            .clickable(onClick = onClick)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = item.title,
            tint = contentColor,
            modifier = Modifier.size(26.dp)
        )
    }
}