package com.example.ui.nasabah

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.ClaimCard
import com.example.ui.components.ModernRoleHeroCard
import com.example.ui.components.ModernScreenBackground
import com.example.ui.components.ModernSectionCard
import com.example.ui.components.ModernTopAppBar
import com.example.ui.components.StatBoxItem
import com.example.ui.theme.*
import com.example.viewmodel.NasabahDashboardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardNasabah(
    userName: String,
    viewModel: NasabahDashboardViewModel,
    onNavigateToForm: () -> Unit,
    onNavigateToDetail: (String) -> Unit,
    onNavigateToHistory: () -> Unit = {}
) {
    val recentClaims by viewModel.recentClaims.collectAsStateWithLifecycle()
    val stats by viewModel.stats.collectAsStateWithLifecycle()

    val total = stats.values.sum()
    val proses = (stats["Dalam Verifikasi"] ?: 0) +
            (stats["Butuh Perbaikan"] ?: 0) +
            (stats["Diajukan"] ?: 0)
    val selesai = (stats["Selesai"] ?: 0) +
            (stats["Dibayarkan"] ?: 0) +
            (stats["Disetujui"] ?: 0)
    val ditolak = stats["Ditolak"] ?: 0

    Scaffold(
        containerColor = BackgroundLight,
        topBar = {
            ModernTopAppBar(
                title = "Klaim Mobile",
                subtitle = "Mandiri Tunas Finance"
            )
        }
    ) { padding ->
        ModernScreenBackground(
            modifier = Modifier.padding(padding)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    ModernRoleHeroCard(
                        greeting = "Selamat datang,",
                        name = userName,
                        roleLabel = "NASABAH",
                        roleColor = PrimaryBlue
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatBoxItem(
                                "TOTAL",
                                total,
                                StatusDiajukanBg,
                                PrimaryBlue,
                                Color(0xFFBFDBFE),
                                Modifier.weight(1f)
                            )
                            StatBoxItem(
                                "PROSES",
                                proses,
                                StatusPerbaikanBg,
                                StatusPerbaikanText,
                                Color(0xFFFFEDD5),
                                Modifier.weight(1f)
                            )
                            StatBoxItem(
                                "SELESAI",
                                selesai,
                                StatusDisetujuiBg,
                                StatusDisetujuiText,
                                Color(0xFFBBF7D0),
                                Modifier.weight(1f)
                            )
                            StatBoxItem(
                                "DITOLAK",
                                ditolak,
                                StatusDitolakBg,
                                StatusDitolakText,
                                Color(0xFFFFCDD5),
                                Modifier.weight(1f)
                            )
                        }
                    }
                }

                item {
                    Button(
                        onClick = onNavigateToForm,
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
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Ajukan Klaim Baru", fontWeight = FontWeight.Bold)
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Klaim Terakhir",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextDark
                        )
                        TextButton(
                            onClick = onNavigateToHistory,
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                        ) {
                            Text(
                                text = "Lihat semua",
                                fontWeight = FontWeight.Bold,
                                color = PrimaryBlue
                            )
                        }
                    }
                }

                if (recentClaims.isEmpty()) {
                    item {
                        ModernSectionCard(
                            title = "Belum ada klaim",
                            subtitle = "Mulai ajukan klaim pertama agar status dan progresnya bisa kamu pantau di sini."
                        ) {
                            Text(
                                text = "Tekan tombol \"Ajukan Klaim Baru\" untuk memulai.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextLight
                            )
                        }
                    }
                } else {
                    items(recentClaims) { claim ->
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
