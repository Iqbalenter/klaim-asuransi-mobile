package com.example.ui.petugas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.ClaimCard
import com.example.ui.components.ModernOutlinedTextField
import com.example.ui.components.ModernScreenBackground
import com.example.ui.components.ModernSectionCard
import com.example.ui.components.ModernTopAppBar
import com.example.ui.theme.*
import com.example.viewmodel.PetugasDashboardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KlaimMasukScreen(
    viewModel: PetugasDashboardViewModel,
    onNavigateToDetail: (String) -> Unit
) {
    val claims by viewModel.claims.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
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
                title = "Daftar Klaim Masuk",
                subtitle = "Cari, filter, dan verifikasi klaim"
            )
        }
    ) { padding ->
        ModernScreenBackground(modifier = Modifier.padding(padding)) {
            Column(modifier = Modifier.fillMaxSize()) {
                ModernSectionCard(
                    title = "Pencarian Klaim",
                    subtitle = "Gunakan nomor klaim atau nama nasabah",
                    modifier = Modifier.padding(16.dp)
                ) {
                    ModernOutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.search(it) },
                        label = "Cari Nomor Klaim atau Nama",
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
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
                                containerColor = Color.White.copy(alpha = 0.94f),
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

                Spacer(modifier = Modifier.height(8.dp))

                if (claims.isEmpty()) {
                    ModernSectionCard(
                        title = "Tidak ada klaim",
                        subtitle = "Tidak ada data yang cocok dengan pencarian atau filter saat ini.",
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Coba gunakan filter \"Semua\" atau kata kunci lain.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextLight
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(claims) { claim ->
                            ClaimCard(
                                claimNumber = claim.claimNumber,
                                claimType = claim.claimType,
                                userName = claim.userName,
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
