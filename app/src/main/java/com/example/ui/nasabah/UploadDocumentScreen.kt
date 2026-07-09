package com.example.ui.nasabah

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.DocumentPreviewCard
import com.example.ui.components.LoadingState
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
    val documents by viewModel.documents.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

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

            if (isImage) {
                if (!FileSizeValidator.validateImageSize(context, uri)) {
                    Toast.makeText(context, "Ukuran dokumen terlalu besar. Silakan kompres atau pilih gambar lain.", Toast.LENGTH_LONG).show()
                    return@rememberLauncherForActivityResult
                }

                val compressedBytes = ImageCompressionHelper.compressImageBeforeBase64(context, uri)
                if (compressedBytes != null) {
                    val base64 = Base64FileHelper.convertBytesToBase64(compressedBytes)
                    val sizeKb = compressedBytes.size / 1024

                    viewModel.uploadDocument(
                        userId = userId,
                        documentType = selectedDocType,
                        fileName = "image_${System.currentTimeMillis()}.jpg",
                        mimeType = "image/jpeg",
                        base64Data = base64,
                        fileSizeKb = sizeKb
                    )
                }
            } else if (isPdf) {
                if (!FileSizeValidator.validatePdfSize(context, uri)) {
                    Toast.makeText(context, "Ukuran PDF terlalu besar. Silakan kompres file terlebih dahulu.", Toast.LENGTH_LONG).show()
                    return@rememberLauncherForActivityResult
                }

                val inputStream = context.contentResolver.openInputStream(uri)
                val bytes = inputStream?.readBytes()
                inputStream?.close()
                if (bytes != null) {
                    val base64 = Base64FileHelper.convertBytesToBase64(bytes)
                    val sizeKb = bytes.size / 1024
                    viewModel.uploadDocument(
                        userId = userId,
                        documentType = selectedDocType,
                        fileName = "document_${System.currentTimeMillis()}.pdf",
                        mimeType = "application/pdf",
                        base64Data = base64,
                        fileSizeKb = sizeKb
                    )
                }
            } else {
                Toast.makeText(context, "Format file tidak didukung", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Scaffold(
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
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                        ) {
                            Text("Pilih Gambar", fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { launcher.launch("application/pdf") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AccentOrange)
                        ) {
                            Text("Pilih PDF", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Dokumen yang Diunggah",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextDark
                )

                Spacer(modifier = Modifier.height(8.dp))

                if (isLoading) {
                    LoadingState()
                } else if (documents.isEmpty()) {
                    ModernSectionCard(
                        title = "Belum ada dokumen",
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
                        items(documents) { doc ->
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
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onFinish,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    enabled = documents.isNotEmpty(),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryBlue,
                        contentColor = Color.White,
                        disabledContainerColor = BorderSoft,
                        disabledContentColor = TextLight
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
                ) {
                    Text("Kirim Pengajuan Klaim", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
