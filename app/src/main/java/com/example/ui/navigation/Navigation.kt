package com.example.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.auth.LoginScreen
import com.example.ui.auth.RegisterScreen
import com.example.ui.nasabah.*
import com.example.ui.petugas.*
import com.example.ui.components.ModernBottomNavigationBar
import com.example.ui.components.ModernNavItem
import com.example.ui.theme.BackgroundLight
import com.example.utils.DependencyProvider
import com.example.viewmodel.*

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel(factory = ViewModelFactory.AuthViewModelFactory(DependencyProvider.authRepository))
    
    val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()

    // [FIX 1] Navigasi logout berbasis state — terpusat & aman
    // Dipicu hanya saat currentUser berubah ke null (logout)
    LaunchedEffect(currentUser) {
        if (currentUser == null) {
            val currentRoute = navController.currentBackStackEntry?.destination?.route
            if (currentRoute != null && currentRoute != "auth_route" && currentRoute != "register_screen") {
                navController.navigate("auth_route") {
                    popUpTo(0) { inclusive = true }
                }
            }
        }
    }

    NavHost(navController = navController, startDestination = "auth_route") {
        
        // Auth Route
        composable("auth_route") {
            val user = currentUser
            // [FIX 2] Gunakan LaunchedEffect — JANGAN navigate langsung saat komposisi
            // Navigate langsung di composable body menyebabkan rekomposisi berulang & lag
            LaunchedEffect(user) {
                if (user != null) {
                    val route = if (user.role == "nasabah") "nasabah_route" else "petugas_route"
                    navController.navigate(route) {
                        popUpTo("auth_route") { inclusive = true }
                    }
                }
            }
            // Tampilkan LoginScreen hanya saat belum login
            if (user == null) {
                LoginScreen(
                    viewModel = authViewModel,
                    onNavigateToRegister = { navController.navigate("register_screen") },
                    onLoginSuccess = { role ->
                        val route = if (role == "nasabah") "nasabah_route" else "petugas_route"
                        navController.navigate(route) {
                            popUpTo("auth_route") { inclusive = true }
                        }
                    }
                )
            }
        }
        
        composable("register_screen") {
            RegisterScreen(
                viewModel = authViewModel,
                onNavigateToLogin = { navController.popBackStack() },
                onRegisterSuccess = { role ->
                    val route = if (role == "nasabah") "nasabah_route" else "petugas_route"
                    navController.navigate(route) {
                        popUpTo("auth_route") { inclusive = true }
                    }
                }
            )
        }
        
        // Nasabah Route
        composable("nasabah_route") {
            NasabahMainScreen(authViewModel)
        }

        // Petugas Route
        composable("petugas_route") {
            PetugasMainScreen(authViewModel)
        }
    }
}

