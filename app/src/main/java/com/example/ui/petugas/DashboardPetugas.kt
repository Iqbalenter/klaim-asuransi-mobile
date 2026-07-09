package com.example.ui.petugas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.viewmodel.PetugasDashboardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardPetugas(
    userName: String,
    viewModel: PetugasDashboardViewModel,
    onNavigateToDetail: (String) -> Unit
) {
    val recentClaims by viewModel.claims.collectAsStateWithLifecycle()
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
                subtitle = "Dashboard Petugas"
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
                        greeting = "Halo petugas,",
                        name = userName,
                        roleLabel = "PETUGAS",
                        roleColor = AccentOrange
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatBoxItem(
                                "TOTAL",
                                total,
                                SurfaceBright,
                                TextDark,
                                BorderSoft,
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
                    Text(
                        text = "Semua Klaim Terbaru",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextDark
                    )
                }

                if (recentClaims.isEmpty()) {
                    item {
                        ModernSectionCard(
                            title = "Belum ada data klaim",
                            subtitle = "Klaim yang diajukan nasabah akan muncul di sini untuk ditinjau."
                        ) {
                            Text(
                                text = "Belum ada antrean yang perlu diproses.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextLight
                            )
                        }
                    }
                } else {
                    items(recentClaims.take(5)) { claim ->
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
