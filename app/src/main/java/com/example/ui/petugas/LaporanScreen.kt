package com.example.ui.petugas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.ModernKeyValueRow
import com.example.ui.components.ModernScreenBackground
import com.example.ui.components.ModernSectionCard
import com.example.ui.components.ModernTopAppBar
import com.example.ui.theme.*
import com.example.viewmodel.ReportViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LaporanScreen(
    viewModel: ReportViewModel
) {
    val totalClaims by viewModel.totalClaims.collectAsStateWithLifecycle()
    val statusMap by viewModel.statusMap.collectAsStateWithLifecycle()
    val typeMap by viewModel.typeMap.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = BackgroundLight,
        topBar = {
            ModernTopAppBar(
                title = "Laporan Ringkas",
                subtitle = "Rekap klaim untuk petugas"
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
                    title = "Total Seluruh Klaim",
                    subtitle = "Akumulasi data klaim yang tercatat"
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFFE0F2FE),
                            shadowElevation = 8.dp
                        ) {
                            Icon(
                                imageVector = Icons.Default.Assessment,
                                contentDescription = null,
                                tint = PrimaryBlue,
                                modifier = Modifier
                                    .padding(16.dp)
                                    .size(34.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column {
                            Text(
                                text = "$totalClaims Klaim",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = PrimaryBlue
                            )
                            Text(
                                text = "Total klaim masuk",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextLight
                            )
                        }
                    }
                }

                ModernSectionCard(
                    title = "Berdasarkan Status",
                    subtitle = "Distribusi progres penanganan klaim"
                ) {
                    if (statusMap.isEmpty()) {
                        Text(
                            text = "Belum ada data status.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextLight
                        )
                    } else {
                        statusMap.forEach { (status, count) ->
                            ModernKeyValueRow(
                                label = status,
                                value = count.toString(),
                                valueColor = statusTextColor(status)
                            )
                        }
                    }
                }

                ModernSectionCard(
                    title = "Berdasarkan Jenis Klaim",
                    subtitle = "Ringkasan kategori klaim yang masuk"
                ) {
                    if (typeMap.isEmpty()) {
                        Text(
                            text = "Belum ada data jenis klaim.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextLight
                        )
                    } else {
                        typeMap.forEach { (type, count) ->
                            ModernKeyValueRow(
                                label = type,
                                value = count.toString(),
                                valueColor = PrimaryBlue
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun statusTextColor(status: String): Color {
    return when (status.lowercase()) {
        "diajukan" -> StatusDiajukanText
        "dalam verifikasi" -> StatusVerifikasiText
        "butuh perbaikan" -> StatusPerbaikanText
        "disetujui" -> StatusDisetujuiText
        "ditolak" -> StatusDitolakText
        "dibayarkan" -> StatusDibayarkanText
        "selesai" -> StatusSelesaiText
        else -> PrimaryBlue
    }
}