@Composable
fun NasabahMainScreen(authViewModel: AuthViewModel) {
    val navController = rememberNavController()
    val currentUserState by authViewModel.currentUser.collectAsStateWithLifecycle()

    // [FIX 3] Simpan user terakhir yang valid agar tidak berkedip saat logout
    // Saat currentUser jadi null (logout), layar terakhir tetap tampil sampai
    // animasi transisi ke login selesai — tidak ada flash layar kosong
    val stableUser = remember { mutableStateOf(currentUserState) }
    LaunchedEffect(currentUserState) {
        if (currentUserState != null) stableUser.value = currentUserState
    }
    val currentUser = stableUser.value ?: return
    
    val items = listOf(
        ModernNavItem("Beranda", Icons.Default.Home, "nasabah_home"),
        ModernNavItem("Riwayat", Icons.Default.List, "nasabah_history"),
        ModernNavItem("Notifikasi", Icons.Default.Notifications, "nasabah_notifications"),
        ModernNavItem("Profil", Icons.Default.Person, "nasabah_profile"),
        ModernNavItem("Tentang", Icons.Default.Info, "nasabah_about")
    )

    Scaffold(
        containerColor = BackgroundLight,
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route
            ModernBottomNavigationBar(
                items = items,
                currentRoute = currentRoute,
                onItemClick = { item ->
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    ) { innerPadding ->
        NavHost(navController = navController, startDestination = "nasabah_home", modifier = Modifier.padding(innerPadding)) {
            composable("nasabah_home") {
                val vm: NasabahDashboardViewModel = viewModel(factory = ViewModelFactory.NasabahDashboardViewModelFactory(DependencyProvider.claimRepository, currentUser.uid))
                DashboardNasabah(
                    userName = currentUser.fullName,
                    viewModel = vm,
                    onNavigateToForm = { navController.navigate("nasabah_form") },
                    onNavigateToDetail = { claimId -> navController.navigate("nasabah_detail/$claimId") },
                    onNavigateToHistory = { navController.navigate("nasabah_history_from_home") }
                )
            }
            composable("nasabah_form") {
                val vm: ClaimFormViewModel = viewModel(factory = ViewModelFactory.ClaimFormViewModelFactory(DependencyProvider.claimRepository))
                ClaimFormScreen(
                    userId = currentUser.uid,
                    userName = currentUser.fullName,
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onNavigateToUpload = { claimId -> navController.navigate("nasabah_upload/$claimId") }
                )
            }
            composable("nasabah_upload/{claimId}") { backStackEntry ->
                val claimId = backStackEntry.arguments?.getString("claimId") ?: ""
                val vm: UploadDocumentViewModel = viewModel(factory = ViewModelFactory.UploadDocumentViewModelFactory(DependencyProvider.documentRepository, claimId))
                UploadDocumentScreen(
                    userId = currentUser.uid,
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onFinish = { 
                        navController.navigate("nasabah_home") {
                            popUpTo("nasabah_home") { inclusive = true }
                        }
                    }
                )
            }
            composable("nasabah_history") {
                val vm: ClaimHistoryViewModel = viewModel(factory = ViewModelFactory.ClaimHistoryViewModelFactory(DependencyProvider.claimRepository, currentUser.uid))
                ClaimHistoryScreen(
                    viewModel = vm,
                    onNavigateToDetail = { claimId -> navController.navigate("nasabah_detail/$claimId") }
                )
            }
            // Route ini dipanggil dari tombol "Lihat Semua" di Beranda, sehingga memiliki tombol Back
            composable("nasabah_history_from_home") {
                val vm: ClaimHistoryViewModel = viewModel(factory = ViewModelFactory.ClaimHistoryViewModelFactory(DependencyProvider.claimRepository, currentUser.uid))
                ClaimHistoryScreen(
                    viewModel = vm,
                    onNavigateToDetail = { claimId -> navController.navigate("nasabah_detail/$claimId") },
                    onBack = { navController.popBackStack() }
                )
            }
            composable("nasabah_detail/{claimId}") { backStackEntry ->
                val claimId = backStackEntry.arguments?.getString("claimId") ?: ""
                val vm: ClaimDetailViewModel = viewModel(factory = ViewModelFactory.ClaimDetailViewModelFactory(DependencyProvider.claimRepository, DependencyProvider.documentRepository, claimId))
                ClaimDetailScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onNavigateToUpload = { id -> navController.navigate("nasabah_upload/$id") }
                )
            }
            composable("nasabah_notifications") {
                val vm: NotificationViewModel = viewModel(factory = ViewModelFactory.NotificationViewModelFactory(DependencyProvider.notificationRepository, currentUser.uid))
                NotificationScreen(viewModel = vm)
            }
            composable("nasabah_profile") {
                val vm: ProfileViewModel = viewModel(factory = ViewModelFactory.ProfileViewModelFactory(DependencyProvider.authRepository))
                ProfileScreen(
                    viewModel = vm
                    // onLogout tidak diperlukan — navigasi logout sudah ditangani
                    // oleh LaunchedEffect(currentUser) di AppNavigation secara terpusat
                )
            }
            composable("nasabah_about") {
                TentangAplikasiScreen()
            }
        }
    }
}

@Composable
fun PetugasMainScreen(authViewModel: AuthViewModel) {
    val navController = rememberNavController()
    val currentUserState by authViewModel.currentUser.collectAsStateWithLifecycle()

    // [FIX 3] Simpan user terakhir yang valid agar tidak berkedip saat logout
    val stableUser = remember { mutableStateOf(currentUserState) }
    LaunchedEffect(currentUserState) {
        if (currentUserState != null) stableUser.value = currentUserState
    }
    val currentUser = stableUser.value ?: return
    
    val items = listOf(
        ModernNavItem("Beranda", Icons.Default.Home, "petugas_home"),
        ModernNavItem("Klaim", Icons.Default.List, "petugas_klaim"),
        ModernNavItem("Laporan", Icons.Default.Notifications, "petugas_laporan"),
        ModernNavItem("Profil", Icons.Default.Person, "petugas_profile")
    )

    Scaffold(
        containerColor = BackgroundLight,
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route
            ModernBottomNavigationBar(
                items = items,
                currentRoute = currentRoute,
                onItemClick = { item ->
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    ) { innerPadding ->
        NavHost(navController = navController, startDestination = "petugas_home", modifier = Modifier.padding(innerPadding)) {
            composable("petugas_home") {
                val vm: PetugasDashboardViewModel = viewModel(factory = ViewModelFactory.PetugasDashboardViewModelFactory(DependencyProvider.claimRepository))
                DashboardPetugas(
                    userName = currentUser.fullName,
                    viewModel = vm,
                    onNavigateToDetail = { claimId -> navController.navigate("petugas_detail/$claimId") }
                )
            }
            composable("petugas_klaim") {
                val vm: PetugasDashboardViewModel = viewModel(factory = ViewModelFactory.PetugasDashboardViewModelFactory(DependencyProvider.claimRepository))
                KlaimMasukScreen(
                    viewModel = vm,
                    onNavigateToDetail = { claimId -> navController.navigate("petugas_detail/$claimId") }
                )
            }
            composable("petugas_detail/{claimId}") { backStackEntry ->
                val claimId = backStackEntry.arguments?.getString("claimId") ?: ""
                val detailVm: ClaimDetailViewModel = viewModel(factory = ViewModelFactory.ClaimDetailViewModelFactory(DependencyProvider.claimRepository, DependencyProvider.documentRepository, claimId))
                val verifVm: ClaimVerificationViewModel = viewModel(factory = ViewModelFactory.ClaimVerificationViewModelFactory(DependencyProvider.claimRepository, DependencyProvider.documentRepository, DependencyProvider.notificationRepository))
                ClaimDetailPetugasScreen(
                    detailViewModel = detailVm,
                    verificationViewModel = verifVm,
                    officerId = currentUser.uid,
                    officerName = currentUser.fullName,
                    onBack = { navController.popBackStack() }
                )
            }
            composable("petugas_laporan") {
                val vm: ReportViewModel = viewModel(factory = ViewModelFactory.ReportViewModelFactory(DependencyProvider.reportRepository))
                LaporanScreen(viewModel = vm)
            }
            composable("petugas_profile") {
                val vm: ProfileViewModel = viewModel(factory = ViewModelFactory.ProfileViewModelFactory(DependencyProvider.authRepository))
                ProfileScreen(
                    viewModel = vm
                    // onLogout tidak diperlukan — navigasi logout sudah ditangani
                    // oleh LaunchedEffect(currentUser) di AppNavigation secara terpusat
                )
            }
        }
    }
}
