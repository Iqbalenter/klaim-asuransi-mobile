package com.example.ui.nasabah

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.ClaimCard
import com.example.ui.components.ModernScreenBackground
import com.example.ui.components.ModernSectionCard
import com.example.ui.components.ModernTopAppBar
import com.example.ui.theme.*
import com.example.viewmodel.ClaimHistoryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClaimHistoryScreen(
    viewModel: ClaimHistoryViewModel,
    onNavigateToDetail: (String) -> Unit,
    onBack: (() -> Unit)? = null
) {
    val claims by viewModel.claims.collectAsStateWithLifecycle()
    val currentFilter by viewModel.currentFilter.collectAsStateWithLifecycle()

    val filters = listOf(
        "Semua",
        "Diajukan",
        "Dalam Verifikasi",
        "Butuh Perbaikan",
        "Disetujui",
        "Ditolak",
        "Dibayarkan",
        "Selesai"
    )

    Scaffold(
        containerColor = BackgroundLight,
        topBar = {
            ModernTopAppBar(
                title = "Riwayat Klaim",
                subtitle = "Pantau semua pengajuan kamu",
                navigationIcon = if (onBack != null) {{
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                }} else null
            )
        }
    ) { padding ->
        ModernScreenBackground(modifier = Modifier.padding(padding)) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filters) { title ->
                    FilterChip(
                        selected = currentFilter == title,
                        onClick = { viewModel.applyFilter(title) },
                        label = {
                            Text(
                                text = title,
                                fontWeight = FontWeight.SemiBold
                            )
                        },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryBlue,
                            selectedLabelColor = Color.White,
                            containerColor = Color.White,
                            labelColor = TextDark
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = currentFilter == title,
                            borderColor = BorderSoft,
                            selectedBorderColor = PrimaryBlue
                        )
                    )
                }
            }

            if (claims.isEmpty()) {
                ModernSectionCard(
                    title = "Belum ada klaim",
                    subtitle = "Data riwayat akan muncul setelah kamu mengajukan klaim.",
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Mulai dari halaman Beranda untuk membuat pengajuan baru.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextLight
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        bottom = 20.dp
                    )
                ) {
                    items(claims) { claim ->
                        ClaimCard(
                            claimNumber = claim.claimNumber,
                            claimType = claim.claimType,
                            submitDate = claim.createdAt,
                            status = claim.status,
                            estimatedAmount = claim.estimatedAmount,
                            onClick = { onNavigateToDetail(claim.claimId) }
                        )
                    }
                }
            }
        }
    }
}
}
