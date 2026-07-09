package com.example.ui.nasabah

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.EmptyState
import com.example.ui.components.ModernInfoPill
import com.example.ui.components.ModernScreenBackground
import com.example.ui.components.ModernTopAppBar
import com.example.ui.theme.*
import com.example.viewmodel.NotificationViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationScreen(
    viewModel: NotificationViewModel
) {
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = BackgroundLight,
        topBar = {
            ModernTopAppBar(
                title = "Notifikasi",
                subtitle = "Update status klaim kamu"
            )
        }
    ) { padding ->
        ModernScreenBackground(modifier = Modifier.padding(padding)) {
            if (notifications.isEmpty()) {
                EmptyState("Belum ada notifikasi.")
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(notifications) { notif ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(
                                    elevation = if (notif.isRead) 6.dp else 12.dp,
                                    shape = RoundedCornerShape(24.dp),
                                    ambientColor = PrimaryBlue.copy(alpha = if (notif.isRead) 0.05f else 0.12f),
                                    spotColor = PrimaryBlue.copy(alpha = if (notif.isRead) 0.06f else 0.14f)
                                )
                                .clickable {
                                    if (!notif.isRead) viewModel.markAsRead(notif.notificationId)
                                },
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (notif.isRead) Color.White.copy(alpha = 0.92f) else Color.White
                            ),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (notif.isRead) BorderSoft else PrimaryBlue.copy(alpha = 0.20f)
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (notif.isRead) SurfaceBright else Color(0xFFE0F2FE)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Notifications,
                                        contentDescription = null,
                                        tint = if (notif.isRead) TextLight else PrimaryBlue,
                                        modifier = Modifier
                                            .padding(10.dp)
                                            .size(22.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = notif.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = if (notif.isRead) FontWeight.Bold else FontWeight.ExtraBold,
                                            color = TextDark,
                                            modifier = Modifier.weight(1f)
                                        )

                                        Spacer(modifier = Modifier.width(8.dp))

                                        Text(
                                            text = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())
                                                .format(Date(notif.createdAt)),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextLight
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = notif.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextLight
                                    )

                                    if (!notif.isRead) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        ModernInfoPill(text = "Baru", color = PrimaryBlue)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
