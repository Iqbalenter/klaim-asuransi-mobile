package com.example.ui.nasabah

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.DocumentPreviewCard
import com.example.ui.components.ModernScreenBackground
import com.example.ui.components.ModernTopAppBar
import com.example.ui.components.StatusChip
import com.example.ui.components.TimelineItem
import com.example.ui.theme.*
import com.example.viewmodel.ClaimDetailViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClaimDetailScreen(
    viewModel: ClaimDetailViewModel,
    onBack: () -> Unit,
    onNavigateToUpload: (String) -> Unit
) {
    val claim by viewModel.claim.collectAsStateWithLifecycle()
    val documents by viewModel.documents.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = BackgroundLight,
        topBar = {
            ModernTopAppBar(
                title = "Detail Klaim",
                subtitle = "Informasi lengkap pengajuan",
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                }
            )
        }
    ) { padding ->
        ModernScreenBackground(modifier = Modifier.padding(padding)) {
            if (claim == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = PrimaryBlue)
            }
                return@ModernScreenBackground
            }

        val currentClaim = claim!!
        val format = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = currentClaim.claimNumber,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextDark
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = currentClaim.claimType,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextLight
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        StatusChip(status = currentClaim.status)
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xFFEFF6FF)
                    ) {
                        Text(
                            text = format.format(currentClaim.estimatedAmount),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = PrimaryBlue
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            InfoSectionCard(
                title = "Informasi Umum"
            ) {
                DetailInfoRow("Nasabah", currentClaim.userName)
                DetailInfoRow("Nomor Polis", currentClaim.policyNumber)
                DetailInfoRow("Jenis Klaim", currentClaim.claimType)
                DetailInfoRow(
                    "Tanggal Kejadian",
                    dateFormat.format(Date(currentClaim.incidentDate))
                )
                DetailInfoRow("Lokasi", currentClaim.incidentLocation)
                DetailInfoRow("Estimasi Nilai", format.format(currentClaim.estimatedAmount))
            }

            Spacer(modifier = Modifier.height(16.dp))

            InfoSectionCard(
                title = "Deskripsi Kejadian"
            ) {
                Text(
                    text = currentClaim.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextDark,
                    lineHeight = MaterialTheme.typography.bodyMedium.lineHeight
                )
            }

            if (!currentClaim.officerNote.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = StatusDitolakBg),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp)
                    ) {
                        Text(
                            text = "Catatan Petugas",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = StatusDitolakText
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = currentClaim.officerNote ?: "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = StatusDitolakText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            InfoSectionCard(
                title = "Dokumen Pendukung"
            ) {
                if (documents.isEmpty()) {
                    Text(
                        text = "Belum ada dokumen pendukung.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextLight
                    )
                } else {
                    documents.forEach { doc ->
                        DocumentPreviewCard(
                            documentType = doc.documentType,
                            fileName = doc.fileName,
                            fileSizeKb = doc.fileSizeKb,
                            verificationStatus = doc.verificationStatus,
                            note = doc.note,
                            mimeType = doc.fileMimeType,
                            base64Data = doc.base64Data
                        )
                    }
                }

                if (currentClaim.status == "Butuh Perbaikan") {
                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { onNavigateToUpload(currentClaim.claimId) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentOrange,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = "Unggah Ulang Dokumen",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            InfoSectionCard(
                title = "Riwayat Status Klaim"
            ) {
                if (history.isEmpty()) {
                    Text(
                        text = "Belum ada riwayat status.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextLight
                    )
                } else {
                    history.forEachIndexed { index, h ->
                        TimelineItem(
                            status = h.status,
                            note = h.note,
                            changedByName = h.changedByName,
                            changedByRole = h.changedByRole,
                            date = h.createdAt,
                            isLast = index == history.size - 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
}

@Composable
private fun InfoSectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = TextDark
            )

            Spacer(modifier = Modifier.height(12.dp))

            content()
        }
    }
}

@Composable
private fun DetailInfoRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodySmall,
            color = TextLight,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = value,
            modifier = Modifier.weight(1.35f),
            style = MaterialTheme.typography.bodySmall,
            color = TextDark,
            fontWeight = FontWeight.SemiBold
        )
    }
}