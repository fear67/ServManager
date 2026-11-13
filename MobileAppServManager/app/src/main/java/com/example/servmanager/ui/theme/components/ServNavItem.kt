//package com.example.servmanager.ui.theme.components
//
//import androidx.compose.foundation.BorderStroke
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.shape.CircleShape
//import androidx.compose.material3.*
//import androidx.compose.runtime.Composable
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.unit.dp
//import com.example.servmanager.ui.theme.*
//
//data class ServNavItem(
//    val label: String,
//    val selected: Boolean,
//    val icon: @Composable (tint: Color) -> Unit,
//    val onClick: () -> Unit
//)
//@Composable
//fun ServBottomNavBar(
//    items: List,
//    modifier: Modifier = Modifier
//) {
//    Surface(
//        color = ServManagerTheme.colors.bgField,
//        border = BorderStroke(1.dp, ServManagerTheme.colors.borderCard),
//        modifier = modifier.fillMaxWidth()
//    ) {
//        Row(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(vertical = 8.dp, horizontal = 12.dp),
//            horizontalArrangement = Arrangement.SpaceAround,
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//            items.forEach { item ->
//                val tint = if (item.selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
//                Column(
//                    horizontalAlignment = Alignment.CenterHorizontally,
//                    modifier = Modifier.weight(1f)
//                ) {
//                    Surface(
//                        onClick = item.onClick,
//                        shape = CircleShape,
//                        color = if (item.selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f) else Color.Transparent,
//                        modifier = Modifier.size(width = 56.dp, height = 32.dp)
//                    ) {
//                        Box(contentAlignment = Alignment.Center) {
//                            item.icon(tint)
//                        }
//                    }
//                    Spacer(modifier = Modifier.height(4.dp))
//                    Text(
//                        text = item.label,
//                        style = MaterialTheme.typography.labelSmall.copy(
//                            fontWeight = if (item.selected) FontWeight.SemiBold else FontWeight.Normal
//                        ),
//                        color = tint
//                    )
//                }
//            }
//        }
//    }
//}