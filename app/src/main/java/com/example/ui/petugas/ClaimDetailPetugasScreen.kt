package com.example.ui.petugas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.DocumentPreviewCard
import com.example.ui.components.ModernInfoPill
import com.example.ui.components.ModernKeyValueRow
import com.example.ui.components.ModernOutlinedTextField
import com.example.ui.components.ModernScreenBackground
import com.example.ui.components.ModernSectionCard
import com.example.ui.components.ModernTopAppBar
import com.example.ui.components.StatusChip
import com.example.ui.components.TimelineItem
import com.example.ui.theme.*
import com.example.viewmodel.ClaimDetailViewModel
import com.example.viewmodel.ClaimVerificationViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClaimDetailPetugasScreen(
    detailViewModel: ClaimDetailViewModel,
    verificationViewModel: ClaimVerificationViewModel,
    officerId: String,
    officerName: String,
    onBack: () -> Unit
) {
    val claim by detailViewModel.claim.collectAsStateWithLifecycle()
    val documents by detailViewModel.documents.collectAsStateWithLifecycle()
    val history by detailViewModel.history.collectAsStateWithLifecycle()

    var showDocDialog by remember { mutableStateOf(false) }
    var selectedDocId by remember { mutableStateOf("") }
    var docNote by remember { mutableStateOf("") }

    var showStatusDialog by remember { mutableStateOf(false) }
    var newStatus by remember { mutableStateOf("") }
    var officerNote by remember { mutableStateOf("") }

    Scaffold(
        containerColor = BackgroundLight,
        topBar = {
            ModernTopAppBar(
                title = "Verifikasi Klaim",
                subtitle = "Detail data dan dokumen nasabah",
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        ModernScreenBackground(modifier = Modifier.padding(padding)) {
            if (claim == null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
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
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ModernSectionCard(
                    title = currentClaim.claimNumber,
                    subtitle = currentClaim.claimType
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusChip(status = currentClaim.status)
                        ModernInfoPill(
                            text = format.format(currentClaim.estimatedAmount),
                            color = PrimaryBlue
                        )
                    }
                }

                ModernSectionCard(
                    title = "Data Nasabah & Klaim",
                    subtitle = "Pastikan data berikut sesuai dengan dokumen pendukung"
                ) {
                    ModernKeyValueRow("Nasabah", currentClaim.userName)
                    ModernKeyValueRow("Nomor Polis", currentClaim.policyNumber)
                    ModernKeyValueRow("Jenis Klaim", currentClaim.claimType)
                    ModernKeyValueRow(
                        "Tanggal Kejadian",
                        dateFormat.format(Date(currentClaim.incidentDate))
                    )
                    ModernKeyValueRow("Lokasi", currentClaim.incidentLocation)
                    ModernKeyValueRow("Rekening Tujuan", currentClaim.bankAccountInfo)
                    ModernKeyValueRow(
                        "Estimasi Nilai",
                        format.format(currentClaim.estimatedAmount),
                        valueColor = PrimaryBlue
                    )
                }

                ModernSectionCard(title = "Deskripsi Kejadian") {
                    Text(
                        text = currentClaim.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextDark
                    )
                }

                ModernSectionCard(
                    title = "Dokumen Pendukung",
                    subtitle = "Buka dokumen untuk menandai valid atau tidak valid"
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
                                base64Data = doc.base64Data,
                                onClick = {
                                    selectedDocId = doc.documentId
                                    docNote = doc.note ?: ""
                                    showDocDialog = true
                                }
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        newStatus = currentClaim.status
                        officerNote = ""
                        showStatusDialog = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryBlue,
                        contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
                ) {
                    Text("Ubah Status Klaim", fontWeight = FontWeight.Bold)
                }

                ModernSectionCard(title = "Riwayat Status Klaim") {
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
            }

            if (showDocDialog) {
                AlertDialog(
                    onDismissRequest = { showDocDialog = false },
                    shape = RoundedCornerShape(28.dp),
                    containerColor = Color.White,
                    title = {
                        Text(
                            text = "Verifikasi Dokumen",
                            fontWeight = FontWeight.ExtraBold,
                            color = TextDark
                        )
                    },
                    text = {
                        Column {
                            Text(
                                text = "Beri catatan dokumen bila diperlukan.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextLight
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            ModernOutlinedTextField(
                                value = docNote,
                                onValueChange = { docNote = it },
                                label = "Catatan dokumen",
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 3,
                                singleLine = false
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                verificationViewModel.updateDocumentStatus(selectedDocId, "Valid", docNote)
                                showDocDialog = false
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = StatusDisetujuiText)
                        ) {
                            Text("Tandai Valid")
                        }
                    },
                    dismissButton = {
                        Button(
                            onClick = {
                                verificationViewModel.updateDocumentStatus(selectedDocId, "Tidak Valid", docNote)
                                showDocDialog = false
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = StatusDitolakText)
                        ) {
                            Text("Tidak Valid")
                        }
                    }
                )
            }

            if (showStatusDialog) {
                val statuses = listOf(
                    "Diajukan",
                    "Dalam Verifikasi",
                    "Butuh Perbaikan",
                    "Disetujui",
                    "Ditolak",
                    "Dibayarkan",
                    "Selesai"
                )

                AlertDialog(
                    onDismissRequest = { showStatusDialog = false },
                    shape = RoundedCornerShape(28.dp),
                    containerColor = Color.White,
                    title = {
                        Text(
                            text = "Ubah Status Klaim",
                            fontWeight = FontWeight.ExtraBold,
                            color = TextDark
                        )
                    },
                    text = {
                        Column {
                            var expanded by remember { mutableStateOf(false) }

                            ExposedDropdownMenuBox(
                                expanded = expanded,
                                onExpandedChange = { expanded = it }
                            ) {
                                OutlinedTextField(
                                    value = newStatus,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Status klaim") },
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                                    },
                                    shape = RoundedCornerShape(18.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = TextDark,
                                        unfocusedTextColor = TextDark,
                                        focusedBorderColor = PrimaryBlue,
                                        unfocusedBorderColor = BorderSoft,
                                        focusedContainerColor = SurfaceBright,
                                        unfocusedContainerColor = SurfaceBright,
                                        focusedLabelColor = PrimaryBlue,
                                        unfocusedLabelColor = TextLight
                                    ),
                                    modifier = Modifier
                                        .menuAnchor()
                                        .fillMaxWidth()
                                )
                                ExposedDropdownMenu(
                                    expanded = expanded,
                                    onDismissRequest = { expanded = false }
                                ) {
                                    statuses.forEach { selectionOption ->
                                        DropdownMenuItem(
                                            text = { Text(selectionOption) },
                                            onClick = {
                                                newStatus = selectionOption
                                                expanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            ModernOutlinedTextField(
                                value = officerNote,
                                onValueChange = { officerNote = it },
                                label = "Catatan petugas",
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 3,
                                singleLine = false
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                verificationViewModel.updateClaimStatus(
                                    claimId = currentClaim.claimId,
                                    userId = currentClaim.userId,
                                    newStatus = newStatus,
                                    officerId = officerId,
                                    officerName = officerName,
                                    officerNote = officerNote
                                )
                                showStatusDialog = false
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                        ) {
                            Text("Simpan")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showStatusDialog = false }) {
                            Text("Batal", color = TextLight)
                        }
                    }
                )
            }
        }
    }
}
