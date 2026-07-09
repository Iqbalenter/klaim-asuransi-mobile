package com.example.ui.nasabah

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.ModernKeyValueRow
import com.example.ui.components.ModernScreenBackground
import com.example.ui.components.ModernSectionCard
import com.example.ui.components.ModernTopAppBar
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TentangAplikasiScreen() {
    Scaffold(
        containerColor = BackgroundLight,
        topBar = {
            ModernTopAppBar(
                title = "Tentang Aplikasi",
                subtitle = "Informasi sistem klaim asuransi"
            )
        }
    ) { padding ->
        ModernScreenBackground(modifier = Modifier.padding(padding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ModernSectionCard(
                    title = "Klaim Asuransi Mobile",
                    subtitle = "Aplikasi pengelolaan klaim berbasis mobile"
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFFE0F2FE),
                            shadowElevation = 8.dp
                        ) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = null,
                                tint = PrimaryBlue,
                                modifier = Modifier
                                    .padding(18.dp)
                                    .size(42.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Aplikasi ini dirancang untuk membantu proses pengelolaan klaim asuransi pada PT. Bank Mandiri Tunas Finance. Nasabah dapat mengajukan klaim, mengunggah dokumen, dan memantau status. Petugas dapat memverifikasi klaim serta membuat laporan ringkas.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextLight
                    )
                }

                ModernSectionCard(
                    title = "Identitas Penelitian",
                    subtitle = "Data singkat aplikasi dan penulis"
                ) {
                    ModernKeyValueRow(
                        label = "Judul Skripsi",
                        value = "Perancangan Sistem Informasi Pengelolaan Klaim Asuransi Berbasis Mobile"
                    )
                    ModernKeyValueRow(label = "Nama Penulis", value = "Ade Rahmayani")
                    ModernKeyValueRow(label = "Program Studi", value = "Rekayasa Perangkat Lunak")
                }

                ModernSectionCard(
                    title = "Fitur Utama",
                    subtitle = "Alur yang didukung aplikasi"
                ) {
                    AboutFeatureRow(
                        icon = Icons.Default.Person,
                        title = "Nasabah",
                        description = "Pengajuan klaim, upload dokumen, riwayat klaim, dan notifikasi status."
                    )
                    AboutFeatureRow(
                        icon = Icons.Default.Info,
                        title = "Petugas",
                        description = "Verifikasi data klaim, pemeriksaan dokumen, update status, dan laporan ringkas."
                    )
                }

                ModernSectionCard(
                    title = "Teknologi yang Digunakan"
                ) {
                    AboutFeatureRow(
                        icon = Icons.Default.Code,
                        title = "Stack Aplikasi",
                        description = "Kotlin, Jetpack Compose, MVVM Architecture, Firebase Authentication, dan Cloud Firestore."
                    )
                }
            }
        }
    }
}

@Composable
private fun AboutFeatureRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            shape = CircleShape,
            color = Color(0xFFE0F2FE)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = PrimaryBlue,
                modifier = Modifier
                    .padding(10.dp)
                    .size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = TextDark
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = TextLight
            )
        }
    }
}
