package com.example.ui.nasabah

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.DocumentPreviewCard
import com.example.ui.components.ModernScreenBackground
import com.example.ui.components.ModernSectionCard
import com.example.ui.components.ModernTopAppBar
import com.example.ui.theme.*
import com.example.utils.Base64FileHelper
import com.example.utils.FileSizeValidator
import com.example.utils.ImageCompressionHelper
import com.example.utils.MimeTypeValidator
import com.example.viewmodel.UploadDocumentViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadDocumentScreen(
    userId: String,
    viewModel: UploadDocumentViewModel,
    onBack: () -> Unit,
    onFinish: () -> Unit
) {
    val context = LocalContext.current
    val pendingDocuments by viewModel.pendingDocuments.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()
    val submitSuccess by viewModel.submitSuccess.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    // Saat semua dokumen berhasil dikirim ke Firestore → navigasi ke beranda
    LaunchedEffect(submitSuccess) {
        if (submitSuccess) {
            onFinish()
        }
    }

    // Tampilkan error dari ViewModel
    LaunchedEffect(error) {
        error?.let { msg ->
            snackbarHostState.showSnackbar(
                message = msg,
                duration = SnackbarDuration.Long
            )
            viewModel.clearError()
        }
    }

    // State untuk proses kompresi/baca file sebelum masuk antrian
    var isProcessing by remember { mutableStateOf(false) }

    var selectedDocType by remember { mutableStateOf("KTP/Identitas") }
    val docTypes = listOf(
        "KTP/Identitas",
        "Dokumen Polis",
        "Bukti Pendukung",
        "Foto Kerusakan",
        "Dokumen Medis",
        "Surat Kematian/Ahli Waris"
    )

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            val isImage = MimeTypeValidator.isImage(context, uri)
            val isPdf = MimeTypeValidator.isPdf(context, uri)

            when {
                isImage -> {
                    if (!FileSizeValidator.validateImageSize(context, uri)) {
                        // Tampilkan error via snackbar — gunakan coroutine scope dari LaunchedEffect
                        viewModel.clearError() // reset dulu
                        // Set error sementara agar LaunchedEffect(error) menampilkannya
                        // Kita gunakan pendekatan langsung dengan state lokal
                        isProcessing = false
                        return@rememberLauncherForActivityResult
                    }

                    isProcessing = true
                    val compressedBytes = ImageCompressionHelper.compressImageBeforeBase64(context, uri)
                    if (compressedBytes != null) {
                        val base64 = Base64FileHelper.convertBytesToBase64(compressedBytes)
                        val sizeKb = compressedBytes.size / 1024
                        viewModel.addPendingDocument(
                            documentType = selectedDocType,
                            fileName = "image_${System.currentTimeMillis()}.jpg",
                            mimeType = "image/jpeg",
                            base64Data = base64,
                            fileSizeKb = sizeKb
                        )
                    }
                    isProcessing = false
                }

                isPdf -> {
                    if (!FileSizeValidator.validatePdfSize(context, uri)) {
                        isProcessing = false
                        return@rememberLauncherForActivityResult
                    }

                    isProcessing = true
                    val inputStream = context.contentResolver.openInputStream(uri)
                    val bytes = inputStream?.readBytes()
                    inputStream?.close()
                    if (bytes != null) {
                        val base64 = Base64FileHelper.convertBytesToBase64(bytes)
                        val sizeKb = bytes.size / 1024
                        viewModel.addPendingDocument(
                            documentType = selectedDocType,
                            fileName = "document_${System.currentTimeMillis()}.pdf",
                            mimeType = "application/pdf",
                            base64Data = base64,
                            fileSizeKb = sizeKb
                        )
                    }
                    isProcessing = false
                }

                else -> {
                    // Format tidak didukung — tidak ada aksi
                }
            }
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    shape = RoundedCornerShape(16.dp),
                    containerColor = StatusDitolakText,
                    contentColor = Color.White
                )
            }
        },
        containerColor = BackgroundLight,
        topBar = {
            ModernTopAppBar(
                title = "Unggah Dokumen Klaim",
                subtitle = "Tambahkan bukti pendukung pengajuan",
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        ModernScreenBackground(modifier = Modifier.padding(padding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // --- Bagian Pilih Dokumen ---
                ModernSectionCard(
                    title = "Jenis Dokumen",
                    subtitle = "Pilih kategori dokumen sebelum memilih file"
                ) {
                    var expanded by remember { mutableStateOf(false) }

                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = it }
                    ) {
                        OutlinedTextField(
                            value = selectedDocType,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Jenis dokumen") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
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
                            docTypes.forEach { selectionOption ->
                                DropdownMenuItem(
                                    text = { Text(selectionOption) },
                                    onClick = {
                                        selectedDocType = selectionOption
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { launcher.launch("image/*") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                            enabled = !isProcessing && !isSubmitting
                        ) {
                            Text("Pilih Gambar", fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { launcher.launch("application/pdf") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AccentOrange),
                            enabled = !isProcessing && !isSubmitting
                        ) {
                            Text("Pilih PDF", fontWeight = FontWeight.Bold)
                        }
                    }

                    // Indikator saat memproses file (kompresi / baca byte)
                    if (isProcessing) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = PrimaryBlue.copy(alpha = 0.08f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = PrimaryBlue,
                                    strokeWidth = 2.dp
                                )
                                Text(
                                    text = "Memproses file...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PrimaryBlue,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // --- Header Daftar Dokumen ---
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Dokumen yang Dipilih",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextDark
                    )
                    if (pendingDocuments.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = PrimaryBlue
                        ) {
                            Text(
                                text = "${pendingDocuments.size}",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Keterangan bahwa dokumen belum dikirim
                if (pendingDocuments.isNotEmpty()) {
                    Text(
                        text = "Dokumen di bawah belum dikirim. Tekan \"Kirim Pengajuan Klaim\" untuk mengunggah semuanya.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextLight
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // --- Daftar Dokumen ---
                if (pendingDocuments.isEmpty()) {
                    ModernSectionCard(
                        title = "Belum ada dokumen dipilih",
                        subtitle = "Pilih gambar atau PDF untuk melengkapi klaim."
                    ) {
                        Text(
                            text = "Pastikan file jelas dan sesuai kategori dokumen.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextLight
                        )
                    }
                } else {
                    LazyColumn(modifier = Modifier.weight(1f)) {
                        items(pendingDocuments, key = { it.id }) { doc ->
                            DocumentPreviewCard(
                                documentType = doc.documentType,
                                fileName = doc.fileName,
                                fileSizeKb = doc.fileSizeKb,
                                verificationStatus = "Belum Dikirim",
                                note = null,
                                mimeType = doc.mimeType,
                                base64Data = doc.base64Data,
                                onDelete = {
                                    viewModel.removePendingDocument(doc.id)
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // --- Indikator Uploading ke Firestore ---
                if (isSubmitting) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = PrimaryBlue.copy(alpha = 0.08f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = PrimaryBlue,
                                strokeWidth = 2.dp
                            )
                            Text(
                                text = "Mengirim ${pendingDocuments.size} dokumen ke server...",
                                style = MaterialTheme.typography.bodySmall,
                                color = PrimaryBlue,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // --- Tombol Kirim Pengajuan Klaim ---
                Button(
                    onClick = { viewModel.submitAll(userId) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    enabled = pendingDocuments.isNotEmpty() && !isSubmitting && !isProcessing,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryBlue,
                        contentColor = Color.White,
                        disabledContainerColor = BorderSoft,
                        disabledContentColor = TextLight
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Mengirim...", fontWeight = FontWeight.Bold)
                    } else {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Kirim Pengajuan Klaim", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
