package com.example.ui.nasabah

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.LoadingState
import com.example.ui.components.ModernOutlinedTextField
import com.example.ui.components.ModernScreenBackground
import com.example.ui.components.ModernTopAppBar
import com.example.ui.theme.*
import com.example.viewmodel.ClaimFormViewModel
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClaimFormScreen(
    userId: String,
    userName: String,
    viewModel: ClaimFormViewModel,
    onBack: () -> Unit,
    onNavigateToUpload: (String) -> Unit
) {
    var policyNumber by remember { mutableStateOf("") }
    var claimType by remember { mutableStateOf("Kesehatan") }
    var incidentLocation by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var estimatedAmount by remember { mutableStateOf("") }
    var bankAccountInfo by remember { mutableStateOf("") }

    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    val createdClaimId by viewModel.createdClaimId.collectAsStateWithLifecycle()

    LaunchedEffect(createdClaimId) {
        createdClaimId?.let {
            onNavigateToUpload(it)
        }
    }

    if (isLoading) {
        LoadingState()
        return
    }

    Scaffold(
        containerColor = BackgroundLight,
        topBar = {
            ModernTopAppBar(
                title = "Pengajuan Klaim Baru",
                subtitle = "Lengkapi data sebelum unggah dokumen",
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
                    Text(
                        text = "Data Klaim",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextDark
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Isi detail kejadian dan estimasi nilai klaim dengan lengkap.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextLight
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    if (error != null) {
                        Surface(
                            color = StatusDitolakBg,
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(
                                text = error!!,
                                modifier = Modifier.padding(12.dp),
                                color = StatusDitolakText,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                    }

                    ModernOutlinedTextField(
                        value = policyNumber,
                        onValueChange = { policyNumber = it },
                        label = "Nomor Polis",
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = "Jenis Klaim",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf("Kesehatan", "Jiwa", "Kendaraan").forEach { type ->
                            FilterChip(
                                selected = claimType == type,
                                onClick = { claimType = type },
                                label = {
                                    Text(
                                        text = type,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                },
                                shape = RoundedCornerShape(50),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PrimaryBlue,
                                    selectedLabelColor = Color.White,
                                    containerColor = SurfaceBright,
                                    labelColor = TextDark
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = claimType == type,
                                    borderColor = BorderSoft,
                                    selectedBorderColor = PrimaryBlue
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    ModernOutlinedTextField(
                        value = incidentLocation,
                        onValueChange = { incidentLocation = it },
                        label = "Lokasi Kejadian",
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    ModernOutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = "Deskripsi Kejadian (Min 20 Karakter)",
                        minLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    ModernOutlinedTextField(
                        value = estimatedAmount,
                        onValueChange = { estimatedAmount = it },
                        label = "Estimasi Nilai Klaim (Rp)",
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    ModernOutlinedTextField(
                        value = bankAccountInfo,
                        onValueChange = { bankAccountInfo = it },
                        label = "Informasi Rekening Tujuan",
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            viewModel.submitClaim(
                                userId = userId,
                                userName = userName,
                                policyNumber = policyNumber,
                                claimType = claimType,
                                incidentDate = Date().time,
                                incidentLocation = incidentLocation,
                                description = description,
                                estimatedAmountStr = estimatedAmount,
                                bankAccountInfo = bankAccountInfo
                            )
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
                        Text(
                            text = "Lanjut Unggah Dokumen",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}}